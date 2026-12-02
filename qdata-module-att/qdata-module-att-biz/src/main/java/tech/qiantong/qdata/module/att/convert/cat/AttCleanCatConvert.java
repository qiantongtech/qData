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

package tech.qiantong.qdata.module.att.convert.cat;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttCleanCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttCleanCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttCleanCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttCleanCatDO;

import java.util.List;

/**
 * Cleaning Rule Category Convert
 *
 * @author qdata
 * @date 2025-08-11
 */
@Mapper
public interface AttCleanCatConvert {
    AttCleanCatConvert INSTANCE = Mappers.getMapper(AttCleanCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attCleanCatPageReqVO Request parameters
     * @return AttCleanCatDO
     */
     AttCleanCatDO convertToDO(AttCleanCatPageReqVO attCleanCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attCleanCatSaveReqVO Save request parameters
     * @return AttCleanCatDO
     */
     AttCleanCatDO convertToDO(AttCleanCatSaveReqVO attCleanCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attCleanCatDO Entity object
     * @return AttCleanCatRespVO
     */
     AttCleanCatRespVO convertToRespVO(AttCleanCatDO attCleanCatDO);

    /**
     * Convert DOList to RespVOList
     * @param attCleanCatDOList Entity object list
     * @return List<AttCleanCatRespVO>
     */
     List<AttCleanCatRespVO> convertToRespVOList(List<AttCleanCatDO> attCleanCatDOList);
}
