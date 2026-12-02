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
import tech.qiantong.qdata.common.annotation.Excel;

import java.util.Date;
import java.util.List;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-26 15:30
 **/
@Data
public class DppEtlTaskInstanceTreeListRespVO {

    private String dataId;

    private Long id;

    @Excel(name = "Instance Name")
    @Schema(description = "Instance Name", example = "")
    private String name;

    @Excel(name = "Task Name")
    @Schema(description = "Task Name, only for instance nodes", example = "")
    private String taskName;

    @Excel(name = "Code")
    @Schema(description = "Task Code", example = "")
    private String code;

    @Excel(name = "Schedule Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Schedule Time", example = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date scheduleTime;

    @Excel(name = "Start Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Start Time", example = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Excel(name = "End Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "End Time", example = "")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Excel(name = "Duration", width = 30)
    @Schema(description = "Duration", example = "")
    private String duration;

    @Schema(description = "Run Times", example = "")
    private Integer runTimes;

    @Excel(name = "Command Type")
    @Schema(description = "Command Type", example = "")
    private String commandType;

    @Excel(name = "Sub-task Flag")
    @Schema(description = "Sub-task Flag", example = "")
    private String subTaskFlag;

    @Excel(name = "Status")
    @Schema(description = "Status", example = "")
    private String status;

    @Schema(description = "数据类型 1:Job Task Instance 2:Job Task Node Instance 3:Sub-task Node Instance", example = "")
    private String dataType;

    @Schema(description = "Node Type", example = "")
    private String nodeType;

    @Schema(description = "Log", example = "")
    private String logPath;

    private boolean hasChildren;

    private Long taskInstanceId;

    private Long nodeInstanceId;

    private List<DppEtlTaskInstanceTreeListRespVO> children;
}
