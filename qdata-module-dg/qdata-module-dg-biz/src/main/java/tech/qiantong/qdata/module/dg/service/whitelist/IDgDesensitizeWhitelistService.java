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

package tech.qiantong.qdata.module.dg.service.whitelist;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistPageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.whitelist.DgDesensitizeWhitelistDO;
/**
 * Desensitize Whitelist Service Interface
 *
 * @author qdata
 * @date 2026-04-09
 */
public interface IDgDesensitizeWhitelistService extends IService<DgDesensitizeWhitelistDO> {

    /**
     * Get desensitize whitelist paginated list
     *
     * @param pageReqVO Pagination request
     * @return Desensitize whitelist paginated list
     */
    PageResult<DgDesensitizeWhitelistDO> getDgDesensitizeWhitelistPage(DgDesensitizeWhitelistPageReqVO pageReqVO);

    /**
     * Create desensitize whitelist
     *
     * @param createReqVO Desensitize whitelist information
     * @return Desensitize whitelist ID
     */
    Long createDgDesensitizeWhitelist(DgDesensitizeWhitelistSaveReqVO createReqVO);

    /**
     * Update desensitize whitelist
     *
     * @param updateReqVO Desensitize whitelist information
     */
    int updateDgDesensitizeWhitelist(DgDesensitizeWhitelistSaveReqVO updateReqVO);

    /**
     * Delete desensitize whitelist
     *
     * @param idList Desensitize whitelist IDs
     */
    int removeDgDesensitizeWhitelist(Collection<Long> idList);

    /**
     * Get desensitize whitelist details
     *
     * @param id Desensitize whitelist ID
     * @return Desensitize whitelist
     */
    DgDesensitizeWhitelistDO getDgDesensitizeWhitelistById(Long id);

    /**
     * Get all desensitize whitelist list
     *
     * @return Desensitize whitelist list
     */
    List<DgDesensitizeWhitelistDO> getDgDesensitizeWhitelistList();

    /**
     * Get all desensitize whitelist Map
     *
     * @return Desensitize whitelist Map
     */
    Map<Long, DgDesensitizeWhitelistDO> getDgDesensitizeWhitelistMap();


    /**
     * Import desensitize whitelist data
     *
     * @param importExcelList Desensitize whitelist data list
     * @param isUpdateSupport Whether to update support, if already exists, update the data
     * @param operName        Operator user
     * @return Result
     */
    String importDgDesensitizeWhitelist(List<DgDesensitizeWhitelistRespVO> importExcelList, boolean isUpdateSupport, String operName);

    // Query desensitize whitelist by category ID
    DgDesensitizeWhitelistDO getDgDesensitizeWhitelistByCategoryId(Long categoryId);
}
