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

package tech.qiantong.qdata.module.da.dal.mapper.assetMart;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 数据资产集市Mapper接口
 *
 * @author qdata
 * @date 2026-05-18
 */
public interface DaAssetMartMapper extends BaseMapperX<DaAssetMartDO> {



    default PageResult<DaAssetMartDO> selectPage(DaAssetMartPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        MPJLambdaWrapper<DaAssetMartDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(DaAssetMartDO.class)
                .select("t2.APPLY_PERSON_ID AS applyPersonID, t2.STATUS AS applyStatus,t3.NAME AS catName")
                .leftJoin("(SELECT r.* FROM DA_ASSETMART_APPLY r INNER JOIN " +
                        "(SELECT MAX(CREATE_TIME) AS MAXTIME,ASSET_MART_ID,APPLY_PERSON_ID  FROM  DA_ASSETMART_APPLY  WHERE DEL_FLAG = '0' AND APPLY_PERSON_ID ="+reqVO.getApplyPersonId()+" GROUP BY APPLY_PERSON_ID, ASSET_MART_ID  \n" +
                        " )q ON r.CREATE_TIME =q.MAXTIME AND r.ASSET_MART_ID =q.ASSET_MART_ID AND r.APPLY_PERSON_ID =q.APPLY_PERSON_ID ) t2 on t.ID = t2.ASSET_MART_ID")
                .leftJoin("ATT_ASSET_MART_CAT t3 on t.CAT_CODE=t3.CODE AND t3.DEL_FLAG = '0'")
                .ne(DaAssetMartDO::getStatus, 5)
                .like(StringUtils.isNotBlank(reqVO.getName()), DaAssetMartDO::getName, reqVO.getName())
                .eq(StringUtils.isNotBlank(reqVO.getCatCode()), DaAssetMartDO::getCatCode, reqVO.getCatCode())
                .like(StringUtils.isNotBlank(reqVO.getMartType()), DaAssetMartDO::getMartType, reqVO.getMartType())
                .eq(StringUtils.isNotBlank(reqVO.getStatus()), "t2.STATUS", reqVO.getStatus())
                .orderByStr(StringUtils.isNotBlank(reqVO.getOrderByColumn()), StringUtils.equals("asc", reqVO.getIsAsc()), StringUtils.isNotBlank(reqVO.getOrderByColumn()) ? Arrays.asList(reqVO.getOrderByColumn().split(",")) : null);
        return selectJoinPage(reqVO, DaAssetMartDO.class, lambdaQueryWrapper);
    }

 /*   default PageResult<DaAssetMartDO> selectPage(DaAssetMartPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DaAssetMartDO>()
                .likeIfPresent(DaAssetMartDO::getName, reqVO.getName())
                .eqIfPresent(DaAssetMartDO::getCatCode, reqVO.getCatCode())
                .eqIfPresent(DaAssetMartDO::getAssetId, reqVO.getAssetId())
                .likeIfPresent(DaAssetMartDO::getMartType, reqVO.getMartType())
                .eqIfPresent(DaAssetMartDO::getContactId, reqVO.getContactId())
                .eqIfPresent(DaAssetMartDO::getContactNumber, reqVO.getContactNumber())
                .eqIfPresent(DaAssetMartDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DaAssetMartDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(DaAssetMartDO::getFavorite, reqVO.getFavorite())
                .eqIfPresent(DaAssetMartDO::getFrequency, reqVO.getFrequency())
                .eqIfPresent(DaAssetMartDO::getRelatedApi, reqVO.getRelatedApi())
                .eqIfPresent(DaAssetMartDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DaAssetMartDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DaAssetMartDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DaAssetMartDO::getUpdateTime, reqVO.getUpdateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DaAssetMartDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }*/




   /* default PageResult<DaAssetMartDO> selectPage(DaAssetMartPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));
        MPJLambdaWrapper<DaAssetMartDO> lambdaQueryWrapper = new MPJLambdaWrapper();
        lambdaQueryWrapper.selectAll(DaAssetMartDO.class)
                .select("t2.NAME AS catName,t2.CODE AS catCode")
                .leftJoin("DA_ASSET t2 ON t.ASSET_ID = t2.ID AND t2.DEL_FLAG = '0'")
        return selectJoinPage(reqVO, DaAssetMartDO.class, lambdaQueryWrapper);
    }*/


}
