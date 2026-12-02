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

package tech.qiantong.qdata.module.mc.convert.task;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskDO;

import java.util.List;

/**
 * Collection task Convert
 *
 * @author qdata
 * @date 2025-12-16
 */
@Mapper
public interface McTaskConvert {
    McTaskConvert INSTANCE = Mappers.getMapper(McTaskConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcTaskPageReqVO request parameters
     * @return McTaskDO
     */
     McTaskDO convertToDO(McTaskPageReqVO mcTaskPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcTaskSaveReqVO save request parameters
     * @return McTaskDO
     */
     McTaskDO convertToDO(McTaskSaveReqVO mcTaskSaveReqVO);

    /**
     * DO to RespVO
     * @param mcTaskDO entity object
     * @return McTaskRespVO
     */
     McTaskRespVO convertToRespVO(McTaskDO mcTaskDO);

    /**
     * DOList to RespVOList
     * @param mcTaskDOList entity object list
     * @return List<McTaskRespVO>
     */
     List<McTaskRespVO> convertToRespVOList(List<McTaskDO> mcTaskDOList);
}
