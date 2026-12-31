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
import javax.validation.constraints.Max;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

@Data
@Schema(description = "资源版本保存请求")
public class AttResourceVersionSaveReqVO {

    @Schema(description = "ID")
    @Positive(message = "{att.resource.positiveId}")
    private Long id;

    @Schema(description = "资源ID")
    @NotNull(message = "{att.resource.requiredResourceId}")
    @Positive(message = "{att.resource.positiveResourceId}")
    private Long resourceId;

    @Schema(description = "版本号")
    @NotNull(message = "{att.resource.requiredVersionNo}")
    @Positive(message = "{att.resource.positiveVersionNo}")
    private Integer versionNo;

    @Schema(description = "文件名")
    @NotBlank(message = "{att.resource.requiredFileName}")
    @Size(max = 255, message = "{att.resource.maxFileName}")
    private String fileName;

    @Schema(description = "存储路径")
    @NotBlank(message = "{att.resource.requiredPath}")
    @Size(max = 128, message = "{att.resource.maxPath}")
    private String storagePath;

    @Schema(description = "文件大小（字节）")
    @NotNull(message = "{att.resource.requiredFileSize}")
    @PositiveOrZero(message = "{att.resource.minFileSize}")
    @Max(value = 524288000, message = "{att.resource.maxFileSize}")
    private Long fileSize;

    @Schema(description = "SHA-256 摘要")
    @NotBlank(message = "{att.resource.requiredDigest}")
    @Pattern(regexp = "[0-9A-Fa-f]{64}", message = "{att.resource.invalidDigest}")
    @Size(max = 64, message = "{att.resource.digestLimit}")
    private String sha256;

    @Schema(description = "主类名")
    @Size(max = 255, message = "{att.resource.mainClassLimit}")
    private String mainClass;

    @Schema(description = "版本状态")
    @NotBlank(message = "{att.resource.requiredVersionStatus}")
    @Pattern(regexp = "UPLOADING|READY|FAILED", message = "{att.resource.invalidVersionStatus}")
    @Size(max = 16, message = "{att.resource.versionStatusLimit}")
    private String status;

    @Schema(description = "版本说明")
    @Size(max = 512, message = "{att.resource.versionNoteLimit}")
    private String changeNote;

    @Schema(description = "是否启用")
    private Boolean validFlag;

    @Schema(description = "备注")
    @Size(max = 512, message = "{att.resource.remarkLimit}")
    private String remark;

    private String fileType;

    private String fileSource;

}
