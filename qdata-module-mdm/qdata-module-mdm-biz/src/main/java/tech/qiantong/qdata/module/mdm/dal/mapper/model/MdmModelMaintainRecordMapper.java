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

import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;

import java.util.Arrays;

import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;

import java.util.HashSet;
import java.util.Set;

import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 实体模型-维护记录Mapper接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface MdmModelMaintainRecordMapper extends BaseMapperX<MdmModelMaintainRecordDO> {

    default PageResult<MdmModelMaintainRecordDO> selectPage(MdmModelMaintainRecordPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<MdmModelMaintainRecordDO>()
                .eqIfPresent(MdmModelMaintainRecordDO::getModelId, reqVO.getModelId())
                .eqIfPresent(MdmModelMaintainRecordDO::getModelCode, reqVO.getModelCode())
                .eqIfPresent(MdmModelMaintainRecordDO::getMaintainType, reqVO.getMaintainType())
                .eqIfPresent(MdmModelMaintainRecordDO::getMaintainBy, reqVO.getMaintainBy())
                .eqIfPresent(MdmModelMaintainRecordDO::getMaintainTime, reqVO.getMaintainTime())
                .eqIfPresent(MdmModelMaintainRecordDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(MdmModelMaintainRecordDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(MdmModelMaintainRecordDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(MdmModelMaintainRecordDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
