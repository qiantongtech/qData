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
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 指标-派生指标-日志Mapper接口
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
public interface DmMetricDerivedLogMapper extends BaseMapperX<DmMetricDerivedLogDO> {

    default PageResult<DmMetricDerivedLogDO> selectPage(DmMetricDerivedLogPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "version", "create_time", "update_time"));

        // 构造动态查询条件
        LambdaQueryWrapperX<DmMetricDerivedLogDO> wrapper = new LambdaQueryWrapperX<DmMetricDerivedLogDO>()
                .eqIfPresent(DmMetricDerivedLogDO::getDerivedId, reqVO.getDerivedId())
                .eqIfPresent(DmMetricDerivedLogDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricDerivedLogDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricDerivedLogDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricDerivedLogDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmMetricDerivedLogDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmMetricDerivedLogDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .eqIfPresent(DmMetricDerivedLogDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmMetricDerivedLogDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmMetricDerivedLogDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmMetricDerivedLogDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmMetricDerivedLogDO::getAtomicId, reqVO.getAtomicId())
                .eqIfPresent(DmMetricDerivedLogDO::getStatisticPeriod, reqVO.getStatisticPeriod())
                .eqIfPresent(DmMetricDerivedLogDO::getDataType, reqVO.getDataType())
                .eqIfPresent(DmMetricDerivedLogDO::getUnitTypeId, reqVO.getUnitTypeId())
                .eqIfPresent(DmMetricDerivedLogDO::getUnitTypeCode, reqVO.getUnitTypeCode())
                .eqIfPresent(DmMetricDerivedLogDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(DmMetricDerivedLogDO::getUnitCode, reqVO.getUnitCode())
                .likeIfPresent(DmMetricDerivedLogDO::getUnitName, reqVO.getUnitName())
                .eqIfPresent(DmMetricDerivedLogDO::getCaliber, reqVO.getCaliber())
                .eqIfPresent(DmMetricDerivedLogDO::getUpdateType, reqVO.getUpdateType())
                .eqIfPresent(DmMetricDerivedLogDO::getUpdateMsg, reqVO.getUpdateMsg())
                .eqIfPresent(DmMetricDerivedLogDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricDerivedLogDO::getDescription, reqVO.getDescription());
        // 默认排序与请求排序分开处理，避免last拼接的排序与原生排序重复。
        if (StringUtils.isBlank(reqVO.getOrderByColumn())) {
            wrapper.orderByDesc(DmMetricDerivedLogDO::getVersion)
                    .orderByDesc(DmMetricDerivedLogDO::getId);
        } else {
            wrapper.orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);
        }
        return selectPage(reqVO, wrapper);
    }
}
