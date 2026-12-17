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
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;

import javax.sql.DataSource;
import java.security.Security;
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
 * SAP HANA 数据库方言实现
 * 对齐MySqlDialect/DM8Dialect统一代码规范，适配HANA元数据、DDL、连接校验、类型映射
 *
 * @author: FXB
 * @create: 2026-07-20 14:30
 **/
@Slf4j
public class SapHanaDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 仅选择主键索引，POSITION 表示列在索引中的定义顺序。
        return "SELECT c.TABLE_NAME AS TABLENAME, c.COLUMN_NAME AS COLNAME " +
                "FROM SYS.INDEX_COLUMNS c JOIN SYS.INDEXES i " +
                "ON i.SCHEMA_NAME = c.SCHEMA_NAME AND i.TABLE_NAME = c.TABLE_NAME " +
                "AND i.INDEX_NAME = c.INDEX_NAME WHERE i.\"CONSTRAINT\" = 'PRIMARY KEY' " +
                "AND UPPER(c.SCHEMA_NAME) = UPPER(:dbName) AND c.TABLE_NAME IN (:tableNames) " +
                "ORDER BY c.TABLE_NAME, c.POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.sap.db.jdbc.Driver";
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
            return "SYSUUID";
        }
        return defaultValue;
    }

    private static String escapeSqlLiteral(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    // HANA SQL保留关键字，用于标识符转义判断
    private static final String[] HANA_RESERVED_WORDS = {
            "ALL", "ALTER", "AND", "ANY", "AS", "AT", "AVG", "BETWEEN", "BIGINT", "BINARY",
            "BOOLEAN", "BY", "CASE", "CAST", "CHAR", "CHECK", "CLUSTER", "COALESCE", "COLUMN",
            "CONSTRAINT", "COUNT", "CREATE", "CURRENT_DATE", "CURRENT_SCHEMA", "CURRENT_TIME",
            "CURRENT_TIMESTAMP", "CURRENT_USER", "DATE", "DECIMAL", "DEFAULT", "DELETE", "DISTINCT",
            "DOUBLE", "DROP", "ELSE", "EXISTS", "FLOAT", "FOR", "FROM", "GROUP", "HAVING",
            "IF", "IN", "INSERT", "INT", "INTEGER", "IS", "JOIN", "KEY", "LIMIT", "MAX", "MIN",
            "MODIFY", "NOT", "NULL", "NVARCHAR", "ON", "OR", "ORDER", "PRIMARY", "REAL",
            "SCHEMA", "SELECT", "SMALLINT", "TABLE", "TIME", "TIMESTAMP", "TINYINT", "UPDATE",
            "USER", "VARCHAR", "WHERE"
    };

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        String type = normalizeTypeName(column == null ? null : column.getDataType());
        switch (type) {
            case "CHAR":
            case "NCHAR":
                return toStandardColumn(column, "CHAR");
            case "VARCHAR":
            case "NVARCHAR":
                return toStandardColumn(column, "VARCHAR2");
            case "TEXT":
            case "CLOB":
            case "NCLOB":
            case "LONGTEXT":
            case "XML":
                return toStandardColumn(column, "TEXT");
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "DECIMAL":
            case "NUMERIC":
                return toStandardColumn(column, "NUMBER");
            case "FLOAT":
                return toStandardColumn(column, "FLOAT");
            case "DOUBLE":
            case "REAL":
                return toStandardColumn(column, "DOUBLE");
            case "BOOLEAN":
                return toStandardColumn(column, "TINYINT");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
                return toStandardColumn(column, "TIMESTAMP");
            case "TIMESTAMP":
            case "SECONDDATE":
                return toStandardColumn(column, "DATETIME");
            case "VARBINARY":
            case "BLOB":
                return toStandardColumn(column, "BLOB");
            case "JSON":
                return toStandardColumn(column, "TEXT");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String columns(String dbName, String tableName) {
        return "SELECT " +
                "C.COLUMN_NAME AS COLNAME, " +
                "C.POSITION AS COLPOSITION, " +
                "C.DEFAULT_VALUE AS DATADEFAULT, " +
                "CASE WHEN C.IS_NULLABLE = 'TRUE' THEN 'Y' ELSE 'N' END AS NULLABLE, " +
                "C.DATA_TYPE_NAME AS DATATYPE, " +
                "C.LENGTH AS DATALENGTH, " +
                "C.SCALE AS DATAPRECISION, " +
                "C.SCALE AS DATASCALE, " +
                "CASE WHEN PK.COLUMN_NAME IS NULL THEN 0 ELSE 1 END AS COLKEY, " +
                "C.COMMENTS AS COLCOMMENT " +
                "FROM SYS.TABLE_COLUMNS C " +
                "LEFT JOIN (" +
                "SELECT IC.SCHEMA_NAME, IC.TABLE_NAME, IC.COLUMN_NAME " +
                "FROM SYS.INDEX_COLUMNS IC " +
                "INNER JOIN SYS.INDEXES I ON I.SCHEMA_NAME = IC.SCHEMA_NAME AND I.TABLE_NAME = IC.TABLE_NAME AND I.INDEX_NAME = IC.INDEX_NAME " +
                "WHERE I.\"CONSTRAINT\" = 'PRIMARY KEY'" +
                ") PK ON PK.SCHEMA_NAME = C.SCHEMA_NAME AND PK.TABLE_NAME = C.TABLE_NAME AND PK.COLUMN_NAME = C.COLUMN_NAME " +
                "WHERE UPPER(C.SCHEMA_NAME) = UPPER('" + escapeSqlLiteral(dbName) + "') " +
                "AND UPPER(C.TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "') " +
                "ORDER BY C.POSITION ASC";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return columns(dbQueryProperty.getDbName(), tableName);
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "C.TABLE_NAME AS TABLENAME, " +
                "C.COLUMN_NAME AS COLNAME, " +
                "C.POSITION AS COLPOSITION, " +
                "C.DEFAULT_VALUE AS DATADEFAULT, " +
                "CASE WHEN C.IS_NULLABLE = 'TRUE' THEN 'Y' ELSE 'N' END AS NULLABLE, " +
                "C.DATA_TYPE_NAME AS DATATYPE, " +
                "C.LENGTH AS DATALENGTH, " +
                "C.SCALE AS DATAPRECISION, " +
                "C.SCALE AS DATASCALE, " +
                "CASE WHEN PK.COLUMN_NAME IS NULL THEN 0 ELSE 1 END AS COLKEY, " +
                "C.COMMENTS AS COLCOMMENT " +
                "FROM SYS.TABLE_COLUMNS C " +
                "LEFT JOIN (" +
                "SELECT IC.SCHEMA_NAME, IC.TABLE_NAME, IC.COLUMN_NAME " +
                "FROM SYS.INDEX_COLUMNS IC " +
                "INNER JOIN SYS.INDEXES I ON I.SCHEMA_NAME = IC.SCHEMA_NAME AND I.TABLE_NAME = IC.TABLE_NAME AND I.INDEX_NAME = IC.INDEX_NAME " +
                "WHERE I.\"CONSTRAINT\" = 'PRIMARY KEY'" +
                ") PK ON PK.SCHEMA_NAME = C.SCHEMA_NAME AND PK.TABLE_NAME = C.TABLE_NAME AND PK.COLUMN_NAME = C.COLUMN_NAME " +
                "WHERE UPPER(C.SCHEMA_NAME) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "') " +
                "ORDER BY C.TABLE_NAME, C.POSITION ASC";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM SYS.TABLES WHERE UPPER(SCHEMA_NAME) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "') AND UPPER(TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "')";
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        return getTableName(dbQueryProperty, tableName);
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return generateHanaCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);
    }

    private List<String> generateHanaCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();
        createSql.append("CREATE COLUMN TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();

        for (DbColumn col : columns) {
            String colName = escapeReservedKeyword(col.getColName());
            createSql.append("\n  ").append(colName).append(" ");
            createSql.append(mapHanaColumnType(col));

            if (!col.getNullable()) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                appendHanaDefaultClause(createSql, col.getDataType(), col.getDataDefault());
            }
            if (col.getColKey()) {
                pkList.add(colName);
            }
            createSql.append(",");
        }
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }
        if (!pkList.isEmpty()) {
            createSql.append(",\n  PRIMARY KEY(");
            createSql.append(StringUtils.join(pkList, ","));
            createSql.append(")");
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

    // 拼接默认值
    private void appendHanaDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(hanaDefaultExpression(dataType, defaultValue));
    }

    // 解析默认值表达式
    private String hanaDefaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isNumericDefault(def)
                || isHanaFunctionDefault(def)) {
            return def;
        }
        if (isHanaStringOrDateType(dataType)) {
            return "'" + DatabaseUtil.escapeSingleQuotes(def) + "'";
        }
        return def;
    }

    // 去除外层括号
    private String normalizeDefaultValue(String defaultValue) {
        String def = defaultValue == null ? "" : defaultValue.trim();
        while (def.length() >= 2 && def.startsWith("(") && def.endsWith(")")) {
            def = def.substring(1, def.length() - 1).trim();
        }
        return def;
    }

    // 是否单引号包裹
    private boolean isQuotedDefault(String defaultValue) {
        return defaultValue.length() >= 2 && defaultValue.startsWith("'") && defaultValue.endsWith("'");
    }

    // 是否纯数字
    private boolean isNumericDefault(String defaultValue) {
        return defaultValue.matches("^-?\\d+(\\.\\d+)?$");
    }

    // HANA内置函数/关键字默认值
    private boolean isHanaFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase(Locale.ROOT);
        return "CURRENT_TIMESTAMP".equals(def)
                || "CURRENT_DATE".equals(def)
                || "CURRENT_TIME".equals(def)
                || "SYSUUID".equals(def)
                || "NOW".equals(def)
                || "SYSDATE".equals(def)
                || "SYSTIMESTAMP".equals(def)
                || "SYS_GUID".equals(def)
                || "NULL".equals(def)
                || "TRUE".equals(def)
                || "FALSE".equals(def)
                || (def.endsWith(")") && def.contains("("));
    }

    // 字符串/日期类型
    private boolean isHanaStringOrDateType(String dataType) {
        if (dataType == null) {
            return false;
        }
        String type = dataType.toUpperCase(Locale.ROOT);
        return type.contains("CHAR")
                || type.contains("VARCHAR")
                || type.contains("CLOB")
                || type.contains("TEXT")
                || type.contains("DATE")
                || type.contains("TIME");
    }

    // 标准HANA字段类型映射
    private String mapHanaColumnType(DbColumn col) {
        String type = col.getDataType();
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());
        switch (type) {
            case "varchar":
            case "VARCHAR":
                return "VARCHAR(" + (length != null ? length : 255) + ")";
            case "nvarchar":
            case "NVARCHAR":
                return "NVARCHAR(" + (length != null ? length : 255) + ")";
            case "CHAR":
                return "CHAR(" + (length != null ? length : 1) + ")";
            case "NCHAR":
                return "NCHAR(" + (length != null ? length : 1) + ")";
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
                return "DECIMAL(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "FLOAT":
                return "FLOAT";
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
                return "NCLOB";
            case "BLOB":
            case "VARBINARY":
                return "BLOB";
            case "BOOLEAN":
                return "TINYINT";
            default:
                return type;
        }
    }

    @Override
    public String tables(String dbName) {
        return "SELECT T.TABLE_NAME AS TABLENAME, T.COMMENTS AS TABLECOMMENT " +
                "FROM SYS.TABLES T " +
                "WHERE UPPER(T.SCHEMA_NAME) = UPPER('" + escapeSqlLiteral(dbName) + "') ";
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", (SELECT COUNT(*) FROM SYS.TABLE_COLUMNS cols WHERE cols.SCHEMA_NAME = T.SCHEMA_NAME AND " +
                        "cols.TABLE_NAME = T.TABLE_NAME) AS COLUMNCOUNT"
                : "";
        return "SELECT T.TABLE_NAME AS TABLENAME, T.COMMENTS AS TABLECOMMENT" +
                columnCountSql +
                " FROM SYS.TABLES T WHERE UPPER(T.SCHEMA_NAME) = UPPER('" +
                escapeSqlLiteral(dbQueryProperty.getDbName()) +
                "') ";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT T.TABLE_NAME AS TABLENAME, T.COMMENTS AS TABLECOMMENT " +
                "FROM SYS.TABLES T " +
                "WHERE UPPER(T.SCHEMA_NAME) = UPPER('" + escapeSqlLiteral(dbQueryProperty.getDbName()) + "')  " +
                "AND UPPER(T.TABLE_NAME) = UPPER('" + escapeSqlLiteral(tableName) + "')  ";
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
        // HANA 的分页写法是 LIMIT 条数 OFFSET 偏移量，不能直接用默认的 MySQL 写法 LIMIT offset,count。
        return quoteQualifiedTableNames(trimTrailingSemicolon(originalSql)) + " LIMIT " + count + " OFFSET " + offset;
    }

    @Override
    public String count(String sql) {
        // API 服务测试会把用户 SQL 包一层求总数，这里补上 HANA 更稳的派生表别名写法，并去掉末尾分号。
        return "SELECT COUNT(*) FROM ( " + quoteQualifiedTableNames(trimTrailingSemicolon(sql)) + " ) AS TEMP";
    }

    public String prepareQuerySql(String sql) {
        // 列表/详情查询不会走分页包装，这里统一补上 HANA schema.table 的双引号。
        return quoteQualifiedTableNames(trimTrailingSemicolon(sql));
    }

    private String trimTrailingSemicolon(String sql) {
        if (sql == null) {
            return "";
        }
        String result = sql.trim();
        while (result.endsWith(";")) {
            result = result.substring(0, result.length() - 1).trim();
        }
        return result;
    }

    private String quoteQualifiedTableNames(String sql) {
        if (StringUtils.isBlank(sql)) {
            return sql;
        }
        // HANA 未加双引号的 schema.table 会被自动转成大写，这里只兜底处理 FROM/JOIN/INTO/UPDATE 后面的两段式表名。
        Pattern pattern = Pattern.compile("(?i)\\b(FROM|JOIN|INTO|UPDATE)\\s+((?!\")[A-Za-z_][A-Za-z0-9_$]*\\.(?!\")[A-Za-z_][A-Za-z0-9_$]*)");
        Matcher matcher = pattern.matcher(sql);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String[] names = matcher.group(2).split("\\.", 2);
            String replacement = matcher.group(1) + " " + quoteIdentifier(names[0]) + "." + quoteIdentifier(names[1]);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT SCHEMA_NAME, SUM(MEMORY_SIZE_IN_TOTAL) / 1024 / 1024 AS \"usedSizeMb\" FROM SYS.M_TABLES WHERE SCHEMA_NAME = '" + escapeSqlLiteral(dbName) + "' GROUP BY SCHEMA_NAME";
    }

    @Override
    public String getDbName() {
        return "SELECT CURRENT_SCHEMA AS \"databaseName\" FROM DUMMY";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            // _SYS_ 为系统模式前缀，使用字面前缀匹配以覆盖各组件新增的系统模式。
            return "SELECT SCHEMA_NAME AS DBNAME, 1 AS TOTALLEVELS\n" +
                    "FROM SYS.SCHEMAS\n" +
                    "WHERE SCHEMA_NAME NOT IN ('SYS','SYSTEM','SAP','_SYS_AFL','_SYS_BI','_SYS_CALC','_SYS_REPO')\n" +
                    "AND LEFT(SCHEMA_NAME, 5) <> '_SYS_'\n" +
                    "ORDER BY DBNAME;";
        }
        throw new UnsupportedOperationException("SAP HANA only supports one-level namespace (SCHEMA)");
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
        return validateHanaSpecification(tableName, tableComment, columns);
    }

    public static List<String> validateHanaSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("^[A-Za-z0-9_]*$")) {
                errors.add("表名格式不符合SAP HANA规范，仅允许字母、数字、下划线");
            }
            if (tn.length() > 127) {
                errors.add("表名长度不能超过127个字符");
            }
        }
        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("表注释不能为空");
        }
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        }
        return errors;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error("SAP HANA数据库连接失败", e);
            throw new DataQueryException("SAP HANA数据库连接失败：" + e.getMessage());
        }
    }

    // HANA 标准Merge，对齐MySQL ON DUPLICATE KEY
    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "MERGE INTO {tableName} USING DUMMY ON ({where}) WHEN MATCHED THEN UPDATE SET {setValue} WHEN NOT MATCHED THEN INSERT ({tableFieldName}) VALUES ({tableFieldValue})";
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
        for (int i = 0; i < column.size(); i++) {
            valueHolders.add("?");
        }
        List<String> quotedColumns = new ArrayList<>();
        for (String col : column) {
            quotedColumns.add(escapeReservedKeyword(col));
        }
        String colStr = StringUtils.join(quotedColumns, ",");
        String valStr = StringUtils.join(valueHolders, ",");
        String mergeCond = StringUtils.join(quotedColumns.stream().map(c -> c + "=?"), " AND ");
        String updateSet = StringUtils.join(quotedColumns.stream().map(c -> c + "=?"), ",");
        return String.format("MERGE INTO %s USING DUMMY ON (%s) WHEN MATCHED THEN UPDATE SET %s WHEN NOT MATCHED THEN INSERT (%s) VALUES (%s)",
                tableName, mergeCond, updateSet, colStr, valStr);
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
        String databaseName = getDatasourceConfigString(property, "databaseName", "tenantDatabaseName", "hanaDatabaseName");
        // 页面通用配置使用 dbname 字段表示 Schema；未单独配置数据库名时，HANA Express 默认连接 SYSTEMDB。
        boolean systemDatabase = StringUtils.equalsIgnoreCase(property.getDbName(), "SYSTEMDB");
        if (StringUtils.isBlank(databaseName)) {
            databaseName = systemDatabase ? property.getDbName() : "SYSTEMDB";
        }
        url = appendJdbcParam(url, "databaseName", databaseName);
        // SYSTEMDB 是数据库名，不是业务 Schema；普通 HANA 连接才默认使用 dbName 作为 Schema。
        String currentSchema = getDatasourceConfigString(property, "currentSchema", "current_schema", "schemaName", "schema");
        if (StringUtils.isBlank(currentSchema) && !systemDatabase) {
            currentSchema = property.getDbName();
        }
        url = appendJdbcParam(url, "currentSchema", currentSchema);
        // SSL拼接逻辑对齐MySQL/DM8
        if (checkUseSSL(property)) {
            Security.addProvider(new BouncyCastleProvider());
            JSONObject sslConfig = (JSONObject) property.getDatasourceConfig().get("sslConfig");
            url = appendJdbcParam(url, "sslFilesPath", sslConfig.getString("sslFilesPath"));
            url = appendJdbcParam(url, "sslKeystorePass", sslConfig.getString("sslKeystorePass"));
        }
        return url;
    }

    private String getDatasourceConfigString(DbQueryProperty property, String... keys) {
        if (property.getDatasourceConfig() == null) {
            return null;
        }
        for (String key : keys) {
            Object value = property.getDatasourceConfig().get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }

    private String appendJdbcParam(String url, String key, String value) {
        if (StringUtils.isBlank(value)) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + key + "=" + value;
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
        return "ALTER TABLE " + fullTableName + " DROP (" + col + ")";
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ALTER (");
        String colName = escapeReservedKeyword(column.getColName());
        sql.append(colName).append(" ");
        sql.append(mapHanaColumnType(column));
        if (!column.getNullable()) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            appendHanaDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }
        sql.append(")");
        sqlList.add(sql.toString());
        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ADD (");
        String colName = escapeReservedKeyword(column.getColName());
        sql.append(colName).append(" ");
        sql.append(mapHanaColumnType(column));
        if (!column.getNullable()) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            appendHanaDefaultClause(sql, column.getDataType(), column.getDataDefault());
        }
        sql.append(")");
        sqlList.add(sql.toString());
        // 追加字段注释SQL
        if (StringUtils.isNotEmpty(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + colName
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }
        return sqlList;
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        sqlList.add("ALTER TABLE " + fullTableName + " DROP PRIMARY KEY");
        if (colKeyDbColumnList != null && !colKeyDbColumnList.isEmpty()) {
            StringBuilder addSql = new StringBuilder();
            addSql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ");
            StringBuilder constraintName = new StringBuilder();
            constraintName.append(tableName.toUpperCase());
            for (DbColumn col : colKeyDbColumnList) {
                constraintName.append("_").append(col.getColName().toUpperCase());
            }
            String finalConstraintName = constraintName.length() > 127 ?
                    constraintName.substring(0, 127) : constraintName.toString();
            addSql.append(quoteIdentifier(finalConstraintName)).append(" PRIMARY KEY (");
            List<String> pkCols = colKeyDbColumnList.stream()
                    .map(c -> escapeReservedKeyword(c.getColName()))
                    .collect(Collectors.toList());
            addSql.append(StringUtils.join(pkCols, ","));
            addSql.append(")");
            sqlList.add(addSql.toString());
        }
        return sqlList;
    }

    @Override
    public String getColumnType(DbColumn column) {
        String fullType = mapHanaColumnType(column);
        int idx = fullType.indexOf("(");
        return idx > 0 ? fullType.substring(0, idx) : fullType;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (!org.springframework.util.StringUtils.isEmpty(property.getDbName())) {
            return quoteIdentifier(property.getDbName()) + "." + quoteIdentifier(tableName);
        }
        return quoteIdentifier(tableName);
    }

    /**
     * HANA标识符标准包裹双引号
     */
    @Override
    public String quoteIdentifier(String identifier) {
        return "\"" + identifier + "\"";
    }

    /**
     * 判断是否为保留关键字，是则转义，对齐MySQL escapeReservedKeyword
     */
    public String escapeReservedKeyword(String colName) {
        if (StringUtils.isBlank(colName)) {
            return colName;
        }
        for (String word : HANA_RESERVED_WORDS) {
            if (word.equalsIgnoreCase(colName)) {
                return quoteIdentifier(colName);
            }
        }
        return quoteIdentifier(colName);
    }
}
