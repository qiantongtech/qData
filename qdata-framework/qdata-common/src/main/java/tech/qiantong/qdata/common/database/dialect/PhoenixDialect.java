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

import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.fieldtypes.PhoenixDataTypeEnum;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.PhoenixColumnTypeEnum;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Phoenix 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class PhoenixDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 只读取全局表的主键列，排除表头记录和其他租户的同名元数据。
        return "SELECT TABLE_NAME AS TABLENAME, COLUMN_NAME AS COLNAME FROM SYSTEM.CATALOG " +
                "WHERE (TABLE_SCHEM = :dbName OR (TABLE_SCHEM IS NULL AND :dbName IS NULL)) " +
                "AND TENANT_ID IS NULL AND COLUMN_NAME IS NOT NULL AND KEY_SEQ IS NOT NULL " +
                "AND TABLE_NAME IN (:tableNames) ORDER BY TABLE_NAME, KEY_SEQ";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "org.apache.phoenix.jdbc.PhoenixDriver";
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
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIME()";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "UUID()";
        }
        return defaultValue;
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // Phoenix（HBase SQL 层）对字符串隐式转换存在边界，使用 TO_TIMESTAMP 显式转换更稳妥
        return "TO_TIMESTAMP('" + value + "', 'yyyy-MM-dd HH:mm:ss')";
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, PhoenixColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }


    // 定义一个包含常见Phoenix保留关键字的集合（全部转换为大写便于比较）
    private static final String[] Phoenix_RESERVED_WORDS = {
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
            "VIRTUAL", "WHEN", "WHERE", "WITH", "WRITE", "XOR", "YEAR_MONTH", "ZEROFILL",
            // + Phoenix 特有
            "UPSERT", "UNSIGNED_LONG", "SALT", "SALT_BUCKETS", "ARRAY_LENGTH", "NEXT", "VALUE"
    };

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // 如果没有传入字段，则默认使用 * 查询所有字段
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM \"" + dbQueryProperty.getDbName() + "\".\"" + tableName + "\"";
        }

        // 对字段名进行保留字转义处理
        String fields = columns.stream()
                .map(column -> "\"" + escapeReservedKeyword(column.getColName()) + "\"")
                .collect(Collectors.joining(", "));

        // 构造最终查询语句（加上 schema + 表名的转义）
        return "SELECT " + fields + " FROM \"" + dbQueryProperty.getDbName() + "\".\"" + tableName + "\"";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COLUMN_NAME AS COLNAME, " +
                "ORDINAL_POSITION AS COLPOSITION, " +
                "DATA_TYPE AS DATATYPE, " +
                "COLUMN_SIZE AS DATALENGTH, " +
                "DECIMAL_DIGITS AS DATASCALE, " +
                "COLUMN_DEF AS DATADEFAULT, " +
                "KEY_SEQ AS COLKEY, " +
                "REMARKS AS COLCOMMENT, " +
                "NULLABLE " +
                "FROM SYSTEM.CATALOG " +
                "WHERE TABLE_SCHEM = '" + dbQueryProperty.getDbName() + "' " +
                "AND TABLE_NAME = '" + tableName + "' " +
                "AND COLUMN_NAME IS NOT NULL " +
                "ORDER BY ORDINAL_POSITION";
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(PhoenixDataTypeEnum.fromCode(rs.getInt("DATATYPE")));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataPrecision(null);
            entity.setDataScale(rs.getString("DATASCALE"));
            String keySeq = rs.getString("COLKEY");
            entity.setColKey(keySeq != null && !rs.wasNull());
            entity.setNullable(rs.getInt("NULLABLE") == 1);
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            return entity;
        };
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) " +
                "FROM SYSTEM.CATALOG " +
                "WHERE TABLE_SCHEM = '" + dbQueryProperty.getDbName() + "' " +
                "AND TABLE_NAME = '" + tableName + "' " +
                "AND TABLE_TYPE = 'u'";
    }

    /**
     * 没有表备注
     * @param dbQueryProperty
     * @return
     */
    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", COLUMN_COUNT AS COLUMNCOUNT"
                : "";
        return "SELECT TABLE_NAME AS TABLENAME, '' AS TABLECOMMENT" +
                columnCountSql +
                " FROM SYSTEM.CATALOG WHERE TABLE_SCHEM = '" +
                dbQueryProperty.getDbName() +
                "' AND TABLE_TYPE = 'u'";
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
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("SELECT 1");
            return true;
        } catch (SQLException e) {
            throw new DataQueryException("数据库连接失败，稍后重试");
        }
    }

    @Override
    public String getDbName() {
        return null;
    }

    @Override
    public String getDbName(DbName dbName) {
        return null;
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return "UPSERT INTO " + tableName + " (" + tableFieldName + ") VALUES (" + tableFieldValue + ")";
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("[a-zA-Z][a-zA-Z0-9_]*")) {
                errors.add("表名 " + tn + " 不符合 Phoenix 规范（需字母开头，仅含字母/数字/下划线）");
            }
        }
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            boolean hasPk = false;
            for (DbColumn c : columns) {
                if (c.getColName() == null || c.getColName().trim().isEmpty()) {
                    errors.add("存在空字段名");
                } else if (!c.getColName().matches("[a-zA-Z][a-zA-Z0-9_]*")) {
                    errors.add("字段名 " + c.getColName() + " 不符合 Phoenix 规范（需字母开头，仅含字母/数字/下划线）");
                }
                if (Boolean.TRUE.equals(c.getColKey())) {
                    hasPk = true;
                }
            }
            if (!hasPk) {
                errors.add("表 " + tableName + " 缺少主键（Phoenix 建表必须有主键）");
            }
        }
        return errors.isEmpty() ? null : errors;
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return null;
    }


    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        List<String> primaryKeys = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        if (dbColumnList == null || dbColumnList.isEmpty()) {
            throw new IllegalArgumentException("Phoenix 建表字段不能为空");
        }
        for (DbColumn column : dbColumnList) {
            if (Boolean.TRUE.equals(column.getColKey())) {
                primaryKeys.add(quoteIdentifier(column.getColName()));
            }
        }
        if (primaryKeys.isEmpty()) {
            throw new IllegalArgumentException("Phoenix 建表必须至少设置一个主键字段");
        }

        sql.append("CREATE TABLE IF NOT EXISTS ").append(getTableName(dbQueryProperty, tableName)).append(" (\n");

        for (int i = 0; i < dbColumnList.size(); i++) {
            DbColumn column = dbColumnList.get(i);
            sql.append("  ").append(buildPhoenixColumnDefinition(column)).append(",\n");
        }
        sql.setLength(sql.length() - 2);
        sql.append(",\n  CONSTRAINT \"PK_").append(tableName).append("\" PRIMARY KEY (")
                .append(String.join(", ", primaryKeys))
                .append(")");
        sql.append("\n)");

        sqlList.add(sql.toString());
        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder ddl = new StringBuilder();
        ddl.append("ALTER TABLE ").append(quoteTableName(dbQueryProperty, tableName))
                .append(" ADD ").append(buildPhoenixColumnDefinition(column));
        sqlList.add(ddl.toString());
        return sqlList;
    }

    private String buildPhoenixColumnDefinition(DbColumn column) {
        StringBuilder sql = new StringBuilder();
        sql.append(quoteIdentifier(column.getColName())).append(" ")
                .append(mapPhoenixType(column));
        if (Boolean.TRUE.equals(column.getColKey()) || !Boolean.TRUE.equals(column.getNullable())) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDefault(column.getDataDefault(), column.getDataType()));
        }
        return sql.toString();
    }

    private String mapPhoenixType(DbColumn column) {
        String columnType = column.getDataType();
        if (columnType == null) {
            return "VARCHAR";
        }
        switch (columnType.toUpperCase()) {
            case "VARCHAR":
            case "VARCHAR2":
                return "VARCHAR";
            case "TEXT":
            case "LONGTEXT":
            case "MEDIUMTEXT":
            case "TINYTEXT":
            case "CLOB":
            case "JSON":
                return "VARCHAR";
            case "CHAR":
                return "CHAR";
            case "INT":
            case "INTEGER":
            case "INT4":
            case "MEDIUMINT":
                return "INTEGER";
            case "BIGINT":
            case "INT8":
                return "BIGINT";
            case "TINYINT":
                return "TINYINT";
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                return generateColumnSQLPhoenix("DECIMAL", column.getDataLength(), column.getDataScale(), 65, 30);
            case "FLOAT":
            case "REAL":
                return "FLOAT";
            case "DOUBLE":
                return "DOUBLE";
            case "DATE":
                return "DATE";
            case "DATETIME":
            case "TIMESTAMP":
                return "TIMESTAMP";
            case "TIME":
                return "TIME";
            case "BINARY":
                return "BINARY";
            case "VARBINARY":
            case "TINYBLOB":
            case "BLOB":
            case "MEDIUMBLOB":
            case "LONGBLOB":
                return "VARBINARY";
            default:
                return "VARCHAR";
        }
    }

    private String quoteTableName(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return quoteIdentifier(dbQueryProperty.getDbName()) + "." + quoteIdentifier(tableName);
        }
        return quoteIdentifier(tableName);
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteTableName(property, tableName);
    }

    @Override
    public String quoteIdentifier(String name) {
        return "\"" + name + "\"";
    }

    private String wrapDefault(String def, String logicType) {
        String value = def.trim();
        String upper = value.toUpperCase();
        if (upper.equals("NULL") || upper.startsWith("CURRENT") || upper.equals("NOW") || upper.equals("SYSDATE")
                || isDefaultFunctionExpression(value)) {
            return value;
        }
        if (isNumericType(logicType)) {
            return value;
        }
        return "'" + value.replace("'", "''") + "'";
    }

    private boolean isNumericType(String logicType) {
        if (logicType == null) {
            return false;
        }
        switch (logicType.trim().toUpperCase()) {
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "INT2":
            case "INT4":
            case "BIGINT":
            case "INT8":
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
            case "FLOAT":
            case "REAL":
            case "DOUBLE":
            case "BOOLEAN":
            case "BOOL":
            case "BIT":
                return true;
            default:
                return false;
        }
    }


    public static String escapeReservedKeyword(String colName) {
        if (colName == null || colName.isEmpty()) return colName;
        for (String reserved : Phoenix_RESERVED_WORDS) {
            if (reserved.equalsIgnoreCase(colName)) {
                return "\"" + colName + "\"";
            }
        }
        return "\"" + colName + "\""; // Phoenix 推荐全字段加引号
    }
    public static String generateColumnSQLPhoenix(String columnType, String columnLength, String columnScale, int maxLength, int maxScale) {
        StringBuilder sql = new StringBuilder(columnType);

        // 仅当是需要长度和小数位数的类型时，才处理长度
        if (columnType.equalsIgnoreCase("DECIMAL") || columnType.equalsIgnoreCase("FLOAT")) {
            if (StringUtils.isNotEmpty(columnLength)) {
                int length = NumberUtils.toInt(columnLength, 18); // 防止 NumberFormatException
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


//---------------------------------------------------------------------------------------------------------------------------------------------------


}
