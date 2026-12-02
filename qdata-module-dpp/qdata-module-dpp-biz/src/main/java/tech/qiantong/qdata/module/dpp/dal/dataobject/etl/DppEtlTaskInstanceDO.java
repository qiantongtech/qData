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

package tech.qiantong.qdata.module.dpp.dal.dataobject.etl;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * Data Integration Task Instance DO - DPP_ETL_TASK_INSTANCE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@TableName(value = "DPP_ETL_TASK_INSTANCE")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DPP_ETL_TASK_INSTANCE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppEtlTaskInstanceDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Category ID
     */
    private Long catId;

    /**
     * Category code
     */
    private String catCode;

    /**
     * Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task
     */
    private String taskType;

    /**
     * Task instance name
     */
    private String name;

    /**
     * Task ID
     */
    private Long taskId;

    /**
     * Task code
     */
    private String taskCode;

    /**
     * Task version
     */
    private Integer taskVersion;

    /**
     * Status history (json list)
     */
    private String statusHistory;

    /**
     * Person in charge
     */
    private String personCharge;

    /**
     * Person in charge name
     */
    @TableField(exist = false)
    private String personChargeName;


    /**
     * Contact number
     */
    private String contactNumber;
    /**
     * Project ID
     */
    private Long projectId;

    /**
     * Project code
     */
    private String projectCode;

    /**
     * Schedule time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date scheduleTime;

    /**
     * Start time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * End time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * Run times
     */
    private Integer runTimes;

    /**
     * Run type
     */
    private String commandType;

    /**
     * Max retry times
     */
    private Integer maxTryTimes;

    /**
     * Failure strategy
     */
    private String failureStrategy;

    /**
     * Sub task flag
     */
    private String subTaskFlag;

    /**
     * Status
     */
    private String status;

    /**
     * Parent task instance ID; only has value when it's a sub-task
     */
    private Long parentTaskInstanceId;

    /**
     * Parent node instance ID; only has value when it's a sub-task
     */
    private Long parentNodeInstanceId;

    /**
     * DolphinScheduler ID
     */
    private Long dsId;

    /**
     * Valid flag
     */
    private Boolean validFlag;

    /** Execution duration. */
    @TableField(exist = false)
    private String duration;

    /** Current status display name. */
    @TableField(exist = false)
    private String currentStatusName;

    /** Current semantic status. */
    @TableField(exist = false)
    private String currentStatus;

    /** Current executing node. */
    @TableField(exist = false)
    private String currentNode;

    /**
     * Delete flag
     */
    @TableLogic
    private Boolean delFlag;
}
