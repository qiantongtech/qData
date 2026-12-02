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
import tech.qiantong.qdata.quality.controller.qa.vo.DppEvaluateLogPageReqVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppEvaluateLogRespVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppEvaluateLogSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppEvaluateLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Evaluation rule result Service interface
 *
 * @author qdata
 * @date 2025-07-21
 */
public interface IDppEvaluateLogService extends IService<DppEvaluateLogDO> {

    /**
     * Get a paginated list of evaluation rule results
     *
     * @param pageReqVO paging request
     * @return paging list of evaluation rule results
     */
    PageResult<DppEvaluateLogDO> getDppEvaluateLogPage(DppEvaluateLogPageReqVO pageReqVO);

    /**
     * Create evaluation rule results
     *
     * @param createReqVO evaluation rule result information
     * @return evaluation rule result number
     */
    Long createDppEvaluateLog(DppEvaluateLogSaveReqVO createReqVO);

    /**
     * Update evaluation rule results
     *
     * @param updateReqVO evaluation rule result information
     */
    int updateDppEvaluateLog(DppEvaluateLogSaveReqVO updateReqVO);

    /**
     * Delete evaluation rule results
     *
     * @param idList evaluation rule result number
     */
    int removeDppEvaluateLog(Collection<Long> idList);

    /**
     * Get details of evaluation rules results
     *
     * @param id evaluation rule result number
     * @return evaluation rule results
     */
    DppEvaluateLogDO getDppEvaluateLogById(Long id);

    /**
     * Get a list of all evaluation rule results
     *
     * @return Evaluation rule result list
     */
    List<DppEvaluateLogDO> getDppEvaluateLogList();

    /**
     * Get all evaluation rule results Map
     *
     * @return Evaluation rule results Map
     */
    Map<Long, DppEvaluateLogDO> getDppEvaluateLogMap();


    /**
     * Import evaluation rule result data
     *
     * @param importExcelList Evaluation rule result data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importDppEvaluateLog(List<DppEvaluateLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
