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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;
import java.util.Date;
import java.io.Serializable;

/**
 * Data Integration Task Instance Response VO Object DPP_ETL_TASK_INSTANCE
 *
 * @author qdata
 * @date 2025-02-13
 */
@Schema(description = "数据集成任务实例 Response VO")
@Data
public class DppEtlTaskInstanceRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "任务实例名称")
    @Schema(description = "任务实例名称", example = "")
    private String name;

    @Schema(description = "所属类目名称")
    private String catName;

    @Schema(description = "来源数据源名称")
    private String sourceLabel;

    @Schema(description = "来源数据源类型")
    private String sourceType;

    @Schema(description = "目标数据源名称")
    private String sinkLabel;

    @Schema(description = "目标数据源类型")
    private String sinkType;

    @Schema(description = "实例执行版本配置的来源表总数，无法确定时为空")
    private Integer sourceTableTotal;

    @Schema(description = "实例执行版本配置的目标表总数，无法确定时为空")
    private Integer targetTableTotal;

    @Schema(description = "来源表与目标表对照，包含 source 和 target 表路径")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<Map<String, String>> tableMappings;

    @Excel(name = "任务id")
    @Schema(description = "任务id", example = "")
    private Long taskId;

    @Excel(name = "任务编码")
    @Schema(description = "任务编码", example = "")
    private String taskCode;

    @Excel(name = "任务版本")
    @Schema(description = "任务版本", example = "")
    private Long taskVersion;

    @Excel(name = "状态历史(json列表)")
    @Schema(description = "状态历史(json列表)", example = "")
    private String statusHistory;

    @Excel(name = "责任人")
    @Schema(description = "责任人", example = "")
    private String personCharge;

    @Excel(name = "责任人名称")
    @Schema(description = "责任人名称", example = "")
    private String personChargeName;

    @Excel(name = "项目id")
    @Schema(description = "项目id", example = "")
    private Long projectId;

    @Excel(name = "项目编码")
    @Schema(description = "项目编码", example = "")
    private String projectCode;

    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始时间", example = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "结束时间", example = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Excel(name = "运行类型")
    @Schema(description = "运行类型", example = "")
    private String commandType;

    @Schema(description = "运行次数", example = "")
    private Integer runTimes;

    @Excel(name = "最大重试次数")
    @Schema(description = "最大重试次数", example = "")
    private Long maxTryTimes;

    @Excel(name = "失败策略")
    @Schema(description = "失败策略", example = "")
    private String failureStrategy;

    @Excel(name = "是否是子任务")
    @Schema(description = "是否是子任务", example = "")
    private String subTaskFlag;

    @Excel(name = "状态")
    @Schema(description = "状态", example = "")
    private String status;

    @Schema(description = "当前状态名称", example = "")
    private String currentStatusName;

    @Schema(description = "当前状态，waiting 等待，running 运行中，pausing 暂停中，pause 已暂停，stopping 停止中，stopped 停止，success 成功，failed 失败，idle 空闲", example = "failed")
    private String currentStatus;

    @Schema(description = "当前节点", example = "")
    private String currentNode;

    @Schema(description = "运行时长", example = "")
    private String duration;

    @Excel(name = "DolphinScheduler的id")
    @Schema(description = "DolphinScheduler 流程实例 ID")
    private Long dsId;

    /** job-id */
    @Schema(description = "SeaTunnel 作业 ID，提交回调前为空")
    private String jobId;

    @Schema(description = "整库同步方式，1 实时，2 离线")
    private String processType;

    /** 读取字节数 */
    @Schema(description = "读取字节数")
    private Long receivedBytes;

    /** 写入字节数 */
    @Schema(description = "写入字节数")
    private Long writeBytes;

    /** 读取条数 */
    @Schema(description = "读取条数")
    private Long receivedCount;

    /** 写入条数 */
    @Schema(description = "写入条数")
    private Long writeCount;

    /** 读取QPS */
    @Schema(description = "读取QPS")
    private BigDecimal receivedQps;

    /** 写入QPS */
    @Schema(description = "写入QPS")
    private BigDecimal writeQps;

    /** 读取字节/秒 */
    @Schema(description = "读取字节/秒")
    private BigDecimal receivedBytesPerSecond;

    /** 写入字节/秒 */
    @Schema(description = "写入字节/秒")
    private BigDecimal writeBytesPerSecond;

    /** Sink 已提交行数 */
    @Schema(description = "Sink 已提交行数")
    private Long committedCount;

    /** Sink 已提交速率（行/秒） */
    @Schema(description = "Sink 已提交速率（行/秒）")
    private BigDecimal committedQps;

    /** Sink 已提交字节数 */
    @Schema(description = "Sink 已提交字节数")
    private Long committedBytes;

    /** Sink 已提交速率（字节/秒） */
    @Schema(description = "Sink 已提交速率（字节/秒）")
    private BigDecimal committedBytesPerSecond;

    /** 中间队列积压条数 */
    @Schema(description = "中间队列积压条数")
    private Long intermediateQueueSize;

    /** SeaTunnel 分表指标快照，保存为 JSON 数组字符串。 */
    @Schema(description = "SeaTunnel 分表指标 JSON 数组字符串")
    private String tableMetricsJson;

    @Excel(name = "是否有效")
    @Schema(description = "是否有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志")
    @Schema(description = "删除标志", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Schema(description = "创建人手机号")
    private String createPhone;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
