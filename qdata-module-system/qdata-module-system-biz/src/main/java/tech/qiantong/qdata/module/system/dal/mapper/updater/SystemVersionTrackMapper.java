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

package tech.qiantong.qdata.module.system.dal.mapper.updater;

import tech.qiantong.qdata.module.system.dal.dataobject.updater.SystemVersionTrackDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.system.controller.admin.updater.vo.SystemVersionTrackPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 版本跟踪Mapper interface
 *
 * @author qdata
 * @date 2026-08-12
 */
public interface SystemVersionTrackMapper extends BaseMapperX<SystemVersionTrackDO> {

    default PageResult<SystemVersionTrackDO> selectPage(SystemVersionTrackPageReqVO reqVO) {
        // Define the sorting field (prevent SQL injection, consistent with the database field name)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Construct dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<SystemVersionTrackDO>()
                .likeIfPresent(SystemVersionTrackDO::getName, reqVO.getName())
                .eqIfPresent(SystemVersionTrackDO::getCurrVersion, reqVO.getCurrVersion())
                .eqIfPresent(SystemVersionTrackDO::getDescription, reqVO.getDescription())
                .eqIfPresent(SystemVersionTrackDO::getAuthor, reqVO.getAuthor())
                .eqIfPresent(SystemVersionTrackDO::getCreateBy, reqVO.getCreateBy())
                .eqIfPresent(SystemVersionTrackDO::getCreatorId, reqVO.getCreatorId())
                .eqIfPresent(SystemVersionTrackDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add an exact matching condition for name (name = '<name>')
                // .likeIfPresent(SystemVersionTrackDO::getName, reqVO.getName())
                // Sort by createTime field in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
