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

import javax.validation.constraints.Size;

/**
 * Data Element Category Management Create/Update Request VO DG_DATA_ELEM_CAT
 *
 * @author qdata
 * @date 2025-01-20
 */
@Schema(description = "Data Element Category Response VO")
@Data
public class DgDataElemCatSaveReqVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Category name", example = "")
    @Size(max = 256, message = "Category name length must not exceed 256 characters")
    private String name;

    @Schema(description = "Valid status", example = "")
    private Boolean validFlag;

    @Schema(description = "Parent ID", example = "")
    private Long parentId;

    @Schema(description = "Sort order", example = "")
    private Long sortOrder;

    @Schema(description = "Description", example = "")
    @Size(max = 3000, message = "Description length must not exceed 3000 characters")
    private String description;

    @Schema(description = "Hierarchy code", example = "")
    @Size(max = 256, message = "Hierarchy code length must not exceed 256 characters")
    private String code;

    @Schema(description = "Remark", example = "")
    @Size(max = 3000, message = "Remark length must not exceed 3000 characters")
    private String remark;

}
