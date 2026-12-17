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

package tech.qiantong.qdata.module.dpp.dal.mapper.instance;

import tech.qiantong.qdata.module.dpp.dal.dataobject.instance.DppTaskInstanceStatDO;
import java.util.Arrays;
import java.util.List;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dpp.controller.admin.instance.vo.DppTaskInstanceStatPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 任务实例统计Mapper接口
 *
 * @author qdata
 * @date 2026-08-24
 */
public interface DppTaskInstanceStatMapper extends BaseMapperX<DppTaskInstanceStatDO> {

    default List<DppTaskInstanceStatDO> selectByInstanceId(String instanceId) {
        return selectList(new LambdaQueryWrapperX<DppTaskInstanceStatDO>()
                .eq(DppTaskInstanceStatDO::getInstanceId, instanceId)
                .orderByAsc(DppTaskInstanceStatDO::getId));
    }

    default PageResult<DppTaskInstanceStatDO> selectPage(DppTaskInstanceStatPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DppTaskInstanceStatDO>()
                .eqIfPresent(DppTaskInstanceStatDO::getProjectId, reqVO.getProjectId())
                .likeIfPresent(DppTaskInstanceStatDO::getProjectName, reqVO.getProjectName())
                .eqIfPresent(DppTaskInstanceStatDO::getTaskId, reqVO.getTaskId())
                .likeIfPresent(DppTaskInstanceStatDO::getTaskName, reqVO.getTaskName())
                .eqIfPresent(DppTaskInstanceStatDO::getTaskType, reqVO.getTaskType())
                .eqIfPresent(DppTaskInstanceStatDO::getInstanceId, reqVO.getInstanceId())
                .eqIfPresent(DppTaskInstanceStatDO::getStartTime, reqVO.getStartTime())
                .eqIfPresent(DppTaskInstanceStatDO::getEndTime, reqVO.getEndTime())
                .eqIfPresent(DppTaskInstanceStatDO::getDuration, reqVO.getDuration())
                .eqIfPresent(DppTaskInstanceStatDO::getExecuteEngine, reqVO.getExecuteEngine())
                .eqIfPresent(DppTaskInstanceStatDO::getScheduler, reqVO.getScheduler())
                .eqIfPresent(DppTaskInstanceStatDO::getTriggerType, reqVO.getTriggerType())
                .eqIfPresent(DppTaskInstanceStatDO::getReadCount, reqVO.getReadCount())
                .eqIfPresent(DppTaskInstanceStatDO::getWriteCount, reqVO.getWriteCount())
                .eqIfPresent(DppTaskInstanceStatDO::getExecutorId, reqVO.getExecutorId())
                .likeIfPresent(DppTaskInstanceStatDO::getExecutorName, reqVO.getExecutorName())
                .eqIfPresent(DppTaskInstanceStatDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DppTaskInstanceStatDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DppTaskInstanceStatDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
