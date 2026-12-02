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

package tech.qiantong.qdata.module.att.service.rule;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRulePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRuleRespVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttCleanRuleSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttCleanCatDO;
import tech.qiantong.qdata.module.att.dal.dataobject.rule.AttCleanRuleDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Cleaning Rule Service Interface
 *
 * @author qdata
 * @date 2025-01-20
 */
public interface IAttCleanRuleService extends IService<AttCleanRuleDO> {

    /**
     * Get Cleaning Rule paginated list
     *
     * @param pageReqVO Page request
     * @return Cleaning Rule paginated list
     */
    PageResult<AttCleanRuleDO> getAttCleanRulePage(AttCleanRulePageReqVO pageReqVO);

    /**
     * Create Cleaning Rule
     *
     * @param createReqVO Cleaning Rule info
     * @return Cleaning Rule ID
     */
    Long createAttCleanRule(AttCleanRuleSaveReqVO createReqVO);

    /**
     * Update Cleaning Rule
     *
     * @param updateReqVO Cleaning Rule info
     */
    int updateAttCleanRule(AttCleanRuleSaveReqVO updateReqVO);

    /**
     * Delete Cleaning Rule
     *
     * @param idList Cleaning Rule ID list
     */
    int removeAttCleanRule(Collection<Long> idList);

    /**
     * Get Cleaning Rule details
     *
     * @param id Cleaning Rule ID
     * @return Cleaning Rule
     */
    AttCleanRuleDO getAttCleanRuleById(Long id);

    /**
     * Get all Cleaning Rule list
     *
     * @return Cleaning Rule list
     */
    List<AttCleanRuleDO> getAttCleanRuleList();
    List<AttCleanRuleRespVO> getAttCleanRuleList(AttCleanRulePageReqVO attCleanRule);

    /**
     * Get all Cleaning Rule Map
     *
     * @return Cleaning Rule Map
     */
    Map<Long, AttCleanRuleDO> getAttCleanRuleMap();

    /**
     * Import Cleaning Rule data
     *
     * @param importExcelList Cleaning Rule data list
     * @param isUpdateSupport Whether update is supported; if already exists, update the data
     * @param operName        Operator
     * @return Result
     */
    String importAttCleanRule(List<AttCleanRuleRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get Cleaning Rule tree structure
     *
     * @return Tree structure list
     */
    List<AttCleanRuleRespVO> getAttCleanRuleTree(Long dataElemId);

    List<AttCleanRuleRespVO> getCleaningRuleTree(Long[] dataElemId);

    /**
     * @param catCode {@link AttCleanCatDO#code}
     */
    Long getCount(String catCode);

}
