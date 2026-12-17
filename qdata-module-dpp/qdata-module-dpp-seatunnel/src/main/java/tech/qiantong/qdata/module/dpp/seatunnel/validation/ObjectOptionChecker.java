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

package tech.qiantong.qdata.module.dpp.seatunnel.validation;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;

import java.util.List;
import java.util.Map;

/**
 * 插件专有对象类型参数的结构校验。
 *
 * <p>官方 ConfigUtil#convertValue 用默认 ObjectMapper 把参数值读成插件自己的 Java 对象：
 * 未知属性（类上未声明忽略时）、类型不匹配都会失败，报 "Json parsing exception"。
 * 这些类不在运行时类路径中，规则目录在提取时记录了它们的属性结构，这里按同样的规则检查。
 */
final class ObjectOptionChecker {

    private ObjectOptionChecker() {
    }

    /**
     * 检查插件中所有对象类型（含对象列表、对象映射）的参数。
     */
    @SuppressWarnings("unchecked")
    static void check(PluginDefinition plugin, Map<String, Object> config) {
        for (Map<String, Object> option : plugin.getOptions().values()) {
            Map<String, Object> type = (Map<String, Object>) option.get("type");
            String key = (String) option.get("key");
            if (!containsObject(type) || !config.containsKey(key) || config.get(key) == null) {
                continue;
            }
            Object value = config.get(key);
            String problem = problem(value, type, key);
            if (problem != null) {
                throw new IllegalArgumentException(String.format(
                        "参数值解析失败，值 '%s'，期望类型 '%s'（%s）",
                        value, typeName(type), problem));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean containsObject(Map<String, Object> type) {
        if ("object".equals(type.get("kind"))) {
            return true;
        }
        Object args = type.get("args");
        if (args instanceof List) {
            for (Object arg : (List<Object>) args) {
                if (containsObject((Map<String, Object>) arg)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 按 Jackson 默认反序列化规则检查值，返回问题描述或 null。
     */
    @SuppressWarnings("unchecked")
    private static String problem(Object value, Map<String, Object> type, String path) {
        if (value == null) {
            return null;
        }
        String kind = (String) type.get("kind");
        switch (kind) {
            case "object":
                if (Boolean.TRUE.equals(type.get("recursive")) || Boolean.TRUE.equals(type.get("customDeserializer"))) {
                    return null;
                }
                if (!(value instanceof Map)) {
                    return path + " 应为对象";
                }
                Map<String, Object> properties = (Map<String, Object>) type.get("properties");
                for (Map.Entry<String, Object> entry : ((Map<String, Object>) value).entrySet()) {
                    Map<String, Object> property = find(properties, entry.getKey());
                    if (property == null) {
                        if (Boolean.TRUE.equals(type.get("ignoreUnknown"))) {
                            continue;
                        }
                        return path + " 中的属性 " + entry.getKey() + " 不存在，可用属性：" + properties.keySet();
                    }
                    String nested = problem(entry.getValue(), property, path + "." + entry.getKey());
                    if (nested != null) {
                        return nested;
                    }
                }
                return null;
            case "generic":
                List<Object> args = (List<Object>) type.get("args");
                if (args.size() == 1) {
                    if (!(value instanceof List)) {
                        return path + " 应为数组";
                    }
                    int index = 0;
                    for (Object element : (List<Object>) value) {
                        String nested = problem(element, (Map<String, Object>) args.get(0), path + "[" + index++ + "]");
                        if (nested != null) {
                            return nested;
                        }
                    }
                    return null;
                }
                if (!(value instanceof Map)) {
                    return path + " 应为对象";
                }
                for (Map.Entry<String, Object> entry : ((Map<String, Object>) value).entrySet()) {
                    String nested = problem(entry.getValue(), (Map<String, Object>) args.get(1), path + "." + entry.getKey());
                    if (nested != null) {
                        return nested;
                    }
                }
                return null;
            case "enum":
                List<String> accepted = (List<String>) (type.containsKey("jsonValues") ? type.get("jsonValues") : type.get("values"));
                if (value instanceof Number) {
                    int ordinal = ((Number) value).intValue();
                    return ordinal >= 0 && ordinal < accepted.size() ? null : path + " 枚举序号越界";
                }
                return accepted.contains(String.valueOf(value)) ? null : path + " 取值应为 " + accepted;
            default:
                return scalarProblem(value, String.valueOf(type.get("class")), path);
        }
    }

    private static String scalarProblem(Object value, String clazz, String path) {
        boolean structured = value instanceof Map || value instanceof List;
        switch (clazz) {
            case "java.lang.String":
                return structured ? path + " 应为字符串" : null;
            case "java.lang.Integer":
            case "int":
            case "java.lang.Long":
            case "long":
            case "java.lang.Short":
            case "short":
            case "java.lang.Double":
            case "double":
            case "java.lang.Float":
            case "float":
                if (value instanceof Number) {
                    return null;
                }
                if (value instanceof String) {
                    String text = ((String) value).trim();
                    if (text.isEmpty()) {
                        return null;
                    }
                    try {
                        Double.parseDouble(text);
                        return null;
                    } catch (NumberFormatException e) {
                        return path + " 应为数字";
                    }
                }
                return path + " 应为数字";
            case "java.lang.Boolean":
            case "boolean":
                if (value instanceof Boolean) {
                    return null;
                }
                return value instanceof String && ("true".equalsIgnoreCase((String) value)
                        || "false".equalsIgnoreCase((String) value)) ? null : path + " 应为布尔值";
            default:
                return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> find(Map<String, Object> properties, String name) {
        Object direct = properties.get(name);
        if (direct != null) {
            return (Map<String, Object>) direct;
        }
        for (Object property : properties.values()) {
            Object aliases = ((Map<String, Object>) property).get("aliases");
            if (aliases instanceof List && ((List<Object>) aliases).contains(name)) {
                return (Map<String, Object>) property;
            }
        }
        return null;
    }

    /**
     * 按官方报错格式输出类型名。
     */
    @SuppressWarnings("unchecked")
    private static String typeName(Map<String, Object> type) {
        if ("generic".equals(type.get("kind"))) {
            StringBuilder sb = new StringBuilder(String.valueOf(type.get("raw"))).append('<');
            List<Object> args = (List<Object>) type.get("args");
            for (int i = 0; i < args.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(typeName((Map<String, Object>) args.get(i)));
            }
            return sb.append('>').toString();
        }
        return String.valueOf(type.get("class"));
    }
}
