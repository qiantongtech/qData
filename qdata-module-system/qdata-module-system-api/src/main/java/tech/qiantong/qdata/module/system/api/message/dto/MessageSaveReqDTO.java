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

package tech.qiantong.qdata.module.system.api.message.dto;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Message Create/Update Request DTO message
 *
 * @author qdata
 * @date 2024-10-31
 */
@Schema(description = "Message Response DTO")
@Data
public class MessageSaveReqDTO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Sender", example = "")
    private Long senderId;


    @Schema(description = "Receiver", example = "")
    private Long receiverId;

    @Schema(description = "Message module", example = "")
    @NotNull(message = "Message module cannot be empty")
    private Integer module;


    @Schema(description = "Entity type", example = "")
    private Integer entityType;


    @Schema(description = "Entity ID", example = "")
    private Long entityId;

    @Schema(description = "Message link", example = "")
    @NotBlank(message = "Message link cannot be empty")
    @Size(max = 256, message = "Message link length cannot exceed 256 characters")
    private String entityUrl;

    private Integer delFlag;
    private String id;
    private Integer hasRead;

    @Schema(description = "Creator ID", example = "")
    @TableField(fill = FieldFill.INSERT)
    private Long creatorId;

    /**
     * Creator
     */
    @Schema(description = "Creator", example = "")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

}
