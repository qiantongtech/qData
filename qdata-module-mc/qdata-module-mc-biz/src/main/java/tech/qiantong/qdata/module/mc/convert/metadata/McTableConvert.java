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

package tech.qiantong.qdata.module.mc.convert.metadata;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McTablePageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McTableRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McTableSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.metadata.McTableDO;

import java.util.List;

/**
 * Metadata information Convert
 *
 * @author qdata
 * @date 2026-02-11
 */
@Mapper
public interface McTableConvert {
    McTableConvert INSTANCE = Mappers.getMapper(McTableConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcTablePageReqVO request parameters
     * @return McTableDO
     */
     McTableDO convertToDO(McTablePageReqVO mcTablePageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcTableSaveReqVO save request parameters
     * @return McTableDO
     */
     McTableDO convertToDO(McTableSaveReqVO mcTableSaveReqVO);

    /**
     * DO to RespVO
     * @param mcTableDO entity object
     * @return McTableRespVO
     */
     McTableRespVO convertToRespVO(McTableDO mcTableDO);

    /**
     * DOList to RespVOList
     * @param mcTableDOList entity object list
     * @return List<McTableRespVO>
     */
     List<McTableRespVO> convertToRespVOList(List<McTableDO> mcTableDOList);
}
