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
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttApiCatDO;

import java.util.List;

/**
 * Data Service Category Management Convert
 *
 * @author qdata
 * @date 2025-03-11
 */
@Mapper
public interface AttApiCatConvert {
    AttApiCatConvert INSTANCE = Mappers.getMapper(AttApiCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attApiCatPageReqVO Request parameters
     * @return AttApiCatDO
     */
     AttApiCatDO convertToDO(AttApiCatPageReqVO attApiCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attApiCatSaveReqVO Save request parameters
     * @return AttApiCatDO
     */
     AttApiCatDO convertToDO(AttApiCatSaveReqVO attApiCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attApiCatDO Entity object
     * @return AttApiCatRespVO
     */
     AttApiCatRespVO convertToRespVO(AttApiCatDO attApiCatDO);

    /**
     * Convert DOList to RespVOList
     * @param attApiCatDOList Entity object list
     * @return List<AttApiCatRespVO>
     */
     List<AttApiCatRespVO> convertToRespVOList(List<AttApiCatDO> attApiCatDOList);
}
