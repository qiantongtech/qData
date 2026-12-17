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
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.JavaType;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.json.JsonMapper;
import org.apache.seatunnel.shade.com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import org.apache.seatunnel.shade.com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.SingleChoiceOption;
import org.apache.seatunnel.api.configuration.util.Condition;
import org.apache.seatunnel.api.configuration.util.ConditionExtension;
import org.apache.seatunnel.api.configuration.util.ConditionOperator;
import org.apache.seatunnel.api.configuration.util.ConditionRule;
import org.apache.seatunnel.api.configuration.util.Expression;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.RequiredOption;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 官方 OptionRule 与规则目录 JSON 之间的编解码。
 *
 * <p>编码在规则提取时执行：读取官方插件工厂返回的 OptionRule，完整记录参数键、类型、默认值、
 * 备用键、可选值，以及必填、互斥、成组、条件必填、条件规则和值约束。解码在生成配置时执行：
 * 将记录还原为官方 OptionRule 对象，交给官方 ConfigValidator 校验，不另写一套校验逻辑。
 *
 * <p>插件专有的枚举和对象类型不在运行时类路径中：枚举还原为字符串参数并保留可选值，
 * 由 {@link CatalogTypes} 按官方枚举转换规则（忽略大小写）检查并规范化；对象类型还原为 Map。
 */
public final class OptionRuleCodec {

    /**
     * 与官方 JsonUtils 相同配置的 JSON 映射器，用于默认值、期望值的编码和还原。
     */
    static final ObjectMapper MAPPER =
            JsonMapper.builder()
                    .addModule(new JavaTimeModule())
                    .addModule(new Jdk8Module())
                    .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                    .build();

    /**
     * 随机 UUID 默认值的标记。
     */
    static final String RANDOM_UUID_MARKER = "<random-uuid>";

    private static final java.util.regex.Pattern RANDOM_UUID =
            java.util.regex.Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");

    private OptionRuleCodec() {
    }

    // ---------------------------------------------------------------- 编码

    /**
     * 将官方 OptionRule 编码为规则目录中的 JSON 结构。
     */
    public static Map<String, Object> encode(OptionRule rule) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Object> optional = new ArrayList<>();
        for (Option<?> option : rule.getOptionalOptions()) {
            optional.add(encodeOption(option));
        }
        result.put("optional", optional);
        List<Object> required = new ArrayList<>();
        for (RequiredOption requiredOption : rule.getRequiredOptions()) {
            required.add(encodeRequired(requiredOption));
        }
        result.put("required", required);
        List<Map<String, Object>> conditionRules = new ArrayList<>();
        for (ConditionRule conditionRule : rule.getConditionRules()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("expression", encodeExpression(conditionRule.getExpression()));
            item.put("rule", encode(conditionRule.getOptionRule()));
            conditionRules.add(item);
        }
        // 官方 Builder 以 HashMap 保存条件规则，顺序取决于枚举的身份哈希；校验时全部规则都会执行，
        // 这里按表达式内容排序，保证每次提取结果一致。
        conditionRules.sort(java.util.Comparator.comparing(item -> String.valueOf(item.get("expression"))));
        result.put("conditionRules", conditionRules);
        List<Object> constraints = new ArrayList<>();
        for (Condition<?> condition : rule.getValueConstraints()) {
            constraints.add(encodeCondition(condition));
        }
        result.put("valueConstraints", constraints);
        return result;
    }

    /**
     * 编码单个参数定义。
     */
    public static Map<String, Object> encodeOption(Option<?> option) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("key", option.key());
        result.put("type", CatalogTypes.describe(option.typeReference().getType()));
        Object defaultValue = toJsonValue(option.defaultValue());
        if (defaultValue instanceof String && RANDOM_UUID.matcher((String) defaultValue).matches()) {
            // 官方以 UUID.randomUUID() 作为默认值（如 SelectDBCloud 的 sink.label-prefix），每次加载都不同；
            // 记录为随机默认值，还原时重新生成，保持“有默认值”的语义。
            result.put("default", RANDOM_UUID_MARKER);
        } else {
            result.put("default", defaultValue);
        }
        if (!option.getFallbackKeys().isEmpty()) {
            result.put("fallbackKeys", new ArrayList<>(option.getFallbackKeys()));
        }
        if (option instanceof SingleChoiceOption) {
            List<Object> values = new ArrayList<>();
            for (Object value : ((SingleChoiceOption<?>) option).getOptionValues()) {
                values.add(toJsonValue(value));
            }
            result.put("choices", values);
        }
        String description = option.getDescription();
        if (description != null && !description.isEmpty()) {
            result.put("description", description);
        }
        return result;
    }

    /**
     * 编码必填规则，按官方四种必填类型区分。
     */
    private static Map<String, Object> encodeRequired(RequiredOption requiredOption) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (requiredOption instanceof RequiredOption.AbsolutelyRequiredOptions) {
            result.put("kind", "absolutely");
        } else if (requiredOption instanceof RequiredOption.ExclusiveRequiredOptions) {
            result.put("kind", "exclusive");
        } else if (requiredOption instanceof RequiredOption.BundledRequiredOptions) {
            result.put("kind", "bundled");
        } else if (requiredOption instanceof RequiredOption.ConditionalRequiredOptions) {
            result.put("kind", "conditional");
            result.put(
                    "expression",
                    encodeExpression(
                            ((RequiredOption.ConditionalRequiredOptions) requiredOption)
                                    .getExpression()));
        } else {
            throw new IllegalStateException(
                    "未知的 RequiredOption 类型：" + requiredOption.getClass().getName());
        }
        List<Object> options = new ArrayList<>();
        for (Option<?> option : requiredOption.getOptions()) {
            options.add(encodeOption(option));
        }
        result.put("options", options);
        return result;
    }

    /**
     * 编码条件表达式链。
     */
    @SuppressWarnings("deprecation")
    private static Map<String, Object> encodeExpression(Expression expression) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("condition", encodeCondition(expression.getCondition()));
        if (expression.hasNext()) {
            result.put("and", expression.and());
            result.put("next", encodeExpression(expression.getNext()));
        }
        return result;
    }

    /**
     * 编码条件链；自定义扩展条件只能记录说明，由解码端按已登记的实现还原。
     */
    private static Map<String, Object> encodeCondition(Condition<?> condition) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("option", encodeOption(condition.getOption()));
        result.put("operator", condition.getOperator().name());
        if (condition.getExpectValue() != null) {
            result.put("expect", toJsonValue(condition.getExpectValue()));
        }
        if (condition.getCompareOption() != null) {
            result.put("compareOption", encodeOption(condition.getCompareOption()));
        }
        if (condition.getExtension() != null) {
            result.put("extension", condition.getExtension().description());
            result.put("extensionClass", condition.getExtension().getClass().getName());
        }
        if (condition.hasNext()) {
            result.put("and", condition.and());
            result.put("next", encodeCondition(condition.getNext()));
        }
        return result;
    }

    /**
     * 将参数值转换为 JSON 可表示的值；枚举使用常量名。
     */
    static Object toJsonValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Enum) {
            // 官方按枚举的 toString() 忽略大小写匹配用户输入，记录同一文本。
            return value.toString();
        }
        return MAPPER.convertValue(value, Object.class);
    }

    // ---------------------------------------------------------------- 解码

    /**
     * 将规则目录中的 JSON 结构还原为官方 OptionRule。
     */
    @SuppressWarnings("unchecked")
    public static OptionRule decode(Map<String, Object> json, ExtensionRegistry extensions) {
        List<Option<?>> optional = new ArrayList<>();
        for (Object item : (List<Object>) json.get("optional")) {
            optional.add(decodeOption((Map<String, Object>) item));
        }
        List<RequiredOption> required = new ArrayList<>();
        for (Object item : (List<Object>) json.get("required")) {
            required.add(decodeRequired((Map<String, Object>) item, extensions));
        }
        List<ConditionRule> conditionRules = new ArrayList<>();
        for (Object item : (List<Object>) json.get("conditionRules")) {
            Map<String, Object> map = (Map<String, Object>) item;
            conditionRules.add(
                    new ConditionRule(
                            decodeExpression((Map<String, Object>) map.get("expression"), extensions),
                            decode((Map<String, Object>) map.get("rule"), extensions)));
        }
        List<Condition<?>> constraints = new ArrayList<>();
        for (Object item : (List<Object>) json.get("valueConstraints")) {
            constraints.add(decodeCondition((Map<String, Object>) item, extensions));
        }
        return newOptionRule(optional, required, conditionRules, constraints);
    }

    /**
     * 还原单个参数定义；带可选值的参数还原为官方 SingleChoiceOption。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Option<?> decodeOption(Map<String, Object> json) {
        String key = (String) json.get("key");
        Map<String, Object> typeDescriptor = (Map<String, Object>) json.get("type");
        Type type = CatalogTypes.runtimeType(typeDescriptor);
        TypeReference<Object> typeReference = typeReference(type);
        Object defaultValue = RANDOM_UUID_MARKER.equals(json.get("default"))
                ? java.util.UUID.randomUUID().toString() : convert(json.get("default"), type);
        Option option;
        if (json.containsKey("choices")) {
            List<Object> choices = new ArrayList<>();
            for (Object choice : (List<Object>) json.get("choices")) {
                choices.add(convert(choice, type));
            }
            option = new SingleChoiceOption(key, typeReference, choices, defaultValue);
        } else {
            option = new Option(key, typeReference, defaultValue);
        }
        List<String> fallbackKeys = (List<String>) json.get("fallbackKeys");
        if (fallbackKeys != null) {
            option.withFallbackKeys(fallbackKeys.toArray(new String[0]));
        }
        Object description = json.get("description");
        if (description != null) {
            option.withDescription(description.toString());
        }
        return option;
    }

    /**
     * 还原必填规则。
     */
    @SuppressWarnings({"unchecked", "deprecation"})
    private static RequiredOption decodeRequired(
            Map<String, Object> json, ExtensionRegistry extensions) {
        List<Option<?>> options = new ArrayList<>();
        for (Object item : (List<Object>) json.get("options")) {
            options.add(decodeOption((Map<String, Object>) item));
        }
        String kind = (String) json.get("kind");
        switch (kind) {
            case "absolutely":
                return RequiredOption.AbsolutelyRequiredOptions.of(options.toArray(new Option[0]));
            case "exclusive":
                return new RequiredOption.ExclusiveRequiredOptions(options);
            case "bundled":
                return RequiredOption.BundledRequiredOptions.of(options);
            case "conditional":
                return RequiredOption.ConditionalRequiredOptions.of(
                        decodeExpression((Map<String, Object>) json.get("expression"), extensions),
                        options);
            default:
                throw new IllegalStateException("未知的必填规则种类：" + kind);
        }
    }

    /**
     * 还原条件表达式链。
     */
    @SuppressWarnings({"unchecked", "deprecation"})
    private static Expression decodeExpression(
            Map<String, Object> json, ExtensionRegistry extensions) {
        Expression expression =
                Expression.of(
                        decodeCondition((Map<String, Object>) json.get("condition"), extensions));
        if (json.containsKey("next")) {
            Expression next = decodeExpression((Map<String, Object>) json.get("next"), extensions);
            if (Boolean.TRUE.equals(json.get("and"))) {
                expression.and(next);
            } else {
                expression.or(next);
            }
        }
        return expression;
    }

    /**
     * 还原条件链；跨字段比较和扩展条件通过官方构造器创建。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Condition<?> decodeCondition(
            Map<String, Object> json, ExtensionRegistry extensions) {
        Option option = decodeOption((Map<String, Object>) json.get("option"));
        ConditionOperator operator = ConditionOperator.valueOf((String) json.get("operator"));
        Object expect =
                json.containsKey("expect")
                        ? convert(json.get("expect"), option.typeReference().getType())
                        : null;
        Option compareOption =
                json.containsKey("compareOption")
                        ? decodeOption((Map<String, Object>) json.get("compareOption"))
                        : null;
        ConditionExtension extension = null;
        if (operator == ConditionOperator.EXTENSION) {
            extension =
                    extensions.resolve(
                            (String) json.get("extensionClass"), (String) json.get("extension"));
        }
        Condition condition = newCondition(option, operator, expect, compareOption, extension);
        if (json.containsKey("next")) {
            Condition next = decodeCondition((Map<String, Object>) json.get("next"), extensions);
            if (Boolean.TRUE.equals(json.get("and"))) {
                condition.and(next);
            } else {
                condition.or(next);
            }
        }
        return condition;
    }

    /**
     * 按目标类型还原 JSON 值。
     */
    static Object convert(Object value, Type type) {
        if (value == null) {
            return null;
        }
        if (type instanceof Class && ((Class<?>) type).isEnum()) {
            return CatalogTypes.toEnum(value, (Class<?>) type);
        }
        JavaType javaType = MAPPER.getTypeFactory().constructType(type);
        return MAPPER.convertValue(value, javaType);
    }

    /**
     * 构造携带指定类型的官方 TypeReference。
     */
    static TypeReference<Object> typeReference(Type type) {
        return new TypeReference<Object>() {
            @Override
            public Type getType() {
                return type;
            }
        };
    }

    /**
     * 官方 OptionRule 构造器为包内可见，规则目录需要按原结构直接还原。
     */
    private static OptionRule newOptionRule(
            List<Option<?>> optional,
            List<RequiredOption> required,
            List<ConditionRule> conditionRules,
            List<Condition<?>> constraints) {
        try {
            Constructor<OptionRule> constructor =
                    OptionRule.class.getDeclaredConstructor(
                            List.class, List.class, List.class, List.class);
            constructor.setAccessible(true);
            return constructor.newInstance(optional, required, conditionRules, constraints);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法还原 SeaTunnel OptionRule", e);
        }
    }

    /**
     * 官方 Condition 的完整构造器为包内可见，跨字段比较和扩展条件需通过它还原。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Condition<?> newCondition(
            Option option,
            ConditionOperator operator,
            Object expect,
            Option compareOption,
            ConditionExtension extension) {
        try {
            Constructor<Condition> constructor =
                    Condition.class.getDeclaredConstructor(
                            Option.class,
                            ConditionOperator.class,
                            Object.class,
                            Option.class,
                            ConditionExtension.class);
            constructor.setAccessible(true);
            return constructor.newInstance(option, operator, expect, compareOption, extension);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法还原 SeaTunnel Condition", e);
        }
    }

    /**
     * 扩展条件的还原入口；没有登记实现的扩展条件直接报错，不按通过处理。
     */
    public interface ExtensionRegistry {
        /**
         * 按扩展类名和说明返回可执行的条件实现。
         */
        ConditionExtension<?> resolve(String extensionClass, String description);

        /**
         * 不登记任何扩展条件，遇到扩展条件即报错。
         */
        ExtensionRegistry STRICT =
                (extensionClass, description) -> {
                    throw new IllegalStateException(
                            "SeaTunnel 扩展条件没有等价实现："
                                    + extensionClass
                                    + "（"
                                    + description
                                    + "）");
                };
    }

    /**
     * 通用的参数化类型实现，用于还原 List、Map 等泛型参数。
     */
    static final class ParameterizedTypeImpl implements ParameterizedType {
        private final Class<?> raw;
        private final Type[] args;

        ParameterizedTypeImpl(Class<?> raw, Type... args) {
            this.raw = raw;
            this.args = args;
        }

        @Override
        public Type[] getActualTypeArguments() {
            return args.clone();
        }

        @Override
        public Type getRawType() {
            return raw;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ParameterizedType)) {
                return false;
            }
            ParameterizedType that = (ParameterizedType) o;
            return raw.equals(that.getRawType())
                    && Arrays.equals(args, that.getActualTypeArguments())
                    && that.getOwnerType() == null;
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(args) ^ raw.hashCode();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder(raw.getName()).append('<');
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(args[i].getTypeName());
            }
            return sb.append('>').toString();
        }
    }
}
