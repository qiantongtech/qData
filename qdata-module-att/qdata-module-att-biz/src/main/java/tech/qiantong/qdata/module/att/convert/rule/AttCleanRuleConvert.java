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

package tech.qiantong.qdata.module.att.convert.rule;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRulePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRuleRespVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRuleSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.rule.AttCleanRuleDO;

import java.util.List;

/**
 * Cleaning Rule Convert
 *
 * @author qdata
 * @date 2025-01-20
 */
@Mapper
public interface AttCleanRuleConvert {
    AttCleanRuleConvert INSTANCE = Mappers.getMapper(AttCleanRuleConvert.class);

    /**
     * Convert PageReqVO to DO
     * @param attCleanRulePageReqVO Request parameters
     * @return AttCleanRuleDO
     */
     AttCleanRuleDO convertToDO(AttCleanRulePageReqVO attCleanRulePageReqVO);

    /**
     * Convert SaveReqVO to DO
     * @param attCleanRuleSaveReqVO Save request parameters
     * @return AttCleanRuleDO
     */
     AttCleanRuleDO convertToDO(AttCleanRuleSaveReqVO attCleanRuleSaveReqVO);

    /**
     * Convert DO to RespVO
     * @param attCleanRuleDO Entity object
     * @return AttCleanRuleRespVO
     */
     AttCleanRuleRespVO convertToRespVO(AttCleanRuleDO attCleanRuleDO);

    /**
     * Convert DOList to RespVOList
     * @param attCleanRuleDOList Entity object list
     * @return List<AttCleanRuleRespVO>
     */
     List<AttCleanRuleRespVO> convertToRespVOList(List<AttCleanRuleDO> attCleanRuleDOList);
}
