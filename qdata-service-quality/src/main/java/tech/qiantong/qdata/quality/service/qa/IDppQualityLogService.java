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

package tech.qiantong.qdata.quality.service.qa;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityLogPageReqVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityLogRespVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityLogSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data quality log Service interface
 *
 * @author qdata
 * @date 2025-07-19
 */
public interface IDppQualityLogService extends IService<DppQualityLogDO> {

    /**
     * Get a paginated list of data quality logs
     *
     * @param pageReqVO paging request
     * @return Data quality log paginated list
     */
    PageResult<DppQualityLogDO> getDppQualityLogPage(DppQualityLogPageReqVO pageReqVO);

    /**
     * Create data quality log
     *
     * @param createReqVO data quality log information
     * @return data quality log number
     */
    Long createDppQualityLog(DppQualityLogSaveReqVO createReqVO);

    /**
     * Update data quality log
     *
     * @param updateReqVO data quality log information
     */
    int updateDppQualityLog(DppQualityLogSaveReqVO updateReqVO);

    /**
     * Delete data quality logs
     *
     * @param idList data quality log number
     */
    int removeDppQualityLog(Collection<Long> idList);

    /**
     * Get data quality log details
     *
     * @param id data quality log number
     * @return data quality log
     */
    DppQualityLogDO getDppQualityLogById(Long id);

    /**
     * Get a list of all data quality logs
     *
     * @return Data quality log list
     */
    List<DppQualityLogDO> getDppQualityLogList();

    /**
     * Get all data quality log map
     *
     * @return Data quality log Map
     */
    Map<Long, DppQualityLogDO> getDppQualityLogMap();


    /**
     * Import data quality log data
     *
     * @param importExcelList Data quality log data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importDppQualityLog(List<DppQualityLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
