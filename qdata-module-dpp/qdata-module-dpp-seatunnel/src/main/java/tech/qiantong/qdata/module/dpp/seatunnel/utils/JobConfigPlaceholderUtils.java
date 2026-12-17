/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.module.dpp.seatunnel.utils;

import org.apache.seatunnel.api.sink.SaveModePlaceHolder;
import org.apache.seatunnel.api.sink.TablePlaceholder;

import tech.qiantong.qdata.module.dpp.seatunnel.exception.SeatunnelErrorEnum;
import tech.qiantong.qdata.module.dpp.seatunnel.exception.SeatunnelException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 平台占位符处理，沿用原平台的 ${name}、${name:default} 及反斜杠转义规则。
 *
 * <p>替换在配置值渲染为 HOCON 之前进行，替换结果由官方渲染器统一转义，
 * 值中的引号、反斜杠不会破坏配置结构。SeaTunnel 运行期表占位符
 * （{@link TablePlaceholder}，如 ${table_name}、${database_name}）由引擎在运行时替换，这里原样保留。
 */
public final class JobConfigPlaceholderUtils {

    /**
     * 匹配占位符名称、可选默认值以及前置转义字符。
     */
    private static final Pattern PLACEHOLDER = Pattern.compile("(\\\\{0,2})\\$\\{(\\w+)(?::(.*?))?\\}");
    private static final Set<String> CREATE_TEMPLATE_PLACEHOLDERS = Arrays.stream(SaveModePlaceHolder.values())
            .map(SaveModePlaceHolder::getPlaceHolderKey)
            .collect(Collectors.toSet());

    private JobConfigPlaceholderUtils() {
    }

    /**
     * 校验占位符取值：不允许占用 SeaTunnel 运行期表占位符的名称。
     */
    public static void checkValues(Map<String, String> values) {
        if (values == null) {
            return;
        }
        for (String name : values.keySet()) {
            if (TablePlaceholder.isSystemPlaceholder(name)) {
                throw new IllegalArgumentException("${" + name + "} 是 SeaTunnel 运行期表占位符，不能作为平台占位符填写");
            }
        }
    }

    /**
     * 递归替换配置值中的占位符，返回新的值。
     */
    @SuppressWarnings("unchecked")
    public static Object replace(Object value, Map<String, String> values) {
        Map<String, String> placeholderValues = values == null ? Collections.emptyMap() : values;
        if (value instanceof String) {
            return replaceText((String) value, placeholderValues);
        }
        if (value instanceof Map) {
            Map<String, Object> result = new LinkedHashMap<>();
            for (Map.Entry<String, Object> entry : ((Map<String, Object>) value).entrySet()) {
                Object entryValue = entry.getValue();
                if ("save_mode_create_template".equals(entry.getKey()) && entryValue instanceof String) {
                    result.put(entry.getKey(), replaceText((String) entryValue, placeholderValues, true));
                } else {
                    result.put(entry.getKey(), replace(entryValue, placeholderValues));
                }
            }
            return result;
        }
        if (value instanceof List) {
            List<Object> result = new ArrayList<>();
            for (Object item : (List<Object>) value) {
                result.add(replace(item, placeholderValues));
            }
            return result;
        }
        return value;
    }

    /**
     * 替换单个字符串中的占位符。
     */
    static String replaceText(String text, Map<String, String> values) {
        return replaceText(text, values, false);
    }

    private static String replaceText(String text, Map<String, String> values, boolean createTemplate) {
        Matcher matcher = PLACEHOLDER.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String escape = matcher.group(1);
            String name = matcher.group(2);
            if (escape != null && !escape.isEmpty()) {
                // 带转义的占位符去掉转义字符后原样保留。
                String withoutEscape = matcher.group().replace("\\\\${", "${").replace("\\${", "${");
                matcher.appendReplacement(result, Matcher.quoteReplacement(withoutEscape));
                continue;
            }
            if (TablePlaceholder.isSystemPlaceholder(name)
                    || (createTemplate && matcher.group(3) == null && CREATE_TEMPLATE_PLACEHOLDERS.contains(name))) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            String replacement = values.getOrDefault(name, matcher.group(3));
            if (replacement == null) {
                throw new SeatunnelException(SeatunnelErrorEnum.JOB_NO_VALUE_FOUND_FOR_PLACEHOLDER, name);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
