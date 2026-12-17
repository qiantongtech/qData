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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogDO;

import java.util.List;

/**
 * 指标-业务限定 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmMetricBizConditionConvert {
    DmMetricBizConditionConvert INSTANCE = Mappers.getMapper(DmMetricBizConditionConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmMetricBizConditionPageReqVO 请求参数
     * @return DmMetricBizConditionDO
     */
     DmMetricBizConditionDO convertToDO(DmMetricBizConditionPageReqVO dmMetricBizConditionPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmMetricBizConditionSaveReqVO 保存请求参数
     * @return DmMetricBizConditionDO
     */
     DmMetricBizConditionDO convertToDO(DmMetricBizConditionSaveReqVO dmMetricBizConditionSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmMetricBizConditionDO 实体对象
     * @return DmMetricBizConditionRespVO
     */
     DmMetricBizConditionRespVO convertToRespVO(DmMetricBizConditionDO dmMetricBizConditionDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmMetricBizConditionDOList 实体对象列表
     * @return List<DmMetricBizConditionRespVO>
     */
     List<DmMetricBizConditionRespVO> convertToRespVOList(List<DmMetricBizConditionDO> dmMetricBizConditionDOList);
    /**
     * 转为日志基本信息对象，统一主表布尔状态与日志字典编码。
     *
     * @param data 业务限定主表记录
     * @return 用于记录或比较的日志对象
     */
    default DmMetricBizConditionLogDO convertToLogDO(DmMetricBizConditionDO data) {
        DmMetricBizConditionLogDO record = BeanUtils.toBean(data, DmMetricBizConditionLogDO.class);
        record.setValidFlag((Boolean.TRUE.equals(data.getValidFlag())
                ? DmMetricFlag.ENABLED : DmMetricFlag.DISABLED).getCode());
        return record;
    }

}
