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

package tech.qiantong.qdata.module.dp.service.dataElem;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemPageReqVO;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemRespVO;
import tech.qiantong.qdata.module.dp.controller.admin.dataElem.vo.DpDataElemSaveReqVO;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Element Service Interface
 *
 * @author qdata
 * @date 2025-01-21
 */
public interface IDpDataElemService extends IService<DpDataElemDO> {

    /**
     * Get data element paginated list
     *
     * @param pageReqVO Pagination request
     * @return Paginated list of data elements
     */
    PageResult<DpDataElemDO> getDpDataElemPage(DpDataElemPageReqVO pageReqVO);

    List<DpDataElemDO> getDpDataElemList(DpDataElemPageReqVO pageReqVO);

    /**
     * Create data element
     *
     * @param createReqVO Data element information
     * @return Data element ID
     */
    Long createDpDataElem(DpDataElemSaveReqVO createReqVO);

    /**
     * Update data element
     *
     * @param updateReqVO Data element information
     */
    int updateDpDataElem(DpDataElemSaveReqVO updateReqVO);

    /**
     * Delete data element
     *
     * @param idList Data element ID list
     */
    int removeDpDataElem(List<Long> idList);

    /**
     * Get data element details
     *
     * @param id Data element ID
     * @return Data element
     */
    DpDataElemDO getDpDataElemById(Long id);

    /**
     * Get all data element list
     *
     * @return Data element list
     */
    List<DpDataElemDO> getDpDataElemList();

    /**
     * Get all data element Map
     *
     * @return Data element Map
     */
    Map<Long, DpDataElemDO> getDpDataElemMap();


    /**
     * Import data element data
     *
     * @param importExcelList Data element data list
     * @param isUpdateSupport Whether to support update, if exists then update the data
     * @param operName        Operator
     * @return Result
     */
    String importDpDataElem(List<DpDataElemRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Update data element status
     *
     * @param id
     * @param status
     * @return
     */
    Boolean updateStatus(Long id, Long status);
}
