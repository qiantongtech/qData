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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceDetailRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceLinkRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePersonRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceTaskRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionRespVO;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceCatalogMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.service.project.IAttProjectService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AttResourceCatalog {

    @Resource
    private AttResourceCatalogMapper catalog;
    @Resource
    private AttResourceRefMapper refs;
    @Resource
    private AttResourceVersionMapper versions;
    @Resource
    private AttResourceAccess access;
    @Resource
    private IAttProjectService projects;

    public List<AttResourcePersonRespVO> owners(Long projectId, String search) {
        if (projectId != null) {
            access.requireProject(projectId);
        } else {
            access.requirePlatformAdmin();
        }
        return catalog.people(null, projectId, search);
    }

    void requireOwner(Long projectId, Long ownerId) {
        if (ownerId == null || catalog.people(Collections.singleton(ownerId), projectId, null).isEmpty()) {
            throw new ServiceException("att.resource.invalidOwner", "Select a valid owner.");
        }
    }

    public void enrich(List<? extends AttResourceRespVO> rows) {
        if (rows.isEmpty()) {
            return;
        }
        Set<Long> ids = new HashSet<>();
        Set<Long> people = new HashSet<>();
        Set<Long> current = new HashSet<>();
        for (AttResourceRespVO row : rows) {
            ids.add(row.getId());
            people.add(row.getOwnerId());
            people.add(row.getCreatorId());
            if (row.getCurrentVersionId() != null) {
                current.add(row.getCurrentVersionId());
            }
        }
        List<AttResourceVersionRespVO> history = Collections.emptyList();
        if (rows.size() == 1 && rows.get(0) instanceof AttResourceDetailRespVO) {
            history = ((AttResourceDetailRespVO) rows.get(0)).getVersions();
            history.forEach(version -> people.add(version.getCreatorId()));
        }
        people.remove(null);
        Map<Long, AttResourcePersonRespVO> users = people.isEmpty() ? Collections.emptyMap()
                : catalog.people(people, null, null).stream().collect(Collectors.toMap(
                        AttResourcePersonRespVO::getId, Function.identity()));
        for (AttResourceVersionRespVO version : history) {
            AttResourcePersonRespVO actor = users.get(version.getCreatorId());
            version.setOperatorName(actor == null ? version.getCreateBy() : actor.getName());
            version.setOperatorPhone(actor == null ? null : actor.getPhone());
            if (version.getFileType() == null) {
                version.setFileType(AttResourceFormats.detectFileType(version.getFileName()));
            }
            if (version.getFileSource() == null) {
                version.setFileSource("LOCAL");
            }
        }
        Map<Long, AttResourceVersionDO> latest = current.isEmpty() ? Collections.emptyMap()
                : versions.selectBatchIds(current).stream().collect(Collectors.toMap(AttResourceVersionDO::getId, Function.identity()));
        Map<Long, Set<Long>> byResource = new HashMap<>();
        for (AttResourceRefDO ref : refs.selectList(Wrappers.<AttResourceRefDO>lambdaQuery()
                .in(AttResourceRefDO::getResourceId, ids))) {
            byResource.computeIfAbsent(ref.getResourceId(), key -> new HashSet<>()).add(ref.getTaskId());
        }
        Set<Long> allIds = byResource.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        Map<Long, AttResourceTaskRespVO> tasks = tasksById(allIds);
        Set<Long> visible = visibleProjects();
        for (AttResourceRespVO row : rows) {
            row.setWritable("PROJECT".equals(row.getScope()) || SecurityUtils.isAdmin(SecurityUtils.getUserId()));
            AttResourcePersonRespVO owner = users.get(row.getOwnerId());
            AttResourcePersonRespVO creator = users.get(row.getCreatorId());
            row.setOwnerName(owner == null ? null : owner.getName());
            row.setOwnerPhone(owner == null ? null : owner.getPhone());
            row.setCreatorName(creator == null ? row.getCreateBy() : creator.getName());
            row.setCreatorPhone(creator == null ? null : creator.getPhone());
            AttResourceVersionDO version = latest.get(row.getCurrentVersionId());
            if (version != null) {
                row.setReferencePath(version.getStoragePath());
                row.setVersionNo(version.getVersionNo());
                row.setFileName(version.getFileName());
                row.setFileSize(version.getFileSize());
                row.setFileType(version.getFileType() == null
                        ? AttResourceFormats.detectFileType(version.getFileName()) : version.getFileType());
                row.setFileSource(version.getFileSource() == null ? "LOCAL" : version.getFileSource());
            }
            Set<Long> linked = byResource.getOrDefault(row.getId(), Collections.emptySet());
            row.setReferenceCount(linked.size());
            List<AttResourceTaskRespVO> related = tasks.values().stream()
                    .filter(task -> linked.contains(task.getId()) && visible.contains(task.getProjectId()))
                    .collect(Collectors.toList());
            int realtime = (int) related.stream().filter(t -> "realtime".equals(t.getKind())).count();
            row.setRealtimeCount(realtime);
            row.setOfflineCount(related.size() - realtime);
            if (row instanceof AttResourceDetailRespVO) {
                ((AttResourceDetailRespVO) row).setTasks(related);
            }
        }
    }

    private Set<Long> visibleProjects() {
        return projects.getCurrentUserList(SecurityUtils.getUserId()).stream()
                .filter(project -> Boolean.TRUE.equals(project.getValidFlag()))
                .map(AttProjectDO::getId).collect(Collectors.toSet());
    }

    private Map<Long, AttResourceTaskRespVO> tasksById(Collection<Long> ids) {
        Map<Long, AttResourceTaskRespVO> tasks = new java.util.LinkedHashMap<>();
        List<Long> all = new java.util.ArrayList<>(ids);
        for (int first = 0; first < all.size(); first += 500) {
            for (AttResourceTaskRespVO task : catalog.tasks(all.subList(first, Math.min(first + 500, all.size())))) {
                String status = task.getLastExecuteStatus();
                task.setExecutionStatus(status == null ? "notrun" : "7".equals(status) ? "success"
                        : java.util.Arrays.asList("0", "1", "2", "4", "12", "14", "15").contains(status) ? "running" : "failed");
                tasks.put(task.getId(), task);
            }
        }
        return tasks;
    }

    public AttResourceTaskRespVO task(Long resourceId, Long taskId) {
        List<AttResourceRefDO> matched = refs.selectList(Wrappers.<AttResourceRefDO>lambdaQuery()
                .eq(AttResourceRefDO::getTaskId, taskId).eq(AttResourceRefDO::getResourceId, resourceId));
        AttResourceTaskRespVO task = tasksById(Collections.singleton(taskId)).get(taskId);
        if (matched.isEmpty() || task == null || !visibleProjects().contains(task.getProjectId())) {
            throw new ServiceException("att.resource.taskUnavailable", "The task could not be found or accessed.");
        }
        task.setResources(catalog.links(Collections.singleton(taskId)));
        return task;
    }
}
