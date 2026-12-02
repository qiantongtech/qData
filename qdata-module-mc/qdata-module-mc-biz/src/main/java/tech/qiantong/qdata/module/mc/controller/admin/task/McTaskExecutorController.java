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

package tech.qiantong.qdata.module.mc.controller.admin.task;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.module.mc.service.task.IMcTaskService;

import javax.annotation.Resource;

/**
 * Collection task executorController
 * Used for DolphinScheduler callback to perform collection tasks
 *
 * @author qdata
 * @date 2026-05-11
 */
@Tag(name = "采集任务执行器")
@RestController
@RequestMapping("/mc/taskExecutor")
@Validated
public class McTaskExecutorController extends BaseController {

    @Resource
    private IMcTaskService mcTaskService;

    /**
     * DolphinScheduler callback to perform collection tasks
     *
     * @param id task ID
     * @return execution result
     */
    @PutMapping("/runExecuteTask/{id}")
    public CommonResult<String> runExecuteTask(@PathVariable("id") Long id) {
        try {
            mcTaskService.runDaDiscoveryTask(id);
            return CommonResult.success(MessageUtils.message("mc.task.execute.success", id));
        } catch (NumberFormatException e) {
            return CommonResult.error( GlobalErrorCodeConstants.ERROR.getCode(), MessageUtils.message("mc.task.execute.id.format.error", id));
        } catch (Exception e) {
            return CommonResult.error( GlobalErrorCodeConstants.ERROR.getCode(), MessageUtils.message("mc.task.execute.fail", e.getMessage()));
        }
    }
}
