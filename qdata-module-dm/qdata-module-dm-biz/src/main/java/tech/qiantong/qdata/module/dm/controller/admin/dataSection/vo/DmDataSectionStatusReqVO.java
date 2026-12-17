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

package tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 数据板块状态修改 Request VO
 *
 * @author qdata
 * @date 2026-09-15
 */
@Schema(description = "数据板块状态修改 Request VO")
@Data
public class DmDataSectionStatusReqVO {

    @NotNull(message = "数据板块ID不能为空")
    @Schema(description = "数据板块ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotNull(message = "状态不能为空")
    @Schema(description = "是否有效", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean validFlag;

    @Schema(hidden = true)
    private Long updatorId;

    @Schema(hidden = true)
    private String updateBy;

    @Schema(hidden = true)
    private Date updateTime;
}
