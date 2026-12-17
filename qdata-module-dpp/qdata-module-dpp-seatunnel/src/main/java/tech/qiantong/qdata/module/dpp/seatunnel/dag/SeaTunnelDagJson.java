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

package tech.qiantong.qdata.module.dpp.seatunnel.dag;

import org.apache.seatunnel.shade.com.fasterxml.jackson.core.JsonParser;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.DeserializationFeature;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import java.io.IOException;

/**
 * DAG 请求 JSON 解析器。
 *
 * <p>拒绝未知字段、重复键和尾随 JSON 内容，将格式问题转换为参数异常。
 */
public final class SeaTunnelDagJson {
    /** 配置完成后复用解析器，所有请求采用相同的协议检查规则。 */
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    /** 请求文本的字符数上限。 */
    private static final int MAX_JSON_LENGTH = 1024 * 1024;

    private SeaTunnelDagJson() {
    }

    /**
     * 解析 DAG 请求；节点、连线和运行模式等业务约束由编译器检查。
     *
     * @param json 请求 JSON 文本
     * @return 请求对象；JSON 字面值 null 返回 null，由图校验报告请求缺失
     * @throws IllegalArgumentException 文本超限、字段不匹配或 JSON 格式错误
     */
    public static SeaTunnelDagRequest parse(String json) {
        if (json == null || json.length() > MAX_JSON_LENGTH) {
            throw new IllegalArgumentException("DAG JSON 不能为空且长度不能超过 1 MiB 字符");
        }
        try {
            return MAPPER.readValue(json, SeaTunnelDagRequest.class);
        } catch (UnrecognizedPropertyException e) {
            throw new IllegalArgumentException("DAG 中存在未定义字段：" + e.getPropertyName());
        } catch (IOException e) {
            // JSON 可能含连接凭据，错误消息仅描述格式问题，不附带原始文本。
            throw new IllegalArgumentException("DAG JSON 无法解析，请检查字段类型、重复字段和 JSON 结构");
        }
    }
}
