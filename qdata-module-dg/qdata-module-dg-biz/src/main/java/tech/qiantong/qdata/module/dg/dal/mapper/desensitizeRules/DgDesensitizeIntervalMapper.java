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

package tech.qiantong.qdata.module.dg.dal.mapper.desensitizeRules;

import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeIntervalDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Desensitization Interval Mapper Interface
 *
 * @author qdata
 * @date 2026-04-10
 */
public interface DgDesensitizeIntervalMapper extends BaseMapperX<DgDesensitizeIntervalDO> {

    default PageResult<DgDesensitizeIntervalDO> selectPage(DgDesensitizeIntervalPageReqVO reqVO) {
        // Define allowed sort columns (prevent SQL injection, must match database field names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DgDesensitizeIntervalDO>()
                .eqIfPresent(DgDesensitizeIntervalDO::getDesensitizeRuleId, reqVO.getDesensitizeRuleId())
                .eqIfPresent(DgDesensitizeIntervalDO::getIntervalNo, reqVO.getIntervalNo())
                .eqIfPresent(DgDesensitizeIntervalDO::getStartNum, reqVO.getStartNum())
                .eqIfPresent(DgDesensitizeIntervalDO::getEndNum, reqVO.getEndNum())
                .eqIfPresent(DgDesensitizeIntervalDO::getValidFlag, reqVO.getValidFlag())
                .eqIfPresent(DgDesensitizeIntervalDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add an exact match condition for name (name = '<name>')
                // .likeIfPresent(DgDesensitizeIntervalDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
