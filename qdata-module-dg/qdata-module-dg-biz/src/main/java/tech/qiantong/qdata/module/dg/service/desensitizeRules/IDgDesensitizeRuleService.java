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

package tech.qiantong.qdata.module.dg.service.desensitizeRules;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRulePageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeRuleDO;
/**
 * Desensitize Rule Service Interface
 *
 * @author qdata
 * @date 2026-04-10
 */
public interface IDgDesensitizeRuleService extends IService<DgDesensitizeRuleDO> {

    /**
     * Get desensitize rule paginated list
     *
     * @param pageReqVO Pagination request
     * @return Desensitize rule paginated list
     */
    PageResult<DgDesensitizeRuleDO> getDgDesensitizeRulePage(DgDesensitizeRulePageReqVO pageReqVO);

    /**
     * Create desensitize rule
     *
     * @param createReqVO Desensitize rule information
     * @return Desensitize rule ID
     */
    Long createDgDesensitizeRule(DgDesensitizeRuleSaveReqVO createReqVO);

    /**
     * Update desensitize rule
     *
     * @param updateReqVO Desensitize rule information
     */
    int updateDgDesensitizeRule(DgDesensitizeRuleSaveReqVO updateReqVO);

    /**
     * Delete desensitize rule
     *
     * @param idList Desensitize rule IDs
     */
    int removeDgDesensitizeRule(Collection<Long> idList);

    /**
     * Get desensitize rule details
     *
     * @param id Desensitize rule ID
     * @return Desensitize rule
     */
    DgDesensitizeRuleDO getDgDesensitizeRuleById(Long id);

    /**
     * Get all desensitize rule list
     *
     * @return Desensitize rule list
     */
    List<DgDesensitizeRuleDO> getDgDesensitizeRuleList();

    /**
     * Get all desensitize rule Map
     *
     * @return Desensitize rule Map
     */
    Map<Long, DgDesensitizeRuleDO> getDgDesensitizeRuleMap();


    /**
     * Import desensitize rule data
     *
     * @param importExcelList Desensitize rule data list
     * @param isUpdateSupport Whether to update support, if already exists, update the data
     * @param operName        Operator user
     * @return Result
     */
    String importDgDesensitizeRule(List<DgDesensitizeRuleRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get rule count by category IDs
     *
     * @param idList Category ID array
     * @return Rule count
     */
    Long getCountByCategoryIds(Collection<Long> idList);
    DgDesensitizeRuleDO getDgDesensitizeRuleByDataCategoryId(Long dataCategoryId);
}
