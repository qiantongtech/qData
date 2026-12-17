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
import org.apache.seatunnel.api.table.catalog.SeaTunnelDataTypeConvertorUtil;
import org.apache.seatunnel.api.table.type.SeaTunnelDataType;
import org.apache.seatunnel.api.table.type.SeaTunnelRowType;
import org.apache.seatunnel.shade.com.typesafe.config.Config;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigFactory;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigRenderOptions;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigUtil;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigValueFactory;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.extension.OfficialConditionExtensions;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.EndpointContext;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.EndpointStrategies;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.PluginOptions;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.BusinessMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.exception.SeatunnelException;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.JobConfigPlaceholderUtils;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.SeaTunnelConfigUtil;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.CapabilityChecker;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.ConfRuleValidator;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.JobGraphChecker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * 将数据处理图编译为 SeaTunnel HOCON 配置。
 *
 * <p>依次完成图结构检查、节点参数组装、输入类型检查、数据集引用生成和渲染结果复核。
 * 连接参数由调用方直接提供或通过回调解析，图索引和校验结果在单次调用中维护。
 */
public final class SeaTunnelDagCompiler {
    private static final ConfigRenderOptions RENDER = ConfigRenderOptions.defaults()
            .setJson(false).setComments(false).setOriginComments(false);
    /** 由图结构统一管理的插件标识和引用参数，禁止通过节点参数覆盖。 */
    private static final List<String> WIRING_KEYS = Arrays.asList(
            "plugin_name", "plugin_input", "plugin_output", "source_table_name", "result_table_name");
    private final PluginCatalog catalog;
    private final ConfRuleValidator validator = new ConfRuleValidator(new OfficialConditionExtensions());

    /** 使用内置的官方插件规则目录。 */
    public SeaTunnelDagCompiler() {
        this(PluginCatalog.official());
    }

    /** 使用指定的插件规则目录。 */
    public SeaTunnelDagCompiler(PluginCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog 不能为空");
    }

    /** 查询指定模式下的插件及数据流输入、输出条件。 */
    public Map<String, Object> supportedTypes(ExecutionMode mode) {
        return DagCapabilities.describe(catalog, Objects.requireNonNull(mode, "mode 不能为空"));
    }

    /**
     * 使用节点 datasourceConfig 中的连接参数编译配置。
     * 请求含 datasourceId 时应调用带连接解析回调的重载。
     */
    public DagCompileResult compile(SeaTunnelDagRequest request, ExecutionMode mode) {
        return compile(request, mode, (node, plugin) -> {
            if (node.getDatasourceId() != null) {
                throw new IllegalArgumentException("datasourceId 需要业务层解析，独立编译请填写 datasourceConfig");
            }
            return node.getDatasourceConfig();
        });
    }

    /**
     * 编译指定模式的数据处理图，按节点收集可定位的错误和警告。
     *
     * @param request 节点、连线、环境参数及占位符取值
     * @param mode 调用入口确定的运行模式，请求中的 executionMode 必须与其一致
     * @param resolver 端点连接参数解析函数，仅对 Source／Sink 调用
     * @return 编译结果；存在 ERROR 时 conf 为 null，WARNING 不阻止生成
     */
    public DagCompileResult compile(SeaTunnelDagRequest request, ExecutionMode mode,
                                   BiFunction<SeaTunnelDagRequest.Node, PluginDefinition, Map<String, Object>> resolver) {
        Objects.requireNonNull(mode, "mode 不能为空");
        Objects.requireNonNull(resolver, "resolver 不能为空");
        DagCompileResult result = new DagCompileResult();
        result.setExecutionMode(mode.name());
        // 先检查图结构；无效的节点引用不应触发数据源查询或插件参数处理。
        DagGraph graph = DagGraph.inspect(request, result.getIssues());
        if (hasErrors(result)) {
            return result;
        }
        result.getTopologicalOrder().addAll(graph.order);
        for (String id : graph.order) {
            if (graph.outputs.containsKey(id)) {
                result.getNodeOutputMapping().put(id, graph.outputs.get(id));
            }
        }
        if (request.getExecutionMode() != null && !mode.name().equalsIgnoreCase(request.getExecutionMode())) {
            result.getIssues().add(DagIssue.of("DAG_MODE_MISMATCH", null, "executionMode", "当前入口固定使用 " + mode));
            return result;
        }
        Map<String, String> placeholders = request.getPlaceholderValues() == null
                ? Collections.emptyMap() : new LinkedHashMap<>(request.getPlaceholderValues());
        Map<String, Object> env;
        try {
            JobConfigPlaceholderUtils.checkValues(placeholders);
            env = copy(request.getEnv());
            // 点分隔键和嵌套对象均可能表达 job.mode，需要同时检查以保证模式来源唯一。
            if (env.containsKey("job.mode") || env.get("job") instanceof Map
                    && ((Map<?, ?>) env.get("job")).containsKey("mode")) {
                throw new IllegalArgumentException("env 中不能填写 job.mode，执行模式由 DAG 入口决定");
            }
            env.put("job.mode", mode.name());
            env = replace(env, placeholders);
            if (env.containsKey("shade.identifier") && !"none".equals(env.get("shade.identifier"))) {
                throw new IllegalArgumentException("DAG 编译器尚未配置连接参数加密器，不能启用 shade.identifier");
            }
            validator.validateEnv(env);
        } catch (IllegalArgumentException | IllegalStateException e) {
            result.getIssues().add(DagIssue.of("DAG_ENV_INVALID", null, "env", e.getMessage()));
            return result;
        }
        Map<String, Map<String, Object>> bodies = new LinkedHashMap<>();
        // 类型或表数量无法从显式配置确定时保留 null，汇聚检查据此返回未验证警告。
        Map<String, SeaTunnelRowType> schemas = new HashMap<>();
        Map<String, Integer> tableCounts = new HashMap<>();
        Map<String, PluginDefinition> definitions = new HashMap<>();
        for (String id : graph.order) {
            SeaTunnelDagRequest.Node node = graph.nodes.get(id);
            PluginType type = graph.types.get(id);
            String path = graph.paths.get(id);
            String code = "DAG_PLUGIN_CONFIG_INVALID";
            try {
                PluginDefinition plugin = catalog.require(type, node.getConnectorType());
                definitions.put(id, plugin);
                List<SeaTunnelDagRequest.Edge> inputs = graph.incoming.get(id);
                if (inputs.size() > DagCapabilities.maxInputs(plugin)) {
                    code = "DAG_INPUT_CARDINALITY_UNSUPPORTED";
                    throw new IllegalArgumentException(plugin + " 不支持当前的 " + inputs.size() + " 个上游输入");
                }
                Map<String, Object> body = PluginOptions.normalize(plugin, node.getConfig(), "config");
                rejectWiring(body);
                if (type != PluginType.TRANSFORM) {
                    Map<String, Object> connection = PluginOptions.normalize(plugin, resolver.apply(node, plugin), "datasourceConfig");
                    rejectWiring(connection);
                    body = EndpointStrategies.of(plugin, type).build(EndpointContext.builder()
                            .plugin(plugin).pluginType(type).businessMode(BusinessMode.DATA_INTEGRATION)
                            .executionMode(mode).sceneMode(node.getSceneMode() == null ? SceneMode.SINGLE_TABLE : node.getSceneMode())
                            .config(copy(body)).connection(copy(connection))
                            .dataSourceOption(node.getDataSourceOption()).selectTableFields(node.getSelectTableFields()).build());
                    if (type == PluginType.SOURCE && node.getSceneMode() == SceneMode.SPLIT_TABLE) {
                        PluginOptions.putGenerated(plugin, body, "dag-parsing.mode", "SHARDING");
                    }
                }
                // 模式条件可能包含占位符，必须使用替换后的最终参数判断有界性。
                body = replace(body, placeholders);
                // CDC 使用显式 schema 时补齐表标识，避免变更行因表标识不一致被静默丢弃。
                DagCdcSchemaTable.apply(plugin, type, body);
                if (type == PluginType.SOURCE) {
                    // BATCH 拒绝无界来源；STREAMING 允许有界来源，但需提示其读完会结束。
                    if (mode == ExecutionMode.BATCH) {
                        CapabilityChecker.checkSourceMode(plugin, mode, body);
                    } else {
                        try {
                            CapabilityChecker.checkSourceMode(plugin, mode, body);
                        } catch (IllegalArgumentException bounded) {
                            result.getIssues().add(DagIssue.warning("DAG_BOUNDED_SOURCE_IN_STREAMING", id, path,
                                    "该来源在当前参数下不是持续增量来源；官方允许在 STREAMING 中使用，但读取完成后会结束"));
                        }
                    }
                    schemas.put(id, explicitSchema(body));
                    tableCounts.put(id, explicitTableCount(body));
                } else {
                    boolean missingUpstream = inputs.stream().anyMatch(edge -> !bodies.containsKey(edge.getSourceNodeId()));
                    if (missingUpstream) {
                        continue; // 已定位的上游错误不产生重复的下游误报。
                    }
                    if (inputs.size() > 1) {
                        // 对齐引擎 parseSink：多上游汇聚不能同时混入多表数据集。
                        if (type == PluginType.SINK && inputs.stream().anyMatch(edge -> {
                            Integer count = tableCounts.get(edge.getSourceNodeId());
                            return count != null && count > 1;
                        })) {
                            code = "DAG_SINK_MULTITABLE_UNION_UNSUPPORTED";
                            throw new IllegalArgumentException("官方 Sink 不支持同时接收多表数据集与其他上游；请先逐表筛选或使用独立 Sink");
                        }
                        SeaTunnelRowType schema = null;
                        boolean unknown = false;
                        code = "DAG_SCHEMA_INCOMPATIBLE";
                        // 引擎按各上游首表的 RowType 判断同结构，不比较主键或列可空性。
                        for (SeaTunnelDagRequest.Edge edge : inputs) {
                            SeaTunnelRowType current = schemas.get(edge.getSourceNodeId());
                            if (current == null) {
                                unknown = true;
                            } else if (schema != null && !schema.equals(current)) {
                                throw new IllegalArgumentException("Transform/Sink 的多个上游必须具有相同的 SeaTunnelRowType（字段名、顺序和类型）");
                            } else {
                                schema = current;
                            }
                        }
                        if (unknown || type == PluginType.SINK && inputs.stream().anyMatch(edge -> tableCounts.get(edge.getSourceNodeId()) == null)) {
                            result.getIssues().add(DagIssue.warning("DAG_INPUT_STRUCTURE_UNVERIFIED", id, path,
                                    "静态编译无法确认全部上游的表结构/表数量；引擎准备阶段仍需检查同结构约束及多表限制"));
                        }
                    }
                    // 保持字段结构的转换可以传播已知类型。TableFilter 可能选择非首表，保持类型未知。
                    if (type == PluginType.TRANSFORM && Arrays.asList("TableMerge", "TableRename", "FilterRowKind")
                            .contains(plugin.getName())) {
                        boolean unknown = inputs.stream().anyMatch(edge -> schemas.get(edge.getSourceNodeId()) == null);
                        schemas.put(id, unknown ? null : schemas.get(inputs.get(0).getSourceNodeId()));
                        if ("TableMerge".equals(plugin.getName()) && !body.containsKey("table_transform")
                                && (!body.containsKey("table_match_regex") || ".*".equals(body.get("table_match_regex")))) {
                            tableCounts.put(id, 1);
                        } else if (inputs.size() == 1) {
                            tableCounts.put(id, tableCounts.get(inputs.get(0).getSourceNodeId()));
                        }
                    }
                    code = "DAG_SQL_INVALID";
                    // Calcite 以第一个 plugin_input 注册表名；Sql 引擎不限制 FROM 表名。
                    DagSqlValidator.check(plugin.getName(), body, graph.outputs.get(inputs.get(0).getSourceNodeId()));
                    List<String> references = new ArrayList<>();
                    inputs.forEach(edge -> references.add(graph.outputs.get(edge.getSourceNodeId())));
                    body.put("plugin_input", references.size() == 1 ? references.get(0) : references);
                }
                if (type != PluginType.SINK) {
                    body.put("plugin_output", graph.outputs.get(id));
                }
                code = "DAG_PLUGIN_CONFIG_INVALID";
                validator.validatePlugin(plugin, body);
                bodies.put(id, body);
            } catch (IllegalArgumentException | IllegalStateException | SeatunnelException e) {
                List<String> edges = new ArrayList<>();
                graph.incoming.get(id).forEach(edge -> edges.add(edge.getId()));
                result.getIssues().add(new DagIssue(code, id, edges, path, e.getMessage()));
            }
        }
        if (hasErrors(result)) {
            return result;
        }
        try {
            Map<PluginType, List<String>> sections = new EnumMap<>(PluginType.class);
            for (PluginType type : Arrays.asList(PluginType.SOURCE, PluginType.TRANSFORM, PluginType.SINK)) {
                sections.put(type, new ArrayList<>());
            }
            graph.order.forEach(id -> sections.get(graph.types.get(id)).add(id));
            Map<PluginType, List<String>> blocks = new EnumMap<>(PluginType.class);
            for (Map.Entry<PluginType, List<String>> section : sections.entrySet()) {
                List<String> rendered = new ArrayList<>();
                for (String id : section.getValue()) {
                    // 每个插件实例分别渲染，保留同名插件的重复块及拓扑先后关系。
                    rendered.add(ConfigFactory.empty()
                            .withValue(ConfigUtil.joinPath(definitions.get(id).getName()), ConfigValueFactory.fromMap(bodies.get(id)))
                            .root().render(RENDER));
                }
                blocks.put(section.getKey(), rendered);
            }
            String conf = SeaTunnelConfigUtil.generateConfig(ConfigValueFactory.fromMap(env).render(RENDER)
                            .replaceFirst("^\\{", "").replaceFirst("\\}\\s*$", ""),
                    String.join("", blocks.get(PluginType.SOURCE)), String.join("", blocks.get(PluginType.TRANSFORM)),
                    String.join("", blocks.get(PluginType.SINK)));
            validateRendered(conf, mode, sections, definitions, bodies);
            result.setConf(conf);
            result.setValid(true);
        } catch (IllegalArgumentException | IllegalStateException | SeatunnelException e) {
            result.getIssues().add(DagIssue.of("DAG_RENDERED_CONF_INVALID", null, null, e.getMessage()));
        }
        return result;
    }

    /** 执行完整静态编译检查，并移除结果中可能包含连接凭据的 conf。 */
    public DagCompileResult validate(SeaTunnelDagRequest request, ExecutionMode mode,
                                    BiFunction<SeaTunnelDagRequest.Node, PluginDefinition, Map<String, Object>> resolver) {
        DagCompileResult result = compile(request, mode, resolver);
        result.setConf(null);
        return result;
    }

    /**
     * 用官方解析器重读 HOCON，复核环境、插件参数和数据集引用。
     *
     * <p>同时核对实例数和顺序，防止重复插件块被覆盖或输入、输出引用在渲染中发生变化。
     */
    private void validateRendered(String conf, ExecutionMode mode, Map<PluginType, List<String>> sections,
                                  Map<String, PluginDefinition> definitions, Map<String, Map<String, Object>> bodies) {
        Config parsed = ConfigFactory.parseString(conf);
        Map<String, Object> env = parsed.getConfig("env").root().unwrapped();
        validator.validateEnv(env);
        if (!mode.name().equals(env.get("job.mode"))) {
            throw new IllegalStateException("渲染后的 job.mode 与入口模式不一致");
        }
        Map<PluginType, List<JobGraphChecker.Node>> nodes = new EnumMap<>(PluginType.class);
        for (PluginType type : Arrays.asList(PluginType.SOURCE, PluginType.TRANSFORM, PluginType.SINK)) {
            List<JobGraphChecker.Node> section = new ArrayList<>();
            nodes.put(type, section);
            List<String> expected = sections.get(type);
            List<? extends Config> actual = parsed.getConfigList(type.getType());
            if (actual.size() != expected.size()) {
                throw new IllegalStateException("渲染后插件实例数发生变化");
            }
            for (int i = 0; i < actual.size(); i++) {
                Map<String, Object> body = new LinkedHashMap<>(actual.get(i).root().unwrapped());
                String id = expected.get(i);
                if (!definitions.get(id).getName().equals(body.remove("plugin_name"))) {
                    throw new IllegalStateException("渲染后插件名称或顺序发生变化");
                }
                validator.validatePlugin(definitions.get(id), body);
                for (String key : Arrays.asList("plugin_input", "plugin_output")) {
                    if (!Objects.equals(bodies.get(id).get(key), body.get(key))) {
                        throw new IllegalStateException("渲染后的节点引用发生变化：" + id);
                    }
                }
                Object input = body.get("plugin_input");
                List<String> inputs = new ArrayList<>();
                if (input instanceof List) {
                    ((List<?>) input).forEach(value -> inputs.add(value.toString()));
                } else if (input != null) {
                    inputs.add(input.toString());
                }
                section.add(new JobGraphChecker.Node(definitions.get(id).getName(),
                        body.get("plugin_output") == null ? null : body.get("plugin_output").toString(), inputs));
            }
        }
        JobGraphChecker.check(nodes.get(PluginType.SOURCE), nodes.get(PluginType.TRANSFORM), nodes.get(PluginType.SINK));
    }

    /** 拒绝节点参数中的插件标识及上下游引用，保持连线为引用关系的唯一来源。 */
    private static void rejectWiring(Map<String, Object> body) {
        for (String key : WIRING_KEYS) {
            if (body.containsKey(key)) {
                throw new IllegalArgumentException(key + " 由 DAG 连线自动生成，不能在 config/datasourceConfig 中填写");
            }
        }
    }

    /**
     * 从显式 schema.columns 或 tables_configs 首表推导 RowType。
     *
     * <p>使用官方转换器归一化类型别名；缺少列定义或类型无法转换时返回 null，
     * 由汇聚检查报告静态信息不足，不能将其解释为空结构或兼容结构。
     */
    @SuppressWarnings("unchecked")
    private static SeaTunnelRowType explicitSchema(Map<String, Object> body) {
        Object schema = body.get("schema");
        Object tables = body.get("tables_configs");
        if (tables instanceof List) {
            List<?> entries = (List<?>) tables;
            if (entries.isEmpty() || !(entries.get(0) instanceof Map)) {
                return null;
            }
            schema = ((Map<?, ?>) entries.get(0)).get("schema");
        }
        if (!(schema instanceof Map) || !(((Map<?, ?>) schema).get("columns") instanceof List)
                || ((List<?>) ((Map<?, ?>) schema).get("columns")).isEmpty()) {
            return null;
        }
        List<?> columns = (List<?>) ((Map<?, ?>) schema).get("columns");
        String[] names = new String[columns.size()];
        SeaTunnelDataType<?>[] types = new SeaTunnelDataType<?>[columns.size()];
        try {
            for (int i = 0; i < columns.size(); i++) {
                if (!(columns.get(i) instanceof Map)) {
                    return null;
                }
                Map<?, ?> column = (Map<?, ?>) columns.get(i);
                if (!(column.get("name") instanceof String) || !(column.get("type") instanceof String)) {
                    return null;
                }
                names[i] = (String) column.get("name");
                types[i] = SeaTunnelDataTypeConvertorUtil.deserializeSeaTunnelDataType(names[i], (String) column.get("type"));
            }
            return new SeaTunnelRowType(names, types);
        } catch (RuntimeException unknownType) {
            return null;
        }
    }

    /** 从显式表列表或单表读取配置估计表数量；正则匹配等动态来源返回 null。 */
    private static Integer explicitTableCount(Map<String, Object> body) {
        for (String key : Arrays.asList("tables_configs", "table_list", "tables")) {
            if (body.get(key) instanceof List) {
                return ((List<?>) body.get(key)).size();
            }
        }
        if (body.containsKey("table-pattern") || Boolean.TRUE.equals(body.get("use_regex"))) {
            return null;
        }
        if (body.get("table-names") instanceof List) {
            return ((List<?>) body.get("table-names")).size();
        }
        return body.get("schema") instanceof Map || body.containsKey("query") || body.containsKey("table_path") ? 1 : null;
    }

    /** WARNING 保留在结果中，只有 ERROR 阻止后续编译阶段。 */
    private static boolean hasErrors(DagCompileResult result) {
        return result.getIssues().stream().anyMatch(issue -> "ERROR".equals(issue.getSeverity()));
    }

    /** 深拷贝嵌套参数，使端点策略可以组装配置而不改写调用方的数据。 */
    @SuppressWarnings("unchecked")
    private static LinkedHashMap<String, Object> copy(Map<String, Object> map) {
        return map == null ? new LinkedHashMap<>() : (LinkedHashMap<String, Object>) PluginOptions.copy(map);
    }

    /** 替换平台占位符，并按替换器规则保留官方运行期占位符。 */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> replace(Map<String, Object> map, Map<String, String> placeholders) {
        return (Map<String, Object>) JobConfigPlaceholderUtils.replace(map, placeholders);
    }
}
