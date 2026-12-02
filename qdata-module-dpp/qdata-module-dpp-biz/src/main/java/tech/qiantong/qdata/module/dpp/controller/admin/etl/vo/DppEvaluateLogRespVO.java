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

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Evaluate Rule Result Response VO Object DPP_EVALUATE_LOG
 *
 * @author qdata
 * @date 2025-07-21
 */
@Schema(description = "Evaluate Rule Result Response VO")
@Data
public class DppEvaluateLogRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "Table Name")
    @Schema(description = "Table Name", example = "")
    private String tableName;
    private Long datasourceId;

    @Excel(name = "Column Name")
    @Schema(description = "Column Name", example = "")
    private String columnName;

    @Excel(name = "Audit Rule Code")
    @Schema(description = "Audit Rule Code", example = "")
    private String ruleCode;

    @Excel(name = "Audit Rule Name")
    @Schema(description = "Audit Rule Name", example = "")
    private String ruleName;

    @Excel(name = "Quality Dimension")
    @Schema(description = "Quality Dimension", example = "")
    private String dimensionType;

    @Excel(name = "Rule Description")
    @Schema(description = "Rule Description", example = "")
    private String ruleDescription;

    @Excel(name = "Data Quality Record ID")
    @Schema(description = "Data Quality Record ID", example = "")
    private String taskLogId;

    @Excel(name = "Evaluate ID")
    @Schema(description = "Evaluate ID", example = "")
    private String evaluateId;

    @Excel(name = "Total")
    @Schema(description = "Total", example = "")
    private Long total;

    @Excel(name = "Problem Total")
    @Schema(description = "Problem Total", example = "")
    private Long problemTotal;

    @Excel(name = "Check Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Check Time", example = "")
    private Date checkDate;

    @Excel(name = "Valid")
    @Schema(description = "Valid", example = "")
    private Boolean validFlag;

    @Excel(name = "Delete Flag")
    @Schema(description = "Delete Flag", example = "")
    private Boolean delFlag;

    @Excel(name = "Created By")
    @Schema(description = "Created By", example = "")
    private String createBy;

    @Excel(name = "Creator ID")
    @Schema(description = "Creator ID", example = "")
    private Long creatorId;

    @Excel(name = "Create Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Create Time", example = "")
    private Date createTime;

    @Excel(name = "Updated By")
    @Schema(description = "Updated By", example = "")
    private String updateBy;

    @Excel(name = "Updater ID")
    @Schema(description = "Updater ID", example = "")
    private Long updaterId;

    @Excel(name = "Update Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Update Time", example = "")
    private Date updateTime;

    @Excel(name = "Remark")
    @Schema(description = "Remark", example = "")
    private String remark;

    @Excel(name = "Rule Custom Config, JSON Format")
    @Schema(description = "Rule Custom Config, JSON Format", example = "")
    private String rule;
    // Proportion
    private BigDecimal proportion;

    /** Data Source Name */
    private String datasourceType;
    private String datasourceName;


}
