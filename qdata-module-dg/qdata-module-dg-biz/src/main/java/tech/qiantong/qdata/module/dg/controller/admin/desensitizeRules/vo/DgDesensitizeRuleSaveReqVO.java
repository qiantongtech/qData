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

package tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

import tech.qiantong.qdata.common.core.domain.BaseEntity;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeIntervalDO;

/**
 * Desensitize Rule Create/Update Request VO DG_DESENSITIZE_RULE
 *
 * @author qdata
 * @date 2026-04-10
 */
@Schema(description = "Desensitize Rule Save Request VO")
@Data
public class DgDesensitizeRuleSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Classification name", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String name;

    @Schema(description = "Data category ID", example = "")
    private Long dataCategoryId;

    @Schema(description = "Application scene; 1: Data asset 2: Data query 3: Data service", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String applicationScene;

    @Schema(description = "Mask type; 1: Underlying mask 2: Display mask", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String maskType;

    @Schema(description = "Replace rule", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String replaceRule;

    @Schema(description = "Replace content", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String replaceContent;

    @Schema(description = "Desensitize intervals", example = "")
    private List<DgDesensitizeIntervalDO> intervalList;

    @Schema(description = "Sort order", example = "")
    private Long sortOrder;

    @Schema(description = "Description", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String description;

    @Schema(description = "Remark", example = "")
    @Size(max = 256, message = "{valid.max.size}")
    private String remark;

    /** Whether valid; 0: invalid, 1: valid */
    private Boolean validFlag;
}
