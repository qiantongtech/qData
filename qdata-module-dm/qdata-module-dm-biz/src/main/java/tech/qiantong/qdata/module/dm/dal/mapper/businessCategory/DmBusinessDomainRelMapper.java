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

package tech.qiantong.qdata.module.dm.dal.mapper.businessCategory;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.businessCategory.DmBusinessDomainRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Business Category Domain Relation Mapper Interface
 *
 * @author qdata
 * @date 2026-04-12
 */
public interface DmBusinessDomainRelMapper extends BaseMapperX<DmBusinessDomainRelDO> {

    default PageResult<DmBusinessDomainRelDO> selectPage(DmBusinessDomainRelPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DmBusinessDomainRelDO>()
                .eqIfPresent(DmBusinessDomainRelDO::getBusinessCategoryId, reqVO.getBusinessCategoryId())
                .eqIfPresent(DmBusinessDomainRelDO::getDataDomainId, reqVO.getDataDomainId())
                .likeIfPresent(DmBusinessDomainRelDO::getBusinessCategoryName, reqVO.getBusinessCategoryName())
                .likeIfPresent(DmBusinessDomainRelDO::getDataDomainName, reqVO.getDataDomainName())
                .eqIfPresent(DmBusinessDomainRelDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(DmBusinessDomainRelDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmBusinessDomainRelDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DmBusinessDomainRelDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add an exact match condition for name (name = '<name>')
                // .likeIfPresent(DmBusinessDomainRelDO::getName, reqVO.getName())
                // Sort by createTime descending
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
