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
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.enums.MySqlColumnTypeEnum;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OceanBase 数据库方言【MySQL兼容租户】
 * 适配：jdbc:mysql:// 协议连接OB MySQL模式租户
 *
 * @author zhangyuguo
 * @date 2026-07-29
 */
public class OceanBaseDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 按主键约束的字段序号批量返回指定表的主键。
        return "SELECT TABLE_NAME AS TABLENAME, COLUMN_NAME AS COLNAME " +
                "FROM information_schema.key_column_usage " +
                "WHERE TABLE_SCHEMA = :dbName AND TABLE_NAME IN (:tableNames) " +
                "AND CONSTRAINT_NAME = 'PRIMARY' ORDER BY TABLE_NAME, ORDINAL_POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.oceanbase.jdbc.Driver";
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
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "UUID()";
        }
        return defaultValue;
    }

    private static String escapeSqlLiteral(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, MySqlColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }

    /**
     * OceanBase MySQL模式保留关键字
     */
    private static final String[] OB_MYSQL_RESERVED_WORDS = {
            "ACCESSIBLE", "ADD", "ALL", "ALTER", "ANALYZE", "AND", "AS", "ASC", "ASENSITIVE",
            "BEFORE", "BETWEEN", "BIGINT", "BINARY", "BLOB", "BOTH", "BY", "CALL", "CASCADE",
            "CASE", "CHANGE", "CHAR", "CHARACTER", "CHECK", "COLLATE", "COLUMN", "CONDITION",
            "CONSTRAINT", "CONTINUE", "CONVERT", "CREATE", "CROSS", "CURRENT_DATE", "CURRENT_TIME",
            "CURRENT_TIMESTAMP", "CURRENT_USER", "CURSOR", "DATABASE", "DATABASES", "DAY_HOUR",
            "DAY_MICROSECOND", "DAY_MINUTE", "DAY_SECOND", "DEC", "DECIMAL", "DECLARE", "DEFAULT",
            "DELAYED", "DELETE", "DESC", "DESCRIBE", "DETERMINISTIC", "DISTINCT", "DISTINCTROW",
            "DIV", "DOUBLE", "DROP", "DUAL", "EACH", "ELSE", "ELSEIF", "ENCLOSED", "ESCAPED", "EXISTS",
            "EXIT", "EXPLAIN", "FALSE", "FETCH", "FLOAT", "FLOAT4", "FLOAT8", "FOR", "FORCE",
            "FOREIGN", "FROM", "FULLTEXT", "GENERATED", "GET", "GRANT", "GROUP", "HAVING", "HIGH_PRIORITY",
            "IF", "IGNORE", "IN", "INDEX", "INFILE", "INNER", "INOUT", "INSENSITIVE", "INSERT", "INT",
            "INT1", "INT2", "INT3", "INT4", "INT8", "INTEGER", "INTERVAL", "INTO", "IO_AFTER_GTIDS",
            "IO_BEFORE_GTIDS", "IS", "ITERATE", "JOIN", "KEY", "KEYS", "KILL", "LEADING", "LEAVE",
            "LEFT", "LIKE", "LIMIT", "LINEAR", "LINES", "LOAD", "LOCALTIME", "LOCALTIMESTAMP", "LOCK",
            "LONG", "LONGBLOB", "LONGTEXT", "LOOP", "LOW_PRIORITY", "MASTER_BIND", "MASTER_SSL_VERIFY_SERVER_CERT",
            "MATCH", "MAXVALUE", "MEDIUMBLOB", "MEDIUMINT", "MEDIUMTEXT", "MIDDLEINT", "MINUTE_MICROSECOND",
            "MINUTE_SECOND", "MOD", "MODIFIES", "NATURAL", "NOT", "NO_WRITE_TO_BINLOG", "NULL", "NUMERIC",
            "ON", "OPTIMIZE", "OPTION", "OPTIONALLY", "OR", "ORDER", "OUT", "OUTER", "OUTFILE", "PARTITION",
            "PRECISION", "PRIMARY", "PROCEDURE", "PURGE", "RANGE", "READ", "READS", "READ_WRITE", "REAL",
            "RECURSIVE", "REFERENCES", "REGEXP", "RELEASE", "RENAME", "REPEAT", "REPLACE", "REQUIRE", "RESIGNAL",
            "RESTRICT", "RETURN", "REVOKE", "RIGHT", "RLIKE", "SCHEMA", "SCHEMAS", "SECOND_MICROSECOND",
            "SELECT", "SENSITIVE", "SEPARATOR", "SET", "SHOW", "SIGNAL", "SMALLINT", "SPATIAL", "SPECIFIC",
            "SQL", "SQLEXCEPTION", "SQLSTATE", "SQLWARNING", "SQL_BIG_RESULT", "SQL_CALC_FOUND_ROWS", "SQL_SMALL_RESULT",
            "SSL", "STARTING", "STORED", "STRAIGHT_JOIN", "TABLE", "TERMINATED", "THEN", "TINYBLOB", "TINYINT",
            "TINYTEXT", "TO", "TRAILING", "TRIGGER", "TRUE", "UNDO", "UNION", "UNIQUE", "UNLOCK", "UNSIGNED",
            "UPDATE", "USAGE", "USE", "USING", "UTC_DATE", "UTC_TIME", "UTC_TIMESTAMP", "VALUES", "VARBINARY",
            "VARCHAR", "VARCHARACTER", "VARYING", "VIRTUAL", "WHEN", "WHERE", "WHILE", "WITH", "WRITE", "XOR",
            "YEAR_MONTH", "ZEROFILL"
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
            entity.setColKey("PRI".equals(rs.getString("COLKEY")));
            entity.setNullable("YES".equals(rs.getString("NULLABLE")));
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            return entity;
        };
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "select column_name AS COLNAME, ordinal_position AS COLPOSITION, column_default AS DATADEFAULT, is_nullable AS NULLABLE, data_type AS DATATYPE, " +
                "(CASE WHEN character_maximum_length=4294967295 THEN null ELSE character_maximum_length END) AS DATALENGTH, numeric_precision AS DATAPRECISION, numeric_scale AS DATASCALE, column_key AS COLKEY, column_comment AS COLCOMMENT " +
                "from information_schema.columns where table_schema = '" + dbQueryProperty.getDbName() + "' and table_name = '" + tableName + "' order by ordinal_position ";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "table_name              AS TABLENAME, " +
                "column_name             AS COLNAME, " +
                "ordinal_position        AS COLPOSITION, " +
                "column_default          AS DATADEFAULT, " +
                "is_nullable             AS NULLABLE, " +
                "data_type               AS DATATYPE, " +
                "(CASE WHEN character_maximum_length=4294967295 THEN null ELSE character_maximum_length END) AS DATALENGTH, " +
                "numeric_precision       AS DATAPRECISION, " +
                "numeric_scale           AS DATASCALE, " +
                "column_key              AS COLKEY, " +
                "column_comment          AS COLCOMMENT " +
                "FROM information_schema.columns " +
                "WHERE table_schema = '" + dbQueryProperty.getDbName() + "' " +
                "ORDER BY table_name, ordinal_position";
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '" + dbQueryProperty.getDbName() + "' AND table_name = '" + tableName + "';";
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return dbQueryProperty.getDbName() + "." + tableName;
        }
        return tableName;
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        List<String> primaryKeys = new ArrayList<>();
        {
            StringBuilder sql = new StringBuilder();
            // OceanBase MySQL模式 建表【移除 ENGINE=InnoDB，OB不支持】
            sql.append("CREATE TABLE ").append(fullTableName).append(" (\n");

            for (DbColumn column : dbColumnList) {
                String columnType = column.getDataType();
                String colName = column.getColName();

                sql.append("  ").append(this.quoteIdentifier(colName)).append(" ");

                switch (columnType) {
                    case "varchar":
                    case "varchar2":
                    case "VARCHAR":
                    case "VARCHAR2":
                        sql.append("VARCHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "CHAR":
                    case "char":
                        sql.append("CHAR");
                        if (StringUtils.isNotEmpty(column.getDataLength())) {
                            sql.append("(").append(column.getDataLength()).append(")");
                        }
                        break;
                    case "TEXT":
                    case "text":
                        sql.append("TEXT");
                        break;
                    case "INT":
                    case "INTEGER":
                    case "int":
                    case "integer":
                        sql.append("INT");
                        break;
                    case "bigint":
                    case "BIGINT":
                        sql.append("BIGINT");
                        break;
                    case "tinyint":
                    case "TINYINT":
                        sql.append("TINYINT");
                        break;
                    case "NUMERIC":
                    case "NUMBER":
                    case "decimal":
                    case "DECIMAL":
                        sql.append(generateColumnSQLOB("DECIMAL", column.getDataLength(), column.getDataScale(), 65, 30));
                        break;
                    case "float":
                    case "FLOAT":
                        sql.append("FLOAT");
                        break;
                    case "double":
                    case "DOUBLE":
                        sql.append("DOUBLE");
                        break;
                    case "date":
                    case "DATE":
                        sql.append("DATE");
                        break;
                    case "timestamp":
                    case "TIMESTAMP":
                    case "datetime":
                    case "DATETIME":
                        sql.append("DATETIME");
                        break;
                    case "time":
                    case "TIME":
                        sql.append("TIME");
                        break;
                    case "year":
                    case "YEAR":
                        sql.append("YEAR");
                        break;
                    default:
                        sql.append(columnType);
                        break;
                }

                if (!column.getNullable()) {
                    sql.append(" NOT NULL");
                }

                if (StringUtils.isNotEmpty(column.getDataDefault())) {
                    appendOBDefaultClause(sql, columnType, column.getDataDefault());
                } else if (column.getNullable() && !column.getColKey()) {
                    sql.append(" DEFAULT NULL");
                }

                if (StringUtils.isNotEmpty(column.getColComment())) {
                    sql.append(" COMMENT '")
                            .append(DatabaseUtil.escapeSingleQuotes(column.getColComment()))
                            .append("'");
                }

                if (column.getColKey()) {
                    primaryKeys.add(column.getColName());
                }

                sql.append(",\n");
            }

            sql.setLength(sql.length() - 2);
            sql.append("\n");

            if (!primaryKeys.isEmpty()) {
                sql.append(", PRIMARY KEY (");
                for (String pk : primaryKeys) {
                    sql.append(quoteIdentifier(pk)).append(", ");
                }
                sql.setLength(sql.length() - 2);
                sql.append(")");
            }

            sql.append("\n) ");
            // 移除MySQL专属 ENGINE=InnoDB !!!

            if (StringUtils.isNotEmpty(tableComment)) {
                sql.append("COMMENT='").append(DatabaseUtil.escapeSingleQuotes(tableComment));
                sql.append("'\n");
            }
            sqlList.add(sql.toString());
        }
        return sqlList;
    }

    private static String escapeReservedKeyword(String colName) {
        if (colName == null || colName.isEmpty()) {
            return colName;
        }
        for (String reserved : OB_MYSQL_RESERVED_WORDS) {
            if (reserved.equalsIgnoreCase(colName)) {
                return "`" + colName + "`";
            }
        }
        return colName;
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
    }

    private static String generateColumnSQLOB(String columnType, String columnLength, String columnScale, int maxLength, int maxScale) {
        StringBuilder sql = new StringBuilder(columnType);
        if (columnType.equalsIgnoreCase("DECIMAL") || columnType.equalsIgnoreCase("FLOAT")) {
            if (StringUtils.isNotEmpty(columnLength)) {
                int length = Integer.parseInt(columnLength);
                if (length > maxLength) {
                    length = maxLength;
                }
                sql.append("(").append(length);
                if (columnType.equalsIgnoreCase("DECIMAL") && StringUtils.isNotEmpty(columnScale)) {
                    int scale = Integer.parseInt(columnScale);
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
                    " FROM information_schema.tables tables WHERE table_schema = '" +
                    escapeSqlLiteral(dbQueryProperty.getDbName()) +
                    "' AND table_type = 'BASE TABLE' ";
        }

        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN table_type = 'VIEW' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM " +
                "information_schema.tables " +
                "tables WHERE table_schema = '" +
                escapeSqlLiteral(dbQueryProperty.getDbName()) +
                "' AND table_type IN ('BASE TABLE', 'VIEW') ORDER BY table_name";
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT " +
                "FROM information_schema.tables " +
                "WHERE table_schema = '" + dbQueryProperty.getDbName() + "'" +
                " AND table_name = '" + tableName + "' ";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }
        String fields = columns.stream()
                .map(column -> escapeReservedKeyword(column.getColName()))
                .collect(Collectors.joining(", "));
        return "SELECT " + fields + " FROM " + dbQueryProperty.getDbName() + "." + tableName;
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT SUM(data_length) / 1024 / 1024 AS \"usedSizeMb\" FROM information_schema.tables   WHERE table_schema = '" + dbName + "' GROUP BY table_schema";
    }

    @Override
    public String getDbName() {
        return "SELECT DATABASE() AS \"databaseName\"";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return "SELECT schema_name AS DBNAME, 1 AS TOTALLEVELS \n" +
                    "FROM information_schema.schemata\n" +
                    "WHERE schema_name NOT IN ('information_schema','mysql','performance_schema','sys','oceanbase')";
        }
        throw new UnsupportedOperationException("OceanBase MySQL模式仅一层数据库层级");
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
                .append(onDuplicateKeyUpdateString(column))
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
    }

    private String onDuplicateKeyUpdateString(List<String> columnHolders) {
        if (columnHolders == null || columnHolders.size() < 1) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(" ON DUPLICATE KEY UPDATE ");
        boolean first = true;
        for (String col : columnHolders) {
            if (!first) {
                sb.append(",");
            } else {
                first = false;
            }
            String quoted = quoteIdentifier(col);
            sb.append(quoted);
            sb.append("=VALUES(");
            sb.append(quoted);
            sb.append(")");
        }
        return sb.toString();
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
        url = url.replace("${dbName}", property.getDbName());
        if (checkUseSSL(property)) {
            url = url.replace("useSSL=false", "useSSL=true");
            JSONObject sslConfig = (JSONObject) property.getDatasourceConfig().get("sslConfig");
            String trustCertificateKeyStoreUrl = sslConfig.getString("trustCertificateKeyStoreUrl");
            if (StringUtils.indexOf(trustCertificateKeyStoreUrl, "file:") == -1) {
                trustCertificateKeyStoreUrl = "file:" + trustCertificateKeyStoreUrl;
            }
            StringBuilder urlStrBuilder = new StringBuilder(url);
            urlStrBuilder.append("&requireSSL=true")
                    .append("&verifyServerCertificate=true")
                    .append("&trustCertificateKeyStoreUrl=")
                    .append(trustCertificateKeyStoreUrl)
                    .append("&trustCertificateKeyStorePassword=")
                    .append(sslConfig.getString("trustCertificateKeyStorePassword"));
            url = urlStrBuilder.toString();
        }
        return url;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " COMMENT '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        String fullTableName = getTableName(dbQueryProperty, tableName);
        return "ALTER TABLE " + fullTableName + " DROP COLUMN " + escapeReservedKeyword(colName);
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);

        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" MODIFY ");
        sql.append(escapeReservedKeyword(column.getColName())).append(" ");

        String columnType = column.getDataType();
        switch (columnType) {
            case "varchar":
            case "varchar2":
            case "VARCHAR":
            case "VARCHAR2":
                sql.append("VARCHAR");
                if (StringUtils.isNotEmpty(column.getDataLength())) {
                    sql.append("(").append(column.getDataLength()).append(")");
                }
                break;
            case "CHAR":
            case "char":
                sql.append("CHAR");
                if (StringUtils.isNotEmpty(column.getDataLength())) {
                    sql.append("(").append(column.getDataLength()).append(")");
                }
                break;
            case "TEXT":
            case "text":
                sql.append("TEXT");
                break;
            case "INT":
            case "INTEGER":
            case "int":
            case "integer":
                sql.append("INT");
                break;
            case "bigint":
            case "BIGINT":
                sql.append("BIGINT");
                break;
            case "tinyint":
            case "TINYINT":
                sql.append("TINYINT");
                break;
            case "NUMERIC":
            case "NUMBER":
            case "decimal":
            case "DECIMAL":
                sql.append(generateColumnSQLOB("DECIMAL", column.getDataLength(), column.getDataScale(), 65, 30));
                break;
            case "float":
            case "FLOAT":
                sql.append("FLOAT");
                break;
            case "double":
            case "DOUBLE":
                sql.append("DOUBLE");
                break;
            case "date":
            case "DATE":
                sql.append("DATE");
                break;
            case "timestamp":
            case "TIMESTAMP":
            case "datetime":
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
            appendOBDefaultClause(sql, columnType, column.getDataDefault());
        } else if (column.getNullable()) {
            sql.append(" DEFAULT NULL");
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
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
        sql.append(escapeReservedKeyword(column.getColName())).append(" ");

        String columnType = column.getDataType();
        switch (columnType) {
            case "varchar":
            case "varchar2":
            case "VARCHAR":
            case "VARCHAR2":
                sql.append("VARCHAR");
                if (StringUtils.isNotEmpty(column.getDataLength())) {
                    sql.append("(").append(column.getDataLength()).append(")");
                }
                break;
            case "CHAR":
            case "char":
                sql.append("CHAR");
                if (StringUtils.isNotEmpty(column.getDataLength())) {
                    sql.append("(").append(column.getDataLength()).append(")");
                }
                break;
            case "TEXT":
            case "text":
                sql.append("TEXT");
                break;
            case "INT":
            case "INTEGER":
            case "int":
            case "integer":
                sql.append("INT");
                break;
            case "bigint":
            case "BIGINT":
                sql.append("BIGINT");
                break;
            case "tinyint":
            case "TINYINT":
                sql.append("TINYINT");
                break;
            case "NUMERIC":
            case "NUMBER":
            case "decimal":
            case "DECIMAL":
                sql.append(generateColumnSQLOB("DECIMAL", column.getDataLength(), column.getDataScale(), 65, 30));
                break;
            case "float":
            case "FLOAT":
                sql.append("FLOAT");
                break;
            case "double":
            case "DOUBLE":
                sql.append("DOUBLE");
                break;
            case "date":
            case "DATE":
                sql.append("DATE");
                break;
            case "timestamp":
            case "TIMESTAMP":
            case "datetime":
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
            appendOBDefaultClause(sql, columnType, column.getDataDefault());
        } else if (column.getNullable()) {
            sql.append(" DEFAULT NULL");
        }

        if (StringUtils.isNotEmpty(column.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(column.getColComment())).append("'");
        }

        sqlList.add(sql.toString());
        return sqlList;
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        sqlList.add("ALTER TABLE " + fullTableName + " DROP PRIMARY KEY");

        if (colKeyDbColumnList != null && !colKeyDbColumnList.isEmpty()) {
            StringBuilder sql = new StringBuilder();
            sql.append("ALTER TABLE ").append(fullTableName).append(" ADD PRIMARY KEY (");
            for (int i = 0; i < colKeyDbColumnList.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(escapeReservedKeyword(colKeyDbColumnList.get(i).getColName()));
            }
            sql.append(")");
            sqlList.add(sql.toString());
        }
        return sqlList;
    }

    @Override
    public String getColumnType(DbColumn column) {
        String columnType = column.getDataType();
        switch (column.getDataType()) {
            case "varchar":
            case "varchar2":
            case "VARCHAR":
            case "VARCHAR2":
                return "VARCHAR";
            case "CHAR":
            case "char":
                return "CHAR";
            case "TEXT":
            case "text":
                return "TEXT";
            case "INT":
            case "INTEGER":
            case "int":
            case "integer":
                return "INT";
            case "bigint":
            case "BIGINT":
                return "BIGINT";
            case "tinyint":
            case "TINYINT":
                return "TINYINT";
            case "NUMERIC":
            case "NUMBER":
            case "decimal":
            case "DECIMAL":
                return "DECIMAL";
            case "float":
            case "FLOAT":
                return "FLOAT";
            case "double":
            case "DOUBLE":
                return "DOUBLE";
            case "date":
            case "DATE":
                return "DATE";
            case "timestamp":
            case "TIMESTAMP":
            case "datetime":
            case "DATETIME":
                return "DATETIME";
            case "time":
            case "TIME":
                return "TIME";
            case "year":
            case "YEAR":
                return "YEAR";
            default:
                return columnType;
        }
    }

    private void appendOBDefaultClause(StringBuilder sql, String dataType, String defaultValue) {
        if (StringUtils.isBlank(defaultValue)) {
            return;
        }
        sql.append(" DEFAULT ").append(obDefaultExpression(dataType, defaultValue));
    }

    private String obDefaultExpression(String dataType, String defaultValue) {
        String def = normalizeDefaultValue(defaultValue);
        if (StringUtils.isBlank(def)
                || isQuotedDefault(def)
                || isOBFunctionDefault(def)
                || isNumericDefault(def)) {
            return def;
        }
        String type = dataType == null ? "" : dataType.trim().toUpperCase();
        if (isOBStringOrTemporalType(type)) {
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

    private boolean isOBFunctionDefault(String defaultValue) {
        String def = defaultValue.trim().toUpperCase();
        return "CURRENT_TIMESTAMP".equals(def)
                || "CURRENT_DATE".equals(def)
                || "CURRENT_TIME".equals(def)
                || "LOCALTIME".equals(def)
                || "LOCALTIMESTAMP".equals(def)
                || "NOW()".equals(def)
                || "UUID()".equals(def)
                || "NULL".equals(def)
                || isDefaultFunctionExpression(def);
    }

    private boolean isOBStringOrTemporalType(String dataType) {
        return dataType.contains("CHAR")
                || dataType.contains("TEXT")
                || dataType.contains("DATE")
                || dataType.contains("TIME")
                || dataType.contains("YEAR");
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (!org.springframework.util.StringUtils.isEmpty(property.getDbName())) {
            return "`" + property.getDbName() + "`.`" + tableName + "`";
        }
        return tableName;
    }
}
