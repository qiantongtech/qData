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
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 业务实体-日志Mapper接口
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
public interface DmEntityLogMapper extends BaseMapperX<DmEntityLogDO> {

    default PageResult<DmEntityLogDO> selectPage(DmEntityLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmEntityLogDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmEntityLogDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmEntityLogDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmEntityLogDO::getThemeDomainId);
        wrapper
                .eqIfPresent(DmEntityLogDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmEntityLogDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmEntityLogDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmEntityLogDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmEntityLogDO::getThemeDomainCode, reqVO.getThemeDomainCode())
                .likeIfPresent(DmEntityLogDO::getName, reqVO.getName())
                .likeIfPresent(DmEntityLogDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmEntityLogDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmEntityLogDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmEntityLogDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmEntityLogDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmEntityLogDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmEntityLogDO::getParentEntityId, reqVO.getParentEntityId())
                .eqIfPresent(DmEntityLogDO::getRelEntityId, reqVO.getRelEntityId())
                .eqIfPresent(DmEntityLogDO::getBeforeEntityId, reqVO.getBeforeEntityId())
                .eqIfPresent(DmEntityLogDO::getUpdateType, reqVO.getUpdateType())
                .eqIfPresent(DmEntityLogDO::getUpdateMsg, reqVO.getUpdateMsg())
                .eqIfPresent(DmEntityLogDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmEntityLogDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmEntityLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);
        return selectJoinPage(reqVO, DmEntityLogDO.class, wrapper);
    }

    default List<DmEntityLogDO> selectListByEntityIdWithNames(Long entityId) {
        MPJLambdaWrapperX<DmEntityLogDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmEntityLogDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmEntityLogDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmEntityLogDO::getThemeDomainId)
                .eq(DmEntityLogDO::getEntityId, entityId)
                .orderByDesc(DmEntityLogDO::getVersion)
                .orderByDesc(DmEntityLogDO::getId);
        return selectJoinList(DmEntityLogDO.class, wrapper);
    }
}
