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
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-26 15:27
 **/
@Data
public class DppEtlTaskInstanceTreeListReqVO extends PageParam {

    @Schema(description = "Project Code", example = "")
    private String projectCode;

    @Schema(description = "Category Code", example = "")
    private String catCode;

    @Schema(description = "Task Instance Name", example = "")
    private String name;

    @Schema(description = "Right Query Name", example = "")
    private String jobName;

    @Schema(description = "Execution Status", example = "")
    private String status;

    @Schema(description = "Execution Start Time (format yyyy-MM-dd)", example = "")
    private String startTime;

    @Schema(description = "Execution End Time (format yyyy-MM-dd)", example = "")
    private String endTime;
}
