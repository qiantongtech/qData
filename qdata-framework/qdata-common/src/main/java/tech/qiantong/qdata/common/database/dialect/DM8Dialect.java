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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.constants.fieldtypes.DM8FieldType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;

import javax.sql.DataSource;
import java.security.Security;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2024-08-07 10:28
 **/
@Slf4j
public class DM8Dialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 批量读取主键约束，兼容目录中约束类型的大小写。
        return "SELECT k.TABLE_NAME AS TABLENAME, k.COLUMN_NAME AS COLNAME " +
                "FROM ALL_CONSTRAINTS c JOIN ALL_CONS_COLUMNS k " +
                "ON k.OWNER = c.OWNER AND k.CONSTRAINT_NAME = c.CONSTRAINT_NAME " +
                "AND k.TABLE_NAME = c.TABLE_NAME " +
                "WHERE UPPER(c.CONSTRAINT_TYPE) = 'P' AND UPPER(c.OWNER) = UPPER(:dbName) " +
                "AND k.TABLE_NAME IN (:tableNames) ORDER BY k.TABLE_NAME, k.POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "dm.jdbc.driver.DmDriver";
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // 达梦兼容 Oracle，同样受 NLS 会话参数影响，使用 TO_DATE 显式指定格式
        return "TO_DATE('" + value + "', 'YYYY-MM-DD HH24:MI:SS')";
    }

    private static String escapeSqlLiteral(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String type = normalizeTypeName(column == null ? null : column.getDataType());
        switch (type) {
            case "CHAR":
            case "NCHAR":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "VARCHAR2":
            case "NVARCHAR":
            case "NVARCHAR2":
                return toStandardColumn(column, "VARCHAR2");
            case "TEXT":
            case "CLOB":
            case "NCLOB":
            case "LONG":
            case "XML":
                return toStandardColumn(column, "TEXT");
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                return toStandardColumn(column, "NUMBER");
            case "FLOAT":
            case "REAL":
                return toStandardColumn(column, "FLOAT");
            case "DOUBLE":
                return toStandardColumn(column, "DOUBLE");
            case "BIT":
            case "BOOLEAN":
                return toStandardColumn(column, "TINYINT");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
                return toStandardColumn(column, "TIMESTAMP");
            case "DATETIME":
            case "TIMESTAMP":
                return toStandardColumn(column, "DATETIME");
            case "VARBINARY":
            case "RAW":
            case "LONG VARBINARY":
            case "BLOB":
            case "IMAGE":
                return toStandardColumn(column, "BLOB");
            case "JSON":
                return toStandardColumn(column, "TEXT");
            case "UUID":
                return toStandardColumn(column, "VARCHAR2");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String metadataSchema(Connection connection, DbQueryProperty property)
            throws SQLException {
        String schema = property.getDbName();
        return schema == null || schema.isEmpty() ? connection.getMetaData().getUserName() : schema;
    }


    @Override
    public String columns(String dbName, String tableName) {
        return "SELECT " +
                "atc.COLUMN_NAME AS COLNAME, " +
                "atc.COLUMN_ID AS COLPOSITION, " +
                "atc.DATA_DEFAULT AS DATADEFAULT, " +
                "atc.NULLABLE AS NULLABLE, " +
                "atc.DATA_TYPE AS DATATYPE, " +
                "atc.DATA_LENGTH AS DATALENGTH, " +
                "atc.DATA_PRECISION AS DATAPRECISION, " +
                "atc.DATA_SCALE AS DATASCALE, " +
                "(CASE WHEN ac.CONSTRAINT_TYPE = 'p' THEN 1 ELSE 0 END) AS COLKEY, " +
                "acc.COMMENTS AS COLCOMMENT " +
                "FROM " +
                "ALL_TAB_COLUMNS atc " +
                "LEFT JOIN ALL_COL_COMMENTS acc ON acc.COLUMN_NAME = atc.COLUMN_NAME AND acc.Table_Name = atc.Table_Name AND acc.OWNER = atc.OWNER " +
                "LEFT JOIN ALL_CONS_COLUMNS dcc ON dcc.COLUMN_NAME = atc.COLUMN_NAME AND dcc.Table_Name = atc.Table_Name AND dcc.OWNER = atc.OWNER " +
                "LEFT JOIN ALL_CONSTRAINTS ac ON ac.CONSTRAINT_NAME = dcc.CONSTRAINT_NAME AND ac.Table_Name = atc.Table_Name AND ac.OWNER = atc.OWNER " +
                "WHERE " +
                "UPPER(atc.OWNER) = UPPER('" + escapeSqlLiteral(dbName) + "') " +
                "AND UPPER(atc.TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "') " +
                "ORDER BY atc.COLUMN_ID ASC";
    }
//
//    @Override
//    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
//        return "SELECT " +
//                "atc.COLUMN_NAME AS COLNAME, " +
//                "atc.COLUMN_ID AS COLPOSITION, " +
//                "atc.DATA_DEFAULT AS DATADEFAULT, " +
//                "atc.NULLABLE AS NULLABLE, " +
//                "atc.DATA_TYPE AS DATATYPE, " +
//                "atc.DATA_LENGTH AS DATALENGTH, " +
//                "atc.DATA_PRECISION AS DATAPRECISION, " +
//                "atc.DATA_SCALE AS DATASCALE, " +
//                "(CASE WHEN ac.CONSTRAINT_TYPE = 'p' THEN 1 ELSE 0 END) AS COLKEY, " +
//                "acc.COMMENTS AS COLCOMMENT " +
//                "FROM " +
//                "ALL_TAB_COLUMNS atc " +
//                "INNER JOIN ALL_COL_COMMENTS acc ON acc.COLUMN_NAME = atc.COLUMN_NAME AND acc.Table_Name = atc.Table_Name AND acc.OWNER = atc.OWNER " +
//                "LEFT JOIN DBA_CONS_COLUMNS dcc ON dcc.COLUMN_NAME = atc.COLUMN_NAME AND dcc.Table_Name = atc.Table_Name AND dcc.OWNER = atc.OWNER " +
//                "LEFT JOIN ALL_CONSTRAINTS ac ON ac.CONSTRAINT_NAME = dcc.CONSTRAINT_NAME AND ac.Table_Name = atc.Table_Name AND ac.OWNER = atc.OWNER " +
//                "WHERE " +
//                "atc.OWNER =  '" + dbQueryProperty.getDbName() + "'" +
//                "AND atc.TABLE_NAME = '" + tableName + "' " +
//                "ORDER BY atc.COLUMN_ID ASC";
//    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT " +
                "atc.COLUMN_NAME AS COLNAME, " +
                "atc.COLUMN_ID AS COLPOSITION, " +
                "atc.DATA_DEFAULT AS DATADEFAULT, " +
                "atc.NULLABLE AS NULLABLE, " +
                "atc.DATA_TYPE AS DATATYPE, " +
                "atc.DATA_LENGTH AS DATALENGTH, " +
                "atc.DATA_PRECISION AS DATAPRECISION, " +
                "atc.DATA_SCALE AS DATASCALE, " +
                "MAX(CASE WHEN ac.CONSTRAINT_TYPE = 'p' THEN 1 ELSE 0 END) AS COLKEY, " +
                "acc.COMMENTS AS COLCOMMENT " +
                "FROM ALL_TAB_COLUMNS atc " +
                "LEFT JOIN ALL_COL_COMMENTS acc ON acc.COLUMN_NAME = atc.COLUMN_NAME " +
                "AND acc.Table_Name = atc.Table_Name " +
                "AND acc.OWNER = atc.OWNER " +
                "LEFT JOIN ALL_CONS_COLUMNS dcc ON dcc.COLUMN_NAME = atc.COLUMN_NAME " +
                "AND dcc.Table_Name = atc.Table_Name " +
                "AND dcc.OWNER = atc.OWNER " +
                "LEFT JOIN ALL_CONSTRAINTS ac ON ac.CONSTRAINT_NAME = dcc.CONSTRAINT_NAME " +
                "AND ac.Table_Name = atc.Table_Name " +
                "AND ac.OWNER = atc.OWNER " +
                "WHERE UPPER(atc.OWNER) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "') " +
                "AND UPPER(atc.TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "') " +
                "GROUP BY atc.COLUMN_NAME, atc.COLUMN_ID, atc.DATA_DEFAULT, atc.NULLABLE, " +
                "atc.DATA_TYPE, atc.DATA_LENGTH, atc.DATA_PRECISION, atc.DATA_SCALE, acc.COMMENTS " +
                "ORDER BY atc.COLUMN_ID ASC";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "atc.TABLE_NAME AS TABLENAME, " +
                "atc.COLUMN_NAME AS COLNAME, " +
                "atc.COLUMN_ID AS COLPOSITION, " +
                "atc.DATA_DEFAULT AS DATADEFAULT, " +
                "atc.NULLABLE AS NULLABLE, " +
                "atc.DATA_TYPE AS DATATYPE, " +
                "atc.DATA_LENGTH AS DATALENGTH, " +
                "atc.DATA_PRECISION AS DATAPRECISION, " +
                "atc.DATA_SCALE AS DATASCALE, " +
                "MAX(CASE WHEN ac.CONSTRAINT_TYPE = 'p' THEN 1 ELSE 0 END) AS COLKEY, " +
                "acc.COMMENTS AS COLCOMMENT " +
                "FROM ALL_TAB_COLUMNS atc " +
                "LEFT JOIN ALL_COL_COMMENTS acc ON acc.COLUMN_NAME = atc.COLUMN_NAME " +
                "AND acc.Table_Name = atc.Table_Name " +
                "AND acc.OWNER = atc.OWNER " +
                "LEFT JOIN DBA_CONS_COLUMNS dcc ON dcc.COLUMN_NAME = atc.COLUMN_NAME " +
                "AND dcc.Table_Name = atc.Table_Name " +
                "AND dcc.OWNER = atc.OWNER " +
                "LEFT JOIN ALL_CONSTRAINTS ac ON ac.CONSTRAINT_NAME = dcc.CONSTRAINT_NAME " +
                "AND ac.Table_Name = atc.Table_Name " +
                "AND ac.OWNER = atc.OWNER " +
                "WHERE UPPER(atc.OWNER) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "') " +
                "GROUP BY atc.TABLE_NAME, atc.COLUMN_NAME, atc.COLUMN_ID, atc.DATA_DEFAULT, atc.NULLABLE, " +
                "atc.DATA_TYPE, atc.DATA_LENGTH, atc.DATA_PRECISION, atc.DATA_SCALE, acc.COMMENTS " +
                "ORDER BY atc.COLUMN_ID ASC";
    }


    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM all_tables WHERE UPPER(owner) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "') AND UPPER(table_name) = UPPER('" + escapeSqlLiteral(tableName) + "')";

    }

    @Override
    public String quoteNamespace(String name) {
        return quoteHyphenatedNamespace(name, "\"", "\"");
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return quoteNamespace(dbQueryProperty.getDbName()) + "." + tableName;
        }

        return tableName;
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = generateDmCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);

        return sqlList;
    }

    private List<String> generateDmCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        // 达梦在语法上与 Oracle 类似，但也有差异
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();
        for (DbColumn col : columns) {
            createSql.append("\n  ").append(quoteIdentifier(col.getColName())).append(" ");
            createSql.append(mapDmColumnType(col));

            // N false 不能为空  Y true 可以为空
            if (!col.getNullable()) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                appendDmDefaultClause(createSql, col.getDataType(), col.getDataDefault());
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
        String type = columnType == null ? "" : columnType.trim().toUpperCase();
        switch (type) {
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

    private static void appendDmDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(dmDefaultExpression(dataType, defaultValue));
    }

    private static String dmDefaultExpression(String dataType, String defaultValue) {
        String def = normalizeSqlDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedSqlDefault(def)
                || isNumericSqlDefault(def)
                || isKeywordOrFunctionSqlDefault(def)) {
            return def;
        }
        if (isStringTypeSwitchDEFAULT(dataType)) {
            return "'" + DatabaseUtil.escapeSingleQuotes(def) + "'";
        }
        return def;
    }

    private static String normalizeSqlDefaultValue(String defaultValue) {
        String def = defaultValue == null ? "" : defaultValue.trim();
        while (def.length() >= 2 && def.startsWith("(") && def.endsWith(")")) {
            def = def.substring(1, def.length() - 1).trim();
        }
        return def;
    }

    private static boolean isQuotedSqlDefault(String defaultValue) {
        return defaultValue.length() >= 2 && defaultValue.startsWith("'") && defaultValue.endsWith("'");
    }

    private static boolean isNumericSqlDefault(String defaultValue) {
        return defaultValue.matches("^-?\\d+(\\.\\d+)?$");
    }

    private static boolean isKeywordOrFunctionSqlDefault(String defaultValue) {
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

    private static String mapDmColumnType(DbColumn col) {
        // 类似 Oracle
        String type = col.getDataType();
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());

        switch (type) {
            case "varchar":
            case "varchar2":
            case "VARCHAR":
            case "VARCHAR2":
                return "VARCHAR2(" + (length != null ? (length > 32767 ? 32767 : length) : 255) + ")";
            case "CHAR":
                return "CHAR(" + (length != null ? (length > 8188 ? 8188 : length) : 1) + ")";
            case "INT":
            case "INTEGER":
                return "INT";
            case "BIGINT":
                return "BIGINT";
            case "DECIMAL":
                return "DECIMAL(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "NUMERIC":
                return "NUMERIC(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "NUMBER":
                return "NUMBER(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "DATE":
            case "DATETIME":
                return "TIMESTAMP";
            case "TEXT":
            case "CLOB":
                return "TEXT"; // 达梦也可使用 CLOB
            default:
                return type;
        }
    }

    @Override
    public String tables(String dbName) {
        return "SELECT at.TABLE_NAME AS TABLENAME, atc.COMMENTS AS TABLECOMMENT " +
                "FROM ALL_TABLES at " +
                "LEFT JOIN ALL_TAB_COMMENTS atc ON atc.TABLE_NAME = at.TABLE_NAME AND atc.OWNER = at.OWNER " +
                "WHERE UPPER(at.OWNER) = UPPER('" + escapeSqlLiteral(dbName) + "') ";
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
                ? ", (SELECT COUNT(*) FROM ALL_TAB_COLUMNS cols WHERE cols.OWNER = at.OWNER AND cols.TABLE_NAME " +
                        "= at.TABLE_NAME) AS COLUMNCOUNT"
                : "";
        String columnCountSql2 = includeColumnCount
                ? ", (SELECT COUNT(*) FROM ALL_TAB_COLUMNS cols WHERE cols.OWNER = av.OWNER AND cols.TABLE_NAME " +
                        "= av.VIEW_NAME) AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            return "SELECT at.TABLE_NAME AS TABLENAME, atc.COMMENTS AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM ALL_TABLES at LEFT JOIN ALL_TAB_COMMENTS atc ON atc.TABLE_NAME = at.TABLE_NAME AND " +
                    "atc.OWNER = " +
                    "at.OWNER WHERE UPPER(at.OWNER) = UPPER('" +
                    escapeSqlLiteral(dbQueryProperty.getDbName()) +
                    "') ";
        }

        String owner = escapeSqlLiteral(dbQueryProperty.getDbName());
        return "SELECT at.TABLE_NAME AS TABLENAME, atc.COMMENTS AS TABLECOMMENT" +
                columnCountSql +
                ", 'TABLE' AS TABLETYPE FROM ALL_TABLES at LEFT JOIN ALL_TAB_COMMENTS atc ON atc.TABLE_NAME = " +
                "at.TABLE_NAME AND atc.OWNER = at.OWNER WHERE UPPER(at.OWNER) = UPPER('" +
                owner +
                "') UNION ALL SELECT av.VIEW_NAME AS TABLENAME, atc.COMMENTS AS TABLECOMMENT" +
                columnCountSql2 +
                ", 'VIEW' AS TABLETYPE FROM ALL_VIEWS av LEFT JOIN ALL_TAB_COMMENTS atc ON atc.TABLE_NAME = " +
                "av.VIEW_NAME " +
                "AND atc.OWNER = av.OWNER WHERE UPPER(av.OWNER) = UPPER('" +
                owner +
                "') ORDER BY TABLENAME";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT at.TABLE_NAME AS TABLENAME, atc.COMMENTS AS TABLECOMMENT " +
                "FROM ALL_TABLES at " +
                "LEFT JOIN ALL_TAB_COMMENTS atc ON atc.TABLE_NAME = at.TABLE_NAME AND atc.OWNER = at.OWNER " +
                "WHERE UPPER(at.OWNER) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "')  " +
                "AND UPPER(at.TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "')  ";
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
        return "SELECT " + fields + " FROM " + buildTableNameByDbType(dbQueryProperty, tableName);
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT OWNER, SUM(BYTES) / 1024 / 1024 AS \"usedSizeMb\" FROM DBA_SEGMENTS WHERE OWNER = '" + dbName + "' AND SEGMENT_TYPE = 'TABLE' GROUP BY OWNER";
    }

    @Override
    public String getDbName() {
        return "SELECT SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AS \"databaseName\" FROM DUAL";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            // SYSAUDIT 为内置审计用户，与 SYSAUDITOR 一并隐藏。
            return "SELECT USERNAME AS DBNAME, 1 AS TOTALLEVELS\n" +
                    "FROM ALL_USERS\n" +
                    "WHERE USERNAME NOT IN ('SYSDBA','SYSAUDITOR','SYS','PUBLIC','OUTLN','DBSNMP','MDDATA',\n" +
                    "                       'SYSSSO','SYSSSO_AUDIT','SYSAUDIT')\n" +
                    "ORDER BY DBNAME;";
        }
        throw new UnsupportedOperationException("DM8 only supports one-level namespace (schema=user)");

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
        return this.validateDm8Specification(tableName, tableComment, columns);
    }


    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        String jdbcUrl = trainToJdbcUrl(dbQueryProperty);
        try (Connection conn = DriverManager.getConnection(jdbcUrl, dbQueryProperty.getUsername(),
                dbQueryProperty.getPassword())) {
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error("数据库连接失败", e);
            throw new DataQueryException("数据库连接失败,稍后重试");
        }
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

    /**
     * 检验表名、表注释和字段是否符合 DM8 数据库规范
     *
     * @param tableName    表名
     * @param tableComment 表注释
     * @param columns      字段列表
     * @return 如果有错误，则返回错误信息列表；若无错误则返回空列表
     */
    public static List<String> validateDm8Specification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        // 1. 校验表名
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            // DM8 规范：表名必须以大写字母开头，只能包含大写字母、数字和下划线
            if (!tn.matches("^[A-Z][A-Z0-9_]*$")) {
                errors.add("表名格式不符合DM8规范，必须以大写字母开头，且只能包含大写字母、数字和下划线");
            }
            if (tn.length() > 30) {
                errors.add("表名长度不能超过30个字符");
            }
        }

        // 2. 校验表注释
        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("表注释不能为空");
        }

        // 3. 校验字段列表
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn column : columns) {
                List<String> strings = DM8FieldType.validateColumn(column);
                if (CollectionUtils.isNotEmpty(strings)) {
                    errors.addAll(strings);
                }
            }
        }
        return errors;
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
            Security.addProvider(new BouncyCastleProvider());
            JSONObject sslConfig = (JSONObject) property.getDatasourceConfig().get("sslConfig");
            StringBuilder urlStrBuilder = new StringBuilder(url);
            urlStrBuilder
                    .append("&sslFilesPath=").append(sslConfig.getString("sslFilesPath"))
                    .append("&sslKeystorePass=").append(sslConfig.getString("sslKeystorePass"));
            url = urlStrBuilder.toString();
        }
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
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" MODIFY ");
        sql.append(quoteIdentifier(column.getColName())).append(" ");
        sql.append(mapDmColumnType(column));

        if (!column.getNullable()) {
            sql.append(" NOT NULL");
        }

        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            appendDmDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }

        sqlList.add(sql.toString());

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ADD ");
        sql.append(quoteIdentifier(column.getColName())).append(" ");
        sql.append(mapDmColumnType(column));

        if (!column.getNullable()) {
            sql.append(" NOT NULL");
        }

        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            appendDmDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }

        sqlList.add(sql.toString());

        if (StringUtils.isNotEmpty(column.getColComment())) {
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
        String columnType = mapDmColumnType(column);
        if (columnType.indexOf("(") > 0) {
            return columnType.substring(0, columnType.lastIndexOf("("));
        }
        return columnType;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (!org.springframework.util.StringUtils.isEmpty(property.getDbName())) {
            return "\"" + property.getDbName() + "\".\"" + tableName + "\"";
        }
        return tableName;
    }
}
