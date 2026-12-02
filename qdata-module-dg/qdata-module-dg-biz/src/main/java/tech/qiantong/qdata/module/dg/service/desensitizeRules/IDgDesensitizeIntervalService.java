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
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeIntervalPageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeIntervalDO;
/**
 * Desensitize Interval Service Interface
 *
 * @author qdata
 * @date 2026-04-10
 */
public interface IDgDesensitizeIntervalService extends IService<DgDesensitizeIntervalDO> {

    /**
     * Get desensitize interval paginated list
     *
     * @param pageReqVO Pagination request
     * @return Desensitize interval paginated list
     */
    PageResult<DgDesensitizeIntervalDO> getDgDesensitizeIntervalPage(DgDesensitizeIntervalPageReqVO pageReqVO);

    /**
     * Create desensitize interval
     *
     * @param createReqVO Desensitize interval information
     * @return Desensitize interval ID
     */
    Long createDgDesensitizeInterval(DgDesensitizeIntervalSaveReqVO createReqVO);

    /**
     * Update desensitize interval
     *
     * @param updateReqVO Desensitize interval information
     */
    int updateDgDesensitizeInterval(DgDesensitizeIntervalSaveReqVO updateReqVO);

    /**
     * Delete desensitize interval
     *
     * @param idList Desensitize interval IDs
     */
    int removeDgDesensitizeInterval(Collection<Long> idList);

    /**
     * Get desensitize interval details
     *
     * @param id Desensitize interval ID
     * @return Desensitize interval
     */
    DgDesensitizeIntervalDO getDgDesensitizeIntervalById(Long id);

    /**
     * Get all desensitize interval list
     *
     * @return Desensitize interval list
     */
    List<DgDesensitizeIntervalDO> getDgDesensitizeIntervalList();

    /**
     * Get all desensitize interval Map
     *
     * @return Desensitize interval Map
     */
    Map<Long, DgDesensitizeIntervalDO> getDgDesensitizeIntervalMap();


    /**
     * Import desensitize interval data
     *
     * @param importExcelList Desensitize interval data list
     * @param isUpdateSupport Whether to update support, if already exists, update the data
     * @param operName        Operator user
     * @return Result
     */
    String importDgDesensitizeInterval(List<DgDesensitizeIntervalRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
