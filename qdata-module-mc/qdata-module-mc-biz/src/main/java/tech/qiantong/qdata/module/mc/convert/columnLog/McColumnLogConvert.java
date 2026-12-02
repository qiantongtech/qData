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

package tech.qiantong.qdata.module.mc.convert.columnLog;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mc.controller.admin.columnLog.vo.McColumnLogPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.columnLog.vo.McColumnLogRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.columnLog.vo.McColumnLogSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.columnLog.McColumnLogDO;

import java.util.List;

/**
 * Metadata field information - Log Convert
 *
 * @author qdata
 * @date 2026-03-10
 */
@Mapper
public interface McColumnLogConvert {
    McColumnLogConvert INSTANCE = Mappers.getMapper(McColumnLogConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcColumnLogPageReqVO request parameters
     * @return McColumnLogDO
     */
     McColumnLogDO convertToDO(McColumnLogPageReqVO mcColumnLogPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcColumnLogSaveReqVO save request parameters
     * @return McColumnLogDO
     */
     McColumnLogDO convertToDO(McColumnLogSaveReqVO mcColumnLogSaveReqVO);

    /**
     * DO to RespVO
     * @param mcColumnLogDO entity object
     * @return McColumnLogRespVO
     */
     McColumnLogRespVO convertToRespVO(McColumnLogDO mcColumnLogDO);

    /**
     * DOList to RespVOList
     * @param mcColumnLogDOList entity object list
     * @return List<McColumnLogRespVO>
     */
     List<McColumnLogRespVO> convertToRespVOList(List<McColumnLogDO> mcColumnLogDOList);
}
