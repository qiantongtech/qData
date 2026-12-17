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

package tech.qiantong.qdata.module.mdm.dal.mapper.push;

import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceDO;

import java.util.Arrays;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Set;

import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstancePageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 主数据推送-实例Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmPushInstanceMapper extends BaseMapperX<MdmPushInstanceDO> {

    default PageResult<MdmPushInstanceDO> selectPage(MdmPushInstancePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<MdmPushInstanceDO>()
                .eqIfPresent(MdmPushInstanceDO::getPushId, reqVO.getPushId())
                .eqIfPresent(MdmPushInstanceDO::getModelId, reqVO.getModelId())
                .likeIfPresent(MdmPushInstanceDO::getModelCode, reqVO.getModelCode())
                .eqIfPresent(MdmPushInstanceDO::getTriggerType, reqVO.getTriggerType())
                .eqIfPresent(MdmPushInstanceDO::getPushScope, reqVO.getPushScope())
                .eqIfPresent(MdmPushInstanceDO::getPushMode, reqVO.getPushMode())
                .eqIfPresent(MdmPushInstanceDO::getPushTime, reqVO.getPushTime())
                .eqIfPresent(MdmPushInstanceDO::getPushResult, reqVO.getPushResult())
                .eqIfPresent(MdmPushInstanceDO::getTotalCount, reqVO.getTotalCount())
                .eqIfPresent(MdmPushInstanceDO::getSuccessCount, reqVO.getSuccessCount())
                .eqIfPresent(MdmPushInstanceDO::getFailCount, reqVO.getFailCount())
                .eqIfPresent(MdmPushInstanceDO::getFailCause, reqVO.getFailCause())
                .eqIfPresent(MdmPushInstanceDO::getRetryTimes, reqVO.getRetryTimes())
                .eqIfPresent(MdmPushInstanceDO::getPushForwardDataId, reqVO.getPushForwardDataId())
                .eqIfPresent(MdmPushInstanceDO::getPushForwardMsg, reqVO.getPushForwardMsg())
                .eqIfPresent(MdmPushInstanceDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(MdmPushInstanceDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(MdmPushInstanceDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
