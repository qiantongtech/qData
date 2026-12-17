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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 任务实例统计 创建/修改 Request VO DPP_TASK_INSTANCE_STAT
 *
 * @author qdata
 * @date 2026-08-24
 */
@Schema(description = "任务实例统计 Response VO")
@Data
public class DppTaskInstanceStatSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "项目id", example = "")
    @Size(max = 512, message = "项目id长度不能超过512个字符")
    private String projectId;

    @Schema(description = "项目名称", example = "")
    @Size(max = 512, message = "项目名称长度不能超过512个字符")
    private String projectName;

    @Schema(description = "任务id", example = "")
    @Size(max = 512, message = "任务id长度不能超过512个字符")
    private String taskId;

    @Schema(description = "任务名称", example = "")
    @Size(max = 512, message = "任务名称长度不能超过512个字符")
    private String taskName;

    @Schema(description = "任务类型：1 数据集成、2 实时任务、3 数据开发、4 作业任务、5 整库同步", example = "1")
    @Size(max = 512, message = "任务类型长度不能超过512个字符")
    private String taskType;

    @Schema(description = "实例id", example = "")
    @Size(max = 512, message = "实例id长度不能超过512个字符")
    private String instanceId;

    @Schema(description = "执行开始时间", example = "")
    private Date startTime;

    @Schema(description = "执行结束时间", example = "")
    private Date endTime;

    @Schema(description = "执行耗时", example = "")
    private Long duration;

    @Schema(description = "执行引擎：SPARK、FLINK、DATAX", example = "SPARK")
    @Size(max = 512, message = "执行引擎长度不能超过512个字符")
    private String executeEngine;

    @Schema(description = "调度器：DolphinScheduler、UNKNOWN", example = "DolphinScheduler")
    @Size(max = 512, message = "调度器长度不能超过512个字符")
    private String scheduler;

    @Schema(description = "触发方式，详见 DppTaskTriggerTypeEnum", example = "MANUAL")
    @Size(max = 512, message = "触发方式长度不能超过512个字符")
    private String triggerType;

    @Schema(description = "抽取量", example = "")
    private Long readCount;

    @Schema(description = "写入量", example = "")
    private Long writeCount;

    @Schema(description = "执行人id", example = "")
    @Size(max = 512, message = "执行人id长度不能超过512个字符")
    private String executorId;

    @Schema(description = "执行人名称", example = "")
    @Size(max = 512, message = "执行人名称长度不能超过512个字符")
    private String executorName;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
