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


import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.core.FileInfo;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Oracle Oracle11g及以下数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class OracleDialect extends AbstractDbDialect {

    @Override
    public String metadataSchema(Connection connection, DbQueryProperty property)
            throws SQLException {
        String schema = property.getDbName();
        return schema == null || schema.isEmpty() ? connection.getMetaData().getUserName() : schema;
    }

    @Override
    public String quoteNamespace(String name) {
        return quoteHyphenatedNamespace(name, "\"", "\"");
    }


    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 通过所属用户和约束名关联主键列，避免跨模式的同名约束混入。
        return "SELECT k.TABLE_NAME AS TABLENAME, k.COLUMN_NAME AS COLNAME " +
                "FROM ALL_CONSTRAINTS c JOIN ALL_CONS_COLUMNS k " +
                "ON k.OWNER = c.OWNER AND k.CONSTRAINT_NAME = c.CONSTRAINT_NAME " +
                "AND k.TABLE_NAME = c.TABLE_NAME " +
                "WHERE c.CONSTRAINT_TYPE = 'P' " +
                "AND c.OWNER = COALESCE(:dbName, :sid, :username) " +
                "AND k.TABLE_NAME IN (:tableNames) ORDER BY k.TABLE_NAME, k.POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "oracle.jdbc.OracleDriver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        return defaultValue;
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // Oracle 受 NLS_DATE_FORMAT 会话参数影响，使用 TO_DATE 显式指定格式，避免隐式解析歧义
        return "TO_DATE('" + value + "', 'YYYY-MM-DD HH24:MI:SS')";
    }

    protected static void appendDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(defaultExpression(dataType, defaultValue));
    }

    protected static String defaultExpression(String dataType, String defaultValue) {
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
                || "SYSDATE".equals(def)
                || "SYSTIMESTAMP".equals(def)
                || "SYS_GUID".equals(def)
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
        // 只去除参数，保留 TIMESTAMP、INTERVAL 后的限定词；Oracle12c 复用此映射。
        String type = normalizeTypeName(dataType == null ? null : dataType.replaceAll("\\([^)]*\\)", ""));
        if (type.startsWith("INTERVAL ")) {
            type = "INTERVAL";
        }
        switch (type) {
            case "CHAR":
            case "NCHAR":
            case "CHARACTER":
            case "NATIONAL CHAR":
            case "NATIONAL CHARACTER":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "VARCHAR2":
            case "NVARCHAR2":
            case "CHAR VARYING":
            case "CHARACTER VARYING":
            case "NCHAR VARYING":
            case "NATIONAL CHAR VARYING":
            case "NATIONAL CHARACTER VARYING":
            case "ROWID":
            case "UROWID":
                return toStandardColumn(column, "VARCHAR2");
            case "CLOB":
            case "NCLOB":
            case "LONG":
            case "XMLTYPE":
            case "SYS.XMLTYPE":
            case "JSON":
                return toStandardColumn(column, "TEXT");
            case "NUMBER":
            case "DEC":
            case "DECIMAL":
            case "NUMERIC":
            case "INTEGER":
            case "INT":
            case "SMALLINT":
                return toStandardColumn(column, "NUMBER");
            case "FLOAT":
            case "BINARY_FLOAT":
            case "REAL":
                return toStandardColumn(column, "FLOAT");
            case "BINARY_DOUBLE":
            case "DOUBLE":
            case "DOUBLE PRECISION":
                return toStandardColumn(column, "DOUBLE");
            case "DATE":
                return toStandardColumn(column, "DATETIME");
            case "TIMESTAMP":
            case "TIMESTAMP WITH TIME ZONE":
            case "TIMESTAMP WITH LOCAL TIME ZONE":
                return toStandardColumn(column, "DATETIME");
            case "RAW":
            case "LONG RAW":
            case "BLOB":
            case "BFILE":
                return toStandardColumn(column, "BLOB");
            case "INTERVAL":
                // 逻辑模型没有独立的间隔类型，使用字符串承接其单位和数值。
                return toStandardColumn(column, "VARCHAR2");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String getDbColumns(DbQueryProperty property) {
        String owner = StringUtils.isBlank(property.getDbName())
                ? "SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA')"
                : "'" + DatabaseUtil.escapeSingleQuotes(property.getDbName()) + "'";
        return "SELECT c.TABLE_NAME AS TABLENAME, c.COLUMN_NAME AS COLNAME, c.DATA_TYPE AS DATATYPE, " +
                "c.DATA_LENGTH AS DATALENGTH, c.DATA_PRECISION AS DATAPRECISION, c.DATA_SCALE AS DATASCALE, " +
                "c.NULLABLE, c.COLUMN_ID AS COLPOSITION, cm.COMMENTS AS COLCOMMENT, " +
                "CASE WHEN pk.COLUMN_NAME IS NULL THEN 0 ELSE 1 END AS COLKEY, c.DATA_DEFAULT AS DATADEFAULT " +
                "FROM ALL_TAB_COLUMNS c LEFT JOIN ALL_COL_COMMENTS cm ON cm.OWNER = c.OWNER " +
                "AND cm.TABLE_NAME = c.TABLE_NAME AND cm.COLUMN_NAME = c.COLUMN_NAME " +
                "LEFT JOIN (SELECT k.OWNER, k.TABLE_NAME, k.COLUMN_NAME FROM ALL_CONSTRAINTS p " +
                "JOIN ALL_CONS_COLUMNS k ON k.OWNER = p.OWNER AND k.CONSTRAINT_NAME = p.CONSTRAINT_NAME " +
                "WHERE p.CONSTRAINT_TYPE = 'P') pk ON pk.OWNER = c.OWNER AND pk.TABLE_NAME = c.TABLE_NAME " +
                "AND pk.COLUMN_NAME = c.COLUMN_NAME WHERE c.OWNER = " + owner +
                " ORDER BY c.TABLE_NAME, c.COLUMN_ID";
    }

    @Override
    public String columns(String dbName, String tableName) {
        if (StringUtils.isNotBlank(dbName)) {
            return "SELECT\n" +
                    "\tc.table_name,\n" +
                    "\tc.column_name AS colName,\n" +
                    "\tc.data_type AS DATATYPE,\n" +
                    "\tc.data_length AS DATALENGTH,\n" +
                    "\tc.data_precision AS DATAPRECISION,\n" +
                    "\tc.data_scale AS DATASCALE,\n" +
                    "\tc.nullable AS NULLABLE,\n" +
                    "\tc.column_id AS COLPOSITION,\n" +
                    "\tc.data_default AS DATADEFAULT,\n" +
                    "\tcm.comments AS COLCOMMENT,\n" +
                    "CASE WHEN t.column_name IS NULL THEN 0 ELSE 1 END AS COLKEY " +
                    "FROM\n" +
                    "\tall_tab_columns c\n" +
                    "\tLEFT JOIN all_col_comments cm ON cm.OWNER = '" + dbName + "' AND c.table_name = cm.table_name AND c.column_name = cm.column_name\n" +
                    "\tLEFT JOIN ( " +
                    "SELECT a.table_name, a.column_name FROM all_constraints b JOIN all_cons_columns a ON b.owner = a.owner AND b.constraint_name = a.constraint_name\n" +
                    "WHERE b.owner ='" + dbName + "' AND b.constraint_type = 'P' AND b.table_name ='" + tableName + "' " +
                    ") t on t.table_name = c.table_name and c.column_name = t.column_name " +
                    "WHERE\n" +
                    "\t c.OWNER = '" + dbName + "' \n" +
                    "\tAND c.Table_Name = '" + tableName + "'";
        } else {
            return "select columns.column_name AS colName, columns.data_type AS DATATYPE, columns.data_length AS DATALENGTH, columns.data_precision AS DATAPRECISION, " +
                    "columns.data_scale AS DATASCALE, columns.nullable AS NULLABLE, columns.column_id AS COLPOSITION, columns.data_default AS DATADEFAULT, comments.comments AS COLCOMMENT," +
                    "case when t.column_name is null then 0 else 1 end as COLKEY " +
                    "from sys.user_tab_columns columns LEFT JOIN sys.user_col_comments comments ON columns.table_name = comments.table_name AND columns.column_name = comments.column_name " +
                    "left join ( " +
                    "select col.column_name as column_name, con.table_name as table_name from user_constraints con, user_cons_columns col " +
                    "where con.constraint_name = col.constraint_name and con.constraint_type = 'P' " +
                    ") t on t.table_name = columns.table_name and columns.column_name = t.column_name " +
                    "where columns.table_name = UPPER('" + tableName + "') order by columns.column_id ";
        }
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotBlank(dbQueryProperty.getDbName())) {
            return "SELECT\n" +
                    "\tc.table_name,\n" +
                    "\tc.column_name AS colName,\n" +
                    "\tc.data_type AS DATATYPE,\n" +
                    "\tc.data_length AS DATALENGTH,\n" +
                    "\tc.data_precision AS DATAPRECISION,\n" +
                    "\tc.data_scale AS DATASCALE,\n" +
                    "\tc.nullable AS NULLABLE,\n" +
                    "\tc.column_id AS COLPOSITION,\n" +
                    "\tc.data_default AS DATADEFAULT,\n" +
                    "\tcm.comments AS COLCOMMENT,\n" +
                    "CASE WHEN t.column_name IS NULL THEN 0 ELSE 1 END AS COLKEY " +
                    "FROM\n" +
                    "\tall_tab_columns c\n" +
                    "\tLEFT JOIN all_col_comments cm ON cm.OWNER = '" + dbQueryProperty.getDbName() + "' AND c.table_name = cm.table_name AND c.column_name = cm.column_name\n" +
                    "\tLEFT JOIN ( " +
                    "SELECT a.table_name, a.column_name FROM all_constraints b JOIN all_cons_columns a ON b.owner = a.owner AND b.constraint_name = a.constraint_name\n" +
                    "WHERE b.owner ='" + dbQueryProperty.getDbName() + "' AND b.constraint_type = 'P' AND b.table_name ='" + tableName + "' " +
                    ") t on t.table_name = c.table_name and c.column_name = t.column_name " +
                    "WHERE\n" +
                    "\t c.OWNER = '" + dbQueryProperty.getDbName() + "' \n" +
                    "\tAND c.Table_Name = '" + tableName + "'";
        } else {
            return "select columns.column_name AS colName, columns.data_type AS DATATYPE, columns.data_length AS DATALENGTH, columns.data_precision AS DATAPRECISION, " +
                    "columns.data_scale AS DATASCALE, columns.nullable AS NULLABLE, columns.column_id AS COLPOSITION, columns.data_default AS DATADEFAULT, comments.comments AS COLCOMMENT," +
                    "case when t.column_name is null then 0 else 1 end as COLKEY " +
                    "from sys.user_tab_columns columns LEFT JOIN sys.user_col_comments comments ON columns.table_name = comments.table_name AND columns.column_name = comments.column_name " +
                    "left join ( " +
                    "select col.column_name as column_name, con.table_name as table_name from user_constraints con, user_cons_columns col " +
                    "where con.constraint_name = col.constraint_name and con.constraint_type = 'P' " +
                    ") t on t.table_name = columns.table_name and columns.column_name = t.column_name " +
                    "where columns.table_name = UPPER('" + tableName + "') order by columns.column_id ";
        }
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return buildOracleCheckTableExistsSQL(dbQueryProperty, tableName);
    }

    protected static String buildOracleCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        String owner = StringUtils.firstNonBlank(dbQueryProperty.getDbName(), dbQueryProperty.getSid(), dbQueryProperty.getUsername());
        String normalizedTableName = normalizeOracleIdentifier(tableName);
        String escapedTableName = DatabaseUtil.escapeSingleQuotes(normalizedTableName);
        String escapedUpperTableName = DatabaseUtil.escapeSingleQuotes(normalizedTableName.toUpperCase(Locale.ROOT));
        if (StringUtils.isBlank(owner)) {
            return "SELECT COUNT(*) FROM user_tables WHERE table_name IN ('" + escapedTableName + "','" + escapedUpperTableName + "')";
        }
        String escapedOwner = DatabaseUtil.escapeSingleQuotes(owner);
        String escapedUpperOwner = DatabaseUtil.escapeSingleQuotes(owner.toUpperCase(Locale.ROOT));
        return "SELECT COUNT(*) FROM all_tables WHERE owner IN ('" + escapedOwner + "','" + escapedUpperOwner
                + "') AND table_name IN ('" + escapedTableName + "','" + escapedUpperTableName + "')";
    }

    protected String formatOracleNamespace(String name, boolean quote) {
        String normalized = normalizeOracleIdentifier(name);
        if (normalized.indexOf('-') >= 0) {
            return quoteNamespace(normalized);
        }
        String upperCase = normalized.toUpperCase(Locale.ROOT);
        return quote ? quoteIdentifier(upperCase) : upperCase;
    }

    private static String normalizeOracleIdentifier(String identifier) {
        if (identifier == null) {
            return "";
        }
        String value = identifier.trim();
        int dotIndex = value.lastIndexOf('.');
        if (dotIndex > -1) {
            value = value.substring(dotIndex + 1).trim();
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return formatOracleNamespace(dbQueryProperty.getDbName(), false)
                    + "." + normalizeOracleIdentifier(tableName).toUpperCase(Locale.ROOT);
        }

        return normalizeOracleIdentifier(tableName).toUpperCase(Locale.ROOT);
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = generateOracleCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);

        return sqlList;
    }

    @Override
    public List<String> someInternalSqlDorisGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList, String partitionRule, String bucketRule, Integer replica) {
        List<String> sqlList = new ArrayList<>();
        List<String> primaryKeys = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        sql.append("CREATE TABLE ").append(tableName).append(" (\n");

        for (DbColumn column : dbColumnList) {
            String columnType = column.getDataType();
            String colName = column.getColName();

            sql.append("  ").append(this.quoteIdentifier(colName)).append(" ");

            String columnTypeResolved = "";
            // 映射 Doris 支持的数据类型
            switch (columnType.toUpperCase()) {
                case "VARCHAR2":
                case "NVARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(255)");
                    }
                    columnTypeResolved = "VARCHAR";
                    break;
                case "CHAR":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(1)");
                    }
                    columnTypeResolved = "VARCHAR";
                    break;
                case "LONG":
                case "CLOB":
                    sql.append("STRING");
                    columnTypeResolved = "STRING";
                    break;
                case "NUMBER":
                    //NUMBER(无参数) → DOUBLE
                    if (StringUtils.isBlank(column.getDataLength()) && StringUtils.isBlank(column.getDataPrecision())) {
                        sql.append("DOUBLE");
                        columnTypeResolved = "DOUBLE";
                        break;
                    }
                    //判断是否存在小数位
                    if (StringUtils.isBlank(column.getDataScale())) {
                        Integer dataLength = Integer.parseInt(column.getDataLength());
                        if (dataLength < 3) {
                            sql.append("TINYINT");
                            columnTypeResolved = "TINYINT";
                        } else if (dataLength < 5) {
                            sql.append("SMALLINT");
                            columnTypeResolved = "SMALLINT";
                        } else if (dataLength < 10) {
                            sql.append("INT");
                            columnTypeResolved = "INT";
                        } else if (dataLength < 19) {
                            sql.append("BIGINT");
                            columnTypeResolved = "BIGINT";
                        } else if (dataLength <= 38) {
                            sql.append("LARGEINT");
                            columnTypeResolved = "LARGEINT";
                        }
                    } else {
                        sql.append(generateColumnSQLDORIS("DECIMAL", column.getDataPrecision(), column.getDataScale(), 65, 30));
                        columnTypeResolved = "DECIMAL";
                    }
                    break;
                case "BINARY_FLOAT":
                    sql.append("FLOAT");
                    columnTypeResolved = "FLOAT";
                    break;
                case "BINARY_DOUBLE":
                    sql.append("DOUBLE");
                    columnTypeResolved = "DOUBLE";
                    break;
                case "DATE":
                    sql.append("DATE");
                    columnTypeResolved = "DATE";
                    break;
                case "TIMESTAMP":
                case "TIMESTAMP WITH TIME ZONE":
                    sql.append("DATETIME");
                    columnTypeResolved = "DATETIME";
                    break;
                default:
                    sql.append("VARCHAR(255)"); // fallback 处理
                    columnTypeResolved = "VARCHAR";
                    break;
            }
            // NOT NULL
            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            String defaultClause = buildDorisDefaultClause(columnTypeResolved, column.getDataDefault());
            sql.append(defaultClause);

            // 注释
            if (StringUtils.isNotEmpty(column.getColComment())) {
                sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
            }

            if (Boolean.TRUE.equals(column.getColKey())) {
                primaryKeys.add(colName);
            }

            sql.append(",\n");
        }

        // 去掉最后一个逗号
        sql.setLength(sql.length() - 2);
        sql.append("\n)");

        // Doris 必须指定 KEY 类型
        if (!primaryKeys.isEmpty()) {
            sql.append("\nUNIQUE KEY (");
            for (String pk : primaryKeys) {
                sql.append("`").append(pk).append("`, ");
            }
            sql.setLength(sql.length() - 2);
            sql.append(")");
        } else {
            // 无主键则用第一列作 DUPLICATE KEY
            sql.append("\nDUPLICATE KEY (`").append(dbColumnList.get(0).getColName()).append("`)");
        }

        //判断是否添加分区
        if (StringUtils.isNotBlank(partitionRule)) {
            sql.append("\n").append(partitionRule);
        }

        // 分桶策略（必需）
        if (StringUtils.isBlank(bucketRule)) {
            sql.append("\nDISTRIBUTED BY HASH(`").append(dbColumnList.get(0).getColName()).append("`) BUCKETS AUTO");
        } else {
            sql.append("\n").append(bucketRule);
        }

        // 表属性（含表注释）
        sql.append("\nPROPERTIES (\n");
        sql.append("  \"replication_num\" = \"" + replica + "\"");
        sql.append("\n)");
        sqlList.add(sql.toString());
        //表注释
        sqlList.add("ALTER TABLE " + tableName + " MODIFY COMMENT '" + tableComment + "'");
        return sqlList;
    }

    // 定义一个包含常见DORIS保留关键字的集合（全部转换为大写便于比较）
    private static final String[] DORIS_RESERVED_WORDS = {
            "ACCESSIBLE", "ADD", "ALL", "ALTER", "ANALYZE", "AND", "AS", "ASC", "ASENSITIVE",
            "BEFORE", "BETWEEN", "BIGINT", "BINARY", "BLOB", "BOTH", "BY", "CALL", "CASCADE",
            "CASE", "CHANGE", "CHAR", "CHARACTER", "CHECK", "COLLATE", "COLUMN", "CONDITION",
            "CONSTRAINT", "CONVERT", "CREATE", "CROSS", "CURRENT_DATE", "CURRENT_TIME",
            "CURRENT_TIMESTAMP", "CURRENT_USER", "DATABASE", "DATABASES", "DAY_HOUR",
            "DAY_MICROSECOND", "DAY_MINUTE", "DAY_SECOND", "DEC", "DECIMAL", "DEFAULT",
            "DELETE", "DESC", "DESCRIBE", "DETERMINISTIC", "DISTINCT", "DISTINCTROW",
            "DIV", "DOUBLE", "DROP", "DUAL", "ELSE", "ELSEIF", "EXISTS", "EXPLAIN", "FALSE",
            "FLOAT", "FLOAT4", "FLOAT8", "FOR", "FORCE", "FROM", "GROUP", "HAVING", "HIGH_PRIORITY",
            "IF", "IGNORE", "IN", "INDEX", "INNER", "INSERT", "INT", "INT1", "INT2", "INT3",
            "INT4", "INT8", "INTEGER", "INTERVAL", "INTO", "IS", "JOIN", "KEY", "KEYS",
            "LEADING", "LEFT", "LIKE", "LIMIT", "LINES", "LOAD", "LOCK", "LONG", "LONGBLOB",
            "LONGTEXT", "LOW_PRIORITY", "MATCH", "MAXVALUE", "MEDIUMBLOB", "MEDIUMINT",
            "MEDIUMTEXT", "MIDDLEINT", "MINUTE_MICROSECOND", "MINUTE_SECOND", "MOD", "MODIFIES",
            "NATURAL", "NOT", "NULL", "NUMERIC", "ON", "OPTIMIZE", "OPTION", "OR", "ORDER",
            "OUTER", "PARTITION", "PRECISION", "PRIMARY", "RANGE", "READ", "REGEXP",
            "RELEASE", "RENAME", "REPEAT", "REPLACE", "REQUIRE", "RESTRICT", "RETURN", "RIGHT",
            "RLIKE", "SCHEMA", "SCHEMAS", "SECOND_MICROSECOND", "SELECT", "SET", "SHOW",
            "SMALLINT", "SQL", "SQL_BIG_RESULT", "SQL_CALC_FOUND_ROWS", "SQL_SMALL_RESULT",
            "STARTING", "STORED", "STRAIGHT_JOIN", "TABLE", "TERMINATED", "THEN", "TINYBLOB",
            "TINYINT", "TINYTEXT", "TO", "TRAILING", "TRUE", "UNION", "UNIQUE", "UNLOCK",
            "UNSIGNED", "UPDATE", "USAGE", "USE", "USING", "UTC_DATE", "UTC_TIME",
            "UTC_TIMESTAMP", "VALUES", "VARBINARY", "VARCHAR", "VARCHARACTER", "VARYING",
            "VIRTUAL", "WHEN", "WHERE", "WITH", "WRITE", "XOR", "YEAR_MONTH", "ZEROFILL"
    };

    /**
     * 构造 Doris 合法的 DEFAULT 子句（仅允许合法字面量，防止建表失败）
     *
     * @param dataType     字段类型，如 VARCHAR、INT、DECIMAL(10,2) 等
     * @param defaultValue 默认值，如 'abc'、0、1.23 等
     * @return 若合法则返回 DEFAULT xxx 子句，否则返回空字符串
     */
    public static String buildDorisDefaultClause(String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue) || StringUtils.isBlank(dataType)) {
            return "";
        }

        String type = dataType.trim().toUpperCase();
        String def = defaultValue.trim();

        boolean isNumeric = def.matches("^-?\\d+(\\.\\d+)?$");
        boolean isQuoted = def.matches("^'.*'$");

        // 非下面的数值类型无法添加默认值
        if (type.matches(".*(TINYINT|SMALLINT|INT|BIGINT|LARGEINT|FLOAT|DOUBLE|DECIMAL|FLOAT|CHAR|VARCHAR|DATE|DATETIME|BOOLEAN).*")) {
            if (!isQuoted && isNumeric) {
                return " DEFAULT '" + def + "'";
            } else if (isQuoted) {
                return " DEFAULT " + def;
            }
        }
        return ""; // 其他不合法情况过滤掉
    }

    public static String escapeReservedKeyword(String colName) {
        if (colName == null || colName.isEmpty()) {
            return colName;
        }
        for (String reserved : DORIS_RESERVED_WORDS) {
            if (reserved.equalsIgnoreCase(colName)) {
                return "`" + colName + "`";
            }
        }
        return colName;
    }

    public static String generateColumnSQLDORIS(String columnType, String columnLength, String columnScale, int maxLength, int maxScale) {
        StringBuilder sql = new StringBuilder(columnType);

        // 仅当是需要长度和小数位数的类型时，才处理长度
        if (columnType.equalsIgnoreCase("DECIMAL") || columnType.equalsIgnoreCase("FLOAT")) {
            if (StringUtils.isNotEmpty(columnLength)) {
                int length = Integer.parseInt(columnLength);
                // 限制长度不超过最大长度
                if (length > maxLength) {
                    length = maxLength;
                }
                sql.append("(").append(length);

                // 如果列类型是 DECIMAL 并且提供了小数位数，则附加小数位
                if (columnType.equalsIgnoreCase("DECIMAL") && StringUtils.isNotEmpty(columnScale)) {
                    int scale = Integer.parseInt(columnScale);
                    // 限制小数位数不超过最大值
                    if (scale > maxScale) {
                        scale = maxScale;
                    }
                    sql.append(", ").append(scale);
                }

                sql.append(")");
            }
        }

        return sql.toString();
    }


    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
    }

    private List<String> generateOracleCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();
        for (DbColumn col : columns) {
            createSql.append("\n  ").append(quoteIdentifier(col.getColName())).append(" ");
            createSql.append(mapOracleColumnType(col));

            if (tech.qiantong.qdata.common.utils.StringUtils.hasText(col.getDataDefault())) {
                appendDefaultClause(createSql, col.getDataType(), col.getDataDefault());
            }
            if (!col.getNullable()) {
                String columnType = col.getDataType();
                if (isStringTypeSwitchNullableFlag(columnType)) {
                    createSql.append(" NOT NULL");
                }
            }
            if (col.getColKey()) {
                pkList.add(col.getColName());
            }
            createSql.append(",");
        }
        // 去逗号
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }
        // 主键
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

        // 表注释
        if (tech.qiantong.qdata.common.utils.StringUtils.hasText(tableComment)) {
            String tableCmt = "COMMENT ON TABLE " + tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }
        // 字段注释
        for (DbColumn col : columns) {
            if (tech.qiantong.qdata.common.utils.StringUtils.hasText(col.getColComment())) {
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

    private static boolean isStringTypeSwitchNullableFlag(String columnType) {
        switch (columnType) {
            case "CLOB":
            case "BLOB":
            case "NCLOB":
            case "BFILE":
            case "NUMBER":
                return true;
            default:
                return false;
        }
    }

    private static String mapOracleColumnType(DbColumn col) {
        String type = normalizeOracleTypeName(col.getDataType());
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());

        switch (type) {
            case "VARCHAR":
            case "VARCHAR2":
                return "VARCHAR2(" + (length != null ? length : 255) + ")";
            case "CHAR":
                return "CHAR(" + (length != null ? length : 1) + ")";
            case "TINYINT":
                return "NUMBER(3)";
            case "SMALLINT":
                return "NUMBER(5)";
            case "INT":
            case "INTEGER":
                String resultINT = generateColumnDefinitionOracle(
                        length
                        , 10
                        , false
                        , scale
                );
                return new StringBuilder("NUMBER").append(resultINT).toString();
            case "BIGINT":
                String resultBIGINT = generateColumnDefinitionOracle(
                        length
                        , 19
                        , false
                        , scale
                );
                return new StringBuilder("NUMBER").append(resultBIGINT).toString();
            case "NUMBER":
            case "DECIMAL":
            case "NUMERIC":
                return "NUMBER(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "FLOAT":
                return "BINARY_FLOAT";
            case "DOUBLE":
                return "BINARY_DOUBLE";
            case "DATE":
                return "DATE";
            case "DATETIME":
            case "TIMESTAMP":
                return "TIMESTAMP";
            case "TEXT":
            case "CLOB":
                return "CLOB";
            default:
                return type;
        }
    }

    private static String normalizeOracleTypeName(String dataType) {
        if (dataType == null) {
            return "";
        }
        String type = dataType.trim();
        int argumentIndex = type.indexOf('(');
        if (argumentIndex > -1) {
            type = type.substring(0, argumentIndex);
        }
        return type.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    /**
     * 根据列的长度和小数位数生成用于拼接的 SQL 字符串
     *
     * @param columnLength 列的长度（字符串表示）
     * @param maxLength    长度限制的最大值（例如 38）
     * @param includeScale 是否拼接小数位数
     * @param columnScale  列的小数位数（字符串表示，可能为空）
     * @return 生成的用于拼接的 SQL 字符串
     */
    public static String generateColumnDefinitionOracle(Long columnLength, long maxLength, boolean includeScale, Long columnScale) {
        StringBuilder sql = new StringBuilder("");

        if (columnLength == null) {
            throw new UnsupportedOperationException("属性类型：格式错误，数字类型长度未填充");
        }

        // 如果 columnLength 为空，则使用 maxLength 作为默认值
        long length = columnLength;

        if (length > maxLength) {
            length = maxLength;
        }

        // 拼接长度
        sql.append("(").append(length);

        // 根据 includeScale 和 columnScale 判断是否需要拼接小数位数
        if (includeScale && columnScale != 0) {
            sql.append(", ").append(columnScale);
        }

        sql.append(")");

        return sql.toString();
    }


    @Override
    public String tables(String dbName) {
        if (StringUtils.isNotBlank(dbName)) {
            return "SELECT DISTINCT t.TABLE_NAME AS TABLENAME,c.COMMENTS AS TABLECOMMENT FROM ALL_TAB_COMMENTS c JOIN ALL_TABLES t ON c.TABLE_NAME = t.TABLE_NAME WHERE t.OWNER = '" + dbName + "' AND c.OWNER = '" + dbName + "'";
        } else {
            return "select tables.table_name AS TABLENAME, comments.comments AS TABLECOMMENT from sys.user_tables tables " +
                    "LEFT JOIN sys.user_tab_comments comments ON tables.table_name = comments.table_name ";
        }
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
        String ownerTableColumnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM ALL_TAB_COLUMNS cols WHERE cols.OWNER = t.OWNER AND cols.TABLE_NAME " +
                        "= t.TABLE_NAME) AS COLUMNCOUNT"
                : "";
        String currentTableColumnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM USER_TAB_COLUMNS cols WHERE cols.TABLE_NAME = tables.table_name) AS " +
                        "COLUMNCOUNT"
                : "";
        String userTableColumnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM USER_TAB_COLUMNS cols WHERE cols.TABLE_NAME = t.TABLE_NAME) AS " +
                        "COLUMNCOUNT"
                : "";
        String userViewColumnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM USER_TAB_COLUMNS cols WHERE cols.TABLE_NAME = v.VIEW_NAME) AS " +
                        "COLUMNCOUNT"
                : "";
        String ownerViewColumnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM ALL_TAB_COLUMNS cols WHERE cols.OWNER = v.OWNER AND cols.TABLE_NAME " +
                        "= v.VIEW_NAME) AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            if (StringUtils.isNotBlank(dbQueryProperty.getDbName())) {
                String owner = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName());
                return "SELECT DISTINCT t.TABLE_NAME AS TABLENAME,c.COMMENTS AS TABLECOMMENT" +
                        ownerTableColumnCountSql +
                        " FROM ALL_TAB_COMMENTS c JOIN ALL_TABLES t ON c.TABLE_NAME = t.TABLE_NAME WHERE t.OWNER = '" +
                        owner +
                        "' AND c.OWNER = '" +
                        owner +
                        "'";
            } else {
                return "select tables.table_name AS TABLENAME, comments.comments AS TABLECOMMENT" +
                        currentTableColumnCountSql +
                        " from sys.user_tables tables LEFT JOIN sys.user_tab_comments comments ON tables.table_name = " +
                        "comments.table_name ";
            }
        }

        if (StringUtils.isBlank(dbQueryProperty.getDbName())) {
            return "SELECT t.TABLE_NAME AS TABLENAME, c.COMMENTS AS TABLECOMMENT" +
                    userTableColumnCountSql +
                    ", 'TABLE' AS TABLETYPE FROM USER_TABLES t LEFT JOIN USER_TAB_COMMENTS c ON c.TABLE_NAME = " +
                    "t.TABLE_NAME " +
                    "UNION ALL SELECT v.VIEW_NAME AS TABLENAME, c.COMMENTS AS TABLECOMMENT" +
                    userViewColumnCountSql +
                    ", 'VIEW' AS TABLETYPE FROM USER_VIEWS v LEFT JOIN USER_TAB_COMMENTS c ON c.TABLE_NAME = " +
                    "v.VIEW_NAME ORDER " +
                    "BY TABLENAME";
        }
        String owner = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName());
        return "SELECT t.TABLE_NAME AS TABLENAME, c.COMMENTS AS TABLECOMMENT" +
                ownerTableColumnCountSql +
                ", 'TABLE' AS TABLETYPE FROM ALL_TABLES t LEFT JOIN ALL_TAB_COMMENTS c ON c.OWNER = t.OWNER " +
                "AND " +
                "c.TABLE_NAME = t.TABLE_NAME WHERE t.OWNER = '" +
                owner +
                "' UNION ALL SELECT v.VIEW_NAME AS TABLENAME, c.COMMENTS AS TABLECOMMENT" +
                ownerViewColumnCountSql +
                ", 'VIEW' AS TABLETYPE FROM ALL_VIEWS v LEFT JOIN ALL_TAB_COMMENTS c ON c.OWNER = v.OWNER AND " +
                "c.TABLE_NAME " +
                "= v.VIEW_NAME WHERE v.OWNER = '" +
                owner +
                "' ORDER BY TABLENAME";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT DISTINCT t.TABLE_NAME AS TABLENAME,c.COMMENTS AS TABLECOMMENT FROM ALL_TAB_COMMENTS c JOIN ALL_TABLES t ON c.TABLE_NAME = t.TABLE_NAME " +
                "WHERE t.OWNER = '" + dbQueryProperty.getDbName() + "'" +
                " AND c.OWNER = '" + dbQueryProperty.getDbName() + "'" +
                " AND t.TABLE_NAME = '" + tableName + "'";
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

        // Construct the final SQL query statement
        return "SELECT " + fields + " FROM " + quoteNamespace(dbQueryProperty.getDbName()) + "." + tableName;
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT * FROM ( SELECT TMP.*, ROWNUM ROW_ID FROM ( ");
        sqlBuilder.append(originalSql)
                .append(" ) TMP WHERE ROWNUM <=")
                .append((offset >= 1) ? (offset + count) : count);
        sqlBuilder.append(") WHERE ROW_ID > ").append(offset);
        return sqlBuilder.toString();
    }

    @Override
    public RowMapper<DbColumn> columnLongMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            return entity;
        };
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT ROUND(SUM(bytes) / 1024 / 1024, 2) AS \"usedSizeMb\" FROM dba_segments WHERE owner = '" + dbName + "' GROUP BY owner";
    }

    @Override
    public String getDbName() {
        return "SELECT SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA')  AS \"databaseName\" FROM DUAL";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        // 只有一个层级：数据库（库）
        if (level == 1) {
            // 保持兼容 11g，使用内置账户名单及版本化组件账户规则，不依赖 12c 字段。
            return "SELECT USERNAME AS DBNAME,1 AS TOTALLEVELS \n" +
                    "FROM ALL_USERS\n" +
                    "WHERE USERNAME NOT IN (\n" +
                    "  'SYS','SYSTEM','OUTLN','MDSYS','XDB','WMSYS','CTXSYS','DBSNMP',\n" +
                    "  'APPQOSSYS','OLAPSYS','OWBSYS','ORDSYS','ORDDATA','ORDPLUGINS',\n" +
                    "  'SI_INFORMTN_SCHEMA','ORACLE_OCM','SYSMAN','MDDATA','ANONYMOUS',\n" +
                    "  'XS$NULL','DIP','MGMT_VIEW','APEX_PUBLIC_USER',\n" +
                    "  'AUDSYS','GSMADMIN_INTERNAL','GSMCATUSER','GSMUSER','SYSBACKUP',\n" +
                    "  'SYSDG','SYSKM','SYSRAC','GGSYS','DBSFWUSER','REMOTE_SCHEDULER_AGENT',\n" +
                    "  'OJVMSYS','DVSYS','DVF','LBACSYS','FLOWS_FILES','APEX_REST_PUBLIC_USER',\n" +
                    "  'ORDS_METADATA','ORDS_PUBLIC_USER','OWBSYS_AUDIT','SPATIAL_CSW_ADMIN_USR',\n" +
                    "  'SPATIAL_WFS_ADMIN_USR'\n" +
                    ")\n" +
                    "AND NOT REGEXP_LIKE(USERNAME, '^APEX_[0-9]+$')\n" +
                    "AND NOT REGEXP_LIKE(USERNAME, '^FLOWS_[0-9]+$')\n" +
                    "ORDER BY DBNAME";
        }
        // 没有第二层
        throw new UnsupportedOperationException("Oracle11g only has one level");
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
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(rs.getString("DATATYPE"));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataPrecision(rs.getString("DATAPRECISION"));
            if (rs.getString("DATAPRECISION") != null) {
                entity.setDataLength(rs.getString("DATAPRECISION"));
            }
            entity.setDataScale(rs.getString("DATASCALE"));
            entity.setColKey("1".equals(rs.getString("COLKEY")));
            entity.setNullable("Y".equals(rs.getString("NULLABLE")));
            //long类型，单独处理
            //entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColPosition(rs.getInt("COLPOSITION"));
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
    public String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (org.springframework.util.StringUtils.isEmpty(url)) {
            throw new DataQueryException("无效数据库类型!");
        }
        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        url = url.replace("${sid}", property.getSid());
        return url;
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
        return modifyColumn(dbQueryProperty, tableName, column, null);
    }

    /**
     * 修改 Oracle 字段。仅在源、目标字段的可空性不一致时修改 NULL/NOT NULL，
     * 避免对已经是 NOT NULL 的字段重复设置并触发 ORA-01442。
     */
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName,
                                     DbColumn column, DbColumn targetColumn) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" MODIFY ");
        sql.append(quoteIdentifier(column.getColName())).append(" ");
        sql.append(mapOracleColumnType(column));

        if (tech.qiantong.qdata.common.utils.StringUtils.hasText(column.getDataDefault())) {
            appendDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }

        if (targetColumn != null
                && !java.util.Objects.equals(column.getNullable(), targetColumn.getNullable())) {
            if (Boolean.FALSE.equals(column.getNullable())) {
                sql.append(" NOT NULL");
            } else if (Boolean.TRUE.equals(column.getNullable())) {
                sql.append(" NULL");
            }
        }

        sqlList.add(sql.toString());

        if (tech.qiantong.qdata.common.utils.StringUtils.hasText(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quoteIdentifier(column.getColName())
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ADD ");
        sql.append(quoteIdentifier(column.getColName())).append(" ");
        sql.append(mapOracleColumnType(column));

        if (tech.qiantong.qdata.common.utils.StringUtils.hasText(column.getDataDefault())) {
            appendDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }

        if (!column.getNullable()) {
            String columnType = column.getDataType();
            if (isStringTypeSwitchNullableFlag(columnType)) {
                sql.append(" NOT NULL");
            }
        }

        sqlList.add(sql.toString());

        if (tech.qiantong.qdata.common.utils.StringUtils.hasText(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + quoteIdentifier(column.getColName())
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }

        return sqlList;
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        // 首先删除现有的主键约束
        sqlList.add("ALTER TABLE " + fullTableName + " DROP PRIMARY KEY CASCADE");

        // 如果提供了新的主键字段列表，则添加新的主键约束
        if (colKeyDbColumnList != null && !colKeyDbColumnList.isEmpty()) {
            StringBuilder addSql = new StringBuilder();
            addSql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ");

            // 生成约束名：表名_主键字段组合
            StringBuilder constraintName = new StringBuilder();
            constraintName.append(tableName.toUpperCase());
            for (DbColumn col : colKeyDbColumnList) {
                constraintName.append("_").append(col.getColName().toUpperCase());
            }
            // 达梦约束名长度限制为128个字符
            String finalConstraintName = constraintName.length() > 128 ?
                    constraintName.substring(0, 128) : constraintName.toString();

            addSql.append(quoteIdentifier(finalConstraintName));
            addSql.append(" PRIMARY KEY (");
            for (int i = 0; i < colKeyDbColumnList.size(); i++) {
                if (i > 0) {
                    addSql.append(", ");
                }
                addSql.append(quoteIdentifier(colKeyDbColumnList.get(i).getColName()));
            }
            addSql.append(")");
            sqlList.add(addSql.toString());
        }

        return sqlList;
    }

    @Override
    public String getColumnType(DbColumn column) {
        String columnType = mapOracleColumnType(column);
        if (columnType.indexOf("(") > 0) {
            return columnType.substring(0, columnType.lastIndexOf("("));
        }
        return columnType;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (!org.springframework.util.StringUtils.isEmpty(property.getDbName())) {
            return formatOracleNamespace(property.getDbName(), true)
                    + "." + quoteIdentifier(normalizeOracleIdentifier(tableName).toUpperCase(Locale.ROOT));
        }
        return quoteIdentifier(normalizeOracleIdentifier(tableName).toUpperCase(Locale.ROOT));
    }
}
