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

package tech.qiantong.qdata.module.dg.convert.dataCategoryCat;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategoryCat.DgDataCategoryCatDO;

/**
 * Data Category Category Convert
 *
 * @author FXB
 * @date 2026-04-07
 */
@Mapper
public interface DgDataCategoryCatConvert {
    DgDataCategoryCatConvert INSTANCE = Mappers.getMapper(DgDataCategoryCatConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dgDataCategoryCatPageReqVO request params
     * @return DgDataCategoryCatDO
     */
     DgDataCategoryCatDO convertToDO(DgDataCategoryCatPageReqVO dgDataCategoryCatPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dgDataCategoryCatSaveReqVO save request params
     * @return DgDataCategoryCatDO
     */
     DgDataCategoryCatDO convertToDO(DgDataCategoryCatSaveReqVO dgDataCategoryCatSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dgDataCategoryCatDO entity object
     * @return DgDataCategoryCatRespVO
     */
     DgDataCategoryCatRespVO convertToRespVO(DgDataCategoryCatDO dgDataCategoryCatDO);

    /**
     * Convert DO List to RespVO List
     * @param dgDataCategoryCatDOList entity object list
     * @return List<DgDataCategoryCatRespVO>
     */
     List<DgDataCategoryCatRespVO> convertToRespVOList(List<DgDataCategoryCatDO> dgDataCategoryCatDOList);
}
