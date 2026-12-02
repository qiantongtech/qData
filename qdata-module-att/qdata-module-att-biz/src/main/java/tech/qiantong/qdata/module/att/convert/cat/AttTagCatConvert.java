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
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTagCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttTagCatDO;

import java.util.List;

/**
 * Tag Category Management Convert
 *
 * @author qdata
 * @date 2025-07-11
 */
@Mapper
public interface AttTagCatConvert {
    AttTagCatConvert INSTANCE = Mappers.getMapper(AttTagCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attTagCatPageReqVO Request parameters
     * @return AttTagCatDO
     */
     AttTagCatDO convertToDO(AttTagCatPageReqVO attTagCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attTagCatSaveReqVO Save request parameters
     * @return AttTagCatDO
     */
     AttTagCatDO convertToDO(AttTagCatSaveReqVO attTagCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attTagCatDO Entity object
     * @return AttTagCatRespVO
     */
     AttTagCatRespVO convertToRespVO(AttTagCatDO attTagCatDO);

    /**
     * Convert DOList to RespVOList
     * @param attTagCatDOList Entity object list
     * @return List<AttTagCatRespVO>
     */
     List<AttTagCatRespVO> convertToRespVOList(List<AttTagCatDO> attTagCatDOList);
}
