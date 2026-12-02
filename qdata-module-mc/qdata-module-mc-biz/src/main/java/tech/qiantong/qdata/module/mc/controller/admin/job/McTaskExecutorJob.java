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

package tech.qiantong.qdata.module.mc.controller.admin.job;

import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.module.mc.service.task.IMcTaskService;

import javax.annotation.Resource;

/**
 * Quartz entry point for DPP.
 * Quartz invokes this endpoint when triggered, while the DPP task service performs the actual data integration.
 */
@Component("mcTaskExecutorJob")
public class McTaskExecutorJob {
    @Resource
    private IMcTaskService mcTaskService;

    /**
     * Quartz
     * Executes a collection task through the callback.
     *
     * @param id task ID
     * @return execution result
     */
    public void runExecuteTask(Long id) {
        try {
            mcTaskService.runDaDiscoveryTask(id);
            CommonResult.success(MessageUtils.messageWithFallback(
                    "mc.job.task.execute.success", "Task {0} executed successfully", id));
        } catch (NumberFormatException e) {
            CommonResult.error(GlobalErrorCodeConstants.ERROR.getCode(), MessageUtils.messageWithFallback(
                    "mc.job.task.id.invalid", "Invalid task ID format: {0}", id));
        } catch (Exception e) {
            CommonResult.error(GlobalErrorCodeConstants.ERROR.getCode(), MessageUtils.messageWithFallback(
                    "mc.job.task.execute.fail", "Task execution failed: {0}", e.getMessage()));
        }
    }
}
