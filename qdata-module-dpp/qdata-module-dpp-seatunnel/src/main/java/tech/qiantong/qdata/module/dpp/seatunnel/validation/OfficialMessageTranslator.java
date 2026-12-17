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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 把官方 seatunnel-api 3.0.0 产生的英文校验信息翻译为中文。
 *
 * <p>官方 ConfigValidator、ConfigUtil、ReadonlyConfig 的报错文本写在官方 jar 中，无法直接修改；
 * 这里按官方源码中的固定模板逐条替换，参数名、取值、条件表达式等原样保留。
 * 未覆盖的模板保持原文，不做猜测性翻译。
 */
final class OfficialMessageTranslator {

    /**
     * 官方 OptionValidationException 等异常带有的错误码前缀，与本模块的中文说明重复，直接去掉。
     */
    private static final Pattern ERROR_CODE_PREFIX =
            Pattern.compile("ErrorCode:\\[[^\\]]*\\], ErrorDescription:\\[[^\\]]*\\] - ");

    /**
     * 官方 OptionUtil.formatError 中的错误类型。
     */
    private static final Map<String, String> ERROR_TYPES = new LinkedHashMap<>();

    private static final Pattern ERROR_TYPE_LINE = Pattern.compile("\n(\\s+)type: (\\w+)");

    private static final List<Rule> RULES = new ArrayList<>();

    static {
        ERROR_TYPES.put("required", "必填");
        ERROR_TYPES.put("value", "取值约束");
        ERROR_TYPES.put("bundled", "成组");
        ERROR_TYPES.put("exclusive", "互斥");
        ERROR_TYPES.put("conditional", "条件");
        ERROR_TYPES.put("singleChoice", "可选值");

        // ConfigValidator#validate 汇总格式。
        rule("Option validation failed \\((\\d+) errors?\\):", "参数校验未通过（共 $1 项）：");
        rule("(\n\\s*\\[\\d+\\] )options?: ", "$1参数：");
        rule("\n(\\s+)constraint: ", "\n$1约束：");
        // ConfigValidator 各类约束说明。
        rule("required option is not configured when \\[([^\n]*)\\]", "必填参数未配置（条件：$1）");
        rule("required option is not configured", "必填参数未配置");
        rule("required because \\[([^\n]*)\\] is true", "满足条件 [$1] 时必填");
        rule("bundled options must be present or absent together \\(present: \\[([^\\]]*)\\], absent: \\[([^\\]]*)\\]\\)",
                "这些参数必须同时配置或同时不配置（已配置：[$1]，未配置：[$2]）");
        rule("exactly one option must be set, but none are configured", "必须且只能配置其中一个，当前一个都没有配置");
        rule("mutually exclusive, but multiple are set: ", "只能配置其中一个，当前配置了多个：");
        rule("optionValues must not be empty", "可选值列表不能为空");
        rule("defaultValue\\((.*?)\\) must be one of ", "默认值 $1 不在可选值中，可选值：");
        rule("\\bvalue\\((.*?)\\) must be one of ", "取值 $1 不在可选值中，可选值：");
        rule("This type option\\((.*?)\\) of validation is not supported", "不支持校验此类参数：$1");
        // ConfigValidator#validateUnknownKeys。
        rule("Connector '([^']*)' has unknown option keys: (.*?)\\. Please check for typos\\. Declared options are: ",
                "$1 中存在未声明的参数：$2，请检查拼写。已声明的参数：");
        // OptionValidationException(Option)。
        rule("The option\\(\"([^\"]*)\"\\)  is incorrectly configured, please refer to the doc: ",
                "参数 $1 配置不正确，请参考说明：");
        // Condition#toString 中的文字运算符。
        rule("('[^'\n]+') is not blank", "$1 不为空白");
        rule("('[^'\n]+') is not empty", "$1 不为空");
        rule("('[^'\n]+') has unique elements", "$1 元素不重复");
        rule("('[^'\n]+') is uppercase", "$1 为大写");
        rule("('[^'\n]+') is lowercase", "$1 为小写");
        rule("('[^'\n]+') starts with ", "$1 开头为 ");
        rule("('[^'\n]+') contains keys ", "$1 包含键 ");
        rule("('[^'\n]+') contains key ", "$1 包含键 ");
        rule("('[^'\n]+') contains ", "$1 包含 ");
        rule("('[^'\n]+') matches ", "$1 匹配 ");
        // ConditionEvaluators、Condition 执行期错误。
        rule("Cannot compare null values in numeric comparison: ", "数值比较的两侧不能为 null：");
        rule("Cannot compare values of type (\\S+) and (\\S+)", "无法比较 $1 类型与 $2 类型的值");
        rule("Condition for option '([^']*)' has a null operator", "参数 $1 的条件缺少运算符");
        // ConfigUtil、ReadonlyConfig 类型转换错误。
        rule("Json parsing exception, value '", "参数值解析失败，值 '");
        rule("', and expected type '", "'，期望类型 '");
        rule("Json parsing exception\\.", "参数值解析失败");
        rule("Configuration value (\\S+) overflows/underflows the (integer|float) type\\.", "参数值 $1 超出 $2 类型的取值范围");
        rule("Duration value cannot be blank\\.", "时长不能为空白");
        rule("Could not parse duration value '(.*?)'\\. Supported formats: shorthand \\(e\\.g\\. 10S, 500MS\\) "
                + "or ISO-8601 \\(e\\.g\\. PT10S\\)\\.", "无法解析时长 '$1'，支持的格式：简写（如 10S、500MS）或 ISO-8601（如 PT10S）");
        rule("Unrecognized option for boolean: (.*?)\\. Expected either true or false\\(case insensitive\\)",
                "无法识别的布尔值：$1，应为 true 或 false（不区分大小写）");
        rule("Could not parse value for enum (.*?)\\. Expected one of: ", "无法解析枚举 $1 的取值，可选值：");
        rule("Could not parse json, value: ", "无法解析 JSON，值：");
        rule("Unsupported type: ", "不支持的类型：");
        rule("Option not be null\\.", "参数不能为 null");
    }

    private OfficialMessageTranslator() {
    }

    /**
     * 翻译官方校验信息；null 原样返回。
     */
    static String translate(String message) {
        if (message == null) {
            return null;
        }
        String result = ERROR_CODE_PREFIX.matcher(message).replaceAll("");
        result = translateErrorTypes(result);
        for (Rule rule : RULES) {
            result = rule.pattern.matcher(result).replaceAll(rule.replacement);
        }
        return result;
    }

    private static String translateErrorTypes(String message) {
        Matcher matcher = ERROR_TYPE_LINE.matcher(message);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String type = ERROR_TYPES.getOrDefault(matcher.group(2), matcher.group(2));
            matcher.appendReplacement(sb, Matcher.quoteReplacement("\n" + matcher.group(1) + "类型：" + type));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static void rule(String regex, String replacement) {
        RULES.add(new Rule(Pattern.compile(regex), replacement));
    }

    /**
     * 一条翻译规则。
     */
    private static final class Rule {
        private final Pattern pattern;
        private final String replacement;

        private Rule(Pattern pattern, String replacement) {
            this.pattern = pattern;
            this.replacement = replacement;
        }
    }
}
