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
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

public interface AttResourceMapper extends BaseMapperX<AttResourceDO> {

    default PageResult<AttResourceDO> selectPage(AttResourcePageReqVO reqVO) {
        LambdaQueryWrapper<AttResourceDO> query = new LambdaQueryWrapperX<AttResourceDO>()
                .eqIfPresent(AttResourceDO::getId, reqVO.getId())
                .likeIfPresent(AttResourceDO::getName, reqVO.getName())
                .eqIfPresent(AttResourceDO::getResourceType,
                        "FILE".equals(reqVO.getResourceType()) ? null : reqVO.getResourceType())
                .eqIfPresent(AttResourceDO::getUsageType, reqVO.getUsageType())
                .eqIfPresent(AttResourceDO::getOwnerId, reqVO.getOwnerId())
                .eqIfPresent(AttResourceDO::getEngineType, reqVO.getEngineType())
                .eqIfPresent(AttResourceDO::getScope, reqVO.getScope())
                .eqIfPresent(AttResourceDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(AttResourceDO::getValidFlag, reqVO.getValidFlag())
                .ne("FILE".equals(reqVO.getResourceType()), AttResourceDO::getResourceType, "JAR")
                .apply(reqVO.getFileType() != null, "RESOURCE_TYPE <> 'JAR' AND CURRENT_VERSION_ID IN "
                        + "(SELECT ID FROM ATT_RESOURCE_VERSION WHERE DEL_FLAG = '0' AND "
                        + "(FILE_TYPE = {0} OR (FILE_TYPE IS NULL AND UPPER(FILE_NAME) LIKE {1} ESCAPE '!')))",
                        reqVO.getFileType(), reqVO.getFileType() == null ? null
                                : "%." + reqVO.getFileType().replace("_", "!_"));
        AttResourcePageOrder.apply(query, reqVO, AttResourceDO::getId,
                AttResourceDO::getCreateTime, AttResourceDO::getUpdateTime, true);
        return selectPage(reqVO, query);
    }

    /** 锁定资源并读取其当前状态。 */
    default AttResourceDO selectByIdForUpdate(Long id) {
        return selectOne(Wrappers.lambdaQuery(AttResourceDO.class)
                .eq(AttResourceDO::getId, id)
                .last("FOR UPDATE"));
    }

}
