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

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeLogRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeLogSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeLogPageReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeLogDO;

/**
 * Data Integration Node Log Service Interface
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface IDppEtlNodeLogService extends IService<DppEtlNodeLogDO> {

    /**
     * Get data integration node log pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration node log pagination list
     */
    PageResult<DppEtlNodeLogDO> getDppEtlNodeLogPage(DppEtlNodeLogPageReqVO pageReqVO);

    DppEtlNodeLogDO getDppEtlNodeLogRespVOByReqVO(DppEtlNodeLogPageReqVO reqVO);

    /**
     * Create data integration node log
     *
     * @param createReqVO Data integration node log info
     * @return Data integration node log ID
     */
    Long createDppEtlNodeLog(DppEtlNodeLogSaveReqVO createReqVO);

    DppEtlNodeLogDO createDppEtlNodeLogNew(DppEtlNodeLogSaveReqVO dppEtlNodeLogSaveReqVO);

    List<DppEtlNodeLogDO> createDppEtlNodeLogBatch(List<DppEtlNodeLogSaveReqVO> dppEtlNodeLogSaveReqVOS);

    /**
     * Update data integration node log
     *
     * @param updateReqVO Data integration node log info
     */
    int updateDppEtlNodeLog(DppEtlNodeLogSaveReqVO updateReqVO);

    /**
     * Delete data integration node log
     *
     * @param idList Data integration node log ID list
     */
    int removeDppEtlNodeLog(Collection<Long> idList);

    /**
     * Get data integration node log detail
     *
     * @param id Data integration node log ID
     * @return Data integration node log
     */
    DppEtlNodeLogDO getDppEtlNodeLogById(Long id);

    /**
     * Get all data integration node log list
     *
     * @return Data integration node log list
     */
    List<DppEtlNodeLogDO> getDppEtlNodeLogList();

    /**
     * Get all data integration node log Map
     *
     * @return Data integration node log Map
     */
    Map<Long, DppEtlNodeLogDO> getDppEtlNodeLogMap();


    /**
     * Import data integration node log data
     *
     * @param importExcelList Data integration node log data list
     * @param isUpdateSupport Whether to support update. If already exists, update the data
     * @param operName        Operator
     * @return Result
     */
    String importDppEtlNodeLog(List<DppEtlNodeLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Get node info by code and version
     *
     * @param nodeCode
     * @param version
     * @return
     */
    DppEtlNodeLogDO getByNodeCodeAndVersion(String nodeCode, Integer version);

    /**
     * Get max version number by node code
     *
     * @param nodeCode
     * @return
     */
    Integer getMaxVersionByNodeCode(String nodeCode);

    /**
     * Get node info by task code and version
     *
     * @param taskCode
     * @param version
     * @return
     */
    List<DppEtlNodeLogDO> listByTaskCode(String taskCode, Integer version);
}
