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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * Evaluate Rule Result Create/Update Request VO DPP_EVALUATE_LOG
 *
 * @author qdata
 * @date 2025-07-21
 */
@Schema(description = "Evaluate Rule Result Response VO")
@Data
public class DppEvaluateLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Table Name", example = "")
    @Size(max = 256, message = "Table Name length cannot exceed 256 characters")
    private String tableName;

    @Schema(description = "Column Name", example = "")
    @Size(max = 256, message = "Column Name length cannot exceed 256 characters")
    private String columnName;

    @Schema(description = "Audit Rule Code", example = "")
    @Size(max = 256, message = "Audit Rule Code length cannot exceed 256 characters")
    private String ruleCode;

    @Schema(description = "Audit Rule Name", example = "")
    @Size(max = 256, message = "Audit Rule Name length cannot exceed 256 characters")
    private String ruleName;

    @Schema(description = "Quality Dimension", example = "")
    @Size(max = 256, message = "Quality Dimension length cannot exceed 256 characters")
    private String dimensionType;

    @Schema(description = "Rule Description", example = "")
    @Size(max = 256, message = "Rule Description length cannot exceed 256 characters")
    private String ruleDescription;

    @Schema(description = "Data Quality Record ID", example = "")
    @Size(max = 256, message = "Data Quality Record ID length cannot exceed 256 characters")
    private String taskLogId;

    @Schema(description = "Evaluate ID", example = "")
    @Size(max = 256, message = "Evaluate ID length cannot exceed 256 characters")
    private String evaluateId;

    @Schema(description = "Total", example = "")
    private Long total;

    @Schema(description = "Problem Total", example = "")
    private Long problemTotal;

    @Schema(description = "Check Time", example = "")
    private Date checkDate;

    @Schema(description = "Remark", example = "")
    @Size(max = 256, message = "Remark length cannot exceed 256 characters")
    private String remark;

    @Excel(name = "Rule Custom Config, JSON Format")
    @Schema(description = "Rule Custom Config, JSON Format", example = "")
    private String rule;


    List<DppEvaluateLogStatisticsVO> dppEvaluateLogStatisticsVOList;


}
