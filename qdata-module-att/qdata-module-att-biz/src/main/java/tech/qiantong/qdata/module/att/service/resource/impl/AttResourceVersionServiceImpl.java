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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import java.util.Collection;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import java.util.Objects;
import java.util.List;
import java.util.Comparator;
import java.util.LinkedHashMap;
import tech.qiantong.qdata.api.ds.api.service.resource.IDsResourceService;
import java.util.Map;
import java.util.stream.Collectors;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceVersionService;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceVersionConvert;

@Service
@Validated
public class AttResourceVersionServiceImpl extends ServiceImpl<AttResourceVersionMapper, AttResourceVersionDO>
        implements IAttResourceVersionService {

    @Resource
    private AttResourceMapper resourceMapper;
    @Resource
    private AttResourceRefMapper refMapper;
    @Resource
    private AttResourceFunctionMapper functionMapper;

    @Override
    public PageResult<AttResourceVersionDO> getAttResourceVersionPage(AttResourceVersionPageReqVO reqVO) {
        return baseMapper.selectPage(reqVO);
    }

    @Override
    public AttResourceVersionDO getAttResourceVersionById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAttResourceVersion(AttResourceVersionSaveReqVO reqVO) {
        Long resourceId = reqVO.getResourceId();
        AttResourceDO resource = lockResource(resourceId);
        if (!"UPLOADING".equals(reqVO.getStatus())) {
            throw new ServiceException("att.resource.newVersionUploading", "New versions must start in the uploading state.");
        }
        int latest = baseMapper.selectMaxVersionNo(resourceId);
        if (reqVO.getVersionNo() != latest + 1) {
            throw new ServiceException("att.resource.versionOrder", "Version numbers must increase in sequence.");
        }
        AttResourceFormats.requireMatch(resource.getResourceType(), reqVO.getFileName());
        String expectedPath = IDsResourceService.ROOT + "qdata/" + resourceId
                + "/v" + reqVO.getVersionNo() + "/" + AttResourceFormats.storageName(reqVO.getFileName());
        if (!expectedPath.equals(reqVO.getStoragePath())) {
            throw new ServiceException("att.resource.invalidVersionPath", "The version file name or storage path is invalid.");
        }
        AttResourceVersionDO version = AttResourceVersionConvert.INSTANCE.convertToDO(reqVO);
        version.setId(null);
        version.setCreatorId(SecurityUtils.getUserId());
        version.setCreateBy(SecurityUtils.getUsername());
        version.setCreateTime(new java.util.Date());
        baseMapper.insert(version);
        return version.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAttResourceVersion(AttResourceVersionSaveReqVO reqVO) {
        AttResourceVersionDO version = requireVersion(reqVO.getId());
        lockResource(version.getResourceId());
        version = requireVersion(reqVO.getId());
        if (!Objects.equals(version.getResourceId(), reqVO.getResourceId())
                || !Objects.equals(version.getVersionNo(), reqVO.getVersionNo())
                || !Objects.equals(version.getFileName(), reqVO.getFileName())
                || !Objects.equals(version.getStoragePath(), reqVO.getStoragePath())
                || !Objects.equals(version.getFileSize(), reqVO.getFileSize())
                || !Objects.equals(version.getSha256(), reqVO.getSha256())
                || !Objects.equals(version.getMainClass(), reqVO.getMainClass())) {
            throw new ServiceException("att.resource.versionFileImmutable", "Version file information cannot be changed.");
        }
        if (!version.getStatus().equals(reqVO.getStatus()) && !"UPLOADING".equals(version.getStatus())) {
            throw new ServiceException("att.resource.uploadFinished", "The upload has ended and its status cannot be changed.");
        }

        AttResourceVersionDO update = new AttResourceVersionDO();
        update.setId(version.getId());
        update.setStatus(reqVO.getStatus());
        update.setChangeNote(reqVO.getChangeNote());
        update.setRemark(reqVO.getRemark());
        update.setValidFlag(reqVO.getValidFlag());
        update.setUpdatorId(SecurityUtils.getUserId());
        update.setUpdateBy(SecurityUtils.getUsername());
        update.setUpdateTime(new java.util.Date());
        int changed = baseMapper.updateById(update);

        if (changed > 0 && "READY".equals(update.getStatus())) {
            refreshCurrentVersion(version.getResourceId());
        }
        return changed;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeAttResourceVersion(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        List<AttResourceVersionDO> versions = baseMapper.selectBatchIds(ids);
        versions.sort(Comparator.comparing(AttResourceVersionDO::getResourceId));
        Map<Long, AttResourceDO> lockedResources = new LinkedHashMap<>();
        for (AttResourceVersionDO version : versions) {
            lockedResources.computeIfAbsent(version.getResourceId(), this::lockResource);
            AttResourceVersionDO current = requireVersion(version.getId());
            if ("UPLOADING".equals(current.getStatus())) {
                throw new ServiceException("att.resource.uploadingDelete", "Uploading versions cannot be deleted.");
            }
            if (refMapper.selectCount(AttResourceRefDO::getVersionId, current.getId()) > 0
                    || functionMapper.selectCount(AttResourceFunctionDO::getVersionId, current.getId()) > 0) {
                throw new ServiceException("att.resource.versionInUse", "Tasks or functions reference this version.");
            }
        }
        if (versions.isEmpty()) {
            return 0;
        }
        List<Long> deletedIds = versions.stream().map(AttResourceVersionDO::getId).collect(Collectors.toList());
        int removed = baseMapper.deleteBatchIds(deletedIds);
        for (AttResourceDO resource : lockedResources.values()) {
            if (deletedIds.contains(resource.getCurrentVersionId())) {
                refreshCurrentVersion(resource.getId());
            }
        }
        return removed;
    }

    private void refreshCurrentVersion(Long resourceId) {
        AttResourceVersionPageReqVO query = new AttResourceVersionPageReqVO();
        query.setPageNum(1);
        query.setPageSize(1);
        List<AttResourceVersionDO> versions = baseMapper.selectPage(query, new LambdaQueryWrapperX<AttResourceVersionDO>()
                .eq(AttResourceVersionDO::getResourceId, resourceId)
                .eq(AttResourceVersionDO::getStatus, "READY")
                .eq(AttResourceVersionDO::getValidFlag, true)
                .orderByDesc(AttResourceVersionDO::getVersionNo)).getRows();
        resourceMapper.update(null, new LambdaUpdateWrapper<AttResourceDO>()
                .eq(AttResourceDO::getId, resourceId)
                .set(AttResourceDO::getCurrentVersionId, versions.isEmpty() ? null : versions.get(0).getId()));
    }

    private AttResourceVersionDO requireVersion(Long id) {
        AttResourceVersionDO version = id == null ? null : baseMapper.selectById(id);
        if (version == null) {
            throw new ServiceException("att.resource.missingVersion", "Version not found.");
        }
        return version;
    }

    private AttResourceDO lockResource(Long resourceId) {
        AttResourceDO resource = resourceMapper.selectByIdForUpdate(resourceId);
        if (resource == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        return resource;
    }
}
