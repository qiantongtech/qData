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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionPageReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface AttResourceVersionMapper extends BaseMapperX<AttResourceVersionDO> {

    default PageResult<AttResourceVersionDO> selectPage(AttResourceVersionPageReqVO reqVO) {
        LambdaQueryWrapper<AttResourceVersionDO> query = new LambdaQueryWrapperX<AttResourceVersionDO>()
                .eqIfPresent(AttResourceVersionDO::getId, reqVO.getId())
                .eqIfPresent(AttResourceVersionDO::getResourceId, reqVO.getResourceId())
                .eqIfPresent(AttResourceVersionDO::getVersionNo, reqVO.getVersionNo())
                .eqIfPresent(AttResourceVersionDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AttResourceVersionDO::getValidFlag, reqVO.getValidFlag());
        AttResourcePageOrder.apply(query, reqVO, AttResourceVersionDO::getId,
                AttResourceVersionDO::getCreateTime, AttResourceVersionDO::getUpdateTime, false);
        return selectPage(reqVO, query);
    }

    @Select("SELECT COALESCE(MAX(VERSION_NO), 0) FROM ATT_RESOURCE_VERSION WHERE RESOURCE_ID = #{resourceId}")
    int selectMaxVersionNo(@Param("resourceId") Long resourceId);

    @Select("SELECT ID, STORAGE_PATH AS storagePath FROM ATT_RESOURCE_VERSION "
            + "WHERE DEL_FLAG = '1' AND STATUS = 'FAILED' AND VALID_FLAG = '1' ORDER BY ID")
    List<AttResourceVersionDO> selectPendingStorageDeletes(Page<AttResourceVersionDO> page);

    @Update("UPDATE ATT_RESOURCE_VERSION SET VALID_FLAG = '0' "
            + "WHERE ID = #{id} AND DEL_FLAG = '1' AND STATUS = 'FAILED' AND VALID_FLAG = '1'")
    int finishStorageDelete(@Param("id") Long id);
}
