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

import lombok.*;

/**
 * Data Integration Node DTO - DPP_ETL_NODE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
public class DppEtlNodeRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Task Type; 1: Offline Task 2: Real-time Task 3: Data Development Task 4: Job Task 5：整库同步*/
    private String taskType;

    /** Node Type */
    private String type;

    /** Node Name */
    private String name;

    /** Node Code */
    private String code;

    /** Node Version */
    private Long version;

    /** Project ID */
    private Long projectId;

    /** Project Code */
    private String projectCode;

    /** Node Parameters */
    private String parameters;

    /** Task Priority */
    private String priority;

    /** Fail Retry Times */
    private Long failRetryTimes;

    /** Fail Retry Interval (Minutes) */
    private Long failRetryInterval;

    /** Timeout */
    private Long timeout;

    /** Delay Execution Time (Minutes) */
    private Long delayTime;

    /** CPU Quota */
    private Long cpuQuota;

    /** Max Memory */
    private Long memoryMax;

    /** Description */
    private String description;

    /** Component Type */
    private String componentType;

    /** DolphinScheduler ID */
    private Long dsId;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


}
