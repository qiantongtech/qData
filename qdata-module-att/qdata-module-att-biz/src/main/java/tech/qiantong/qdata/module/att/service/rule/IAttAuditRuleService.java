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
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttAuditRulePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttAuditRuleRespVO;
import tech.qiantong.qdata.module.att.controller.admin.rule.vo.AttAuditRuleSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.rule.AttAuditRuleDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Audit Rule Service Interface
 *
 * @author qdata
 * @date 2025-01-20
 */
public interface IAttAuditRuleService extends IService<AttAuditRuleDO> {

    /**
     * Get audit rule paginated list
     *
     * @param pageReqVO Page request
     *  Audit rule paginated list
     */
    PageResult<AttAuditRuleDO> getAttAuditRulePage(AttAuditRulePageReqVO pageReqVO);

    /**
     * Create audit rule
     *
     * @param createReqVO Audit rule info
     *  Audit rule ID
     */
    Long createAttAuditRule(AttAuditRuleSaveReqVO createReqVO);

    /**
     * Update audit rule
     *
     * @param updateReqVO Audit rule info
     */
    int updateAttAuditRule(AttAuditRuleSaveReqVO updateReqVO);

    /**
     * Delete audit rule
     *
     * @param idList Audit rule ID list
     */
    int removeAttAuditRule(Collection<Long> idList);

    /**
     * Get audit rule details
     *
     * @param id Audit rule ID
     * @return Audit rule
     */
    AttAuditRuleDO getAttAuditRuleById(Long id);

    /**
     * Get all audit rule list
     *
     * @return Audit rule list
     */
    List<AttAuditRuleDO> getAttAuditRuleList();

    /**
     * Get all audit rule Map
     *
     * @return Audit rule Map
     */
    Map<Long, AttAuditRuleDO> getAttAuditRuleMap();

    /**
     * Import audit rule data
     *
     * @param importExcelList Audit rule data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName Operator
     * @return Result
     */
    String importAttAuditRule(List<AttAuditRuleRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get audit rule tree structure
     *
     * @param dataElemId Data element ID
     * @return Tree structure list
     */
    List<AttAuditRuleRespVO> getAttAuditRuleTree(Long dataElemId);
}
