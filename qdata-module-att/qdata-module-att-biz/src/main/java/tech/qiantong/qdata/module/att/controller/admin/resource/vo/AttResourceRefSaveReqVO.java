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

package tech.qiantong.qdata.module.att.controller.admin.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.module.att.api.resource.AttResourceSelection;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

@Data
@Schema(description = "资源任务引用保存请求")
public class AttResourceRefSaveReqVO {

    @Schema(description = "ID")
    @Positive(message = "{att.resource.positiveId}")
    private Long id;

    @Schema(description = "任务ID")
    @NotNull(message = "{att.resource.requiredTaskId}")
    @Positive(message = "{att.resource.positiveTaskId}")
    private Long taskId;

    @Schema(description = "项目ID")
    @NotNull(message = "{att.resource.requiredProjectId}")
    @Positive(message = "{att.resource.positiveProjectId}")
    private Long projectId;

    @Schema(description = "引用类型")
    @NotBlank(message = "{att.resource.requiredRefType}")
    @Pattern(regexp = AttResourceSelection.MAIN_JAR + "|" + AttResourceSelection.DEPEND_JAR
            + "|" + AttResourceSelection.FUNCTION, message = "{att.resource.invalidRefType}")
    @Size(max = 16, message = "{att.resource.refTypeLimit}")
    private String refType;

    @Schema(description = "资源ID")
    @NotNull(message = "{att.resource.requiredResourceId}")
    @Positive(message = "{att.resource.positiveResourceId}")
    private Long resourceId;

    @Schema(description = "版本ID")
    @NotNull(message = "{att.resource.requiredVersionId}")
    @Positive(message = "{att.resource.positiveVersionId}")
    private Long versionId;

    @Schema(description = "函数ID")
    @Positive(message = "{att.resource.positiveFunctionId}")
    private Long functionId;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    @Size(max = 512, message = "{att.resource.remarkLimit}")
    private String remark;
}
