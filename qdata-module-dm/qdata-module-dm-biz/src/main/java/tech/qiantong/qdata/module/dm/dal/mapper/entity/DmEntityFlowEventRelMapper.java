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

package tech.qiantong.qdata.module.dm.dal.mapper.entity;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.*;

/**
 * 实体-流程事件关联关系Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmEntityFlowEventRelMapper extends BaseMapperX<DmEntityFlowEventRelDO> {

    /**
     * 查询指定事件已被哪些流程使用；编辑时排除当前流程自己的关系。
     */
    default List<DmEntityFlowEventRelDO> selectByEventEntityIds(Collection<Long> eventEntityIds,
                                                                Long excludeFlowEntityId) {
        if (eventEntityIds == null || eventEntityIds.isEmpty()) return Collections.emptyList();
        return selectList(new LambdaQueryWrapperX<DmEntityFlowEventRelDO>()
                .in(DmEntityFlowEventRelDO::getEventEntityId, eventEntityIds)
                .ne(excludeFlowEntityId != null, DmEntityFlowEventRelDO::getFlowEntityId, excludeFlowEntityId));
    }

    /** 查询所有被其他流程占用的事件，供前端禁用选项。 */
    default List<DmEntityFlowEventRelDO> selectUsedByOtherFlows(Long excludeFlowEntityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityFlowEventRelDO>()
                .ne(excludeFlowEntityId != null, DmEntityFlowEventRelDO::getFlowEntityId, excludeFlowEntityId));
    }

    /**
     * 按流程实体ID查询所有关联的事件（按 sortOrder 升序）
     */
    default List<DmEntityFlowEventRelDO> selectByFlowEntityId(Long flowEntityId) {
        return selectList(new LambdaQueryWrapperX<DmEntityFlowEventRelDO>()
                .eq(DmEntityFlowEventRelDO::getFlowEntityId, flowEntityId)
                .orderByAsc(DmEntityFlowEventRelDO::getSortOrder));
    }

    /** 批量查询流程包含的事件，供关系树组装使用。 */
    default List<DmEntityFlowEventRelDO> selectByFlowEntityIds(Collection<Long> flowEntityIds) {
        if (flowEntityIds == null || flowEntityIds.isEmpty()) return Collections.emptyList();
        return selectList(new LambdaQueryWrapperX<DmEntityFlowEventRelDO>()
                .in(DmEntityFlowEventRelDO::getFlowEntityId, flowEntityIds)
                .orderByAsc(DmEntityFlowEventRelDO::getFlowEntityId)
                .orderByAsc(DmEntityFlowEventRelDO::getSortOrder));
    }

    default PageResult<DmEntityFlowEventRelDO> selectPage(DmEntityFlowEventRelPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmEntityFlowEventRelDO>()
                .eqIfPresent(DmEntityFlowEventRelDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmEntityFlowEventRelDO::getFlowEntityId, reqVO.getFlowEntityId())
                .eqIfPresent(DmEntityFlowEventRelDO::getEventEntityId, reqVO.getEventEntityId())
                .eqIfPresent(DmEntityFlowEventRelDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(DmEntityFlowEventRelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmEntityFlowEventRelDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmEntityFlowEventRelDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
