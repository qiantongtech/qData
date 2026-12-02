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
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTaskCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTaskCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttTaskCatSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttTaskCatDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data Integration Task Category Management Service Interface
 *
 * @author qdata
 * @date 2025-03-11
 */
public interface IAttTaskCatService extends IService<AttTaskCatDO> {

    /**
     * Get data integration task category management paginated list
     *
     * @param pageReqVO page request
     * @return data integration task category management paginated list
     */
    PageResult<AttTaskCatDO> getAttTaskCatPage(AttTaskCatPageReqVO pageReqVO);

    /**
     * Create data integration task category management
     *
     * @param createReqVO data integration task category management info
     * @return data integration task category management ID
     */
    Long createAttTaskCat(AttTaskCatSaveReqVO createReqVO);

    /**
     * Update data integration task category management
     *
     * @param updateReqVO data integration task category management info
     */
    int updateAttTaskCat(AttTaskCatSaveReqVO updateReqVO);

    /**
     * Check whether data integration tasks exist under the category or its descendants.
     */
    boolean hasIntegrationTask(Long id);

    /**
     * Check whether a category name is already used under the same parent.
     */
    boolean isNameUsed(Long id, Long parentId, String name);

    /**
     * Count data integration tasks directly associated with the category.
     */
    long getIntegrationTaskCount(Long id);

    /**
     * Delete data integration task category management
     *
     * @param idList data integration task category management ID list
     */
    int removeAttTaskCat(Collection<Long> idList);

    /**
     * Get data integration task category management details
     *
     * @param id data integration task category management ID
     * @return data integration task category management
     */
    AttTaskCatDO getAttTaskCatById(Long id);

    /**
     * Get all data integration task category management list
     *
     * @return data integration task category management list
     */
    List<AttTaskCatDO> getAttTaskCatList();

    /**
     * Get all data integration task category management list
     *
     * @return data integration task category management list
     */
    List<AttTaskCatDO> getAttTaskCatList(AttTaskCatPageReqVO reqVO);

    /**
     * Get all data integration task category management Map
     *
     * @return data integration task category management Map
     */
    Map<Long, AttTaskCatDO> getAttTaskCatMap();


    /**
     * Import data integration task category management data
     *
     * @param importExcelList data integration task category management data list
     * @param isUpdateSupport whether to support update, if already exists, update the data
     * @param operName operator
     * @return result
     */
    String importAttTaskCat(List<AttTaskCatRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Generate code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);
}
