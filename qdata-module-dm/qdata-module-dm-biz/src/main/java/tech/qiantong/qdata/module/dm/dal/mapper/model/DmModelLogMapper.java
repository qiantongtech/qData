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

package tech.qiantong.qdata.module.dm.dal.mapper.model;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 逻辑模型-日志Mapper接口
 *
 * @author FXB
 * @date 2026-10-12
 */
public interface DmModelLogMapper extends BaseMapperX<DmModelLogDO> {

    default PageResult<DmModelLogDO> selectPage(DmModelLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmModelLogDO>()
                .eqIfPresent(DmModelLogDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmModelLogDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmModelLogDO::getModelName, reqVO.getModelName())
                .eqIfPresent(DmModelLogDO::getModelComment, reqVO.getModelComment())
                .eqIfPresent(DmModelLogDO::getDatasourceId, reqVO.getDatasourceId())
                .eqIfPresent(DmModelLogDO::getDbType, reqVO.getDbType())
                .likeIfPresent(DmModelLogDO::getDbName, reqVO.getDbName())
                .likeIfPresent(DmModelLogDO::getSchemaName, reqVO.getSchemaName())
                .eqIfPresent(DmModelLogDO::getTableType, reqVO.getTableType())
                .eqIfPresent(DmModelLogDO::getSourceSystemId, reqVO.getSourceSystemId())
                .eqIfPresent(DmModelLogDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmModelLogDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmModelLogDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .eqIfPresent(DmModelLogDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmModelLogDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmModelLogDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmModelLogDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmModelLogDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmModelLogDO::getTableCase, reqVO.getTableCase())
                .eqIfPresent(DmModelLogDO::getContact, reqVO.getContact())
                .eqIfPresent(DmModelLogDO::getContactNumber, reqVO.getContactNumber())
                .eqIfPresent(DmModelLogDO::getTableNameNotation, reqVO.getTableNameNotation())
                .eqIfPresent(DmModelLogDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DmModelLogDO::getDocumentId, reqVO.getDocumentId())
                .eqIfPresent(DmModelLogDO::getColumnCount, reqVO.getColumnCount())
                .eqIfPresent(DmModelLogDO::getUpdateType, reqVO.getUpdateType())
                .eqIfPresent(DmModelLogDO::getUpdateMsg, reqVO.getUpdateMsg())
                .eqIfPresent(DmModelLogDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmModelLogDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmModelLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
