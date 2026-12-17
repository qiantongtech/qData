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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogDO;

import java.util.List;

/**
 * 逻辑模型属性信息-日志 Convert
 *
 * @author FXB
 * @date 2026-10-12
 */
@Mapper
public interface DmModelColumnLogConvert {
    DmModelColumnLogConvert INSTANCE = Mappers.getMapper(DmModelColumnLogConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmModelColumnLogPageReqVO 请求参数
     * @return DmModelColumnLogDO
     */
     DmModelColumnLogDO convertToDO(DmModelColumnLogPageReqVO dmModelColumnLogPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmModelColumnLogSaveReqVO 保存请求参数
     * @return DmModelColumnLogDO
     */
     DmModelColumnLogDO convertToDO(DmModelColumnLogSaveReqVO dmModelColumnLogSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmModelColumnLogDO 实体对象
     * @return DmModelColumnLogRespVO
     */
     DmModelColumnLogRespVO convertToRespVO(DmModelColumnLogDO dmModelColumnLogDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmModelColumnLogDOList 实体对象列表
     * @return List<DmModelColumnLogRespVO>
     */
     List<DmModelColumnLogRespVO> convertToRespVOList(List<DmModelColumnLogDO> dmModelColumnLogDOList);
}
