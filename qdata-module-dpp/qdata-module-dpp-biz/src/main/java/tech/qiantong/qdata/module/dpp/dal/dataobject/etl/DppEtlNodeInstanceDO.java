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
 * Data Integration Node Instance DO - DPP_ETL_NODE_INSTANCE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@TableName(value = "DPP_ETL_NODE_INSTANCE")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DPP_ETL_NODE_INSTANCE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppEtlNodeInstanceDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task */
    private String taskType;

    /** Node instance name */
    private String name;

    /** Node type */
    private String nodeType;

    /** Node ID */
    private Long nodeId;

    /** Node code */
    private String nodeCode;

    /** Node version */
    private Integer nodeVersion;

    /** Task instance ID */
    private Long taskInstanceId;

    /** Task instance name */
    private String taskInstanceName;

    /** Project ID */
    private Long projectId;

    /** Project code */
    private String projectCode;

    /** Submit time */
    private Date submitTime;

    /** Start time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** End time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** Execute path */
    private String executePath;

    /** Log path */
    private String logPath;

    /** Node parameters */
    private String parameters;

    /** Node priority */
    private String priority;

    /** Retry times */
    private Integer retryTimes;

    /** Delay execution time (minutes) */
    private Integer delayTime;

    /** CPU quota */
    private Integer cpuQuota;

    /** Max memory */
    private Integer memoryMax;

    /** Status */
    private String status;

    /** Component type */
    private String componentType;

    /** DolphinScheduler ID */
    private Long dsId;

    /** DolphinScheduler task instance ID */
    private Long dsTaskInstanceId;

    /** Valid flag */
    private Boolean validFlag;

    /** Delete flag */
    @TableLogic
    private Boolean delFlag;

    /**
     * Person in charge name
     */
    @TableField(exist = false)
    private String personChargeName;

    /**
     * Run type
     */
    @TableField(exist = false)
    private String commandType;

    /** Semantic execution status used by the instance page. */
    @TableField(exist = false)
    private String currentStatus;

    /** Human-readable execution status name. */
    @TableField(exist = false)
    private String currentStatusName;

    /** Formatted running duration. */
    @TableField(exist = false)
    private String duration;
}
