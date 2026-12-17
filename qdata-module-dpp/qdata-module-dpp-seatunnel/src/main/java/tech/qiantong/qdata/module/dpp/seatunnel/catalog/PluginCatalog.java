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

package tech.qiantong.qdata.module.dpp.seatunnel.catalog;

import org.apache.seatunnel.shade.com.fasterxml.jackson.core.type.TypeReference;

import org.apache.seatunnel.common.constants.PluginType;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * SeaTunnel 3.0.0 官方插件目录。
 *
 * <p>数据来自模块内的两份资源：
 * <ul>
 *   <li>{@code seatunnel-3.0.0-plugin-rules.json}：由 PluginRuleExtractor 从官方插件 jar 提取的
 *       全部 Source、Sink、Transform 的 optionRule() 及 JDBC 方言信息；</li>
 *   <li>{@code seatunnel-3.0.0-plugin-capabilities.json}：由 tools/build_seatunnel_metadata.py 根据
 *       v3.0.0 标签的官方文档与源码生成的运行模式、多表能力和文档参数差异。</li>
 * </ul>
 * 插件名按官方 PluginIdentifier 规则忽略大小写匹配。
 */
public final class PluginCatalog {

    /**
     * 目录对应的 SeaTunnel 版本。
     */
    public static final String SEATUNNEL_VERSION = "3.0.0";

    /**
     * 规则目录资源路径。
     */
    public static final String RULES_RESOURCE = "/seatunnel/seatunnel-3.0.0-plugin-rules.json";

    /**
     * 能力元数据资源路径。
     */
    public static final String CAPABILITIES_RESOURCE = "/seatunnel/seatunnel-3.0.0-plugin-capabilities.json";

    /**
     * 官方插件映射文件资源路径。
     */
    public static final String MAPPING_RESOURCE = "/seatunnel/plugin-mapping-3.0.0.properties";

    private static volatile PluginCatalog official;

    /**
     * 按方向和小写插件名索引的插件定义。
     */
    private final Map<String, PluginDefinition> plugins = new LinkedHashMap<>();

    /**
     * JDBC 方言信息。
     */
    private final List<Map<String, Object>> jdbcDialects;

    @SuppressWarnings("unchecked")
    private PluginCatalog(Map<String, Object> rules, Map<String, Object> capabilities) {
        String version = (String) rules.get("seatunnelVersion");
        if (!SEATUNNEL_VERSION.equals(version) || !SEATUNNEL_VERSION.equals(capabilities.get("seatunnelVersion"))) {
            throw new IllegalStateException("SeaTunnel 插件规则目录版本不匹配：" + version);
        }
        Map<String, Map<String, Object>> capabilityIndex = new LinkedHashMap<>();
        for (Object item : (List<Object>) capabilities.get("plugins")) {
            Map<String, Object> map = (Map<String, Object>) item;
            capabilityIndex.put(key((String) map.get("type"), (String) map.get("name")), map);
        }
        for (Object item : (List<Object>) rules.get("plugins")) {
            Map<String, Object> map = (Map<String, Object>) item;
            String type = (String) map.get("type");
            String name = (String) map.get("name");
            Map<String, Object> capability = capabilityIndex.get(key(type, name));
            if (capability == null) {
                throw new IllegalStateException("缺少插件能力元数据：" + type + " " + name);
            }
            PluginDefinition definition =
                    new PluginDefinition(
                            type,
                            name,
                            (String) map.get("mappingName"),
                            (String) map.get("artifact"),
                            (String) map.get("factoryClass"),
                            (Map<String, Object>) map.get("rule"),
                            capability);
            plugins.put(key(type, name), definition);
        }
        jdbcDialects = Collections.unmodifiableList((List<Map<String, Object>>) rules.get("jdbcDialects"));
    }

    /**
     * 返回模块内置的官方 3.0.0 插件目录。
     */
    public static PluginCatalog official() {
        PluginCatalog result = official;
        if (result == null) {
            synchronized (PluginCatalog.class) {
                result = official;
                if (result == null) {
                    result = new PluginCatalog(read(RULES_RESOURCE), read(CAPABILITIES_RESOURCE));
                    official = result;
                }
            }
        }
        return result;
    }

    /**
     * 按方向和插件名查找；名称忽略大小写，与官方 PluginIdentifier 一致。
     */
    public PluginDefinition find(PluginType type, String name) {
        Objects.requireNonNull(name, "插件名不能为空");
        return plugins.get(key(type.getType(), name));
    }

    /**
     * 按方向和插件名查找，不存在时明确报错并给出官方插件名。
     */
    public PluginDefinition require(PluginType type, String name) {
        PluginDefinition definition = find(type, name);
        if (definition == null) {
            throw new IllegalArgumentException(
                    "SeaTunnel " + SEATUNNEL_VERSION + " 中没有名为 '" + name + "' 的 " + type.getType()
                            + " 插件，官方 " + type.getType() + " 插件：" + names(type));
        }
        return definition;
    }

    /**
     * 全部插件定义，按方向和名称排序。
     */
    public List<PluginDefinition> all() {
        return Collections.unmodifiableList(new ArrayList<>(plugins.values()));
    }

    /**
     * 指定方向的全部插件定义。
     */
    public List<PluginDefinition> all(PluginType type) {
        return plugins.values().stream()
                .filter(p -> p.getType().equals(type.getType()))
                .collect(Collectors.toList());
    }

    /**
     * 指定方向的官方插件名列表。
     */
    public List<String> names(PluginType type) {
        return all(type).stream().map(PluginDefinition::getName).collect(Collectors.toList());
    }

    /**
     * 官方 JDBC 方言信息。
     */
    public List<Map<String, Object>> getJdbcDialects() {
        return jdbcDialects;
    }

    private static String key(String type, String name) {
        return type.toLowerCase(Locale.ROOT) + ":" + name.toLowerCase(Locale.ROOT);
    }

    private static Map<String, Object> read(String resource) {
        try (InputStream in = PluginCatalog.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("缺少 SeaTunnel 插件规则目录资源：" + resource);
            }
            return OptionRuleCodec.MAPPER.readValue(in, new TypeReference<Map<String, Object>>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("无法读取 " + resource, e);
        }
    }
}
