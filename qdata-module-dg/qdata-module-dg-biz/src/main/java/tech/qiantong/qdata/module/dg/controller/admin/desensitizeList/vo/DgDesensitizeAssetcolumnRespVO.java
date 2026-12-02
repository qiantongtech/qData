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

package tech.qiantong.qdata.module.dg.controller.admin.desensitizeList.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;
import java.util.Date;
import java.io.Serializable;

/**
 * Desensitize List Relationship Response VO DG_DESENSITIZE_ASSETCOLUMN
 *
 * @author qdata
 * @date 2026-04-12
 */
@Schema(description = "Desensitize List Association Response VO")
@Data
public class DgDesensitizeAssetcolumnRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "Asset ID")
    @Schema(description = "Asset ID", example = "")
    private Long assetId;

    @Excel(name = "Asset Name")
    @Schema(description = "Asset Name", example = "")
    private String assetName;

    @Excel(name = "Asset Description")
    @Schema(description = "Asset Description", example = "")
    private String assetDescription;

    private String assetTableName;
    private String assetTableComment;


    @Excel(name = "Asset Column ID")
    @Schema(description = "Asset Column ID", example = "")
    private Long assetcolumnId;

    @Excel(name = "Asset Column Name")
    @Schema(description = "Asset Column Name", example = "")
    private String assetcolumnName;
    @Excel(name = "Asset Column Description")
    @Schema(description = "Asset Column Description", example = "")
    private String assetcolumnComment;

    @Excel(name = "Data Category ID")
    @Schema(description = "Data Category ID", example = "")
    private Long dataCategoryId;

    @Excel(name = "Data Category Name")
    @Schema(description = "Data Category Name", example = "")
    private String dataCategoryName;
    private String dataLevelName;
    private String desensitizeRuleName;

    @Excel(name = "Sort Order")
    @Schema(description = "Sort Order", example = "")
    private Long sortOrder;

    @Excel(name = "Description")
    @Schema(description = "Description", example = "")
    private String description;

    @Excel(name = "Valid Flag; 0: Invalid, 1: Valid")
    @Schema(description = "Valid Flag; 0: Invalid, 1: Valid", example = "")
    private Boolean validFlag;

    @Excel(name = "Deleted Flag; 1: Deleted, 0: Not Deleted")
    @Schema(description = "Deleted Flag; 1: Deleted, 0: Not Deleted", example = "")
    private Boolean delFlag;

    @Excel(name = "Created By")
    @Schema(description = "Created By", example = "")
    private String createBy;

    @Excel(name = "Creator ID")
    @Schema(description = "Creator ID", example = "")
    private Long creatorId;

    @Excel(name = "Created Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Created Time", example = "")
    private Date createTime;

    @Excel(name = "Updated By")
    @Schema(description = "Updated By", example = "")
    private String updateBy;

    @Excel(name = "Updater ID")
    @Schema(description = "Updater ID", example = "")
    private Long updaterId;

    @Excel(name = "Updated Time", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Updated Time", example = "")
    private Date updateTime;

    @Excel(name = "Remark")
    @Schema(description = "Remark", example = "")
    private String remark;

}
