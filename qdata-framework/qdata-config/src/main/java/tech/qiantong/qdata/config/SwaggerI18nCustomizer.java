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

package tech.qiantong.qdata.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.utils.MessageUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Swagger API documentation internationalization
 * Reads translations for @Tag name and @Operation summary from messages*.properties resource files at runtime
 *
 * i18n key convention: use the original value of @Operation(summary) or @Tag(name) directly as the key
 *
 * Example:
 *   @Operation(summary = "Query Role List")   <-- messages.properties key
 *   @Tag(name = "Role Management")            <-- messages.properties key
 *
 *   messages_zh_CN.properties:
 * Query Role List=Query role list
 * Role Management=Role Management
 *
 * @author qdata
 */
@Component
public class SwaggerI18nCustomizer implements GlobalOpenApiCustomizer {

    @Override
    public void customise(OpenAPI openApi) {
        // Translate Tags
        if (openApi.getTags() != null) {
            for (Tag tag : openApi.getTags()) {
                if (tag.getName() != null) {
                    String i18nName = MessageUtils.messageWithFallback(tag.getName(), tag.getName());
                    tag.setName(i18nName);
                    if (tag.getDescription() != null) {
                        String i18nDesc = MessageUtils.messageWithFallback(tag.getDescription(), tag.getDescription());
                        tag.setDescription(i18nDesc);
                    }
                }
            }
        }

        // Translate Operations
        Map<String, PathItem> paths = openApi.getPaths();
        if (paths != null) {
            for (PathItem pathItem : paths.values()) {
                for (Operation operation : pathItem.readOperations()) {
                    // Translate operation summary
                    if (operation.getSummary() != null) {
                        String i18nSummary = MessageUtils.messageWithFallback(
                                operation.getSummary(), operation.getSummary());
                        operation.setSummary(i18nSummary);
                    }
                    // Translate operation description
                    if (operation.getDescription() != null) {
                        String i18nDesc = MessageUtils.messageWithFallback(
                                operation.getDescription(), operation.getDescription());
                        operation.setDescription(i18nDesc);
                    }
                    // Translate tags within the operation
                    if (operation.getTags() != null) {
                        List<String> translatedTags = operation.getTags().stream()
                                .map(t -> MessageUtils.messageWithFallback(t, t))
                                .collect(Collectors.toList());
                        operation.setTags(translatedTags);
                    }
                }
            }
        }
    }
}
