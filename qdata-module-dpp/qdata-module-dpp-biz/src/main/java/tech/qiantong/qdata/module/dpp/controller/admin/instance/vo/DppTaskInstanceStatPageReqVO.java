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

package tech.qiantong.qdata.module.dpp.controller.admin.instance.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 任务实例统计 Request VO 对象 DPP_TASK_INSTANCE_STAT
 *
 * @author qdata
 * @date 2026-08-24
 */
@Schema(description = "任务实例统计 Request VO")
@Data
public class DppTaskInstanceStatPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "项目id", example = "")
    private String projectId;

    @Schema(description = "项目名称", example = "")
    private String projectName;

    @Schema(description = "任务id", example = "")
    private String taskId;

    @Schema(description = "任务名称", example = "")
    private String taskName;

    @Schema(description = "任务类型：1 数据集成、2 实时任务、3 数据开发、4 作业任务、5 整库同步", example = "1")
    private String taskType;

    @Schema(description = "实例id", example = "")
    private String instanceId;

    @Schema(description = "执行开始时间", example = "")
    private Date startTime;

    @Schema(description = "执行结束时间", example = "")
    private Date endTime;

    @Schema(description = "执行耗时", example = "")
    private Long duration;

    @Schema(description = "执行引擎：SPARK、FLINK、DATAX", example = "SPARK")
    private String executeEngine;

    @Schema(description = "调度器：DolphinScheduler、UNKNOWN", example = "DolphinScheduler")
    private String scheduler;

    @Schema(description = "触发方式，详见 DppTaskTriggerTypeEnum", example = "MANUAL")
    private String triggerType;

    @Schema(description = "抽取量", example = "")
    private Long readCount;

    @Schema(description = "写入量", example = "")
    private Long writeCount;

    @Schema(description = "执行人id", example = "")
    private String executorId;

    @Schema(description = "执行人名称", example = "")
    private String executorName;



    @Schema(description = "描述", example = "")
    private String description;


}
