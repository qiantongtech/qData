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

package tech.qiantong.qdata.module.mc.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.common.utils.DateUtils;
import tech.qiantong.qdata.module.mc.dal.dataobject.task.McTaskDO;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * Data integration scheduling information Create/modify Request VO MC_TASK_SCHEDULER
 *
 * @author qdata
 * @date 2025-12-16
 */
@Schema(description = "数据集成调度信息 Response VO")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class McTaskSchedulerSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "任务id", example = "")
    private Long taskId;

    @Schema(description = "调度器ID", example = "")
    @Size(max = 256, message = "调度器ID长度不能超过256个字符")
    private String jobId;

    @Schema(description = "DolphinScheduler任务编码（用于API调用）", example = "")
    @Size(max = 256, message = "任务编码长度不能超过256个字符")
    private String taskCode;

    @Schema(description = "调度引擎", example = "DOLPHINSCHEDULER")
    private String scheduler;

    @Schema(description = "开始时间", example = "")
    private Date startTime;

    @Schema(description = "结束时间", example = "")
    private Date endTime;

    @Schema(description = "时区", example = "")
    @Size(max = 256, message = "时区长度不能超过256个字符")
    private String timezoneId;

    @Schema(description = "cron表达式", example = "")
    @Size(max = 256, message = "cron表达式长度不能超过256个字符")
    private String cronExpression;

    @Schema(description = "失败策略", example = "")
    @Size(max = 256, message = "失败策略长度不能超过256个字符")
    private String failureStrategy;

    @Schema(description = "调度状态", example = "")
    @Size(max = 256, message = "调度状态长度不能超过256个字符")
    private String status;

    @Schema(description = "备注", example = "")
    @Size(max = 3000, message = "备注长度不能超过3000个字符")
    private String remark;


    public McTaskSchedulerSaveReqVO(McTaskDO dictType) {
        this.taskId = dictType.getId();
        this.jobId = null;

        Date nowDate = DateUtils.getNowDate();
        long currentTime = System.currentTimeMillis();
        Date date = new Date(currentTime + 100L * 365 * 24 * 60 * 60 * 1000);

        this.startTime = nowDate;
        this.endTime = date;

        this.timezoneId = "Asia/Shanghai";
        this.cronExpression = dictType.getCronExpression();

        this.failureStrategy = "0";
        this.status = "0";
    }
}
