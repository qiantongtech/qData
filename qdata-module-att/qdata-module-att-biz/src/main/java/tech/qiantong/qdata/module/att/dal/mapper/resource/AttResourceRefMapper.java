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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRefPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

public interface AttResourceRefMapper extends BaseMapperX<AttResourceRefDO> {

    // Read committed references after locking the resource, even if the transaction already read a snapshot.
    default boolean hasReferencesForUpdate(Long resourceId) {
        return !selectList(Wrappers.<AttResourceRefDO>lambdaQuery()
                .select(AttResourceRefDO::getId)
                .eq(AttResourceRefDO::getResourceId, resourceId)
                .last("FOR UPDATE")).isEmpty();
    }

    default PageResult<AttResourceRefDO> selectPage(AttResourceRefPageReqVO reqVO) {
        LambdaQueryWrapper<AttResourceRefDO> query = new LambdaQueryWrapperX<AttResourceRefDO>()
                .eqIfPresent(AttResourceRefDO::getId, reqVO.getId())
                .eqIfPresent(AttResourceRefDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(AttResourceRefDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(AttResourceRefDO::getRefType, reqVO.getRefType())
                .eqIfPresent(AttResourceRefDO::getResourceId, reqVO.getResourceId())
                .eqIfPresent(AttResourceRefDO::getVersionId, reqVO.getVersionId())
                .eqIfPresent(AttResourceRefDO::getFunctionId, reqVO.getFunctionId())
                .eqIfPresent(AttResourceRefDO::getValidFlag, reqVO.getValidFlag());
        AttResourcePageOrder.apply(query, reqVO, AttResourceRefDO::getId,
                AttResourceRefDO::getCreateTime, AttResourceRefDO::getUpdateTime, false);
        return selectPage(reqVO, query);
    }

}
