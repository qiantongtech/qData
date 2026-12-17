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

package tech.qiantong.qdata.module.dpp.seatunnel.dag;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.PluginOptions;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 汇总插件目录中的运行能力及数据处理图的输入、输出约束。 */
public final class DagCapabilities {
    private DagCapabilities() {
    }

    /** Source 不接收输入；其他节点的输入数量按图规模上限约束。 */
    static int maxInputs(PluginDefinition plugin) {
        if ("source".equals(plugin.getType())) {
            return 0;
        }
        // v3.0.0 MultipleTableJobConfigParser 对 Transform/Sink 均读取输入列表。
        // 多输入为同结构数据流的 union，不表示 JOIN；结构约束在编译器中单独检查。
        return 1000;
    }

    /**
     * 返回指定模式下的插件目录、输入输出数量及多输入条件。
     *
     * <p>modes 表示能否使用某种执行模式，continuousStreaming 表示是否能持续采集；
     * 有界来源可以进入 STREAMING，但不会因此变成持续增量来源。
     */
    public static Map<String, Object> describe(PluginCatalog catalog, ExecutionMode mode) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("schemaVersion", 1);
        result.put("seatunnelVersion", PluginCatalog.SEATUNNEL_VERSION);
        result.put("executionMode", mode.name());
        result.put("validationScope", "STATIC");
        List<Map<String, Object>> plugins = new ArrayList<>();
        for (PluginDefinition plugin : catalog.all()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", plugin.getType());
            item.put("name", plugin.getName());
            item.put("artifact", plugin.getArtifact());
            Map<String, Object> modes = new LinkedHashMap<>();
            // 返回值需要补充引擎模式语义，先复制目录元数据，避免改写共享定义。
            Object declaredModes = PluginOptions.copy(plugin.getCapability().get("modes"));
            if (declaredModes instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> sourceModes = (Map<String, Object>) declaredModes;
                modes.putAll(sourceModes);
                item.put("continuousStreaming", sourceModes.get("STREAMING"));
                // 官方引擎允许 STREAMING 使用有界 Source，但读完后会结束。
                modes.put("STREAMING", true);
            }
            item.put("modes", modes);
            item.put("minInputs", "source".equals(plugin.getType()) ? 0 : 1);
            item.put("maxInputs", maxInputs(plugin));
            // 输出数量指注册的数据集个数，同一数据集可以被多个下游复用。
            item.put("maxOutputs", "sink".equals(plugin.getType()) ? 0 : 1);
            item.put("fanOutAllowed", !"sink".equals(plugin.getType()));
            item.put("multiTableRead", plugin.getCapability().get("multiTableRead"));
            item.put("multiTableWrite", plugin.getCapability().get("multiTableWrite"));
            item.put("docs", new ArrayList<>(plugin.getDocs()));
            if (!"source".equals(plugin.getType())) {
                item.put("multiInputSemantics", "UNION_SAME_ROW_TYPE");
                item.put("multiInputConstraint", "上游首表的 SeaTunnelRowType 必须一致；Sink 不能同时接多表数据集和其他数据集。未知结构返回 WARNING");
            }
            if ("source".equals(plugin.getType())) {
                if (Boolean.FALSE.equals(modes.get(mode.name()))) {
                    continue;
                }
            }
            plugins.add(item);
        }
        result.put("plugins", plugins);
        result.put("jdbcDialects", catalog.getJdbcDialects());
        return result;
    }
}
