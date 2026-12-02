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

package tech.qiantong.qdata.module.dg.controller.admin.standard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * Data Element Create/Update Request VO DG_DATA_ELEM
 *
 * @author qdata
 * @date 2025-01-21
 */
@Schema(description = "Data Element Response VO")
@Data
public class DgDataElemSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Name", example = "")
    @Size(max = 256, message = "Name length must not exceed 256 characters")
    private String name;

    @Schema(description = "English name", example = "")
    @Size(max = 256, message = "English name length must not exceed 256 characters")
    private String engName;

    @Schema(description = "Category code", example = "")
    @Size(max = 256, message = "Category code length must not exceed 256 characters")
    private String catCode;

    @Schema(description = "Type", example = "")
    @Size(max = 256, message = "Type length must not exceed 256 characters")
    private String type;

    @Schema(description = "Person in charge", example = "")
    @Size(max = 256, message = "Person in charge length must not exceed 256 characters")
    private String personCharge;

    @Schema(description = "Contact number", example = "")
    @Size(max = 256, message = "Contact number length must not exceed 256 characters")
    private String contactNumber;

    @Schema(description = "Column type", example = "")
    @Size(max = 256, message = "Column type length must not exceed 256 characters")
    private String columnType;

    @Schema(description = "Status", example = "")
    @Size(max = 256, message = "Status length must not exceed 256 characters")
    private String status;

    @Schema(description = "Description", example = "")
    @Size(max = 3000, message = "Description length must not exceed 3000 characters")
    private String description;

    private Long documentId;
}
