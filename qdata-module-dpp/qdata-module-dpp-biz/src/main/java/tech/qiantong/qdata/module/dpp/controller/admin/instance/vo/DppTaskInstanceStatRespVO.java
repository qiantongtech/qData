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
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;
import java.util.Date;
import java.io.Serializable;

/**
 * 任务实例统计 Response VO 对象 DPP_TASK_INSTANCE_STAT
 *
 * @author qdata
 * @date 2026-08-24
 */
@Schema(description = "任务实例统计 Response VO")
@Data
public class DppTaskInstanceStatRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "项目id")
    @Schema(description = "项目id", example = "")
    private String projectId;

    @Excel(name = "项目名称")
    @Schema(description = "项目名称", example = "")
    private String projectName;

    @Excel(name = "任务id")
    @Schema(description = "任务id", example = "")
    private String taskId;

    @Excel(name = "任务名称")
    @Schema(description = "任务名称", example = "")
    private String taskName;

    @Excel(name = "任务类型")
    @Schema(description = "任务类型：1 数据集成、2 实时任务、3 数据开发、4 作业任务、5 整库同步", example = "1")
    private String taskType;

    @Excel(name = "实例id")
    @Schema(description = "实例id", example = "")
    private String instanceId;

    @Excel(name = "执行开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "执行开始时间", example = "")
    private Date startTime;

    @Excel(name = "执行结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "执行结束时间", example = "")
    private Date endTime;

    @Excel(name = "执行耗时")
    @Schema(description = "执行耗时", example = "")
    private Long duration;

    @Excel(name = "执行引擎")
    @Schema(description = "执行引擎：SPARK、FLINK、DATAX", example = "SPARK")
    private String executeEngine;

    @Excel(name = "调度器")
    @Schema(description = "调度器：DolphinScheduler、UNKNOWN", example = "DolphinScheduler")
    private String scheduler;

    @Excel(name = "触发方式")
    @Schema(description = "触发方式，详见 DppTaskTriggerTypeEnum", example = "MANUAL")
    private String triggerType;

    @Excel(name = "抽取量")
    @Schema(description = "抽取量", example = "")
    private Long readCount;

    @Excel(name = "写入量")
    @Schema(description = "写入量", example = "")
    private Long writeCount;

    @Excel(name = "执行人id")
    @Schema(description = "执行人id", example = "")
    private String executorId;

    @Excel(name = "执行人名称")
    @Schema(description = "执行人名称", example = "")
    private String executorName;

    @Excel(name = "是否有效;0：无效，1：有效")
    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志;1：已删除，0：未删除")
    @Schema(description = "删除标志;1：已删除，0：未删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
