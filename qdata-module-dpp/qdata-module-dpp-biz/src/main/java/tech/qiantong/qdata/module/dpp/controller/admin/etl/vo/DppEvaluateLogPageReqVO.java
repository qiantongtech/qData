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
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;

/**
 * Evaluate Rule Result Request VO Object DPP_EVALUATE_LOG
 *
 * @author qdata
 * @date 2025-07-21
 */
@Schema(description = "Evaluate Rule Result Request VO")
@Data
public class DppEvaluateLogPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "Table Name", example = "")
    private String tableName;

    @Schema(description = "Column Name", example = "")
    private String columnName;

    @Schema(description = "Audit Rule Code", example = "")
    private String ruleCode;

    @Schema(description = "Audit Rule Name", example = "")
    private String ruleName;

    @Schema(description = "Quality Dimension", example = "")
    private String dimensionType;

    @Schema(description = "Rule Description", example = "")
    private String ruleDescription;

    @Schema(description = "Data Quality Record ID", example = "")
    private String taskLogId;

    @Schema(description = "Evaluate ID", example = "")
    private String evaluateId;

    @Schema(description = "Total", example = "")
    private Long total;

    @Schema(description = "Problem Total", example = "")
    private Long problemTotal;

    @Schema(description = "Check Time", example = "")
    private Date checkDate;

    @Excel(name = "Rule Custom Config, JSON Format")
    private String rule;


}
