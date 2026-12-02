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

package tech.qiantong.qdata.module.dp.service.document;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dp.controller.admin.document.vo.*;
import tech.qiantong.qdata.module.dp.dal.dataobject.document.DpDocumentDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Standard Document Registration Service Interface
 *
 * @author qdata
 * @date 2025-08-21
 */
public interface IDpDocumentService extends IService<DpDocumentDO> {

    /**
     * Get Standard Document Registration Paginated List
     *
     * @param pageReqVO Pagination Request
     * @return Standard Document Registration Paginated List
     */
    PageResult<DpDocumentDO> getDpDocumentPage(DpDocumentPageReqVO pageReqVO);

    /**
     * Get All Standard Document Registration List
     *
     * @return Standard Document Registration List
     */
    List<DpDocumentDO> getDpDocumentList(DpDocumentPageReqVO pageReqVO);

    /**
     * Create Standard Document Registration
     *
     * @param createReqVO Standard Document Registration Information
     * @return Standard Document Registration ID
     */
    Long createDpDocument(DpDocumentSaveReqVO createReqVO);

    /**
     * Update Standard Document Registration
     *
     * @param updateReqVO Standard Document Registration Information
     */
    int updateDpDocument(DpDocumentSaveReqVO updateReqVO);

    /**
     * Delete Standard Document Registration
     *
     * @param idList Standard Document Registration ID
     */
    int removeDpDocument(Collection<Long> idList);

    /**
     * Get Standard Document Registration Details
     *
     * @param id Standard Document Registration ID
     * @return Standard Document Registration
     */
    DpDocumentDO getDpDocumentById(Long id);

    /**
     * Get All Standard Document Registration List
     *
     * @return Standard Document Registration List
     */
    List<DpDocumentDO> getDpDocumentList();

    /**
     * Get All Standard Document Registration Map
     *
     * @return Standard Document Registration Map
     */
    Map<Long, DpDocumentDO> getDpDocumentMap();


    /**
     * Import Standard Document Registration Data
     *
     * @param importExcelList Standard Document Registration Data List
     * @param isUpdateSupport Whether to support update, if exists then update the data
     * @param operName Operator
     * @return Result
     */
    String importDpDocument(List<DpDocumentRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Standard Search Paginated List
     *
     * @param dpDocument
     * @return
     */
    PageResult<DpDocumentSearchRespVO> getDpDocumentSearchPage(DpDocumentSearchReqVO dpDocument);
}
