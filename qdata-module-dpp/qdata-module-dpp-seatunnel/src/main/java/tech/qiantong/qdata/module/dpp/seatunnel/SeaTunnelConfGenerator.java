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

package tech.qiantong.qdata.module.dpp.seatunnel;

import org.apache.seatunnel.shade.com.typesafe.config.Config;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigFactory;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigRenderOptions;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigUtil;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigValueFactory;

import org.apache.seatunnel.common.constants.PluginType;

import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.OptionRuleCodec;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.extension.OfficialConditionExtensions;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.EndpointContext;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.EndpointStrategies;
import tech.qiantong.qdata.module.dpp.seatunnel.endpoint.PluginOptions;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.BusinessMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.exception.SeatunnelErrorEnum;
import tech.qiantong.qdata.module.dpp.seatunnel.exception.SeatunnelException;
import tech.qiantong.qdata.module.dpp.seatunnel.form.ExecutionModeResolver;
import tech.qiantong.qdata.module.dpp.seatunnel.model.ConfGenerateRequest;
import tech.qiantong.qdata.module.dpp.seatunnel.model.JobLine;
import tech.qiantong.qdata.module.dpp.seatunnel.model.JobTask;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.JobConfigPlaceholderUtils;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.SeaTunnelConfigUtil;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.CapabilityChecker;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.ConfRuleValidator;
import tech.qiantong.qdata.module.dpp.seatunnel.validation.JobGraphChecker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * SeaTunnel 3.0.0 配置统一生成器。
 *
 * <p>离线数据集成、实时数据集成和整库同步（BATCH、STREAMING）都通过 {@link ConfGenerateRequest}
 * 进入这里，生成流程完全相同：
 * <ol>
 *   <li>执行模式写入官方 env["job.mode"]；</li>
 *   <li>按官方插件目录解析每个任务的插件，检查参数键为 3.0.0 正式参数名；</li>
 *   <li>输入输出按插件策略生成库表参数，转换直接使用官方参数；</li>
 *   <li>按任务引用生成唯一的 plugin_output / plugin_input，同名插件的多个实例互不覆盖；</li>
 *   <li>替换平台占位符后由官方 HOCON 渲染器输出四段配置；</li>
 *   <li>用官方解析器重新读取最终文本，按官方静态校验步骤校验 env、拓扑和每个插件，
 *       并按官方能力校验 Source 运行模式和整库同步的多表能力。</li>
 * </ol>
 * 生成器只依赖请求内容，不查询数据库、不提交作业。
 */
@Slf4j
public final class SeaTunnelConfGenerator {

    /**
     * 官方 Source 公共参数：分表场景使用 SHARDING 解析模式。
     */
    private static final String DAG_PARSING_MODE = "dag-parsing.mode";

    /**
     * 环境中的加密类型配置键（官方 ConfigShadeUtils）。
     */
    private static final String ENCRYPTION_IDENTIFIER_KEY = "shade.identifier";

    /**
     * 表示不启用连接参数加密的标识。
     */
    private static final String ENCRYPTION_TYPE_NONE = "none";

    /**
     * 表引用名前缀，沿用原平台的 "Table" + 任务标识规则。
     */
    private static final String TABLE_PREFIX = "Table";

    private static final ConfigRenderOptions RENDER =
            ConfigRenderOptions.defaults().setJson(false).setComments(false).setOriginComments(false);

    /**
     * 官方插件目录。
     */
    private final PluginCatalog catalog;

    /**
     * 官方扩展条件的等价实现。
     */
    private final OptionRuleCodec.ExtensionRegistry extensions;

    /**
     * 官方规则校验。
     */
    private final ConfRuleValidator validator;

    /**
     * 由调用方传入的连接参数加密函数。
     */
    private final BiFunction<String, String, String> optionEncryptor;

    /**
     * 使用内置的 SeaTunnel 3.0.0 插件目录创建生成器；启用参数加密时需使用可传入加密函数的构造器。
     */
    public SeaTunnelConfGenerator() {
        this(PluginCatalog.official(), (type, value) -> {
            throw new IllegalArgumentException("配置中使用了加密类型 " + type + "，请提供对应的 SeaTunnel 参数加密器");
        });
    }

    /**
     * 创建生成器，注入插件目录和连接参数加密函数。
     */
    public SeaTunnelConfGenerator(PluginCatalog catalog, BiFunction<String, String, String> optionEncryptor) {
        this.catalog = Objects.requireNonNull(catalog, "catalog 不能为空");
        this.optionEncryptor = Objects.requireNonNull(optionEncryptor, "optionEncryptor 不能为空");
        this.extensions = new OfficialConditionExtensions();
        this.validator = new ConfRuleValidator(extensions);
    }

    /**
     * 返回生成器使用的官方插件目录。
     */
    public PluginCatalog getCatalog() {
        return catalog;
    }

    /**
     * 生成完整配置文本。
     */
    public String generateJobConfig(ConfGenerateRequest request) {
        Objects.requireNonNull(request, "request 不能为空");
        BusinessMode businessMode = Objects.requireNonNull(request.getBusinessMode(), "businessMode 不能为空");
        ExecutionMode executionMode = Objects.requireNonNull(request.getExecutionMode(), "executionMode 不能为空");
        SceneMode sceneMode = request.getSceneMode() == null
                ? (businessMode == BusinessMode.DATA_REPLICA ? SceneMode.MULTIPLE_TABLE : SceneMode.SINGLE_TABLE)
                : request.getSceneMode();
        Map<String, String> placeholders = nullToEmpty(request.getPlaceholderValues());
        JobConfigPlaceholderUtils.checkValues(placeholders);

        Map<String, JobTask> tasks = new LinkedHashMap<>();
        for (JobTask task : request.getTasks()) {
            if (tasks.put(Objects.requireNonNull(task.getPluginId(), "pluginId 不能为空"), task) != null) {
                throw new IllegalArgumentException("任务标识重复：" + task.getPluginId());
            }
        }
        Map<String, List<String>> upstream = new HashMap<>();
        Map<String, List<String>> downstream = new HashMap<>();
        for (JobLine line : request.getLines()) {
            requireTask(tasks, line.getInputPluginId());
            requireTask(tasks, line.getTargetPluginId());
            upstream.computeIfAbsent(line.getTargetPluginId(), k -> new ArrayList<>()).add(line.getInputPluginId());
            downstream.computeIfAbsent(line.getInputPluginId(), k -> new ArrayList<>()).add(line.getTargetPluginId());
        }

        List<String> sources = new ArrayList<>();
        List<String> transforms = new ArrayList<>();
        List<String> sinks = new ArrayList<>();
        for (JobTask task : tasks.values()) {
            PluginType pluginType = pluginType(task);
            PluginDefinition plugin = catalog.require(pluginType, task.getConnectorType());
            String id = task.getPluginId();
            if (!upstream.containsKey(id) && !downstream.containsKey(id)) {
                throw new IllegalArgumentException("任务 " + id + " 没有与其他任务连接，不能生成到配置中");
            }
            try {
                Map<String, Object> body;
                switch (pluginType) {
                    case SOURCE:
                        body = buildEndpoint(request, task, plugin, pluginType, businessMode, executionMode, sceneMode);
                        if (sceneMode == SceneMode.SPLIT_TABLE) {
                            PluginOptions.putGenerated(plugin, body, DAG_PARSING_MODE, "SHARDING");
                        }
                        CapabilityChecker.checkSourceMode(plugin, executionMode, body);
                        if (businessMode == BusinessMode.DATA_REPLICA) {
                            CapabilityChecker.checkMultiTableSource(plugin);
                        }
                        break;
                    case SINK:
                        body = buildEndpoint(request, task, plugin, pluginType, businessMode, executionMode, sceneMode);
                        break;
                    default:
                        body = PluginOptions.normalize(plugin, task.getConfig(), "config");
                        break;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> replaced = (Map<String, Object>) JobConfigPlaceholderUtils.replace(body, placeholders);
                Map<String, Object> referenced = withReferences(id, replaced, upstream, downstream, pluginType);
                String block = renderBlock(plugin.getName(), referenced);
                (pluginType == PluginType.SOURCE ? sources : pluginType == PluginType.SINK ? sinks : transforms).add(block);
            } catch (SeatunnelException | IllegalArgumentException | IllegalStateException e) {
                throw new SeatunnelException(SeatunnelErrorEnum.ERROR_CONFIG,
                        String.format("任务 %s（%s %s）：%s", id, pluginType.getType(), plugin.getName(), e.getMessage()));
            }
        }

        String env = renderEnv(request, executionMode, placeholders);
        String conf = SeaTunnelConfigUtil.generateConfig(env, String.join("", sources), String.join("", transforms),
                String.join("", sinks));
        validateRendered(conf, executionMode);
        return conf;
    }

    /**
     * 生成输入或输出插件参数。
     */
    private Map<String, Object> buildEndpoint(ConfGenerateRequest request, JobTask task, PluginDefinition plugin,
                                              PluginType pluginType, BusinessMode businessMode,
                                              ExecutionMode executionMode, SceneMode sceneMode) {
        Map<String, Object> rawConnection = encrypt(request, nullToEmpty(task.getConnection()));
        EndpointContext context = EndpointContext.builder()
                .plugin(plugin)
                .pluginType(pluginType)
                .businessMode(businessMode)
                .executionMode(executionMode)
                .sceneMode(sceneMode)
                .config(PluginOptions.normalize(plugin, task.getConfig(), "config"))
                .connection(PluginOptions.normalize(plugin, rawConnection, "datasourceConfig"))
                .dataSourceOption(task.getDataSourceOption())
                .selectTableFields(task.getSelectTableFields())
                .build();
        return EndpointStrategies.of(plugin, pluginType).build(context);
    }

    /**
     * 按任务引用写入 plugin_output / plugin_input，置于参数最前。
     */
    private Map<String, Object> withReferences(String id, Map<String, Object> body, Map<String, List<String>> upstream,
                                               Map<String, List<String>> downstream, PluginType pluginType) {
        for (String key : new String[]{"plugin_input", "plugin_output", "source_table_name", "result_table_name"}) {
            if (body.containsKey(key)) {
                throw new IllegalArgumentException(key + " 由生成器按转换顺序自动生成，不能在表单中填写");
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        List<String> inputs = upstream.get(id);
        if (pluginType != PluginType.SOURCE) {
            if (inputs == null || inputs.size() != 1) {
                throw new IllegalArgumentException(pluginType.getType() + " 必须有且只有一个上游");
            }
            result.put("plugin_input", TABLE_PREFIX + inputs.get(0));
        }
        if (pluginType != PluginType.SINK) {
            if (!downstream.containsKey(id)) {
                throw new IllegalArgumentException(pluginType.getType() + " 没有下游");
            }
            result.put("plugin_output", TABLE_PREFIX + id);
        }
        result.putAll(body);
        return result;
    }

    /**
     * 渲染 env：job.mode 固定为归一化后的执行模式，其余参数原样保留。
     */
    private String renderEnv(ConfGenerateRequest request, ExecutionMode executionMode, Map<String, String> placeholders) {
        Map<String, Object> source = request.getEnv() == null ? Collections.emptyMap() : request.getEnv();
        if (source.containsKey(ExecutionModeResolver.JOB_MODE)) {
            throw new SeatunnelException(SeatunnelErrorEnum.ERROR_CONFIG,
                    "env 中不能填写 job.mode，运行模式只由 executionMode 生成");
        }
        Map<String, Object> env = new LinkedHashMap<>();
        env.put(ExecutionModeResolver.JOB_MODE, executionMode.name());
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            env.put(entry.getKey(), PluginOptions.copy(entry.getValue()));
        }
        if (!ENCRYPTION_TYPE_NONE.equals(request.getEncryptionType())) {
            env.put(ENCRYPTION_IDENTIFIER_KEY, request.getEncryptionType());
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> replaced = (Map<String, Object>) JobConfigPlaceholderUtils.replace(env, placeholders);
        return ConfigValueFactory.fromMap(replaced).render(RENDER);
    }

    /**
     * 渲染单个插件块。
     */
    private String renderBlock(String pluginName, Map<String, Object> body) {
        return ConfigFactory.empty()
                .withValue(ConfigUtil.joinPath(pluginName), ConfigValueFactory.fromMap(body))
                .root()
                .render(RENDER);
    }

    /**
     * 用官方解析器读取最终文本，按官方静态校验步骤校验。
     */
    private void validateRendered(String conf, ExecutionMode executionMode) {
        Config config;
        try {
            config = ConfigFactory.parseString(conf);
        } catch (RuntimeException e) {
            throw new SeatunnelException(SeatunnelErrorEnum.ERROR_CONFIG, "生成的配置不是合法的 HOCON：" + e.getMessage());
        }
        try {
            Map<String, Object> env = config.getConfig("env").root().unwrapped();
            validator.validateEnv(env);
            if (!executionMode.name().equals(String.valueOf(env.get(ExecutionModeResolver.JOB_MODE)))) {
                throw new IllegalStateException("生成的 env 中 job.mode 不是 " + executionMode);
            }
            List<JobGraphChecker.Node> sources = validateSection(config, PluginType.SOURCE);
            List<JobGraphChecker.Node> transforms = validateSection(config, PluginType.TRANSFORM);
            List<JobGraphChecker.Node> sinks = validateSection(config, PluginType.SINK);
            JobGraphChecker.check(sources, transforms, sinks);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new SeatunnelException(SeatunnelErrorEnum.ERROR_CONFIG, e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<JobGraphChecker.Node> validateSection(Config config, PluginType type) {
        List<JobGraphChecker.Node> nodes = new ArrayList<>();
        if (!config.hasPath(type.getType())) {
            return nodes;
        }
        for (Config plugin : config.getConfigList(type.getType())) {
            Map<String, Object> body = new LinkedHashMap<>(plugin.root().unwrapped());
            String name = String.valueOf(body.remove("plugin_name"));
            PluginDefinition definition = catalog.require(type, name);
            validator.validatePlugin(definition, body);
            Object input = body.get("plugin_input");
            List<String> inputs = input == null ? Collections.emptyList()
                    : input instanceof List ? (List<String>) input : Collections.singletonList(input.toString());
            Object output = body.get("plugin_output");
            nodes.add(new JobGraphChecker.Node(name, output == null ? null : output.toString(), inputs));
        }
        return nodes;
    }

    /**
     * 调用加密函数处理指定的连接参数，复制后修改，不改动调用方的 Map。
     */
    private Map<String, Object> encrypt(ConfGenerateRequest request, Map<String, Object> connection) {
        if (ENCRYPTION_TYPE_NONE.equals(request.getEncryptionType())) {
            return connection;
        }
        Map<String, Object> result = new LinkedHashMap<>(connection);
        for (String key : request.getKeysToEncrypt()) {
            Object value = result.get(key);
            if (value != null && !value.toString().isEmpty()) {
                result.put(key, optionEncryptor.apply(request.getEncryptionType(), value.toString()));
            }
        }
        return result;
    }

    private static PluginType pluginType(JobTask task) {
        try {
            return PluginType.valueOf(Objects.requireNonNull(task.getType(), "type 不能为空").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new SeatunnelException(SeatunnelErrorEnum.UNSUPPORTED_CONNECTOR_TYPE, task.getType());
        }
    }

    private static void requireTask(Map<String, JobTask> tasks, String id) {
        if (!tasks.containsKey(id)) {
            throw new IllegalArgumentException("任务引用了不存在的任务：" + id);
        }
    }

    private static <K, V> Map<K, V> nullToEmpty(Map<K, V> map) {
        return map == null ? Collections.emptyMap() : map;
    }
}
