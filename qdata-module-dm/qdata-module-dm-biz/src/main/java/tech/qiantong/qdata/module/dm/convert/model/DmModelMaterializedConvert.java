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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelMaterializedPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelMaterializedRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelMaterializedSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;

import java.util.List;

/**
 * 物化模型记录 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmModelMaterializedConvert {
    DmModelMaterializedConvert INSTANCE = Mappers.getMapper(DmModelMaterializedConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmModelMaterializedPageReqVO 请求参数
     * @return DmModelMaterializedDO
     */
     DmModelMaterializedDO convertToDO(DmModelMaterializedPageReqVO dmModelMaterializedPageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmModelMaterializedSaveReqVO 保存请求参数
     * @return DmModelMaterializedDO
     */
     DmModelMaterializedDO convertToDO(DmModelMaterializedSaveReqVO dmModelMaterializedSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmModelMaterializedDO 实体对象
     * @return DmModelMaterializedRespVO
     */
     DmModelMaterializedRespVO convertToRespVO(DmModelMaterializedDO dmModelMaterializedDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmModelMaterializedDOList 实体对象列表
     * @return List<DmModelMaterializedRespVO>
     */
     List<DmModelMaterializedRespVO> convertToRespVOList(List<DmModelMaterializedDO> dmModelMaterializedDOList);
}
