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

package tech.qiantong.qdata.module.system.dal.dataobject.message;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;


/**
 * Message DO object message
 *
 * @author qdata
 * @date 2024-10-31
 */
@Data
@TableName(value = "message")
// Used for auto-increment primary key in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. For MySQL etc., this can be omitted.
// @KeySequence("message_seq")
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDO extends BaseEntity {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Sender
     */
    private Long senderId;

    /**
     * Receiver
     */
    private Long receiverId;

    /**
     * Message title
     */
    private String title;

    /**
     * Message template content
     */
    private String content;

    /**
     * Message category
     */
    private Integer category;

    /**
     * Message level
     */
    private Integer msgLevel;

    /**
     * Message module
     */
    private Integer module;

    /**
     * Entity type
     */
    private Integer entityType;

    /**
     * Entity ID
     */
    private Long entityId;

    /**
     * Message link
     */
    private String entityUrl;

    /**
     * Whether read
     */
    private Integer hasRead;

    /**
     * Whether retracted
     */
    private Integer hasRetraction;

    /**
     * Whether valid
     */
    private Boolean validFlag;

    /**
     * Delete flag
     */
    @TableLogic
    private Integer delFlag;


}
