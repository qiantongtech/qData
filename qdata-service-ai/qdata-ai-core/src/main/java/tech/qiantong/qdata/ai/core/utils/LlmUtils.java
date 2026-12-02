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

package tech.qiantong.qdata.ai.core.utils;
import tech.qiantong.qdata.common.exception.ServiceException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * LLM calling tool class
 * Provides a standardized LLM calling interface, supporting both streaming and non-streaming modes
 * Unified handling of exceptions and thread scheduling
 */
@Slf4j
public class LlmUtils {

    // ==================== Streaming calling method ====================

    /**
     * Perform LLM streaming calls
     *
     * @param chatModel LLM model client
     * @param messages message list
     * @return Flux stream of ChatResponse
     */
    public static Flux<ChatResponse> streamLlmResponse(ChatModel chatModel, List<Message> messages) {
        return streamLlmResponse(chatModel, new Prompt(messages));
    }

    /**
     * Execute LLM streaming call (core method)
     *
     * @param chatModel LLM model client
     * @param prompt prompt word object
     * @return Flux stream of ChatResponse
     */
    public static Flux<ChatResponse> streamLlmResponse(ChatModel chatModel, Prompt prompt) {
        return chatModel.stream(prompt)
                .doOnSubscribe(subscription -> {
                    log.debug("LLM streaming call subscribed");
                })
                .doOnNext(response -> {
                    if (log.isTraceEnabled()) {
                        log.trace("Received LLM response chunk");
                    }
                })
                .doOnComplete(() -> {
                    log.debug("LLM streaming call completed");
                })
                .doOnError(error -> {
                    log.error("LLM streaming call failed", error);
                });
    }

    // ==================== Non-streaming (direct) calling method ====================

    /**
     * Perform LLM non-streaming calls (direct output)
     *
     * @param chatModel LLM model client
     * @param messages message list
     * @return Mono containing ChatResponse
     */
    public static ChatResponse callLlm(ChatModel chatModel, List<Message> messages) {
        return callLlm(chatModel, new Prompt(messages));
    }

    /**
     * Execute LLM non-streaming call (direct output) - core method
     *
     * @param chatModel LLM model client
     * @param prompt prompt word object
     * @return Mono containing ChatResponse
     */
    public static ChatResponse callLlm(ChatModel chatModel, Prompt prompt) {
        try {
            log.debug("Starting synchronous LLM call");
            ChatResponse response = chatModel.call(prompt);
            log.debug("Synchronous LLM call completed");
            return response;
        } catch (Exception e) {
            log.error("Synchronous LLM call failed", e);
            throw new ServiceException("ai.error.llm.call.fail", "LLM call failed");
        }
    }
}
