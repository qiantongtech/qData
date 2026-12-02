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

package tech.qiantong.qdata.module.dg.convert.desensitizeRules;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeIntervalDO;

/**
 * Desensitization Interval Convert
 *
 * @author qdata
 * @date 2026-04-10
 */
@Mapper
public interface DgDesensitizeIntervalConvert {
    DgDesensitizeIntervalConvert INSTANCE = Mappers.getMapper(DgDesensitizeIntervalConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param dgDesensitizeIntervalPageReqVO request parameters
     * @return DgDesensitizeIntervalDO
     */
     DgDesensitizeIntervalDO convertToDO(DgDesensitizeIntervalPageReqVO dgDesensitizeIntervalPageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param dgDesensitizeIntervalSaveReqVO save request parameters
     * @return DgDesensitizeIntervalDO
     */
     DgDesensitizeIntervalDO convertToDO(DgDesensitizeIntervalSaveReqVO dgDesensitizeIntervalSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param dgDesensitizeIntervalDO entity object
     * @return DgDesensitizeIntervalRespVO
     */
     DgDesensitizeIntervalRespVO convertToRespVO(DgDesensitizeIntervalDO dgDesensitizeIntervalDO);

    /**
     * Convert DO List to RespVO List
     * @param dgDesensitizeIntervalDOList entity object list
     * @return List<DgDesensitizeIntervalRespVO>
     */
     List<DgDesensitizeIntervalRespVO> convertToRespVOList(List<DgDesensitizeIntervalDO> dgDesensitizeIntervalDOList);
}
