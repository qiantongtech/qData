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
import tech.qiantong.qdata.common.enums.DorisColumnTypeEnum;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DORIS 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class DorisDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // Doris 通过 PRI 标记唯一键列，DUP 是明细模型的排序键，不能作为主键返回。
        return "SELECT TABLE_NAME AS TABLENAME, COLUMN_NAME AS COLNAME " +
                "FROM information_schema.columns " +
                "WHERE TABLE_SCHEMA = :dbName AND TABLE_NAME IN (:tableNames) " +
                "AND COLUMN_KEY = 'PRI' ORDER BY TABLE_NAME, ORDINAL_POSITION";
    }

    @Override
    public boolean usesCatalogForTableNamespace() {
        return true;
    }

    @Override
    public String quoteIdentifier(String name, DatabaseMetaData metadata) {
        return quoteIdentifier(name, "`", "`");
    }



    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.mysql.cj.jdbc.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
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

    private static final int MAX_VARCHAR_LENGTH = 65533;

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, DorisColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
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
            if (rs.getString("COLKEY") != null) {
                entity.setColKey("1".equals(rs.getString("COLKEY")));
            }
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
                ",(CASE COLUMN_KEY WHEN  'PRI' THEN 1 WHEN  'DUP' THEN 1  ELSE 0 END)  AS COLKEY"+
                ", ordinal_position AS COLPOSITION" +
                ", column_default AS DATADEFAULT" +
                ", is_nullable AS NULLABLE" +
                ", data_type AS DATATYPE" +
                ", character_maximum_length AS DATALENGTH" +
                ", numeric_precision AS DATAPRECISION" +
                ", numeric_scale AS DATASCALE" +
                ", column_comment AS COLCOMMENT " +
                "from information_schema.columns" +
                " where table_schema = '" + dbQueryProperty.getDbName() + "' and table_name = '" + tableName + "' order by ordinal_position ";
    }


    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "select " +
                "table_name              AS TABLENAME, " +
                "column_name AS COLNAME" +
                ", ordinal_position AS COLPOSITION" +
                ",(CASE COLUMN_KEY WHEN  'PRI' THEN 1 WHEN  'DUP' THEN 1  ELSE 0 END)  AS COLKEY"+
                ", column_default AS DATADEFAULT" +
                ", is_nullable AS NULLABLE" +
                ", data_type AS DATATYPE" +
                ", character_maximum_length AS DATALENGTH" +
                ", numeric_precision AS DATAPRECISION" +
                ", numeric_scale AS DATASCALE" +
                ", column_comment AS COLCOMMENT " +
                "from information_schema.columns" +
                " where table_schema = '" + dbQueryProperty.getDbName() + "' order by table_name, ordinal_position ";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT " +
                "COUNT(*)" +
                " FROM information_schema.tables " +
                "WHERE table_schema = '" + dbQueryProperty.getDbName() + "' AND table_name = '" + tableName + "'" +
                "AND table_type = 'BASE TABLE';";
    }

    @Override
    public String quoteNamespace(String name) {
        return quoteHyphenatedNamespace(name, "`", "`");
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return quoteNamespace(dbQueryProperty.getDbName()) + "." + tableName;
        }

        return tableName;
    }

    @Override
    public String getPkColumnNames(DbQueryProperty dbQueryProperty, String tableName) {
        return "SHOW CREATE TABLE " + quoteIdentifier(dbQueryProperty.getDbName()) + "." + quoteIdentifier(tableName);
    }

    @Override
    public String getPkColumnNames(DbQueryProperty dbQueryProperty) {
        return "SHOW CREATE TABLE " + quoteIdentifier(dbQueryProperty.getDbName());
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        List<DbColumn> orderedColumns = orderDorisColumns(dbColumnList);
        List<String> primaryKeys = orderedColumns.stream()
                .filter(DbColumn::getColKey)
                .map(DbColumn::getColName)
                .collect(Collectors.toList());

        sql.append("CREATE TABLE IF NOT EXISTS ")
                .append(getTableName(dbQueryProperty, tableName))
                .append(" (\n");

        for (int i = 0; i < orderedColumns.size(); i++) {
            sql.append("  ").append(buildDorisColumnDefinition(orderedColumns.get(i)));
            sql.append(i < orderedColumns.size() - 1 ? ",\n" : "\n");
        }
        sql.append(") ENGINE=OLAP\n");
        if (!primaryKeys.isEmpty()) {
            sql.append("UNIQUE KEY (").append(joinBacktickColumns(primaryKeys)).append(")\n");
        } else if (!orderedColumns.isEmpty()) {
            sql.append("DUPLICATE KEY (").append(quoteIdentifier(orderedColumns.get(0).getColName())).append(")\n");
        }
        if (StringUtils.isNotEmpty(tableComment)) {
            sql.append("COMMENT '").append(DatabaseUtil.escapeSingleQuotes(tableComment)).append("'\n");
        }
        String hashColumn = primaryKeys.isEmpty() ? orderedColumns.get(0).getColName() : primaryKeys.get(0);
        sql.append("DISTRIBUTED BY HASH(`").append(hashColumn).append("`) BUCKETS 10\n");
        sql.append("PROPERTIES (\"replication_allocation\" = \"tag.location.default: 1\")");
        sqlList.add(sql.toString());
        return sqlList;
    }


    @Override
    public List<String> someInternalSqlDorisGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList, String partitionRule, String bucketRule, Integer replica) {
        List<String> sqlList = new ArrayList<>();
        List<String> primaryKeys = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        sql.append("CREATE TABLE ").append(tableName).append(" (\n");

        for (DbColumn column : dbColumnList) {
            String columnType = normalizeTypeName(column.getDataType());
            String colName = column.getColName();

            sql.append("  ").append(this.quoteIdentifier(colName)).append(" ");

            // 映射 Doris 支持的数据类型
            switch (columnType.toUpperCase()) {
                case "VARCHAR":
                case "VARCHAR2":
                    sql.append(defaultVarchar(column.getDataLength()));
                    break;
                case "CHAR":
                    sql.append("CHAR");
                    if (StringUtils.isNotEmpty(column.getDataLength())) {
                        sql.append("(").append(column.getDataLength()).append(")");
                    } else {
                        sql.append("(1)");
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
                    sql.append("TINYINT");
                    break;
                case "DECIMAL":
                case "NUMERIC":
                case "NUMBER":
                    sql.append(decimalType(column.getDataLength(), column.getDataScale()));
                    break;
                case "FLOAT":
                    sql.append("FLOAT");
                    break;
                case "DOUBLE":
                    sql.append("DOUBLE");
                    break;
                case "DATE":
                case "DATETIME":
                case "TIMESTAMP":
                    sql.append("DATETIME");
                    break;
                default:
                    sql.append("VARCHAR(255)"); // fallback 处理
                    break;
            }

            // NOT NULL
            if (!column.getNullable()) {
                sql.append(" NOT NULL");
            }

            String columnTypeResolved = sql.substring(sql.lastIndexOf(" ") + 1); // 获取当前已拼接的数据类型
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
        boolean isFunction = isDefaultFunctionExpression(def);

        if (isFunction) {
            return " DEFAULT " + def;
        }

        // CHAR / VARCHAR 必须用引号包裹字符串默认值
        if (type.contains("CHAR") || type.contains("TEXT")) {
            // 没有引号就加上
            if (!isQuoted && isNumeric) {
                return " DEFAULT '" + def + "'";
            } else if (isQuoted) {
                return " DEFAULT " + def;
            }
            return ""; // 其他不合法值继续过滤
        }

        // 数值类型禁止 DEFAULT
        if (type.matches(".*(INT|BIGINT|TINYINT|DECIMAL|FLOAT|DOUBLE).*")) {
            return "";
        }

        return "";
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

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                errors.add("表名 " + tn + " 不符合 Doris 规范（需字母或下划线开头，仅含字母/数字/下划线）");
            }
        }

        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            boolean hasKey = false;
            for (DbColumn c : columns) {
                if (c.getColName() == null || c.getColName().trim().isEmpty()) {
                    errors.add("存在空字段名");
                } else if (!c.getColName().matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                    errors.add("字段名 " + c.getColName() + " 不符合 Doris 规范");
                }
                if (c.getDataType() == null || c.getDataType().trim().isEmpty()) {
                    errors.add("字段 " + c.getColName() + " 的数据类型不能为空");
                }
                if (Boolean.TRUE.equals(c.getColKey())) {
                    hasKey = true;
                }
            }
            if (!hasKey) {
                errors.add("表 " + tableName + " 缺少主键（Doris 表需要指定 KEY 列）");
            }
        }
        return errors.isEmpty() ? null : errors;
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
                ? ", (SELECT COUNT(*) FROM information_schema.columns cols WHERE cols.table_schema = " +
                        "tables.table_schema AND cols.table_name = tables.table_name) AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM information_schema.tables tables where table_schema = '" +
                    DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName()) +
                    "'   AND table_type = 'BASE TABLE'";
        }

        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN table_type = 'VIEW' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM " +
                "information_schema.tables " +
                "tables WHERE table_schema = '" +
                DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getDbName()) +
                "' AND table_type IN ('BASE TABLE', 'VIEW') ORDER BY table_name";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT " +
                "FROM information_schema.tables " +
                "WHERE table_schema = '" + dbQueryProperty.getDbName() + "' " +
                "  AND table_type = 'BASE TABLE'" +
                "  AND table_name = '" + tableName + "'";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // 如果没有传入字段，则默认使用 * 查询所有字段
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }
        // 根据传入的 DbColumn 列表获取所有字段名，并用逗号分隔
        String fields = columns.stream()
                .map(column -> escapeReservedKeyword(column.getColName()))
                .collect(Collectors.joining(", "));

        // Construct the final SQL query statement
        return "SELECT " + fields + " FROM " + buildTableNameByDbType(dbQueryProperty, tableName);
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return null;
//        return "SELECT SUM(data_length) / 1024 / 1024 AS \"usedSizeMb\" FROM information_schema.tables   WHERE table_schema = '" + dbName + "' GROUP BY table_schema";
    }

    @Override
    public String getDbName() {
        return "SELECT DATABASE() AS \"databaseName\"";
    }


    @Override
    public String getDbName(DbName req) {
        int level = req == null ? 1 : req.getLevel() + 1;
        // Doris 默认只有 Database 层，总层级=1
        if (level == 1) {
            return "SHOW DATABASES";
        }
        throw new UnsupportedOperationException("Doris 默认仅支持 level=1（Database 层）");
    }

    @Override
    public RowMapper<DbName> firstLevelMapper(int level) {
        return (rs, i) -> DbName.builder()
                .dbName(rs.getString(1))  // Doris 的第一列就是 Database 名
                .level(1)
                .totalLevels(1)
                .build();
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "INSERT INTO {tableName} ({tableFieldName}) values({tableFieldValue}) ON DUPLICATE KEY UPDATE {setValue}";
        sql = StringUtils
                .replace(sql, "{tableName}", tableName)
                .replace("{tableFieldName}", tableFieldName)
                .replace("{tableFieldValue}", tableFieldValue)
                .replace("{setValue}", setValue);
        return sql;
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "`" + identifier + "`";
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
                .append("INSERT INTO %s (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(")")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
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

    private String buildDorisTableIdentifier(DbQueryProperty property, String tableName) {
        if (StringUtils.isBlank(tableName)) {
            throw new IllegalArgumentException("Doris Sink 未配置目标表名称");
        }
        if (StringUtils.contains(tableName, ".")) {
            return StringUtils.remove(tableName, '`');
        }
        if (StringUtils.isBlank(property.getDbName())) {
            throw new IllegalArgumentException("Doris Sink 未配置数据库名称");
        }
        return property.getDbName() + "." + tableName;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " MODIFY COMMENT '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    // ... existing code ...
    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + escapeReservedKeyword(colName);
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = quoteDorisTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD UNIQUE KEY (");
            sql.append(escapeReservedKeyword(column.getColName())).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" MODIFY COLUMN ");
            sql.append(buildDorisColumnDefinition(column));
            sqlList.add(sql.toString());
        }

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = quoteDorisTableName(dbQueryProperty, tableName);

        if (Boolean.TRUE.equals(column.getColKey())) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(buildDorisColumnDefinition(column));
            sqlList.add(sql.toString());

            sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD UNIQUE KEY (");
            sql.append(escapeReservedKeyword(column.getColName())).append(")");
            sqlList.add(sql.toString());
        } else {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD COLUMN ");
            sql.append(buildDorisColumnDefinition(column));
            sqlList.add(sql.toString());
        }

        return sqlList;
    }

    private List<DbColumn> orderDorisColumns(List<DbColumn> columns) {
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

    private String buildDorisColumnDefinition(DbColumn column) {
        StringBuilder sql = new StringBuilder();
        String columnType = mapDorisType(column);
        sql.append(quoteIdentifier(column.getColName())).append(" ")
                .append(columnType);
        if (Boolean.TRUE.equals(column.getColKey()) || !Boolean.TRUE.equals(column.getNullable())) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotBlank(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDorisDefault(column, normalizeTypeName(columnType)));
        }
        if (StringUtils.isNotEmpty(column.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
        }
        return sql.toString();
    }

    @Override
    public String getColumnType(DbColumn column) {
        return mapDorisType(column);
    }

    private String mapDorisType(DbColumn column) {
        if (column == null || StringUtils.isBlank(column.getDataType())) {
            return defaultVarchar(column == null ? null : column.getDataLength());
        }
        String type = normalizeTypeName(column.getDataType());
        switch (type) {
            case "TINYINT":
                return "TINYINT";
            case "SMALLINT":
            case "INT2":
                return "SMALLINT";
            case "INT":
            case "INTEGER":
            case "INT4":
            case "MEDIUMINT":
                return "INT";
            case "BIGINT":
            case "INT8":
                return "BIGINT";
            case "LARGEINT":
                return "LARGEINT";
            case "BOOLEAN":
            case "BOOL":
            case "BIT":
                return "BOOLEAN";
            case "FLOAT":
            case "REAL":
                return "FLOAT";
            case "DOUBLE":
                return "DOUBLE";
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
            case "DEC":
                return decimalType(column.getDataLength(), column.getDataScale());
            case "DATE":
                return "DATE";
            case "DATETIME":
            case "TIMESTAMP":
                return "DATETIME";
            case "TIME":
                return "STRING";
            case "CHAR":
                return "CHAR(" + parseInt(column.getDataLength(), 1) + ")";
            case "VARCHAR":
            case "VARCHAR2":
                return defaultVarchar(column.getDataLength());
            case "TEXT":
            case "LONGTEXT":
            case "MEDIUMTEXT":
            case "TINYTEXT":
            case "CLOB":
            case "JSON":
                return "TEXT";
            case "TINYBLOB":
            case "BLOB":
            case "MEDIUMBLOB":
            case "LONGBLOB":
            case "BINARY":
            case "VARBINARY":
                return "STRING";
            default:
                return defaultVarchar(column.getDataLength());
        }
    }

    private String wrapDorisDefault(DbColumn column, String type) {
        String value = column.getDataDefault().trim();
        if ("NULL".equalsIgnoreCase(value)) {
            return "NULL";
        }
        String literal = DatabaseUtil.unwrapSqlStringLiteral(value);
        if (isNumericType(type)) {
            boolean booleanLiteral = "BOOLEAN".equals(type)
                    && ("true".equalsIgnoreCase(literal) || "false".equalsIgnoreCase(literal));
            if (!booleanLiteral && !DatabaseUtil.isSqlNumericLiteral(literal)) {
                throw new IllegalArgumentException("字段[" + column.getColName() + "]的 " + type + " 默认值必须为数字");
            }
        } else if ("CURRENT_TIMESTAMP".equalsIgnoreCase(value) || "CURRENT_DATE".equalsIgnoreCase(value)
                || "CURRENT_TIME".equalsIgnoreCase(value) || "NOW".equalsIgnoreCase(value)
                || "SYSDATE".equalsIgnoreCase(value) || "TODAY".equalsIgnoreCase(value)
                || isDefaultFunctionExpression(value)) {
            return value;
        }
        // Doris 2.1 accepts literal defaults as strings, including values for numeric columns.
        return "'" + DatabaseUtil.escapeSingleQuotes(literal.replace("\\", "\\\\")) + "'";
    }

    private boolean isNumericType(String logicType) {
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
            case "LARGEINT":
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

    private String decimalType(String length, String scale) {
        int precision = parseInt(length, 18);
        int scaleValue = parseInt(scale, 0);
        if (scaleValue < 0) {
            scaleValue = 0;
        }
        if (precision > 38) {
            precision = 38;
        }
        if (precision < scaleValue) {
            precision = scaleValue + 1;
        }
        return "DECIMAL(" + precision + "," + scaleValue + ")";
    }

    private String defaultVarchar(String length) {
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

    private String quoteDorisTableName(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return quoteNamespace(dbQueryProperty.getDbName()) + "." + quoteIdentifier(tableName);
        }
        return "`" + tableName + "`";
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteDorisTableName(property, tableName);
    }

    private String joinBacktickColumns(List<String> columns) {
        StringBuilder sql = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("`").append(columns.get(i)).append("`");
        }
        return sql.toString();
    }
}
