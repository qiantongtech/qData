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

package tech.qiantong.qdata.module.dp.convert.model;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelMaterializedPageReqVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelMaterializedRespVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelMaterializedSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.model.DpModelMaterializedDO;

import java.util.List;

/**
 * Materialized Model Record Convert
 *
 * @author qdata
 * @date 2025-01-21
 */
@Mapper
public interface DpModelMaterializedConvert {
    DpModelMaterializedConvert INSTANCE = Mappers.getMapper(DpModelMaterializedConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dpModelMaterializedPageReqVO Request params
     * @return DpModelMaterializedDO
     */
     DpModelMaterializedDO convertToDO(DpModelMaterializedPageReqVO dpModelMaterializedPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dpModelMaterializedSaveReqVO Save request params
     * @return DpModelMaterializedDO
     */
     DpModelMaterializedDO convertToDO(DpModelMaterializedSaveReqVO dpModelMaterializedSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dpModelMaterializedDO Entity object
     * @return DpModelMaterializedRespVO
     */
     DpModelMaterializedRespVO convertToRespVO(DpModelMaterializedDO dpModelMaterializedDO);

    /**
     * Convert DOList to RespVOList
     * @param dpModelMaterializedDOList Entity object list
     * @return List<DpModelMaterializedRespVO>
     */
     List<DpModelMaterializedRespVO> convertToRespVOList(List<DpModelMaterializedDO> dpModelMaterializedDOList);
}
