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

package tech.qiantong.qdata.module.da.dal.mapper.assetchild.api;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.api.vo.DaAssetApiParamPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.api.DaAssetApiParamDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Asset - External API - Parameter Mapper Interface
 *
 * @author qdata
 * @date 2025-04-14
 */
public interface DaAssetApiParamMapper extends BaseMapperX<DaAssetApiParamDO> {

    default PageResult<DaAssetApiParamDO> selectPage(DaAssetApiParamPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DaAssetApiParamDO>()
                .eqIfPresent(DaAssetApiParamDO::getApiId, reqVO.getApiId())
                .eqIfPresent(DaAssetApiParamDO::getParentId, reqVO.getParentId())
                .likeIfPresent(DaAssetApiParamDO::getName, reqVO.getName())
                .eqIfPresent(DaAssetApiParamDO::getType, reqVO.getType())
                .eqIfPresent(DaAssetApiParamDO::getRequestFlag, reqVO.getRequestFlag())
                .eqIfPresent(DaAssetApiParamDO::getColumnType, reqVO.getColumnType())
                .eqIfPresent(DaAssetApiParamDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(DaAssetApiParamDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

    void removeThemeRelByAssetApiId(Long id);
}
