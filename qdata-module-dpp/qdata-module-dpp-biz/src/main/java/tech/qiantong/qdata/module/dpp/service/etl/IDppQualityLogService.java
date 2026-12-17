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
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppQualityLogRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppQualityLogSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppQualityLogPageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.qa.vo.DppQualityTaskAssetReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppQualityLogDO;
/**
 * Data Quality Log Service Interface
 *
 * @author qdata
 * @date 2025-07-19
 */
public interface IDppQualityLogService extends IService<DppQualityLogDO> {

    /**
     * Get data quality log pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data quality log pagination list
     */
    PageResult<DppQualityLogDO> getDppQualityLogPage(DppQualityLogPageReqVO pageReqVO);

    /**
     * Create data quality log
     *
     * @param createReqVO Data quality log info
     * @return Data quality log ID
     */
    Long createDppQualityLog(DppQualityLogSaveReqVO createReqVO);

    /**
     * Update data quality log
     *
     * @param updateReqVO Data quality log info
     */
    int updateDppQualityLog(DppQualityLogSaveReqVO updateReqVO);

    /**
     * Delete data quality log
     *
     * @param idList Data quality log ID list
     */
    int removeDppQualityLog(Collection<Long> idList);

    /**
     * Get data quality log detail
     *
     * @param id Data quality log ID
     * @return Data quality log
     */
    DppQualityLogDO getDppQualityLogById(Long id);
    DppQualityLogDO selectPrevLogByIdWithWrapper(Long id);

    /**
     * Get data quality log detail
     * Asset specific
     * @return Data quality log
     */
    DppQualityLogDO getDppQualityLogById(DppQualityTaskAssetReqVO dppQualityTaskAssetReqVO);

    /**
     * Get all data quality log list
     *
     * @return Data quality log list
     */
    List<DppQualityLogDO> getDppQualityLogList();

    /**
     * Get all data quality log Map
     *
     * @return Data quality log Map
     */
    Map<Long, DppQualityLogDO> getDppQualityLogMap();


    /**
     * Import data quality log data
     *
     * @param importExcelList Data quality log data list
     * @param isUpdateSupport Whether to support update. If already exists, update the data
     * @param operName Operator
     * @return Result
     */
    String importDppQualityLog(List<DppQualityLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * Send data quality log message
     * @param id
     */
    void sendMessage(Long id);

    List<Map<String, Object>> selectDailyAggByQualityIdWithRange(String s, String startStr, String endStr);
}
