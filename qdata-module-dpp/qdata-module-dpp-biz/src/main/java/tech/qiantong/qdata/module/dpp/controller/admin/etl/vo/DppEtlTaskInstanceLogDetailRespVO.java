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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Schema(description = "数据集成任务实例格式化日志详情 Response VO")
public class DppEtlTaskInstanceLogDetailRespVO {

    @Schema(description = "任务实例ID", example = "178252803754528")
    private Long taskInstanceId;

    @Schema(description = "任务名称", example = "清洗_水位异常值处理")
    private String taskName;

    @Schema(description = "任务实例状态", example = "6")
    private String status;

    @Schema(description = "任务实例状态名称", example = "失败")
    private String statusName;

    @Schema(description = "当前状态：waiting、running、success、failed、stopped、idle", example = "failed")
    private String currentStatus;

    @Schema(description = "开始时间", example = "2026-07-08 09:28:28")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "刷新时间，返回当前服务器时间", example = "2026-07-08 09:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refreshTime;

    @Schema(description = "运行时长", example = "2分18秒")
    private String duration;

    @Schema(description = "失败原因，从现有运行日志中提取", example = "NullPointerException")
    private String errorReason;

    @Schema(description = "失败阶段", example = "节点执行")
    private String failedStage;

    @Schema(description = "失败节点实例ID", example = "178252803754529")
    private Long failedNodeInstanceId;

    @Schema(description = "失败节点名称", example = "数据抽取")
    private String failedNodeName;

    @Schema(description = "完整错误详情，保留异常堆栈")
    private String errorDetail;

    @Schema(description = "格式化日志列表")
    private List<DppEtlTaskInstanceLogLineRespVO> logList;

    @Schema(description = "日志")
    private String log;
}
