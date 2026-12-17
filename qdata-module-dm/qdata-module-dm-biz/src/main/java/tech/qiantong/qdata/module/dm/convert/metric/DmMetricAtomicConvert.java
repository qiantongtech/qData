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
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricFlag;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicLogDO;

import java.util.List;

/**
 * 指标-原子指标 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmMetricAtomicConvert {
    DmMetricAtomicConvert INSTANCE = Mappers.getMapper(DmMetricAtomicConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmMetricAtomicPageReqVO 请求参数
     * @return DmMetricAtomicDO
     */
     DmMetricAtomicDO convertToDO(DmMetricAtomicPageReqVO dmMetricAtomicPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmMetricAtomicSaveReqVO 保存请求参数
     * @return DmMetricAtomicDO
     */
     DmMetricAtomicDO convertToDO(DmMetricAtomicSaveReqVO dmMetricAtomicSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmMetricAtomicDO 实体对象
     * @return DmMetricAtomicRespVO
     */
     DmMetricAtomicRespVO convertToRespVO(DmMetricAtomicDO dmMetricAtomicDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmMetricAtomicDOList 实体对象列表
     * @return List<DmMetricAtomicRespVO>
     */
     List<DmMetricAtomicRespVO> convertToRespVOList(List<DmMetricAtomicDO> dmMetricAtomicDOList);
    /**
     * 转为日志基本信息对象，统一主表布尔状态与日志字典编码。
     *
     * @param data 原子指标主表记录
     * @return 用于记录或比较的日志对象
     */
    default DmMetricAtomicLogDO convertToLogDO(DmMetricAtomicDO data) {
        DmMetricAtomicLogDO record = BeanUtils.toBean(data, DmMetricAtomicLogDO.class);
        record.setValidFlag((Boolean.TRUE.equals(data.getValidFlag())
                ? DmMetricFlag.ENABLED : DmMetricFlag.DISABLED).getCode());
        return record;
    }

}
