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

package tech.qiantong.qdata.module.att.dal.mapper.resource;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

public interface AttResourceFunctionMapper extends BaseMapperX<AttResourceFunctionDO> {

    default PageResult<AttResourceFunctionDO> selectPage(AttResourceFunctionPageReqVO reqVO, String scope, Long projectKey) {
        LambdaQueryWrapper<AttResourceFunctionDO> query = new LambdaQueryWrapperX<AttResourceFunctionDO>()
                .eqIfPresent(AttResourceFunctionDO::getId, reqVO.getId())
                .likeIfPresent(AttResourceFunctionDO::getName, reqVO.getName())
                .eqIfPresent(AttResourceFunctionDO::getEngineType, reqVO.getEngineType())
                .eqIfPresent(AttResourceFunctionDO::getFunctionType, reqVO.getFunctionType())
                .eqIfPresent(AttResourceFunctionDO::getResourceId, reqVO.getResourceId())
                .eqIfPresent(AttResourceFunctionDO::getVersionId, reqVO.getVersionId())
                .eqIfPresent(AttResourceFunctionDO::getValidFlag, reqVO.getValidFlag())
                .apply("EXISTS (SELECT 1 FROM ATT_RESOURCE r WHERE r.ID = ATT_RESOURCE_FUNCTION.RESOURCE_ID "
                        + "AND r.DEL_FLAG = '0' AND r.SCOPE = {0} AND r.PROJECT_KEY = {1})", scope, projectKey);
        AttResourcePageOrder.apply(query, reqVO, AttResourceFunctionDO::getId,
                AttResourceFunctionDO::getCreateTime, AttResourceFunctionDO::getUpdateTime, false);
        return selectPage(reqVO, query);
    }

}
