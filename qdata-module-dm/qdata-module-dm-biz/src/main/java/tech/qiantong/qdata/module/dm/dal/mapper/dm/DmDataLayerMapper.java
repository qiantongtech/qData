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

package tech.qiantong.qdata.module.dm.dal.mapper.dm;

import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerPageReqVO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * Data Warehouse Layer Mapper Interface
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface DmDataLayerMapper extends BaseMapperX<DmDataLayerDO> {

    default PageResult<DmDataLayerDO> selectPage(DmDataLayerPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DmDataLayerDO>()
                .likeIfPresent(DmDataLayerDO::getName, reqVO.getName())
                .likeIfPresent(DmDataLayerDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmDataLayerDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmDataLayerDO::getCategory, reqVO.getCategory())
                .likeIfPresent(DmDataLayerDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmDataLayerDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add an exact match condition for name (name = '<name>')
                // .likeIfPresent(DmDataLayerDO::getName, reqVO.getName())
                // Sort by createTime descending
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
