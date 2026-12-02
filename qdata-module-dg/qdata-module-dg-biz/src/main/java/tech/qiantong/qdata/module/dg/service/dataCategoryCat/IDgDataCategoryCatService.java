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

package tech.qiantong.qdata.module.dg.service.dataCategoryCat;

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatSaveReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatPageReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategoryCat.DgDataCategoryCatDO;

/**
 * Data Category - Category Service Interface
 *
 * @author FXB
 * @date 2026-04-07
 */
public interface IDgDataCategoryCatService extends IService<DgDataCategoryCatDO> {

    /**
     * Get data category-category paginated list
     *
     * @param pageReqVO Pagination request
     * @return Data category-category paginated list
     */
    PageResult<DgDataCategoryCatDO> getDgDataCategoryCatPage(DgDataCategoryCatPageReqVO pageReqVO);

    /**
     * Create data category-category
     *
     * @param createReqVO Data category-category information
     * @return Data category-category ID
     */
    Long createDgDataCategoryCat(DgDataCategoryCatSaveReqVO createReqVO);

    /**
     * Update data category-category
     *
     * @param updateReqVO Data category-category information
     */
    int updateDgDataCategoryCat(DgDataCategoryCatSaveReqVO updateReqVO);

    /**
     * Delete data category-category
     *
     * @param idList Data category-category IDs
     */
    int removeDgDataCategoryCat(Collection<Long> idList);

    /**
     * Get data category-category details
     *
     * @param id Data category-category ID
     * @return Data category-category
     */
    DgDataCategoryCatDO getDgDataCategoryCatById(Long id);

    /**
     * Get all data category-category list
     *
     * @return Data category-category list
     */
    List<DgDataCategoryCatDO> getDgDataCategoryCatList();
    /**
     * Get all data category-category Map
     *
     * @return Data category-category Map
     */
    Map<Long, DgDataCategoryCatDO> getDgDataCategoryCatMap();


    /**
     * Import data category-category data
     *
     * @param importExcelList Data category-category data list
     * @param isUpdateSupport Whether to update support, if exists then update data
     * @param operName        Operator user
     * @return Result
     */
    String importDgDataCategoryCat(List<DgDataCategoryCatRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Generate code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);

    /**
     * Change all codes under the specified pid
     *
     * @param pid
     */
    void changeCodeByPid(Long pid, String parentCode);

}
