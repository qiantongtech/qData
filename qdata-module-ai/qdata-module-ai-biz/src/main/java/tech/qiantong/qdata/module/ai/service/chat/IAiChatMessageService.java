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

package tech.qiantong.qdata.module.ai.service.chat;

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageRespVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessageSaveReqVO;
import tech.qiantong.qdata.module.ai.controller.admin.chat.vo.AiChatMessagePageReqVO;
import tech.qiantong.qdata.module.ai.dal.dataobject.chat.AiChatMessageDO;

/**
 * ai chat message service interface
 *
 * @author FXB
 * @date 2026-04-01
 */
public interface IAiChatMessageService extends IService<AiChatMessageDO> {

    /**
     * Get a paginated list of ai chat messages
     *
     * @param pageReqVO paging request
     * @return ai chat message paginated list
     */
    PageResult<AiChatMessageDO> getAiChatMessagePage(AiChatMessagePageReqVO pageReqVO);

    /**
     * Create ai chat message
     *
     * @param createReqVO ai chat message information
     * @return AI chat message ID
     */
    Long createAiChatMessage(AiChatMessageSaveReqVO createReqVO);

    /**
     * Update ai chat message
     *
     * @param updateReqVO ai chat message information
     */
    int updateAiChatMessage(AiChatMessageSaveReqVO updateReqVO);

    /**
     * Delete ai chat messages
     *
     * @param idList AI chat message IDs
     */
    int removeAiChatMessage(Collection<Long> idList);

    /**
     * Get ai chat message details
     *
     * @param id AI chat message ID
     * @return ai chat message
     */
    AiChatMessageDO getAiChatMessageById(Long id);

    /**
     * Get a list of all ai chat messages
     *
     * @return ai chat message list
     */
    List<AiChatMessageDO> getAiChatMessageList();

    /**
     * Get all ai chat messages Map
     *
     * @return ai chat message Map
     */
    Map<Long, AiChatMessageDO> getAiChatMessageMap();

    /**
     * Get the ai chat message list of the specified session
     *
     * @param conversationId conversation ID
     * @return ai chat message list
     */
    List<AiChatMessageDO> getChatMessageListByConversationId(Long conversationId);
}
