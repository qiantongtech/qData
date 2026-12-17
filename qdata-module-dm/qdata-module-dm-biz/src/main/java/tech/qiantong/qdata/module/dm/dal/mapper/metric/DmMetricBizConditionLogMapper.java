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

package tech.qiantong.qdata.module.dm.dal.mapper.metric;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/** 指标-业务限定-日志 Mapper */
public interface DmMetricBizConditionLogMapper extends BaseMapperX<DmMetricBizConditionLogDO> {
    /**
     * 按业务归属及筛选条件查询历史记录，固定按版本号倒序。
     *
     * @param reqVO 分页和筛选参数
     * @return 历史版本分页结果
     */
    default PageResult<DmMetricBizConditionLogDO> selectPage(DmMetricBizConditionLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DmMetricBizConditionLogDO>()
                .eqIfPresent(DmMetricBizConditionLogDO::getBizConditionId, reqVO.getBizConditionId())
                .eqIfPresent(DmMetricBizConditionLogDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricBizConditionLogDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricBizConditionLogDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricBizConditionLogDO::getUpdateType, reqVO.getUpdateType())
                .eqIfPresent(DmMetricBizConditionLogDO::getValidFlag, reqVO.getValidFlag())
                .orderByDesc(DmMetricBizConditionLogDO::getVersion));
    }
}
