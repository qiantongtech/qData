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

package tech.qiantong.qdata.module.da.dal.mapper.discovery;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.discovery.vo.DaDiscoveryColumnPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.discovery.DaDiscoveryColumnDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Discovery Column Mapper Interface
 *
 * @author qdata
 * @date 2025-02-11
 */
public interface DaDiscoveryColumnMapper extends BaseMapperX<DaDiscoveryColumnDO> {

    default PageResult<DaDiscoveryColumnDO> selectPage(DaDiscoveryColumnPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DaDiscoveryColumnDO>()
                .eqIfPresent(DaDiscoveryColumnDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(DaDiscoveryColumnDO::getTableId, reqVO.getTableId())
                .likeIfPresent(DaDiscoveryColumnDO::getColumnName, reqVO.getColumnName())
                .eqIfPresent(DaDiscoveryColumnDO::getColumnComment, reqVO.getColumnComment())
                .eqIfPresent(DaDiscoveryColumnDO::getColumnType, reqVO.getColumnType())
                .eqIfPresent(DaDiscoveryColumnDO::getColumnLength, reqVO.getColumnLength())
                .eqIfPresent(DaDiscoveryColumnDO::getColumnScale, reqVO.getColumnScale())
                .eqIfPresent(DaDiscoveryColumnDO::getNullableFlag, reqVO.getNullableFlag())
                .eqIfPresent(DaDiscoveryColumnDO::getPkFlag, reqVO.getPkFlag())
                .eqIfPresent(DaDiscoveryColumnDO::getDefaultValue, reqVO.getDefaultValue())
                .eqIfPresent(DaDiscoveryColumnDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(DaDiscoveryColumnDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
