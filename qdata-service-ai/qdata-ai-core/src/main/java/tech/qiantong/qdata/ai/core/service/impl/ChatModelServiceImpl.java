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

package tech.qiantong.qdata.ai.core.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.ai.core.enums.AiPlatformEnum;
import tech.qiantong.qdata.ai.core.service.IChatModelService;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.module.ai.dal.dataobject.model.AiModelDO;
import tech.qiantong.qdata.module.ai.service.model.IAiModelService;

/**
 * springAi chatModel service
 *
 * @author fabian
 */
@Service
public class ChatModelServiceImpl implements IChatModelService {

    @Resource
    private IAiModelService aiModelService;

    /**
     * Get chatModel
     *
     * @param platForm platform name
     * @param baseUrl   baseUrl
     * @param apiKey    apiKey
     * @param modelName model name
     * @return chatModel
     */
    @Override
    public ChatModel getChatModel(String platForm, String baseUrl, String apiKey, String modelName) {
        ChatModel chatModel;
        try {
            apiKey = AesEncryptUtil.desEncrypt(apiKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
        switch (AiPlatformEnum.validatePlatform(platForm)) {
            case OPENAI -> chatModel = this.getOpenAiChatModel(baseUrl, apiKey, modelName);
            case TONG_YI -> chatModel = this.getDashScopeChatModel(baseUrl, apiKey, modelName);
            case OLLAMA -> chatModel = this.getOllamaChatModel(baseUrl, modelName);
            case DEEP_SEEK -> chatModel = this.getDeepSeekChatModel(apiKey, modelName);
            default -> throw new ServiceException("ai.error.platform.unsupported", "This platform is not currently supported");
        }
        return chatModel;
    }

    @Override
    public ChatModel getChatModel(Long modelId) {
        AiModelDO aiModelDO = aiModelService.getAiModelById(modelId);
        return this.getChatModel(aiModelDO.getPlatform(),
                aiModelDO.getApiUrl(),
                aiModelDO.getApiKey(),
                aiModelDO.getName());
    }

    /**
     * Get the OpenAi chat model
     *
     * @param baseUrl baseUrl (required)
     * @param apiKey apiKey (required)
     * @param modelName modelName (required)
     * @return OpenAiChatModel
     */
    private OpenAiChatModel getOpenAiChatModel(String baseUrl, String apiKey, String modelName) {
        if (StrUtil.hasBlank(baseUrl, apiKey, modelName)) {
            throw new ServiceException("ai.error.field.required", "Required fields cannot be empty");
        }
        return OpenAiChatModel.builder()
                .openAiApi(OpenAiApi.builder().baseUrl(baseUrl).apiKey(apiKey).build())
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(modelName)
                        .build())
                .build();
    }

    /**
     * Get Ali Bailian chat model
     *
     * @param apiKey apiKey (required)
     * @param modelName modelName (required)
     * @return DashScopeChatModel
     */
    private DashScopeChatModel getDashScopeChatModel(String baseUrl, String apiKey, String modelName) {
        if (StrUtil.hasBlank(apiKey, modelName)) {
            throw new ServiceException("ai.error.field.required", "Required fields cannot be empty");
        }
        return DashScopeChatModel.builder()
                .dashScopeApi(DashScopeApi.builder().apiKey(apiKey).build())
                .defaultOptions(DashScopeChatOptions.builder().model(modelName).build())
                .build();
    }

    /**
     * Get ollama chat model
     *
     * @param baseUrl baseUrl (required)
     * @param modelName modelName (required)
     * @return OllamaChatModel
     */
    private OllamaChatModel getOllamaChatModel(String baseUrl, String modelName) {
        if (StrUtil.hasBlank(baseUrl, modelName)) {
            throw new ServiceException("ai.error.field.required", "Required fields cannot be empty");
        }
        return OllamaChatModel.builder()
                .ollamaApi(OllamaApi.builder().baseUrl(baseUrl).build())
                .defaultOptions(OllamaChatOptions.builder().model(modelName).build())
                .build();
    }

    /**
     * Get deepseek chat model
     *
     * @param apiKey apiKey (required)
     * @param modelName modelName (required)
     * @return DeepSeekChatModel
     */
    private DeepSeekChatModel getDeepSeekChatModel(String apiKey, String modelName) {
        if (StrUtil.hasBlank(apiKey, modelName)) {
            throw new ServiceException("ai.error.field.required", "Required fields cannot be empty");
        }
        return DeepSeekChatModel.builder()
                .deepSeekApi(DeepSeekApi.builder().apiKey(apiKey).build())
                .defaultOptions(DeepSeekChatOptions.builder().model(modelName).build())
                .build();
    }
}
