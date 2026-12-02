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

package tech.qiantong.qdata.module.dg.dal.mapper.whitelist;

import tech.qiantong.qdata.module.dg.dal.dataobject.whitelist.DgDesensitizeUserRelDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeUserRelPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Desensitization Whitelist and User Relationship Mapper Interface
 *
 * @author qdata
 * @date 2026-04-09
 */
public interface DgDesensitizeUserRelMapper extends BaseMapperX<DgDesensitizeUserRelDO> {

    default PageResult<DgDesensitizeUserRelDO> selectPage(DgDesensitizeUserRelPageReqVO reqVO) {
        // Define allowed sort columns (prevent SQL injection, must match database field names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DgDesensitizeUserRelDO>()
                .eqIfPresent(DgDesensitizeUserRelDO::getDesensitizeId, reqVO.getDesensitizeId())
                .eqIfPresent(DgDesensitizeUserRelDO::getUserId, reqVO.getUserId())
                .likeIfPresent(DgDesensitizeUserRelDO::getDesensitizeName, reqVO.getDesensitizeName())
                .likeIfPresent(DgDesensitizeUserRelDO::getUserName, reqVO.getUserName())
                .eqIfPresent(DgDesensitizeUserRelDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(DgDesensitizeUserRelDO::getEffectiveCategory, reqVO.getEffectiveCategory())
                // If reqVO.getName() is not empty, add an exact match condition for name (name = '<name>')
                // .likeIfPresent(DgDesensitizeUserRelDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
