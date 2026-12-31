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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

@Data
@Schema(description = "UDF 函数保存请求")
public class AttResourceFunctionSaveReqVO {

    @Schema(description = "ID")
    @Positive(message = "{att.resource.positiveId}")
    private Long id;

    @Schema(description = "函数名")
    @NotBlank(message = "{att.resource.requiredFunctionName}")
    @Pattern(regexp = "[A-Za-z_][A-Za-z0-9_]*", message = "{att.resource.invalidFunctionName}")
    @Size(max = 64, message = "{att.resource.functionNameLimit}")
    private String name;

    @Schema(description = "引擎")
    @NotBlank(message = "{att.resource.requiredEngine}")
    @Pattern(regexp = "SPARK|FLINK", message = "{att.resource.invalidEngine}")
    @Size(max = 16, message = "{att.resource.engineLimit}")
    private String engineType;

    @Schema(description = "实现类名")
    @NotBlank(message = "{att.resource.requiredClassName}")
    @Size(max = 255, message = "{att.resource.classNameLimit}")
    private String className;

    @Schema(description = "函数类型")
    @NotBlank(message = "{att.resource.requiredFunctionType}")
    @Pattern(regexp = "SCALAR|TABLE|AGGREGATE", message = "{att.resource.invalidFunctionType}")
    @Size(max = 16, message = "{att.resource.functionTypeLimit}")
    private String functionType;

    @Schema(description = "所属资源ID")
    @NotNull(message = "{att.resource.requiredParentId}")
    @Positive(message = "{att.resource.positiveParentId}")
    private Long resourceId;

    @Schema(description = "使用版本ID")
    @NotNull(message = "{att.resource.requiredUsedVersion}")
    @Positive(message = "{att.resource.positiveUsedVersion}")
    private Long versionId;

    @Schema(description = "调用示例")
    @Size(max = 1024, message = "{att.resource.exampleLimit}")
    private String usageExample;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    @Size(max = 512, message = "{att.resource.remarkLimit}")
    private String remark;
}
