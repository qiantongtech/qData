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
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskInstanceLogPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.task.vo.McTaskInstanceLogSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskInstanceLogDO;

import java.util.Collection;
import java.util.List;

/**
 * Collection task instance-Log Service interface
 *
 * @author qdata
 * @date 2025-12-16
 */
public interface IMcTaskInstanceLogService extends IService<McTaskInstanceLogDO> {

    /**
     * Obtain collection task instance-log paging list
     *
     * @param pageReqVO paging request
     * @return Collection task instance-log paging list
     */
    PageResult<McTaskInstanceLogDO> getMcTaskInstanceLogPage(McTaskInstanceLogPageReqVO pageReqVO);

    /**
     * Create a collection task instance-log
     *
     * @param createReqVO collection task instance-log information
     * @return collection task instance-log number
     */
    Long createMcTaskInstanceLog(McTaskInstanceLogSaveReqVO createReqVO);

    /**
     * Update collection task instance-log
     *
     * @param updateReqVO collection task instance-log information
     */
    int updateMcTaskInstanceLog(McTaskInstanceLogSaveReqVO updateReqVO);

    /**
     * Delete collection task instance-log
     *
     * @param idList collection task instance-log number
     */
    int removeMcTaskInstanceLog(Collection<Long> idList);

    /**
     * Obtain collection task instance-log details
     *
     * @param id collection task instance-log number
     * @return collection task instance-log
     */
    McTaskInstanceLogDO getMcTaskInstanceLogById(Long id);

    /**
     * Get all collection task instances-log list
     *
     * @return Collection task instance-log list
     */
    List<McTaskInstanceLogDO> getMcTaskInstanceLogList();

    void taskInstanceLogAppend(Long taskInstanceId, Long taskId, String logStr);

    int saveOrUpdateByPk(McTaskInstanceLogDO entity);
}
