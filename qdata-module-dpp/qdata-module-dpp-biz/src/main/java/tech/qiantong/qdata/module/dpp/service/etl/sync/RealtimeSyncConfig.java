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

package tech.qiantong.qdata.module.dpp.service.etl.sync;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncSaveReqVO.*;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

/** 校验整库实时节点，兼容旧接口的纯表单组装。连接和脚本只在社区版组件生成配置时解析。 */
public final class RealtimeSyncConfig {

    private static final Map<DbType, String> SOURCES = new EnumMap<>(DbType.class);
    private static final Set<DbType> SINKS = EnumSet.of(DbType.MYSQL, DbType.POSTGRE_SQL, DbType.ORACLE,
            DbType.ORACLE_12C, DbType.SQL_SERVER, DbType.DM8, DbType.KINGBASE8, DbType.HIGHGO,
            DbType.OPEN_GAUSS, DbType.OCEAN_BASE, DbType.OCEAN_BASE_ORACLE, DbType.TIDB, DbType.DB2, DbType.GBASE8A);
    private static final Set<DbType> DDL_SOURCES = EnumSet.of(DbType.MYSQL, DbType.POSTGRE_SQL, DbType.ORACLE,
            DbType.ORACLE_12C, DbType.SQL_SERVER);
    private static final Set<DbType> DDL_SINKS = EnumSet.of(DbType.MYSQL, DbType.POSTGRE_SQL, DbType.ORACLE,
            DbType.ORACLE_12C, DbType.SQL_SERVER, DbType.DM8);

    private static final List<String> EVENTS = Arrays.asList("INSERT", "UPDATE", "DELETE");

    // 当前支持的关系型 CDC 连接器共用这三项默认值，同时作为来源扩展参数白名单。
    private static final Map<String, String> CONNECTION_DEFAULTS = new LinkedHashMap<>();

    static {
        SOURCES.put(DbType.MYSQL, "MySQL-CDC");
        SOURCES.put(DbType.POSTGRE_SQL, "Postgres-CDC");
        SOURCES.put(DbType.ORACLE, "Oracle-CDC");
        SOURCES.put(DbType.ORACLE_12C, "Oracle-CDC");
        SOURCES.put(DbType.SQL_SERVER, "SqlServer-CDC");
        SOURCES.put(DbType.OPEN_GAUSS, "Opengauss-CDC");
        SOURCES.put(DbType.TIDB, "TiDB-CDC");
        SOURCES.put(DbType.DB2, "DB2-CDC");

        CONNECTION_DEFAULTS.put("connect.timeout.ms", "30000");
        CONNECTION_DEFAULTS.put("connect.max-retries", "3");
        CONNECTION_DEFAULTS.put("connection.pool.size", "20");
    }

    private RealtimeSyncConfig() {
    }

    static DbType requireType(String datasourceType, boolean source) {
        DbType type;
        try {
            type = DbType.getDbType(datasourceType);
        } catch (DataQueryException e) {
            throw new ServiceException("dpp.sync.unsupported", "当前数据源尚不支持整库实时同步");
        }
        if (!(source ? SOURCES.containsKey(type) : SINKS.contains(type))) {
            throw new ServiceException("dpp.sync.unsupported", "当前数据源尚不支持整库实时同步");
        }
        return type;
    }

    static JSONObject capabilities(DbType source, DbType sink) {
        JSONObject result = JSONObject.of("source", SOURCES.get(source), "sink", sink.getDb(),
                "startPoints", startPoints(source), "ddlEvents", ddlEvents(source, sink));
        result.put("tableModes", Arrays.asList("existing", "auto"));
        result.put("writeMode", "upsert");
        result.put("caseModes", Arrays.asList("KEEP", "UPPER", "LOWER"));
        result.put("singleTableRetry", false);
        result.put("requiresServerId", source == DbType.MYSQL);
        result.put("multiTableRead", source != DbType.TIDB);
        result.put("requiresPdAddresses", source == DbType.TIDB);
        return result;
    }

    private static List<String> startPoints(DbType source) {
        if (source == DbType.ORACLE || source == DbType.ORACLE_12C) {
            return Arrays.asList("latest", "timestamp");
        }
        if (source == DbType.MYSQL || source == DbType.SQL_SERVER) {
            return Arrays.asList("latest", "earliest", "timestamp");
        }
        return Arrays.asList("latest", "earliest");
    }

    private static List<String> ddlEvents(DbType source, DbType sink) {
        if (!DDL_SOURCES.contains(source) || !DDL_SINKS.contains(sink)) {
            return Collections.emptyList();
        }
        return source == DbType.POSTGRE_SQL ? Collections.singletonList("add.column")
                : Arrays.asList("add.column", "drop.column", "change.column", "modify.column");
    }

    static void validate(DppRealtimeSyncSaveReqVO req, DbType from, DbType to) {
        Source src = req.getSource().getConfig();
        Sink dst = req.getSink().getConfig();
        RunConfig run = req.getRunConfig();
        if (from == DbType.TIDB) {
            throw new ServiceException("dpp.sync.tidb", "TiDB-CDC 不支持整库多表读取，请使用单表实时同步");
        }
        if (from == DbType.MYSQL) {
            String value = StringUtils.trimToEmpty(src.getServerId());
            if (!value.matches("[0-9]{1,10}(-[0-9]{1,10})?")) {
                throw new ServiceException("dpp.sync.serverId", "采集标识应为 1 至 4294967295 的数字或连续区间，数量不能少于来源并行度");
            }
            String[] ids = value.split("-");
            long first = Long.parseLong(ids[0]);
            long last = Long.parseLong(ids[ids.length - 1]);
            // 一个 Source 共享一组采集标识，按读取并行度校验，与同步表数无关。
            if (first < 1 || last > 4294967295L || first > last || last - first + 1 < run.getSourceParallelism()) {
                throw new ServiceException("dpp.sync.serverId", "采集标识应为 1 至 4294967295 的数字或连续区间，数量不能少于来源并行度");
            }
            src.setServerId(first == last ? Long.toString(first) : first + "-" + last);
        }
        boolean initial = "initial".equals(src.getReadMode());
        if (!initial && (!"incremental".equals(src.getReadMode())
                || !startPoints(from).contains(src.getStartPoint()))) {
            throw new ServiceException("dpp.sync.start", "当前来源不支持所选读取方式或增量起点");
        }
        if (!initial && "timestamp".equals(src.getStartPoint())) {
            timestamp(src.getStartTime());
        }
        List<String> events = src.getCaptureEvents();
        if (events == null || events.isEmpty() || !EVENTS.containsAll(events)
                || (initial && !events.contains("INSERT"))) {
            throw new ServiceException("dpp.sync.events", "至少监听一类变更，首次全量须包含新增");
        }
        if (src.isSyncDDL() && (!events.containsAll(EVENTS) || src.getDdlEvents() == null
                || src.getDdlEvents().isEmpty() || !ddlEvents(from, to).containsAll(src.getDdlEvents()))) {
            throw new ServiceException("dpp.sync.ddl", "结构同步须监听全部行变更，且仅可选择源端和目标端都支持的 DDL");
        }
        // 暂存时未填写的字段留给页面初始化，正式执行仍沿用原有的安全默认值。
        if (dst.getTableStructure() == null) {
            dst.setTableStructure("existing");
        }
        if (dst.getBatchInterval() == null) {
            dst.setBatchInterval(0);
        }
        if (!"upsert".equals(dst.getWriteMode()) || !StringUtils.equalsAny(dst.getTableStructure(), "auto", "existing")) {
            throw new ServiceException("dpp.sync.write", "实时同步仅支持按主键 Upsert 写入");
        }
        if (run.getParallelism() < 1 || run.getSourceParallelism() < 1 || run.getSinkParallelism() < 1
                || run.getCheckpointInterval() < 1 || run.getCheckpointTimeout() < 1
                || run.getMaxRestoreTimes() < 0 || run.getRestoreDelay() < 0
                || dst.getBatchSize() < 1 || dst.getBatchInterval() < 0 || dst.getRetryTimes() < 0
                || (src.getReadRate() != null && src.getReadRate() < 0)
                || (initial && (src.getSplitSize() == null || src.getSplitSize() < 1
                || src.getFetchSize() == null || src.getFetchSize() < 1))) {
            throw new ServiceException("dpp.sync.performance", "请检查并行度、批次、读取限速、检查点及恢复参数");
        }
        prepareOptions(src);
        prepareOptions(dst);
    }

    private static long timestamp(String value) {
        try {
            String time = StringUtils.defaultString(value).trim().replace(' ', 'T');
            Instant instant = time.length() > 19 ? OffsetDateTime.parse(time).toInstant()
                    : LocalDateTime.parse(time).atZone(ZoneId.of("Asia/Shanghai")).toInstant();
            if (!instant.isAfter(Instant.now()) && instant.toEpochMilli() >= 0) {
                return instant.toEpochMilli();
            }
        } catch (DateTimeParseException | ArithmeticException ignored) {
            // 统一拒绝无效日期和未来时间，禁止回退到最新位置。
        }
        throw new ServiceException("dpp.sync.timestamp", "请填写有效的增量起始时间，不能晚于当前时间");
    }

    static void prepareOptions(Datasource endpoint) {
        boolean source = endpoint instanceof Source;
        List<Option> rows = endpoint.getAdvancedConfig();
        Set<String> keys = new HashSet<>();
        for (Option row : rows == null ? Collections.<Option>emptyList() : rows) {
            if (row == null || (StringUtils.isBlank(row.getName()) && StringUtils.isBlank(row.getValue()))) {
                continue;
            }
            String key = row.getName();
            boolean allowed = source ? CONNECTION_DEFAULTS.containsKey(key) : "connection_check_timeout_sec".equals(key);
            if (!allowed || !keys.add(key) || (StringUtils.isNotBlank(row.getValue()) && !row.getValue().matches("[1-9][0-9]{0,8}"))) {
                throw new ServiceException("dpp.sync.advanced", "高级参数不受支持、重复或参数值无效");
            }
        }
        if (source) {
            Source input = (Source) endpoint;
            Number parallelism = input.getIncrementalParallelism();
            if (parallelism == null) {
                input.setIncrementalParallelism(1);
            } else if (!(parallelism instanceof Integer) || parallelism.intValue() < 1) {
                throw new ServiceException("dpp.sync.performance", "请检查并行度、批次、读取限速、检查点及恢复参数");
            }
            if (input.getEnableConcurrentRead() == null) {
                input.setEnableConcurrentRead(true);
            }
            input.setAdvancedConfig(connectionOptions(rows));
        }
    }

    private static List<Option> connectionOptions(List<Option> rows) {
        Map<String, Option> saved = new HashMap<>();
        if (rows != null) {
            for (Option row : rows) {
                if (row != null) {
                    saved.put(row.getName(), row);
                }
            }
        }
        List<Option> options = new ArrayList<>();
        CONNECTION_DEFAULTS.forEach((key, value) -> {
            Option row = saved.get(key);
            Option option = new Option();
            option.setName(key);
            option.setValue(row == null ? value : StringUtils.defaultIfBlank(row.getValue(), value));
            if (row != null) {
                option.setDescription(row.getDescription());
            }
            options.add(option);
        });
        return options;
    }

    /** 只补齐回显表单，不改存量节点的运行参数或历史版本。 */
    public static void fillInputDefaults(JSONObject form) {
        if (form == null) {
            return;
        }
        if (form.get("sink") instanceof JSONObject && form.getJSONObject("sink").get("config") instanceof JSONObject) {
            JSONObject sink = form.getJSONObject("sink").getJSONObject("config");
            if (sink.containsKey("tableMode")) {
                sink.putIfAbsent("tableStructure", sink.remove("tableMode"));
            }
            if (sink.containsKey("flushInterval")) {
                sink.putIfAbsent("batchInterval", sink.remove("flushInterval"));
            }
        }
        if (!(form.get("source") instanceof JSONObject)) {
            return;
        }
        JSONObject source = form.getJSONObject("source");
        if (!(source.get("config") instanceof JSONObject)) {
            return;
        }
        JSONObject config = source.getJSONObject("config");
        Source defaults = new Source();
        config.putIfAbsent("enableConcurrentRead", defaults.getEnableConcurrentRead());
        config.putIfAbsent("splitSize", defaults.getSplitSize());
        config.putIfAbsent("fetchSize", defaults.getFetchSize());
        config.putIfAbsent("incrementalParallelism", defaults.getIncrementalParallelism());
        config.put("advancedConfig", connectionOptions(config.getList("advancedConfig", Option.class)));
    }

    public static void fillNodeDefaults(List<Map<String, Object>> nodes) {
        for (Map<String, Object> node : nodes) {
            if (!"ALL_DB_SYNC".equals(node.get("componentType")) || !(node.get("taskParams") instanceof Map)) {
                continue;
            }
            Map<?, ?> params = (Map<?, ?>) node.get("taskParams");
            if ("STREAMING".equals(params.get("executionMode")) && params.get("businessConfig") instanceof JSONObject) {
                fillInputDefaults((JSONObject) params.get("businessConfig"));
            }
        }
    }

    /** 按已核验的连接和实时元数据检查前端节点，不接受脚本、连接配置或附加插件。 */
    static JSONObject validateMysqlNode(String definition, JSONObject state, DppRealtimeSyncSaveReqVO form,
                                        DppRealtimeSyncPlanRespVO plan) {
        JSONArray nodes;
        try {
            nodes = JSON.parseArray(definition);
        } catch (JSONException e) {
            throw invalidNode();
        }
        require(nodes != null && nodes.size() == 1 && nodes.get(0) instanceof JSONObject);
        JSONObject node = nodes.getJSONObject(0);
        require(Arrays.asList("id", "version", "taskType", "componentType", "name", "code", "taskParams",
                "failRetryTimes", "failRetryInterval", "cpuQuota", "memoryMax", "delayTime").containsAll(node.keySet()));
        require("ALL_DB_SYNC".equals(node.get("componentType")) && "SEATUNNEL".equals(node.get("taskType"))
                && form.getName().equals(node.get("name")));
        JSONObject params = section(node, "taskParams");
        require(params.size() == 7 && "STREAMING".equals(params.get("executionMode"))
                && state.equals(params.get("businessConfig")) && Collections.emptyList().equals(params.get("localParams")));
        require("1".equals(state.get("processType")) && form.getName().equals(state.get("name"))
                && form.getProjectId().toString().equals(String.valueOf(state.get("projectId")))
                && form.getProjectCode().toString().equals(String.valueOf(state.get("projectCode"))));
        Source source = form.getSource().getConfig();
        Sink sink = form.getSink().getConfig();
        RunConfig run = form.getRunConfig();
        JSONObject reader = section(params, "source");
        JSONObject writer = section(params, "sink");
        require(reader.size() == 4 && "MySQL-CDC".equals(reader.get("connectorType"))
                && source.getDatasourceId().toString().equals(String.valueOf(reader.get("datasourceId")))
                && writer.size() == 3 && "Jdbc".equals(writer.get("connectorType"))
                && sink.getDatasourceId().toString().equals(String.valueOf(writer.get("datasourceId"))));
        for (String side : Arrays.asList("source", "sink")) {
            JSONObject endpoint = section(state, side);
            JSONObject config = section(endpoint, "config");
            require("mysql".equals(endpoint.get("connectorId")) && "mysql".equalsIgnoreCase(config.getString("datasourceType"))
                    && Collections.disjoint(config.keySet(), Arrays.asList("datasourceConfig", "password", "username", "url", "rawScript")));
        }
        JSONObject settings = section(state, "runConfig");
        checkNodeSetting(node, settings, "failRetryTimes", "failRetryTimes", 0);
        checkNodeSetting(node, settings, "failRetryInterval", "failRetryInterval", 0);
        checkNodeSetting(node, settings, "cpuQuota", "cpuQuota", -1);
        checkNodeSetting(node, settings, "memoryMax", "maxMemory", -1);
        checkNodeSetting(node, settings, "delayTime", "delayExecTime", -1);

        JSONObject env = section(params, "env");
        checkOptions(env, "parallelism", run.getParallelism(), "job.name", form.getName(),
                "checkpoint.interval", run.isCheckpointEnabled() ? run.getCheckpointInterval() * 1000L : null,
                "checkpoint.timeout", run.isCheckpointEnabled() ? run.getCheckpointTimeout() * 1000L : null,
                "job.retry.times", run.isAutoRestore() ? run.getMaxRestoreTimes() : 0,
                "job.retry.interval.seconds", run.isAutoRestore() ? run.getRestoreDelay() : null,
                "read_limit.rows_per_second", source.getReadRate() != null && source.getReadRate() > 0 ? source.getReadRate() : null);

        JSONObject input = section(reader, "config");
        validateTables(section(reader, "dataSourceOption"), input, source, state, plan);
        boolean initial = "initial".equals(source.getReadMode());
        String mode = initial ? "initial" : source.getStartPoint();
        JSONObject options = new JSONObject(input);
        options.remove("table-names-config");
        for (Option row : source.getAdvancedConfig()) {
            require(Integer.valueOf(row.getValue()).equals(options.remove(row.getName())));
        }
        checkOptions(options, "parallelism", run.getSourceParallelism(), "server-id", source.getServerId(),
                "startup.mode", mode, "startup.timestamp", "timestamp".equals(mode) ? timestamp(source.getStartTime()) : null,
                "incremental.parallelism", source.getIncrementalParallelism(),
                "enable_concurrent_read", initial ? source.getEnableConcurrentRead() : null,
                "snapshot.split.size", initial ? source.getSplitSize() : null,
                "snapshot.fetch.size", initial ? source.getFetchSize() : null,
                "schema-changes.enabled", source.isSyncDDL(), "schema-changes.include", source.isSyncDDL() ? source.getDdlEvents() : null);

        String prefix = StringUtils.equalsAny(sink.getNamingRule(), "prefix", "both") ? sink.getPrefix() : "";
        String suffix = StringUtils.equalsAny(sink.getNamingRule(), "suffix", "both") ? sink.getSuffix() : "";
        JSONObject output = new JSONObject(section(writer, "config"));
        for (Option row : sink.getAdvancedConfig() == null ? Collections.<Option>emptyList() : sink.getAdvancedConfig()) {
            if (row != null && StringUtils.isNotBlank(row.getValue())) {
                require(Integer.valueOf(row.getValue()).equals(output.remove(row.getName())));
            }
        }
        checkOptions(output, "database", sink.getTargetDatabase(), "table", prefix + "${table_name}" + suffix,
                "generate_sink_sql", true, "enable_upsert", true, "data_save_mode", "APPEND_DATA",
                "schema_save_mode", "auto".equals(sink.getTableStructure()) ? "CREATE_SCHEMA_WHEN_NOT_EXIST" : "ERROR_WHEN_SCHEMA_NOT_EXIST",
                "batch_size", sink.getBatchSize(), "batch_interval_ms", sink.getBatchInterval(), "max_retries", sink.getRetryTimes());
        List<JSONObject> transforms = transforms(source, sink, true, source.getDatabase());
        if (run.getSourceParallelism() != run.getSinkParallelism()) {
            transforms.add(JSONObject.of("connectorType", "TableFilter", "config",
                    JSONObject.of("table_pattern", ".*", "parallelism", run.getSinkParallelism())));
        }
        require(transforms.equals(params.get("transforms")));
        return node;
    }

    private static void checkNodeSetting(JSONObject node, JSONObject settings, String key, String field, int min) {
        Object value = node.get(key);
        require(value instanceof Integer && (Integer) value >= min && value.equals(settings.get(field)));
    }

    private static void validateTables(JSONObject selection, JSONObject input, Source source, JSONObject state,
                                       DppRealtimeSyncPlanRespVO plan) {
        require(selection.size() == 2 && Collections.singletonList(source.getDatabase()).equals(selection.get("databases"))
                && plan.getExcludedTables().equals(state.get("excludedTables")));
        int count = plan.getTables().size();
        JSONArray names = array(selection, "tables", count);
        JSONArray configs = array(input, "table-names-config", count);
        JSONArray rows = array(state, "sourceTables", count);
        for (int i = 0; i < count; i++) {
            DppRealtimeSyncPlanRespVO.Table table = plan.getTables().get(i);
            String name = table.getSourceTable();
            require(name.equals(names.get(i)) && configs.get(i) instanceof JSONObject && rows.get(i) instanceof JSONObject);
            checkOptions(configs.getJSONObject(i), "table", source.getDatabase() + "." + name,
                    "primaryKeys", table.getPrimaryKeys(), "snapshotSplitColumn", source.getTableOverrides().get(name));
            checkOptions(rows.getJSONObject(i), "tableName", name, "targetTable", table.getTargetTable(),
                    "primaryKeys", table.getPrimaryKeys(), "createTable", table.isCreateTable());
        }
    }

    private static JSONArray array(JSONObject parent, String key, int size) {
        require(parent.get(key) instanceof JSONArray && parent.getJSONArray(key).size() == size);
        return parent.getJSONArray(key);
    }

    private static JSONObject section(JSONObject parent, String key) {
        require(parent.get(key) instanceof JSONObject);
        return parent.getJSONObject(key);
    }

    /** null 表示该模式不允许下发此项，同时拒绝所有未声明的引擎参数。 */
    private static void checkOptions(JSONObject config, Object... pairs) {
        int count = 0;
        for (int i = 0; i < pairs.length; i += 2) {
            Object expected = pairs[i + 1];
            if (expected != null) {
                Object actual = config.get(pairs[i]);
                require(expected.equals(actual) || (expected instanceof Long && actual instanceof Integer
                        && expected.equals(((Integer) actual).longValue())));
                count++;
            }
        }
        require(config.size() == count);
    }

    private static void require(boolean valid) {
        if (!valid) {
            throw invalidNode();
        }
    }

    private static ServiceException invalidNode() {
        return new ServiceException("dpp.sync.node", "整库实时执行节点无效或与本次预检不一致，请刷新表清单并重新保存");
    }

    static JSONObject parameters(DppRealtimeSyncSaveReqVO form, DppRealtimeSyncPlanRespVO plan,
                                 DbType from, String[] origin, String[] target) {
        Source source = form.getSource().getConfig();
        Sink sink = form.getSink().getConfig();
        RunConfig run = form.getRunConfig();
        JSONObject env = JSONObject.of("parallelism", run.getParallelism(), "checkpoint.interval", run.getCheckpointInterval() * 1000L,
                "checkpoint.timeout", run.getCheckpointTimeout() * 1000L, "job.retry.times", run.isAutoRestore() ? run.getMaxRestoreTimes() : 0);
        if (run.isAutoRestore()) {
            env.put("job.retry.interval.seconds", run.getRestoreDelay());
        }
        if (source.getReadRate() != null && source.getReadRate() > 0) {
            env.put("read_limit.rows_per_second", source.getReadRate());
        }

        boolean initial = "initial".equals(source.getReadMode());
        JSONObject input = JSONObject.of("parallelism", run.getSourceParallelism(),
                "incremental.parallelism", source.getIncrementalParallelism(),
                "startup.mode", initial ? "initial" : source.getStartPoint());
        if (from == DbType.MYSQL) {
            input.put("server-id", source.getServerId());
        } else if (from == DbType.ORACLE || from == DbType.ORACLE_12C) {
            input.put("schema-names", Collections.singletonList(origin[1]));
        } else if (from == DbType.POSTGRE_SQL) {
            input.put("debezium", JSONObject.of("publication.autocreate.mode", "filtered"));
        }
        if (initial) {
            input.put("enable_concurrent_read", source.getEnableConcurrentRead());
            input.put("snapshot.split.size", source.getSplitSize());
            input.put("snapshot.fetch.size", source.getFetchSize());
        } else if ("timestamp".equals(source.getStartPoint())) {
            input.put("startup.timestamp", timestamp(source.getStartTime()));
        }
        if (DDL_SOURCES.contains(from)) {
            input.put("schema-changes.enabled", source.isSyncDDL());
            if (source.isSyncDDL()) {
                input.put("schema-changes.include", source.getDdlEvents());
            }
        }
        List<String> tables = new ArrayList<>();
        List<JSONObject> tableConfigs = new ArrayList<>();
        List<JSONObject> sourceTables = new ArrayList<>();
        for (DppRealtimeSyncPlanRespVO.Table table : plan.getTables()) {
            String name = table.getSourceTable();
            String path = origin[1] == null ? name : origin[1] + "." + name;
            tables.add(path);
            // CDC 合并表级配置时会读取 primaryKeys，分片列不能代替联合主键。
            JSONObject config = JSONObject.of("table", origin[0] + "." + path, "primaryKeys", table.getPrimaryKeys());
            String split = source.getTableOverrides().get(name);
            if (initial && StringUtils.isNotBlank(split)) {
                config.put("snapshotSplitColumn", split);
            }
            tableConfigs.add(config);
            sourceTables.add(JSONObject.of("tableName", name, "targetTable", table.getTargetTable(),
                    "primaryKeys", table.getPrimaryKeys(), "createTable", table.isCreateTable()));
        }
        input.put("table-names-config", tableConfigs);
        addOptions(input, source);
        JSONObject selection = JSONObject.of("databases", Collections.singletonList(origin[0]), "tables", tables);
        JSONObject reader = JSONObject.of("connectorType", SOURCES.get(from), "datasourceId", source.getDatasourceId(),
                "dataSourceOption", selection, "config", input);

        // JdbcSinkFactory 在未指定 primary_keys 时使用当前 CatalogTable 的所有主键列。
        JSONObject output = JSONObject.of("parallelism", run.getSinkParallelism(), "generate_sink_sql", true,
                "enable_upsert", true, "database", target[0], "data_save_mode", "APPEND_DATA");
        if (target[1] != null) {
            output.put("table", target[1] + ".${table_name}");
        }
        output.put("schema_save_mode", "auto".equals(sink.getTableStructure()) ? "CREATE_SCHEMA_WHEN_NOT_EXIST" : "ERROR_WHEN_SCHEMA_NOT_EXIST");
        output.put("batch_size", sink.getBatchSize());
        output.put("batch_interval_ms", sink.getBatchInterval());
        output.put("max_retries", sink.getRetryTimes());
        addOptions(output, sink);
        JSONObject writer = JSONObject.of("connectorType", "Jdbc", "datasourceId", sink.getDatasourceId(), "config", output);
        JSONObject params = JSONObject.of("executionMode", "STREAMING", "env", env, "source", reader, "sink", writer,
                "transforms", transforms(source, sink, false, origin[1] == null ? origin[0] : origin[0] + "." + origin[1]));
        JSONObject snapshot = JSONObject.from(form);
        snapshot.put("sourceTables", sourceTables);
        snapshot.put("excludedTables", plan.getExcludedTables());
        params.put("businessConfig", snapshot);
        return params;
    }

    private static List<JSONObject> transforms(Source source, Sink sink, boolean jdbcTableTemplate, String sourcePath) {
        List<JSONObject> steps = new ArrayList<>();
        if (!source.getCaptureEvents().containsAll(EVENTS)) {
            List<String> kinds = new ArrayList<>(source.getCaptureEvents());
            if (kinds.remove("UPDATE")) {
                kinds.add("UPDATE_BEFORE");
                kinds.add("UPDATE_AFTER");
            }
            steps.add(JSONObject.of("connectorType", "FilterRowKind", "config", JSONObject.of("include_kinds", kinds)));
        }
        // 在改名之前按来源表路径过滤，未配置条件的表原样通过。
        if (source.getTableFilters() != null && !source.getTableFilters().isEmpty()) {
            List<JSONObject> rules = new ArrayList<>();
            source.getTableFilters().forEach((name, condition) -> rules.add(JSONObject.of(
                    "table_path", sourcePath + "." + name, "query", "SELECT * FROM DUAL WHERE " + condition)));
            steps.add(JSONObject.of("connectorType", "Sql", "config", JSONObject.of(
                    "query", "SELECT * FROM DUAL", "table_match_regex", "(?!)", "table_transform", rules)));
        }
        JSONObject rename = new JSONObject();
        if (!"KEEP".equals(sink.getCaseMode())) {
            rename.put("convert_case", sink.getCaseMode());
        }
        if (!jdbcTableTemplate && StringUtils.equalsAny(sink.getNamingRule(), "prefix", "both")) {
            rename.put("prefix", sink.getPrefix());
        }
        if (!jdbcTableTemplate && StringUtils.equalsAny(sink.getNamingRule(), "suffix", "both")) {
            rename.put("suffix", sink.getSuffix());
        }
        if (!rename.isEmpty()) {
            steps.add(JSONObject.of("connectorType", "TableRename", "config", rename));
        }
        return steps;
    }

    private static void addOptions(JSONObject config, Datasource endpoint) {
        if (endpoint.getAdvancedConfig() != null) {
            for (Option row : endpoint.getAdvancedConfig()) {
                if (row != null && StringUtils.isNotBlank(row.getValue())) {
                    config.put(row.getName(), Integer.valueOf(row.getValue()));
                }
            }
        }
    }
}
