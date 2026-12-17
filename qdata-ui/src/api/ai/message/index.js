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

import request from '@/utils/requestAi.js';

import { fetchEventSource } from '@microsoft/fetch-event-source';

import { getToken } from '@/utils/auth';
// AI chat chat
export const ChatMessageApi = {
    // Message list
    getChatMessageListByConversationId: (conversationId) => {
        return request({
            url: `/chat/message/list-by-conversation-id?conversationId=${conversationId}`
        });
    },
    getSuggested: (messageId) => {
        return request({
            url: `/chat/message/getSuggested/${messageId}`,
            method: 'get',
            timeout: 30 * 1000
        });
    },

    // Export detailed list
    exportDetailData: (params) => {
        return request({
            url: `/chat/message/exportDetailData`,
            method: 'get',
            params,
            responseType: 'blob'
        });
    },

    // Send Stream message
    // Why not use axios? Because it does not support SSE calls
    sendChatMessageStream: async (
        conversationId,
        content,
        ctrl,
        contextFlag,
        replyType,
        modelId,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(`${import.meta.env.VITE_APP_BASE_AI}/chat/message/send-stream`, {
            method: 'post',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            openWhenHidden: true,
            body: JSON.stringify({
                conversationId,
                modelId,
                contextFlag,
                replyType,
                content
            }),
            onmessage: onMessage,
            onerror: onError,
            onclose: onClose,
            signal: ctrl.signal
        });
    },
    // Compliance check
    ruleWriting: async (
        writingId,
        writingTitle,
        writingArticle,
        ruleIds,
        ruleNames,
        customRule,
        ctrl,
        onMessage,
        onError,
        onClose
    ) => {
        const token = getToken();
        return fetchEventSource(
            `${import.meta.env.VITE_APP_BASE_AI}/app/complianceCheck/checkStream`,
            {
                method: 'post',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                openWhenHidden: true,
                body: JSON.stringify({
                    writingId: writingId,
                    writingTitle: writingTitle,
                    writingArticle: writingArticle,
                    ruleIds: ruleIds,
                    ruleNames: ruleNames,
                    customRule: customRule
                }),
                onmessage: onMessage,
                onerror: onError,
                onclose: onClose,
                signal: ctrl.signal
            }
        );
    },
    // Delete message
    deleteChatMessage: (id) => {
        return request({
            url: `/chat/message/` + id,
            method: 'delete'
        });
    },

    // Delete messages from a specified conversation
    deleteByConversationId: (conversationId) => {
        return request({
            url: `/chat/message/deleteByConversationId?conversationId=${conversationId}`,
            method: 'delete'
        });
    }
};
