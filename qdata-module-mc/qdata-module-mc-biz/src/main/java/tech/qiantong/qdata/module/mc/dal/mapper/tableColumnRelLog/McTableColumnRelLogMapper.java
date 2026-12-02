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

package tech.qiantong.qdata.module.mc.dal.mapper.tableColumnRelLog;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mc.controller.admin.tableColumnRelLog.vo.McTableColumnRelLogPageReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.tableColumnRelLog.McTableColumnRelLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Metadata database and information and field information relationship - Log Mapper interface
 *
 * @author qdata
 * @date 2026-03-10
 */
public interface McTableColumnRelLogMapper extends BaseMapperX<McTableColumnRelLogDO> {

    default PageResult<McTableColumnRelLogDO> selectPage(McTableColumnRelLogPageReqVO reqVO) {
        // Define the sorting field (prevent SQL injection, consistent with the database field name)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Construct dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<McTableColumnRelLogDO>()
                .eqIfPresent(McTableColumnRelLogDO::getDataType, reqVO.getDataType())
                .eqIfPresent(McTableColumnRelLogDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(McTableColumnRelLogDO::getDbId, reqVO.getDbId())
                .eqIfPresent(McTableColumnRelLogDO::getDbVersion, reqVO.getDbVersion())
                .eqIfPresent(McTableColumnRelLogDO::getTableId, reqVO.getTableId())
                .eqIfPresent(McTableColumnRelLogDO::getTableVersion, reqVO.getTableVersion())
                .eqIfPresent(McTableColumnRelLogDO::getColumnId, reqVO.getColumnId())
                .eqIfPresent(McTableColumnRelLogDO::getColumnVersion, reqVO.getColumnVersion())
                .eqIfPresent(McTableColumnRelLogDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(McTableColumnRelLogDO::getDescription, reqVO.getDescription())
                // If reqVO.getName() is not empty, add an exact matching condition for name (name = '<name>')
                // .likeIfPresent(McTableColumnRelLogDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
