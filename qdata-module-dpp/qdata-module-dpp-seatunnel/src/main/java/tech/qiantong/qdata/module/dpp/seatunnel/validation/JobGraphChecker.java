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

package tech.qiantong.qdata.module.dpp.seatunnel.validation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 拓扑检查，移植自 v3.0.0 seatunnel-engine-core ConfigParserUtil#checkGraph 的复杂图规则
 * （生成器总是显式输出 plugin_output / plugin_input，因此始终按复杂图校验）：
 * Source、Sink 不能为空；Source 与 Transform 必须有 plugin_output 且互不重复；
 * Transform 与 Sink 必须有 plugin_input 且引用已存在的表；每张表都必须被使用。
 * 引擎模块依赖执行环境，不适合引入配置生成模块，故按原逻辑移植。
 */
public final class JobGraphChecker {

    private JobGraphChecker() {
    }

    /**
     * 单个插件的引用信息。
     */
    public static final class Node {
        private final String pluginName;
        private final String output;
        private final List<String> inputs;

        public Node(String pluginName, String output, List<String> inputs) {
            this.pluginName = pluginName;
            this.output = output;
            this.inputs = inputs;
        }
    }

    /**
     * 按官方规则检查拓扑。
     */
    public static void check(List<Node> sources, List<Node> transforms, List<Node> sinks) {
        if (sources.isEmpty() || sinks.isEmpty()) {
            throw new IllegalArgumentException("Source 和 Sink 都不能为空");
        }
        for (Node node : sources) {
            requireOutput(node);
        }
        for (Node node : transforms) {
            requireOutput(node);
            requireInput(node);
        }
        for (Node node : sinks) {
            requireInput(node);
        }
        Map<String, Node> created = new LinkedHashMap<>();
        Map<String, Boolean> linked = new LinkedHashMap<>();
        for (List<Node> nodes : java.util.Arrays.asList(sources, transforms)) {
            for (Node node : nodes) {
                Node old = created.put(node.output, node);
                if (old != null) {
                    throw new IllegalArgumentException(String.format(
                            "插件 %s 与 %s 的 plugin_output 取值都是 '%s'，必须互不相同",
                            node.pluginName, old.pluginName, node.output));
                }
                linked.put(node.output, false);
            }
        }
        for (List<Node> nodes : java.util.Arrays.asList(transforms, sinks)) {
            for (Node node : nodes) {
                for (String input : node.inputs) {
                    if (!created.containsKey(input)) {
                        throw new IllegalArgumentException(String.format(
                                "[%s] 的 plugin_input 配置有误：找不到 source/transform [%s]",
                                node.pluginName, input));
                    }
                    linked.put(input, true);
                }
            }
        }
        for (Map.Entry<String, Boolean> entry : linked.entrySet()) {
            if (!entry.getValue()) {
                throw new IllegalArgumentException(String.format(
                        "plugin_input 配置有误：source/transform（%2$s）输出的表（%1$s）没有被使用",
                        entry.getKey(), created.get(entry.getKey()).pluginName));
            }
        }
    }

    private static void requireOutput(Node node) {
        if (node.output == null || node.output.isEmpty()) {
            throw new IllegalArgumentException(String.format(
                    "source/transform（%s）没有配置 plugin_output", node.pluginName));
        }
    }

    private static void requireInput(Node node) {
        if (node.inputs == null || node.inputs.isEmpty()) {
            throw new IllegalArgumentException(String.format(
                    "transform/sink（%s）没有配置 plugin_input", node.pluginName));
        }
    }
}
