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

import lombok.Data;

/**
 * Message DTO object message
 *
 * @author qdata
 * @date 2024-10-31
 */
@Data
public class MessageRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Sender ID */
    private Long senderId;

    /** Receiver ID */
    private Long receiverId;

    /** Message title */
    private String title;

    /** Message template content */
    private String content;

    /** Message category */
    private Integer category;

    /** Message level */
    private Integer msgLevel;

    /** Message module */
    private Integer module;

    /** Entity type */
    private Integer entityType;

    /** Entity ID */
    private Long entityId;

    /** Message link */
    private String entityUrl;

    /** Has read */
    private Integer hasRead;

    /** Has retraction */
    private Integer hasRetraction;

    /** Is active */
    private Boolean validFlag;

    /** Delete flag */
    private Boolean delFlag;


}
