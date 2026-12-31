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
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

@Data
@Schema(description = "资源保存请求")
public class AttResourceSaveReqVO {

    @Schema(description = "ID")
    @Positive(message = "{att.resource.positiveId}")
    private Long id;

    @Schema(description = "资源名称")
    @NotBlank(message = "{att.resource.requiredResourceName}")
    @Size(max = 128, message = "{att.resource.resourceNameLimit}")
    private String name;

    @Schema(description = "用途")
    @Pattern(regexp = "TASK_JAR|UDF_JAR", message = "{att.resource.invalidUsage}")
    @Size(max = 16, message = "{att.resource.usageLimit}")
    private String usageType;

    @Schema(description = "引擎")
    @NotBlank(message = "{att.resource.requiredEngine}")
    @Pattern(regexp = "SPARK|FLINK|NONE", message = "{att.resource.invalidEngine}")
    @Size(max = 16, message = "{att.resource.engineLimit}")
    private String engineType;

    @Schema(description = "范围")
    @NotBlank(message = "{att.resource.requiredScope}")
    @Pattern(regexp = "PUBLIC|PROJECT", message = "{att.resource.invalidScope}")
    @Size(max = 16, message = "{att.resource.scopeLimit}")
    private String scope;

    @Schema(description = "项目ID")
    @Positive(message = "{att.resource.positiveProjectId}")
    private Long projectId;

    @Schema(description = "描述")
    @Size(max = 256, message = "{att.resource.descriptionLimit}")
    private String description;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    @Size(max = 512, message = "{att.resource.remarkLimit}")
    private String remark;

    @NotBlank(message = "{att.resource.requiredResourceType}")
    @Pattern(regexp = "FILE|JAR|PYTHON|CPLUS|ARCHIVE|OTHERS", message = "{att.resource.invalidResourceType}")
    private String resourceType;

    @javax.validation.constraints.NotNull(message = "{att.resource.requiredOwner}")
    @Positive(message = "{att.resource.invalidOwnerId}")
    private Long ownerId;

    @Size(max = 512, message = "{att.resource.changeNoteLimit}")
    private String changeNote;

    /** 当前编辑所基于的版本，防止并发覆盖。 */
    private Long baseVersionId;

    private String fileType;

    @Pattern(regexp = "LOCAL", message = "{att.resource.invalidFileSource}")
    private String fileSource;

}
