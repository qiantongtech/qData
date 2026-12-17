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

package tech.qiantong.qdata.module.dpp.dal.mapper.etl;

import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlSchedulerDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Data Integration Scheduler Info Mapper
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface DppEtlSchedulerMapper extends BaseMapperX<DppEtlSchedulerDO> {

    default PageResult<DppEtlSchedulerDO> selectPage(DppEtlSchedulerPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DppEtlSchedulerDO>()
                .eqIfPresent(DppEtlSchedulerDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(DppEtlSchedulerDO::getTaskCode, reqVO.getTaskCode())
                .eqIfPresent(DppEtlSchedulerDO::getStartTime, reqVO.getStartTime())
                .eqIfPresent(DppEtlSchedulerDO::getEndTime, reqVO.getEndTime())
                .eqIfPresent(DppEtlSchedulerDO::getTimezoneId, reqVO.getTimezoneId())
                .eqIfPresent(DppEtlSchedulerDO::getCronExpression, reqVO.getCronExpression())
                .eqIfPresent(DppEtlSchedulerDO::getFailureStrategy, reqVO.getFailureStrategy())
                .eqIfPresent(DppEtlSchedulerDO::getDsId, reqVO.getDsId())
                .eqIfPresent(DppEtlSchedulerDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact name match condition (name = '<name>')
                // .likeIfPresent(DppEtlSchedulerDO::getName, reqVO.getName())
                // Order by createTime descending
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
