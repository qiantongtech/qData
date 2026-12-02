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

import java.io.Serializable;

/**
 * Online Form Designer Response VO Object DPP_ONL_DESFORM
 *
 * @author qdata
 * @date 2025-04-09
 */
@Schema(description = "Online Form Designer Response VO")
@Data
public class DppOnlDesformAndFormDataRespVO implements Serializable {

    private static final long serialVersionUID = 1L;


    @Excel(name = "ID")
    @Schema(description = "ID", example = "")
    private Long id;

    @Excel(name = "Form Name")
    @Schema(description = "Form Name", example = "")
    private String desformName;

    @Excel(name = "Form Code")
    @Schema(description = "Form Code", example = "")
    private String desformCode;

    @Excel(name = "Form JSON")
    @Schema(description = "Form JSON", example = "")
    private String desformJson;

    @Excel(name = "Form Data")
    @Schema(description = "Form Data", example = "")
    private String desformData;

    @Excel(name = "Save to Specified Table")
    @Schema(description = "Save to Specified Table", example = "")
    private String saveTableFlag;

    @Excel(name = "Datasource ID")
    @Schema(description = "Datasource ID", example = "")
    private Long datasourceId;

    @Excel(name = "Database Name")
    @Schema(description = "Database Name", example = "")
    private String databaseName;

    @Excel(name = "Table Name")
    @Schema(description = "Table Name", example = "")
    private String tableName;

    @Excel(name = "Column")
    @Schema(description = "Column", example = "")
    private String columnName;

    @Excel(name = "Primary Key Column")
    @Schema(description = "Primary Key Column", example = "")
    private String pkColumnName;


}
