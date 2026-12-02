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

import request from "@/utils/requestAi.js";

// AI Chat Conversation API
export const ChatConversationApi = {
  // Get [my] chat conversation
  getChatConversationMy: (id) => {
    return request({
      url: `/chat/conversation/` + id,
      method: 'get',
    });
  },

  // Add [my] chat conversation
  createChatConversationMy: (data) => {
    return request({
      url: `/chat/conversation`,
      method: 'post',
      data: data
    });
  },

  // Update [my] chat conversation
  updateChatConversationMy: (data) => {
    return request({
      url: `/chat/conversation`,
      method: 'put',
      data: data
    });
  },

  // Delete [my] chat conversation
  deleteChatConversationMy: (id) => {
    return request({
      url: `/chat/conversation/` + id,
      method: 'delete',
    });
  },

  // Get [my] chat conversation list
  getChatConversationMyList: () => {
    return request({
      url: `/chat/conversation/myList`,
      method: 'get'
    });
  },

  // Set up relationships
  setAssociations: (data) => {
    return request({
      url: `/chat/conversation/setAssociations`,
      method: 'post',
      data: data
    });
  },

}
