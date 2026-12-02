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

package tech.qiantong.qdata.module.dp.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnPageReqVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnRespVO;
import tech.qiantong.qdata.module.dp.controller.admin.model.vo.DpModelColumnSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.model.DpModelColumnDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Logical Model Column/Property Information Service Interface
 *
 * @author qdata
 * @date 2025-01-21
 */
public interface IDpModelColumnService extends IService<DpModelColumnDO> {

    /**
     * Get Logical Model Column/Property Information Paginated List
     *
     * @param pageReqVO Pagination Request
     * @return Logical Model Column/Property Information Paginated List
     */
    PageResult<DpModelColumnDO> getDpModelColumnPage(DpModelColumnPageReqVO pageReqVO);

    /**
     * Create Logical Model Column/Property Information
     *
     * @param createReqVO Logical Model Column/Property Information
     * @return Logical Model Column/Property Information ID
     */
    Long createDpModelColumn(DpModelColumnSaveReqVO createReqVO);

    /**
     * Update Logical Model Column/Property Information
     *
     * @param updateReqVO Logical Model Column/Property Information
     */
    int updateDpModelColumn(DpModelColumnSaveReqVO updateReqVO);

    /**
     * Delete Logical Model Column/Property Information
     *
     * @param idList Logical Model Column/Property Information ID
     */
    int removeDpModelColumn(Collection<Long> idList);

    /**
     * Batch Delete Logical Model Column/Property Information
     *
     * @param modelIdList Logical Model ID
     */
    int removeDpModelColumnByModelId(Collection<Long> modelIdList);

    /**
     * Get Logical Model Column/Property Information Details
     *
     * @param id Logical Model Column/Property Information ID
     * @return Logical Model Column/Property Information
     */
    DpModelColumnDO getDpModelColumnById(Long id);

    /**
     * Get All Logical Model Column/Property Information List
     *
     * @return Logical Model Column/Property Information List
     */
    List<DpModelColumnDO> getDpModelColumnList();
    List<DpModelColumnDO> getDpModelColumnList(DpModelColumnSaveReqVO createReqVO);

    long countByDpModelColumn(DpModelColumnSaveReqVO createReqVO);

    /**
     * Get All Logical Model Column/Property Information Map
     *
     * @return Logical Model Column/Property Information Map
     */
    Map<Long, DpModelColumnDO> getDpModelColumnMap();


    /**
     * Import Logical Model Column/Property Information Data
     *
     * @param importExcelList Logical Model Column/Property Information Data List
     * @param isUpdateSupport Whether to support update, if exists then update the data
     * @param operName Operator
     * @return Result
     */
    String importDpModelColumn(List<DpModelColumnRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Batch Insert Logical Model Column/Property Information Data
     *
     * @param dpModelColumnList Logical Model Column/Property Information Data List
     * @return Result
     */
    Boolean createDpModelColumnList(List<DpModelColumnSaveReqVO> dpModelColumnList);

    /**
     * Batch Update and Insert Logical Model Column/Property Information Data
     *
     * @param dpModelColumnList Logical Model Column/Property Information Data List
     * @return Result
     */
    Boolean updateDpModelColumnList(List<DpModelColumnSaveReqVO> dpModelColumnList);
}
