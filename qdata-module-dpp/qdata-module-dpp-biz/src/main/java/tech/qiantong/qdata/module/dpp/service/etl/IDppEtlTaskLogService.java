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
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskLogPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskLogRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskLogSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data Integration Task Log Service Interface
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface IDppEtlTaskLogService extends IService<DppEtlTaskLogDO> {

    /**
     * Get data integration task log pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration task log pagination list
     */
    PageResult<DppEtlTaskLogDO> getDppEtlTaskLogPage(DppEtlTaskLogPageReqVO pageReqVO);

    DppEtlTaskLogRespVO getDppEtlTaskLogById(DppEtlTaskLogPageReqVO pageReqVO);

    /**
     * Create data integration task log
     *
     * @param createReqVO Data integration task log info
     * @return Data integration task log ID
     */
    Long createDppEtlTaskLog(DppEtlTaskLogSaveReqVO createReqVO);

    /**
     * Update data integration task log
     *
     * @param updateReqVO Data integration task log info
     */
    int updateDppEtlTaskLog(DppEtlTaskLogSaveReqVO updateReqVO);

    /**
     * Delete data integration task log
     *
     * @param idList Data integration task log ID list
     */
    int removeDppEtlTaskLog(Collection<Long> idList);

    /**
     * Get data integration task log detail
     *
     * @param id Data integration task log ID
     * @return Data integration task log
     */
    DppEtlTaskLogDO getDppEtlTaskLogById(Long id);

    /**
     * Get all data integration task log list
     *
     * @return Data integration task log list
     */
    List<DppEtlTaskLogDO> getDppEtlTaskLogList();

    /**
     * Get all data integration task log Map
     *
     * @return Data integration task log Map
     */
    Map<Long, DppEtlTaskLogDO> getDppEtlTaskLogMap();


    /**
     * Import data integration task log data
     *
     * @param importExcelList Data integration task log data list
     * @param isUpdateSupport Whether to support update. If already exists, update the data
     * @param operName        Operator
     * @return Result
     */
    String importDppEtlTaskLog(List<DppEtlTaskLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get max version number by task code
     *
     * @param taskCode
     * @return
     */
    Integer queryMaxVersionByCode(String taskCode);
}
