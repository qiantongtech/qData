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

package tech.qiantong.qdata.module.dm.convert.entity;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;

import java.util.List;

/**
 * 实体-流程事件关联关系 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmEntityFlowEventRelConvert {
    DmEntityFlowEventRelConvert INSTANCE = Mappers.getMapper(DmEntityFlowEventRelConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmEntityFlowEventRelPageReqVO 请求参数
     * @return DmEntityFlowEventRelDO
     */
     DmEntityFlowEventRelDO convertToDO(DmEntityFlowEventRelPageReqVO dmEntityFlowEventRelPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmEntityFlowEventRelSaveReqVO 保存请求参数
     * @return DmEntityFlowEventRelDO
     */
     DmEntityFlowEventRelDO convertToDO(DmEntityFlowEventRelSaveReqVO dmEntityFlowEventRelSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmEntityFlowEventRelDO 实体对象
     * @return DmEntityFlowEventRelRespVO
     */
     DmEntityFlowEventRelRespVO convertToRespVO(DmEntityFlowEventRelDO dmEntityFlowEventRelDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmEntityFlowEventRelDOList 实体对象列表
     * @return List<DmEntityFlowEventRelRespVO>
     */
     List<DmEntityFlowEventRelRespVO> convertToRespVOList(List<DmEntityFlowEventRelDO> dmEntityFlowEventRelDOList);
}
