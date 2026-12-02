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

package tech.qiantong.qdata.module.da.dal.mapper.assetchild.operate;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.operate.vo.DaAssetOperateApplyPageReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.operate.DaAssetOperateApplyDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Asset Operation Apply Mapper Interface
 *
 * @author qdata
 * @date 2025-05-09
 */
public interface DaAssetOperateApplyMapper extends BaseMapperX<DaAssetOperateApplyDO> {

    default PageResult<DaAssetOperateApplyDO> selectPage(DaAssetOperateApplyPageReqVO reqVO) {
        // Define sortable fields (prevent SQL injection, must match database column names)
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // Build dynamic query conditions
        return selectPage(reqVO, new LambdaQueryWrapperX<DaAssetOperateApplyDO>()
                .eqIfPresent(DaAssetOperateApplyDO::getAssetId, reqVO.getAssetId())
                .eqIfPresent(DaAssetOperateApplyDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(DaAssetOperateApplyDO::getTableName, reqVO.getTableName())
                .eqIfPresent(DaAssetOperateApplyDO::getTableComment, reqVO.getTableComment())
                .eqIfPresent(DaAssetOperateApplyDO::getOperateType, reqVO.getOperateType())
                .eqIfPresent(DaAssetOperateApplyDO::getOperateJson, reqVO.getOperateJson())
                .eqIfPresent(DaAssetOperateApplyDO::getOperateTime, reqVO.getOperateTime())
                .eqIfPresent(DaAssetOperateApplyDO::getExecuteFlag, reqVO.getExecuteFlag())
                .eqIfPresent(DaAssetOperateApplyDO::getExecuteTime, reqVO.getExecuteTime())
                .eqIfPresent(DaAssetOperateApplyDO::getCreateTime, reqVO.getCreateTime())
                // If reqVO.getName() is not empty, add exact match condition for name (name = '<name>')
                // .likeIfPresent(DaAssetOperateApplyDO::getName, reqVO.getName())
                // Sort by createTime in descending order
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
