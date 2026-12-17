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
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmMetricDerivedBizConditionRelLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedBizConditionRelLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 指标-派生指标业务限定关联关系-日志Mapper接口
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
public interface DmMetricDerivedBizConditionRelLogMapper extends BaseMapperX<DmMetricDerivedBizConditionRelLogDO> {

    default PageResult<DmMetricDerivedBizConditionRelLogDO> selectPage(DmMetricDerivedBizConditionRelLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmMetricDerivedBizConditionRelLogDO>()
                .eqIfPresent(DmMetricDerivedBizConditionRelLogDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmMetricDerivedBizConditionRelLogDO::getDerivedId, reqVO.getDerivedId())
                .eqIfPresent(DmMetricDerivedBizConditionRelLogDO::getBizConditionId, reqVO.getBizConditionId())
                .eqIfPresent(DmMetricDerivedBizConditionRelLogDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricDerivedBizConditionRelLogDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmMetricDerivedBizConditionRelLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
