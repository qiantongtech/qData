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

package tech.qiantong.qdata.module.dg.service.standard;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dg.controller.admin.standard.vo.DgDataElemPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.standard.vo.DgDataElemSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.standard.DgDataElemDO;

import java.util.List;

/**
 * Data Element Service Interface
 *
 * @author qdata
 * @date 2025-01-21
 */
public interface IDgDataElemService extends IService<DgDataElemDO> {

    /**
     * Get data element paginated list
     *
     * @param pageReqVO Pagination request
     * @return Data element paginated list
     */
    PageResult<DgDataElemDO> getDgDataElemPage(DgDataElemPageReqVO pageReqVO);

    List<DgDataElemDO> getDgDataElemList(DgDataElemPageReqVO pageReqVO);

    /**
     * Create data element
     *
     * @param createReqVO Data element information
     * @return Data element ID
     */
    Long createDgDataElem(DgDataElemSaveReqVO createReqVO);

    /**
     * Update data element
     *
     * @param updateReqVO Data element information
     */
    int updateDgDataElem(DgDataElemSaveReqVO updateReqVO);

    /**
     * Delete data element
     *
     * @param idList Data element IDs
     */
    int removeDgDataElem(List<Long> idList);

    /**
     * Get data element details
     *
     * @param id Data element ID
     * @return Data element
     */
    DgDataElemDO getDgDataElemById(Long id);

    /**
     * Update data element status
     *
     * @param id
     * @param status
     * @return
     */
    Boolean updateStatus(Long id, Long status);

}
