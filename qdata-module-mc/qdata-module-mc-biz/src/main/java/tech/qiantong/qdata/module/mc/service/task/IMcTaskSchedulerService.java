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

package tech.qiantong.qdata.module.mc.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskSchedulerPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskSchedulerRespVO;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskSchedulerSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskSchedulerDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Data integration scheduling information Service interface
 *
 * @author qdata
 * @date 2025-12-16
 */
public interface IMcTaskSchedulerService extends IService<McTaskSchedulerDO> {

    /**
     * Obtain a paginated list of data integration scheduling information
     *
     * @param pageReqVO paging request
     * @return Data integration scheduling information paging list
     */
    PageResult<McTaskSchedulerDO> getMcTaskSchedulerPage(McTaskSchedulerPageReqVO pageReqVO);

    /**
     * Create data integration scheduling information
     *
     * @param createReqVO data integration scheduling information
     * @return Data integration scheduling information number
     */
    Long createMcTaskScheduler(McTaskSchedulerSaveReqVO createReqVO);

    /**
     * Update data integration scheduling information
     *
     * @param updateReqVO data integration scheduling information
     */
    int updateMcTaskScheduler(McTaskSchedulerSaveReqVO updateReqVO);

    /**
     * Delete data integration scheduling information
     *
     * @param idList Data integration scheduling information number
     */
    int removeMcTaskScheduler(Collection<Long> idList);

    /**
     * Get data integration scheduling information details
     *
     * @param id data integration scheduling information number
     * @return data integration scheduling information
     */
    McTaskSchedulerDO getMcTaskSchedulerById(Long id);

    McTaskSchedulerDO getMcTaskSchedulerBytaskId(Long taskId);

    /**
     * Get a list of all data integration scheduling information
     *
     * @return Data integration scheduling information list
     */
    List<McTaskSchedulerDO> getMcTaskSchedulerList();

    /**
     * Get all data integration scheduling information Map
     *
     * @return Data integration scheduling information Map
     */
    Map<Long, McTaskSchedulerDO> getMcTaskSchedulerMap();


    /**
     * Import data integration scheduling information data
     *
     * @param importExcelList Data integration scheduling information data list
     * @param isUpdateSupport Whether to update support, if it already exists, update the data
     * @param operName operating user
     * @return result
     */
    String importMcTaskScheduler(List<McTaskSchedulerRespVO> importExcelList, boolean isUpdateSupport, String operName);


    void updateReleaseSchedule(McTaskSchedulerSaveReqVO updateReqVO);
}
