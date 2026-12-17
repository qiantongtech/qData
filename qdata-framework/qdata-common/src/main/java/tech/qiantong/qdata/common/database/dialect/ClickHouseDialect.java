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
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.ClickHouseColumnTypeEnum;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:ClickHouse
 * </p>
 *
 * @author: FXB
 * @create: 2024-08-07 10:28
 **/
@Slf4j
public class ClickHouseDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // ClickHouse 主键用于稀疏索引，不保证唯一；目录返回参与主键的列，按表字段位置排列。
        return "SELECT table AS TABLENAME, name AS COLNAME FROM system.columns " +
                "WHERE database = :dbName AND table IN (:tableNames) AND is_in_primary_key = 1 " +
                "ORDER BY table, position";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.clickhouse.jdbc.ClickHouseDriver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "today()";
        }
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "today()";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "now()";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "generateUUIDv4()";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "now()";
        }
        return defaultValue;
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        if (column == null) {
            return null;
        }
        // 先展开包装类型，再提取基础类型参数，避免把 Nullable 等表达式误当作字段长度。
        DbColumn baseColumn = copyColumn(column);
        baseColumn.setDataType(ClickHouseColumnTypeEnum.unwrapType(column.getDataType()));
        return toStandardColumn(baseColumn, ClickHouseColumnTypeEnum.convertToDmType(baseColumn.getDataType()));
    }

    @Override
    public String columns(String dbName, String tableName) {
        return "SELECT " +
                "name AS COLNAME, " +
                "position AS COLPOSITION, " +
                "default_expression AS DATADEFAULT, " +
                "IF(type LIKE 'Nullable(%)', 'Y', 'N') AS NULLABLE, " +
                "type AS DATATYPE, " +
                "CAST(NULL AS Nullable(String)) AS DATALENGTH, " +
                "CAST(NULL AS Nullable(String)) AS DATAPRECISION, " +
                "CAST(NULL AS Nullable(String)) AS DATASCALE, " +
                "IF(is_in_primary_key, 1, 0) AS COLKEY, " +
                "comment AS COLCOMMENT " +
                "FROM system.columns " +
                "WHERE database = '" + dbName + "' " +
                "AND table = '" + tableName + "' " +
                "ORDER BY position";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT " +
                "name AS COLNAME, " +
                "position AS COLPOSITION, " +
                "default_expression AS DATADEFAULT, " +
                "IF(type LIKE 'Nullable(%)', 'Y', 'N') AS NULLABLE, " +
                "type AS DATATYPE, " +
                "CAST(NULL AS Nullable(String)) AS DATALENGTH, " +
                "CAST(NULL AS Nullable(String)) AS DATAPRECISION, " +
                "CAST(NULL AS Nullable(String)) AS DATASCALE, " +
                "IF(is_in_primary_key, 1, 0) AS COLKEY, " +
                "comment AS COLCOMMENT " +
                "FROM system.columns " +
                "WHERE database = '" + dbQueryProperty.getDbName() + "' " +
                "AND table = '" + tableName + "' " +
                "ORDER BY position";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) " +
                "FROM system.tables " +
                "WHERE database = '" + dbQueryProperty.getDbName() + "' " +
                "AND name = '" + tableName + "'";
    }


    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty,
                                                 String tableName,
                                                 String tableComment,
                                                 List<DbColumn> dbColumnList) {
        return generateClickHouseCreateSql(dbQueryProperty, tableName, tableComment, dbColumnList);
    }

    private List<String> generateClickHouseCreateSql(DbQueryProperty dbQueryProperty,
                                                     String tableName,
                                                     String tableComment,
                                                     List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();
        createSql.append("CREATE TABLE IF NOT EXISTS ")
                .append(getTableName(dbQueryProperty, tableName))
                .append(" (\n");
        for (int i = 0; i < columns.size(); i++) {
            DbColumn col = columns.get(i);
            createSql.append("  ")
                    .append(buildColumnDefinition(col));
            if (i < columns.size() - 1) {
                createSql.append(",");
            }
            createSql.append("\n");
        }
        createSql.append(")");
        createSql.append("\nENGINE = ReplacingMergeTree()");
        createSql.append(" ORDER BY ").append(buildOrderBy(columns));
        if (StringUtils.isNotEmpty(tableComment)) {
            createSql.append(" COMMENT '")
                    .append(DatabaseUtil.escapeSingleQuotes(tableComment))
                    .append("'");
        }
        sqlList.add(createSql.toString());
        return sqlList;
    }

    private static String mapClickHouseColumnType(DbColumn col) {
        if (col == null || col.getDataType() == null) {
            return "String";
        }
        String dmType = col.getDataType().trim().toUpperCase();
        switch (dmType) {
            case "VARCHAR":
            case "VARCHAR2":
            case "TIME":
            case "TEXT":
            case "LONGTEXT":
            case "MEDIUMTEXT":
            case "TINYTEXT":
            case "CLOB":
            case "BINARY":
            case "VARBINARY":
            case "TINYBLOB":
            case "BLOB":
            case "MEDIUMBLOB":
            case "LONGBLOB":
            case "JSON":
                return "String";
            case "CHAR":
                return "String";
            case "TINYINT":
                return "Int8";
            case "SMALLINT":
            case "INT2":
                return "Int16";
            case "INT":
            case "INTEGER":
            case "INT4":
            case "MEDIUMINT":
                return "Int32";
            case "BIGINT":
            case "INT8":
                return "Int64";
            case "FLOAT":
            case "REAL":
                return "Float32";
            case "DOUBLE":
                return "Float64";
            case "DECIMAL":
            case "NUMBER":
            case "NUMERIC":
            case "DEC":
                return decimalType(col.getDataLength(), col.getDataScale());
            case "BOOLEAN":
            case "BOOL":
            case "BIT":
                return "Bool";
            case "DATE":
                return "Date";
            case "DATETIME":
            case "TIMESTAMP":
                return "DateTime";
            default:
                return "String";
        }
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ")
                .append(quoteTableName(dbQueryProperty, tableName))
                .append(" ADD COLUMN ")
                .append(buildColumnDefinition(column));
        sqlList.add(sql.toString());
        return sqlList;
    }

    private String buildColumnDefinition(DbColumn column) {
        StringBuilder sql = new StringBuilder();
        sql.append(quoteIdentifier(column.getColName())).append(" ")
                .append(resolveClickHouseType(column));
        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDefault(column.getDataDefault(), column.getDataType()));
        }
        if (StringUtils.isNotEmpty(column.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
        }
        return sql.toString();
    }

    private String resolveClickHouseType(DbColumn column) {
        String type = mapClickHouseColumnType(column);
        boolean nullable = !Boolean.TRUE.equals(column.getColKey()) && !Boolean.TRUE.equals(column.getNullable());
        return nullable ? "Nullable(" + type + ")" : type;
    }

    private String buildOrderBy(List<DbColumn> columns) {
        List<String> keys = new ArrayList<>();
        for (DbColumn column : columns) {
            if (Boolean.TRUE.equals(column.getColKey())) {
                keys.add(quoteIdentifier(column.getColName()));
            }
        }
        if (!keys.isEmpty()) {
            return "(" + String.join(", ", keys) + ")";
        }
        return columns.isEmpty() ? "tuple()" : quoteIdentifier(columns.get(0).getColName());
    }

    private String quoteTableName(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return "`" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
        }
        return "`" + tableName + "`";
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteTableName(property, tableName);
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "`" + identifier + "`";
    }

    private static String wrapDefault(String defaultValue, String logicType) {
        String value = defaultValue.trim();
        String upper = value.toUpperCase();
        if ("NULL".equals(upper) || upper.startsWith("CURRENT") || "NOW".equals(upper) || "SYSDATE".equals(upper)
                || isDefaultFunctionExpression(value)) {
            return value;
        }
        if (isNumericType(logicType)) {
            return value;
        }
        return "'" + DatabaseUtil.escapeSingleQuotes(value) + "'";
    }

    private static boolean isNumericType(String logicType) {
        if (logicType == null) {
            return false;
        }
        switch (logicType.trim().toUpperCase()) {
            case "TINYINT":
            case "SMALLINT":
            case "INT2":
            case "INT":
            case "INTEGER":
            case "INT4":
            case "BIGINT":
            case "INT8":
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
            case "DEC":
            case "FLOAT":
            case "DOUBLE":
            case "REAL":
            case "BOOLEAN":
            case "BOOL":
            case "BIT":
                return true;
            default:
                return false;
        }
    }

    private static String decimalType(String length, String scale) {
        int precision = parseInt(length, 18);
        int scaleValue = parseInt(scale, 0);
        if (precision > 76) {
            precision = 76;
        }
        if (scaleValue < 0) {
            scaleValue = 0;
        }
        if (precision < scaleValue) {
            precision = scaleValue + 1;
        }
        return "Decimal(" + precision + ", " + scaleValue + ")";
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    public String tables(String dbName) {
        return "SELECT name AS TABLENAME, comment AS TABLECOMMENT " +
                "FROM system.tables " +
                "WHERE database = '" + dbName + "'";
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", ifNull(cols.COLUMNCOUNT, 0) AS COLUMNCOUNT"
                : "";
        String columnCountJoinSql = includeColumnCount
                ? "LEFT JOIN (SELECT database, table, count() AS COLUMNCOUNT FROM system.columns GROUP BY " +
                        "database, table) cols ON cols.database = tables.database AND cols.table = tables.name "
                : "";
        return "SELECT name AS TABLENAME, comment AS TABLECOMMENT" +
                columnCountSql +
                " FROM system.tables tables " +
                columnCountJoinSql +
                "WHERE tables.database = '" +
                dbQueryProperty.getDbName() +
                "'";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM `" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
        }

        String fields = columns.stream()
                .map(col -> "`" + col.getColName() + "`")
                .collect(Collectors.joining(", "));

        return "SELECT " + fields + " FROM `" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
    }

    static ClickHouseTypeInfo parseClickHouseType(String rawType) {
        if (rawType == null || rawType.trim().isEmpty()) {
            return new ClickHouseTypeInfo(rawType, null, null, null);
        }

        String inner = rawType.trim();

        boolean isNullable = false;
        if (inner.toUpperCase().startsWith("NULLABLE(") && inner.endsWith(")")) {
            isNullable = true;
            inner = inner.substring("Nullable(".length(), inner.length() - 1).trim();
        }

        String baseType;
        String length = null;
        String precision = null;
        String scale = null;

        Matcher decimalMatcher = Pattern.compile(
                "^([Dd][Ee][Cc][Ii][Mm][Aa][Ll])\\s*\\((\\d+)\\s*,\\s*(\\d+)\\)$").matcher(inner);
        if (decimalMatcher.matches()) {
            baseType = decimalMatcher.group(1);
            precision = decimalMatcher.group(2);
            scale = decimalMatcher.group(3);
            if (isNullable) {
                baseType = "Nullable(" + baseType + ")";
            }
            return new ClickHouseTypeInfo(baseType, length, precision, scale);
        }

        Matcher singleParam = Pattern.compile(
                "^([A-Za-z_]\\w*)\\s*\\((\\d+)\\)$").matcher(inner);
        if (singleParam.matches()) {
            String typeName = singleParam.group(1);
            String param = singleParam.group(2);
            baseType = typeName;
            if (typeName.toUpperCase().startsWith("FIXEDSTRING")) {
                length = param;
            } else if (typeName.toUpperCase().startsWith("DECIMAL") || typeName.toUpperCase().contains("DECIMAL")) {
                scale = param;
            } else if (typeName.toUpperCase().startsWith("DATETIME64")) {
                scale = param;
            }
            if (isNullable) {
                baseType = "Nullable(" + baseType + ")";
            }
            return new ClickHouseTypeInfo(baseType, length, precision, scale);
        }

        baseType = inner;
        if (isNullable) {
            baseType = "Nullable(" + baseType + ")";
        }
        return new ClickHouseTypeInfo(baseType, length, precision, scale);
    }

    static class ClickHouseTypeInfo {
        private final String baseType;
        private final String length;
        private final String precision;
        private final String scale;

        ClickHouseTypeInfo(String baseType, String length, String precision, String scale) {
            this.baseType = baseType;
            this.length = length;
            this.precision = precision;
            this.scale = scale;
        }

        public String getBaseType() { return baseType; }
        public String getLength() { return length; }
        public String getPrecision() { return precision; }
        public String getScale() { return scale; }
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT database AS \"usedSizeDb\", sum(bytes_on_disk) / 1024 / 1024 AS \"usedSizeMb\" " +
                "FROM system.parts WHERE database = '" + dbName + "' AND active GROUP BY database";
    }

    @Override
    public String getDbName() {
        return "SELECT currentDatabase() AS \"databaseName\"";
    }

    @Override
    public String getDbName(DbName dbName) {
        return null;
    }


    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            String rawType = rs.getString("DATATYPE");
            ClickHouseTypeInfo typeInfo = parseClickHouseType(rawType);
            entity.setDataType(typeInfo.getBaseType());
            entity.setDataLength(typeInfo.getLength());
            entity.setDataPrecision(typeInfo.getPrecision());
            entity.setDataScale(typeInfo.getScale());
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
        return validateClickHouseSpecification(tableName, tableComment, columns);
    }


    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(trainToJdbcUrl(dbQueryProperty), dbQueryProperty.getUsername(),
                    dbQueryProperty.getPassword());
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error(e.getMessage());
            throw new DataQueryException("数据库连接失败,稍后重试");
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    throw new DataQueryException("关闭数据库连接出错");
                }
            }
        }
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "INSERT INTO {tableName} ({tableFieldName}) VALUES({tableFieldValue})";
        return StringUtils.replaceEach(sql,
                new String[]{"{tableName}", "{tableFieldName}", "{tableFieldValue}"},
                new String[]{tableName, tableFieldName, tableFieldValue});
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
        return "INSERT INTO " + tableName + " (" + StringUtils.join(quotedColumns, ",") + ") VALUES(" + StringUtils.join(valueHolders, ",") + ")";
    }

    /**
     * 检验表名、表注释和字段是否符合 ClickHouse 数据库规范
     */
    public static List<String> validateClickHouseSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                errors.add("表名 " + tn + " 不符合 ClickHouse 规范（需字母或下划线开头，仅含字母/数字/下划线）");
            }
        }

        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("建议填写表注释");
        }

        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn column : columns) {
                if (column.getColName() == null || column.getColName().trim().isEmpty()) {
                    errors.add("存在空字段名");
                } else if (!column.getColName().matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                    errors.add("字段名 " + column.getColName() + " 不符合 ClickHouse 规范");
                }
                if (column.getDataType() == null || column.getDataType().trim().isEmpty()) {
                    errors.add("字段 " + column.getColName() + " 的数据类型不能为空");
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
        String protocol = MapUtils.getString(property.getConfig(), "protocol", "");
        if (org.apache.commons.lang3.StringUtils.equals("NATIVE", protocol)) {
            url = url + "?protocol=native";
        }
        return url;
    }
}
