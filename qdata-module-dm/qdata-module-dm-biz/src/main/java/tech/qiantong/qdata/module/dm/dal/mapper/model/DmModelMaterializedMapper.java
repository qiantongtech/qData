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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelMaterializedPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.*;

/**
 * 物化模型记录Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmModelMaterializedMapper extends BaseMapperX<DmModelMaterializedDO> {

    default List<DmModelMaterializedDO> selectByModelIdsNewestFirst(Collection<Long> modelIds) {
        return selectList(new LambdaQueryWrapper<DmModelMaterializedDO>()
                .in(DmModelMaterializedDO::getModelId, modelIds)
                .orderByDesc(DmModelMaterializedDO::getCreateTime, DmModelMaterializedDO::getId));
    }

    default PageResult<DmModelMaterializedDO> selectPage(DmModelMaterializedPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmModelMaterializedDO>()
                .likeIfPresent(DmModelMaterializedDO::getModelName, reqVO.getModelName())
                .eqIfPresent(DmModelMaterializedDO::getModelAlias, reqVO.getModelAlias())
                .eqIfPresent(DmModelMaterializedDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmModelMaterializedDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DmModelMaterializedDO::getMessage, reqVO.getMessage())
                .eqIfPresent(DmModelMaterializedDO::getSqlCommand, reqVO.getSqlCommand())
                .eqIfPresent(DmModelMaterializedDO::getDatasourceId, reqVO.getDatasourceId())
                .eqIfPresent(DmModelMaterializedDO::getDatasourceType, reqVO.getDatasourceType())
                .likeIfPresent(DmModelMaterializedDO::getDatasourceName, reqVO.getDatasourceName())
                .eqIfPresent(DmModelMaterializedDO::getAssetId, reqVO.getAssetId())
                .eqIfPresent(DmModelMaterializedDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmModelMaterializedDO::getReleaseMode, reqVO.getReleaseMode())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmModelMaterializedDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
