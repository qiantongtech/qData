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

package tech.qiantong.qdata.module.da.dal.mapper.assetMartCat;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 数据集市类目Mapper接口
 *
 * @author qdata
 * @date 2026-05-15
 */
public interface AttAssetMartCatMapper extends BaseMapperX<AttAssetMartCatDO> {

    default PageResult<AttAssetMartCatDO> selectPage(AttAssetMartCatPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<AttAssetMartCatDO>()
                .likeIfPresent(AttAssetMartCatDO::getName, reqVO.getName())
                .eqIfPresent(AttAssetMartCatDO::getParentId, reqVO.getParentId())
                .eqIfPresent(AttAssetMartCatDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(AttAssetMartCatDO::getDescription, reqVO.getDescription())
                .eqIfPresent(AttAssetMartCatDO::getCode, reqVO.getCode())
                .eqIfPresent(AttAssetMartCatDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(AttAssetMartCatDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(AttAssetMartCatDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }



    @Update(value = "update ATT_ASSET_MART_CAT set VALID_FLAG=#{validFlag} where code like concat(#{prefixCode}, '%')")
    int updateValidFlag(@Param("prefixCode") String prefixCode, @Param("validFlag") Boolean validFlag);
}
