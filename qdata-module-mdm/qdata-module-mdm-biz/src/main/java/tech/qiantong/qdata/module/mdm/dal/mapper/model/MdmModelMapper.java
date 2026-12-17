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

package tech.qiantong.qdata.module.mdm.dal.mapper.model;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelPageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 实体模型Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmModelMapper extends BaseMapperX<MdmModelDO> {

    default PageResult<MdmModelDO> selectPage(MdmModelPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        LambdaQueryWrapperX<MdmModelDO> queryWrapper = new LambdaQueryWrapperX<MdmModelDO>()
                .eqIfPresent(MdmModelDO::getCatId, reqVO.getCatId())
                .eqIfPresent(MdmModelDO::getCatCode, reqVO.getCatCode())
                .likeIfPresent(MdmModelDO::getName, reqVO.getName())
                .eqIfPresent(MdmModelDO::getCode, reqVO.getCode())
                .eqIfPresent(MdmModelDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(MdmModelDO::getDbName, reqVO.getDbName())
                .likeIfPresent(MdmModelDO::getSchemaName, reqVO.getSchemaName())
                .likeIfPresent(MdmModelDO::getTableName, reqVO.getTableName())
                .eqIfPresent(MdmModelDO::getTableComment, reqVO.getTableComment())
                .eqIfPresent(MdmModelDO::getDataCount, reqVO.getDataCount())
                .eqIfPresent(MdmModelDO::getFieldCount, reqVO.getFieldCount())
                .eqIfPresent(MdmModelDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(MdmModelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(MdmModelDO::getDescription, reqVO.getDescription());

        // 处理多状态查询（逗号分隔）
        if (StringUtils.isNotEmpty(reqVO.getStatus())) {
            String[] statusArray = reqVO.getStatus().split(",");
            if (statusArray.length > 1) {
                // 多个状态，使用 IN 查询
                queryWrapper.inIfPresent(MdmModelDO::getStatus, Arrays.asList(statusArray));
            } else {
                // 单个状态，使用 EQ 查询
                queryWrapper.eqIfPresent(MdmModelDO::getStatus, statusArray[0].trim());
            }
        }

        // 按照 createTime 字段降序排序
        return selectPage(reqVO, queryWrapper.orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
    default PageResult<MdmModelDO> selectPages(MdmModelPageReqVO reqVO) {
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        // 1. 换成 MPJLambdaWrapperX
        MPJLambdaWrapperX<MdmModelDO> queryWrapper = new MPJLambdaWrapperX<>();
        // 2. 原有所有条件完全不变，直接搬过来
        queryWrapper.selectAll(MdmModelDO.class)
                .select("t2.NAME AS catName")
                .select("t3.lastMaintainTime")
                .select("t4.DATASOURCE_NAME AS datasourceName")
                .select("t4.DATASOURCE_TYPE AS datasourceType")
                .select("t4.IP AS datasourceIp")
                .select("t4.PORT AS datasourcePort")
                .select("creator.PHONENUMBER AS createPhone")
                .leftJoin("MDM_MODEL_CAT t2 on t.CAT_CODE = t2.CODE AND t2.DEL_FLAG = '0'")
                .leftJoin("(SELECT MODEL_ID, MAX(MAINTAIN_TIME) AS lastMaintainTime FROM MDM_MODEL_MAINTAIN_RECORD WHERE DEL_FLAG = '0' GROUP BY MODEL_ID) t3 ON t.ID = t3.MODEL_ID")
                .leftJoin("DA_DATASOURCE t4 on t.DATASOURCE_ID = t4.ID AND t4.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER creator ON t.CREATOR_ID = creator.USER_ID AND creator.DEL_FLAG = '0'");
        queryWrapper
                .eqIfExists(MdmModelDO::getCatId, reqVO.getCatId())
                .eqIfExists(MdmModelDO::getCatCode, reqVO.getCatCode())
                .likeIfExists(MdmModelDO::getName, reqVO.getName())
                .likeIfExists(MdmModelDO::getCode, reqVO.getCode())
                //.eqIfExists(MdmModelDO::getStatus, reqVO.getStatus())
                .eqIfExists(MdmModelDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfExists(MdmModelDO::getDbName, reqVO.getDbName())
                .likeIfExists(MdmModelDO::getSchemaName, reqVO.getSchemaName())
                .likeIfExists(MdmModelDO::getTableName, reqVO.getTableName())
                .eqIfExists(MdmModelDO::getTableComment, reqVO.getTableComment())
                .eqIfExists(MdmModelDO::getDataCount, reqVO.getDataCount())
                .eqIfExists(MdmModelDO::getFieldCount, reqVO.getFieldCount())
                .eqIfExists(MdmModelDO::getValidFlag, reqVO.getValidFlag())
                .eqIfExists(MdmModelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfExists(MdmModelDO::getDescription, reqVO.getDescription());
        queryWrapper.betweenIfPresent(MdmModelDO::getCreateTime, reqVO.getParamByKey("beginCreateTime"), reqVO.getParamByKey("endCreateTime"));
        // 处理多状态查询（逗号分隔）
        if (StringUtils.isNotEmpty(reqVO.getStatus())) {
            String[] statusArray = reqVO.getStatus().split(",");
            if (statusArray.length > 1) {
                // 多个状态，使用 IN 查询
                queryWrapper.inIfPresent(MdmModelDO::getStatus, Arrays.asList(statusArray));
            } else {
                // 单个状态，使用 EQ 查询
                queryWrapper.eqIfExists(MdmModelDO::getStatus, statusArray[0].trim());
            }
        }
        queryWrapper.orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);
        // 按照 createTime 字段降序排序
        //return selectPage(reqVO, queryWrapper.orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
        return   selectJoinPage(reqVO, MdmModelDO.class, queryWrapper);

    }
}
