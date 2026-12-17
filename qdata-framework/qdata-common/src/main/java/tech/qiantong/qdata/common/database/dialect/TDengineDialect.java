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

package tech.qiantong.qdata.common.database.dialect;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:TDengine 方言
 * </p>
 *
 * @author: FXB
 * @create: 2026-05-13 14:27
 **/
@Slf4j
public class TDengineDialect extends AbstractDbDialect {

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.taosdata.jdbc.ws.WebSocketDriver";
    }

    /** 从 ins_topics.sql 保存的完整 CREATE TOPIC 语句中提取 AS SELECT/AS WITH 查询。 */
    private static final Pattern TOPIC_QUERY_PATTERN = Pattern.compile(
            "(?is)\\bAS\\s+(SELECT\\b.*|WITH\\b.*)$");

    /** 提取 AS STABLE 后面的稳定表名称，稳定表 Topic 具有固定字段结构。 */
    private static final Pattern TOPIC_STABLE_PATTERN = Pattern.compile(
            "(?is)\\bAS\\s+STABLE\\s+([^\\s;]+)\\s*$");

    @Override
    public String columns(String dbname, String tableName) {
        return "DESC " + dbname + "." + tableName;
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return columns(dbQueryProperty.getDbName(), tableName);
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM (" +
                "SELECT table_name AS tname FROM information_schema.ins_tables " +
                "WHERE db_name = '" + dbQueryProperty.getDbName() + "' AND table_name = '" + tableName + "' " +
                "UNION " +
                "SELECT stable_name AS tname FROM information_schema.ins_stables " +
                "WHERE db_name = '" + dbQueryProperty.getDbName() + "' AND stable_name = '" + tableName + "'" +
                ") t";
    }

    @Override
    public String tables(String dbName) {
        return "SELECT table_name AS `TABLENAME`, table_comment AS `TABLECOMMENT` " +
                "FROM information_schema.ins_tables WHERE db_name = '" + dbName + "' " +
                "UNION " +
                "SELECT stable_name AS `TABLENAME`, table_comment AS `TABLECOMMENT` " +
                "FROM information_schema.ins_stables WHERE db_name = '" + dbName + "'";
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", columns AS COLUMNCOUNT"
                : "";
        return "SELECT table_name AS `TABLENAME`, table_comment AS `TABLECOMMENT`" +
                columnCountSql +
                " FROM information_schema.ins_tables WHERE db_name = '" +
                dbQueryProperty.getDbName() +
                "' UNION SELECT stable_name AS `TABLENAME`, table_comment AS `TABLECOMMENT`" +
                columnCountSql +
                " FROM information_schema.ins_stables WHERE db_name = '" +
                dbQueryProperty.getDbName() +
                "'";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "table_name AS `TABLENAME`, " +
                "col_name AS `field`, " +
                "col_type AS `type`, " +
                "col_length AS `length`, " +
                "col_precision AS `precision`, " +
                "col_scale AS `scale`, " +
                "col_nullable AS `nullable`, " +
                "'' AS `note` " +
                "FROM information_schema.ins_columns " +
                "WHERE db_name = '" + dbQueryProperty.getDbName() + "' " +
                "ORDER BY table_name, col_name";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + dbQueryProperty.getDbName() + "." + tableName;
        }
        String fields = columns.stream().map(DbColumn::getColName).collect(Collectors.joining(", "));
        return "SELECT " + fields + " FROM " + dbQueryProperty.getDbName() + "." + tableName;
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (dbQueryProperty == null || dbQueryProperty.getDbName() == null || dbQueryProperty.getDbName().trim().isEmpty()) {
            return tableName;
        }
        if (tableName == null || tableName.trim().isEmpty()) {
            return tableName;
        }
        String dbName = dbQueryProperty.getDbName();
        String trimmedTableName = tableName.trim();
        if (trimmedTableName.startsWith(dbName + ".")) {
            return tableName;
        }
        return dbName + "." + tableName;
    }

    @Override
    public String getDbName() {
        return "SHOW DATABASES";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return getDbName();
        }
        throw new UnsupportedOperationException("TDengine only has one level");
    }

    @Override
    public RowMapper<DbName> firstLevelMapper(int level) {
        return (rs, rowNum) -> DbName.builder()
                .dbName(rs.getString(1))
                .level(1)
                .totalLevels(1)
                .children(null)
                .build();
    }

    public boolean isSystemDatabase(String dbName) {
        return "information_schema".equalsIgnoreCase(dbName)
                || "performance_schema".equalsIgnoreCase(dbName);
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            if (DatabaseUtil.hasColumn(rs, "TABLENAME")) {
                entity.setTableName(rs.getString("TABLENAME"));
            }
            entity.setColName(rs.getString("field"));
            String type = rs.getString("type");
            if (type != null && type.contains("(")) {
                int parenStart = type.indexOf('(');
                int parenEnd = type.indexOf(')', parenStart);
                if (parenEnd > parenStart) {
                    entity.setDataType(type.substring(0, parenStart));
                    String params = type.substring(parenStart + 1, parenEnd);
                    int commaIdx = params.indexOf(',');
                    if (commaIdx > 0) {
                        String precision = params.substring(0, commaIdx).trim();
                        entity.setDataLength(precision);
                        entity.setDataPrecision(precision);
                        entity.setDataScale(params.substring(commaIdx + 1).trim());
                    } else {
                        entity.setDataLength(params.trim());
                    }
                } else {
                    entity.setDataType(type);
                }
            } else {
                entity.setDataType(type);
            }
            if (entity.getDataLength() == null) {
                entity.setDataLength(rs.getString("length"));
            }
            if (DatabaseUtil.hasColumn(rs, "precision")) {
                String precision = rs.getString("precision");
                if (precision != null && !precision.trim().isEmpty()) {
                    entity.setDataPrecision(precision);
                }
            }
            if (DatabaseUtil.hasColumn(rs, "scale")) {
                String scale = rs.getString("scale");
                if (scale != null && !scale.trim().isEmpty()) {
                    entity.setDataScale(scale);
                }
            }
            String note = rs.getString("note");
            entity.setColKey(false);
            if (DatabaseUtil.hasColumn(rs, "nullable")) {
                String nullable = rs.getString("nullable");
                entity.setNullable(parseNullable(nullable, entity.getDataType(), note));
            } else {
                entity.setNullable(parseNullable(null, entity.getDataType(), note));
            }
            entity.setColPosition(rowNum);
            entity.setDataDefault(null);
            entity.setColComment(note);
            return entity;
        };
    }

    private Boolean parseNullable(String nullable, String dataType, String note) {
        if (nullable != null && !nullable.trim().isEmpty()) {
            return "1".equals(nullable)
                    || "true".equalsIgnoreCase(nullable)
                    || "YES".equalsIgnoreCase(nullable);
        }
        if ("TAG".equalsIgnoreCase(note)) {
            return true;
        }
        return !"TIMESTAMP".equalsIgnoreCase(dataType);
    }

    @Override
    public RowMapper<DbTable> tableMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbTable entity = new DbTable();
            entity.setTableName(rs.getString("TABLENAME"));
            entity.setTableComment(rs.getString("TABLECOMMENT"));
            // 未开启统计时结果集没有该列；SQL NULL 不能映射成零。
            if (DatabaseUtil.hasColumn(rs, "COLUMNCOUNT")) {
                int columnCount = rs.getInt("COLUMNCOUNT");
                entity.setColumnCount(rs.wasNull() ? null : columnCount);
            }
            return entity;
        };
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        String jdbcUrl = trainToJdbcUrl(dbQueryProperty);
        try (Connection conn = DriverManager.getConnection(jdbcUrl, dbQueryProperty.getUsername(), dbQueryProperty.getPassword())) {
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error("数据库连接失败", e);
            throw new DataQueryException("数据库连接失败,稍后重试");
        }
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return "INSERT INTO " + tableName + " (" + tableFieldName + ") VALUES (" + tableFieldValue + ")";
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return property.getDbName() + "." + tableName;
    }

    /**
     * 查询 TDengine 3.x 中已经创建的 TMQ Topic。
     *
     * <p>Topic 属于 TDengine 特有对象，因此查询系统表、字段名标准化、名称过滤和数量限制
     * 都由方言统一处理，业务模块不需要感知 {@code information_schema.ins_topics} 的结构。</p>
     *
     * @param connection TDengine JDBC 连接，连接生命周期由调用方管理
     * @param topicName Topic 名称过滤条件，为空时查询全部
     * @param limit 最大返回数量，小于 0 或为 {@code null} 时不限制
     * @return 标准化后的 Topic 信息，包含 topicName、dbName 和 sql
     */
    public List<Map<String, Object>> getTopics(Connection connection, String topicName, Long limit) {
        List<Map<String, Object>> topics = queryTopics(connection);
        long maxSize = limit == null || limit < 0 ? Long.MAX_VALUE : limit;
        return topics.stream()
                .filter(topic -> StringUtils.isBlank(topicName)
                        || StringUtils.containsIgnoreCase(String.valueOf(topic.get("topicName")), topicName))
                // schema 仅供方言内部解析字段使用，Topic 列表接口保持原有返回结构。
                .map(this::toPublicTopic)
                .limit(maxSize)
                .collect(Collectors.toList());
    }

    /**
     * 获取 TDengine Topic 查询结果的固定字段结构。
     *
     * <p>不再使用通用数据库常见的 {@code SELECT * FROM (query) WHERE 1=0} 包装方式，
     * 避免 TDengine 对派生表语法兼容不一致。优先直接读取 PreparedStatement 元数据；
     * 驱动无法在执行前提供元数据时，再执行原始 Topic 查询并限制最多返回一行。</p>
     *
     * @param connection TDengine JDBC 连接，连接生命周期由调用方管理
     * @param topicName Topic 名称
     * @return Topic 输出字段
     */
    public List<DbColumn> getTopicColumns(Connection connection, String topicName) {
        if (StringUtils.isBlank(topicName)) {
            throw new DataQueryException("Topic 名称不能为空");
        }

        Map<String, Object> topic = queryTopics(connection).stream()
                .filter(item -> topicName.equalsIgnoreCase(String.valueOf(item.get("topicName"))))
                .findFirst()
                .orElseThrow(() -> new DataQueryException("未找到 TDengine Topic：" + topicName));

        List<DbColumn> schemaColumns = parseTopicSchema((String) topic.get("schema"), topicName);
        if (!schemaColumns.isEmpty()) {
            // TDengine 3.x 已在 ins_topics.schema 中保存 Topic 固定输出结构，无需执行业务查询。
            return schemaColumns;
        }

        String topicSql = normalizeTopicSql(
                (String) topic.get("sql"), (String) topic.get("dbName"), topicName);
        return getQueryColumns(connection, topicName, topicSql);
    }

    /** 查询并标准化 TDengine 系统表中的 Topic 信息。 */
    private List<Map<String, Object>> queryTopics(Connection connection) {
        if (connection == null) {
            throw new DataQueryException("TDengine 数据库连接不能为空");
        }

        String sql = "SELECT topic_name, db_name, sql, schema FROM information_schema.ins_topics";
        List<Map<String, Object>> topics = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Map<String, Object> topic = new LinkedHashMap<>();
                // 使用列序号读取，避免不同 TDengine JDBC 驱动返回的字段名大小写不一致。
                topic.put("topicName", resultSet.getString(1));
                topic.put("dbName", resultSet.getString(2));
                topic.put("sql", resultSet.getString(3));
                topic.put("schema", resultSet.getString(4));
                topics.add(topic);
            }
            return topics;
        } catch (SQLException e) {
            log.error("查询 TDengine TMQ Topic 失败", e);
            throw new DataQueryException("查询 TDengine TMQ Topic 失败：" + e.getMessage(), e);
        }
    }

    /** Topic 列表只对外返回页面需要的基础信息。 */
    private Map<String, Object> toPublicTopic(Map<String, Object> source) {
        Map<String, Object> topic = new LinkedHashMap<>();
        topic.put("topicName", source.get("topicName"));
        topic.put("dbName", source.get("dbName"));
        topic.put("sql", source.get("sql"));
        return topic;
    }

    /**
     * 解析 TDengine 3.x 在 information_schema.ins_topics.schema 中保存的字段结构。
     * schema 示例：[{"name":"ts","type":"TIMESTAMP","length":8}]。
     */
    private List<DbColumn> parseTopicSchema(String schema, String topicName) {
        if (StringUtils.isBlank(schema)) {
            return new ArrayList<>();
        }
        try {
            JSONArray fields = JSON.parseArray(schema);
            List<DbColumn> columns = new ArrayList<>();
            for (int i = 0; i < fields.size(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String columnName = field.getString("name");
                if (StringUtils.isBlank(columnName)) {
                    continue;
                }
                columns.add(DbColumn.builder()
                        .colName(columnName)
                        .dataType(StringUtils.defaultIfBlank(field.getString("type"), "VARCHAR"))
                        .dataLength(field.getString("length"))
                        .dataPrecision(field.getString("precision"))
                        .dataScale(field.getString("scale"))
                        .colKey(false)
                        .nullable(true)
                        .colPosition(i + 1)
                        .build());
            }
            return columns;
        } catch (Exception e) {
            log.error("解析 TDengine Topic schema 失败，topic={}, schema={}", topicName, schema, e);
            throw new DataQueryException(
                    "解析 TDengine Topic 字段结构失败，Topic：" + topicName + "，原因：" + e.getMessage(), e);
        }
    }

    /**
     * 将 ins_topics.sql 标准化为能够返回固定字段结构的查询。
     *
     * <p>TDengine 3.x 可能保存完整的 {@code CREATE TOPIC ... AS SELECT ...}，
     * 也可能直接保存 SELECT；稳定表 Topic 则转换为稳定表查询。数据库级 Topic
     * 可以包含多种表结构，无法映射为单张 Flink 表，因此不在这里转换。</p>
     */
    private String normalizeTopicSql(String topicSql, String dbName, String topicName) {
        if (StringUtils.isBlank(topicSql)) {
            throw new DataQueryException("TDengine Topic 不包含可解析的固定查询结构：" + topicName);
        }
        String normalizedSql = topicSql.trim().replaceFirst(";\\s*$", "");
        if (StringUtils.startsWithIgnoreCase(normalizedSql, "SELECT")
                || StringUtils.startsWithIgnoreCase(normalizedSql, "WITH")) {
            return normalizedSql;
        }

        Matcher queryMatcher = TOPIC_QUERY_PATTERN.matcher(normalizedSql);
        if (queryMatcher.find()) {
            // ins_topics.sql 保存完整 CREATE TOPIC 语句时，只执行 AS 后面的查询部分。
            return queryMatcher.group(1).trim();
        }

        Matcher stableMatcher = TOPIC_STABLE_PATTERN.matcher(normalizedSql);
        if (stableMatcher.find()) {
            String stableName = stableMatcher.group(1).trim();
            if (!stableName.contains(".") && StringUtils.isNotBlank(dbName)) {
                stableName = dbName + "." + stableName;
            }
            return "SELECT * FROM " + stableName;
        }

        if (StringUtils.containsIgnoreCase(normalizedSql, "AS DATABASE")) {
            throw new DataQueryException(
                    "当前 TDengine Topic 为数据库级 Topic，包含的表结构不固定，暂不能作为 Flink 表输入：" + topicName);
        }
        throw new DataQueryException("无法识别 TDengine Topic 的创建定义：" + topicName);
    }

    /**
     * 当旧版本 TDengine 未提供 ins_topics.schema 时，尝试通过 JDBC 在执行前读取查询元数据。
     * 不执行原始 Topic 查询，避免许可证限制或意外扫描历史数据。
     */
    private List<DbColumn> getQueryColumns(Connection connection, String topicName, String topicSql) {
        try (PreparedStatement statement = connection.prepareStatement(topicSql)) {
            ResultSetMetaData metadata = statement.getMetaData();
            if (metadata != null) {
                return convertColumns(metadata);
            }
        } catch (SQLException e) {
            log.debug("TDengine JDBC 无法在执行查询前获取 Topic 元数据，topic={}", topicName, e);
        }
        throw new DataQueryException(
                "当前 TDengine Topic 未提供可解析的 schema，且 JDBC 驱动无法在不执行查询的情况下获取字段：" + topicName);
    }

    /** 将 JDBC 查询结果元数据转换为 common 层统一的字段对象。 */
    private List<DbColumn> convertColumns(ResultSetMetaData metadata) throws SQLException {
        List<DbColumn> columns = new ArrayList<>();
        for (int i = 1; i <= metadata.getColumnCount(); i++) {
            String columnName = StringUtils.defaultIfBlank(metadata.getColumnLabel(i), metadata.getColumnName(i));
            columns.add(DbColumn.builder()
                    .colName(columnName)
                    .dataType(metadata.getColumnTypeName(i))
                    .dataLength(String.valueOf(metadata.getColumnDisplaySize(i)))
                    .dataPrecision(String.valueOf(metadata.getPrecision(i)))
                    .dataScale(String.valueOf(metadata.getScale(i)))
                    .colKey(false)
                    .nullable(metadata.isNullable(i) == ResultSetMetaData.columnNullable)
                    .colPosition(i)
                    .build());
        }
        return columns;
    }

}
