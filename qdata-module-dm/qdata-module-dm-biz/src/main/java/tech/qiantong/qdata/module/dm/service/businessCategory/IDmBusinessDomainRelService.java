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

package tech.qiantong.qdata.module.dm.service.businessCategory;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.businessCategory.vo.DmBusinessDomainRelSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.businessCategory.DmBusinessDomainRelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Business Category Data Domain Relation Service Interface
 *
 * @author qdata
 * @date 2026-04-12
 */
public interface IDmBusinessDomainRelService extends IService<DmBusinessDomainRelDO> {

    /**
     * Get business category data domain relation page list
     *
     * @param pageReqVO Page request
     * @return Business category data domain relation page list
     */
    PageResult<DmBusinessDomainRelDO> getDmBusinessDomainRelPage(DmBusinessDomainRelPageReqVO pageReqVO);

    /**
     * Create business category data domain relation
     *
     * @param createReqVO Business category data domain relation information
     * @return Business category data domain relation ID
     */
    Long createDmBusinessDomainRel(DmBusinessDomainRelSaveReqVO createReqVO);

    /**
     * Update business category data domain relation
     *
     * @param updateReqVO Business category data domain relation information
     */
    int updateDmBusinessDomainRel(DmBusinessDomainRelSaveReqVO updateReqVO);

    /**
     * Delete business category data domain relation
     *
     * @param idList Business category data domain relation IDs
     */
    int removeDmBusinessDomainRel(Collection<Long> idList);

    /**
     * Get business category data domain relation details
     *
     * @param id Business category data domain relation ID
     * @return Business category data domain relation
     */
    DmBusinessDomainRelDO getDmBusinessDomainRelById(Long id);

    /**
     * Get all business category data domain relations
     *
     * @return Business category data domain relation list
     */
    List<DmBusinessDomainRelDO> getDmBusinessDomainRelList();

    /**
     * Get all business category data domain relations as Map
     *
     * @return Business category data domain relation Map
     */
    Map<Long, DmBusinessDomainRelDO> getDmBusinessDomainRelMap();


    /**
     * Import business category data domain relation data
     *
     * @param importExcelList Business category data domain relation data list
     * @param isUpdateSupport Whether to support update, if exists, update the data
     * @param operName Operation user
     * @return Result
     */
    String importDmBusinessDomainRel(List<DmBusinessDomainRelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    Integer removeDmBusinessDomainRelByDomainId(Long domainId, Long businessCategoryId);
}
