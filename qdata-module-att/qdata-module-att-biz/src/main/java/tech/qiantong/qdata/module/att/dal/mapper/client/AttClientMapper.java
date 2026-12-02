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

package tech.qiantong.qdata.module.att.dal.mapper.client;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.client.vo.AttClientPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.client.AttClientDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * App Management Mapper Interface
 *
 * @author qdata
 * @date 2025-02-18
 */
public interface AttClientMapper extends BaseMapperX<AttClientDO> {

    default PageResult<AttClientDO> selectPage(AttClientPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<AttClientDO>()
                .eqIfPresent(AttClientDO::getId, reqVO.getId())
                .likeIfPresent(AttClientDO::getName, reqVO.getName())
                .eqIfPresent(AttClientDO::getType, reqVO.getType())
                .eqIfPresent(AttClientDO::getSecret, reqVO.getSecret())
                .eqIfPresent(AttClientDO::getHomepageUrl, reqVO.getHomepageUrl())
                .eqIfPresent(AttClientDO::getAllowUrl, reqVO.getAllowUrl())
                .eqIfPresent(AttClientDO::getSyncUrl, reqVO.getSyncUrl())
                .eqIfPresent(AttClientDO::getLogo, reqVO.getLogo())
                .eqIfPresent(AttClientDO::getDescription, reqVO.getDescription())
                .eqIfPresent(AttClientDO::getPublicFlag, reqVO.getPublicFlag())
                .eqIfPresent(AttClientDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(AttClientDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
