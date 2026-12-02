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

package tech.qiantong.qdata.module.mc.api.task.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data integration scheduling information DTO object MC_TASK_SCHEDULER
 *
 * @author qdata
 * @date 2025-12-16
 */
@Data
public class McTaskSchedulerRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** task id */
    private Long taskId;

    /** scheduler id */
    private String jobId;

    /** scheduler */
    private String scheduler;

    /** Start time */
    private Date startTime;

    /** End time */
    private Date endTime;

    /** Time zone */
    private String timezoneId;

    /** cron expression */
    private String cronExpression;

    /** Failure strategy */
    private String failureStrategy;

    /** Scheduling status */
    private String status;

    /** Is it valid */
    private Boolean validFlag;

    /** Delete flag */
    private Boolean delFlag;


}
