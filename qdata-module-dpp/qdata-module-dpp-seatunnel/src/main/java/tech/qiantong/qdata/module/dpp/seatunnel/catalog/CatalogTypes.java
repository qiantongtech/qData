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

import org.apache.seatunnel.shade.com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.BeanDescription;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.DeserializationConfig;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.JavaType;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import org.apache.seatunnel.shade.com.fasterxml.jackson.databind.PropertyName;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 规则目录中参数类型的描述与还原。
 *
 * <p>描述格式：
 * <ul>
 *   <li>{@code {"kind":"class","class":"java.lang.String"}}：JDK 及官方 API 可加载的普通类型；</li>
 *   <li>{@code {"kind":"enum","class":"...","values":["text"...]}}：枚举，值为官方匹配所用的 toString() 文本；</li>
 *   <li>{@code {"kind":"object","class":"...","properties":{...},"ignoreUnknown":false}}：插件专有的对象类型，
 *       记录官方 ObjectMapper 反序列化时可接受的属性及其类型，用于离线校验结构；</li>
 *   <li>{@code {"kind":"generic","raw":"java.util.List","args":[...]}}：泛型集合。</li>
 * </ul>
 *
 * <p>运行时无法加载插件专有类：枚举还原为 String 并由 {@link #enumValues} 提供可选值，
 * 对象还原为 {@code Map<String, Object>}。
 */
public final class CatalogTypes {

    private CatalogTypes() {
    }

    /**
     * 描述官方参数的 Java 类型。
     */
    public static Map<String, Object> describe(Type type) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (type instanceof Class) {
            Class<?> clazz = (Class<?>) type;
            if (clazz.isEnum()) {
                result.put("kind", "enum");
                result.put("class", clazz.getName());
                List<String> values = new ArrayList<>();
                for (Object constant : clazz.getEnumConstants()) {
                    values.add(constant.toString());
                }
                result.put("values", values);
            } else if (isPlainClass(clazz)) {
                result.put("kind", "class");
                result.put("class", clazz.getName());
            } else {
                return describeObject(MAPPER.constructType(clazz), new HashSet<>());
            }
        } else if (type instanceof ParameterizedType) {
            ParameterizedType parameterized = (ParameterizedType) type;
            result.put("kind", "generic");
            result.put("raw", ((Class<?>) parameterized.getRawType()).getName());
            List<Object> args = new ArrayList<>();
            for (Type arg : parameterized.getActualTypeArguments()) {
                args.add(describe(arg));
            }
            result.put("args", args);
        } else if (type instanceof WildcardType) {
            return describe(((WildcardType) type).getUpperBounds()[0]);
        } else if (type instanceof GenericArrayType) {
            result.put("kind", "generic");
            result.put("raw", "java.util.List");
            List<Object> args = new ArrayList<>();
            args.add(describe(((GenericArrayType) type).getGenericComponentType()));
            result.put("args", args);
        } else {
            throw new IllegalArgumentException("不支持的参数类型：" + type);
        }
        return result;
    }

    /**
     * 与官方 ConfigUtil、ReadonlyConfig 相同的默认 ObjectMapper，用于读取插件对象类型的反序列化规则。
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 按官方 ObjectMapper 的反序列化规则描述对象类型：可写入的属性（含别名）、属性类型、是否忽略未知属性。
     */
    private static Map<String, Object> describeObject(JavaType type, Set<String> visiting) {
        Map<String, Object> result = new LinkedHashMap<>();
        Class<?> clazz = type.getRawClass();
        result.put("kind", "object");
        result.put("class", clazz.getName());
        if (!visiting.add(clazz.getName())) {
            result.put("recursive", true);
            return result;
        }
        DeserializationConfig config = MAPPER.getDeserializationConfig();
        BeanDescription bean = config.introspect(type);
        if (bean.getClassInfo().getAnnotation(JsonDeserialize.class) != null) {
            result.put("customDeserializer", true);
            visiting.remove(clazz.getName());
            return result;
        }
        JsonIgnoreProperties.Value ignorals = config.getDefaultPropertyIgnorals(clazz, bean.getClassInfo());
        result.put("ignoreUnknown", ignorals != null && ignorals.getIgnoreUnknown());
        Map<String, Object> properties = new LinkedHashMap<>();
        for (BeanPropertyDefinition property : bean.findProperties()) {
            if (!property.hasSetter() && !property.hasField() && !property.hasConstructorParameter()) {
                continue;
            }
            Map<String, Object> descriptor = describeJavaType(property.getPrimaryType(), visiting);
            List<String> aliases = new ArrayList<>();
            if (property.getPrimaryMember() != null) {
                List<PropertyName> found =
                        config.getAnnotationIntrospector().findPropertyAliases(property.getPrimaryMember());
                if (found != null) {
                    for (PropertyName alias : found) {
                        aliases.add(alias.getSimpleName());
                    }
                }
            }
            if (!aliases.isEmpty()) {
                descriptor.put("aliases", aliases);
            }
            properties.put(property.getName(), descriptor);
        }
        result.put("properties", properties);
        visiting.remove(clazz.getName());
        return result;
    }

    /**
     * 描述对象属性的类型；嵌套枚举记录 Jackson 接受的文本。
     */
    private static Map<String, Object> describeJavaType(JavaType type, Set<String> visiting) {
        Map<String, Object> result = new LinkedHashMap<>();
        Class<?> raw = type.getRawClass();
        if (type.isCollectionLikeType() || type.isArrayType()) {
            result.put("kind", "generic");
            result.put("raw", "java.util.List");
            List<Object> args = new ArrayList<>();
            args.add(describeJavaType(type.getContentType(), visiting));
            result.put("args", args);
        } else if (type.isMapLikeType()) {
            result.put("kind", "generic");
            result.put("raw", "java.util.Map");
            List<Object> args = new ArrayList<>();
            args.add(describeJavaType(type.getKeyType(), visiting));
            args.add(describeJavaType(type.getContentType(), visiting));
            result.put("args", args);
        } else if (raw.isEnum()) {
            result.put("kind", "enum");
            result.put("class", raw.getName());
            List<String> values = new ArrayList<>();
            List<String> jsonValues = new ArrayList<>();
            for (Object constant : raw.getEnumConstants()) {
                values.add(constant.toString());
                try {
                    jsonValues.add(MAPPER.convertValue(constant, String.class));
                } catch (IllegalArgumentException e) {
                    jsonValues.add(((Enum<?>) constant).name());
                }
            }
            result.put("values", values);
            result.put("jsonValues", jsonValues);
        } else if (raw.isPrimitive() || raw.getName().startsWith("java.") || raw.getClassLoader() == null) {
            result.put("kind", "class");
            result.put("class", raw.isPrimitive() ? type.getRawClass().getName() : raw.getName());
        } else {
            return describeObject(type, visiting);
        }
        return result;
    }

    /**
     * JDK 类型及运行时类路径中稳定存在的官方 API 类型。
     */
    private static boolean isPlainClass(Class<?> clazz) {
        return clazz.isPrimitive()
                || clazz.getName().startsWith("java.")
                || clazz.getClassLoader() == null;
    }

    /**
     * 将类型描述还原为运行时可用的 Java 类型。
     */
    @SuppressWarnings("unchecked")
    public static Type runtimeType(Map<String, Object> descriptor) {
        String kind = (String) descriptor.get("kind");
        switch (kind) {
            case "class":
                return load((String) descriptor.get("class"), Object.class);
            case "enum":
                Class<?> enumClass = loadOrNull((String) descriptor.get("class"));
                return enumClass != null && enumClass.isEnum() ? enumClass : String.class;
            case "object":
                Class<?> objectClass = loadOrNull((String) descriptor.get("class"));
                return objectClass != null
                        ? objectClass
                        : new OptionRuleCodec.ParameterizedTypeImpl(
                                Map.class, String.class, Object.class);
            case "generic":
                Class<?> raw = load((String) descriptor.get("raw"), Object.class);
                List<Object> args = (List<Object>) descriptor.get("args");
                Type[] types = new Type[args.size()];
                for (int i = 0; i < args.size(); i++) {
                    types[i] = runtimeType((Map<String, Object>) args.get(i));
                }
                return new OptionRuleCodec.ParameterizedTypeImpl(raw, types);
            default:
                throw new IllegalArgumentException("未知的类型种类：" + kind);
        }
    }

    /**
     * 返回枚举参数的官方可选文本；非枚举返回 null。
     */
    @SuppressWarnings("unchecked")
    public static List<String> enumValues(Map<String, Object> descriptor) {
        return "enum".equals(descriptor.get("kind"))
                ? (List<String>) descriptor.get("values")
                : null;
    }

    /**
     * 判断类型描述是否为列表。
     */
    public static boolean isList(Map<String, Object> descriptor) {
        return "generic".equals(descriptor.get("kind"))
                && isAssignable((String) descriptor.get("raw"), java.util.Collection.class);
    }

    /**
     * 判断类型描述是否为映射或对象。
     */
    public static boolean isMapOrObject(Map<String, Object> descriptor) {
        return "object".equals(descriptor.get("kind"))
                || ("generic".equals(descriptor.get("kind"))
                        && isAssignable((String) descriptor.get("raw"), Map.class));
    }

    /**
     * 按官方枚举转换规则匹配文本：比较 toString() 忽略大小写。
     */
    public static String matchEnumText(Object value, List<String> values) {
        String text = value.toString().toUpperCase(Locale.ROOT);
        for (String candidate : values) {
            if (candidate.toUpperCase(Locale.ROOT).equals(text)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * 按官方规则将值转换为运行时可加载的枚举常量。
     */
    static Object toEnum(Object value, Class<?> enumClass) {
        if (enumClass.isInstance(value)) {
            return value;
        }
        String text = value.toString().toUpperCase(Locale.ROOT);
        for (Object constant : enumClass.getEnumConstants()) {
            if (constant.toString().toUpperCase(Locale.ROOT).equals(text)) {
                return constant;
            }
        }
        throw new IllegalArgumentException(
                "无法解析枚举 " + enumClass.getName() + " 的取值：" + value);
    }

    private static boolean isAssignable(String className, Class<?> target) {
        Class<?> clazz = loadOrNull(className);
        return clazz != null && target.isAssignableFrom(clazz);
    }

    private static Class<?> load(String name, Class<?> fallback) {
        Class<?> clazz = loadOrNull(name);
        return clazz == null ? fallback : clazz;
    }

    private static Class<?> loadOrNull(String name) {
        switch (name) {
            case "int":
                return Integer.class;
            case "long":
                return Long.class;
            case "boolean":
                return Boolean.class;
            case "double":
                return Double.class;
            case "float":
                return Float.class;
            default:
                break;
        }
        try {
            return Class.forName(name, false, CatalogTypes.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }
}
