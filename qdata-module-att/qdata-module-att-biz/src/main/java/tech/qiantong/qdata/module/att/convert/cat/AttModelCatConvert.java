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
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttModelCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttModelCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttModelCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttModelCatDO;

import java.util.List;

/**
 * Logical Model Category Management Convert
 *
 * @author qdata
 * @date 2025-01-20
 */
@Mapper
public interface AttModelCatConvert {
    AttModelCatConvert INSTANCE = Mappers.getMapper(AttModelCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attModelCatPageReqVO Request parameters
     * @return AttModelCatDO
     */
     AttModelCatDO convertToDO(AttModelCatPageReqVO attModelCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attModelCatSaveReqVO Save request parameters
     * @return AttModelCatDO
     */
     AttModelCatDO convertToDO(AttModelCatSaveReqVO attModelCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attModelCatDO Entity object
     * @return AttModelCatRespVO
     */
     AttModelCatRespVO convertToRespVO(AttModelCatDO attModelCatDO);

    /**
     * Convert DOList to RespVOList
     * @param attModelCatDOList Entity object list
     * @return List<AttModelCatRespVO>
     */
     List<AttModelCatRespVO> convertToRespVOList(List<AttModelCatDO> attModelCatDOList);
}
