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

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;

import java.sql.ResultSet;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <P>
 * StarRocks 方言
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-20 15:03
 **/
public class StarRocksDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // PRI 标记主键或唯一键列，沿用现有目录隔离条件。
        return "SELECT TABLE_NAME AS TABLENAME, COLUMN_NAME AS COLNAME " +
                "FROM information_schema.columns WHERE TABLE_SCHEMA = :dbName " +
                catalogCondition(property) +
                " AND TABLE_NAME IN (:tableNames) AND COLUMN_KEY = 'PRI' " +
                "ORDER BY TABLE_NAME, ORDINAL_POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.starrocks.cj.jdbc.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_DATE()";
        }
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_DATE()";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP()";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "UUID()";
        }
        return defaultValue;
    }

    private static final int MAX_VARCHAR_LENGTH = 1048576;
    private static final Set<String> RESERVED_WORDS = new HashSet<>(Arrays.asList(
            "SELECT", "FROM", "WHERE", "GROUP", "ORDER", "BY", "TABLE", "KEY", "PRIMARY", "UNIQUE",
            "DUPLICATE", "CREATE", "ALTER", "DROP", "INSERT", "UPDATE", "DELETE", "VALUES"
    ));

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
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            if (DatabaseUtil.hasColumn(rs, "TABLENAME")) {
                entity.setTableName(rs.getString("TABLENAME"));
            }
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(rs.getString("DATATYPE"));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataPrecision(rs.getString("DATAPRECISION"));
            if (rs.getString("DATAPRECISION") != null) {
                entity.setDataLength(rs.getString("DATAPRECISION"));
            }
            entity.setDataScale(rs.getString("DATASCALE"));
            entity.setColKey("1".equals(rs.getString("COLKEY")));
            entity.setNullable("YES".equals(rs.getString("NULLABLE")));
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            return entity;
        };
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "select column_name AS COLNAME" +
                ", ordinal_position AS COLPOSITION" +
                ", column_default AS DATADEFAULT" +
                ", is_nullable AS NULLABLE" +
                ", data_type AS DATATYPE" +
                ", character_maximum_length AS DATALENGTH" +
                ", numeric_precision AS DATAPRECISION" +
                ", numeric_scale AS DATASCALE" +
                ", (CASE COLUMN_KEY WHEN 'PRI' THEN 1 ELSE 0 END) AS COLKEY" +
                ", column_comment AS COLCOMMENT " +
                "from information_schema.columns" +
                " where table_schema = '" + dbQueryProperty.getDbName() + "'" +
                catalogCondition(dbQueryProperty) +
                " and table_name = '" + tableName + "' order by ordinal_position ";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "select table_name AS TABLENAME" +
                ", column_name AS COLNAME" +
                ", ordinal_position AS COLPOSITION" +
                ", column_default AS DATADEFAULT" +
                ", is_nullable AS NULLABLE" +
                ", data_type AS DATATYPE" +
                ", character_maximum_length AS DATALENGTH" +
                ", numeric_precision AS DATAPRECISION" +
                ", numeric_scale AS DATASCALE" +
                ", (CASE COLUMN_KEY WHEN 'PRI' THEN 1 ELSE 0 END) AS COLKEY" +
                ", column_comment AS COLCOMMENT " +
                "from information_schema.columns" +
                " where table_schema = '" + dbQueryProperty.getDbName() + "'" +
                catalogCondition(dbQueryProperty) +
                " order by table_name, ordinal_position ";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '" + dbQueryProperty.getDbName() +
                "'" + catalogCondition(dbQueryProperty) +
                " AND table_name = '" + tableName + "' AND table_type = 'BASE TABLE';";
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();
        if (StringUtils.isBlank(tableName)) {
            errors.add("表名不能为空");
        } else if (!tableName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            errors.add("表名 " + tableName + " 不符合 StarRocks 规范");
        }
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn column : columns) {
                if (StringUtils.isBlank(column.getColName())) {
                    errors.add("存在空字段名");
                } else if (!column.getColName().matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                    errors.add("字段名 " + column.getColName() + " 不符合 StarRocks 规范");
                }
                if (StringUtils.isBlank(column.getDataType())) {
                    errors.add("字段 " + column.getColName() + " 的数据类型不能为空");
                }
            }
        }
        return errors.isEmpty() ? null : errors;
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView) {
        return tables(dbQueryProperty, includeView, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 仅在启用统计时查询字段目录，并按数据源配置限制目录范围。
        String columnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM information_schema.columns cols WHERE cols.table_schema = " +
                        "tables.table_schema AND cols.table_name = tables.table_name" +
                        catalogCondition(dbQueryProperty, "cols.table_catalog") + ") AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM information_schema.tables tables where table_schema = '" +
                    DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName()) +
                    "'" +
                    catalogCondition(dbQueryProperty) +
                    " AND table_type = 'BASE TABLE'";
        }

        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN table_type = 'VIEW' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM " +
                "information_schema.tables " +
                "tables WHERE table_schema = '" +
                DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName()) +
                "'" +
                catalogCondition(dbQueryProperty) +
                " AND table_type IN ('BASE TABLE', 'VIEW') ORDER BY table_name";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT FROM information_schema.tables where table_schema = '" +
                dbQueryProperty.getDbName() + "'" + catalogCondition(dbQueryProperty) +
                " AND table_type = 'BASE TABLE' AND table_name = '" + tableName + "'";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }
        String fields = columns.stream()
                .map(column -> escapeReservedKeyword(column.getColName()))
                .collect(Collectors.joining(", "));
        return "SELECT " + fields + " FROM " + dbQueryProperty.getDbName() + "." + tableName;
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "INSERT INTO {tableName} ({tableFieldName}) values({tableFieldValue}) ON DUPLICATE KEY UPDATE {setValue}";
        return StringUtils
                .replace(sql, "{tableName}", tableName)
                .replace("{tableFieldName}", tableFieldName)
                .replace("{tableFieldValue}", tableFieldValue)
                .replace("{setValue}", setValue);
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
        tableName = getTableName(writerProperty, tableName);
        List<String> valueHolders = new ArrayList<>(column.size());
        for (int i = 0; i < column.size(); i++) {
            valueHolders.add("?");
        }
        List<String> quotedColumns = column.stream().map(this::quoteIdentifier).collect(Collectors.toList());
        String writeDataSqlTemplate = new StringBuilder()
                .append("INSERT INTO %s (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(")")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        List<DbColumn> columns = orderKeyColumnsFirst(dbColumnList);
        List<String> keys = columns.stream()
                .filter(column -> Boolean.TRUE.equals(column.getColKey()))
                .map(DbColumn::getColName)
                .collect(Collectors.toList());

        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE IF NOT EXISTS ").append(getTableName(dbQueryProperty, tableName)).append(" (\n");
        for (int i = 0; i < columns.size(); i++) {
            sql.append("  ").append(buildColumnDefinition(columns.get(i)));
            sql.append(i < columns.size() - 1 ? ",\n" : "\n");
        }
        sql.append(") ENGINE=OLAP\n");
        if (!keys.isEmpty()) {
            sql.append("PRIMARY KEY (").append(joinQuotedColumns(keys)).append(")\n");
        } else if (!columns.isEmpty()) {
            sql.append("DUPLICATE KEY (").append(quoteIdentifier(columns.get(0).getColName())).append(")\n");
        }
        if (StringUtils.isNotEmpty(tableComment)) {
            sql.append("COMMENT '").append(DatabaseUtil.escapeSingleQuotes(tableComment)).append("'\n");
        }
        String hashColumn = keys.isEmpty() ? columns.get(0).getColName() : keys.get(0);
        sql.append("DISTRIBUTED BY HASH(").append(quoteIdentifier(hashColumn)).append(") BUCKETS 10\n");
        sql.append("PROPERTIES (\"replication_num\" = \"1\")");
        sqlList.add(sql.toString());
        return sqlList;
    }

    @Override
    public String getDbName() {
        return "SELECT DATABASE() AS \"databaseName\"";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        // 当前 Catalog 下仅展示数据库层级，查询别名与默认映射器保持一致。
        if (level == 1) {
            return "SELECT schema_name AS DBNAME, 1 AS TOTALLEVELS " +
                    "FROM information_schema.schemata " +
                    "WHERE schema_name NOT IN ('information_schema', 'sys','_statistics_')";
        }
        throw new UnsupportedOperationException("StarRocks 仅支持数据库层级查询");
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        return "ALTER TABLE " + getTableName(dbQueryProperty, tableName) + " MODIFY COMMENT '" +
                DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        return "ALTER TABLE " + getTableName(dbQueryProperty, tableName) + " DROP COLUMN " + escapeReservedKeyword(colName);
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        sqlList.add("ALTER TABLE " + getTableName(dbQueryProperty, tableName) + " MODIFY COLUMN " + buildColumnDefinition(column));
        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        sqlList.add("ALTER TABLE " + getTableName(dbQueryProperty, tableName) + " ADD COLUMN " + buildColumnDefinition(column));
        return sqlList;
    }

    @Override
    public String getColumnType(DbColumn column) {
        return mapColumnType(column);
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "`" + identifier + "`";
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (org.springframework.util.StringUtils.isEmpty(url)) {
            throw new DataQueryException("无效数据库类型!");
        }
        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        url = url.replace("${dbName}", property.getDbName());
        //判断是否开启ssl
        if (checkUseSSL(property)) {
            url = url.replace("useSSL=false", "useSSL=true");
            JSONObject sslConfig = (JSONObject) property.getDatasourceConfig().get("sslConfig");
            String trustCertificateKeyStoreUrl = sslConfig.getString("trustCertificateKeyStoreUrl");
            if (StringUtils.indexOf(trustCertificateKeyStoreUrl, "file:") == -1) {
                trustCertificateKeyStoreUrl = "file:" + trustCertificateKeyStoreUrl;
            }
            StringBuilder urlStrBuilder = new StringBuilder(url);
            urlStrBuilder.append("&requireSSL=true")
                    .append("&verifyServerCertificate=true")
                    .append("&trustCertificateKeyStoreUrl=")
                    .append(trustCertificateKeyStoreUrl)
                    .append("&trustCertificateKeyStorePassword=")
                    .append(sslConfig.getString("trustCertificateKeyStorePassword"));
            url = urlStrBuilder.toString();
        }
        return url;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        Map<String, Object> config = property.getDatasourceConfig();
        if (config != null && config.containsKey("catalogName") && StringUtils.isNotBlank(String.valueOf(config.get("catalogName")))) {
            return quoteIdentifier(String.valueOf(config.get("catalogName"))) + "." + quoteIdentifier(property.getDbName()) + "." + quoteIdentifier(tableName);
        }
        return quoteIdentifier(property.getDbName()) + "." + quoteIdentifier(tableName);
    }

    private List<DbColumn> orderKeyColumnsFirst(List<DbColumn> columns) {
        List<DbColumn> ordered = new ArrayList<>();
        List<DbColumn> nonKeys = new ArrayList<>();
        for (DbColumn column : columns) {
            if (Boolean.TRUE.equals(column.getColKey())) {
                ordered.add(column);
            } else {
                nonKeys.add(column);
            }
        }
        ordered.addAll(nonKeys);
        return ordered;
    }

    private String catalogCondition(DbQueryProperty dbQueryProperty) {
        return catalogCondition(dbQueryProperty, "table_catalog");
    }

    private String catalogCondition(DbQueryProperty dbQueryProperty, String catalogColumn) {
        if (dbQueryProperty == null || dbQueryProperty.getDatasourceConfig() == null) {
            return "";
        }
        Object catalogName = dbQueryProperty.getDatasourceConfig().get("catalogName");
        if (catalogName == null || StringUtils.isBlank(String.valueOf(catalogName))) {
            return "";
        }
        return " AND " + catalogColumn + " = '" + DatabaseUtil.escapeSingleQuotes(String.valueOf(catalogName)) + "'";
    }

    private String buildColumnDefinition(DbColumn column) {
        StringBuilder sql = new StringBuilder();
        sql.append(quoteIdentifier(column.getColName())).append(" ").append(mapColumnType(column));
        if (Boolean.TRUE.equals(column.getColKey()) || !Boolean.TRUE.equals(column.getNullable())) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDefault(column.getDataDefault(), column.getDataType()));
        }
        if (StringUtils.isNotEmpty(column.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
        }
        return sql.toString();
    }

    private String mapColumnType(DbColumn column) {
        if (column == null || StringUtils.isBlank(column.getDataType())) {
            return "VARCHAR(255)";
        }
        String type = normalizeTypeName(column.getDataType());
        switch (type) {
            case "TINYINT":
                return "TINYINT";
            case "SMALLINT":
                return "SMALLINT";
            case "INT":
            case "INTEGER":
                return "INT";
            case "BIGINT":
                return "BIGINT";
            case "LARGEINT":
                return "LARGEINT";
            case "FLOAT":
            case "REAL":
                return "FLOAT";
            case "DOUBLE":
                return "DOUBLE";
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                return decimalType(column.getDataLength(), column.getDataScale());
            case "DATE":
                return "DATE";
            case "DATETIME":
            case "TIMESTAMP":
                return "DATETIME";
            case "BOOLEAN":
            case "BOOL":
            case "BIT":
                return "BOOLEAN";
            case "CHAR":
                return "CHAR(" + parseInt(column.getDataLength(), 1) + ")";
            case "VARCHAR":
            case "VARCHAR2":
                return varcharType(column.getDataLength());
            case "TEXT":
            case "CLOB":
            case "JSON":
                return "STRING";
            default:
                return varcharType(column.getDataLength());
        }
    }

    private String wrapDefault(String defaultValue, String dataType) {
        String value = defaultValue.trim();
        String upper = value.toUpperCase(Locale.ROOT);
        if ("NULL".equals(upper) || upper.startsWith("CURRENT_") || "NOW()".equals(upper)
                || isDefaultFunctionExpression(value)) {
            return value;
        }
        if (value.startsWith("'") && value.endsWith("'")) {
            return value;
        }
        return "'" + DatabaseUtil.escapeSingleQuotes(value) + "'";
    }

    private boolean isNumericType(String dataType) {
        String type = normalizeTypeName(dataType);
        return type.contains("INT") || type.contains("DECIMAL") || type.contains("NUMERIC") ||
                type.contains("NUMBER") || type.contains(" ") || type.contains("DOUBLE");
    }

    private String decimalType(String length, String scale) {
        int precision = parseInt(length, 18);
        int scaleValue = parseInt(scale, 0);
        if (precision > 38) {
            precision = 38;
        }
        if (scaleValue < 0) {
            scaleValue = 0;
        }
        if (precision < scaleValue) {
            precision = scaleValue + 1;
        }
        return "DECIMAL(" + precision + "," + scaleValue + ")";
    }

    private String varcharType(String length) {
        int varcharLength = parseInt(length, 255);
        if (varcharLength <= 0 || varcharLength > MAX_VARCHAR_LENGTH) {
            return "STRING";
        }
        return "VARCHAR(" + varcharLength + ")";
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String escapeReservedKeyword(String colName) {
        if (colName == null) {
            return null;
        }
        if (RESERVED_WORDS.contains(colName.toUpperCase(Locale.ROOT))) {
            return quoteIdentifier(colName);
        }
        return colName;
    }

    private String joinQuotedColumns(List<String> columns) {
        return columns.stream().map(this::quoteIdentifier).collect(Collectors.joining(", "));
    }
}
