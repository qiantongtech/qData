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
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.utils.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Postgre 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class PostgreDialect extends AbstractDbDialect {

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
        return "org.postgresql.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)
                || "SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_DATE";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIME";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "gen_random_uuid()";
        }
        return defaultValue;
    }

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

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String dataType = column == null ? null : column.getDataType();
        // 保留精度参数后的数组标记与时区限定词，避免被基础类型名称截断。
        String type = normalizeTypeName(dataType == null ? null : dataType.replaceAll("\\([^)]*\\)", ""));
        if (type.endsWith("[]") || type.endsWith(" ARRAY")) {
            return toStandardColumn(column, "TEXT");
        }
        if (type.startsWith("INTERVAL ")) {
            type = "INTERVAL";
        }
        switch (type) {
            case "CHAR":
            case "CHARACTER":
            case "BPCHAR":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "CHARACTER VARYING":
            case "CHAR VARYING":
            case "NAME":
                return toStandardColumn(column, "VARCHAR2");
            case "TEXT":
            case "XML":
                return toStandardColumn(column, "TEXT");
            case "SMALLINT":
            case "INT2":
            case "INT4":
            case "INT8":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "SERIAL":
            case "SERIAL2":
            case "SERIAL4":
            case "SERIAL8":
            case "BIGSERIAL":
            case "SMALLSERIAL":
            case "NUMERIC":
            case "DECIMAL":
            case "MONEY":
            case "DEC":
            case "OID":
            case "XID":
            case "CID":
                return toStandardColumn(column, "NUMBER");
            case "REAL":
            case "FLOAT4":
                return toStandardColumn(column, "FLOAT");
            case "DOUBLE PRECISION":
            case "FLOAT8":
            case "FLOAT":
                return toStandardColumn(column, "DOUBLE");
            case "BOOLEAN":
            case "BOOL":
                return toStandardColumn(column, "TINYINT");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
            case "TIMETZ":
            case "TIME WITHOUT TIME ZONE":
            case "TIME WITH TIME ZONE":
                return toStandardColumn(column, "TIMESTAMP");
            case "TIMESTAMP":
            case "TIMESTAMP WITHOUT TIME ZONE":
            case "TIMESTAMP WITH TIME ZONE":
            case "TIMESTAMPTZ":
                return toStandardColumn(column, "DATETIME");
            case "BYTEA":
                return toStandardColumn(column, "BLOB");
            case "JSON":
            case "JSONB":
                return toStandardColumn(column, "TEXT");
            case "UUID":
            case "BIT":
            case "VARBIT":
            case "BIT VARYING":
            case "INET":
            case "CIDR":
            case "MACADDR":
            case "MACADDR8":
            case "INTERVAL":
                return toStandardColumn(column, "VARCHAR2");
            // JDBC 可返回下划线开头的内置数组类型名，复杂类型在模型中按文本承接。
            case "_BOOL":
            case "_INT2":
            case "_INT4":
            case "_INT8":
            case "_FLOAT4":
            case "_FLOAT8":
            case "_NUMERIC":
            case "_BPCHAR":
            case "_VARCHAR":
            case "_TEXT":
            case "_DATE":
            case "_TIME":
            case "_TIMETZ":
            case "_TIMESTAMP":
            case "_TIMESTAMPTZ":
            case "_UUID":
            case "_JSON":
            case "_JSONB":
            case "_BYTEA":
            case "_BIT":
            case "_VARBIT":
            case "_INTERVAL":
            case "_MONEY":
            case "_OID":
            case "_INET":
            case "_CIDR":
            case "_MACADDR":
            case "_MACADDR8":
            case "_XML":
            case "_NAME":
            case "INT4RANGE":
            case "INT8RANGE":
            case "NUMRANGE":
            case "DATERANGE":
            case "TSRANGE":
            case "TSTZRANGE":
            case "INT4MULTIRANGE":
            case "INT8MULTIRANGE":
            case "NUMMULTIRANGE":
            case "DATEMULTIRANGE":
            case "TSMULTIRANGE":
            case "TSTZMULTIRANGE":
            case "TSVECTOR":
            case "TSQUERY":
            case "POINT":
            case "LINE":
            case "LSEG":
            case "BOX":
            case "PATH":
            case "POLYGON":
            case "CIRCLE":
                return toStandardColumn(column, "TEXT");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String columns(String dbName, String tableName) {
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
                "COALESCE(isc.character_maximum_length, isc.numeric_precision, isc.datetime_precision, NULLIF(a.attlen, -1)) AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_precision ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_scale WHEN t.typname IN ('float4', 'float8') THEN 0 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT," +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "LEFT JOIN information_schema.columns isc ON isc.table_schema = 'public' AND isc.table_name = c.relname AND isc.column_name = a.attname " +
                "WHERE (SELECT current_database()) =  '" + dbName + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  'public' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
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
                "COALESCE(isc.character_maximum_length, isc.numeric_precision, isc.datetime_precision, NULLIF(a.attlen, -1)) AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_precision ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_scale WHEN t.typname IN ('float4', 'float8') THEN 0 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT," +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "LEFT JOIN information_schema.columns isc ON isc.table_schema = '" + dbQueryProperty.getSid() + "' AND isc.table_name = c.relname AND isc.column_name = a.attname " +
                "WHERE (SELECT current_database()) =  '" + dbQueryProperty.getDbName() + "'  " +
                "AND c.relname =  '" + tableName + "'  " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname =  '" + dbQueryProperty.getSid() + "' ) " +
                "AND a.attnum > 0 " +  // 过滤掉系统隐藏列
                "ORDER BY a.attnum";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM pg_catalog.pg_tables WHERE schemaname = '" + dbQueryProperty.getSid() + "' AND tablename = '" + tableName + "';";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String schemaName = StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "public");
        return "SELECT " +
                "c.relname AS TABLENAME, " +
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
                "COALESCE(isc.character_maximum_length, isc.numeric_precision, isc.datetime_precision, NULLIF(a.attlen, -1)) AS DATALENGTH, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_precision ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN t.typname IN ('numeric', 'decimal') THEN isc.numeric_scale WHEN t.typname IN ('float4', 'float8') THEN 0 ELSE NULL END AS DATASCALE, " +
                "CASE WHEN con.contype = 'p' THEN TRUE ELSE FALSE END AS COLKEY, " +
                "NOT a.attnotnull AS NULLABLE, " +
                "a.attnum AS COLPOSITION, " +
                "regexp_replace(pg_get_expr(d.adbin, d.adrelid), '(::[a-zA-Z0-9_]+)+$', '') AS DATADEFAULT, " +
                "col_description(a.attrelid, a.attnum) AS COLCOMMENT " +
                "FROM pg_attribute a " +
                "JOIN pg_class c ON a.attrelid = c.oid " +
                "JOIN pg_type t ON a.atttypid = t.oid " +
                "LEFT JOIN pg_constraint con ON con.conrelid = c.oid AND a.attnum = ANY(con.conkey) AND con.contype = 'p' " +
                "LEFT JOIN pg_attrdef d ON a.attrelid = d.adrelid AND a.attnum = d.adnum " +
                "LEFT JOIN information_schema.columns isc ON isc.table_schema = '" + schemaName + "' AND isc.table_name = c.relname AND isc.column_name = a.attname " +
                "WHERE c.relkind = 'r' " +
                "AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" + schemaName + "') " +
                "AND a.attnum > 0 " +
                "AND NOT a.attisdropped " +
                "ORDER BY c.relname, a.attnum";
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        List<String> primaryKeys = new ArrayList<>();
        {
            StringBuilder sql = new StringBuilder();
            // 生成CREATE TABLE语句
            sql.append("CREATE TABLE ").append(fullTableName).append(" (\n");

            for (DbColumn column : dbColumnList) {
                String columnType = column.getDataType().toUpperCase();
                sql.append("  ").append(quoteIdentifier(column.getColName())).append(" ");

                // 转换数据类型为PostgreSQL支持的类型
                switch (columnType) {
                    case "VARCHAR":
                    case "VARCHAR2": // PostgreSQL不支持VARCHAR2，映射为VARCHAR
                        sql.append("VARCHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "CHAR":
                        sql.append("CHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "TEXT":
                        sql.append("TEXT");
                        break;
                    case "INT":
                    case "INTEGER":
                        sql.append("INTEGER");
                        break;
                    case "BIGINT":
                        sql.append("BIGINT");
                        break;
                    case "TINYINT":
                        sql.append("SMALLINT"); // PostgreSQL没有TINYINT，使用SMALLINT
                        break;
                    case "NUMERIC":
                    case "NUMBER":
                    case "DECIMAL":
                        sql.append("NUMERIC");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength());
                            if (StringUtils.isNotEmpty(column.getDataScale())) {
                                sql.append(", ").append(column.getDataScale());
                            }
                            sql.append(")");
                        }
                        break;
                    case "FLOAT":
                        sql.append("REAL"); // PostgreSQL的单精度浮点数
                        break;
                    case "DOUBLE":
                        sql.append("DOUBLE PRECISION");
                        break;
                    case "DATE":
                        sql.append("DATE");
                        break;
                    case "DATETIME":
                    case "TIMESTAMP":
                        sql.append("TIMESTAMP");
                        break;
                    case "TIME":
                        sql.append("TIME");
                        break;
                    default:
                        sql.append(columnType); // 默认处理未知类型
                        break;
                }

                // 检查是否必填
                if (!column.getNullable()) {
                    sql.append(" NOT NULL");
                }

                // 默认值处理
                if (StringUtils.isNotEmpty(column.getDataDefault())) {
                    appendDefaultClause(sql, columnType, column.getDataDefault());
                }

                // 加入字段到主键列表，如果是主键
                if (column.getColKey()) {
                    primaryKeys.add(column.getColName());
                }

                sql.append(",\n");
            }

            // 移除最后的逗号和换行
            sql.setLength(sql.length() - 2);
            sql.append("\n");

            // 添加主键约束
            if (!primaryKeys.isEmpty()) {
                sql.append(", PRIMARY KEY (");
                for (String pk : primaryKeys) {
                    sql.append(quoteIdentifier(pk)).append(", ");
                }
                sql.setLength(sql.length() - 2); // 移除最后的逗号和空格
                sql.append(")");
            }

            sql.append("\n)\n");
            sqlList.add(sql.toString());
        }


        // 添加表备注
        if (StringUtils.isNotEmpty(tableComment)) {
            StringBuilder sql = new StringBuilder();
            sql.append("COMMENT ON TABLE ").append(fullTableName).append(" IS '").append(DatabaseUtil.escapeSingleQuotes(tableComment)).append("'\n");
            sqlList.add(sql.toString());
        }

        // 添加字段备注
        for (DbColumn column : dbColumnList) {
            if (StringUtils.isNotEmpty(column.getColComment())) {
                StringBuilder sql = new StringBuilder();
                sql.append("COMMENT ON COLUMN ").append(fullTableName).append(".")
                        .append(quoteIdentifier(column.getColName())).append(" IS '")
                        .append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'\n");
                sqlList.add(sql.toString());
            }
        }

        return sqlList;
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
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
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = 'public') " +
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
            // 排除系统字段及已删除字段，不能直接使用 pg_class 中的历史字段数量。
            String schema = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getSid());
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

        String schema = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getSid());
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
        return "SELECT " +
                "    c.relname AS TABLENAME, " +
                "    d.description AS TABLECOMMENT " +
                "FROM " +
                "    pg_class c " +
                " LEFT JOIN " +
                "    pg_description d ON c.oid = d.objoid AND d.objsubid = 0 " +
                "WHERE " +
                "    c.relkind = 'r' " +
                "    AND c.relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = '" + dbQueryProperty.getSid() + "') " +
                "    AND (SELECT current_database()) = '" + dbQueryProperty.getDbName() + "' " +
                "    AND c.relname = '" + tableName + "' " +
                "ORDER BY " +
                "    c.relname;";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // 如果没有传入字段，则默认使用 * 查询所有字段
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + quoteIdentifier(tableName);
        }

        // 根据传入的 DbColumn 列表获取所有字段名，并用逗号分隔
        String fields = columns.stream()
                .map(DbColumn::getColName)
                .collect(Collectors.joining(", "));

        // 构造最终的 SQL 查询语句
        return "SELECT " + fields + " FROM " + quoteNamespace(dbQueryProperty.getSid()) + "." + quoteIdentifier(tableName);
    }


    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if(StringUtils.isNotEmpty(dbQueryProperty.getSid())){
            return quoteNamespace(dbQueryProperty.getSid()) + "." + tableName;
        }

        return  " public." + tableName;
    }


    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        StringBuilder sqlBuilder = new StringBuilder(originalSql);
        sqlBuilder.append(" LIMIT ").append(count).append(" offset ").append(offset);
        return sqlBuilder.toString();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT ( pg_database_size ( pg_database.datname ) / 1024 / 1024 ) AS used_size_mb FROM pg_database WHERE datname = '" + dbName + "'";
    }

    @Override
    public String getDbName() {
        return "SELECT current_database()";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level =  dbName == null ? 1 : dbName.getLevel()+1;

        if (level == 1) {
            // 第一次请求，列出所有数据库
            return "SELECT datname AS DBNAME, 1 AS LVL, 2 AS TOTALLEVELS " +
                    "FROM pg_database " +
                    "WHERE datistemplate = false " +
                    "ORDER BY datname";
        } else if (level == 2) {
            // pg_ 是系统保留前缀，包含会话临时模式；public 仍可用于业务表。
            // 注意：执行前必须连接到该数据库
            return "SELECT nspname AS DBNAME, 2 AS LVL, 2 AS TOTALLEVELS " +
                    "FROM pg_namespace " +
                    "WHERE nspname <> 'information_schema' " +
                    "AND LEFT(nspname, 3) <> 'pg_' " +
                    "ORDER BY nspname";
        }

        throw new UnsupportedOperationException("PostgreSQL 仅支持 level=1~2");
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return null;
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
        return quoteIdentifier(property.getSid()) + "." + quoteIdentifier(tableName);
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

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ")
                    .append(quoteIdentifier("PK_" + tableName + "_" + column.getColName()));
            sql.append(" PRIMARY KEY (").append(quotedColumnName).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ALTER COLUMN ");
            sql.append(quotedColumnName).append(" TYPE ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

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

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, columnType, column.getDataDefault());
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

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    }
                    break;
                case "TEXT":
                    sql.append("TEXT");
                    break;
                case "INT":
                case "INTEGER":
                    sql.append("INTEGER");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "NUMERIC":
                case "NUMBER":
                case "DECIMAL":
                    sql.append("NUMERIC");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("REAL");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE PRECISION");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("TIMESTAMP");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendDefaultClause(sql, columnType, column.getDataDefault());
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
