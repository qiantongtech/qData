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
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskPageReqVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskRespVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityTaskDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * Data quality task Service interface
 *
 * @author Chaos
 * @date 2025-07-21
 */
public interface IDppQualityTaskService extends IService<DppQualityTaskDO> {

    /**
     * Get a paginated list of data quality tasks
     *
     * @param pageReqVO paging request
     * @return paginated list of data quality tasks
     */
    PageResult<DppQualityTaskDO> getDppQualityTaskPage(DppQualityTaskPageReqVO pageReqVO);

    /**
     * Create data quality tasks
     *
     * @param createReqVO data quality task information
     * @return data quality task number
     */
    Long createDppQualityTask(DppQualityTaskSaveReqVO createReqVO);

    /**
     * Update data quality tasks
     *
     * @param updateReqVO data quality task information
     */
    int updateDppQualityTask(DppQualityTaskSaveReqVO updateReqVO);

    /**
     * Delete data quality tasks
     *
     * @param idList data quality task number
     */
    int removeDppQualityTask(Collection<Long> idList);

    /**
     * Get data quality task details
     *
     * @param id data quality task number
     * @return data quality task
     */
    DppQualityTaskRespVO getDppQualityTaskById(Long id);

    /**
     * Get the full data quality task list
     *
     * @return Data quality task list
     */
    List<DppQualityTaskDO> getDppQualityTaskList();

    /**
     * Get a map of all data quality tasks
     *
     * @return Data quality task map
     */
    Map<Long, DppQualityTaskDO> getDppQualityTaskMap();


    /**
     * Import data quality task data
     *
     * @param importExcelList Data quality task data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importDppQualityTask(List<DppQualityTaskRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
