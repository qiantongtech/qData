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
import java.util.Date;

/**
 * Data Quality Log Create/Update Request VO DPP_QUALITY_LOG
 *
 * @author qdata
 * @date 2025-07-19
 */
@Schema(description = "Data Quality Log Response VO")
@Data
public class DppQualityLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Name", example = "")
    @Size(max = 256, message = "Name length cannot exceed 256 characters")
    private String name;

    @Schema(description = "Status", example = "")
    @Size(max = 256, message = "Status length cannot exceed 256 characters")
    private String successFlag;

    @Schema(description = "Start Time", example = "")
    private Date startTime;

    @Schema(description = "End Time", example = "")
    private Date endTime;

    @Schema(description = "Task ID", example = "")
    @Size(max = 256, message = "Task ID length cannot exceed 256 characters")
    private String qualityId;

    @Schema(description = "Score", example = "")
    private Long score;

    @Schema(description = "Problem Data", example = "")
    private Long problemData;

    @Schema(description = "Remark", example = "")
    @Size(max = 256, message = "Remark length cannot exceed 256 characters")
    private String remark;


    private String path;

}
