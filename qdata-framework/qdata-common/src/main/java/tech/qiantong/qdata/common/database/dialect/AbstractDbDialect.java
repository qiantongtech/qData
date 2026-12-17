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
import org.apache.hadoop.yarn.webapp.hamlet2.Hamlet;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.util.StringUtils;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.*;
import tech.qiantong.qdata.common.database.exception.DataQueryException;

import javax.sql.DataSource;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 方言抽象类
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
@Slf4j
public abstract class AbstractDbDialect implements DbDialect {

    private static final Pattern CURRENT_DATE_DEFAULT = Pattern.compile("(?i)^(CURRENT[_\\s]+DATE\\s*(?:\\(\\s*\\))?|SYSDATE\\s*(?:\\(\\s*\\))?)$");
    private static final Pattern CURRENT_TIMESTAMP_DEFAULT = Pattern.compile("(?i)^(NOW|SYSDATE|GETDATE|GETUTCDATE|SYSDATETIME|CURRENT[_\\s]+TIMESTAMP|LOCALTIMESTAMP|SYSTIMESTAMP)\\s*(?:\\(\\s*\\d*\\s*\\))?$");
    private static final Pattern CURRENT_TIME_DEFAULT = Pattern.compile("(?i)^(LOCALTIME|CURRENT[_\\s]+TIME)\\s*(?:\\(\\s*\\d*\\s*\\))?$");
    private static final Pattern UUID_DEFAULT = Pattern.compile("(?i)^(UUID|NEWID|SYS_GUID|GEN_RANDOM_UUID|UUID_GENERATE_V4)\\s*(?:\\(\\s*\\))?$");

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        if (column == null) {
            return null;
        }
        DbColumn standardColumn = copyColumn(column);
        standardColumn.setDataDefault(toStandardDefaultFunction(standardColumn.getDataDefault()));
        fillTypeArgumentsFromExpression(standardColumn);
        normalizeTypeArguments(standardColumn);
        return standardColumn;
    }

    protected DbColumn toStandardColumn(DbColumn column, String standardType) {
        if (column == null) {
            return null;
        }
        DbColumn standardColumn = copyColumn(column);
        standardColumn.setDataDefault(toStandardDefaultFunction(standardColumn.getDataDefault()));
        fillTypeArgumentsFromExpression(standardColumn);
        standardColumn.setDataType(standardType);
        normalizeTypeArguments(standardColumn);
        return standardColumn;
    }

    /**
     * 将常见的当前时间默认函数及常用函数统一成达梦函数（qData标准函数），其他表达式保持原样。
     */
    protected String toStandardDefaultFunction(String defaultValue) {
        if (defaultValue == null) {
            return null;
        }
        String expression = defaultValue.trim();
        if (CURRENT_DATE_DEFAULT.matcher(expression).matches()) {
            return expression.toUpperCase(Locale.ROOT).startsWith("CURRENT") ? "CURRENT_DATE" : "SYSDATE";
        }
        if (CURRENT_TIMESTAMP_DEFAULT.matcher(expression).matches()) {
            return "SYSTIMESTAMP";
        }
        if (CURRENT_TIME_DEFAULT.matcher(expression).matches()) {
            return "CURRENT_TIME";
        }
        if (UUID_DEFAULT.matcher(expression).matches()) {
            return "SYS_GUID";
        }
        return defaultValue;
    }

    @Override
    public DbColumn fromStandardColumn(DbColumn column) {
        if (column == null) {
            return null;
        }
        DbColumn targetColumn = copyColumn(column);
        targetColumn.setDataDefault(fromStandardDefaultFunction(targetColumn.getDataDefault()));
        return targetColumn;
    }

    /**
     * 默认方言直接使用达梦标准函数，存在语法差异的方言可覆盖此方法。
     */
    protected String fromStandardDefaultFunction(String defaultValue) {
        return defaultValue;
    }

    /**
     * 判断默认值是否为函数调用，避免建表语句把函数表达式作为字符串加引号。
     */
    protected static boolean isDefaultFunctionExpression(String defaultValue) {
        if (defaultValue == null) {
            return false;
        }
        String expression = defaultValue.trim();
        int argumentStart = expression.indexOf('(');
        if (argumentStart <= 0 || !expression.endsWith(")")) {
            return false;
        }
        String functionName = expression.substring(0, argumentStart).trim();
        return functionName.matches("[A-Za-z_$][A-Za-z0-9_.$]*");
    }

    protected String normalizeTypeName(String dataType) {
        if (dataType == null) {
            return "";
        }
        String normalized = dataType.trim();
        int argumentIndex = normalized.indexOf('(');
        if (argumentIndex > -1) {
            normalized = normalized.substring(0, argumentIndex);
        }
        return normalized.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    protected DbColumn copyColumn(DbColumn sourceColumn) {
        if (sourceColumn == null) {
            return null;
        }
        DbColumn column = new DbColumn();
        column.setTableName(sourceColumn.getTableName());
        column.setColName(sourceColumn.getColName());
        column.setDataType(sourceColumn.getDataType());
        column.setDataLength(sourceColumn.getDataLength());
        column.setDataPrecision(sourceColumn.getDataPrecision());
        column.setDataScale(sourceColumn.getDataScale());
        column.setColKey(sourceColumn.getColKey());
        column.setNullable(sourceColumn.getNullable());
        column.setDataDefault(sourceColumn.getDataDefault());
        column.setColComment(sourceColumn.getColComment());
        column.setColPosition(sourceColumn.getColPosition());
        return column;
    }

    protected void fillTypeArgumentsFromExpression(DbColumn column) {
        if (column == null || column.getDataType() == null) {
            return;
        }
        String dataType = column.getDataType();
        int startIndex = dataType.indexOf('(');
        int endIndex = dataType.lastIndexOf(')');
        if (startIndex < 0 || endIndex <= startIndex) {
            return;
        }
        String[] arguments = dataType.substring(startIndex + 1, endIndex).split(",");
        // 只有数值参数才能填入长度和小数位，时区、枚举值及嵌套类型表达式应忽略。
        if (arguments.length > 0 && arguments[0].trim().matches("\\d+")
                && !org.apache.commons.lang3.StringUtils.isNotBlank(column.getDataLength())) {
            column.setDataLength(arguments[0].trim());
        }
        if (arguments.length > 1 && arguments[1].trim().matches("-?\\d+")
                && !org.apache.commons.lang3.StringUtils.isNotBlank(column.getDataScale())) {
            column.setDataScale(arguments[1].trim());
        }
    }

    protected void normalizeTypeArguments(DbColumn column) {
        if (column == null) {
            return;
        }
        String standardType = normalizeTypeName(column.getDataType());
        if ("NUMBER".equals(standardType) || "DECIMAL".equals(standardType) || "NUMERIC".equals(standardType)) {
            if (!org.apache.commons.lang3.StringUtils.isNotBlank(column.getDataLength())
                    && org.apache.commons.lang3.StringUtils.isNotBlank(column.getDataPrecision())) {
                column.setDataLength(column.getDataPrecision());
            }
        }
        if (("TEXT".equals(standardType) || "CLOB".equals(standardType) || "BLOB".equals(standardType))
                && !org.apache.commons.lang3.StringUtils.isNotBlank(column.getDataLength())) {
            column.setDataLength(null);
        }
    }

    @Override
    public String columns(String dbName, String tableName) {
        return "select column_name AS COLNAME, ordinal_position AS COLPOSITION, column_default AS DATADEFAULT, is_nullable AS NULLABLE, data_type AS DATATYPE, " +
                "character_maximum_length AS DATALENGTH, numeric_precision AS DATAPRECISION, numeric_scale AS DATASCALE, column_key AS COLKEY, column_comment AS COLCOMMENT " +
                "from information_schema.columns where table_schema = '" + dbName + "' and table_name = '" + tableName + "' order by ordinal_position ";
    }

    @Override
    public String tables(String dbName) {
        return "SELECT table_name AS TABLENAME, table_comment AS TABLECOMMENT FROM information_schema.tables where table_schema = '" + dbName + "' ";
    }

    @Override
    public String getPkColumnNames(DbQueryProperty dbQueryProperty, String tableName) {
        return "";
    }


    @Override
    public String getPkColumnNames(DbQueryProperty dbQueryProperty) {
        return "";
    }


    @Override
    public String tablesComment(DbQueryProperty dbQueryProperty, String tableName) {
        return null;
    }

    protected static String quoteHyphenatedNamespace(String name, String prefix, String suffix) {
        if (name == null || name.indexOf('-') < 0) {
            return name;
        }
        return quoteIdentifier(name, prefix, suffix);
    }

    /** Quotes one identifier and escapes any embedded closing delimiter. */
    protected static String quoteIdentifier(String name, String prefix, String suffix) {
        return prefix + name.replace(suffix, suffix + suffix) + suffix;
    }

    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        return tableName;
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        // 获取 分页实际条数
        StringBuilder sqlBuilder = new StringBuilder(originalSql);
        sqlBuilder.append(" LIMIT ").append(offset).append(" , ").append(count);
        return sqlBuilder.toString();
    }

    @Override
    public String count(String sql) {
        return "SELECT COUNT(*) FROM ( " + sql + " ) TEMP";
    }

    @Override
    public String countNew(String tableName, Map<String, Object> params) {
        // 动态构建 WHERE 子句
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM ").append(tableName);
        if (params != null && !params.isEmpty()) {
            countSql.append(buildWhereClause(params));
        }
        return countSql.toString();
    }

    /**
     * 验证连接
     *
     * @param dataSource
     * @param dbQueryProperty
     * @return
     */
    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(0);
        } catch (SQLException e) {
            log.error("数据库连接失败,稍后重试", e);
            throw new DataQueryException("数据库连接失败,稍后重试");
        }
    }


    /**
     * 动态构建 WHERE 子句
     *
     * @param params 参数 Map
     * @return WHERE 子句字符串
     */
    private static String buildWhereClause(Map<String, Object> params) {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1");
        for (String key : params.keySet()) {
            whereClause.append(" AND ").append(key).append(" = :").append(key);
        }
        return whereClause.toString();
    }

    public String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (StringUtils.isEmpty(url)) {
            throw new DataQueryException("无效数据库类型!");
        }
        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        url = url.replace("${dbName}", property.getDbName());
        return url;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        if (!StringUtils.isEmpty(property.getDbName())) {
            return property.getDbName() + "." + tableName;
        }
        return tableName;
    }

    @Override
    public String getDbName(DbName dbName) {
        return null;
    }


    @Override
    public String getDbColumns(DbQueryProperty property) {
        return null;
    }

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        throw new DataQueryException("当前数据库不支持批量查询主键：" + property.getDbType());
    }

    @Override
    public List<String> someInternalSqlDorisGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList, String partitionRule, String bucketRule, Integer replica) {
        return null;
    }

    @Override
    public String generateDropTableSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "DROP TABLE " + tableName;
    }

    @Override
    public List<String> generateUpdateTableSQL(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return null;
    }

    /**
     * 检查是否使用SSL
     *
     * @param property
     * @return
     */
    protected Boolean checkUseSSL(DbQueryProperty property) {
        if (property.getDatasourceConfig().containsKey("useSSL")) {
            Integer useSSL = (Integer) property.getDatasourceConfig().get("useSSL");
            if (useSSL == 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否使用Kerberos
     *
     * @param property
     * @return
     */
    protected static Boolean checkUseKerberos(DbQueryProperty property) {
        if (property.getDatasourceConfig().containsKey("useKerberos")) {
            Integer useSSL = (Integer) property.getDatasourceConfig().get("useKerberos");
            if (useSSL == 1) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty,String tableName) {
        return null;
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        return null;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        return null;
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        return null;
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        return null;
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        return null;
    }

    @Override
    public String getColumnType(DbColumn column) {
        return column == null ? null : column.getDataType();
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return null;
    }

    @Override
    public String getDbName() {
        return null;
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return null;
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return "";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        return "";
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return "";
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return Collections.emptyList();
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "";
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return null;
    }

    @Override
    public RowMapper<DbTable> tableMapper() {
        return null;
    }

    @Override
    public List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, String path) {
        return Collections.emptyList();
    }

    @Override
    public List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, String path, Boolean isDirectory) {
        return Collections.emptyList();
    }
}
