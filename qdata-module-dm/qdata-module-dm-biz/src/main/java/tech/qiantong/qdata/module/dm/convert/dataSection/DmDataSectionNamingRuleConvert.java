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

package tech.qiantong.qdata.module.dm.convert.dataSection;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRulePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;

import java.util.List;

/**
 * 数据板块-命名规则 Convert
 *
 * @author qdata
 * @date 2026-09-11
 */
@Mapper
public interface DmDataSectionNamingRuleConvert {
    DmDataSectionNamingRuleConvert INSTANCE = Mappers.getMapper(DmDataSectionNamingRuleConvert.class);

    /**
     * PageReqVO 转换为 DO
     * @param dmDataSectionNamingRulePageReqVO 请求参数
     * @return DmDataSectionNamingRuleDO
     */
     DmDataSectionNamingRuleDO convertToDO(DmDataSectionNamingRulePageReqVO dmDataSectionNamingRulePageReqVO);

    /**
     * SaveReqVO 转换为 DO
     * @param dmDataSectionNamingRuleSaveReqVO 保存请求参数
     * @return DmDataSectionNamingRuleDO
     */
     DmDataSectionNamingRuleDO convertToDO(DmDataSectionNamingRuleSaveReqVO dmDataSectionNamingRuleSaveReqVO);

    /**
     * DO 转换为 RespVO
     * @param dmDataSectionNamingRuleDO 实体对象
     * @return DmDataSectionNamingRuleRespVO
     */
     DmDataSectionNamingRuleRespVO convertToRespVO(DmDataSectionNamingRuleDO dmDataSectionNamingRuleDO);

    /**
     * DOList 转换为 RespVOList
     * @param dmDataSectionNamingRuleDOList 实体对象列表
     * @return List<DmDataSectionNamingRuleRespVO>
     */
     List<DmDataSectionNamingRuleRespVO> convertToRespVOList(List<DmDataSectionNamingRuleDO> dmDataSectionNamingRuleDOList);
}
