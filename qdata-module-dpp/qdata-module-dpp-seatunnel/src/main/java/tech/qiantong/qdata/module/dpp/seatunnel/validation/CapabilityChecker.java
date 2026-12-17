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
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 按官方能力校验插件组合。
 *
 * <p>运行模式只约束 Source：官方 FactoryUtil#ensureJobModeMatch 在 BATCH 作业中拒绝无界 Source；
 * STREAMING 作业中恒为有界的 Source 读完即结束，不构成持续增量，同样视为不支持。
 * 与配置相关的 Source（CDC 的 stop.mode、文件的 discovery_mode、Pulsar 的 cursor.stop.mode）
 * 按最终参数判断。整库同步要求 Source 具备官方多表读取能力。
 */
public final class CapabilityChecker {

    private CapabilityChecker() {
    }

    /**
     * 校验 Source 在指定执行模式下可用。
     */
    @SuppressWarnings("unchecked")
    public static void checkSourceMode(PluginDefinition source, ExecutionMode mode, Map<String, Object> config) {
        Map<String, Object> modes = (Map<String, Object>) source.getCapability().get("modes");
        if (modes == null) {
            throw new IllegalStateException("缺少插件运行模式能力元数据：" + source);
        }
        Object rule = modes.get(mode.name());
        String evidence = String.valueOf(source.getCapability().get("modeEvidence"));
        if (Boolean.TRUE.equals(rule)) {
            return;
        }
        if (Boolean.FALSE.equals(rule)) {
            throw new IllegalArgumentException(String.format(
                    "%s 不支持 %s 执行模式（官方依据：%s）", source, mode, evidence));
        }
        Map<String, Object> condition = (Map<String, Object>) rule;
        if (!matches(condition, config)) {
            throw new IllegalArgumentException(String.format(
                    "%s 在当前参数下不能以 %s 模式运行，需要满足：%s（官方依据：%s）",
                    source, mode, describe(condition), evidence));
        }
    }

    /**
     * 校验 Source 具备官方多表读取能力（整库同步）。
     */
    public static void checkMultiTableSource(PluginDefinition source) {
        if (!Boolean.TRUE.equals(source.getCapability().get("multiTableRead"))) {
            throw new IllegalArgumentException(source + " 在 SeaTunnel 3.0.0 中没有多表读取能力（无 table_list、tables_configs、"
                    + "table-names 等官方多表参数，文档亦未声明），不能用于整库同步");
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean matches(Map<String, Object> condition, Map<String, Object> config) {
        if (condition.containsKey("allOf")) {
            for (Object item : (List<Object>) condition.get("allOf")) {
                if (!test((Map<String, Object>) item, config)) {
                    return false;
                }
            }
            return true;
        }
        for (Object item : (List<Object>) condition.get("anyOf")) {
            if (test((Map<String, Object>) item, config)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static boolean test(Map<String, Object> item, Map<String, Object> config) {
        Object value = config.get(item.get("key"));
        if (value == null) {
            value = item.get("default");
        }
        String text = value == null ? null : value.toString().toUpperCase(Locale.ROOT);
        if (item.containsKey("in")) {
            return text != null && upper((List<Object>) item.get("in")).contains(text);
        }
        return text == null || !upper((List<Object>) item.get("notIn")).contains(text);
    }

    private static List<String> upper(List<Object> values) {
        List<String> result = new java.util.ArrayList<>();
        for (Object value : values) {
            result.add(value.toString().toUpperCase(Locale.ROOT));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static String describe(Map<String, Object> condition) {
        boolean all = condition.containsKey("allOf");
        StringBuilder sb = new StringBuilder();
        for (Object item : (List<Object>) condition.get(all ? "allOf" : "anyOf")) {
            Map<String, Object> map = (Map<String, Object>) item;
            if (sb.length() > 0) {
                sb.append(all ? " 且 " : " 或 ");
            }
            sb.append(map.get("key")).append(map.containsKey("in") ? " 取值为 " + map.get("in")
                    : " 取值不为 " + map.get("notIn"));
        }
        return sb.toString();
    }
}
