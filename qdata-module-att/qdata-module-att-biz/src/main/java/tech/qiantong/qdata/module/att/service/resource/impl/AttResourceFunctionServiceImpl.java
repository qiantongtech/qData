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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceFunctionConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceFunctionService;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceFileService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Validated
public class AttResourceFunctionServiceImpl extends ServiceImpl<AttResourceFunctionMapper, AttResourceFunctionDO>
        implements IAttResourceFunctionService {

    @Resource
    private AttResourceAccess access;
    @Resource
    private AttResourceMapper resourceMapper;
    @Resource
    private AttResourceVersionMapper versionMapper;
    @Resource
    private AttResourceRefMapper refMapper;
    @Resource
    private IAttResourceFileService files;
    @Resource
    private AttResourceFunctionNames names;

    @Override
    public PageResult<AttResourceFunctionDO> getAttResourceFunctionPage(AttResourceFunctionPageReqVO reqVO) {
        Long projectId = reqVO.getProjectId();
        if (projectId == null) {
            return baseMapper.selectPage(reqVO, "PUBLIC", 0L);
        }
        access.requireProject(projectId);
        return baseMapper.selectPage(reqVO, "PROJECT", projectId);
    }

    @Override
    public AttResourceFunctionDO getAttResourceFunctionById(Long id) {
        AttResourceFunctionDO function = requireFunction(id);
        access.requireRead(resourceMapper.selectById(function.getResourceId()));
        return function;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAttResourceFunction(AttResourceFunctionSaveReqVO reqVO) {
        AttResourceDO resource = lockForWrite(reqVO.getResourceId());
        files.validateFunctionClass(reqVO.getVersionId(), reqVO.getEngineType(), reqVO.getClassName(), reqVO.getFunctionType());
        validateFunction(reqVO, resource, null);
        AttResourceFunctionDO function = AttResourceFunctionConvert.INSTANCE.convertToDO(reqVO);
        function.setId(null);
        function.setCreatorId(SecurityUtils.getUserId());
        function.setCreateBy(SecurityUtils.getUsername());
        function.setCreateTime(new java.util.Date());
        baseMapper.insert(function);
        return function.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAttResourceFunction(AttResourceFunctionSaveReqVO reqVO) {
        AttResourceFunctionDO existing = requireFunction(reqVO.getId());
        AttResourceDO resource = lockForWrite(existing.getResourceId());
        existing = requireFunction(reqVO.getId());
        if (!existing.getResourceId().equals(reqVO.getResourceId())) {
            throw new ServiceException("att.resource.functionResourceImmutable", "The resource assigned to a function cannot be changed.");
        }
        if (refMapper.selectCount(AttResourceRefDO::getFunctionId, existing.getId()) > 0
                && (!existing.getName().equals(reqVO.getName())
                || !existing.getVersionId().equals(reqVO.getVersionId())
                || !existing.getClassName().equals(reqVO.getClassName())
                || !existing.getFunctionType().equals(reqVO.getFunctionType()))) {
            throw new ServiceException("att.resource.functionInUseEdit", "Tasks reference this function. Its name, version, implementation class and type cannot be changed.");
        }
        if (!existing.getClassName().equals(reqVO.getClassName()) || !existing.getVersionId().equals(reqVO.getVersionId())
                || !existing.getFunctionType().equals(reqVO.getFunctionType())) {
            files.validateFunctionClass(reqVO.getVersionId(), reqVO.getEngineType(), reqVO.getClassName(), reqVO.getFunctionType());
        }
        validateFunction(reqVO, resource, existing.getId());
        AttResourceFunctionDO update = AttResourceFunctionConvert.INSTANCE.convertToDO(reqVO);
        update.setUpdatorId(SecurityUtils.getUserId());
        update.setUpdateBy(SecurityUtils.getUsername());
        update.setUpdateTime(new java.util.Date());
        return baseMapper.update(update, new LambdaUpdateWrapper<AttResourceFunctionDO>()
                .eq(AttResourceFunctionDO::getId, existing.getId())
                .set(reqVO.getUsageExample() == null, AttResourceFunctionDO::getUsageExample, null)
                .set(reqVO.getRemark() == null, AttResourceFunctionDO::getRemark, null));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeAttResourceFunction(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        List<AttResourceFunctionDO> functions = baseMapper.selectBatchIds(ids);
        functions.sort(Comparator.comparing(AttResourceFunctionDO::getResourceId));
        for (AttResourceFunctionDO function : functions) {
            lockForWrite(function.getResourceId());
            if (refMapper.selectCount(AttResourceRefDO::getFunctionId, function.getId()) > 0) {
                throw new ServiceException("att.resource.functionInUseDelete", "Tasks reference this function. It cannot be deleted.");
            }
        }
        return functions.isEmpty() ? 0 : baseMapper.deleteBatchIds(
                functions.stream().map(AttResourceFunctionDO::getId).collect(Collectors.toList()));
    }

    private void validateFunction(AttResourceFunctionSaveReqVO reqVO, AttResourceDO resource, Long existingId) {
        if (!"UDF_JAR".equals(resource.getUsageType()) || !resource.getEngineType().equals(reqVO.getEngineType())) {
            throw new ServiceException("att.resource.functionUdf", "Choose a UDF resource for the same engine.");
        }
        AttResourceVersionDO version = versionMapper.selectById(reqVO.getVersionId());
        if (version == null || !resource.getId().equals(version.getResourceId())
                || !"READY".equals(version.getStatus()) || !Boolean.TRUE.equals(version.getValidFlag())) {
            throw new ServiceException("att.resource.functionVersion", "Select a ready version of the resource.");
        }

        names.rejectBuiltIn(reqVO.getEngineType(), reqVO.getName());
        names.lockUntilCommit(reqVO.getEngineType(), reqVO.getName());
        String name = reqVO.getName().toLowerCase(Locale.ROOT);
        LambdaQueryWrapperX<AttResourceFunctionDO> duplicates = new LambdaQueryWrapperX<>();
        duplicates.eq(AttResourceFunctionDO::getEngineType, reqVO.getEngineType());
        duplicates.ne(existingId != null, AttResourceFunctionDO::getId, existingId);
        duplicates.apply("LOWER(NAME) = {0}", name);
        if ("PROJECT".equals(resource.getScope())) {
            duplicates.apply("EXISTS (SELECT 1 FROM ATT_RESOURCE r WHERE r.ID = ATT_RESOURCE_FUNCTION.RESOURCE_ID "
                    + "AND r.DEL_FLAG = '0' AND (r.SCOPE = 'PUBLIC' OR r.PROJECT_ID = {0}))", resource.getProjectId());
        }
        if (baseMapper.selectCount(duplicates) > 0) {
            throw new ServiceException("att.resource.duplicateFunction", "A function with this name already exists for this scope and engine.");
        }
    }

    private AttResourceDO lockForWrite(Long resourceId) {
        AttResourceDO resource = resourceMapper.selectByIdForUpdate(resourceId);
        access.requireWrite(resource);
        return resource;
    }

    private AttResourceFunctionDO requireFunction(Long id) {
        AttResourceFunctionDO function = id == null ? null : baseMapper.selectById(id);
        if (function == null) {
            throw new ServiceException("att.resource.missingFunction", "Function not found.");
        }
        return function;
    }
}
