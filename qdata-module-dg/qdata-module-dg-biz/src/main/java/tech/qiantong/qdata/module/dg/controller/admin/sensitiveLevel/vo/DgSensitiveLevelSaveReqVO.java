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

package tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * Sensitive Level Create/Update Request VO DA_SENSITIVE_LEVEL
 *
 * @author Chaos
 * @date 2025-01-21
 */
@Schema(description = "敏感等级 Response VO")
@Data
public class DgSensitiveLevelSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "敏感级别", example = "")
    @Size(max = 256, message = "敏感级别长度不能超过256个字符")
    private String sensitiveLevel;

    @Schema(description = "敏感规则", example = "")
    @Size(max = 256, message = "敏感规则长度不能超过256个字符")
    private String sensitiveRule;

    @Schema(description = "起始字符位置", example = "")
    private Long startCharLoc;

    @Schema(description = "截止字符位置", example = "")
    private Long endCharLoc;

    @Schema(description = "遮盖字符", example = "")
    @Size(max = 256, message = "遮盖字符长度不能超过256个字符")
    private String maskCharacter;

    @Schema(description = "上下线标识", example = "")
    @Size(max = 256, message = "上下线标识长度不能超过256个字符")
    private String onlineFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 3000, message = "描述长度不能超过3000个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 3000, message = "备注长度不能超过3000个字符")
    private String remark;


}
