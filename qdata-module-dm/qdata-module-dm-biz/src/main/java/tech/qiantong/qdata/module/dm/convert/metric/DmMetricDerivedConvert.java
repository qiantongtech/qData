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

package tech.qiantong.qdata.module.dm.convert.metric;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;

import java.util.List;

/**
 * 指标-派生指标 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmMetricDerivedConvert {
    DmMetricDerivedConvert INSTANCE = Mappers.getMapper(DmMetricDerivedConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmMetricDerivedPageReqVO 请求参数
     * @return DmMetricDerivedDO
     */
     DmMetricDerivedDO convertToDO(DmMetricDerivedPageReqVO dmMetricDerivedPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmMetricDerivedSaveReqVO 保存请求参数
     * @return DmMetricDerivedDO
     */
     DmMetricDerivedDO convertToDO(DmMetricDerivedSaveReqVO dmMetricDerivedSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmMetricDerivedDO 实体对象
     * @return DmMetricDerivedRespVO
     */
     DmMetricDerivedRespVO convertToRespVO(DmMetricDerivedDO dmMetricDerivedDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmMetricDerivedDOList 实体对象列表
     * @return List<DmMetricDerivedRespVO>
     */
     List<DmMetricDerivedRespVO> convertToRespVOList(List<DmMetricDerivedDO> dmMetricDerivedDOList);
}
