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

package tech.qiantong.qdata.module.dm.dal.mapper.dataSection;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRulePageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.*;

/**
 * 数据板块-命名规则Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmDataSectionNamingRuleMapper extends BaseMapperX<DmDataSectionNamingRuleDO> {

    default PageResult<DmDataSectionNamingRuleDO> selectPage(DmDataSectionNamingRulePageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmDataSectionNamingRuleDO>()
                .eqIfPresent(DmDataSectionNamingRuleDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmDataSectionNamingRuleDO::getType, reqVO.getType())
                .eqIfPresent(DmDataSectionNamingRuleDO::getTableNamePrefix, reqVO.getTableNamePrefix())
                .eqIfPresent(DmDataSectionNamingRuleDO::getDayPrefix, reqVO.getDayPrefix())
                .eqIfPresent(DmDataSectionNamingRuleDO::getHourPrefix, reqVO.getHourPrefix())
                .eqIfPresent(DmDataSectionNamingRuleDO::getMinutesPrefix, reqVO.getMinutesPrefix())
                .eqIfPresent(DmDataSectionNamingRuleDO::getThemeDomainFlag, reqVO.getThemeDomainFlag())
                .eqIfPresent(DmDataSectionNamingRuleDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmDataSectionNamingRuleDO::getDescription, reqVO.getDescription())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmDataSectionNamingRuleDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

    default List<DmDataSectionNamingRuleDO> selectByDataSectionId(Long dataSectionId) {
        return selectList(new LambdaQueryWrapper<DmDataSectionNamingRuleDO>()
                .eq(DmDataSectionNamingRuleDO::getDataSectionId, dataSectionId)
                .orderByAsc(DmDataSectionNamingRuleDO::getType));
    }

    default int deleteByDataSectionIds(Collection<Long> dataSectionIds) {
        return delete(new LambdaQueryWrapper<DmDataSectionNamingRuleDO>()
                .in(DmDataSectionNamingRuleDO::getDataSectionId, dataSectionIds));
    }
}
