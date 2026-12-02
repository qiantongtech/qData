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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Integration Task DTO - DPP_ETL_TASK
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
public class DppEtlTaskRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Category ID */
    private Long catId;

    /** Category Code */
    private String catCode;

    /** Task Type */
    private String type;

    /** Task Name */
    private String name;

    /** Task Code */
    private String code;

    /** Task Version */
    private Long version;

    /** Project ID */
    private Long projectId;

    /** Project Code */
    private String projectCode;

    /** Person in Charge */
    private String personCharge;

    /**
     * Contact Number
     */
    private String contactNumber;

    /** Node Coordinate Information */
    private String locations;

    /** Description */
    private String description;

    /** Timeout */
    private Long timeout;

    /** Extraction Count */
    private Long extractionCount;

    @Schema(description = "Task Execution Strategy", example = "")
    private String executionType;

    /** Write Count */
    private Long writeCount;

    /** Task Status */
    private String status;

    /** DolphinScheduler ID */
    private Long dsId;

    /** Quartz scheduled task ID returned to identify the Quartz job bound to the task. */
    private Long quartzId;

    /** Scheduler */
    private String scheduler;

    /** Executor */
    private String actuator;

    /** Whether the record is active */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


}
