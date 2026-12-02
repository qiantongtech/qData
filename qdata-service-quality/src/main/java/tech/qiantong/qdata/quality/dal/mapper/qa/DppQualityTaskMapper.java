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

package tech.qiantong.qdata.quality.dal.mapper.qa;

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskPageReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityTaskDO;

import java.util.Arrays;

/**
 * Data quality task Mapper interface
 *
 * @author Chaos
 * @date 2025-07-21
 */
public interface DppQualityTaskMapper extends BaseMapperX<DppQualityTaskDO> {

    default PageResult<DppQualityTaskDO> selectPage(DppQualityTaskPageReqVO reqVO) {
        MPJLambdaWrapperX<DppQualityTaskDO> lambdaWrapperX = new MPJLambdaWrapperX<>();
        lambdaWrapperX.selectAll(DppQualityTaskDO.class)
                .select("(SELECT COUNT (*) FROM DPP_QUALITY_TASK_OBJ o WHERE o.TASK_ID = t.ID ) taskObjNum")
                .select("(SELECT COUNT (*) FROM DPP_QUALITY_TASK_EVALUATE e WHERE e.TASK_ID = t.ID ) taskEvaluateNum");
        lambdaWrapperX.likeIfPresent(DppQualityTaskDO::getTaskName, reqVO.getTaskName())
                .eqIfPresent(DppQualityTaskDO::getCatCode, reqVO.getCatCode())
                .eqIfPresent(DppQualityTaskDO::getContact, reqVO.getContact())
                .eqIfPresent(DppQualityTaskDO::getContactId, reqVO.getContactId())
                .eqIfPresent(DppQualityTaskDO::getContactNumber, reqVO.getContactNumber())
                .eqIfPresent(DppQualityTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DppQualityTaskDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DppQualityTaskDO::getPriority, reqVO.getPriority())
                .eqIfPresent(DppQualityTaskDO::getWorkerGroup, reqVO.getWorkerGroup())
                .eqIfPresent(DppQualityTaskDO::getRetryTimes, reqVO.getRetryTimes())
                .eqIfPresent(DppQualityTaskDO::getRetryInterval, reqVO.getRetryInterval())
                .eqIfPresent(DppQualityTaskDO::getDelayTime, reqVO.getDelayTime())
                .eqIfPresent(DppQualityTaskDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add an exact matching condition for name (name = '<name>')
                // .likeIfPresent(DppQualityTaskDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);

        // Construct dynamic query conditions
        return selectPage(reqVO, lambdaWrapperX);
    }
}
