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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.ConfigValidator;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.api.configuration.util.RequiredOption;
import org.apache.seatunnel.api.options.EnvOptionRule;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.CatalogTypes;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.OptionRuleCodec;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 按官方静态校验（v3.0.0 SeaTunnelConfValidateCommand：--check / --dry-run=static）的步骤校验生成结果：
 * <ol>
 *   <li>env：EnvOptionRule 必填与取值、参数类型、未知参数；</li>
 *   <li>每个插件：factory.optionRule() 的必填、互斥、成组、条件、值约束（ConfigValidator），参数类型，未知参数；
 *       Sql 转换的 SQL 语法（与官方相同，使用 JSqlParser 4.9）；</li>
 *   <li>拓扑：plugin_output / plugin_input 引用关系（{@link JobGraphChecker}）。</li>
 * </ol>
 * 与官方实现的差异及依据：
 * <ul>
 *   <li>插件专有枚举在运行时以字符串表示，校验前按官方 ConfigUtil.convertToEnum 规则（toString 忽略大小写）规范化；</li>
 *   <li>插件专有对象类型在运行时以 Map 表示，按提取时记录的属性结构检查（{@link ObjectOptionChecker}）；</li>
 *   <li>官方文档已记载、但 optionRule() 未声明的参数（见能力元数据 documentedOptionsNotInRule），
 *       官方 --check 会报未知参数，这里依据文档放行；</li>
 *   <li>env 中的 shade.identifier、shade.properties、shade.options 由官方 ConfigShadeUtils 读取，
 *       不在 EnvOptionRule 中，这里放行。</li>
 * </ul>
 */
public class ConfRuleValidator {

    /**
     * 官方 ConfigShadeUtils 读取的 env 参数。
     */
    private static final Set<String> ENV_SHADE_KEYS =
            new HashSet<>(Arrays.asList("shade.identifier", "shade.properties", "shade.options"));

    private final OptionRuleCodec.ExtensionRegistry extensions;

    public ConfRuleValidator(OptionRuleCodec.ExtensionRegistry extensions) {
        this.extensions = extensions;
    }

    /**
     * 校验 env。
     */
    public void validateEnv(Map<String, Object> env) {
        OptionRule rule = new EnvOptionRule().optionRule();
        ReadonlyConfig config = ReadonlyConfig.fromMap(new LinkedHashMap<>(env));
        try {
            ConfigValidator.of(config).validate(rule);
            validateOptionTypes(config, rule);
            Map<String, Object> withoutShade = new LinkedHashMap<>(env);
            ENV_SHADE_KEYS.forEach(withoutShade::remove);
            ConfigValidator.validateUnknownKeys(ReadonlyConfig.fromMap(withoutShade), rule, "env");
        } catch (OptionValidationException | IllegalArgumentException e) {
            throw new IllegalArgumentException("env 不符合 SeaTunnel 3.0.0 规则："
                    + OfficialMessageTranslator.translate(e.getMessage()), e);
        }
    }

    /**
     * 校验单个插件的最终参数（不含插件名本身）。
     */
    public void validatePlugin(PluginDefinition plugin, Map<String, Object> pluginConfig) {
        OptionRule rule = plugin.getRule(extensions);
        Map<String, Object> normalized = normalizeEnums(plugin, pluginConfig);
        normalized.put("plugin_name", plugin.getName());
        ReadonlyConfig config = ReadonlyConfig.fromMap(normalized);
        try {
            // 先按官方对象结构检查，报错信息与官方一致地给出插件对象类型名。
            ObjectOptionChecker.check(plugin, normalized);
            ConfigValidator.of(config).validate(rule);
            validateOptionTypes(config, rule);
            SqlSyntaxChecker.check(plugin, normalized);
            Map<String, Object> declaredOnly = new LinkedHashMap<>(normalized);
            // Zeta 在 Source/Transform 解析阶段读取 parallelism，插件工厂规则未声明此引擎参数。
            if (("source".equalsIgnoreCase(plugin.getType()) || "transform".equalsIgnoreCase(plugin.getType()))
                    && declaredOnly.containsKey("parallelism")) {
                Object parallelism = declaredOnly.remove("parallelism");
                if (!(parallelism instanceof Number)
                        || !Double.isFinite(((Number) parallelism).doubleValue())
                        || ((Number) parallelism).doubleValue() < 1
                        || ((Number) parallelism).doubleValue() > Integer.MAX_VALUE
                        || ((Number) parallelism).doubleValue() != ((Number) parallelism).intValue()) {
                    throw new IllegalArgumentException("parallelism 必须是大于等于 1 的整数");
                }
            }
            for (String key : plugin.getDocumentedOptionsNotInRule()) {
                removePath(declaredOnly, key);
            }
            ConfigValidator.validateUnknownKeys(ReadonlyConfig.fromMap(declaredOnly), rule, plugin.getName());
        } catch (OptionValidationException | IllegalArgumentException e) {
            throw new IllegalArgumentException(plugin + " 参数不符合 SeaTunnel 3.0.0 规则："
                    + OfficialMessageTranslator.translate(e.getMessage()), e);
        }
    }

    /**
     * 与官方 validateOptionTypes 相同：逐个读取参数触发类型转换，转换失败即类型错误。
     */
    private void validateOptionTypes(ReadonlyConfig config, OptionRule rule) {
        for (Option<?> option : rule.getOptionalOptions()) {
            config.getOptional(option);
        }
        for (RequiredOption requiredOption : rule.getRequiredOptions()) {
            for (Option<?> option : requiredOption.getOptions()) {
                config.getOptional(option);
            }
        }
    }

    /**
     * 插件专有枚举按官方规则规范化为可选值文本；无法匹配时按官方报错信息报错。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> normalizeEnums(PluginDefinition plugin, Map<String, Object> config) {
        Map<String, Object> result = new LinkedHashMap<>(config);
        for (Map<String, Object> option : plugin.getOptions().values()) {
            Map<String, Object> type = (Map<String, Object>) option.get("type");
            List<String> values = CatalogTypes.enumValues(type);
            if (values == null || CatalogTypes.runtimeType(type) != String.class) {
                continue;
            }
            String key = (String) option.get("key");
            if (!result.containsKey(key)) {
                continue;
            }
            Object value = result.get(key);
            if (value == null) {
                continue;
            }
            String matched = CatalogTypes.matchEnumText(value, values);
            if (matched == null) {
                throw new IllegalArgumentException(String.format(
                        "%s 参数 %s 的取值 %s 不是官方枚举值，可选值：%s", plugin, key, value, values));
            }
            result.put(key, matched);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static void removePath(Map<String, Object> map, String key) {
        if (map.remove(key) != null) {
            return;
        }
        int dot = key.indexOf('.');
        if (dot > 0 && map.get(key.substring(0, dot)) instanceof Map) {
            Map<String, Object> child = new LinkedHashMap<>((Map<String, Object>) map.get(key.substring(0, dot)));
            removePath(child, key.substring(dot + 1));
            if (child.isEmpty()) {
                map.remove(key.substring(0, dot));
            } else {
                map.put(key.substring(0, dot), child);
            }
        }
    }
}
