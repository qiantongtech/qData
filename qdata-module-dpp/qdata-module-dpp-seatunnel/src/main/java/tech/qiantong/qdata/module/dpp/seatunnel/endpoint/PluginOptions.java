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

package tech.qiantong.qdata.module.dpp.seatunnel.endpoint;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 插件参数的公共处理：按 3.0.0 正式参数键检查、复制、合并连接参数和写入生成值。
 *
 * <p>不删除任何参数，false、0 等值原样保留；官方已废弃的旧参数名（Option 备用键）直接报错并给出正式键。
 */
public final class PluginOptions {

    private PluginOptions() {
    }

    /**
     * 检查参数键并返回新的有序 Map：使用官方备用键（旧参数名）时报错。
     *
     * @param plugin 官方插件定义
     * @param input 输入参数
     * @param source 参数来源说明，用于报错
     */
    public static LinkedHashMap<String, Object> normalize(PluginDefinition plugin, Map<String, Object> input,
                                                          String source) {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        if (input == null) {
            return result;
        }
        for (Map.Entry<String, Object> entry : input.entrySet()) {
            String key = entry.getKey();
            Map<String, Object> option = plugin.findOption(key);
            if (option != null && !key.equals(option.get("key"))) {
                throw new IllegalArgumentException(String.format(
                        "%s %s 中的 %s 是官方已废弃的旧参数名，请使用 SeaTunnel 3.0.0 正式参数名 %s",
                        plugin, source, key, option.get("key")));
            }
            result.put(key, copy(entry.getValue()));
        }
        return result;
    }

    /**
     * 深拷贝参数值，避免修改调用方的数据。
     */
    @SuppressWarnings("unchecked")
    public static Object copy(Object value) {
        if (value instanceof Map) {
            LinkedHashMap<String, Object> map = new LinkedHashMap<>();
            ((Map<String, Object>) value).forEach((k, v) -> map.put(k, copy(v)));
            return map;
        }
        if (value instanceof List) {
            List<Object> list = new ArrayList<>();
            ((List<Object>) value).forEach(v -> list.add(copy(v)));
            return list;
        }
        return value;
    }

    /**
     * 合并连接参数：键相同但取值不同时报错，不静默覆盖。
     */
    public static void mergeConnection(PluginDefinition plugin, Map<String, Object> target,
                                       Map<String, Object> connection) {
        for (Map.Entry<String, Object> entry : connection.entrySet()) {
            Object existing = target.get(entry.getKey());
            if (existing != null && !Objects.equals(existing, entry.getValue())) {
                throw new IllegalArgumentException(String.format(
                        "%s 的参数 %s 在连接参数和插件参数中取值不同，请只在一处填写", plugin, entry.getKey()));
            }
            target.put(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 只在参数未填写时写入生成值；已填写且取值不同则报错，避免生成值覆盖用户输入。
     */
    public static void putGenerated(PluginDefinition plugin, Map<String, Object> target, String key, Object value) {
        Object existing = target.get(key);
        if (existing != null && !Objects.equals(existing, value)) {
            throw new IllegalArgumentException(String.format(
                    "%s 的参数 %s 已填写为 %s，与按库表选择生成的值 %s 冲突，请只保留一种写法",
                    plugin, key, existing, value));
        }
        target.put(key, value);
    }

    /**
     * 判断插件是否声明了指定参数（规则中声明或官方文档记载）。
     */
    public static boolean declares(PluginDefinition plugin, String key) {
        return plugin.findOption(key) != null || plugin.getDocumentedOptionsNotInRule().contains(key);
    }
}
