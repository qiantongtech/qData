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

package tech.qiantong.qdata.module.dm.convert.model;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelCollectStatisticsRelLogDO;

import java.util.List;

/**
 * 逻辑模型-汇总逻辑统计粒度关系-日志 Convert
 *
 * @author FXB
 * @date 2026-10-12
 */
@Mapper
public interface DmModelCollectStatisticsRelLogConvert {
    DmModelCollectStatisticsRelLogConvert INSTANCE = Mappers.getMapper(DmModelCollectStatisticsRelLogConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmModelCollectStatisticsRelLogPageReqVO 请求参数
     * @return DmModelCollectStatisticsRelLogDO
     */
     DmModelCollectStatisticsRelLogDO convertToDO(DmModelCollectStatisticsRelLogPageReqVO dmModelCollectStatisticsRelLogPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmModelCollectStatisticsRelLogSaveReqVO 保存请求参数
     * @return DmModelCollectStatisticsRelLogDO
     */
     DmModelCollectStatisticsRelLogDO convertToDO(DmModelCollectStatisticsRelLogSaveReqVO dmModelCollectStatisticsRelLogSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmModelCollectStatisticsRelLogDO 实体对象
     * @return DmModelCollectStatisticsRelLogRespVO
     */
     DmModelCollectStatisticsRelLogRespVO convertToRespVO(DmModelCollectStatisticsRelLogDO dmModelCollectStatisticsRelLogDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmModelCollectStatisticsRelLogDOList 实体对象列表
     * @return List<DmModelCollectStatisticsRelLogRespVO>
     */
     List<DmModelCollectStatisticsRelLogRespVO> convertToRespVOList(List<DmModelCollectStatisticsRelLogDO> dmModelCollectStatisticsRelLogDOList);
}
