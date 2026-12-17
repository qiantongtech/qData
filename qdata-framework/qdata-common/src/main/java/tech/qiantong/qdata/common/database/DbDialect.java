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

package tech.qiantong.qdata.common.database;

import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.*;
import org.springframework.jdbc.core.RowMapper;

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.exception.ServiceException;

import javax.sql.DataSource;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * Table data query interface
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public interface DbDialect {

    /** Indicates that the SQL namespace is represented by a JDBC catalog. */
    default boolean usesCatalogForTableNamespace() {
        return false;
    }

    /** Resolves the configured schema for JDBC table and column lookup. */
    default String metadataSchema(Connection connection, DbQueryProperty property)
            throws SQLException {
        return usesCatalogForTableNamespace() ? null : connection.getSchema();
    }

    /** Quotes a verified identifier, or returns null if the driver does not support quoting. */
    default String quoteIdentifier(String name, DatabaseMetaData metadata) throws SQLException {
        String quote = metadata.getIdentifierQuoteString().trim();
        return quote.isEmpty() ? null : quote + name.replace(quote, quote + quote) + quote;
    }

    /** Indicates whether SQL expressions support square-bracket identifier quoting. */
    default boolean supportsBracketQuotedIdentifiers() {
        return false;
    }

    /** 创建非 JDBC 数据源的客户端，并保存方言所需的附加状态。 */
    default Object createClient(DbQueryProperty property, Map<String, Object> clientData) throws Exception {
        throw new UnsupportedOperationException("该方言不支持创建非 JDBC 客户端");
    }

    /** 释放客户端资源；不持有连接的客户端无需关闭。 */
    default void closeClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
    }

    List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, String path);

    /** 使用已创建的客户端查询文件，避免重复建立连接。 */
    default List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, Object client,
                                    Map<String, Object> clientData, String path) {
        return getFiles(dbQueryProperty, path);
    }


    List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, String path, Boolean isDirectory);

    /** 使用已创建的客户端查询指定类型的文件。 */
    default List<FileInfo> getFiles(DbQueryProperty dbQueryProperty, Object client,
                                    Map<String, Object> clientData, String path, Boolean isDirectory) {
        return getFiles(dbQueryProperty, path, isDirectory);
    }

    /**
     * 流式获取所有文件
     *
     * @param dbQueryProperty
     * @param client
     * @param clientData
     * @param path 路径
     * @param directory 是否包含目录
     * @return
     */
    default List<FileInfo> getStreamFiles(DbQueryProperty dbQueryProperty, Object client,
                                          Map<String, Object> clientData, String path, Boolean directory) {
        return new ArrayList<>();
    }

    default FileStatistics getFileStatistics(DbQueryProperty dbQueryProperty, String rootPath) {
        String normalizedRootPath = rootPath == null || rootPath.trim().isEmpty()
                ? "/" : rootPath.replace("\\", "/").replaceAll("/+", "/");
        FileStatistics statistics = new FileStatistics();
        Deque<String> directories = new ArrayDeque<>();
        Set<String> visitedPaths = new HashSet<>();
        directories.offer(normalizedRootPath);
        while (!directories.isEmpty()) {
            String path = directories.poll();
            if (!visitedPaths.add(path)) {
                continue;
            }
            List<FileInfo> files = getFiles(dbQueryProperty, path, null);
            for (FileInfo file : files) {
                if (file.isDirectory()) {
                    String childPath = file.getPath();
                    if (childPath != null && !visitedPaths.contains(childPath)) {
                        statistics.addFolder();
                        directories.offer(childPath);
                    }
                } else {
                    statistics.addFile(file.getSize());
                }
            }
        }
        return statistics;
    }

    /** 使用已创建的客户端统计文件信息。 */
    default FileStatistics getFileStatistics(DbQueryProperty dbQueryProperty, Object client,
                                             Map<String, Object> clientData, String rootPath) {
        return getFileStatistics(dbQueryProperty, rootPath);
    }

    default void downloadFile(DbQueryProperty dbQueryProperty, String path, OutputStream outputStream) {
        throw new ServiceException("当前数据源不支持下载文件");
    }

    default void downloadFile(DbQueryProperty dbQueryProperty, Object client, Map<String, Object> clientData, String path, OutputStream outputStream) {
        this.downloadFile(dbQueryProperty, path, outputStream);
    }

    default void deleteFile(DbQueryProperty dbQueryProperty, String path, Boolean directory) {
        throw new ServiceException("当前数据源不支持删除文件");
    }

    default void deleteFile(DbQueryProperty dbQueryProperty, Object client, Map<String, Object> clientData, String path, Boolean directory) {
        this.deleteFile(dbQueryProperty, path, directory);
    }

    default void renameFile(DbQueryProperty dbQueryProperty, String oldPath, String newPath) {
        throw new ServiceException("当前数据源不支持重命名文件");
    }

    default void renameFile(DbQueryProperty dbQueryProperty, Object client, Map<String, Object> clientData, String oldPath, String newPath) {
        this.renameFile(dbQueryProperty, oldPath, newPath);
    }

    default void createDirectory(DbQueryProperty dbQueryProperty, String path) {
        throw new ServiceException("当前数据源不支持新建文件夹");
    }

    default void createDirectory(DbQueryProperty dbQueryProperty, Object client, Map<String, Object> clientData, String path) {
        this.createDirectory(dbQueryProperty, path);
    }

    default Long getRemainingStorage(DbQueryProperty dbQueryProperty) {
        return null;
    }

    default Long getRemainingStorage(DbQueryProperty dbQueryProperty, Object client, Map<String, Object> clientData) {
        return this.getRemainingStorage(dbQueryProperty);
    }

    default Boolean validClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
        return validConnection(null, property);
    }

    /**
     * 获取 JDBC 驱动类名；非 JDBC 数据源默认返回 null。
     */
    default String getDriver() {
        return null;
    }

    RowMapper<DbTable> tableMapper();

    RowMapper<DbColumn> columnMapper();

    /**
     * 将当前方言的原生字段类型转换为平台标准字段类型.
     */
    DbColumn toStandardColumn(DbColumn column);

    /**
     * 将达梦标准列转换为当前方言列。
     */
    DbColumn fromStandardColumn(DbColumn column);

    /**
     * 获取指定表的所有列
     *
     * @param dbName
     * @param tableName
     * @return
     */
    String columns(String dbName, String tableName);

    String columns(DbQueryProperty dbQueryProperty, String tableName);

    /**
     * 获取指定库下所有列
     *
     * @param dbQueryProperty
     * @return
     */
    String getDbColumns(DbQueryProperty dbQueryProperty);

    /**
     * 批量主键查询 SQL，使用 dbName、sid、username、tableNames 命名参数。
     * 结果包含 TABLENAME、COLNAME，并按联合主键的约束顺序排序。
     */
    default String getPrimaryKeys(DbQueryProperty dbQueryProperty) {
        throw new UnsupportedOperationException("当前方言不支持批量查询主键");
    }

    String getPkColumnNames(DbQueryProperty dbQueryProperty, String tableName);

    String getPkColumnNames(DbQueryProperty dbQueryProperty);

    String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName);

    List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList);

    List<String> someInternalSqlDorisGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList, String partitionRule, String bucketRule, Integer replica);

    /**
     * Validate whether the table and column information conforms to DM8 specification requirements.
     *
     * @param tableName    Table name.
     * @param tableComment Table comment.
     * @param columns      Column definition list.
     * @return Returns a list of error messages. If the list is empty, all inputs conform to the specification.
     */
    List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns);

    /**
     * 生成删表 SQL
     */
    String generateDropTableSQL(DbQueryProperty dbQueryProperty, String tableName);

    /**
     * 生成增量添加列的 ALTER TABLE ADD COLUMN SQL 列表
     */
    List<String> generateUpdateTableSQL(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList);

    /**
     * 获取数据库下的 所有表
     *
     * @param dbName
     * @return
     */
    String tables(String dbName);

    String tables(DbQueryProperty dbQueryProperty);

    /**
     * 获取数据库表列表；includeView=true 时同时返回普通视图。
     * 未适配视图的方言保持原有仅查询普通表的行为。
     */
    default String tables(DbQueryProperty dbQueryProperty, boolean includeView) {
        return tables(dbQueryProperty);
    }

    /**
     * 获取表列表，并按需返回字段数量；未适配统计的方言沿用原有查询。
     */
    default String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        return tables(dbQueryProperty, includeView);
    }

    /** 非 JDBC 方言通过客户端读取表，不回退到 JDBC。 */
    default List<DbTable> getTables(DbQueryProperty property, Object client, Map<String, Object> clientData,
                                    boolean includeView, boolean includeColumnCount) {
        throw new UnsupportedOperationException("当前数据源不支持读取表列表");
    }

    /**
     * 获取表信息sql
     * @param dbQueryProperty
     * @param tableName
     * @return
     */
    String table(DbQueryProperty dbQueryProperty,String tableName);

    /**
     * 暂时hive专属
     *
     * @param dbQueryProperty
     * @param tableName
     * @return
     */
    String tablesComment(DbQueryProperty dbQueryProperty, String tableName);

    /** Formats a database or schema name for use as one SQL identifier. */
    default String quoteNamespace(String name) {
        return name;
    }

    String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName);

    /**
     * @param columns
     * @param tableName
     * @param dbQueryProperty
     * @return
     */
    String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty);

    /**
     * Build pagination SQL
     *
     * @param sql
     * @param offset
     * @param count
     * @return
     */
    String buildPaginationSql(String sql, long offset, long count);

    /**
     * Wrap count SQL
     *
     * @param sql
     * @return
     */
    String count(String sql);

    String countNew(String tableName, Map<String, Object> params);

    /**
     * Oracle has a bug where reading long type causes stream closure, requiring special handling
     *
     * @return
     */
    default RowMapper<DbColumn> columnLongMapper() {
        return null;
    }


    /**
     * Get storage size
     *
     * @return
     */
    String getDataStorageSize(String dbName);

    /**
     * Get database name or schema name
     *
     * @return
     */
    String getDbName();

    /**
     * Get database name or schema name
     *
     * @param dbName
     * @return
     */
    String getDbName(DbName dbName);

    /**
     * First-level RowMapper:
     * Maps DBNAME/TOTALLEVELS to DbName
     */
    default RowMapper<DbName> firstLevelMapper(int level) {
        return (ResultSet rs, int rowNum) -> DbName.builder()
                .dbName(rs.getString("DBNAME"))
                .level(level)
                .totalLevels(rs.getInt("TOTALLEVELS"))
                .children(null)
                .build();
    }


//    String getDatabasePhysicalInfo(DbName dbName);


    /**
     * Validate connection
     *
     * @param dataSource
     * @param dbQueryProperty
     * @return
     */
    Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty);

    String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue);

    /**
     * 用数据库特定的引号包裹标识符（字段名、表名等）.
     * MySQL/Doris 使用反引号 `, 标准 SQL 使用双引号 "
     */
    default String quoteIdentifier(String identifier) {
        return "\"" + identifier + "\"";
    }

    /**
     * 将时间字符串（格式 yyyy-MM-dd HH:mm:ss）格式化为当前方言的 SQL 时间字面量。
     * 默认使用单引号字符串；Oracle / DM8 / Oscar 等受 NLS 会话参数影响的方言会覆写为 TO_DATE，
     * DB2 覆写为 TIMESTAMP 字面量，SQL Server 覆写为 ISO 8601 格式。
     *
     * @param value 时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     * @return 该方言下可直接用于 SQL 比较的时间字面量
     */
    default String formatDateTimeLiteral(String value) {
        return "'" + value + "'";
    }

    /**
     * 根据写入端属性生成 INSERT OR UPDATE SQL（用于跨库写入场景）
     *
     * @param writerProperty  写入端数据库属性
     * @param tableName       表名
     * @param selectedColumns 用于匹配（ON 条件）的列
     * @param column          所有列
     * @return SQL 模板，通过 String.format(sql, tableName) 格式化后使用
     */
    default String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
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
                .append(buildMergeIntoFromDual(selectedColumns, column))
                .append("INSERT (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(")")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
    }

    /**
     * 构建 MERGE INTO ... USING (SELECT ... FROM DUAL) TMP ON ... 前缀
     * 供需要标准 MERGE 语法的方言复用
     */
    default String buildMergeIntoFromDual(List<String> selectedColumns, List<String> column) {
        StringBuilder sb = new StringBuilder();
        sb.append("MERGE INTO %s A USING ( SELECT ");

        boolean first = true;
        boolean first1 = true;
        StringBuilder str = new StringBuilder();
        StringBuilder update = new StringBuilder();
        for (String columnHolder : column) {
            if (selectedColumns.contains(columnHolder)) {
                if (!first) {
                    sb.append(",");
                    str.append(" AND ");
                } else {
                    first = false;
                }
                String quoted = quoteIdentifier(columnHolder);
                str.append("TMP.").append(quoted);
                sb.append("?");
                str.append(" = ");
                sb.append(" AS ");
                str.append("A.").append(quoted);
                sb.append(quoted);
            }
        }

        for (String columnHolder : column) {
            if (!selectedColumns.contains(columnHolder)) {
                if (!first1) {
                    update.append(",");
                } else {
                    first1 = false;
                }
                update.append(quoteIdentifier(columnHolder));
                update.append(" = ");
                update.append("?");
            }
        }

        sb.append(" FROM DUAL ) TMP ON (");
        sb.append(str);
        sb.append(" ) WHEN MATCHED THEN UPDATE SET ");
        sb.append(update);
        sb.append(" WHEN NOT MATCHED THEN ");
        return sb.toString();
    }

    String getTableName(DbQueryProperty property, String tableName);

    /**
     * DbQueryProperty转jdbcUrl
     *
     * @param property
     * @return
     */
    String trainToJdbcUrl(DbQueryProperty property);


    /**
     * 获取更改注释的SQL
     * @param dbQueryProperty
     * @param tableName
     * @param tableComment
     * @return
     */
    String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment);

    /**
     * 删除列
     * @param dbQueryProperty
     * @param tableName
     * @param colName
     * @return
     */
    String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName);

    /**
     * Modify column
     * @param dbQueryProperty
     * @param tableName
     * @param column
     * @return
     */
    List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column);

    /**
     * Add column
     * @param dbQueryProperty
     * @param tableName
     * @param column
     * @return
     */
    List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column);

    /**
     * 更新主键
     * @param dbQueryProperty
     * @param tableName
     * @param colKeyDbColumnList
     * @return
     */
    List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList);

    /**
     * Get column type
     * @param column
     * @return
     */
    String getColumnType(DbColumn column);
}
