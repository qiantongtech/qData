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

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.KingbaseColumnTypeEnum;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Kingbase8 数据库方言
 *
 * @author QianTongDC
 * @date 2024-02-08
 */
public class Kingbase8Dialect extends AbstractDbDialect {

    @Override
    public String metadataSchema(Connection connection, DbQueryProperty property)
            throws SQLException {
        String schema = property.getSid();
        return schema == null || schema.isEmpty() ? connection.getSchema() : schema;
    }

    @Override
    public String quoteNamespace(String name) {
        return quoteHyphenatedNamespace(name, "\"", "\"");
    }


    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 按联合主键数组中的位置排序，保留约束定义顺序。
        return "SELECT t.relname AS TABLENAME, a.attname AS COLNAME " +
                "FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid " +
                "JOIN pg_namespace n ON n.oid = t.relnamespace " +
                "JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = ANY(c.conkey) " +
                "WHERE c.contype = 'p' AND n.nspname = COALESCE(NULLIF(:sid, ''), 'public') " +
                "AND t.relname IN (:tableNames) " +
                "ORDER BY t.relname, array_position(c.conkey, a.attnum)";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.kingbase8.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)
                || "SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "gen_random_uuid()";
        }
        return defaultValue;
    }

    private static final String DEFAULT_SCHEMA = "public";

    private static void appendDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(defaultExpression(dataType, defaultValue));
    }

    private static String defaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isNumericDefault(def)
                || isKeywordOrFunctionDefault(def)) {
            return def;
        }
        if (isStringOrTemporalType(dataType)) {
            return "'" + DatabaseUtil.escapeSingleQuotes(def) + "'";
        }
        return def;
    }

    private static String normalizeDefaultValue(String defaultValue) {
        String def = defaultValue == null ? "" : defaultValue.trim();
        while (def.length() >= 2 && def.startsWith("(") && def.endsWith(")")) {
            def = def.substring(1, def.length() - 1).trim();
        }
        return def;
    }

    private static boolean isQuotedDefault(String defaultValue) {
        return defaultValue.length() >= 2 && defaultValue.startsWith("'") && defaultValue.endsWith("'");
    }

    private static boolean isNumericDefault(String defaultValue) {
        return defaultValue.matches("^-?\\d+(\\.\\d+)?$");
    }

    private static boolean isKeywordOrFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase(Locale.ROOT);
        return "CURRENT_TIMESTAMP".equals(def)
                || "CURRENT_DATE".equals(def)
                || "CURRENT_TIME".equals(def)
                || "LOCALTIME".equals(def)
                || "LOCALTIMESTAMP".equals(def)
                || "NOW()".equals(def)
                || "UUID()".equals(def)
                || "NULL".equals(def)
                || "TRUE".equals(def)
                || "FALSE".equals(def)
                || (def.endsWith(")") && def.contains("("));
    }

    private static boolean isStringOrTemporalType(String dataType) {
        String type = dataType == null ? "" : dataType.trim().toUpperCase(Locale.ROOT);
        return type.contains("CHAR")
                || type.contains("TEXT")
                || type.contains("CLOB")
                || type.contains("STRING")
                || type.contains("DATE")
                || type.contains("TIME");
    }

    private static String resolveSchema(DbQueryProperty dbQueryProperty) {
        if (dbQueryProperty == null || StringUtils.isBlank(dbQueryProperty.getSid())) {
            return DEFAULT_SCHEMA;
        }
        String sid = dbQueryProperty.getSid().trim();
        if (!sid.matches("[a-zA-Z_][a-zA-Z0-9_-]*")) {
            return DEFAULT_SCHEMA;
        }
        return sid;
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String type = normalizeTypeName(column == null ? null : column.getDataType());
        DbColumn standardColumn = toStandardColumn(column, KingbaseColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
        if (StringUtils.equals(KingbaseColumnTypeEnum.BOOL.getType(), type)) {
            standardColumn.setDataLength("5");
        }
        return standardColumn;
    }

    @Override
    public String columns(String dbName, String tableName) {
        return "SELECT a.attname AS COLNAME,  " +
                " CASE " +
                "        WHEN t.typname = 'int2' THEN 'SMALLINT' " +
                "        WHEN t.typname = 'int4' THEN 'INTEGER' " +
                "        WHEN t.typname = 'int8' THEN 'BIGINT' " +
                "        WHEN t.typname = 'float4' THEN 'REAL' " +
                "        WHEN t.typname = 'float8' THEN 'DOUBLE PRECISION' " +
                "        WHEN t.typname = 'varchar' THEN 'VARCHAR' " +
                "        WHEN t.typname = 'bpchar' THEN 'CHAR' " +
                "        WHEN t.typname = 'text' THEN 'TEXT' " +
                "        ELSE t.typname  " +
                "    END AS DATATYPE," +
                "CASE WHEN t.typname IN ('varchar', 'char','bpchar',  'text') THEN a.atttypmod - 4 ELSE a.attlen END AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal', 'float4', 'float8') THEN (a.atttypmod - 4) >> 16 ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal', 'float4', 'float8') THEN (a.atttypmod - 4) & 65535 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT," +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "WHERE (SELECT current_database()) =  '" + dbName + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  '" + "public" + "' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        String schema = resolveSchema(dbQueryProperty);
        return "SELECT a.attname AS COLNAME," +
                " CASE " +
                "        WHEN t.typname = 'int2' THEN 'SMALLINT' " +
                "        WHEN t.typname = 'int4' THEN 'INTEGER' " +
                "        WHEN t.typname = 'int8' THEN 'BIGINT' " +
                "        WHEN t.typname = 'float4' THEN 'REAL' " +
                "        WHEN t.typname = 'float8' THEN 'DOUBLE PRECISION' " +
                "        WHEN t.typname = 'varchar' THEN 'VARCHAR' " +
                "        WHEN t.typname = 'bpchar' THEN 'CHAR' " +
                "        WHEN t.typname = 'text' THEN 'TEXT' " +
                "        ELSE t.typname  " +
                "    END AS DATATYPE," +
                "CASE WHEN t.typname IN ('varchar', 'char', 'bpchar', 'text') THEN a.atttypmod - 4 ELSE a.attlen END AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal', 'float4', 'float8') THEN (a.atttypmod - 4) >> 16 ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal', 'float4', 'float8') THEN (a.atttypmod - 4) & 65535 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT," +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "WHERE (SELECT current_database()) =  '" + dbQueryProperty.getDbName() + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  '" + schema + "' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }


    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String schema = resolveSchema(dbQueryProperty);
        return "SELECT " +
                "c.relname AS TABLENAME, " +                       // ★ 新增
                "a.attname AS COLNAME, " +
                "CASE " +
                "  WHEN t.typname = 'int2' THEN 'SMALLINT' " +
                "  WHEN t.typname = 'int4' THEN 'INTEGER' " +
                "  WHEN t.typname = 'int8' THEN 'BIGINT' " +
                "  WHEN t.typname = 'float4' THEN 'REAL' " +
                "  WHEN t.typname = 'float8' THEN 'DOUBLE PRECISION' " +
                "  WHEN t.typname = 'varchar' THEN 'VARCHAR' " +
                "  WHEN t.typname = 'bpchar' THEN 'CHAR' " +
                "  WHEN t.typname = 'text' THEN 'TEXT' " +
                "  ELSE t.typname " +
                "END AS DATATYPE, " +
                "CASE " +
                "  WHEN t.typname IN ('varchar','char','bpchar','text') THEN a.atttypmod - 4 " +
                "  ELSE a.attlen " +
                "END AS DATALENGTH, " +
                "CASE " +
                "  WHEN t.typname IN ('numeric','decimal','float4','float8') THEN (a.atttypmod - 4) >> 16 " +
                "  ELSE NULL " +
                "END AS DATAPRECISION, " +
                "CASE " +
                "  WHEN t.typname IN ('numeric','decimal','float4','float8') THEN (a.atttypmod - 4) & 65535 " +
                "  ELSE NULL " +
                "END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, " +
                "a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT, " +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con " +
                "  ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d " +
                "  ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "WHERE c.relnamespace = ( " +
                "  SELECT oid FROM pg_namespace WHERE nspname = '" + schema + "' " +
                ") " +
                "AND a.attnum > 0 " +                               // 过滤系统列
                "ORDER BY c.relname, a.attnum";
    }


    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        return quoteNamespace(resolveSchema(dbQueryProperty)) + "." + tableName;
    }


    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        String schema = resolveSchema(dbQueryProperty);
        return "SELECT COUNT(1) FROM pg_tables "
                + "WHERE schemaname = '" + schema + "' "
                + "  AND tablename = '" + tableName + "'";
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = generateKingbaseCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);

        return sqlList;
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                errors.add("表名 " + tn + " 不符合 KingbaseES 规范（需字母或下划线开头，仅含字母/数字/下划线）");
            }
            if (tn.length() > 63) {
                errors.add("表名长度不能超过63个字符");
            }
        }

        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("建议填写表注释");
        }

        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn c : columns) {
                if (c.getColName() == null || c.getColName().trim().isEmpty()) {
                    errors.add("存在空字段名");
                } else if (!c.getColName().matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                    errors.add("字段名 " + c.getColName() + " 不符合 KingbaseES 规范");
                }
                if (c.getDataType() == null || c.getDataType().trim().isEmpty()) {
                    errors.add("字段 " + c.getColName() + " 的数据类型不能为空");
                }
            }
        }
        return errors.isEmpty() ? null : errors;
    }

    private List<String> generateKingbaseCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();
        for (DbColumn col : columns) {
            createSql.append("\n  ").append(quoteIdentifier(col.getColName())).append(" ");
            createSql.append(mapKingbaseColumnType(col));

            if (!col.getNullable()) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                appendDefaultClause(createSql, col.getDataType(), col.getDataDefault());
            }
            if (col.getColKey()) {
                pkList.add(col.getColName());
            }
            createSql.append(",");
        }
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }
        if (!pkList.isEmpty()) {
            createSql.append(",\n  PRIMARY KEY(");
            for (String pk : pkList) {
                createSql.append(quoteIdentifier(pk)).append(",");
            }
            createSql.deleteCharAt(createSql.length() - 1);
            createSql.append(")");
        }
        createSql.append("\n)");
        sqlList.add(createSql.toString());

        if (StringUtils.isNotEmpty(tableComment)) {
            String tableCmt = "COMMENT ON TABLE " + tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }
        for (DbColumn col : columns) {
            if (StringUtils.isNotEmpty(col.getColComment())) {
                String colCmt = "COMMENT ON COLUMN " + tableName + "." + quoteIdentifier(col.getColName())
                        + " IS '" + DatabaseUtil.escapeSingleQuotes(col.getColComment()) + "'";
                sqlList.add(colCmt);
            }
        }
        return sqlList;
    }


    private static boolean isStringTypeSwitchDEFAULT(String columnType) {
        switch (columnType) {
            case "VARCHAR":
            case "VARCHAR2":
            case "CHAR":
            case "CLOB":
            case "TEXT":
                return true;
            default:
                return false;
        }
    }

    private static String mapKingbaseColumnType(DbColumn col) {
        // 类似 Oracle
        String type = col.getDataType().toUpperCase(Locale.ROOT);
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());

        switch (type) {
            case "VARCHAR":
            case "VARCHAR2":
                if (length == null || length < 1) {
                    return "VARCHAR";
                }
                return "VARCHAR(" + (length != null ? length : 255) + ")";
            case "CHAR":
                return "CHAR(" + (length != null ? length : 1) + ")";
            case "TEXT":
                return "TEXT";
            case "CLOB":
                return "CLOB";
            case "NCLOB":
                return "NCLOB";
            case "TINYINT":
                return "TINYINT";
            case "SMALLINT":
                return "SMALLINT";
            case "INT":
            case "INTEGER":
                return "INTEGER";
            case "BIGINT":
                return "BIGINT";
            case "DECIMAL":
                return "DECIMAL(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "NUMERIC":
                return "NUMERIC(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "NUMBER":
                return "NUMBER(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "FLOAT":
                return "REAL";
            case "REAL":
                return "REAL";
            case "DOUBLE PRECISION":
                return "DOUBLE PRECISION";
            case "BOOL":
                return "BOOL";
            case "BOOLEAN":
                return "BOOLEAN";
            case "JSON":
                return "JSON";
            case "DATE":
                return "DATE";
            case "DATETIME":
                return "TIMESTAMP";
            default:
                return type;
        }
    }


    @Override
    public String tables(String dbName) {
        return "SELECT " +
                "    c.relname AS TABLENAME, " +
                "    d.description AS TABLECOMMENT " +
                "FROM " +
                "    pg_class c " +
                " LEFT JOIN " +
                "    pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "    c.relkind = 'r' " +
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" + "public" + "') " +
                "    AND (SELECT current_database()) = '" + dbName + "' " +
                "ORDER BY " +
                "    c.relname;";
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
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM pg_attribute attr WHERE attr.attrelid = c.oid AND attr.attnum > 0 " +
                        "AND NOT attr.attisdropped) AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            String schema = resolveSchema(dbQueryProperty);
            String database = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName());
            return "SELECT     c.relname AS TABLENAME,     d.description AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM     pg_class c  LEFT JOIN     pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                    "WHERE     " +
                    "c.relkind = 'r'     AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" +
                    schema +
                    "')     AND (SELECT current_database()) = '" +
                    database +
                    "' ORDER BY     c.relname;";
        }

        String schema = resolveSchema(dbQueryProperty);
        String database = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName());
        return "SELECT c.relname AS TABLENAME, d.description AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN c.relkind = 'v' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM pg_class c JOIN " +
                "pg_namespace n " +
                "ON n.oid = c.relnamespace LEFT JOIN pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "c.relkind IN ('r', 'p', 'v') AND n.nspname = '" +
                schema +
                "' AND (SELECT current_database()) = '" +
                database +
                "' ORDER BY c.relname;";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty,String tableName) {
        String schema = resolveSchema(dbQueryProperty);
        return "SELECT " +
                "    c.relname AS TABLENAME, " +
                "    d.description AS TABLECOMMENT " +
                "FROM " +
                "    pg_class c " +
                " LEFT JOIN " +
                "    pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "    c.relkind = 'r' " +
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" + schema + "') " +
                "    AND (SELECT current_database()) = '" + dbQueryProperty.getDbName() + "' " +
                "    AND c.relname = '" + tableName + "' " +
                "ORDER BY " +
                "    c.relname;";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // 如果没有传入字段，则默认使用 * 查询所有字段
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }

        // 根据传入的 DbColumn 列表获取所有字段名，并用逗号分隔
        String fields = columns.stream()
                .map(DbColumn::getColName)
                .collect(Collectors.joining(", "));

        // 构造最终的 SQL 查询语句
        return "SELECT " + fields + " FROM " + buildTableNameByDbType(dbQueryProperty, tableName);
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        return originalSql + " LIMIT " + count + " OFFSET " + offset;
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT (pg_database_size('" + dbName + "') / 1024 / 1024) AS used_size_mb";
    }

    @Override
    public String getDbName() {
        return "SELECT current_database()";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return "SELECT datname AS DBNAME, 2 AS TOTALLEVELS " +
                    "FROM pg_database WHERE datistemplate = false ORDER BY DBNAME";
        } else if (level == 2) {
            // 兼容 PostgreSQL 与金仓系统保留前缀，避免 LIKE 中的下划线误匹配业务模式。
            // 必须先用 dbName 重建连接，再执行：
            return "SELECT schema_name AS DBNAME, 2 AS TOTALLEVELS " +
                    "FROM information_schema.schemata " +
                    "WHERE LEFT(schema_name, 3) <> 'pg_' " +
                    "AND LEFT(schema_name, 4) <> 'sys_' " +
                    "AND schema_name <> 'information_schema' " +
                    "ORDER BY DBNAME";
        }
        throw new UnsupportedOperationException("仅支持 level=1/2");
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "MERGE INTO {tableName} USING (SELECT COUNT(1) count FROM {tableName}  WHERE {where}) c ON (c.count > 0) WHEN MATCHED THEN UPDATE SET {setValue} WHERE {where} WHEN NOT MATCHED THEN INSERT ({tableFieldName}) VALUES ({tableFieldValue})";
        sql = StringUtils
                .replace(sql, "{tableName}", tableName)
                .replace("{where}", where)
                .replace("{tableFieldName}", tableFieldName)
                .replace("{tableFieldValue}", tableFieldValue)
                .replace("{setValue}", setValue);
        return sql;
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
        tableName = getTableName(writerProperty, tableName);
        List<String> valueHolders = new ArrayList<>(column.size());
        List<String> quotedColumns = new ArrayList<>(column.size());
        for (String col : column) {
            valueHolders.add("?");
            quotedColumns.add(quoteIdentifier(col));
        }

        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(") ON CONFLICT (")
                .append(selectedColumns.stream().map(this::quoteIdentifier).collect(Collectors.joining(",")))
                .append(") ");

        List<String> updateColumns = column.stream()
                .filter(col -> !selectedColumns.contains(col))
                .map(col -> quoteIdentifier(col) + " = EXCLUDED." + quoteIdentifier(col))
                .collect(Collectors.toList());
        if (updateColumns.isEmpty()) {
            sql.append("DO NOTHING");
        } else {
            sql.append("DO UPDATE SET ").append(StringUtils.join(updateColumns, ","));
        }
        return sql.toString();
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
            entity.setColKey("t".equals(rs.getString("COLKEY")));
            entity.setNullable("t".equals(rs.getString("NULLABLE")));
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
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteIdentifier(resolveSchema(property)) + "." + quoteIdentifier(tableName);
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "COMMENT ON TABLE " + fullTableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    // ... existing code ...
    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + quoteIdentifier(colName);
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        String quotedColumnName = quoteIdentifier(column.getColName());

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ALTER COLUMN ");
        sql.append(quotedColumnName).append(" TYPE ");
        sql.append(mapKingbaseColumnType(column));
        sqlList.add(sql.toString());

        if (!column.getNullable()) {
            sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quotedColumnName + " SET NOT NULL");
        } else {
            sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quotedColumnName + " DROP NOT NULL");
        }

        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quotedColumnName
                    + " SET DEFAULT " + defaultExpression(column.getDataType(), column.getDataDefault()));
        } else {
            sqlList.add("ALTER TABLE " + fullTableName + " ALTER COLUMN " + quotedColumnName + " DROP DEFAULT");
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quotedColumnName
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        String quotedColumnName = quoteIdentifier(column.getColName());

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(quotedColumnName).append(" ");
            sql.append(mapKingbaseColumnType(column));

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, column.getDataType(), column.getDataDefault());
            }

            sqlList.add(sql.toString());

            sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ")
                    .append(quoteIdentifier("PK_" + tableName + "_" + column.getColName()));
            sql.append(" PRIMARY KEY (").append(quotedColumnName).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(quotedColumnName).append(" ");
            sql.append(mapKingbaseColumnType(column));

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, column.getDataType(), column.getDataDefault());
            }

            sqlList.add(sql.toString());
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quotedColumnName
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }
}
