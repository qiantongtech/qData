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
import tech.qiantong.qdata.module.att.api.resource.AttResourceSelection;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceRefConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceRefService;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Objects;

@Service
@Validated
public class AttResourceRefServiceImpl extends ServiceImpl<AttResourceRefMapper, AttResourceRefDO>
        implements IAttResourceRefService {

    @Resource
    private AttResourceMapper resourceMapper;
    @Resource
    private AttResourceVersionMapper versionMapper;
    @Resource
    private AttResourceFunctionMapper functionMapper;

    @Override
    public PageResult<AttResourceRefDO> getAttResourceRefPage(AttResourceRefPageReqVO reqVO) {
        return baseMapper.selectPage(reqVO);
    }

    @Override
    public AttResourceRefDO getAttResourceRefById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAttResourceRef(AttResourceRefSaveReqVO reqVO) {
        validateReference(reqVO);
        AttResourceRefDO reference = AttResourceRefConvert.INSTANCE.convertToDO(reqVO);
        reference.setId(null);
        reference.setCreatorId(SecurityUtils.getUserId());
        reference.setCreateBy(SecurityUtils.getUsername());
        reference.setCreateTime(new java.util.Date());
        baseMapper.insert(reference);
        return reference.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAttResourceRef(AttResourceRefSaveReqVO reqVO) {
        AttResourceRefDO existing = reqVO.getId() == null ? null : baseMapper.selectById(reqVO.getId());
        if (existing == null) {
            throw new ServiceException("att.resource.missingReference", "Task reference not found.");
        }
        if (!existing.getTaskId().equals(reqVO.getTaskId())
                || !existing.getProjectId().equals(reqVO.getProjectId())
                || !existing.getResourceId().equals(reqVO.getResourceId())
                || !existing.getRefType().equals(reqVO.getRefType())
                || !Objects.equals(existing.getFunctionId(), reqVO.getFunctionId())) {
            throw new ServiceException("att.resource.referenceImmutable", "Create a task reference to change its target.");
        }
        validateReference(reqVO);
        AttResourceRefDO reference = AttResourceRefConvert.INSTANCE.convertToDO(reqVO);
        reference.setUpdatorId(SecurityUtils.getUserId());
        reference.setUpdateBy(SecurityUtils.getUsername());
        reference.setUpdateTime(new java.util.Date());
        return baseMapper.updateById(reference);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeAttResourceRef(Collection<Long> ids) {
        return ids.isEmpty() ? 0 : baseMapper.deleteBatchIds(ids);
    }

    private void validateReference(AttResourceRefSaveReqVO reqVO) {
        AttResourceDO resource = resourceMapper.selectByIdForUpdate(reqVO.getResourceId());
        if (resource == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        if (!Boolean.TRUE.equals(resource.getValidFlag())
                || ("PROJECT".equals(resource.getScope()) && !reqVO.getProjectId().equals(resource.getProjectId()))) {
            throw new ServiceException("att.resource.resourceUnusable", "The resource is disabled or does not belong to this project.");
        }
        AttResourceVersionDO version = versionMapper.selectById(reqVO.getVersionId());
        if (version == null || !resource.getId().equals(version.getResourceId())
                || !"READY".equals(version.getStatus()) || !Boolean.TRUE.equals(version.getValidFlag())) {
            throw new ServiceException("att.resource.wrongResourceVersion", "The version is disabled, is unready or belongs to another resource.");
        }
        if (AttResourceSelection.MAIN_JAR.equals(reqVO.getRefType()) && !"TASK_JAR".equals(resource.getUsageType())) {
            throw new ServiceException("att.resource.mainJarUsage", "The main JAR must be a task resource.");
        }
        if (AttResourceSelection.FUNCTION.equals(reqVO.getRefType())) {
            AttResourceFunctionDO function = reqVO.getFunctionId() == null
                    ? null : functionMapper.selectById(reqVO.getFunctionId());
            if (function == null || !Boolean.TRUE.equals(function.getValidFlag())
                    || !resource.getId().equals(function.getResourceId())
                    || !version.getId().equals(function.getVersionId())) {
                throw new ServiceException("att.resource.functionUnusable", "The function is disabled or does not belong to this version.");
            }
        } else if (reqVO.getFunctionId() != null) {
            throw new ServiceException("att.resource.functionReferenceId", "Only function references accept a function ID.");
        }
    }
}
