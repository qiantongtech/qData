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

import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnPresetDO;

import java.util.Arrays;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Set;

import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPresetPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 实体模型-字段(预置)Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmModelColumnPresetMapper extends BaseMapperX<MdmModelColumnPresetDO> {

    default PageResult<MdmModelColumnPresetDO> selectPage(MdmModelColumnPresetPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id","sort_order","create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<MdmModelColumnPresetDO>()
                .likeIfPresent(MdmModelColumnPresetDO::getEngName, reqVO.getEngName())
                .likeIfPresent(MdmModelColumnPresetDO::getCnName, reqVO.getCnName())
                .eqIfPresent(MdmModelColumnPresetDO::getColumnType, reqVO.getColumnType())
                .eqIfPresent(MdmModelColumnPresetDO::getColumnLength, reqVO.getColumnLength())
                .eqIfPresent(MdmModelColumnPresetDO::getColumnScale, reqVO.getColumnScale())
                .eqIfPresent(MdmModelColumnPresetDO::getDefaultValue, reqVO.getDefaultValue())
                .eqIfPresent(MdmModelColumnPresetDO::getPkFlag, reqVO.getPkFlag())
                .eqIfPresent(MdmModelColumnPresetDO::getNullableFlag, reqVO.getNullableFlag())
                .eqIfPresent(MdmModelColumnPresetDO::getDataElemId, reqVO.getDataElemId())
                .eqIfPresent(MdmModelColumnPresetDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeFlag, reqVO.getCodeFlag())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeGenType, reqVO.getCodeGenType())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeFixedPrefix, reqVO.getCodeFixedPrefix())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeDateFormat, reqVO.getCodeDateFormat())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeSerialLength, reqVO.getCodeSerialLength())
                .eqIfPresent(MdmModelColumnPresetDO::getCodeRestType, reqVO.getCodeRestType())
                .eqIfPresent(MdmModelColumnPresetDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(MdmModelColumnPresetDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(MdmModelColumnPresetDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(MdmModelColumnPresetDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy("sort_order", "ASC", allowedColumns));
    }
}
