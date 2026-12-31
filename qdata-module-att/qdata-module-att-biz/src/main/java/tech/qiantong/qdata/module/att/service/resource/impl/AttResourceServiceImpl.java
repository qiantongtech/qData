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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import javax.annotation.Resource;
import java.util.Collection;
import org.springframework.dao.DuplicateKeyException;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectDO;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceService;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceConvert;

@Service
@Validated
public class AttResourceServiceImpl extends ServiceImpl<AttResourceMapper, AttResourceDO>
        implements IAttResourceService {

    @Resource
    private AttResourceAccess access;
    @Resource
    private AttResourceCatalog catalog;
    @Resource
    private AttResourceVersionMapper versionMapper;
    @Resource
    private AttResourceFunctionMapper functionMapper;
    @Resource
    private AttResourceRefMapper refMapper;

    @Override
    public PageResult<AttResourceDO> getAttResourcePage(AttResourcePageReqVO reqVO) {
        if (reqVO.getProjectId() == null) {
            reqVO.setScope("PUBLIC");
        } else {
            access.requireProject(reqVO.getProjectId());
            reqVO.setScope("PROJECT");
        }
        return baseMapper.selectPage(reqVO);
    }

    @Override
    public AttResourceDO getAttResourceById(Long id) {
        AttResourceDO resource = baseMapper.selectById(id);
        access.requireRead(resource);
        return resource;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAttResource(AttResourceSaveReqVO reqVO) {
        AttResourceDO resource = AttResourceConvert.INSTANCE.convertToDO(reqVO);
        resource.setId(null);
        resource.setName(resource.getName().trim());
        if ("PUBLIC".equals(resource.getScope())) {
            access.requirePlatformAdmin();
            resource.setProjectId(null);
            resource.setProjectKey(0L);
        } else {
            AttProjectDO project = access.requireProject(resource.getProjectId());
            if (StringUtils.isBlank(project.getCode())) {
                throw new ServiceException("att.resource.missingProjectCode", "Project code is missing.");
            }
            resource.setProjectCode(project.getCode());
            resource.setProjectKey(project.getId());
        }
        catalog.requireOwner(resource.getProjectId(), resource.getOwnerId());
        if (resource.getUsageType() == null && "JAR".equals(resource.getResourceType())) {
            resource.setUsageType("TASK_JAR");
        }
        if (resource.getValidFlag() == null) {
            resource.setValidFlag(false);
        }
        resource.setCreatorId(SecurityUtils.getUserId());
        resource.setCreateBy(SecurityUtils.getUsername());
        resource.setCreateTime(new java.util.Date());
        try {
            baseMapper.insert(resource);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("att.resource.duplicateResource", "A resource with this name already exists for this scope and engine.");
        }
        return resource.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAttResource(AttResourceSaveReqVO reqVO) {
        AttResourceDO existing = lockResource(reqVO.getId());
        access.requireWrite(existing);
        if (Boolean.TRUE.equals(existing.getValidFlag()) && Boolean.FALSE.equals(reqVO.getValidFlag())
                && refMapper.hasReferencesForUpdate(existing.getId())) {
            throw new ServiceException("att.resource.disableInUse", "Resources referenced by tasks cannot be disabled.");
        }
        if (!Objects.equals(existing.getScope(), reqVO.getScope())
                || !Objects.equals(existing.getProjectId(), reqVO.getProjectId())
                || !Objects.equals(existing.getResourceType(), reqVO.getResourceType())
                || !Objects.equals(existing.getUsageType(), reqVO.getUsageType())) {
            throw new ServiceException("att.resource.resourceImmutable", "A resource's scope, project, type and usage cannot be changed after creation.");
        }
        if (!Objects.equals(existing.getCurrentVersionId(), reqVO.getBaseVersionId())) {
            throw new ServiceException("att.resource.versionChanged", "The resource version has changed. Refresh and edit it again.");
        }
        if (!Objects.equals(existing.getEngineType(), reqVO.getEngineType())
                && (refMapper.selectCount(AttResourceRefDO::getResourceId, existing.getId()) > 0
                || functionMapper.selectCount(AttResourceFunctionDO::getResourceId, existing.getId()) > 0)) {
            throw new ServiceException("att.resource.engineInUse", "Remove task and function references before changing the compute type.");
        }
        if (!Objects.equals(existing.getOwnerId(), reqVO.getOwnerId())) {
            catalog.requireOwner(existing.getProjectId(), reqVO.getOwnerId());
        }
        AttResourceDO resource = AttResourceConvert.INSTANCE.convertToDO(reqVO);
        resource.setUpdatorId(SecurityUtils.getUserId());
        resource.setUpdateBy(SecurityUtils.getUsername());
        resource.setUpdateTime(new java.util.Date());
        try {
            return baseMapper.update(null, new UpdateWrapper<AttResourceDO>()
                    .eq("ID", existing.getId())
                    .set("NAME", reqVO.getName().trim())
                    .set("ENGINE_TYPE", reqVO.getEngineType())
                    .set("OWNER_ID", reqVO.getOwnerId())
                    .set("DESCRIPTION", reqVO.getDescription())
                    .set("REMARK", reqVO.getRemark())
                    .set(reqVO.getValidFlag() != null, "VALID_FLAG", reqVO.getValidFlag())
                    .set("UPDATER_ID", resource.getUpdatorId())
                    .set("UPDATE_BY", resource.getUpdateBy())
                    .set("UPDATE_TIME", resource.getUpdateTime()));
        } catch (DuplicateKeyException e) {
            throw new ServiceException("att.resource.duplicateResource", "A resource with this name already exists for this scope and engine.");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeAttResource(Collection<Long> ids) {
        int removed = 0;
        for (Long id : new TreeSet<>(ids)) {
            AttResourceDO resource = lockResource(id);
            access.requireWrite(resource);
            if (Boolean.TRUE.equals(resource.getValidFlag())) {
                throw new ServiceException("att.resource.deleteEnabled", "Disable the resource before deleting it.");
            }
            if (versionMapper.selectCount(AttResourceVersionDO::getResourceId, id) > 0
                    || functionMapper.selectCount(AttResourceFunctionDO::getResourceId, id) > 0
                    || refMapper.hasReferencesForUpdate(id)) {
                throw new ServiceException("att.resource.deletePrerequisites", "Remove task references, functions and versions first.");
            }
            AttResourceDO audit = new AttResourceDO();
            audit.setUpdatorId(SecurityUtils.getUserId());
            audit.setUpdateBy(SecurityUtils.getUsername());
            audit.setUpdateTime(new java.util.Date());
            removed += baseMapper.update(null, new UpdateWrapper<AttResourceDO>()
                    .eq("ID", id)
                    .set("NAME_ARCHIVE_ID", id)
                    .set("DEL_FLAG", true)
                    .set("UPDATER_ID", audit.getUpdatorId())
                    .set("UPDATE_BY", audit.getUpdateBy())
                    .set("UPDATE_TIME", audit.getUpdateTime()));
        }
        return removed;
    }

    @Override
    public Map<String, Object> checkStatus(Collection<Long> ids, boolean enabled) {
        List<Long> eligibleIds = new ArrayList<>();
        boolean hasReferences = false;
        for (AttResourceDO resource : baseMapper.selectBatchIds(new TreeSet<>(ids))) {
            if (!canSetStatus(resource, enabled)) {
                continue;
            }
            if (!enabled && refMapper.selectCount(AttResourceRefDO::getResourceId, resource.getId()) > 0) {
                hasReferences = true;
                continue;
            }
            eligibleIds.add(resource.getId());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("eligibleIds", eligibleIds);
        result.put("hasReferences", hasReferences);
        return result;
    }

    private boolean canSetStatus(AttResourceDO resource, boolean enabled) {
        return access.canWrite(resource)
                && !Objects.equals(resource.getValidFlag(), enabled)
                && (!enabled || resource.getCurrentVersionId() != null)
                && versionMapper.selectCount(Wrappers.<AttResourceVersionDO>lambdaQuery()
                        .eq(AttResourceVersionDO::getResourceId, resource.getId())
                        .eq(AttResourceVersionDO::getStatus, "UPLOADING")) == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int setStatus(Collection<Long> ids, boolean enabled) {
        int count = 0;
        for (Long id : new TreeSet<>(ids)) {
            AttResourceDO resource = baseMapper.selectByIdForUpdate(id);
            if (!canSetStatus(resource, enabled) || (!enabled && refMapper.hasReferencesForUpdate(id))) {
                continue;
            }
            resource.setUpdatorId(SecurityUtils.getUserId());
            resource.setUpdateBy(SecurityUtils.getUsername());
            resource.setUpdateTime(new java.util.Date());
            count += baseMapper.update(null, new UpdateWrapper<AttResourceDO>()
                    .eq("ID", id)
                    .set("VALID_FLAG", enabled)
                    .set("UPDATER_ID", resource.getUpdatorId())
                    .set("UPDATE_BY", resource.getUpdateBy())
                    .set("UPDATE_TIME", resource.getUpdateTime()));
        }
        return count;
    }

    private AttResourceDO lockResource(Long id) {
        AttResourceDO resource = id == null ? null : baseMapper.selectByIdForUpdate(id);
        if (resource == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        return resource;
    }
}
