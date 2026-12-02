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
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnPageReqVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnRespVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.model.DpModelColumnDO;

import java.util.List;

/**
 * Logical Model Column Convert
 *
 * @author qdata
 * @date 2025-01-21
 */
@Mapper
public interface DpModelColumnConvert {
    DpModelColumnConvert INSTANCE = Mappers.getMapper(DpModelColumnConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dpModelColumnPageReqVO Request params
     * @return DpModelColumnDO
     */
     DpModelColumnDO convertToDO(DpModelColumnPageReqVO dpModelColumnPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dpModelColumnSaveReqVO Save request params
     * @return DpModelColumnDO
     */
     DpModelColumnDO convertToDO(DpModelColumnSaveReqVO dpModelColumnSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dpModelColumnDO Entity object
     * @return DpModelColumnRespVO
     */
     DpModelColumnRespVO convertToRespVO(DpModelColumnDO dpModelColumnDO);

    /**
     * Convert DOList to RespVOList
     * @param dpModelColumnDOList Entity object list
     * @return List<DpModelColumnRespVO>
     */
     List<DpModelColumnRespVO> convertToRespVOList(List<DpModelColumnDO> dpModelColumnDOList);
}
