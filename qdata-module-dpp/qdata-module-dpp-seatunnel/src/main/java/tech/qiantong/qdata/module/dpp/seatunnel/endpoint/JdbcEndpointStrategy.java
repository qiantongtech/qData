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

package tech.qiantong.qdata.module.dpp.seatunnel.endpoint;

import org.apache.seatunnel.common.constants.PluginType;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.JdbcUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 官方 Jdbc Source/Sink 的库表参数生成。
 *
 * <p>输入端：
 * <ul>
 *   <li>单表、全部字段：方言有官方 table_path 写法时生成 table_path，否则生成 {@code SELECT *} 查询；</li>
 *   <li>单表、部分字段：按方言引用规则生成 query，where_condition 拼接到查询末尾；</li>
 *   <li>整库同步（BATCH 多表）：生成官方 table_list，每个元素一个 table_path；</li>
 *   <li>显式 table_list 可同时指定多表读取的连接库，具体表和过滤条件沿用列表。</li>
 * </ul>
 * 输出端：数据集成写入选中的 database、table；整库同步只写 database，表名沿用上游表名（官方默认）；
 * 默认开启 generate_sink_sql，已填写 query 时保持用户设置。
 */
public class JdbcEndpointStrategy extends GenericEndpointStrategy {

    private static final String URL = "url";
    private static final String QUERY = "query";
    private static final String TABLE_PATH = "table_path";
    private static final String TABLE_LIST = "table_list";
    private static final String WHERE_CONDITION = "where_condition";
    private static final String DATABASE = "database";
    private static final String TABLE = "table";
    private static final String GENERATE_SINK_SQL = "generate_sink_sql";

    @Override
    public boolean supports(PluginDefinition plugin, PluginType pluginType) {
        return "Jdbc".equalsIgnoreCase(plugin.getName());
    }

    @Override
    public Map<String, Object> build(EndpointContext ctx) {
        PluginDefinition plugin = ctx.getPlugin();
        LinkedHashMap<String, Object> result = ctx.getConfig();
        PluginOptions.mergeConnection(plugin, result, ctx.getConnection());
        applyTableSelection(ctx, result);
        if (ctx.getPluginType() == PluginType.SINK) {
            // 整库页面直接提交 config.database，按最终目标库生成连接地址。
            String database = Objects.toString(result.get(DATABASE), "");
            String url = Objects.toString(result.get(URL), null);
            if (ctx.isReplica() && url != null && !database.isEmpty() && !database.contains("${")) {
                result.put(URL, JdbcUtils.replicaTargetUrl(url, database, result.get("compatible_mode")));
            } else if (!ctx.databases().isEmpty()
                    && JdbcDialectRule.fromUrl(url) == JdbcDialectRule.POSTGRES) {
                result.put(URL, postgresUrl(url, database));
            }
        }
        return result;
    }

    @Override
    protected void applyTableSelection(EndpointContext ctx, Map<String, Object> result) {
        if (ctx.databases().isEmpty() && ctx.tables().isEmpty()) {
            if (ctx.hasFieldSubset()) {
                throw new IllegalArgumentException("Jdbc 选择部分字段时需要同时选择库表");
            }
            return;
        }
        if (ctx.databases().size() > 1) {
            throw new IllegalArgumentException("Jdbc 每个任务只能选择一个数据库");
        }
        String database = ctx.databases().isEmpty() ? null : ctx.databases().get(0);
        if (ctx.getPluginType() == PluginType.SOURCE) {
            buildSource(ctx, result, database);
        } else {
            buildSink(ctx, result, dialect(result), database);
        }
    }

    private void buildSource(EndpointContext ctx, Map<String, Object> result, String database) {
        if (database != null && (ctx.isReplica() || ctx.getSceneMode() == SceneMode.MULTIPLE_TABLE)) {
            // 表路径可能只有 schema.table；逐表过滤 SQL 和分片读取都需要连到选中的库。
            String url = Objects.toString(result.get(URL), null);
            if (url != null && !database.isEmpty() && !database.contains("${")) {
                result.put(URL, JdbcUtils.replicaTargetUrl(url, database, result.get("compatible_mode")));
            }
            if (result.containsKey(TABLE_LIST) && ctx.tables().isEmpty() && !ctx.hasFieldSubset()
                    && !result.containsKey(QUERY) && !result.containsKey(TABLE_PATH)) {
                return;
            }
        }
        boolean explicit = result.containsKey(QUERY) || result.containsKey(TABLE_PATH) || result.containsKey(TABLE_LIST);
        if (explicit) {
            throw new IllegalArgumentException("Jdbc 输入端已在 config 中填写 query/table_path/table_list，"
                    + "不能同时通过 dataSourceOption 选择库表");
        }
        if (database == null) {
            throw new IllegalArgumentException("Jdbc 输入端选择表时需要指定数据库");
        }
        JdbcDialectRule dialect = dialect(result);
        List<String> tables = ctx.tables();
        if (ctx.isReplica()) {
            if (tables.isEmpty()) {
                throw new IllegalArgumentException("Jdbc 整库同步需要列出要同步的表（生成官方 table_list）；"
                        + "如需按正则匹配，请在 config 中填写 table_path 与 use_regex");
            }
            if (ctx.hasFieldSubset()) {
                throw new IllegalArgumentException("整库同步不支持按字段选择，请去掉 selectTableFields");
            }
            if (!dialect.supportsTablePath()) {
                throw new IllegalArgumentException("该 JDBC 方言在官方文档中没有 table_path 写法，"
                        + "无法生成 table_list；请在 config 中直接填写 table_list");
            }
            List<Object> tableList = new ArrayList<>();
            for (String table : tables) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put(TABLE_PATH, tablePath(dialect, database, table));
                tableList.add(item);
            }
            result.put(TABLE_LIST, tableList);
            if (result.containsKey(WHERE_CONDITION)) {
                throw new IllegalArgumentException("整库同步的 where_condition 需要按表填写在 table_list 中");
            }
            return;
        }
        if (tables.size() != 1) {
            throw new IllegalArgumentException("Jdbc 数据集成输入端必须选择且只能选择一张表");
        }
        String table = tables.get(0);
        if (!ctx.hasFieldSubset() && dialect.supportsTablePath()) {
            // 全部字段：使用官方 table_path，SeaTunnel 读取表元数据并自动切分。
            result.put(TABLE_PATH, tablePath(dialect, database, table));
            return;
        }
        String sql = selectSql(dialect, database, table,
                ctx.hasFieldSubset() ? ctx.getSelectTableFields().getTableFields() : null);
        Object where = result.remove(WHERE_CONDITION);
        if (where != null && !where.toString().trim().isEmpty()) {
            sql = sql + " " + where.toString().trim();
        }
        result.put(QUERY, sql);
        if (dialect == JdbcDialectRule.POSTGRES) {
            // PostgreSQL 查询只在 URL 中的数据库内执行，与原平台规则一致，改写为选中的数据库。
            result.put(URL, postgresUrl(result.get(URL).toString(), database));
        }
    }

    private void buildSink(EndpointContext ctx, Map<String, Object> result, JdbcDialectRule dialect,
                           String database) {
        if (database == null) {
            throw new IllegalArgumentException("Jdbc 输出端需要选择数据库");
        }
        if (!result.containsKey(QUERY)) {
            result.putIfAbsent(GENERATE_SINK_SQL, true);
        }
        PluginOptions.putGenerated(ctx.getPlugin(), result, DATABASE, database);
        List<String> tables = ctx.tables();
        if (ctx.isReplica()) {
            if (!tables.isEmpty()) {
                throw new IllegalArgumentException("Jdbc 整库同步输出端不选择具体表；目标表名默认与上游表名相同，"
                        + "需要改名时使用官方 TableRename 转换");
            }
            // 整库同步由 JdbcSinkFactory#resolveSinkTablePath 逐表读取上游表名。
            return;
        }
        if (tables.size() != 1) {
            throw new IllegalArgumentException("Jdbc 数据集成输出端必须选择且只能选择一张表");
        }
        String table = tables.get(0);
        if (dialect.requiresSchema() && !table.contains(".")) {
            throw new IllegalArgumentException("该数据库的表名需要写成 schema.table，实际为：" + table);
        }
        PluginOptions.putGenerated(ctx.getPlugin(), result, TABLE, table);
    }

    /**
     * 按官方文档的写法生成 table_path。
     */
    static String tablePath(JdbcDialectRule dialect, String database, String table) {
        switch (dialect.getPathStyle()) {
            case DATABASE_TABLE:
                if (table.contains(".")) {
                    throw new IllegalArgumentException("MySQL 类数据库的表名不包含 schema，实际为：" + table);
                }
                return database + "." + table;
            case DATABASE_SCHEMA_TABLE:
                requireSchema(table);
                return database + "." + table;
            case SCHEMA_TABLE:
                requireSchema(table);
                return table;
            default:
                throw new IllegalStateException("方言 " + dialect + " 没有对应的 table_path 写法");
        }
    }

    /**
     * 生成查询语句，字段及库表名按方言引用。
     */
    static String selectSql(JdbcDialectRule dialect, String database, String table, List<String> fields) {
        StringBuilder sql = new StringBuilder("SELECT ");
        if (fields == null) {
            sql.append('*');
        } else {
            for (int i = 0; i < fields.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(dialect.quote(fields.get(i)));
            }
        }
        sql.append(" FROM ");
        switch (dialect.getPathStyle()) {
            case DATABASE_TABLE:
            case QUERY_DATABASE_TABLE:
                if (table.contains(".")) {
                    throw new IllegalArgumentException("该数据库的表名不包含 schema，实际为：" + table);
                }
                sql.append(dialect.quote(database)).append('.').append(dialect.quote(table));
                break;
            case DATABASE_SCHEMA_TABLE:
                String[] parts = requireSchema(table);
                if (dialect == JdbcDialectRule.SQLSERVER) {
                    sql.append(dialect.quote(database)).append('.');
                }
                sql.append(dialect.quote(parts[0])).append('.').append(dialect.quote(parts[1]));
                break;
            default:
                String[] schemaTable = requireSchema(table);
                sql.append(dialect.quote(schemaTable[0])).append('.').append(dialect.quote(schemaTable[1]));
                break;
        }
        return sql.toString();
    }

    private static String[] requireSchema(String table) {
        String[] parts = table.split("\\.");
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            throw new IllegalArgumentException("该数据库的表名需要写成 schema.table，实际为：" + table);
        }
        return parts;
    }

    /**
     * 识别方言；OceanBase 按 compatible_mode 区分 MySQL 与 Oracle 模式。
     */
    private JdbcDialectRule dialect(Map<String, Object> config) {
        Object url = config.get(URL);
        JdbcDialectRule rule = JdbcDialectRule.fromUrl(url == null ? null : url.toString());
        if (rule == null) {
            throw new IllegalArgumentException("无法从 Jdbc url 识别方言：" + url
                    + "；请在 config 中直接填写 query 或 table_path，不使用 dataSourceOption");
        }
        Object compatibleMode = config.get("compatible_mode");
        if (url.toString().toLowerCase().startsWith("jdbc:oceanbase:") && compatibleMode != null
                && "oracle".equalsIgnoreCase(compatibleMode.toString())) {
            return JdbcDialectRule.ORACLE;
        }
        return rule;
    }

    /**
     * PostgreSQL 系查询只在 URL 指定的数据库内执行：选中库与 URL 不同时替换 URL 中的库名。
     */
    static String postgresUrl(String url, String database) {
        return JdbcUtils.replaceDatabase(url, database);
    }
}
