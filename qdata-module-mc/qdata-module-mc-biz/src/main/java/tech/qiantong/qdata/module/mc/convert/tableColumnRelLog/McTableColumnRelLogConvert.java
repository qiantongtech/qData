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

package tech.qiantong.qdata.module.mc.convert.tableColumnRelLog;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mc.controller.admin.tableColumnRelLog.vo.McTableColumnRelLogPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableColumnRelLog.vo.McTableColumnRelLogRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.tableColumnRelLog.vo.McTableColumnRelLogSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.tableColumnRelLog.McTableColumnRelLogDO;

import java.util.List;

/**
 * Metadata database and information and field information relationship-Log Convert
 *
 * @author qdata
 * @date 2026-03-10
 */
@Mapper
public interface McTableColumnRelLogConvert {
    McTableColumnRelLogConvert INSTANCE = Mappers.getMapper(McTableColumnRelLogConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcTableColumnRelLogPageReqVO request parameters
     * @return McTableColumnRelLogDO
     */
     McTableColumnRelLogDO convertToDO(McTableColumnRelLogPageReqVO mcTableColumnRelLogPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcTableColumnRelLogSaveReqVO Save request parameters
     * @return McTableColumnRelLogDO
     */
     McTableColumnRelLogDO convertToDO(McTableColumnRelLogSaveReqVO mcTableColumnRelLogSaveReqVO);

    /**
     * DO to RespVO
     * @param mcTableColumnRelLogDO entity object
     * @return McTableColumnRelLogRespVO
     */
     McTableColumnRelLogRespVO convertToRespVO(McTableColumnRelLogDO mcTableColumnRelLogDO);

    /**
     * DOList to RespVOList
     * @param mcTableColumnRelLogDOList entity object list
     * @return List<McTableColumnRelLogRespVO>
     */
     List<McTableColumnRelLogRespVO> convertToRespVOList(List<McTableColumnRelLogDO> mcTableColumnRelLogDOList);
}
