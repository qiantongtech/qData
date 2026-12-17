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

package tech.qiantong.qdata.module.dm.dal.mapper.recentActivity;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivityPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.recentActivity.DmRecentActivityDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;

/** 最近动态数据访问接口。 */
public interface DmRecentActivityMapper extends BaseMapperX<DmRecentActivityDO> {
    /**
     * 根据业务归属、操作类型、描述和有效状态分页查询。
     *
     * @param reqVO 分页和筛选条件，排序字段限定为ID及审计时间
     * @return 最近动态分页结果，默认按ID倒序
     */
    default PageResult<DmRecentActivityDO> selectPage(DmRecentActivityPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DmRecentActivityDO>()
                .eqIfPresent(DmRecentActivityDO::getBizId, reqVO.getBizId())
                .eqIfPresent(DmRecentActivityDO::getBizType, reqVO.getBizType())
                .eqIfPresent(DmRecentActivityDO::getOperationType, reqVO.getOperationType())
                .likeIfPresent(DmRecentActivityDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmRecentActivityDO::getValidFlag, reqVO.getValidFlag())
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(),
                        new HashSet<>(Arrays.asList("id", "create_time", "update_time")))
                .orderByDesc(DmRecentActivityDO::getId));
    }
}
