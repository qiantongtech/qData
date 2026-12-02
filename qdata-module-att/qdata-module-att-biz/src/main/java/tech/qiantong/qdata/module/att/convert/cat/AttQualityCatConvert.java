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
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttQualityCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttQualityCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttQualityCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttQualityCatDO;

import java.util.List;

/**
 * Data Quality Category Convert
 *
 * @author qdata
 * @date 2025-07-19
 */
@Mapper
public interface AttQualityCatConvert {
    AttQualityCatConvert INSTANCE = Mappers.getMapper(AttQualityCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attQualityCatPageReqVO Request parameters
     * @return AttQualityCatDO
     */
     AttQualityCatDO convertToDO(AttQualityCatPageReqVO attQualityCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attQualityCatSaveReqVO Save request parameters
     * @return AttQualityCatDO
     */
     AttQualityCatDO convertToDO(AttQualityCatSaveReqVO attQualityCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attQualityCatDO Entity object
     * @return AttQualityCatRespVO
     */
     AttQualityCatRespVO convertToRespVO(AttQualityCatDO attQualityCatDO);

    /**
     * Convert DOList to RespVOList
     * @param attQualityCatDOList Entity object list
     * @return List<AttQualityCatRespVO>
     */
     List<AttQualityCatRespVO> convertToRespVOList(List<AttQualityCatDO> attQualityCatDOList);
}
