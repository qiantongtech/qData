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

package tech.qiantong.qdata.module.mc.convert.tableLog;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableLog.vo.McTableLogSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.tableLog.McTableLogDO;

import java.util.List;

/**
 * Metadata Information - Log Convert
 *
 * @author qdata
 * @date 2026-03-10
 */
@Mapper
public interface McTableLogConvert {
    McTableLogConvert INSTANCE = Mappers.getMapper(McTableLogConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcTableLogPageReqVO request parameters
     * @return McTableLogDO
     */
     McTableLogDO convertToDO(McTableLogPageReqVO mcTableLogPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcTableLogSaveReqVO save request parameters
     * @return McTableLogDO
     */
     McTableLogDO convertToDO(McTableLogSaveReqVO mcTableLogSaveReqVO);

    /**
     * DO to RespVO
     * @param mcTableLogDO entity object
     * @return McTableLogRespVO
     */
     McTableLogRespVO convertToRespVO(McTableLogDO mcTableLogDO);

    /**
     * DOList to RespVOList
     * @param mcTableLogDOList entity object list
     * @return List<McTableLogRespVO>
     */
     List<McTableLogRespVO> convertToRespVOList(List<McTableLogDO> mcTableLogDOList);
}
