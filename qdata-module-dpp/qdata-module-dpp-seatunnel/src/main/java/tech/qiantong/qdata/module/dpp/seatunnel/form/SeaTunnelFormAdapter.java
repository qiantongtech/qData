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

package tech.qiantong.qdata.module.dpp.seatunnel.form;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.seatunnel.common.constants.PluginType;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.model.ConfGenerateRequest;
import tech.qiantong.qdata.module.dpp.seatunnel.model.DataSourceOption;
import tech.qiantong.qdata.module.dpp.seatunnel.model.JobLine;
import tech.qiantong.qdata.module.dpp.seatunnel.model.JobTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * 表单适配：三个业务功能的表单在这里完成运行模式归一化，并转换为同一个 {@link ConfGenerateRequest}。
 *
 * <p>按 输入 → 转换（列表顺序）→ 输出 自动建立任务和引用，内部节点标识固定为
 * {@code source}、{@code transform0...}、{@code sink}。业务层与测试共用本类，不各自维护组装逻辑。
 */
public final class SeaTunnelFormAdapter {

    private final PluginCatalog catalog;

    public SeaTunnelFormAdapter() {
        this(PluginCatalog.official());
    }

    public SeaTunnelFormAdapter(PluginCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog 不能为空");
    }

    /**
     * 使用表单中填写的连接参数组装请求；表单引用 datasourceId 时需由业务层解析，这里明确报错。
     */
    public ConfGenerateRequest adapt(ConfFeature feature, SeaTunnelConfForm form) {
        return adapt(feature, form, (endpoint, plugin) -> {
            if (endpoint.getDatasourceId() != null) {
                throw new IllegalArgumentException("datasourceId 需要由业务层解析为连接参数；独立生成时请直接填写 datasourceConfig");
            }
            return endpoint.getDatasourceConfig();
        });
    }

    /**
     * 组装统一生成请求。
     *
     * @param feature 业务功能
     * @param form 标准表单
     * @param connectionResolver 端点连接参数解析：按端点及其官方插件返回官方参数键的连接参数
     */
    public ConfGenerateRequest adapt(ConfFeature feature, SeaTunnelConfForm form,
                                     BiFunction<SeaTunnelConfForm.Endpoint, PluginDefinition, Map<String, Object>> connectionResolver) {
        Objects.requireNonNull(feature, "feature 不能为空");
        Objects.requireNonNull(form, "form 不能为空");
        SeaTunnelConfForm.Endpoint source = Objects.requireNonNull(form.getSource(), "source 不能为空");
        SeaTunnelConfForm.Endpoint sink = Objects.requireNonNull(form.getSink(), "sink 不能为空");
        ExecutionMode mode = ExecutionModeResolver.resolve(feature, form.getExecutionMode(), form.getEnv());

        ConfGenerateRequest request = new ConfGenerateRequest();
        request.setBusinessMode(feature.getBusinessMode());
        request.setExecutionMode(mode);
        request.setSceneMode(form.getSceneMode() == null ? feature.getDefaultSceneMode() : form.getSceneMode());
        request.setEnv(form.getEnv() == null ? new LinkedHashMap<>() : new LinkedHashMap<>(form.getEnv()));
        request.setPlaceholderValues(form.getPlaceholderValues() == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(form.getPlaceholderValues()));

        List<JobTask> tasks = new ArrayList<>();
        tasks.add(endpoint(source, "source", PluginType.SOURCE, connectionResolver));
        int index = 0;
        for (SeaTunnelConfForm.TransformStep step : form.getTransforms() == null
                ? new ArrayList<SeaTunnelConfForm.TransformStep>() : form.getTransforms()) {
            PluginDefinition plugin = require(PluginType.TRANSFORM, step.getConnectorType());
            JobTask task = new JobTask();
            task.setPluginId("transform" + index++);
            task.setType(PluginType.TRANSFORM.getType());
            task.setConnectorType(plugin.getName());
            task.setConfig(copy(step.getConfig()));
            tasks.add(task);
        }
        JobTask sinkTask = endpoint(sink, "sink", PluginType.SINK, connectionResolver);
        boolean replica = feature == ConfFeature.DATABASE_SYNC;
        if (replica || request.getSceneMode() == SceneMode.SINGLE_TABLE) {
            useResolvedDamengDatabase(sink, sinkTask, replica);
        }
        tasks.add(sinkTask);

        List<JobLine> lines = new ArrayList<>();
        for (int i = 0; i < tasks.size() - 1; i++) {
            lines.add(new JobLine(tasks.get(i).getPluginId(), tasks.get(i + 1).getPluginId()));
        }
        request.setTasks(tasks);
        request.setLines(lines);
        return request;
    }

    /** 达梦自动建表时，目标表路径保留页面选的 Schema，JDBC database 使用数据源解析出的实际库名。 */
    private static void useResolvedDamengDatabase(SeaTunnelConfForm.Endpoint sink, JobTask task, boolean replica) {
        Map<String, Object> connection = task.getConnection();
        String database = MapUtils.getString(connection, "database");
        if (sink.getDatasourceId() == null || !"Jdbc".equals(task.getConnectorType())
                || !StringUtils.startsWithIgnoreCase(MapUtils.getString(connection, "url"), "jdbc:dm:")
                || StringUtils.isBlank(database)
                || MapUtils.emptyIfNull(sink.getDatasourceConfig()).containsKey("database")
                || !usesAutomaticTableCreation(task)) {
            if (connection.containsKey("database")) {
                connection.remove("database");
            }
            return;
        }
        if (replica) {
            useDamengReplicaDatabase(task, database);
            return;
        }
        DataSourceOption selection = task.getDataSourceOption();
        if (task.getConfig().containsKey("database") || selection == null || CollectionUtils.size(selection.getTables()) != 1) {
            return;
        }
        String table = selection.getTables().get(0);
        String schema = StringUtils.substringBeforeLast(table, ".");
        if (StringUtils.isNotBlank(schema) && Collections.singletonList(schema).equals(selection.getDatabases())
                && StringUtils.isNotBlank(StringUtils.substringAfterLast(table, "."))) {
            task.setDataSourceOption(new DataSourceOption(Collections.singletonList(database), selection.getTables()));
        }
    }

    /** 整库页面将目标 Schema 同时写入 config.database 和表名模板，旧请求也可能单独提交库选择。 */
    private static void useDamengReplicaDatabase(JobTask task, String database) {
        Map<String, Object> config = task.getConfig();
        String table = MapUtils.getString(config, "table");
        String schema = StringUtils.substringBeforeLast(table, ".");
        DataSourceOption selection = task.getDataSourceOption();
        if (StringUtils.isBlank(schema) || !StringUtils.contains(StringUtils.substringAfterLast(table, "."), "${table_name}")
                || (selection != null && CollectionUtils.isNotEmpty(selection.getTables()))) {
            return;
        }
        Object configured = config.get("database");
        if (schema.equals(configured)) {
            config.put("database", database);
        }
        if (selection != null && CollectionUtils.size(selection.getDatabases()) == 1) {
            String selected = selection.getDatabases().get(0);
            // 旧表单可能选的是连接默认模式，实际写入的模式由限定的表名模板指定。
            if (StringUtils.isNotBlank(selected) && (configured == null || database.equals(configured) || schema.equals(selected))) {
                task.setDataSourceOption(new DataSourceOption(Collections.singletonList(database), selection.getTables()));
            }
        }
    }

    private static boolean usesAutomaticTableCreation(JobTask task) {
        Map<String, Object> options = copy(task.getConnection());
        options.putAll(task.getConfig());
        return "CREATE_SCHEMA_WHEN_NOT_EXIST".equals(options.get("schema_save_mode"))
                && !options.containsKey("query")
                && Boolean.parseBoolean(String.valueOf(options.getOrDefault("generate_sink_sql", true)));
    }

    private JobTask endpoint(SeaTunnelConfForm.Endpoint endpoint, String id, PluginType type,
                             BiFunction<SeaTunnelConfForm.Endpoint, PluginDefinition, Map<String, Object>> resolver) {
        PluginDefinition plugin = require(type, endpoint.getConnectorType());
        JobTask task = new JobTask();
        task.setPluginId(id);
        task.setType(type.getType());
        task.setConnectorType(plugin.getName());
        task.setConnection(copy(resolver.apply(endpoint, plugin)));
        task.setConfig(copy(endpoint.getConfig()));
        task.setDataSourceOption(endpoint.getDataSourceOption());
        task.setSelectTableFields(endpoint.getSelectTableFields());
        return task;
    }

    private PluginDefinition require(PluginType type, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(type.getType() + " 需要填写 connectorType（SeaTunnel 3.0.0 官方插件名）");
        }
        return catalog.require(type, name.trim());
    }

    private static Map<String, Object> copy(Map<String, Object> map) {
        return map == null ? new LinkedHashMap<>() : new LinkedHashMap<>(map);
    }
}
