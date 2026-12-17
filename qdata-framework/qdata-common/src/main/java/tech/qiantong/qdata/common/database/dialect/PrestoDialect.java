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

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Presto(Trino) 分布式联邦查询引擎方言实现
 * 对齐 SapHanaDialect 统一代码规范，适配元数据、DDL、连接校验、类型映射
 *
 * @author: zhangyuguo
 * @create: 2026-08-03
 **/
@Slf4j
public class PrestoDialect extends AbstractDbDialect {

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.facebook.presto.jdbc.PrestoDriver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_DATE";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIME";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "UUID()";
        }
        return defaultValue;
    }

    private static String escapeSqlLiteral(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    // Presto SQL保留关键字
    private static final String[] PRESTO_RESERVED_WORDS = {
            "ALL", "ALTER", "AND", "ANY", "AS", "AT", "AVG", "BETWEEN", "BIGINT", "BINARY",
            "BOOLEAN", "BY", "CASE", "CAST", "CHAR", "CHECK", "COLUMN", "CONSTRAINT", "COUNT",
            "CREATE", "CURRENT_DATE", "CURRENT_SCHEMA", "CURRENT_TIME", "CURRENT_TIMESTAMP",
            "CURRENT_USER", "DATE", "DECIMAL", "DEFAULT", "DELETE", "DISTINCT", "DOUBLE",
            "DROP", "ELSE", "EXISTS", "FLOAT", "FOR", "FROM", "GROUP", "HAVING", "IF", "IN",
            "INSERT", "INT", "INTEGER", "IS", "JOIN", "KEY", "LIMIT", "MAX", "MIN", "NOT",
            "NULL", "ON", "OR", "ORDER", "PRIMARY", "REAL", "SCHEMA", "SELECT", "SMALLINT",
            "TABLE", "TIME", "TIMESTAMP", "UPDATE", "USER", "VARCHAR", "WHERE", "CATALOG"
    };

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String type = normalizeTypeName(column == null ? null : column.getDataType());
        switch (type) {
            case "CHAR":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "NVARCHAR":
                return toStandardColumn(column, "VARCHAR");
            case "TEXT":
            case "CLOB":
            case "NCLOB":
            case "LONGTEXT":
            case "XML":
                return toStandardColumn(column, "VARCHAR");
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
                return toStandardColumn(column, "INTEGER");
            case "BIGINT":
                return toStandardColumn(column, "BIGINT");
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                return toStandardColumn(column, "DECIMAL");
            case "FLOAT":
                return toStandardColumn(column, "REAL");
            case "DOUBLE":
            case "REAL":
                return toStandardColumn(column, "DOUBLE");
            case "BOOLEAN":
                return toStandardColumn(column, "BOOLEAN");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
                return toStandardColumn(column, "TIME");
            case "TIMESTAMP":
            case "SECONDDATE":
                return toStandardColumn(column, "TIMESTAMP");
            case "VARBINARY":
            case "BLOB":
                return toStandardColumn(column, "VARBINARY");
            case "JSON":
                return toStandardColumn(column, "JSON");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String columns(String dbName, String tableName) {
        // dbName = catalog.schema
        String[] catalogSchema = splitCatalogSchema(dbName);
        String catalog = catalogSchema[0];
        String schema = catalogSchema[1];
        return "SELECT " +
                "COLUMN_NAME AS COLNAME, " +
                "ORDINAL_POSITION AS COLPOSITION, " +
                "COLUMN_DEFAULT AS DATADEFAULT, " +
                "CASE WHEN IS_NULLABLE = 'YES' THEN 'Y' ELSE 'N' END AS NULLABLE, " +
                "DATA_TYPE AS DATATYPE, " +
                "CAST(NULL AS BIGINT) AS DATALENGTH, " +
                "CAST(NULL AS BIGINT) AS DATAPRECISION, " +
                "CAST(NULL AS BIGINT) AS DATASCALE, " +
                "0 AS COLKEY, " +
                "COMMENT AS COLCOMMENT " +
                "FROM " + informationSchema(catalog, "COLUMNS") + " " +
                "WHERE TABLE_SCHEMA = '" + escapeSqlLiteral(schema) + "' " +
                "AND TABLE_NAME = '" + escapeSqlLiteral(tableName) + "' " +
                "ORDER BY ORDINAL_POSITION ASC";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return columns(dbQueryProperty.getDbName(), tableName);
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String[] catalogSchema = splitCatalogSchema(dbQueryProperty.getDbName());
        String catalog = catalogSchema[0];
        String schema = catalogSchema[1];
        return "SELECT " +
                "TABLE_NAME AS TABLENAME, " +
                "COLUMN_NAME AS COLNAME, " +
                "ORDINAL_POSITION AS COLPOSITION, " +
                "COLUMN_DEFAULT AS DATADEFAULT, " +
                "CASE WHEN IS_NULLABLE = 'YES' THEN 'Y' ELSE 'N' END AS NULLABLE, " +
                "DATA_TYPE AS DATATYPE, " +
                "CAST(NULL AS BIGINT) AS DATALENGTH, " +
                "CAST(NULL AS BIGINT) AS DATAPRECISION, " +
                "CAST(NULL AS BIGINT) AS DATASCALE, " +
                "0 AS COLKEY, " +
                "COMMENT AS COLCOMMENT " +
                "FROM " + informationSchema(catalog, "COLUMNS") + " " +
                "WHERE TABLE_SCHEMA = '" + escapeSqlLiteral(schema) + "' " +
                "ORDER BY TABLE_NAME, ORDINAL_POSITION ASC";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        String[] catalogSchema = splitCatalogSchema(dbQueryProperty.getDbName());
        String catalog = catalogSchema[0];
        String schema = catalogSchema[1];
        return "SELECT COUNT(*) FROM " + informationSchema(catalog, "TABLES") + " " +
                "WHERE TABLE_SCHEMA = '" + escapeSqlLiteral(schema) + "' AND TABLE_NAME = '" + escapeSqlLiteral(tableName) + "'";
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        return getTableName(dbQueryProperty, tableName);
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return generatePrestoCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);
    }

    private List<String> generatePrestoCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();
        createSql.append("CREATE TABLE ").append(tableName).append(" (");

        for (DbColumn col : columns) {
            String colName = escapeReservedKeyword(col.getColName());
            createSql.append("\n  ").append(colName).append(" ");
            createSql.append(mapPrestoColumnType(col));

            if (!col.getNullable()) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                appendPrestoDefaultClause(createSql, col.getDataType(), col.getDataDefault());
            }
            createSql.append(",");
        }
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }
        createSql.append("\n)");
        sqlList.add(createSql.toString());

        // 表注释
        if (StringUtils.isNotEmpty(tableComment)) {
            String tableCmt = "COMMENT ON TABLE " + tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }
        // 字段注释
        for (DbColumn col : columns) {
            if (StringUtils.isNotEmpty(col.getColComment())) {
                String colName = escapeReservedKeyword(col.getColName());
                String colCmt = "COMMENT ON COLUMN " + tableName + "." + colName
                        + " IS '" + DatabaseUtil.escapeSingleQuotes(col.getColComment()) + "'";
                sqlList.add(colCmt);
            }
        }
        return sqlList;
    }

    private void appendPrestoDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(prestoDefaultExpression(dataType, defaultValue));
    }

    private String prestoDefaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isNumericDefault(def)
                || isPrestoFunctionDefault(def)) {
            return def;
        }
        if (isPrestoStringOrDateType(dataType)) {
            return "'" + DatabaseUtil.escapeSingleQuotes(def) + "'";
        }
        return def;
    }

    private String normalizeDefaultValue(String defaultValue) {
        String def = defaultValue == null ? "" : defaultValue.trim();
        while (def.length() >= 2 && def.startsWith("(") && def.endsWith(")")) {
            def = def.substring(1, def.length() - 1).trim();
        }
        return def;
    }

    private boolean isQuotedDefault(String defaultValue) {
        return defaultValue.length() >= 2 && defaultValue.startsWith("'") && defaultValue.endsWith("'");
    }

    private boolean isNumericDefault(String defaultValue) {
        return defaultValue.matches("^-?\\d+(\\.\\d+)?$");
    }

    private boolean isPrestoFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase(Locale.ROOT);
        return "CURRENT_TIMESTAMP".equals(def)
                || "CURRENT_DATE".equals(def)
                || "CURRENT_TIME".equals(def)
                || "SYSDATE".equals(def)
                || "SYSTIMESTAMP".equals(def)
                || "SYS_GUID".equals(def)
                || "NOW".equals(def)
                || "NULL".equals(def)
                || "TRUE".equals(def)
                || "FALSE".equals(def)
                || (def.endsWith(")") && def.contains("("));
    }

    private boolean isPrestoStringOrDateType(String dataType) {
        if (dataType == null) {
            return false;
        }
        String type = dataType.toUpperCase(Locale.ROOT);
        return type.contains("CHAR")
                || type.contains("VARCHAR")
                || type.contains("DATE")
                || type.contains("TIME");
    }

    private String mapPrestoColumnType(DbColumn col) {
        String type = col.getDataType();
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long precision = DatabaseUtil.getStringToLong(col.getDataPrecision());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());
        switch (type) {
            case "varchar":
            case "VARCHAR":
                return length != null ? "VARCHAR(" + length + ")" : "VARCHAR";
            case "CHAR":
                return length != null ? "CHAR(" + length + ")" : "CHAR";
            case "INT":
            case "INTEGER":
                return "INTEGER";
            case "BIGINT":
                return "BIGINT";
            case "SMALLINT":
                return "SMALLINT";
            case "TINYINT":
                return "TINYINT";
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                if (precision != null && scale != null) {
                    return "DECIMAL(" + precision + "," + scale + ")";
                }
                return "DECIMAL";
            case "FLOAT":
                return "REAL";
            case "DOUBLE":
            case "REAL":
                return "DOUBLE";
            case "DATE":
                return "DATE";
            case "DATETIME":
            case "TIMESTAMP":
                return "TIMESTAMP";
            case "TEXT":
            case "CLOB":
            case "NCLOB":
                return "VARCHAR";
            case "BLOB":
            case "VARBINARY":
                return "VARBINARY";
            case "BOOLEAN":
                return "BOOLEAN";
            case "JSON":
                return "JSON";
            default:
                return type;
        }
    }

    @Override
    public String tables(String dbName) {
        String[] catalogSchema = splitCatalogSchema(dbName);
        return prestoTablesSql(catalogSchema[0], catalogSchema[1], null, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        String[] catalogSchema = splitCatalogSchema(dbQueryProperty.getDbName());
        return prestoTablesSql(catalogSchema[0], catalogSchema[1], null, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView) {
        return tables(dbQueryProperty, includeView, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        String[] catalogSchema = splitCatalogSchema(dbQueryProperty.getDbName());
        return prestoTablesSql(catalogSchema[0], catalogSchema[1], null, includeView, includeColumnCount);
                }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        String[] catalogSchema = splitCatalogSchema(dbQueryProperty.getDbName());
        return prestoTablesSql(catalogSchema[0], catalogSchema[1], tableName, false);
    }

    private String prestoTablesSql(String catalog, String schema, String tableName, boolean includeView) {
        return prestoTablesSql(catalog, schema, tableName, includeView, false);
    }

    private String prestoTablesSql(String catalog, String schema, String tableName, boolean includeView, boolean includeColumnCount) {
        StringBuilder sql = new StringBuilder("SELECT TABLE_NAME AS TABLENAME, CAST(NULL AS VARCHAR) AS TABLECOMMENT");
        if (includeColumnCount) {
            // 通过同一 catalog 下的字段目录统计，按模式和表名关联。
            sql.append(", (SELECT COUNT(*) FROM ").append(informationSchema(catalog, "COLUMNS"))
                    .append(" cols WHERE cols.TABLE_CATALOG = tables.TABLE_CATALOG")
                    .append(" AND cols.TABLE_SCHEMA = tables.TABLE_SCHEMA AND cols.TABLE_NAME = tables.TABLE_NAME) AS COLUMNCOUNT");
        }
        if (includeView) {
            sql.append(", CASE WHEN TABLE_TYPE = 'VIEW' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE");
        }
        sql.append(" FROM ").append(informationSchema(catalog, "TABLES")).append(" tables")
                .append(" WHERE TABLE_SCHEMA = '").append(escapeSqlLiteral(schema)).append("'");
        if (tableName != null) {
            sql.append(" AND TABLE_NAME = '").append(escapeSqlLiteral(tableName)).append("'");
        }
        if (includeView) {
            sql.append(" AND TABLE_TYPE IN ('BASE TABLE', 'VIEW')");
        } else {
            sql.append(" AND TABLE_TYPE = 'BASE TABLE'");
        }
        sql.append(" ORDER BY TABLE_NAME");
        return sql.toString();
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + getTableName(dbQueryProperty, tableName);
        }
        String fields = columns.stream()
                .map(col -> escapeReservedKeyword(col.getColName()))
                .collect(Collectors.joining(", "));
        return "SELECT " + fields + " FROM " + getTableName(dbQueryProperty, tableName);
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        return quoteQualifiedTableNames(trimTrailingSemicolon(originalSql)) + " OFFSET " + offset + " LIMIT " + count;
    }

    @Override
    public String count(String sql) {
        return "SELECT COUNT(*) FROM ( " + quoteQualifiedTableNames(trimTrailingSemicolon(sql)) + " ) AS TEMP";
    }

    public String prepareQuerySql(String sql) {
        return quoteQualifiedTableNames(trimTrailingSemicolon(sql));
    }

    private String trimTrailingSemicolon(String sql) {
        if (sql == null) return "";
        String result = sql.trim();
        while (result.endsWith(";")) {
            result = result.substring(0, result.length() - 1).trim();
        }
        return result;
    }

    private String quoteQualifiedTableNames(String sql) {
        if (StringUtils.isBlank(sql)) return sql;
        Pattern pattern = Pattern.compile("(?i)\\b(FROM|JOIN|INTO|UPDATE)\\s+((?!\")[A-Za-z_][A-Za-z0-9_$]*\\.(?!\")[A-Za-z_][A-Za-z0-9_$]*\\.(?!\")[A-Za-z_][A-Za-z0-9_$]*)");
        Matcher matcher = pattern.matcher(sql);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String[] names = matcher.group(2).split("\\.", 3);
            String rep = matcher.group(1) + " "
                    + quoteIdentifier(names[0]) + "." + quoteIdentifier(names[1]) + "." + quoteIdentifier(names[2]);
            matcher.appendReplacement(result, Matcher.quoteReplacement(rep));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        // Presto无统一取表占用SQL，返回空实现
        return null;
    }

    @Override
    public String getDbName() {
        return "SELECT CURRENT_SCHEMA AS databaseName, CURRENT_CATALOG AS catalog FROM (SELECT 1)";
    }

    @Override
    public String getDbName(DbName dbName) {
        // dbName = null：代表首次查询根层级 Catalog
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            // system 是 Presto 内置管理 Catalog，不作为业务节点展示。
            return "SELECT CATALOG_NAME AS DBNAME, 1 AS TOTALLEVELS FROM system.information_schema.catalogs " +
                    "WHERE CATALOG_NAME <> 'system' ORDER BY DBNAME";
        } else if (level == 2) {
            // level=2 说明要查Schema，此时入参 dbName 就是父Catalog节点
            String catalog = dbName.getDbName();
            return "SELECT SCHEMA_NAME AS DBNAME, 2 AS TOTALLEVELS FROM " + quoteIdentifier(catalog) + ".information_schema.schemata " +
                    "WHERE SCHEMA_NAME NOT IN ('information_schema','system') ORDER BY DBNAME";
        }
        throw new UnsupportedOperationException("Presto only supports two-level namespace(Catalog->Schema)");
    }
/**
 * @param dbName 当前节点
 * @param parentCatalog 上层Catalog名称，level=2时必须传入
 */
    public String getDbName(DbName dbName, String parentCatalog) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            // 根节点复用相同的系统 Catalog 过滤规则。
            return getDbName(dbName);
        } else if (level == 2) {
            // 第二层：Schema，使用传入的parentCatalog代替getParentDbName()
            String catalog = parentCatalog;
            return "SELECT SCHEMA_NAME AS DBNAME, 2 AS TOTALLEVELS FROM " + quoteIdentifier(catalog) + ".information_schema.schemata " +
                    "WHERE SCHEMA_NAME NOT IN ('information_schema','system') ORDER BY DBNAME";
        }
        throw new UnsupportedOperationException("Presto only supports two-level namespace(Catalog->Schema)");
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
            entity.setDataScale(rs.getString("DATASCALE"));
            entity.setColKey("1".equals(rs.getString("COLKEY")));
            entity.setNullable("Y".equals(rs.getString("NULLABLE")));
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            return entity;
        };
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
        List<String> errors = new ArrayList<>();
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("^[A-Za-z0-9_]*$")) {
                errors.add("表名仅允许字母、数字、下划线");
            }
            if (tn.length() > 256) {
                errors.add("表名长度不能超过256字符");
            }
        }
        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("表注释不能为空");
        }
        if (columns == null || columns.isEmpty()) {
            errors.add("表至少需要一个字段");
        }
        return errors;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error("Presto数据库连接失败", e);
            throw new DataQueryException("Presto连接失败：" + e.getMessage());
        }
    }

    /**
     * Presto原生不支持Merge Into，仅Iceberg/Hudi连接器支持，此处抛异常
     */
    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        throw new DataQueryException("Presto默认连接器不支持Merge Upsert，请使用Iceberg/Hudi连接器");
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
        throw new DataQueryException("Presto默认连接器不支持Merge Upsert，请使用Iceberg/Hudi连接器");
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (org.springframework.util.StringUtils.isEmpty(url)) {
            throw new DataQueryException("无效数据库类型!");
        }
        String[] catalogSchema = splitCatalogSchema(property.getDbName());
        String catalog = catalogSchema[0];
        String schema = catalogSchema[1];

        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        url = url.replace("${catalog}", catalog);
        url = url.replace("${schema}", schema);
        return url;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "COMMENT ON TABLE " + fullTableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        String col = escapeReservedKeyword(colName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + col;
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        String colName = escapeReservedKeyword(column.getColName());
        String typeSql = mapPrestoColumnType(column);
        String alterSql = "ALTER TABLE " + fullTableName + " ALTER COLUMN " + colName + " TYPE " + typeSql;
        sqlList.add(alterSql);
        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        StringBuilder sql = new StringBuilder();
        String colName = escapeReservedKeyword(column.getColName());
        sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ").append(colName).append(" ");
        sql.append(mapPrestoColumnType(column));
        if (!column.getNullable()) {
            sql.append(" NOT NULL");
        }
        sqlList.add(sql.toString());

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + colName
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }
        return sqlList;
    }

    /**
     * Presto普通表无主键，直接清空主键
     */
    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        return new ArrayList<>();
    }

    @Override
    public String getColumnType(DbColumn column) {
        String fullType = mapPrestoColumnType(column);
        int idx = fullType.indexOf("(");
        return idx > 0 ? fullType.substring(0, idx) : fullType;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (StringUtils.isNotBlank(property.getDbName())) {
            String[] catalogSchema = splitCatalogSchema(property.getDbName());
            if (StringUtils.isBlank(catalogSchema[0])) {
                return quoteIdentifier(catalogSchema[1]) + "." + quoteIdentifier(tableName);
            }
            return quoteIdentifier(catalogSchema[0]) + "." + quoteIdentifier(catalogSchema[1]) + "." + quoteIdentifier(tableName);
        }
        return quoteIdentifier(tableName);
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "\"" + identifier + "\"";
    }

    public String escapeReservedKeyword(String colName) {
        if (StringUtils.isBlank(colName)) {
            return colName;
        }
        for (String word : PRESTO_RESERVED_WORDS) {
            if (word.equalsIgnoreCase(colName)) {
                return quoteIdentifier(colName);
            }
        }
        return quoteIdentifier(colName);
    }

    /**
     * 拆分 dbName = catalog.schema
     */
    private String[] splitCatalogSchema(String dbName) {
        if (StringUtils.isBlank(dbName)) {
            return new String[]{"", ""};
        }
        if (!dbName.contains(".")) {
            // 兼容只填写 Schema 的旧配置，使用 JDBC 当前 Catalog。
            return new String[]{"", dbName};
        }
        String[] arr = dbName.split("\\.", 2);
        return new String[]{arr[0], arr[1]};
    }

    private String informationSchema(String catalog, String objectName) {
        return StringUtils.isBlank(catalog)
                ? "information_schema." + objectName
                : quoteIdentifier(catalog) + ".information_schema." + objectName;
    }
}
