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

import org.apache.seatunnel.common.constants.PluginType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;

/**
 * 数据处理图的结构校验、邻接索引和拓扑排序。
 *
 * <p>保留原始请求位置用于问题定位，按节点标识确定排序以保证配置输出稳定。
 */
final class DagGraph {
    /** 按节点标识排序的插件实例。 */
    final Map<String, SeaTunnelDagRequest.Node> nodes = new TreeMap<>();

    /** 节点方向索引，用于检查 Source／Transform／Sink 的入度和出度。 */
    final Map<String, PluginType> types = new HashMap<>();

    /** 目标节点到输入连线的索引，输入按 inputOrder、上游节点标识依次排序。 */
    final Map<String, List<SeaTunnelDagRequest.Edge>> incoming = new HashMap<>();

    /** 上游节点到下游节点标识的邻接表。 */
    final Map<String, List<String>> outgoing = new HashMap<>();

    /** 节点在原始 nodes 数组中的位置，与拓扑排序无关。 */
    final Map<String, String> paths = new HashMap<>();

    /** Source／Transform 的输出别名；别名在整个配置中唯一。 */
    final Map<String, String> outputs = new LinkedHashMap<>();

    /** Kahn 算法生成的稳定拓扑序。 */
    final List<String> order = new ArrayList<>();

    /**
     * 建立图索引，检查协议、标识、引用、节点方向、输入顺序和环路。
     *
     * @param request 数据处理图请求
     * @param issues 收集 ERROR 和多管道 WARNING 的结果列表
     * @return 图索引；存在 ERROR 时可能未完成构建，调用方应先检查校验结果
     */
    static DagGraph inspect(SeaTunnelDagRequest request, List<DagIssue> issues) {
        DagGraph graph = new DagGraph();
        if (request == null || !Integer.valueOf(1).equals(request.getSchemaVersion())) {
            issues.add(DagIssue.of("DAG_REQUEST_INVALID", null, "schemaVersion", "需要 DAG 请求，schemaVersion 必须为 1"));
            return graph;
        }
        if (request.getNodes() == null || request.getNodes().isEmpty() || request.getNodes().size() > 1000
                || request.getEdges() == null || request.getEdges().size() > 10000) {
            issues.add(DagIssue.of("DAG_SIZE_INVALID", null, "nodes", "节点数须为 1～1000，连线数不能超过 10000"));
            return graph;
        }
        Set<String> outputNames = new HashSet<>();
        for (int i = 0; i < request.getNodes().size(); i++) {
            SeaTunnelDagRequest.Node node = request.getNodes().get(i);
            String path = "nodes[" + i + "]";
            if (node == null || node.getId() == null || !node.getId().matches("[A-Za-z0-9_-]{1,128}")) {
                issues.add(DagIssue.of("DAG_NODE_ID_INVALID", null, path + ".id", "节点 id 需为 1～128 位字母、数字、下划线或连字符"));
                continue;
            }
            String id = node.getId();
            if (graph.nodes.putIfAbsent(id, node) != null) {
                issues.add(DagIssue.of("DAG_NODE_ID_DUPLICATED", id, path + ".id", "节点 id 重复"));
                continue;
            }
            graph.paths.put(id, path);
            graph.incoming.put(id, new ArrayList<>());
            graph.outgoing.put(id, new ArrayList<>());
            PluginType type;
            try {
                type = PluginType.valueOf(node.getType() == null ? "" : node.getType().toUpperCase(Locale.ROOT));
                if (type != PluginType.SOURCE && type != PluginType.TRANSFORM && type != PluginType.SINK) {
                    throw new IllegalArgumentException();
                }
            } catch (IllegalArgumentException e) {
                issues.add(DagIssue.of("DAG_NODE_TYPE_INVALID", id, path + ".type", "type 必须为 SOURCE、TRANSFORM 或 SINK"));
                continue;
            }
            graph.types.put(id, type);
            if (node.getConnectorType() == null || node.getConnectorType().trim().isEmpty()) {
                issues.add(DagIssue.of("DAG_PLUGIN_REQUIRED", id, path + ".connectorType", "connectorType 不能为空"));
            }
            if (type == PluginType.TRANSFORM && (node.getDatasourceId() != null
                    || node.getDatasourceConfig() != null && !node.getDatasourceConfig().isEmpty()
                    || node.getDataSourceOption() != null || node.getSelectTableFields() != null)) {
                issues.add(DagIssue.of("DAG_TRANSFORM_ENDPOINT_INVALID", id, path, "转换节点不能设置数据源连接或库表选择"));
            }
            if (type == PluginType.SINK) {
                if (node.getOutputName() != null) {
                    issues.add(DagIssue.of("DAG_SINK_OUTPUT_INVALID", id, path + ".outputName", "Sink 不能声明输出数据集"));
                }
            } else {
                String output = node.getOutputName() == null ? "Table" + id.replace('-', '_') : node.getOutputName();
                if (!output.matches("[A-Za-z_][A-Za-z0-9_]{0,159}")) {
                    issues.add(DagIssue.of("DAG_OUTPUT_NAME_INVALID", id, path + ".outputName", "输出名须为合法的字母、数字、下划线标识符"));
                } else if (!outputNames.add(output)) {
                    issues.add(DagIssue.of("DAG_OUTPUT_NAME_DUPLICATED", id, path + ".outputName", "输出数据集名称重复，请显式设置不同的 outputName"));
                } else {
                    graph.outputs.put(id, output);
                }
            }
        }
        Set<String> edgeIds = new HashSet<>();
        Set<List<String>> pairs = new HashSet<>();
        for (int i = 0; i < request.getEdges().size(); i++) {
            SeaTunnelDagRequest.Edge edge = request.getEdges().get(i);
            String path = "edges[" + i + "]";
            if (edge == null || edge.getId() == null || !edge.getId().matches("[A-Za-z0-9_-]{1,128}")
                    || !edgeIds.add(edge.getId())) {
                issues.add(DagIssue.of("DAG_EDGE_ID_INVALID", null, path + ".id", "连线 id 不能为空、重复或包含非法字符"));
                continue;
            }
            String from = edge.getSourceNodeId();
            String to = edge.getTargetNodeId();
            if (from == null || to == null || !graph.nodes.containsKey(from) || !graph.nodes.containsKey(to)) {
                graph.edgeIssue(issues, "DAG_EDGE_REFERENCE_INVALID", edge, path, "连线引用了不存在的节点");
            } else if (from.equals(to)) {
                graph.edgeIssue(issues, "DAG_CYCLE", edge, path, "节点不能连接自身");
            } else if (!pairs.add(java.util.Arrays.asList(from, to))) {
                graph.edgeIssue(issues, "DAG_EDGE_DUPLICATED", edge, path, "同一对节点不能重复连线");
            } else if (edge.getInputOrder() != null && edge.getInputOrder() < 0) {
                graph.edgeIssue(issues, "DAG_INPUT_ORDER_INVALID", edge, path + ".inputOrder", "输入顺序不能为负数");
            } else {
                graph.incoming.get(to).add(edge);
                graph.outgoing.get(from).add(to);
            }
        }
        // 标识或引用错误时停止图运算，避免把不完整邻接表继续用于排序和环检测。
        if (!issues.isEmpty()) {
            return graph;
        }
        boolean hasSource = false;
        boolean hasSink = false;
        for (String id : graph.nodes.keySet()) {
            PluginType type = graph.types.get(id);
            List<SeaTunnelDagRequest.Edge> inputs = graph.incoming.get(id);
            boolean bad = type == PluginType.SOURCE ? !inputs.isEmpty() || graph.outgoing.get(id).isEmpty()
                    : type == PluginType.SINK ? inputs.isEmpty() || !graph.outgoing.get(id).isEmpty()
                    : inputs.isEmpty() || graph.outgoing.get(id).isEmpty();
            if (bad) {
                issues.add(DagIssue.of("DAG_NODE_DIRECTION_INVALID", id, graph.paths.get(id),
                        "Source 只能有输出，Sink 只能有输入，Transform 必须有输入和输出"));
            }
            hasSource |= type == PluginType.SOURCE;
            hasSink |= type == PluginType.SINK;
            Set<Integer> positions = new HashSet<>();
            boolean ordered = inputs.stream().anyMatch(edge -> edge.getInputOrder() != null);
            // 同一目标节点不能混用显式顺序和默认顺序，否则输入列表的含义不明确。
            if (ordered && inputs.stream().anyMatch(edge -> edge.getInputOrder() == null || !positions.add(edge.getInputOrder()))) {
                issues.add(DagIssue.of("DAG_INPUT_ORDER_INVALID", id, graph.paths.get(id), "同一节点的输入顺序须全部填写且不重复"));
            }
            inputs.sort(Comparator.comparing((SeaTunnelDagRequest.Edge e) -> e.getInputOrder() == null ? 0 : e.getInputOrder())
                    .thenComparing(SeaTunnelDagRequest.Edge::getSourceNodeId));
            Collections.sort(graph.outgoing.get(id));
        }
        if (!hasSource || !hasSink) {
            issues.add(DagIssue.of("DAG_ENDPOINT_REQUIRED", null, "nodes", "至少需要一个 Source 和一个 Sink"));
        }
        // 无环且每类节点满足度约束时，各节点均位于某条 Source 到 Sink 的路径上。
        graph.sort(issues);
        if (issues.isEmpty()) {
            graph.checkConnected(issues);
        }
        return graph;
    }

    /** 使用 Kahn 算法排序；有多个可处理节点时按标识选取，消除声明顺序的影响。 */
    private void sort(List<DagIssue> issues) {
        Map<String, Integer> degree = new TreeMap<>();
        PriorityQueue<String> ready = new PriorityQueue<>();
        for (String id : nodes.keySet()) {
            degree.put(id, incoming.get(id).size());
            if (incoming.get(id).isEmpty()) {
                ready.add(id);
            }
        }
        while (!ready.isEmpty()) {
            String id = ready.remove();
            order.add(id);
            for (String target : outgoing.get(id)) {
                int remaining = degree.compute(target, (key, value) -> value - 1);
                if (remaining == 0) {
                    ready.add(target);
                }
            }
        }
        if (order.size() != nodes.size()) {
            // 残留节点包含环及环的下游。沿残留入边回溯，重复节点之间才是实际环路。
            String current = degree.entrySet().stream().filter(e -> e.getValue() > 0).findFirst().get().getKey();
            Map<String, Integer> seen = new LinkedHashMap<>();
            List<String> walk = new ArrayList<>();
            while (!seen.containsKey(current)) {
                seen.put(current, walk.size());
                walk.add(current);
                current = incoming.get(current).stream().map(SeaTunnelDagRequest.Edge::getSourceNodeId)
                        .filter(id -> degree.get(id) > 0).findFirst().get();
            }
            List<String> cycle = new ArrayList<>(walk.subList(seen.get(current), walk.size()));
            // 回溯方向与数据流方向相反，反转后再按原始方向收集连线标识。
            Collections.reverse(cycle);
            cycle.add(cycle.get(0));
            List<String> edges = new ArrayList<>();
            for (int i = 1; i < cycle.size(); i++) {
                String from = cycle.get(i - 1);
                incoming.get(cycle.get(i)).stream().filter(e -> from.equals(e.getSourceNodeId()))
                        .forEach(e -> edges.add(e.getId()));
            }
            issues.add(new DagIssue("DAG_CYCLE", cycle.get(0), edges, "edges", "存在环路：" + String.join(" → ", cycle)));
        }
    }

    /** 忽略边方向检查弱连通性；多条完整独立管道是合法配置，因此仅返回警告。 */
    private void checkConnected(List<DagIssue> issues) {
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(nodes.keySet().iterator().next());
        while (!queue.isEmpty()) {
            String id = queue.remove();
            if (visited.add(id)) {
                queue.addAll(outgoing.get(id));
                incoming.get(id).forEach(edge -> queue.add(edge.getSourceNodeId()));
            }
        }
        if (visited.size() != nodes.size()) {
            issues.add(DagIssue.warning("DAG_MULTIPLE_PIPELINES", null, "nodes", "当前配置包含多条独立的数据管道，将由同一个 SeaTunnel Job 管理"));
        }
    }

    private void edgeIssue(List<DagIssue> issues, String code, SeaTunnelDagRequest.Edge edge, String path, String message) {
        issues.add(new DagIssue(code, edge.getTargetNodeId(), Collections.singletonList(edge.getId()), path, message));
    }
}
