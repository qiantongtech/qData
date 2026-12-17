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

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * Data Integration Task Instance DTO - DPP_ETL_TASK_INSTANCE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
public class DppEtlTaskInstanceRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Task Instance Name */
    private String name;

    /** Task ID */
    private Long taskId;

    /** Task Code */
    private String taskCode;

    /** Task Version */
    private Long taskVersion;

    /** Status History (JSON List) */
    private String statusHistory;

    /** Person in Charge */
    private String personCharge;

    /** Project ID */
    private Long projectId;

    /** Project Code */
    private String projectCode;

    /** Start Time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** End Time */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** Run Times */
    private Integer runTimes;

    /** Command Type */
    private String commandType;

    /** Max Retry Times */
    private Long maxTryTimes;

    /** Failure Strategy */
    private String failureStrategy;

    /** Sub Task Flag */
    private String subTaskFlag;

    /** Status */
    private String status;

    /** DolphinScheduler ID */
    private Long dsId;

    /** job-id */
    private String jobId;

    /** 读取字节数 */
    private Long receivedBytes;

    /** 写入字节数 */
    private Long writeBytes;

    /** 读取条数 */
    private Long receivedCount;

    /** 写入条数 */
    private Long writeCount;

    /** 读取QPS */
    private BigDecimal receivedQps;

    /** 写入QPS */
    private BigDecimal writeQps;

    /** 读取字节/秒 */
    private BigDecimal receivedBytesPerSecond;

    /** 写入字节/秒 */
    private BigDecimal writeBytesPerSecond;

    /** Sink 已提交行数 */
    private Long committedCount;

    /** Sink 已提交速率（行/秒） */
    private BigDecimal committedQps;

    /** Sink 已提交字节数 */
    private Long committedBytes;

    /** Sink 已提交速率（字节/秒） */
    private BigDecimal committedBytesPerSecond;

    /** 中间队列积压条数 */
    private Long intermediateQueueSize;

    /** SeaTunnel 分表指标快照，保存为 JSON 数组字符串。 */
    private String tableMetricsJson;

    /** Whether the record is active */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


}
