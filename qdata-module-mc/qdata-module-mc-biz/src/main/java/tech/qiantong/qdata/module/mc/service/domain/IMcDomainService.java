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

package tech.qiantong.qdata.module.mc.service.domain;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.BatchDeleteCheck;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mc.controller.admin.domain.vo.McDomainPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.domain.vo.McDomainSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.domain.McDomainDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Business domain Service interface
 *
 * @author qdata
 * @date 2026-02-12
 */
public interface IMcDomainService extends IService<McDomainDO> {

    /**
     * Get a paginated list of business domains
     *
     * @param pageReqVO paging request
     * @return Business domain paging list
     */
    PageResult<McDomainDO> getMcDomainPage(McDomainPageReqVO pageReqVO);

    /**
     * Create business domain
     *
     * @param createReqVO business domain information
     * @return business domain number
     */
    Long createMcDomain(McDomainSaveReqVO createReqVO);

    /**
     * Update business domain
     *
     * @param updateReqVO business domain information
     */
    int updateMcDomain(McDomainSaveReqVO updateReqVO);

    /**
     * Delete business domain
     *
     * @param idList business domain number
     */
    int removeMcDomain(Collection<Long> idList);

    /**
     * Get business domain details
     *
     * @param id business domain number
     * @return business domain
     */
    McDomainDO getMcDomainById(Long id);

    /**
     * Get a list of all business domains
     *
     * @return business domain list
     */
    List<McDomainDO> getMcDomainList(McDomainPageReqVO mcDomain);

    /**
     * Get all business domain maps
     *
     * @return business domain map
     */
    Map<Long, McDomainDO> getMcDomainMap();

    /**
     * Batch deletion check, query the number that can be deleted and the number that cannot be deleted
     * @param ids
     * @return
     */
    BatchDeleteCheck<Long> batchDeleteCheck(List<Long> ids);
}
