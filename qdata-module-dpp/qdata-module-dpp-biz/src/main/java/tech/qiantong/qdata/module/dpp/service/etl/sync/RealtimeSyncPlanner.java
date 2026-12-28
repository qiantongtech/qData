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

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaSyncTableRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO.Column;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO.Table;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncSaveReqVO.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 预检数据源权限、同步范围和表映射。 */
@Component
public class RealtimeSyncPlanner {

    private static final Map<DbType, String> SOURCES = new EnumMap<>(DbType.class);
    private static final Set<DbType> SINKS = EnumSet.of(DbType.MYSQL, DbType.POSTGRE_SQL, DbType.ORACLE,
            DbType.ORACLE_12C, DbType.SQL_SERVER, DbType.DM8, DbType.KINGBASE8, DbType.HIGHGO,
            DbType.OPEN_GAUSS, DbType.OCEAN_BASE, DbType.OCEAN_BASE_ORACLE, DbType.TIDB, DbType.DB2, DbType.GBASE8A);
    private static final Set<DbType> DDL_SINKS = EnumSet.of(DbType.MYSQL, DbType.POSTGRE_SQL, DbType.ORACLE,
            DbType.ORACLE_12C, DbType.SQL_SERVER, DbType.DM8);

    static {
        SOURCES.put(DbType.MYSQL, "MySQL-CDC");
        SOURCES.put(DbType.POSTGRE_SQL, "Postgres-CDC");
        SOURCES.put(DbType.ORACLE, "Oracle-CDC");
        SOURCES.put(DbType.ORACLE_12C, "Oracle-CDC");
        SOURCES.put(DbType.SQL_SERVER, "SqlServer-CDC");
        SOURCES.put(DbType.OPEN_GAUSS, "Opengauss-CDC");
        SOURCES.put(DbType.TIDB, "TiDB-CDC");
        SOURCES.put(DbType.DB2, "DB2-CDC");
    }

    @Resource
    private IAttProjectApi projectApi;
    @Resource
    private IDaDatasourceApiService datasourceApi;

    public void checkProject(Long projectId, String projectCode) {
        if (projectId == null || StringUtils.isBlank(projectCode)) {
            throw new ServiceException("dpp.sync.project", "项目不存在或无权访问");
        }
        checkQueryProject(projectId, projectCode);
    }

    /** 共享查询可只传项目 ID 或编码，两个都传时必须指向同一项目。 */
    public Long checkQueryProject(Long projectId, String projectCode) {
        if (StringUtils.isNotBlank(projectCode)) {
            Long resolved = projectApi.getProjectIdByProjectCode(projectCode);
            if (projectId != null && !projectId.equals(resolved)) {
                throw new ServiceException("dpp.sync.project", "项目不存在或无权访问");
            }
            projectId = resolved;
        }
        if (projectId == null || !projectApi.hasCurrentUserProjectAccess(projectId)) {
            throw new ServiceException("dpp.sync.project", "项目不存在或无权访问");
        }
        return projectId;
    }

    public JSONObject capabilities(Long projectId, Long sourceId, Long sinkId) {
        checkQueryProject(projectId, null);
        DbType source = type(datasource(datasourceApi, projectId, sourceId).getDatasourceType(), true);
        DbType sink = type(datasource(datasourceApi, projectId, sinkId).getDatasourceType(), false);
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

    static List<String> startPoints(DbType source) {
        List<String> points = new ArrayList<>(Collections.singletonList("latest"));
        if (source != DbType.ORACLE && source != DbType.ORACLE_12C) {
            points.add("earliest");
        }
        if (source == DbType.MYSQL || source == DbType.ORACLE || source == DbType.ORACLE_12C || source == DbType.SQL_SERVER) {
            points.add("timestamp");
        }
        return points;
    }

    static List<String> ddlEvents(DbType source, DbType sink) {
        if (DDL_SINKS.contains(sink)) {
            if (source == DbType.POSTGRE_SQL) {
                return Collections.singletonList("add.column");
            }
            if (source == DbType.MYSQL || source == DbType.ORACLE || source == DbType.ORACLE_12C || source == DbType.SQL_SERVER) {
                return Arrays.asList("add.column", "drop.column", "change.column", "modify.column");
            }
        }
        return Collections.emptyList();
    }

    private static DaDatasourceRespDTO datasource(IDaDatasourceApiService api, Long projectId, Long id) {
        DaDatasourceRespDTO datasource = id == null || projectId == null ? null : api.getDppDatasource(projectId, id);
        if (datasource == null || !id.equals(datasource.getId())) {
            throw new ServiceException("dpp.sync.datasource", "数据源不可用或未关联当前项目");
        }
        return datasource;
    }

    /** 只固化连接目标，凭据轮换不改变数据库身份。 */
    private static String identity(DaDatasourceRespDTO db) {
        DbQueryProperty property = db.getDbQueryProperty();
        return DigestUtil.sha256Hex(JSON.toJSONString(Arrays.asList(db.getId(), db.getDatasourceType(),
                property.getHost(), property.getPort(), property.getDbName(), property.getSid(), property.getSchema(),
                property.getJdbcUrl(), property.getUrl(), property.getConnectionType(), property.getServerAddresses())));
    }

    public static DaDatasourceRespDTO checkedDatasource(IDaDatasourceApiService api, JSONObject identities, Long id) {
        DaDatasourceRespDTO db = datasource(api, identities.getLong("projectId"), id);
        if (!identity(db).equals(identities.getString(id.toString()))) {
            throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
        }
        return db;
    }

    /** 启动使用已发布脚本，恢复时由生成器校验实际参与连接转换的数据源。 */
    public void checkDatasources(Long projectId, JSONObject params) {
        JSONObject identities = savedIdentities(projectId, params);
        for (String side : Arrays.asList("source", "sink")) {
            checkedDatasource(datasourceApi, identities, params.getJSONObject(side).getLong("datasourceId"));
        }
    }

    public static JSONObject savedIdentities(Long projectId, JSONObject params) {
        JSONObject identities = params == null ? null : params.getJSONObject("syncDatasourceIdentity");
        if (identities == null || !"STREAMING".equals(params.getString("executionMode"))
                || !Objects.equals(projectId, identities.getLong("projectId"))) {
            throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
        }
        for (String side : Arrays.asList("source", "sink")) {
            JSONObject endpoint = params.getJSONObject(side);
            if (endpoint == null || endpoint.getLong("datasourceId") == null || endpoint.containsKey("datasourceConfig")) {
                throw new ServiceException("dpp.sync.snapshot", "无法读取本次执行的整库实时配置，请核对版本和数据源权限");
            }
        }
        return identities;
    }

    private DbType type(String datasourceType, boolean source) {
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

    /** 实时向导只传业务表单，沿用整库任务的新增、暂存和修改接口。 */
    public DppEtlNewNodeSaveReqVO toTask(DppRealtimeSyncSaveReqVO form) {
        DppEtlNewNodeSaveReqVO task = BeanUtils.toBean(form, DppEtlNewNodeSaveReqVO.class);
        task.setId(Objects.toString(form.getId(), null));
        task.setType("5");
        task.setExecutionType("SERIAL_DISCARD");
        task.setRunMode("2");
        task.setCrontab("0 0 0 1 * ?");
        task.setLocations(Collections.singletonList(JSONObject.of("x", 0, "y", 0)));
        task.setDraftJson(JSONObject.of("type", "2", "formState", form).toJSONString());
        return task;
    }

    /** 通用整库入口同样只接受业务参数。丢弃客户端提交的连接、执行节点、主键和预检结果。 */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public DppEtlNewNodeSaveReqVO prepare(DppEtlNewNodeSaveReqVO request, boolean draftOnly) {
        DppRealtimeSyncSaveReqVO form;
        try {
            JSONObject draft = JSON.parseObject(request.getDraftJson());
            JSONObject state = draft == null ? null : draft.getJSONObject("formState");
            if (state == null && StringUtils.isNotBlank(request.getTaskDefinitionList())) {
                JSONArray nodes = JSON.parseArray(request.getTaskDefinitionList());
                JSONObject params = nodes.isEmpty() ? null : nodes.getJSONObject(0).getJSONObject("taskParams");
                state = params == null ? null : params.getJSONObject("businessConfig");
            }
            if (state == null) {
                throw new ServiceException("dpp.sync.form", "请填写完整的整库实时输入、输出和运行配置");
            }
            form = state.toJavaObject(DppRealtimeSyncSaveReqVO.class);
            form.setId(StringUtils.isBlank(request.getId()) ? null : Long.valueOf(request.getId()));
        } catch (JSONException | NumberFormatException e) {
            throw new ServiceException("dpp.sync.form", "请填写完整的整库实时输入、输出和运行配置");
        }
        if (StringUtils.isBlank(request.getName()) || request.getName().length() > 128
                || StringUtils.length(request.getDescription()) > 255 || !"1".equals(form.getProcessType())) {
            throw new ServiceException("dpp.sync.form", "请填写完整的整库实时输入、输出和运行配置");
        }
        form.setProjectId(request.getProjectId());
        form.setProjectCode(request.getProjectCode());
        form.setName(request.getName());
        form.setDescription(request.getDescription());
        form.setCatCode(request.getCatCode());
        form.setPersonCharge(request.getPersonCharge());
        form.setContactNumber(request.getContactNumber());
        DppEtlNewNodeSaveReqVO task = toTask(form);
        JSONObject draft = JSONObject.of("type", "2", "taskType", "SEATUNNEL", "origin", "7");
        if (draftOnly) {
            // 暂存允许未选库表，只核对已填写的数据源归属，不读外部元数据、不生成脚本。
            checkDraftEndpoint(form.getProjectId(), form.getSource(), true);
            checkDraftEndpoint(form.getProjectId(), form.getSink(), false);
            draft.put("formState", form);
        } else {
            plan(form, task);
        }
        if (form.getSource() != null && form.getSource().getConfig() != null) {
            draft.put("originDb", form.getSource().getConfig().getDatasourceName());
            draft.put("originType", form.getSource().getConfig().getDatasourceType());
        }
        if (form.getSink() != null && form.getSink().getConfig() != null) {
            draft.put("targetDb", form.getSink().getConfig().getDatasourceName());
            draft.put("targetType", form.getSink().getConfig().getDatasourceType());
        }
        task.setDraftJson(draft.toJSONString());
        return task;
    }

    private void checkDraftEndpoint(Long projectId, Endpoint<? extends Datasource> endpoint, boolean source) {
        if (endpoint == null || endpoint.getConfig() == null) {
            return;
        }
        Datasource config = endpoint.getConfig();
        RealtimeSyncConfig.prepareOptions(config);
        if (config.getDatasourceId() != null) {
            bind(endpoint, datasource(datasourceApi, projectId, config.getDatasourceId()), source);
        } else {
            // 新建弹窗仅选择数据库类型，尚未选择具体连接。
            config.setDatasourceName(null);
            endpoint.setConnectorId(StringUtils.isBlank(config.getDatasourceType()) ? null
                    : connectorId(type(config.getDatasourceType(), source)));
        }
    }

    public DppRealtimeSyncPlanRespVO preview(DppRealtimeSyncSaveReqVO request) {
        return plan(request, null);
    }

    /** 每次正式保存重新读取元数据，将本版本有效表固定到同一个 CDC Source。 */
    private DppRealtimeSyncPlanRespVO plan(DppRealtimeSyncSaveReqVO request, DppEtlNewNodeSaveReqVO task) {
        checkProject(request.getProjectId(), String.valueOf(request.getProjectCode()));
        if (!"1".equals(request.getProcessType()) || request.getSource() == null || request.getSink() == null
                || request.getSource().getConfig() == null || request.getSink().getConfig() == null || request.getRunConfig() == null) {
            throw new ServiceException("dpp.sync.form", "请填写完整的整库实时输入、输出和运行配置");
        }
        Source source = request.getSource().getConfig();
        Sink sink = request.getSink().getConfig();
        DaDatasourceRespDTO from = datasource(datasourceApi, request.getProjectId(), source.getDatasourceId());
        DaDatasourceRespDTO to = datasource(datasourceApi, request.getProjectId(), sink.getDatasourceId());
        DbType input = bind(request.getSource(), from, true);
        DbType output = bind(request.getSink(), to, false);
        String[] origin = scope(source.getDatabase(), from);
        String[] target = scope(sink.getTargetDatabase(), to);
        boolean all = "all".equals(source.getSyncScope());
        List<String> selected = source.getSelectedTables();
        if (!all) {
            if (!"selected".equals(source.getSyncScope()) || selected == null || selected.isEmpty()) {
                throw new ServiceException("dpp.sync.range", "指定表同步至少选择一张来源表");
            }
            for (String table : selected) {
                if (!DatabaseUtil.isSyncIdentifier(table)) {
                    throw new ServiceException("dpp.sync.collision", "表名不受支持或映射后重名，请检查 {0}", table);
                }
            }
        }
        RealtimeSyncConfig.validate(request, input, output);
        Map<String, DaSyncTableRespDTO> sources = metadata(request.getProjectId(), source.getDatasourceId(), origin, all ? null : selected);
        Map<String, List<String>> keys = new LinkedHashMap<>();
        if (all) {
            source.setSelectedTables(Collections.emptyList());
            sources.forEach((name, table) -> keys.put(name, table.getPrimaryKeys()));
        } else {
            for (String name : selected) {
                if (sources.get(name) != null) {
                    keys.put(name, sources.get(name).getPrimaryKeys());
                }
            }
            source.setSelectedTables(new ArrayList<>(keys.keySet()));
        }
        if (keys.isEmpty() || (!all && !keys.keySet().containsAll(selected))) {
            throw new ServiceException("dpp.sync.missing", "所选范围为空、来源表不存在或没有访问权限，请刷新表清单");
        }
        DppRealtimeSyncPlanRespVO plan = mapTables(keys, sink);
        plan.setId(request.getId());
        if (plan.getTables().isEmpty()) {
            if (task != null) {
                throw new ServiceException("dpp.sync.noKeys", "来源表均无主键，无法按主键写入，请调整同步范围");
            }
            return plan;
        }
        List<String> names = plan.getTables().stream().map(Table::getTargetTable).collect(Collectors.toList());
        boolean sameDatabase = (from.getId().equals(to.getId()) || (input == output && StringUtils.isNotBlank(from.getIp())
                && from.getIp().equalsIgnoreCase(to.getIp()) && Objects.equals(from.getPort(), to.getPort())))
                && StringUtils.equalsIgnoreCase(origin[0], target[0]) && StringUtils.equalsIgnoreCase(origin[1], target[1]);
        Set<String> readTables = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (sameDatabase) {
            readTables.addAll(keys.keySet());
        }
        if (sameDatabase && (all || names.stream().anyMatch(readTables::contains))) {
            throw new ServiceException("dpp.sync.loop", "目标表不能写回来源同步范围");
        }
        Map<String, DaSyncTableRespDTO> targets = metadata(request.getProjectId(), sink.getDatasourceId(), target, names);
        Map<String, String> overrides = new LinkedHashMap<>();
        for (Table table : plan.getTables()) {
            DaSyncTableRespDTO existing = targets.get(table.getTargetTable());
            if (existing == null && !"auto".equals(sink.getTableMode())) {
                throw new ServiceException("dpp.sync.target", "目标表不存在，请选择自动建表或检查目标表 {0}", table.getTargetTable());
            }
            if (existing != null && !existing.getPrimaryKeys().equals(table.getPrimaryKeys())) {
                throw new ServiceException("dpp.sync.key", "源表与目标表主键不一致，请检查 {0}", table.getTargetTable());
            }
            table.setCreateTable(existing == null);
            plan.getFieldMappings().put(table.getSourceTable(),
                    mapColumns(table, sources.get(table.getSourceTable()), existing, input, output));
            String split = source.getTableOverrides() == null ? null : source.getTableOverrides().get(table.getSourceTable());
            if ("initial".equals(source.getReadMode()) && StringUtils.isNotBlank(split)) {
                if (!table.getPrimaryKeys().contains(split)) {
                    throw new ServiceException("dpp.sync.split", "分片字段必须属于对应来源表主键");
                }
                overrides.put(table.getSourceTable(), split);
            }
        }
        if (task != null) {
            source.setTableOverrides(overrides);
            JSONObject params = RealtimeSyncConfig.parameters(request, plan, SOURCES.get(input), origin, target);
            JSONObject identities = JSONObject.of("projectId", request.getProjectId());
            identities.put(from.getId().toString(), identity(from));
            identities.put(to.getId().toString(), identity(to));
            params.put("syncDatasourceIdentity", identities);
            JSONObject node = JSONObject.of("componentType", "ALL_DB_SYNC", "taskType", "SEATUNNEL",
                    "name", task.getName(), "taskParams", params);
            task.setTaskDefinitionList(JSON.toJSONString(Collections.singletonList(node)));
        }
        return plan;
    }

    private DbType bind(Endpoint<? extends Datasource> endpoint, DaDatasourceRespDTO datasource, boolean source) {
        DbType type = type(datasource.getDatasourceType(), source);
        endpoint.getConfig().setDatasourceName(datasource.getDatasourceName());
        endpoint.getConfig().setDatasourceType(type.getDb());
        endpoint.setConnectorId(connectorId(type));
        return type;
    }

    private String connectorId(DbType type) {
        if (type == DbType.ORACLE || type == DbType.ORACLE_12C) {
            return "oracle";
        }
        return type == DbType.SQL_SERVER ? "sqlserver" : type.getDb().toLowerCase(Locale.ROOT);
    }

    private Map<String, DaSyncTableRespDTO> metadata(Long projectId, Long id, String[] scope, List<String> names) {
        try {
            return datasourceApi.getSyncTableMetadata(projectId, id, scope[0], scope[1], names);
        } catch (RuntimeException e) {
            throw new ServiceException("dpp.sync.metadata", "读取表及主键失败，请检查数据源连接、库和模式权限");
        }
    }

    /** 预检仅展示类型和约束，不返回默认值、注释或完整连接配置。 */
    static List<Column> mapColumns(Table table, DaSyncTableRespDTO source, DaSyncTableRespDTO existing,
                                   DbType input, DbType output) {
        DbDialect from = DialectFactory.getDialect(input);
        DbDialect to = DialectFactory.getDialect(output);
        Map<String, DbColumn> targets = new HashMap<>();
        if (existing != null) {
            existing.getColumns().forEach(column -> targets.put(column.getColName(), column));
        }
        Set<String> names = new HashSet<>();
        List<Column> result = new ArrayList<>();
        for (DbColumn column : source.getColumns()) {
            String name = column.getColName();
            if (StringUtils.isAnyBlank(name, column.getDataType()) || !names.add(name)) {
                throw new ServiceException("dpp.sync.metadata", "读取表及主键失败，请检查数据源连接、库和模式权限");
            }
            DbColumn target = targets.get(name);
            if (existing != null && (target == null || narrowsColumn(column, target))) {
                throw new ServiceException("dpp.sync.column", "目标字段缺失或容量不足，请检查 {0}.{1}", table.getTargetTable(), name);
            }
            String type = column.getDataType();
            if (existing != null) {
                type = target.getDataType();
            } else if (input != output) {
                DbColumn standard = from.toStandardColumn(column);
                type = to.getColumnType(to.fromStandardColumn(standard));
            }
            Column mapping = new Column();
            mapping.setName(name);
            mapping.setSourceType(column.getDataType());
            mapping.setTargetType(type);
            mapping.setLength(column.getDataLength());
            mapping.setPrecision(column.getDataPrecision());
            mapping.setScale(column.getDataScale());
            mapping.setNullable(column.getNullable());
            mapping.setPrimaryKey(table.getPrimaryKeys().contains(name));
            result.add(mapping);
        }
        if (!names.containsAll(table.getPrimaryKeys())) {
            throw new ServiceException("dpp.sync.metadata", "读取表及主键失败，请检查数据源连接、库和模式权限");
        }
        return result;
    }

    /** 只比较元数据明确给出的长度与精度，不能把浮点数位数当作十进制精度。 */
    private static boolean narrowsColumn(DbColumn source, DbColumn target) {
        if (Boolean.TRUE.equals(source.getNullable()) && Boolean.FALSE.equals(target.getNullable())) {
            return true;
        }
        String src = StringUtils.upperCase(source.getDataType(), Locale.ROOT);
        String dst = StringUtils.upperCase(target.getDataType(), Locale.ROOT);
        if (StringUtils.equalsAny(src, "CHAR", "VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2")
                && StringUtils.equalsAny(dst, "CHAR", "VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2")) {
            return size(source.getDataLength()) > size(target.getDataLength()) && size(target.getDataLength()) > 0;
        }
        if (StringUtils.equalsAny(src, "DECIMAL", "NUMERIC", "NUMBER")
                && StringUtils.equalsAny(dst, "DECIMAL", "NUMERIC", "NUMBER")) {
            long p = size(source.getDataPrecision()), q = size(target.getDataPrecision());
            long s = size(source.getDataScale()), t = size(target.getDataScale());
            return p > 0 && q > 0 && s >= 0 && t >= 0 && (t < s || q - t < p - s);
        }
        return false;
    }

    private static long size(String value) {
        return value != null && value.matches("[0-9]{1,12}") ? Long.parseLong(value) : -1;
    }

    static String[] scope(String value, DaDatasourceRespDTO datasource) {
        DbType type = DbType.getDbType(datasource.getDatasourceType());
        String[] parts = StringUtils.defaultString(value).split("\\.", -1);
        if (parts.length > 2 || !DatabaseUtil.isSyncIdentifier(parts[0])
                || (parts.length == 2 && !DatabaseUtil.isSyncIdentifier(parts[1]))) {
            throw new ServiceException("dpp.sync.scope", "请选择有效的数据库和模式");
        }
        boolean simple = type == DbType.MYSQL || type == DbType.TIDB || type == DbType.OCEAN_BASE || type == DbType.GBASE8A;
        if (simple && parts.length > 1) {
            throw new ServiceException("dpp.sync.scope", "请选择有效的数据库和模式");
        }
        String schema = parts.length == 2 ? parts[1] : null;
        if (!simple && schema == null) {
            if (type == DbType.SQL_SERVER) {
                schema = "dbo";
            } else if (type == DbType.POSTGRE_SQL || type == DbType.OPEN_GAUSS || type == DbType.KINGBASE8 || type == DbType.HIGHGO) {
                schema = "public";
            } else if (type == DbType.DB2) {
                DbQueryProperty property = datasource.getDbQueryProperty();
                schema = StringUtils.defaultIfBlank(property.getSid(), property.getUsername());
            } else {
                // Oracle 的一级选项表示属主，CDC 表路径的首段仍是数据库服务名。
                schema = parts[0];
                if (type == DbType.ORACLE || type == DbType.ORACLE_12C) {
                    parts[0] = datasource.getDbQueryProperty().getSid();
                }
            }
        }
        if (!DatabaseUtil.isSyncIdentifier(parts[0]) || (!simple && !DatabaseUtil.isSyncIdentifier(schema))) {
            throw new ServiceException("dpp.sync.scope", "请选择有效的数据库和模式");
        }
        return new String[]{parts[0], schema};
    }

    static DppRealtimeSyncPlanRespVO mapTables(Map<String, List<String>> keys, Sink sink) {
        DppRealtimeSyncPlanRespVO plan = new DppRealtimeSyncPlanRespVO();
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        String rule = sink.getNamingRule();
        String prefix = StringUtils.equalsAny(rule, "prefix", "both") ? sink.getPrefix() : "";
        String suffix = StringUtils.equalsAny(rule, "suffix", "both") ? sink.getSuffix() : "";
        if (!StringUtils.equalsAny(rule, "same", "prefix", "suffix", "both")
                || !StringUtils.equalsAny(sink.getCaseMode(), "KEEP", "LOWER", "UPPER")
                || (StringUtils.equalsAny(rule, "prefix", "both") && StringUtils.isBlank(prefix))
                || (StringUtils.equalsAny(rule, "suffix", "both") && StringUtils.isBlank(suffix))) {
            throw new ServiceException("dpp.sync.naming", "请检查目标表命名规则");
        }
        for (Map.Entry<String, List<String>> entry : keys.entrySet()) {
            String name = entry.getKey();
            if (entry.getValue().isEmpty()) {
                plan.getExcludedTables().add(name);
                plan.setExclusionReason("NO_PRIMARY_KEY");
                continue;
            }
            String base = "LOWER".equals(sink.getCaseMode()) ? name.toLowerCase(Locale.ROOT)
                    : "UPPER".equals(sink.getCaseMode()) ? name.toUpperCase(Locale.ROOT) : name;
            String target = prefix + base + suffix;
            if (!DatabaseUtil.isSyncIdentifier(name) || !DatabaseUtil.isSyncIdentifier(target)
                    || !names.add(target)) {
                throw new ServiceException("dpp.sync.collision", "表名不受支持或映射后重名，请检查 {0}", name);
            }
            Table table = new Table();
            table.setSourceTable(name);
            table.setTargetTable(target);
            table.setPrimaryKeys(entry.getValue());
            plan.getTables().add(table);
        }
        return plan;
    }
}
