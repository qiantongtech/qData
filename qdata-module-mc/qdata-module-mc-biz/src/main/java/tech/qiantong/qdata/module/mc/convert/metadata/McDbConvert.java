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
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McDbPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McDbRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.metadata.vo.McDbSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.metadata.McDbDO;

import java.util.List;

/**
 * Database Convert
 *
 * @author qdata
 * @date 2026-02-11
 */
@Mapper
public interface McDbConvert {
    McDbConvert INSTANCE = Mappers.getMapper(McDbConvert.class);

    /**
     * PageReqVO converted to DO
     * @param mcDbPageReqVO request parameters
     * @return McDbDO
     */
     McDbDO convertToDO(McDbPageReqVO mcDbPageReqVO);

    /**
     * SaveReqVO converted to DO
     * @param mcDbSaveReqVO save request parameters
     * @return McDbDO
     */
     McDbDO convertToDO(McDbSaveReqVO mcDbSaveReqVO);

    /**
     * DO to RespVO
     * @param mcDbDO entity object
     * @return McDbRespVO
     */
     McDbRespVO convertToRespVO(McDbDO mcDbDO);

    /**
     * DOList to RespVOList
     * @param mcDbDOList entity object list
     * @return List<McDbRespVO>
     */
     List<McDbRespVO> convertToRespVOList(List<McDbDO> mcDbDOList);
}
