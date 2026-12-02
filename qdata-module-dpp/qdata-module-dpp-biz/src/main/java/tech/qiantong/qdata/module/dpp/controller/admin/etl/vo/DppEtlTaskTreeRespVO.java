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

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.List;

@Schema(description = "Data Integration Task Response VO")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // Add this annotation, null fields will not be serialized and returned
public class DppEtlTaskTreeRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Tree Label")
    private String label;


    @Schema(description = "Count")
    private int dppEtlTaskCount;

    @Schema(description = "Tree Children")
    private List<DppEtlTaskTreeRespVO> children;



    @Excel(name = "Task Type")
    @Schema(description = "Task Type", example = "")
    private String type;

    @Excel(name = "Task Name")
    @Schema(description = "Task Name", example = "")
    private String name;

    @Excel(name = "Task Code")
    @Schema(description = "Task Code", example = "")
    private String code;

    @Excel(name = "Extended Task Code")
    @Schema(description = "Extended Task Code", example = "")
    private String extCode;

    @Excel(name = "Task Version")
    @Schema(description = "Task Version", example = "")
    private Long version;

    @Excel(name = "Project ID")
    @Schema(description = "Project ID", example = "")
    private Long projectId;

    @Excel(name = "Project Code")
    @Schema(description = "Project Code", example = "")
    private String projectCode;

    @Excel(name = "Person in Charge")
    @Schema(description = "Person in Charge", example = "")
    private String personCharge;

    @Excel(name = "Contact Number")
    @Schema(description = "Contact Number", example = "")
    private String contactNumber;

    @Excel(name = "Node Coordinate Info")
    @Schema(description = "Node Coordinate Info", example = "")
    private String locations;

    @Excel(name = "Description")
    @Schema(description = "Description", example = "")
    private String description;

    @Schema(description = "Task Execution Strategy", example = "")
    private String executionType;

    @Excel(name = "Task Status")
    @Schema(description = "Task Status", example = "")
    private String status;

    @TableField(exist = false)
    private String releaseState = this.status;

    @Excel(name = "DolphinScheduler ID")
    @Schema(description = "DolphinScheduler ID", example = "")
    private Long dsId;

    /** Task ID */
    private Long treeId;

    @Schema(description = "Draft Task Config", example = "")
    private String draftJson;
}
