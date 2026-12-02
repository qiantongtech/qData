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

package tech.qiantong.qdata.module.dpp.convert.etl;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlSchedulerDO;

import java.util.List;

/**
 * Data Integration Schedule Info Convert
 *
 * @author qdata
 * @date 2025-02-13
 */
@Mapper
public interface DppEtlSchedulerConvert {
    DppEtlSchedulerConvert INSTANCE = Mappers.getMapper(DppEtlSchedulerConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dppEtlSchedulerPageReqVO request parameters
     * @return DppEtlSchedulerDO
     */
     DppEtlSchedulerDO convertToDO(DppEtlSchedulerPageReqVO dppEtlSchedulerPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dppEtlSchedulerSaveReqVO save request parameters
     * @return DppEtlSchedulerDO
     */
     DppEtlSchedulerDO convertToDO(DppEtlSchedulerSaveReqVO dppEtlSchedulerSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dppEtlSchedulerDO entity object
     * @return DppEtlSchedulerRespVO
     */
     DppEtlSchedulerRespVO convertToRespVO(DppEtlSchedulerDO dppEtlSchedulerDO);

    /**
     * Convert DO List to RespVO List
     * @param dppEtlSchedulerDOList entity object list
     * @return List<DppEtlSchedulerRespVO>
     */
     List<DppEtlSchedulerRespVO> convertToRespVOList(List<DppEtlSchedulerDO> dppEtlSchedulerDOList);
}
