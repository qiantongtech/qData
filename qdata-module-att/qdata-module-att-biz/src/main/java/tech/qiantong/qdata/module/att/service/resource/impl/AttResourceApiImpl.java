/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.module.att.service.resource.impl;

import tech.qiantong.qdata.common.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;
import tech.qiantong.qdata.module.att.api.resource.AttResourceSelection;
import tech.qiantong.qdata.module.att.api.resource.IAttResourceApi;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.api.ds.api.service.resource.IDsResourceService;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@Service
public class AttResourceApiImpl implements IAttResourceApi {

    @Resource
    private AttResourceAccess access;
    @Resource
    private AttResourceMapper resources;
    @Resource
    private AttResourceVersionMapper versions;
    @Resource
    private AttResourceFunctionMapper functions;
    @Resource
    private AttResourceRefMapper refs;
    @Resource
    private IDsResourceService storage;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<AttResolvedResource> resolveForSave(Long projectId, String projectCode, String engine,
                                                   List<AttResourceSelection> selections) {
        requireProject(projectId, projectCode);
        Set<Long> resourceIds = new TreeSet<>();
        for (AttResourceSelection selection : selections) {
            resourceIds.add(requireVersion(selection.getVersionId()).getResourceId());
        }
        Map<Long, AttResourceDO> locked = lockResources(resourceIds, "att.resource.selectedResourceRemoved", "The selected resource has been deleted.");
        Set<String> names = new HashSet<>();
        List<AttResolvedResource> result = new ArrayList<>();
        for (AttResourceSelection selection : selections) {
            AttResolvedResource item = resolve(projectId, engine, selection, locked, true);
            if (item.getFunctionName() != null && !names.add(item.getFunctionName().toLowerCase(Locale.ROOT))) {
                throw new ServiceException("att.resource.duplicateTaskFunction", "The task already has a function named {0}.", item.getFunctionName());
            }
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void replaceTaskRefs(Long taskId, Long projectId, List<AttResolvedResource> resolved) {
        deleteTaskRefs(taskId);
        Set<String> seen = new HashSet<>();
        for (AttResolvedResource item : resolved) {
            String key = item.getRefType() + ":" + item.getVersionId() + ":" + item.getFunctionId();
            if (!seen.add(key)) {
                continue;
            }
            AttResourceRefDO ref = AttResourceRefDO.builder().taskId(taskId).projectId(projectId)
                    .refType(item.getRefType()).resourceId(item.getResourceId()).versionId(item.getVersionId())
                    .functionId(item.getFunctionId()).build();
            ref.setCreatorId(SecurityUtils.getUserId());
            ref.setCreateBy(SecurityUtils.getUsername());
            ref.setCreateTime(new java.util.Date());
            refs.insert(ref);
        }
    }

    @Override
    @Transactional
    public void validateTaskRefs(Long taskId, Long projectId, String projectCode) {
        List<AttResourceRefDO> existing = refs.selectList(AttResourceRefDO::getTaskId, taskId);
        if (existing.isEmpty()) {
            return;
        }
        requireProject(projectId, projectCode);
        Set<Long> resourceIds = new TreeSet<>();
        for (AttResourceRefDO ref : existing) {
            resourceIds.add(ref.getResourceId());
        }
        Map<Long, AttResourceDO> locked = lockResources(resourceIds, "att.resource.taskResourceRemoved", "A resource referenced by the task has been deleted.");
        for (AttResourceRefDO ref : existing) {
            if (!projectId.equals(ref.getProjectId())) {
                throw new ServiceException("att.resource.referenceProjectMismatch", "The reference belongs to a different project from the task.");
            }
            resolve(projectId, null, new AttResourceSelection(ref.getRefType(), ref.getVersionId(), ref.getFunctionId()), locked, false);
        }
    }

    @Override
    public void deleteTaskRefs(Long taskId) {
        refs.delete(Wrappers.<AttResourceRefDO>lambdaQuery().eq(AttResourceRefDO::getTaskId, taskId));
    }

    private Map<Long, AttResourceDO> lockResources(Set<Long> resourceIds, String messageKey, String missingMessage) {
        Map<Long, AttResourceDO> locked = new HashMap<>();
        for (Long resourceId : resourceIds) {
            AttResourceDO resource = resources.selectByIdForUpdate(resourceId);
            if (resource == null) {
                throw new ServiceException(messageKey, missingMessage);
            }
            locked.put(resourceId, resource);
        }
        return locked;
    }

    private AttResolvedResource resolve(Long projectId, String engine, AttResourceSelection selection,
                                         Map<Long, AttResourceDO> locked, boolean resolveSchedulerPath) {
        AttResourceVersionDO version = requireVersion(selection.getVersionId());
        AttResourceDO resource = locked.get(version.getResourceId());
        if (resource == null || !Boolean.TRUE.equals(resource.getValidFlag())
                || !("PUBLIC".equals(resource.getScope()) || projectId.equals(resource.getProjectId()))) {
            throw new ServiceException("att.resource.resourceUnavailable", "The resource is disabled, deleted or outside this project.");
        }
        if (engine != null && !engine.equals(resource.getEngineType())) {
            throw new ServiceException("att.resource.engineMismatch", "The resource engine does not match the task engine: {0}", resource.getName());
        }
        AttResolvedResource.AttResolvedResourceBuilder result = AttResolvedResource.builder()
                .refType(selection.getRefType()).resourceId(resource.getId()).versionId(version.getId())
                .engineType(resource.getEngineType()).storagePath(version.getStoragePath()).mainClass(version.getMainClass());
        switch (selection.getRefType()) {
            case AttResourceSelection.MAIN_JAR:
            case AttResourceSelection.DEPEND_JAR:
                if (selection.getFunctionId() != null || !"TASK_JAR".equals(resource.getUsageType())) {
                    throw new ServiceException("att.resource.jarUsage", "Both the main JAR and dependencies must be task resources.");
                }
                break;
            case AttResourceSelection.FUNCTION:
                AttResourceFunctionDO function = selection.getFunctionId() == null ? null
                        : functions.selectById(selection.getFunctionId());
                if (function == null || !Boolean.TRUE.equals(function.getValidFlag())
                        || !version.getId().equals(function.getVersionId())
                        || !resource.getId().equals(function.getResourceId())
                        || !resource.getEngineType().equals(function.getEngineType())
                        || !"UDF_JAR".equals(resource.getUsageType())) {
                    throw new ServiceException("att.resource.functionVersionMismatch", "The function is disabled, deleted or incompatible with the selected version.");
                }
                result.functionId(function.getId()).functionName(function.getName()).className(function.getClassName());
                break;
            default:
                throw new ServiceException("att.resource.unsupportedRef", "Unsupported resource reference type: {0}", selection.getRefType());
        }
        if (resolveSchedulerPath) {
            result.schedulerPath(storage.schedulerPath(version.getStoragePath()));
        }
        return result.build();
    }

    private AttResourceVersionDO requireVersion(Long id) {
        AttResourceVersionDO item = id == null ? null : versions.selectById(id);
        if (item == null || !Boolean.TRUE.equals(item.getValidFlag()) || !"READY".equals(item.getStatus())) {
            throw new ServiceException("att.resource.versionUnavailable", "Resource version is disabled, deleted or unready: {0}", id.toString());
        }
        return item;
    }

    private void requireProject(Long id, String code) {
        AttProjectDO project = access.requireProject(id);
        if (!Objects.equals(project.getCode(), code)) {
            throw new ServiceException("att.resource.projectMismatch", "The task project ID and project code do not match.");
        }
    }
}
