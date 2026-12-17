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

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 指标-原子指标Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmMetricAtomicMapper extends BaseMapperX<DmMetricAtomicDO> {

    default PageResult<DmMetricAtomicRespVO> selectPage(DmMetricAtomicPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmMetricAtomicDO> lambdaWrapper = new MPJLambdaWrapperX();
        //查询字段数量
        lambdaWrapper
                .selectAs(DmDataSectionDO::getName,"dataSectionName")
                .selectAs(DmDataSectionDO::getIcon,"dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName,"themeDomainName")
                .selectAs(DmEntityDO::getName,"entityName")
                .selectAs(DmEntityDO::getEngName,"entityEngName")
                .selectAs(DmModelDO::getModelName,"modelName")
                .selectAs(DmModelDO::getModelComment,"modelComment")
                .select("(SELECT COUNT(dmd.id) FROM DM_METRIC_DERIVED dmd WHERE dmd.ATOMIC_ID = t.id AND dmd.DEL_FLAG = '0') AS metricDerivedCount")
                .select("COALESCE(cu.PHONENUMBER, cb.PHONENUMBER) AS createUserContactNumber");

        lambdaWrapper.leftJoin(DmDataSectionDO.class,  DmDataSectionDO::getId, DmMetricAtomicDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class,  DmThemeDomainDO::getId, DmMetricAtomicDO::getThemeDomainId)
                .leftJoin(DmModelDO.class,  DmModelDO::getId, DmMetricAtomicDO::getModelId)
                .leftJoin(DmEntityDO.class,  DmEntityDO::getId, DmMetricAtomicDO::getEntityId)
                .leftJoin("SYSTEM_USER cu on t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cb on t.CREATOR_ID IS NULL AND t.CREATE_BY = cb.NICK_NAME AND cb.DEL_FLAG = '0'");

        if (StringUtils.isNotBlank(reqVO.getKeywords())) {
            lambdaWrapper.and(w -> w.like(DmMetricAtomicDO::getName, reqVO.getKeywords())
                    .or(x -> x.like(DmMetricAtomicDO::getEngName, reqVO.getKeywords())));
        }

        lambdaWrapper.likeRight(StringUtils.isNotBlank(reqVO.getThemeDomainCode()),DmMetricAtomicDO::getThemeDomainCode, reqVO.getThemeDomainCode());

        // 构造动态查询条件
        lambdaWrapper.selectAll(DmMetricAtomicDO.class)
                .eqIfPresent(DmMetricAtomicDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricAtomicDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricAtomicDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricAtomicDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmMetricAtomicDO::getThemeDomainId, reqVO.getThemeDomainId())
                .eqIfPresent(DmMetricAtomicDO::getEntityType, reqVO.getEntityType())
                .eqIfPresent(DmMetricAtomicDO::getObjType, reqVO.getObjType())
                .eqIfPresent(DmMetricAtomicDO::getBusinessType, reqVO.getBusinessType())
                .eqIfPresent(DmMetricAtomicDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmMetricAtomicDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmMetricAtomicDO::getOwnerUserContactNumber, reqVO.getOwnerUserContactNumber())
                .eqIfPresent(DmMetricAtomicDO::getDataTimeliness, reqVO.getDataTimeliness())
                .eqIfPresent(DmMetricAtomicDO::getModelId, reqVO.getModelId())
                .eqIfPresent(DmMetricAtomicDO::getAggregateFun, reqVO.getAggregateFun())
                .eqIfPresent(DmMetricAtomicDO::getCalculateColumnId, reqVO.getCalculateColumnId())
                .eqIfPresent(DmMetricAtomicDO::getCalculateColumn, reqVO.getCalculateColumn())
                .eqIfPresent(DmMetricAtomicDO::getExoression, reqVO.getExoression())
                .eqIfPresent(DmMetricAtomicDO::getTimeColumnId, reqVO.getTimeColumnId())
                .eqIfPresent(DmMetricAtomicDO::getTimeColumn, reqVO.getTimeColumn())
                .eqIfPresent(DmMetricAtomicDO::getDataType, reqVO.getDataType())
                .eqIfPresent(DmMetricAtomicDO::getUnitTypeId, reqVO.getUnitTypeId())
                .eqIfPresent(DmMetricAtomicDO::getUnitTypeCode, reqVO.getUnitTypeCode())
                .eqIfPresent(DmMetricAtomicDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(DmMetricAtomicDO::getUnitCode, reqVO.getUnitCode())
                .likeIfPresent(DmMetricAtomicDO::getUnitName, reqVO.getUnitName())
                .eqIfPresent(DmMetricAtomicDO::getCaliber, reqVO.getCaliber())
                .eqIfPresent(DmMetricAtomicDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmMetricAtomicDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmMetricAtomicDO::getValidFlag, reqVO.getValidFlag())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmMetricAtomicDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                                                                            .split(",")) : null);

        // 构造动态查询条件
        return selectJoinPage(reqVO, DmMetricAtomicRespVO.class, lambdaWrapper);
    }
}
