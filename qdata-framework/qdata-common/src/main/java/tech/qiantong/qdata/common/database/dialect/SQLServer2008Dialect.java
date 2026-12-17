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
import org.springframework.jdbc.core.RowMapper;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SQLServer 2005 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
@Slf4j
public class SQLServer2008Dialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 按主键索引中的键序号排序，排除非键列。
        return "SELECT t.name AS TABLENAME, c.name AS COLNAME " +
                "FROM sys.tables t JOIN sys.schemas s ON s.schema_id = t.schema_id " +
                "JOIN sys.indexes i ON i.object_id = t.object_id AND i.is_primary_key = 1 " +
                "JOIN sys.index_columns k ON k.object_id = i.object_id AND k.index_id = i.index_id " +
                "JOIN sys.columns c ON c.object_id = k.object_id AND c.column_id = k.column_id " +
                "WHERE s.name = COALESCE(NULLIF(:sid, ''), 'dbo') AND t.name IN (:tableNames) " +
                "AND k.key_ordinal > 0 ORDER BY t.name, k.key_ordinal";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "net.sourceforge.jtds.jdbc.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "GETDATE()";
        }
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "CONVERT(DATE, GETDATE())";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "SYSDATETIME()";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "NEWID()";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CONVERT(TIME, GETDATE())";
        }
        return defaultValue;
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // SQL Server 受 DATEFORMAT / 语言设置影响，采用 ISO 8601 格式（分隔符改为 T）
        return "'" + value.replace(' ', 'T') + "'";
    }

    private static final long MAX_VARCHAR_LENGTH = 8000L;

    @Override
    public String getColumnType(DbColumn column) {
        if (column == null) {
            return null;
        }
        String type = normalizeTypeName(column.getDataType());
        switch (type) {
            case "NUMBER":
            case "NUMERIC":
            case "DECIMAL":
                return "DECIMAL";
            case "TIMESTAMP":
                return "DATETIME";
            case "VARCHAR":
            case "VARCHAR2":
                long varcharLength = DatabaseUtil.getStringToLong(column.getDataLength());
                return varcharLength <= 0 || varcharLength > MAX_VARCHAR_LENGTH ? "VARCHAR(MAX)" : "VARCHAR";
            default:
                return super.getColumnType(column);
        }
    }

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
            case "NTEXT":
            case "XML":
                return toStandardColumn(column, "TEXT");
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "DECIMAL":
            case "NUMERIC":
            case "MONEY":
            case "SMALLMONEY": {
                DbColumn standardColumn = toStandardColumn(column, "NUMBER");
                if (StringUtils.isNotBlank(standardColumn.getDataPrecision())) {
                    // SQL Server max_length is stored in bytes; numeric DDL requires decimal precision.
                    standardColumn.setDataLength(standardColumn.getDataPrecision());
                }
                return standardColumn;
            }
            case "REAL":
                return toStandardColumn(column, "FLOAT");
            case "FLOAT":
                return toStandardColumn(column, "DOUBLE");
            case "BIT":
            case "BOOLEAN":
                return toStandardColumn(column, "TINYINT");
            case "DATE":
                return toStandardColumn(column, "DATE");
            case "TIME":
                return toStandardColumn(column, "TIMESTAMP");
            case "DATETIME":
            case "DATETIME2":
            case "SMALLDATETIME":
            case "DATETIMEOFFSET":
                return toStandardColumn(column, "DATETIME");
            case "TIMESTAMP":
            case "ROWVERSION":
                return toStandardColumn(column, "BLOB");
            case "BINARY":
            case "VARBINARY":
            case "IMAGE":
                return toStandardColumn(column, "BLOB");
            case "UNIQUEIDENTIFIER":
                return toStandardColumn(column, "VARCHAR2");
            default:
                return super.toStandardColumn(column);
        }
    }

    @Override
    public String metadataSchema(Connection connection, DbQueryProperty property) {
        String schema = property.getSid();
        return schema == null || schema.trim().isEmpty() ? "dbo" : schema;
    }

    @Override
    public String quoteIdentifier(String name, DatabaseMetaData metadata) {
        return quoteIdentifier(name, "[", "]");
    }

    @Override
    public boolean supportsBracketQuotedIdentifiers() {
        return true;
    }


    @Override
    public String columns(String dbName, String tableName) {
        String objectName = DatabaseUtil.escapeSingleQuotes(tableName);
        return "select columns.name AS colName, columns.column_id AS COLPOSITION, columns.max_length AS DATALENGTH, columns.precision AS DATAPRECISION, columns.scale AS DATASCALE, " +
                "columns.is_nullable AS NULLABLE, types.name AS DATATYPE, CAST(ep.value  AS NVARCHAR(128)) AS COLCOMMENT, (CASE WHEN e.text LIKE '((%)' AND e.text NOT LIKE '%)%''%' THEN SUBSTRING(e.text, 3, LEN(e.text) - 4) WHEN e.text LIKE '(%' THEN SUBSTRING(e.text, 2, LEN(e.text) - 2) ELSE e.text END) AS DATADEFAULT, " +
                "(CASE WHEN (SELECT ic.column_id FROM sys.indexes idx INNER JOIN sys.index_columns ic ON idx.object_id = ic.object_id AND idx.index_id = ic.index_id WHERE idx.is_primary_key = 1 AND columns.column_id = ic.column_id AND columns.object_id = ic.object_id)  IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY " +
                "from sys.objects objects " +
                "JOIN sys.columns columns ON objects.object_id = columns.object_id " +
                "LEFT JOIN sys.types types ON columns.user_type_id = types.user_type_id " +
                "LEFT JOIN syscomments e ON columns.default_object_id= e.id " +
                "LEFT JOIN sys.extended_properties ep ON ep.major_id = columns.object_id AND ep.minor_id = columns.column_id AND ep.name = 'MS_Description' " +
                "where objects.name = '" + objectName + "' " +
                "AND objects.type IN ('U', 'V') " +
                "order by columns.column_id ";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        String objectName = DatabaseUtil.escapeSingleQuotes(tableName);
        String schemaName = DatabaseUtil.escapeSingleQuotes(
                StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "dbo"));
        return "select columns.name AS colName, columns.column_id AS COLPOSITION, columns.max_length AS DATALENGTH, columns.precision AS DATAPRECISION, columns.scale AS DATASCALE, " +
                "columns.is_nullable AS NULLABLE, types.name AS DATATYPE, CAST(ep.value  AS NVARCHAR(128)) AS COLCOMMENT, (CASE WHEN e.text LIKE '((%)' AND e.text NOT LIKE '%)%''%' THEN SUBSTRING(e.text, 3, LEN(e.text) - 4) WHEN e.text LIKE '(%' THEN SUBSTRING(e.text, 2, LEN(e.text) - 2) ELSE e.text END) AS DATADEFAULT, " +
                "(CASE WHEN (SELECT ic.column_id FROM sys.indexes idx INNER JOIN sys.index_columns ic ON idx.object_id = ic.object_id AND idx.index_id = ic.index_id WHERE idx.is_primary_key = 1 AND columns.column_id = ic.column_id AND columns.object_id = ic.object_id)  IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY " +
                "from sys.objects objects " +
                "JOIN sys.columns columns ON objects.object_id = columns.object_id " +
                "LEFT JOIN sys.types types ON columns.user_type_id = types.user_type_id " +
                "LEFT JOIN syscomments e ON columns.default_object_id= e.id " +
                "LEFT JOIN sys.extended_properties ep ON ep.major_id = columns.object_id AND ep.minor_id = columns.column_id AND ep.name = 'MS_Description' " +
                "where objects.name = '" + objectName + "' " +
                "AND objects.type IN ('U', 'V') " +
                "AND SCHEMA_NAME(objects.schema_id) = '" + schemaName + "' " +
                "order by columns.column_id ";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_CATALOG = '" + dbQueryProperty.getDbName() + "' AND TABLE_SCHEMA = '" + dbQueryProperty.getSid() + "' AND TABLE_NAME = '" + tableName + "';";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String schemaName = StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "dbo");
        return "select tables.name AS TABLENAME, columns.name AS COLNAME, columns.column_id AS COLPOSITION, " +
                "columns.max_length AS DATALENGTH, columns.precision AS DATAPRECISION, columns.scale AS DATASCALE, " +
                "columns.is_nullable AS NULLABLE, types.name AS DATATYPE, CAST(ep.value AS NVARCHAR(128)) AS COLCOMMENT, " +
                "(CASE WHEN e.text LIKE '((%)' AND e.text NOT LIKE '%)%''%' THEN SUBSTRING(e.text, 3, LEN(e.text) - 4) " +
                "WHEN e.text LIKE '(%' THEN SUBSTRING(e.text, 2, LEN(e.text) - 2) ELSE e.text END) AS DATADEFAULT, " +
                "(CASE WHEN (SELECT ic.column_id FROM sys.indexes idx INNER JOIN sys.index_columns ic " +
                "ON idx.object_id = ic.object_id AND idx.index_id = ic.index_id " +
                "WHERE idx.is_primary_key = 1 AND columns.column_id = ic.column_id AND columns.object_id = ic.object_id) " +
                "IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY " +
                "from sys.tables tables " +
                "JOIN sys.columns columns ON tables.object_id = columns.object_id " +
                "LEFT JOIN sys.types types ON columns.user_type_id = types.user_type_id " +
                "LEFT JOIN syscomments e ON columns.default_object_id = e.id " +
                "LEFT JOIN sys.extended_properties ep ON ep.major_id = columns.object_id AND ep.minor_id = columns.column_id AND ep.name = 'MS_Description' " +
                "where SCHEMA_NAME(tables.schema_id) = '" + schemaName + "' " +
                "order by tables.name, columns.column_id ";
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

                // 转换数据类型为SQL Server支持的类型
                switch (columnType) {
                    case "VARCHAR":
                    case "VARCHAR2": // SQL Server不支持VARCHAR2，映射为VARCHAR
                        sql.append("VARCHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        } else {
                            sql.append("(MAX)"); // SQL Server中的VARCHAR默认支持最大长度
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
                        sql.append("INT");
                        break;
                    case "BIGINT":
                        sql.append("BIGINT");
                        break;
                    case "TINYINT":
                        sql.append("SMALLINT");
                        break;
                    case "DECIMAL":
                        sql.append("DECIMAL");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength());
                            if (StringUtils.isNotEmpty(column.getDataScale())) {
                                sql.append(", ").append(column.getDataScale());
                            }
                            sql.append(")");
                        }
                        break;
                    case "FLOAT":
                        sql.append("FLOAT");
                        break;
                    case "DOUBLE":
                        sql.append("FLOAT"); // SQL Server中没有DOUBLE，使用FLOAT
                        break;
                    case "DATE":
                        sql.append("DATE");
                        break;
                    case "DATETIME":
                        sql.append("DATETIME");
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
                appendSqlServerDefaultClause(sql, columnType, column.getDataDefault());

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


        // 添加表备注（SQL Server不直接支持表备注，但可以使用扩展属性等方式）
        if (StringUtils.isNotEmpty(tableComment)) {
            StringBuilder sql = new StringBuilder();
            sql.append("EXEC sys.sp_addextendedproperty @name = N'MS_Description', @value = N'")
                    .append(DatabaseUtil.escapeSingleQuotes(tableComment))
                    .append("', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'")
                    .append(tableName)
                    .append("'\n");
            sqlList.add(sql.toString());
        }

        // 添加字段备注
        for (DbColumn column : dbColumnList) {
            if (StringUtils.isNotEmpty(column.getColComment())) {
                StringBuilder sql = new StringBuilder();
                sql.append("EXEC sys.sp_addextendedproperty @name = N'MS_Description', @value = N'")
                        .append(DatabaseUtil.escapeSingleQuotes(column.getColComment()))
                        .append("', @level0type = N'SCHEMA', @level0name = N'dbo', @level1type = N'TABLE', @level1name = N'")
                        .append(tableName)
                        .append("', @level2type = N'COLUMN', @level2name = N'")
                        .append(column.getColName())
                        .append("'\n");
                sqlList.add(sql.toString());
            }
        }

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

            sql.append("  ").append(this.escapeReservedKeyword(colName)).append(" ");

            String columnTypeResolved = "";
            // 映射 Doris 支持的数据类型
            switch (columnType.toUpperCase()) {
                case "VARCHAR":
                case "NVARCHAR":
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
                case "VARCHAR(MAX)":
                case "TEXT":
                    sql.append("STRING");
                    columnTypeResolved = "STRING";
                    break;
                case "SMALLINT":
                    sql.append("SMALLINT");
                    columnTypeResolved = "SMALLINT";
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    columnTypeResolved = "SMALLINT";
                    break;
                case "INT":
                    sql.append("INT");
                    columnTypeResolved = "INT";
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    columnTypeResolved = "BIGINT";
                    break;
                case "DECIMAL":
                    sql.append(generateColumnSQLDORIS("DECIMAL", column.getDataLength(), column.getDataScale(), 65, 30));
                    columnTypeResolved = "DECIMAL";
                    break;
                case "REAL":
                    sql.append("FLOAT");
                    columnTypeResolved = "FLOAT";
                    break;
                case "FLOAT":
                    sql.append("DOUBLE");
                    columnTypeResolved = "DOUBLE";
                    break;
                case "DATE":
                case "DATETIMEOFFSET":
                case "DATETIME":
                case "DATETIME2":
                case "TIMESTAMP":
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

    @Override
    public String tables(String dbName) {
        return "select tables.name AS TABLENAME, CAST(ep.value AS NVARCHAR(128)) AS TABLECOMMENT " +
                "from sys.tables tables LEFT JOIN sys.extended_properties ep ON ep.major_id = tables.object_id AND ep.minor_id = 0";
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
                ? ", (SELECT COUNT(*) FROM sys.columns cols WHERE cols.object_id = tables.object_id) AS " +
                        "COLUMNCOUNT"
                : "";
        String columnCountSql2 = includeColumnCount
                ? ", (SELECT COUNT(*) FROM sys.columns cols WHERE cols.object_id = objects.object_id) AS " +
                        "COLUMNCOUNT"
                : "";
        if (!includeView) {
            String schemaName = DatabaseUtil.escapeSingleQuotes(
                    StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "dbo"));
            return "select tables.name AS TABLENAME, CAST(ep.value AS NVARCHAR(128)) AS TABLECOMMENT" +
                    columnCountSql +
                    " from sys.tables tables LEFT JOIN sys.extended_properties ep ON ep.major_id = " +
                    "tables.object_id AND " +
                    "ep.minor_id = 0 AND ep.name = 'MS_Description' where SCHEMA_NAME(tables.schema_id) = '" +
                    schemaName +
                    "'";
        }

        String schemaName = DatabaseUtil.escapeSingleQuotes(
                StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "dbo"));
        return "SELECT objects.name AS TABLENAME, CAST(ep.value AS NVARCHAR(4000)) AS TABLECOMMENT" +
                columnCountSql2 +
                ", CASE WHEN objects.type = 'V' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM sys.objects " +
                "objects JOIN " +
                "sys.schemas schemas ON schemas.schema_id = objects.schema_id LEFT JOIN " +
                "sys.extended_properties ep ON " +
                "ep.major_id = objects.object_id AND ep.minor_id = 0 AND ep.name = 'MS_Description' WHERE " +
                "objects.type IN " +
                "('U', 'V') AND schemas.name = '" +
                schemaName +
                "' ORDER BY objects.name";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        String schemaName = StringUtils.defaultIfBlank(dbQueryProperty.getSid(), "dbo");
        return "select tables.name AS TABLENAME, CAST(ep.value AS NVARCHAR(128)) AS TABLECOMMENT " +
                "from sys.tables tables LEFT JOIN sys.extended_properties ep ON ep.major_id = tables.object_id AND ep.minor_id = 0 AND ep.name = 'MS_Description' " +
                "where tables.name='" + tableName + "' " +
                "AND SCHEMA_NAME(tables.schema_id) = '" + schemaName + "'"
                ;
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
        return "SELECT " + fields + " FROM " + getTableName(dbQueryProperty, tableName);
    }


    private static String getOrderByPart(String sql) {
        String loweredString = sql.toLowerCase();
        int orderByIndex = loweredString.indexOf("order by");
        if (orderByIndex != -1) {
            return sql.substring(orderByIndex);
        } else {
            return "";
        }
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        StringBuilder pagingBuilder = new StringBuilder();
        String orderby = getOrderByPart(originalSql);
        String distinctStr = "";

        String loweredString = originalSql.toLowerCase();
        String sqlPartString = originalSql;
        if (loweredString.trim().startsWith("select")) {
            int index = 6;
            if (loweredString.startsWith("select distinct")) {
                distinctStr = "DISTINCT ";
                index = 15;
            }
            sqlPartString = sqlPartString.substring(index);
        }
        pagingBuilder.append(sqlPartString);

        // if no ORDER BY is specified use fake ORDER BY field to avoid errors
        if (StringUtils.isEmpty(orderby)) {
            orderby = "ORDER BY CURRENT_TIMESTAMP";
        }
        StringBuilder sql = new StringBuilder();
        sql.append("WITH selectTemp AS (SELECT ").append(distinctStr).append("TOP 100 PERCENT ")
                .append(" ROW_NUMBER() OVER (").append(orderby).append(") as __row_number__, ").append(pagingBuilder)
                .append(") SELECT * FROM selectTemp WHERE __row_number__ BETWEEN ")
                //FIX#299：原因：mysql中limit 10(offset,size) 是从第10开始（不包含10）,；而这里用的BETWEEN是两边都包含，所以改为offset+1
                .append(offset + 1)
                .append(" AND ")
                .append(offset + count).append(" ORDER BY __row_number__");
        return sql.toString();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT SUM(size/128.0) AS \"usedSizeMb\" FROM sys.master_files WHERE DB_NAME(database_id) = '" + dbName + "'";
    }

    @Override
    public String getDbName() {
        return "SELECT DB_NAME() AS \"databaseName\"";
    }

    @Override
    public String getDbName(DbName dbNameVO) {
        int level = dbNameVO == null ? 1 : dbNameVO.getLevel() + 1;

        if (level == 1) {
            // 第一次：列出所有数据库
            return "SELECT name AS DBNAME, 2 AS TOTALLEVELS " +
                    "FROM sys.databases " +
                    "WHERE name NOT IN ('master','tempdb','model','msdb') " +
                    "ORDER BY name";
        } else if (level == 2) {
            // 第二次：列出某数据库下的所有 schema
            String dbName = dbNameVO.getDbName();
            if (dbName == null || dbName.trim().isEmpty()) {
                throw new IllegalArgumentException("SQLServer level=2 需要上级 dbName");
            }
            // 隐藏固定角色的内置模式，保留由自定义角色持有的业务模式。
            return "SELECT s.name AS DBNAME,  2 AS TOTALLEVELS " +
                    "FROM [" + dbName + "].sys.schemas s " +
                    "JOIN [" + dbName + "].sys.database_principals p ON s.principal_id = p.principal_id " +
                    "WHERE s.name NOT IN ('sys','INFORMATION_SCHEMA') AND p.is_fixed_role = 0 " +
                    "ORDER BY s.name";
        }

        throw new UnsupportedOperationException("SQLServer 仅支持 1~2 层级");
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
        for (int i = 0; i < column.size(); i++) {
            valueHolders.add("?");
        }
        List<String> quotedColumns = new ArrayList<>(column.size());
        for (String col : column) {
            quotedColumns.add(quoteIdentifier(col));
        }
        String writeDataSqlTemplate = new StringBuilder()
                .append(onMergeIntoSQLServerDoString(selectedColumns, column))
                .append("INSERT (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(");")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
    }

    private String onMergeIntoSQLServerDoString(List<String> selectedColumns, List<String> column) {
        StringBuilder sb = new StringBuilder();
        sb.append("MERGE INTO %s A ");

        StringBuilder columnValueStr = new StringBuilder();
        StringBuilder columnStr = new StringBuilder();
        StringBuilder updateSetStr = new StringBuilder();
        for (int i = 0; i < column.size(); i++) {
            if (i != 0) {
                columnValueStr.append(",");
                columnStr.append(",");
            }
            columnValueStr.append("?");
            columnStr.append(quoteIdentifier(column.get(i)));
        }

        Boolean first = true;
        for (int i = 0; i < column.size(); i++) {
            if (selectedColumns.contains(column.get(i))) {
                continue;
            }
            if (!first) {
                updateSetStr.append(",");
            }
            String quoted = quoteIdentifier(column.get(i));
            updateSetStr.append(quoted).append(" = TMP.").append(quoted);
            if (first) {
                first = false;
            }
        }

        sb.append(" USING ( VALUES (").append(columnValueStr).append(" ) ) AS TMP( ").append(columnStr).append(")");

        sb.append(" ON ");
        for (int i = 0; i < selectedColumns.size(); i++) {
            String selectedCol = selectedColumns.get(i);
            String quoted = quoteIdentifier(selectedCol);
            if (i != 0) {
                sb.append(" AND ");
            }
            sb.append(" A.").append(quoted);
            sb.append(" = ");
            sb.append(" TMP.").append(quoted);
        }

        sb.append(" WHEN MATCHED THEN UPDATE SET ");
        sb.append(updateSetStr);
        sb.append(" WHEN NOT MATCHED THEN ");
        return sb.toString();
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
            entity.setColKey("1".equals(rs.getString("COLKEY")) ? true : false);
            entity.setNullable("1".equals(rs.getString("NULLABLE")) ? true : false);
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
    public String quoteNamespace(String name) {
        return quoteHyphenatedNamespace(name, "[", "]");
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getSid())) {
            return quoteNamespace(dbQueryProperty.getSid()) + "." + tableName;
        }

        return tableName;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteNamespace(property.getDbName()) + "." + quoteNamespace(property.getSid()) + "." + tableName;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(trainToJdbcUrl(dbQueryProperty), dbQueryProperty.getUsername(),
                    dbQueryProperty.getPassword());

            // 方法2：执行测试查询（双重验证）
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1")) {
                if (rs.next()) {
                    return true;
                }
            }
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
        return false;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String schema = StringUtils.isNotEmpty(dbQueryProperty.getSid()) ? dbQueryProperty.getSid() : "dbo";
        return "EXEC sys.sp_updateextendedproperty @name = N'MS_Description', @value = N'" + DatabaseUtil.escapeSingleQuotes(tableComment) + "', @level0type = N'SCHEMA', @level0name = N'" + schema + "', @level1type = N'TABLE', @level1name = N'" + tableName + "'";
    }

    // ... existing code ...
    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + colName;
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT PK_").append(tableName).append("_").append(column.getColName());
            sql.append(" PRIMARY KEY (").append(column.getColName()).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ALTER COLUMN ");
            sql.append(column.getColName()).append(" ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(MAX)");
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
                    sql.append("INT");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "DECIMAL":
                    sql.append("DECIMAL");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("FLOAT");
                    break;
                case "DOUBLE":
                    sql.append("FLOAT");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                    sql.append("DATETIME");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            sqlList.add(sql.toString());
        }

        if (StringUtils.isNotEmpty(column.getDataDefault())) {
            String defaultSql = "ALTER TABLE " + fullTableName + " ADD CONSTRAINT DF_" + tableName + "_" + column.getColName()
                    + " DEFAULT " + sqlServerDefaultExpression(column.getDataType(), column.getDataDefault()) + " FOR " + column.getColName();
            sqlList.add(defaultSql);
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            String schema = StringUtils.isNotEmpty(dbQueryProperty.getSid()) ? dbQueryProperty.getSid() : "dbo";
            sqlList.add("EXEC sys.sp_addextendedproperty @name = N'MS_Description', @value = N'"
                    + DatabaseUtil.escapeSingleQuotes(column.getColComment())
                    + "', @level0type = N'SCHEMA', @level0name = N'" + schema
                    + "', @level1type = N'TABLE', @level1name = N'" + tableName
                    + "', @level2type = N'COLUMN', @level2name = N'" + column.getColName() + "'");
        }

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD ");
            sql.append(column.getColName()).append(" ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(MAX)");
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
                    sql.append("INT");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "DECIMAL":
                    sql.append("DECIMAL");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("FLOAT");
                    break;
                case "DOUBLE":
                    sql.append("FLOAT");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                    sql.append("DATETIME");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendSqlServerDefaultClause(sql, columnType, column.getDataDefault());
            }

            sqlList.add(sql.toString());

            sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT PK_").append(tableName).append("_").append(column.getColName());
            sql.append(" PRIMARY KEY (").append(column.getColName()).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD ");
            sql.append(column.getColName()).append(" ");

            String columnType = column.getDataType().toUpperCase();
            switch (columnType) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append("VARCHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(MAX)");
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
                    sql.append("INT");
                    break;
                case "BIGINT":
                    sql.append("BIGINT");
                    break;
                case "TINYINT":
                    sql.append("SMALLINT");
                    break;
                case "DECIMAL":
                    sql.append("DECIMAL");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength());
                        if (StringUtils.isNotEmpty(column.getDataScale())) {
                            sql.append(", ").append(column.getDataScale());
                        }
                        sql.append(")");
                    }
                    break;
                case "FLOAT":
                    sql.append("FLOAT");
                    break;
                case "DOUBLE":
                    sql.append("FLOAT");
                    break;
                case "DATE":
                    sql.append("DATE");
                    break;
                case "DATETIME":
                    sql.append("DATETIME");
                    break;
                default:
                    sql.append(columnType);
                    break;
            }

            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            if (StringUtils.isNotEmpty(column.getDataDefault())) {
                appendSqlServerDefaultClause(sql, columnType, column.getDataDefault());
            }

            sqlList.add(sql.toString());
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            String schema = StringUtils.isNotEmpty(dbQueryProperty.getSid()) ? dbQueryProperty.getSid() : "dbo";
            sqlList.add("EXEC sys.sp_addextendedproperty @name = N'MS_Description', @value = N'"
                    + DatabaseUtil.escapeSingleQuotes(column.getColComment())
                    + "', @level0type = N'SCHEMA', @level0name = N'" + schema
                    + "', @level1type = N'TABLE', @level1name = N'" + tableName
                    + "', @level2type = N'COLUMN', @level2name = N'" + column.getColName() + "'");
        }

        return sqlList;
    }

    protected void appendSqlServerDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(sqlServerDefaultExpression(dataType, defaultValue));
    }

    protected String sqlServerDefaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isSqlServerFunctionDefault(def)
                || isNumericDefault(def)) {
            return def;
        }
        String type = dataType == null ? "" : dataType.trim().toUpperCase();
        if (isSqlServerStringOrTemporalType(type)) {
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

    private boolean isSqlServerFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase();
        return "CURRENT_TIMESTAMP".equals(def)
                || "GETDATE()".equals(def)
                || "SYSDATETIME()".equals(def)
                || "NEWID()".equals(def)
                || "USER_NAME()".equals(def)
                || "CONVERT(DATE, GETDATE())".equals(def)
                || "CONVERT(TIME, GETDATE())".equals(def)
                || "NULL".equals(def)
                || isDefaultFunctionExpression(def);
    }

    private boolean isSqlServerStringOrTemporalType(String dataType) {
        return dataType.contains("CHAR")
                || dataType.contains("TEXT")
                || dataType.contains("DATE")
                || dataType.contains("TIME");
    }
}
