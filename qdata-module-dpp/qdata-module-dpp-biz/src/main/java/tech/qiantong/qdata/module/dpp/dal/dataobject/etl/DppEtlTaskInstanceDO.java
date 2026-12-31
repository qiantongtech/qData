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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Category ID */
    private Long catId;

    /** Category code */
    private String catCode;

    /** 类目名称 */
    @TableField(exist = false)
    private String catName;

    /** 创建人手机号 */
    @TableField(exist = false)
    private String createPhone;

    @TableField(exist = false)
    private String sourceLabel;

    @TableField(exist = false)
    private String sourceType;

    @TableField(exist = false)
    private String sinkLabel;

    @TableField(exist = false)
    private String sinkType;

    @TableField(exist = false)
    private Integer sourceTableTotal;

    @TableField(exist = false)
    private Integer targetTableTotal;

    /** 来源表与目标表的指标对照，由实例详情计算。 */
    @TableField(exist = false)
    private List<Map<String, String>> tableMappings;

    /**
     * Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task 5:整库同步
     */
    private String taskType;

    /** 整库实例按执行版本识别同步方式，不增加平台库字段。 */
    @TableField(exist = false)
    private String processType;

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
     *
     * Status;0：提交成功 1：正在执行 2:准备暂停 3：暂停 4：准备停止 5：停止 6：失败 7：成功 9：kill 12：延时执行  14：串行等待  15 ：准备锁定 16：锁定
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

    /** SeaTunnel 分表指标快照，含发现表数时以 JSON 对象保存。 */
    private String tableMetricsJson;

    /**
     * Valid flag
     */
    private Boolean validFlag;

    /**
     * Execution duration.
     */
    @TableField(exist = false)
    private String duration;

    /**
     * Current status display name.
     */
    @TableField(exist = false)
    private String currentStatusName;

    /**
     * Current semantic status.
     */
    @TableField(exist = false)
    private String currentStatus;

    /**
     * Current executing node.
     */
    @TableField(exist = false)
    private String currentNode;

    /**
     * Delete flag
     */
    @TableLogic
    private Boolean delFlag;
}
