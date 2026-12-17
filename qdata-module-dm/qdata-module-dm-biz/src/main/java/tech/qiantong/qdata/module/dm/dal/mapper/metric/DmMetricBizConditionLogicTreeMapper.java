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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreePageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogicTreeDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-业务限定-计算逻辑-组合计算Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmMetricBizConditionLogicTreeMapper extends BaseMapperX<DmMetricBizConditionLogicTreeDO> {

    /** 只查询其他未删除业务限定对基础限定的引用，自身子配置不属于下游依赖。 */
    default List<Long> selectDownstreamReferencedBizConditionIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        MPJLambdaWrapperX<DmMetricBizConditionLogicTreeDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.distinct()
                .select(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId)
                .innerJoin(DmMetricBizConditionDO.class, on -> on
                        .eq(DmMetricBizConditionDO::getId, DmMetricBizConditionLogicTreeDO::getBizConditionId)
                        .ne(DmMetricBizConditionLogicTreeDO::getBizConditionId,
                                DmMetricBizConditionLogicTreeDO::getBaseBizConditionId))
                .eq(DmMetricBizConditionDO::getDelFlag, false)
                .in(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId, ids);
        // 主表的 @TableLogic 自动排除已删除的逻辑树节点。
        return selectJoinList(DmMetricBizConditionLogicTreeDO.class, wrapper).stream()
                .map(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId)
                .collect(Collectors.toList());
    }

    default Set<Long> selectReferencedBizConditionIds(Collection<Long> ids) {
        Set<Long> result = selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmMetricBizConditionLogicTreeDO>()
                .select(DmMetricBizConditionLogicTreeDO::getBizConditionId)
                .in(DmMetricBizConditionLogicTreeDO::getBizConditionId, ids)).stream()
                .map(DmMetricBizConditionLogicTreeDO::getBizConditionId).collect(Collectors.toSet());
        result.addAll(selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmMetricBizConditionLogicTreeDO>()
                .select(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId)
                .in(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId, ids)).stream()
                .map(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId).collect(Collectors.toSet()));
        return result;
    }

    default PageResult<DmMetricBizConditionLogicTreeDO> selectPage(DmMetricBizConditionLogicTreePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmMetricBizConditionLogicTreeDO>()
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getParentId, reqVO.getParentId())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getBizConditionId, reqVO.getBizConditionId())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getSegmentLogicId, reqVO.getSegmentLogicId())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getType, reqVO.getType())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getRelation, reqVO.getRelation())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getOperator, reqVO.getOperator())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getBaseBizConditionId, reqVO.getBaseBizConditionId())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricBizConditionLogicTreeDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmMetricBizConditionLogicTreeDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
