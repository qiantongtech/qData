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

package tech.qiantong.qdata.module.dpp.service.etl;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskExtPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskExtRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskExtSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskExtDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Integration Task Extended Data Service Interface
 *
 * @author qdata
 * @date 2025-04-16
 */
public interface IDppEtlTaskExtService extends IService<DppEtlTaskExtDO> {

    /**
     * Get data integration task extended data pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration task extended data pagination list
     */
    PageResult<DppEtlTaskExtDO> getDppEtlTaskExtPage(DppEtlTaskExtPageReqVO pageReqVO);

    /**
     * Create data integration task extended data
     *
     * @param createReqVO Data integration task extended data info
     * @return Data integration task extended data ID
     */
    Long createDppEtlTaskExt(DppEtlTaskExtSaveReqVO createReqVO);

    /**
     * Update data integration task extended data
     *
     * @param updateReqVO Data integration task extended data info
     */
    int updateDppEtlTaskExt(DppEtlTaskExtSaveReqVO updateReqVO);

    /**
     * Delete data integration task extended data
     *
     * @param idList Data integration task extended data ID list
     */
    int removeDppEtlTaskExt(Collection<Long> idList);

    /**
     * Get data integration task extended data detail
     *
     * @param id Data integration task extended data ID
     * @return Data integration task extended data
     */
    DppEtlTaskExtDO getDppEtlTaskExtById(Long id);

    /**
     * Get all data integration task extended data list
     *
     * @return Data integration task extended data list
     */
    List<DppEtlTaskExtDO> getDppEtlTaskExtList();

    /**
     * Get all data integration task extended data Map
     *
     * @return Data integration task extended data Map
     */
    Map<Long, DppEtlTaskExtDO> getDppEtlTaskExtMap();


    /**
     * Import data integration task extended data
     *
     * @param importExcelList Data integration task extended data list
     * @param isUpdateSupport Whether to support update. If already exists, update the data
     * @param operName        Operator
     * @return Result
     */
    String importDppEtlTaskExt(List<DppEtlTaskExtRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get info by task ID
     *
     * @param taskId
     * @return
     */
    DppEtlTaskExtDO getByTaskId(Long taskId);

}
