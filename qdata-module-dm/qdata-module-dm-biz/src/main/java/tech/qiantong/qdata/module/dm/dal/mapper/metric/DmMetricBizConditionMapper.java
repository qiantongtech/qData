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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 指标-业务限定Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmMetricBizConditionMapper extends BaseMapperX<DmMetricBizConditionDO> {

    default PageResult<DmMetricBizConditionRespVO> selectPage(DmMetricBizConditionPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmMetricBizConditionDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmMetricBizConditionDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmDataSectionDO::getIcon, "dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .selectAs(DmEntityDO::getName, "entityName")
                .selectAs(DmModelDO::getTableNameNotation, "tableNameNotation")
                .selectAs(DmModelDO::getModelComment, "modelComment")
                .select("u.NICK_NAME AS ownerUserName")
                .select("COALESCE(cu.PHONENUMBER, cb.PHONENUMBER) AS createUserContactNumber")
                .select("COALESCE(uu.PHONENUMBER, ub.PHONENUMBER) AS updateUserContactNumber");
        wrapper.leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmMetricBizConditionDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmMetricBizConditionDO::getThemeDomainId)
                .leftJoin(DmModelDO.class, DmModelDO::getId, DmMetricBizConditionDO::getModelId)
                .leftJoin(DmEntityDO.class, DmEntityDO::getId, DmMetricBizConditionDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cb ON t.CREATOR_ID IS NULL AND t.CREATE_BY = cb.NICK_NAME AND cb.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER uu ON t.UPDATER_ID = uu.USER_ID AND uu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER ub ON t.UPDATER_ID IS NULL AND t.UPDATE_BY = ub.NICK_NAME AND ub.DEL_FLAG = '0'");
        wrapper.likeRight(org.apache.commons.lang3.StringUtils.isNotBlank(reqVO.getThemeDomainCode()),
                DmMetricBizConditionDO::getThemeDomainCode, reqVO.getThemeDomainCode());
        wrapper.eqIfPresent(DmMetricBizConditionDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricBizConditionDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricBizConditionDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricBizConditionDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmMetricBizConditionDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmMetricBizConditionDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmMetricBizConditionDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmMetricBizConditionDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmMetricBizConditionDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmMetricBizConditionDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmMetricBizConditionDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmMetricBizConditionDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmMetricBizConditionDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmMetricBizConditionDO::getConfigurationType, reqVO.getConfigurationType())
                .eqIfPresent(DmMetricBizConditionDO::getComputationalLogicWay, reqVO.getComputationalLogicWay())
                .eqIfPresent(DmMetricBizConditionDO::getComputationalLogic, reqVO.getComputationalLogic())
                .eqIfPresent(DmMetricBizConditionDO::getDateColumnId, reqVO.getDateColumnId())
                .eqIfPresent(DmMetricBizConditionDO::getDateColumn, reqVO.getDateColumn())
                .eqIfPresent(DmMetricBizConditionDO::getDateFormat, reqVO.getDateFormat())
                .eqIfPresent(DmMetricBizConditionDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DmMetricBizConditionDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricBizConditionDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmMetricBizConditionDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);
        return selectJoinPage(reqVO, DmMetricBizConditionRespVO.class, wrapper);
    }

    default DmMetricBizConditionRespVO selectDetailById(Long id) {
        MPJLambdaWrapperX<DmMetricBizConditionDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmMetricBizConditionDO.class)
                .selectAs(DmDataSectionDO::getName, "dataSectionName")
                .selectAs(DmDataSectionDO::getIcon, "dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName, "themeDomainName")
                .selectAs(DmEntityDO::getName, "entityName")
                .selectAs(DmModelDO::getTableNameNotation, "tableNameNotation")
                .selectAs(DmModelDO::getModelComment, "modelComment")
                .select("u.NICK_NAME AS ownerUserName")
                .select("COALESCE(cu.PHONENUMBER, cb.PHONENUMBER) AS createUserContactNumber")
                .select("COALESCE(uu.PHONENUMBER, ub.PHONENUMBER) AS updateUserContactNumber");
        wrapper.leftJoin(DmDataSectionDO.class, DmDataSectionDO::getId, DmMetricBizConditionDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, DmThemeDomainDO::getId, DmMetricBizConditionDO::getThemeDomainId)
                .leftJoin(DmModelDO.class, DmModelDO::getId, DmMetricBizConditionDO::getModelId)
                .leftJoin(DmEntityDO.class, DmEntityDO::getId, DmMetricBizConditionDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cb ON t.CREATOR_ID IS NULL AND t.CREATE_BY = cb.NICK_NAME AND cb.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER uu ON t.UPDATER_ID = uu.USER_ID AND uu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER ub ON t.UPDATER_ID IS NULL AND t.UPDATE_BY = ub.NICK_NAME AND ub.DEL_FLAG = '0'");
        wrapper.eq(DmMetricBizConditionDO::getId, id);
        return selectJoinOne(DmMetricBizConditionRespVO.class, wrapper);
    }
}
