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

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 逻辑模型属性信息Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmModelColumnMapper extends BaseMapperX<DmModelColumnDO> {

    default PageResult<DmModelColumnRespVO> selectPage(DmModelColumnPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        MPJLambdaWrapperX<DmModelColumnDO> lambdaWrapper = new MPJLambdaWrapperX();

        lambdaWrapper
                .selectAs(DmMetricDerivedDO::getName,"metricName")
                .selectAs(DmMetricDerivedDO::getUnitName,"unitName")
                .select("dc.NAME AS dataCategoryName")
                .select("de.NAME AS dataElemName")
                .select("doc.TYPE AS dataElemDocumentType")
                .select("doc.DESCRIPTION AS dataElemRemark")
                .select("codeElem.NAME AS dataElemCodeName")
                .selectAs(DmEntityDO::getName, "entityName")
                .leftJoin("DG_DATA_CATEGORY dc ON t.DATA_CATEGORY_ID = dc.ID AND dc.DEL_FLAG = '0'")
                .leftJoin("DP_DATA_ELEM de ON t.DATA_ELEM_ID = de.ID AND de.DEL_FLAG = '0'")
                .leftJoin("DP_DOCUMENT doc ON de.DOCUMENT_ID = doc.ID AND doc.DEL_FLAG = '0'")
                .leftJoin("DP_DATA_ELEM codeElem ON t.DATA_ELEM_CODE_ID = codeElem.ID AND codeElem.DEL_FLAG = '0'")
                .leftJoin(DmMetricDerivedDO.class, "m", DmMetricDerivedDO::getId, DmModelColumnDO::getMetricId);

        lambdaWrapper.leftJoin(DmEntityDO.class, "ent", DmEntityDO::getId, DmModelColumnDO::getEntityId);
        // 构造动态查询条件
        lambdaWrapper.selectAll(DmModelColumnDO.class)
                .eqIfPresent(DmModelColumnDO::getVersion, reqVO.getVersion())
                .eqIfPresent(DmModelColumnDO::getModelId, reqVO.getModelId())
                .likeIfPresent(DmModelColumnDO::getEngName, reqVO.getEngName())
                .likeIfPresent(DmModelColumnDO::getCnName, reqVO.getCnName())
                .eqIfPresent(DmModelColumnDO::getColumnType, reqVO.getColumnType())
                .eqIfPresent(DmModelColumnDO::getColumnLength, reqVO.getColumnLength())
                .eqIfPresent(DmModelColumnDO::getColumnScale, reqVO.getColumnScale())
                .eqIfPresent(DmModelColumnDO::getDefaultValue, reqVO.getDefaultValue())
                .eqIfPresent(DmModelColumnDO::getPkFlag, reqVO.getPkFlag())
                .eqIfPresent(DmModelColumnDO::getNullableFlag, reqVO.getNullableFlag())
                .eqIfPresent(DmModelColumnDO::getDataCategoryId, reqVO.getDataCategoryId())
                .eqIfPresent(DmModelColumnDO::getDataLevelId, reqVO.getDataLevelId())
                .eqIfPresent(DmModelColumnDO::getDataElemId, reqVO.getDataElemId())
                .eqIfPresent(DmModelColumnDO::getDataElemCodeId, reqVO.getDataElemCodeId())
                .eqIfPresent(DmModelColumnDO::getColumnCat, reqVO.getColumnCat())
                .eqIfPresent(DmModelColumnDO::getEntityId, reqVO.getEntityId())
                .eqIfPresent(DmModelColumnDO::getMetricId, reqVO.getMetricId())
                .eqIfPresent(DmModelColumnDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(DmModelColumnDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmModelColumnDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmModelColumnDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn()
                                                                                                                                                                                            .split(",")) : null);

        // 构造动态查询条件
        return selectJoinPage(reqVO, DmModelColumnRespVO.class, lambdaWrapper);
    }
}
