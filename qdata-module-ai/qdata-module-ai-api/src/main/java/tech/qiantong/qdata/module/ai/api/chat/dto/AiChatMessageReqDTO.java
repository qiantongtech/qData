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

package tech.qiantong.qdata.module.ai.api.chat.dto;

import lombok.*;

/**
 * ai chat message DTO object AI_CHAT_MESSAGE
 *
 * @author FXB
 * @date 2026-04-01
 */
@Data
public class AiChatMessageReqDTO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * Conversation id
     */
    private Long conversationId;

    /**
     * Reply id
     */
    private Long replyId;

    /**
     * Reply type; 1: Knowledge Q&A 2: Knowledge graph
     */
    private String replyType;

    /**
     * Statistics task id
     */
//    private Long statisticsTaskId;

    /**
     * User id
     */
    private Long userId;

    /**
     * Message type; 1: User 2: Robot
     */
    private String type;

    /**
     * Message content
     */
    private String content;

    /**
     * Whether to carry context; 0: no, 1: yes
     */
    private String contextFlag;

    /**
     * Whether it is valid; 0: invalid, 1: valid
     */
    private Boolean validFlag;

    /**
     * Deletion flag; 1: deleted, 0: not deleted
     */
    private Boolean delFlag;


}
