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

package tech.qiantong.qdata.module.da.dal.mapper.assetchild.audit;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.audit.vo.DaAssetAuditSchedulePageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.audit.DaAssetAuditScheduleDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Asset Audit Schedule Mapper Interface
 *
 * @author qdata
 * @date 2025-05-09
 */
public interface DaAssetAuditScheduleMapper extends BaseMapperX<DaAssetAuditScheduleDO> {

    default PageResult<DaAssetAuditScheduleDO> selectPage(DaAssetAuditSchedulePageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DaAssetAuditScheduleDO>()
                .eqIfPresent(DaAssetAuditScheduleDO::getAssetId, reqVO.getAssetId())
                .eqIfPresent(DaAssetAuditScheduleDO::getScheduleFlag, reqVO.getScheduleFlag())
                .eqIfPresent(DaAssetAuditScheduleDO::getCronExpression, reqVO.getCronExpression())
                .eqIfPresent(DaAssetAuditScheduleDO::getNodeId, reqVO.getNodeId())
                .eqIfPresent(DaAssetAuditScheduleDO::getNodeCode, reqVO.getNodeCode())
                .eqIfPresent(DaAssetAuditScheduleDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(DaAssetAuditScheduleDO::getTaskCode, reqVO.getTaskCode())
                .eqIfPresent(DaAssetAuditScheduleDO::getSystemJobId, reqVO.getSystemJobId())
                .eqIfPresent(DaAssetAuditScheduleDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(DaAssetAuditScheduleDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
