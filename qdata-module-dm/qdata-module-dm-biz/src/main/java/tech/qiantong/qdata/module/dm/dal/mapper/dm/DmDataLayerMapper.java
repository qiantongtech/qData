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

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 数仓分层管理Mapper接口
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface DmDataLayerMapper extends BaseMapperX<DmDataLayerDO> {

    default DmDataLayerDO selectDetailById(Long id) {
        MPJLambdaWrapperX<DmDataLayerDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmDataLayerDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerPhone")
                .select("cu.PHONENUMBER AS createPhone")
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .eq(DmDataLayerDO::getId, id);
        return selectJoinOne(DmDataLayerDO.class, wrapper);
    }

    default List<DmDataLayerDO> selectTreeLayers(String category) {
        MPJLambdaWrapperX<DmDataLayerDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmDataLayerDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerPhone")
                .select("(SELECT COUNT(1) FROM DM_MODEL m "
                        + "WHERE m.TABLE_TYPE = t.ENG_NAME AND m.DEL_FLAG = '0') AS modelCount")
                .leftJoin("SYSTEM_USER u ON t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .eq(DmDataLayerDO::getCategory, category)
                .orderByAsc(DmDataLayerDO::getId);
        return selectJoinList(DmDataLayerDO.class, wrapper);
    }

    default PageResult<DmDataLayerDO> selectPage(DmDataLayerPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<DmDataLayerDO>()
                .likeIfPresent(DmDataLayerDO::getName, reqVO.getName())
                .likeIfPresent(DmDataLayerDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmDataLayerDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmDataLayerDO::getCategory, reqVO.getCategory())
                .likeIfPresent(DmDataLayerDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmDataLayerDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmDataLayerDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
