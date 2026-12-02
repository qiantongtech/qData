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
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * Online Form Data Create/Update Request VO DPP_ONL_DESFORM_DATA
 *
 * @author qdata
 * @date 2025-04-09
 */
@Schema(description = "Online Form Data Response VO")
@Data
public class DppOnlDesformDataSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Form Code", example = "")
    @Size(max = 256, message = "Form code length cannot exceed 256 characters")
    private String desformCode;

    @Schema(description = "Form Name", example = "")
    @Size(max = 256, message = "Form name length cannot exceed 256 characters")
    private String desformName;

    @Schema(description = "Form ID", example = "")
    @Size(max = 256, message = "Form ID length cannot exceed 256 characters")
    private String desformId;

    @Schema(description = "Form Data", example = "")
//    @Size(max = 256, message = "Form data length cannot exceed 256 characters")
    private String desformData;

    @Schema(description = "Remarks", example = "")
//    @Size(max = 256, message = "Remarks length cannot exceed 256 characters")
    private String remark;


}
