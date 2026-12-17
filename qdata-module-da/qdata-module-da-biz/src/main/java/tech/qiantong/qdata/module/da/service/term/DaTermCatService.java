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

package tech.qiantong.qdata.module.da.service.term;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermCatDO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermDO;
import tech.qiantong.qdata.module.da.dal.mapper.term.DaTermCatMapper;
import tech.qiantong.qdata.module.da.dal.mapper.term.DaTermMapper;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DaTermCatService {
    private final DaTermCatMapper categories;
    private final DaTermMapper terms;
    private final Validator validator;

    public List<DaTermCatDO> list(DaTermCatPageReqVO query) {
        LambdaQueryWrapperX<DaTermCatDO> filter = new LambdaQueryWrapperX<>();
        filter.eqIfPresent(DaTermCatDO::getId, query.getId())
                .likeIfPresent(DaTermCatDO::getName, query.getName())
                .eqIfPresent(DaTermCatDO::getParentId, query.getParentId())
                .eqIfPresent(DaTermCatDO::getValidFlag, query.getValidFlag())
                .eqIfPresent(DaTermCatDO::getSortOrder, query.getSortOrder())
                .eqIfPresent(DaTermCatDO::getDescription, query.getDescription())
                .likeRightIfPresent(DaTermCatDO::getCode, query.getCode())
                .eqIfPresent(DaTermCatDO::getCreateTime, query.getCreateTime());
        boolean ascending = !"desc".equalsIgnoreCase(query.getIsAsc());
        if ("create_time".equals(query.getOrderByColumn()) || "createTime".equals(query.getOrderByColumn())) {
            filter.orderBy(true, ascending, DaTermCatDO::getCreateTime);
        } else {
            filter.orderBy(true, query.getOrderByColumn() == null || ascending, DaTermCatDO::getSortOrder);
        }
        return categories.selectList(filter.orderByAsc(DaTermCatDO::getId));
    }

    public DaTermCatDO get(Long id) {
        DaTermCatDO category = categories.selectById(id);
        if (category == null) {
            throw new ServiceException("术语类目不存在");
        }
        return category;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Long create(DaTermCatSaveReqVO request, Long userId, String userName) {
        return insert(request, null, userId, userName);
    }

    private Long insert(DaTermCatSaveReqVO request, String importedCode, Long userId, String userName) {
        String parentCode = parentCode(request.getParentId(), !Boolean.FALSE.equals(request.getValidFlag()));
        DaTermCatDO category = BeanUtils.toBean(request, DaTermCatDO.class);
        category.setId(null);
        if (StringUtils.isBlank(importedCode)) {
            category.setCode(nextCode(request.getParentId(), parentCode));
        } else {
            if (importedCode.length() > 128 || !importedCode.startsWith(parentCode)
                    || !importedCode.substring(parentCode.length()).matches("[A-Z][0-9]{2}")
                    || categories.selectCount(DaTermCatDO::getCode, importedCode) > 0) {
                throw new ServiceException("导入的层级编码重复或与上级不符：" + importedCode);
            }
            category.setCode(importedCode);
        }
        category.setCreatorId(userId);
        category.setCreateBy(userName);
        category.setCreateTime(new Date());
        categories.insert(category);
        return category.getId();
    }

    private String parentCode(Long parentId, boolean enabled) {
        if (parentId == null || parentId == 0L) {
            return "";
        }
        DaTermCatDO parent = get(parentId);
        if (enabled && Boolean.FALSE.equals(parent.getValidFlag())) {
            throw new ServiceException("须先启用父级");
        }
        return parent.getCode();
    }

    private String nextCode(Long parentId, String parentCode) {
        String lastCode = categories.selectMaxSiblingCode(parentId);
        String next = lastCode == null ? YouBianCodeUtil.getSubYouBianCode(parentCode, null)
                : YouBianCodeUtil.getNextYouBianCode(lastCode);
        if (next.length() > 128 || next.length() != parentCode.length() + YouBianCodeUtil.ZHANWEI_LENGTH) {
            throw new ServiceException("术语类目编码已超过当前层级的容量");
        }
        return next;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public int update(DaTermCatSaveReqVO request, Long userId, String userName) {
        DaTermCatDO current = get(request.getId());
        DaTermCatDO changes = BeanUtils.toBean(request, DaTermCatDO.class);
        Long parentId = request.getParentId() == null ? current.getParentId() : request.getParentId();
        boolean enabled = Boolean.TRUE.equals(request.getValidFlag() == null ? current.getValidFlag() : request.getValidFlag());
        String parentCode = parentCode(parentId, enabled);
        if (parentCode.startsWith(current.getCode())) {
            throw new ServiceException("上级不能是当前类目或其子类目");
        }
        if (request.getName() != null && StringUtils.isBlank(request.getName())) {
            throw new ServiceException("术语类目名称不能为空");
        }
        if (Boolean.FALSE.equals(request.getValidFlag())) {
            checkNoTerms(current.getCode(), "禁用");
            categories.update(null, Wrappers.<DaTermCatDO>lambdaUpdate()
                    .likeRight(DaTermCatDO::getCode, current.getCode()).set(DaTermCatDO::getValidFlag, false));
        }
        if (!Objects.equals(parentId, current.getParentId())) {
            String newCode = nextCode(parentId, parentCode);
            moveSubtree(current.getCode(), newCode);
        }
        changes.setUpdatorId(userId);
        changes.setUpdateBy(userName);
        changes.setUpdateTime(new Date());
        return categories.updateById(changes);
    }

    private void moveSubtree(String oldPrefix, String newPrefix) {
        List<DaTermCatDO> subtree = categories.selectList(Wrappers.<DaTermCatDO>lambdaQuery()
                .likeRight(DaTermCatDO::getCode, oldPrefix));
        for (DaTermCatDO node : subtree) {
            String newCode = newPrefix + node.getCode().substring(oldPrefix.length());
            if (newCode.length() > 128) {
                throw new ServiceException("移动后术语类目编码过长");
            }
            categories.update(null, Wrappers.<DaTermCatDO>lambdaUpdate()
                    .eq(DaTermCatDO::getId, node.getId()).set(DaTermCatDO::getCode, newCode));
            terms.update(null, Wrappers.<DaTermDO>lambdaUpdate()
                    .eq(DaTermDO::getCatCode, node.getCode()).set(DaTermDO::getCatCode, newCode));
        }
    }

    private void checkNoTerms(String code, String operation) {
        if (terms.selectCount(Wrappers.<DaTermDO>lambdaQuery().likeRight(DaTermDO::getCatCode, code)) > 0) {
            throw new ServiceException("存在术语，不允许" + operation);
        }
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public int remove(List<Long> ids) {
        List<DaTermCatDO> selected = categories.selectBatchIds(ids);
        int removed = 0;
        for (DaTermCatDO category : selected) {
            checkNoTerms(category.getCode(), "删除");
            removed += categories.delete(Wrappers.<DaTermCatDO>lambdaQuery()
                    .likeRight(DaTermCatDO::getCode, category.getCode()));
        }
        return removed;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void importRows(List<DaTermCatRespVO> rows, boolean updateSupport, Long userId, String userName) {
        if (rows.isEmpty()) {
            throw new ServiceException("导入数据不能为空");
        }
        Map<Long, Long> importedIds = new HashMap<>();
        Set<Long> fileIds = new HashSet<>();
        for (DaTermCatRespVO row : rows) {
            if (row.getId() != null && !fileIds.add(row.getId())) {
                throw new ServiceException("导入文件包含重复的类目 ID：" + row.getId());
            }
        }
        if (!updateSupport && !fileIds.isEmpty() && !categories.selectBatchIds(fileIds).isEmpty()) {
            throw new ServiceException("导入文件中的术语类目 ID 已存在");
        }
        // Excel 行可以按显示顺序排序，先处理父类目，再将文件中的父 ID 对应到库中的 ID。
        List<DaTermCatRespVO> pending = new ArrayList<>(rows);
        while (!pending.isEmpty()) {
            int previousSize = pending.size();
            Iterator<DaTermCatRespVO> iterator = pending.iterator();
            while (iterator.hasNext()) {
                DaTermCatRespVO row = iterator.next();
                if (fileIds.contains(row.getParentId()) && !importedIds.containsKey(row.getParentId())) {
                    continue;
                }
                DaTermCatSaveReqVO request = BeanUtils.toBean(row, DaTermCatSaveReqVO.class);
                Long parentId = row.getParentId() == null ? 0L : row.getParentId();
                request.setParentId(importedIds.getOrDefault(parentId, parentId));
                Set<ConstraintViolation<DaTermCatSaveReqVO>> violations = validator.validate(request,
                        updateSupport ? DaTermCatSaveReqVO.Update.class : DaTermCatSaveReqVO.Create.class);
                if (!violations.isEmpty()) {
                    throw new ServiceException("术语类目导入失败：" + violations.iterator().next().getMessage());
                }
                Long id = row.getId();
                if (updateSupport) {
                    update(request, userId, userName);
                } else {
                    id = insert(request, row.getCode(), userId, userName);
                }
                if (row.getId() != null) {
                    importedIds.put(row.getId(), id);
                }
                iterator.remove();
            }
            if (pending.size() == previousSize) {
                throw new ServiceException("导入文件的上级类目存在循环引用");
            }
        }
    }
}
