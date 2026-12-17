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

package tech.qiantong.qdata.module.dm.dal.mapper.metric;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicLogPageReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicLogDO;
import tech.qiantong.qdata.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/** 指标-原子指标-日志 Mapper */
public interface DmMetricAtomicLogMapper extends BaseMapperX<DmMetricAtomicLogDO> {
    /**
     * 按业务归属及筛选条件查询历史记录，固定按版本号倒序。
     *
     * @param reqVO 分页和筛选参数
     * @return 历史版本分页结果
     */
    default PageResult<DmMetricAtomicLogDO> selectPage(DmMetricAtomicLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DmMetricAtomicLogDO>()
                .eqIfPresent(DmMetricAtomicLogDO::getAtomicId, reqVO.getAtomicId())
                .eqIfPresent(DmMetricAtomicLogDO::getVersion, reqVO.getVersion())
                .likeIfPresent(DmMetricAtomicLogDO::getName, reqVO.getName())
                .likeIfPresent(DmMetricAtomicLogDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmMetricAtomicLogDO::getUpdateType, reqVO.getUpdateType())
                .eqIfPresent(DmMetricAtomicLogDO::getValidFlag, reqVO.getValidFlag())
                .orderByDesc(DmMetricAtomicLogDO::getVersion));
    }
}
