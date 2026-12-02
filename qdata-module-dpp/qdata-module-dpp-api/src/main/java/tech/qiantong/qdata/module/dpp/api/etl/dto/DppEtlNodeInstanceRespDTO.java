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

package tech.qiantong.qdata.module.dpp.api.etl.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * Data Integration Node Instance DTO - DPP_ETL_NODE_INSTANCE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
public class DppEtlNodeInstanceRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Node Instance Name */
    private String name;

    /** Node Type */
    private String nodeType;

    /** Node ID */
    private Long nodeId;

    /** Node Code */
    private String nodeCode;

    /** Node Version */
    private Long nodeVersion;

    /** Task Instance ID */
    private Long taskInstanceId;

    /** Task Instance Name */
    private String taskInstanceName;

    /** Project ID */
    private Long projectId;

    /** Project Code */
    private String projectCode;

    /** Submit Time */
    private Date submitTime;

    /** Start Time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** End Time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** Execute Path */
    private String executePath;

    /** Log Path */
    private String logPath;

    /** Node Parameters */
    private String parameters;

    /** Node Priority */
    private String priority;

    /** Retry Times */
    private Long retryTimes;

    /** Retry Interval (Minutes) */
    private Long fretryInterval;

    /** Delay Execution Time (Minutes) */
    private Long delayTime;

    /** CPU Quota */
    private Long cpuQuota;

    /** Max Memory */
    private Long memoryMax;

    /** Status */
    private String status;

    /** DolphinScheduler ID */
    private Long dsId;

    /** DolphinScheduler Task Instance ID */
    private Long dsTaskInstanceId;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


}
