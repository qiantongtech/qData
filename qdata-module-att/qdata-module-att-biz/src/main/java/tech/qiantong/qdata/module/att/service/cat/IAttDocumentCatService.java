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

package tech.qiantong.qdata.module.att.service.cat;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDocumentCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDocumentCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttDocumentCatDO;

import java.util.List;
import java.util.Map;

/**
 * Standard Information Category Management Service Interface
 *
 * @author qdata
 * @date 2025-08-21
 */
public interface IAttDocumentCatService extends IService<AttDocumentCatDO> {

    /**
     * Get Standard Information Category Management paginated list
     *
     * @param pageReqVO Pagination request
     * @return Standard Information Category Management paginated list
     */
    PageResult<AttDocumentCatDO> getAttDocumentCatPage(AttDocumentCatPageReqVO pageReqVO);

    /**
     * Get all Standard Information Category Management list
     *
     * @param pageReqVO Pagination request
     * @return Standard Information Category Management list
     */
    List<AttDocumentCatDO> getAttDocumentCatList(AttDocumentCatPageReqVO pageReqVO);

    /**
     * Create Standard Information Category Management
     *
     * @param createReqVO Standard Information Category Management info
     * @return Standard Information Category Management ID
     */
    Long createAttDocumentCat(AttDocumentCatSaveReqVO createReqVO);

    /**
     * Update Standard Document Category Management
     *
     * @param updateReqVO Standard Document Category Management info
     */
    int updateAttDocumentCat(AttDocumentCatSaveReqVO updateReqVO);

    /**
     * Delete Standard Document Category Management
     *
     * @param id Standard Document Category Management ID
     */
    int removeAttDocumentCat(Long id);

    /**
     * Get Standard Document Category Management details
     *
     * @param id Standard Document Category Management ID
     * @return Standard Document Category Management
     */
    AttDocumentCatDO getAttDocumentCatById(Long id);

    /**
     * Get all Standard Document Category Management list
     *
     * @return Standard Document Category Management list
     */
    List<AttDocumentCatDO> getAttDocumentCatList();

    /**
     * Get all Standard Document Category Management Map
     *
     * @return Standard Document Category Management Map
     */
    Map<Long, AttDocumentCatDO> getAttDocumentCatMap();

    /**
     * Check if Standard Document Category Management has child nodes
     *
     * @param id Standard Document Category Management ID
     * @return true if exists, false otherwise
     */
    boolean hasChildByAttDocumentCatId(Long id);

    /**
     * Generate code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);


}
