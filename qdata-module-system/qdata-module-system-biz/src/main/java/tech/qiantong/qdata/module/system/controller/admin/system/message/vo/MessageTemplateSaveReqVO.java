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

package tech.qiantong.qdata.module.system.controller.admin.system.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Message Template Create/Update Request VO
 *
 * @author qdata
 * @date 2024-10-31
 */
@Schema(description = "Message Template Response VO")
@Data
public class MessageTemplateSaveReqVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;


    @Schema(description = "Message Title", example = "")
    @NotBlank(message = "Message title cannot be empty")
    @Size(max = 256, message = "Message title length cannot exceed 256 characters")
    private String title;


    @Schema(description = "Message Template Content", example = "")
    @NotBlank(message = "Message template content cannot be empty")
    @Size(max = 256, message = "Message template content length cannot exceed 256 characters")
    private String content;


    @Schema(description = "Message Category", example = "")
    @NotNull(message = "Message category cannot be empty")
    private Integer category;


    @Schema(description = "Message Level", example = "")
    @NotNull(message = "Message level cannot be empty")
    private Integer msgLevel;

}
