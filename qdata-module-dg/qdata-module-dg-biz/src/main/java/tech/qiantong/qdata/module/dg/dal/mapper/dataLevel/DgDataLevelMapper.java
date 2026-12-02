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

package tech.qiantong.qdata.module.dg.dal.mapper.dataLevel;

import tech.qiantong.qdata.module.dg.dal.dataobject.dataLevel.DgDataLevelDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dg.controller.admin.dataLevel.vo.DgDataLevelPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Data Level Mapper Interface
 *
 * @author qdata
 * @date 2026-04-03
 */
public interface DgDataLevelMapper extends BaseMapperX<DgDataLevelDO> {

    default PageResult<DgDataLevelDO> selectPage(DgDataLevelPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DgDataLevelDO>()
                .likeIfPresent(DgDataLevelDO::getName, reqVO.getName())
                .likeIfPresent(DgDataLevelDO::getShortName, reqVO.getShortName())
                .eqIfPresent(DgDataLevelDO::getSensitiveLevel, reqVO.getSensitiveLevel())
                .eqIfPresent(DgDataLevelDO::getSortOrder, reqVO.getSortOrder())
                .eqIfPresent(DgDataLevelDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DgDataLevelDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DgDataLevelDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(DgDataLevelDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
