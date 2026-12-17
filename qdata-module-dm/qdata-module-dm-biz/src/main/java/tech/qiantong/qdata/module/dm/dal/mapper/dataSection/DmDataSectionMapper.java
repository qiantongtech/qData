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

import org.apache.ibatis.annotations.Param;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.*;

/**
 * 数据板块Mapper接口
 *
 * @author qdata
 * @date 2026-09-11
 */
public interface DmDataSectionMapper extends BaseMapperX<DmDataSectionDO> {

    default List<DmDataSectionDO> selectActiveForBizConditionTree() {
        return selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DmDataSectionDO>()
                .eq(DmDataSectionDO::getValidFlag, true)
                .orderByAsc(DmDataSectionDO::getId));
    }

    default PageResult<DmDataSectionDO> selectPage(DmDataSectionPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        LambdaQueryWrapperX<DmDataSectionDO> wrapper = new LambdaQueryWrapperX<>();
        wrapper.likeIfPresent(DmDataSectionDO::getName, reqVO.getName())
                .likeIfPresent(DmDataSectionDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmDataSectionDO::getIcon, reqVO.getIcon())
                .eqIfPresent(DmDataSectionDO::getArchitectUserId, reqVO.getArchitectUserId())
                .eqIfPresent(DmDataSectionDO::getArchitectUserContactNumber, reqVO.getArchitectUserContactNumber())
                .eqIfPresent(DmDataSectionDO::getBusinessOwnerUserIds, reqVO.getBusinessOwnerUserIds())
                .eqIfPresent(DmDataSectionDO::getDataOwnerUserIds, reqVO.getDataOwnerUserIds())
                .eqIfPresent(DmDataSectionDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DmDataSectionDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DmDataSectionDO::getDescription, reqVO.getDescription())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns);

        wrapper.and(StringUtils.isNotBlank(reqVO.getKeyword()), nested -> nested
                .like(DmDataSectionDO::getName, reqVO.getKeyword())
                .or()
                .like(DmDataSectionDO::getEngName, reqVO.getKeyword()));

        return selectPage(reqVO, wrapper);
    }

    List<DmDataSectionRespVO> selectStatistics(@Param("dataSectionIds") Collection<Long> dataSectionIds);

    Long countThemeDomainReferences(@Param("dataSectionIds") Collection<Long> dataSectionIds);
}
