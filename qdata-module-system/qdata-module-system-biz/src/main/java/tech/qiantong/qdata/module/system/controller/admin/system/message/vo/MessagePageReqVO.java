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
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * Message Request VO for message
 *
 * @author qdata
 * @date 2024-10-31
 */
@Schema(description = "Message Request VO")
@Data
public class MessagePageReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "Sender", example = "")
    private Long senderId;

    @Schema(description = "Receiver", example = "")
    private Long receiverId;

    @Schema(description = "Message title", example = "")
    private String title;

    @Schema(description = "Message template content", example = "")
    private String content;

    @Schema(description = "Message category", example = "")
    private Integer category;

    @Schema(description = "Message level", example = "")
    private Integer msgLevel;

    @Schema(description = "Message module", example = "")
    private Integer module;

    @Schema(description = "Entity type", example = "")
    private Integer entityType;

    @Schema(description = "Entity ID", example = "")
    private Long entityId;

    @Schema(description = "Message link", example = "")
    private String entityUrl;

    @Schema(description = "Whether read", example = "")
    private Integer hasRead;

    @Schema(description = "Whether retracted", example = "")
    private Integer hasRetraction;

    @Schema(description = "Whether valid", example = "")
    private Boolean validFlag;

    @Schema(description = "Delete flag")
    private Integer delFlag;

    private Date startTime;
    private Date endTime;

}
