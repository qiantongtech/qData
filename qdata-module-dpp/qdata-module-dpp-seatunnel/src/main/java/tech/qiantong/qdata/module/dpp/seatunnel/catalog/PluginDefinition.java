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

import org.apache.seatunnel.api.configuration.util.OptionRule;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 单个官方插件的定义：插件标识、所在 jar、工厂类、参数规则以及能力元数据。
 */
public final class PluginDefinition {

    /**
     * 插件方向：source、sink 或 transform。
     */
    private final String type;

    /**
     * 官方工厂标识，即配置文件中的插件名。
     */
    private final String name;

    /**
     * 官方插件映射文件中的写法，与工厂标识大小写不同时记录。
     */
    private final String mappingName;

    /**
     * 官方插件所在的 artifact。
     */
    private final String artifact;

    /**
     * 官方工厂类全名。
     */
    private final String factoryClass;

    /**
     * 编码后的官方参数规则。
     */
    private final Map<String, Object> ruleJson;

    /**
     * 官方能力元数据（文档、运行模式、多表能力）。
     */
    private final Map<String, Object> capability;

    /**
     * 还原后的官方 OptionRule，首次使用时创建。
     */
    private volatile OptionRule rule;

    /**
     * 规则中出现的全部参数定义，按参数键索引。
     */
    private final Map<String, Map<String, Object>> options;

    PluginDefinition(String type, String name, String mappingName, String artifact, String factoryClass,
                     Map<String, Object> ruleJson, Map<String, Object> capability) {
        this.type = type;
        this.name = name;
        this.mappingName = mappingName;
        this.artifact = artifact;
        this.factoryClass = factoryClass;
        this.ruleJson = ruleJson;
        this.capability = capability == null ? Collections.emptyMap() : capability;
        Map<String, Map<String, Object>> index = new LinkedHashMap<>();
        collectOptions(ruleJson, index);
        this.options = Collections.unmodifiableMap(index);
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getMappingName() {
        return mappingName;
    }

    public String getArtifact() {
        return artifact;
    }

    public String getFactoryClass() {
        return factoryClass;
    }

    public Map<String, Object> getRuleJson() {
        return ruleJson;
    }

    public Map<String, Object> getCapability() {
        return capability;
    }

    /**
     * 返回还原后的官方 OptionRule。
     */
    public OptionRule getRule(OptionRuleCodec.ExtensionRegistry extensions) {
        OptionRule result = rule;
        if (result == null) {
            synchronized (this) {
                result = rule;
                if (result == null) {
                    result = OptionRuleCodec.decode(ruleJson, extensions);
                    rule = result;
                }
            }
        }
        return result;
    }

    /**
     * 规则中声明的参数定义，键为参数名。
     */
    public Map<String, Map<String, Object>> getOptions() {
        return options;
    }

    /**
     * 查找参数定义：先按参数键，再按备用键。
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> findOption(String key) {
        Map<String, Object> option = options.get(key);
        if (option != null) {
            return option;
        }
        for (Map<String, Object> candidate : options.values()) {
            List<String> fallbackKeys = (List<String>) candidate.get("fallbackKeys");
            if (fallbackKeys != null && fallbackKeys.contains(key)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * 官方文档已记载、但 optionRule() 未声明的参数。
     */
    @SuppressWarnings("unchecked")
    public Set<String> getDocumentedOptionsNotInRule() {
        List<String> keys = (List<String>) capability.get("documentedOptionsNotInRule");
        return keys == null ? Collections.emptySet() : new LinkedHashSet<>(keys);
    }

    /**
     * 官方文档页面。
     */
    @SuppressWarnings("unchecked")
    public List<String> getDocs() {
        List<String> docs = (List<String>) capability.get("docs");
        return docs == null ? Collections.emptyList() : docs;
    }

    @SuppressWarnings("unchecked")
    private static void collectOptions(Map<String, Object> rule, Map<String, Map<String, Object>> index) {
        for (Object item : (List<Object>) rule.get("optional")) {
            Map<String, Object> option = (Map<String, Object>) item;
            index.putIfAbsent((String) option.get("key"), option);
        }
        for (Object item : (List<Object>) rule.get("required")) {
            for (Object option : (List<Object>) ((Map<String, Object>) item).get("options")) {
                Map<String, Object> map = (Map<String, Object>) option;
                index.putIfAbsent((String) map.get("key"), map);
            }
        }
        for (Object item : (List<Object>) rule.get("conditionRules")) {
            collectOptions((Map<String, Object>) ((Map<String, Object>) item).get("rule"), index);
        }
        for (Object item : (List<Object>) rule.get("valueConstraints")) {
            Map<String, Object> condition = (Map<String, Object>) item;
            while (condition != null) {
                Map<String, Object> option = (Map<String, Object>) condition.get("option");
                index.putIfAbsent((String) option.get("key"), option);
                condition = (Map<String, Object>) condition.get("next");
            }
        }
    }

    @Override
    public String toString() {
        return type + ":" + name;
    }
}
