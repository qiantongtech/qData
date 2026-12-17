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

package tech.qiantong.qdata.common.database.query;

import cn.hutool.db.ds.simple.SimpleDataSource;
import com.alibaba.fastjson2.JSONObject;
import com.zaxxer.hikari.HikariDataSource;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbObjectType;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.*;
import tech.qiantong.qdata.common.database.datasource.AbstractDataSourceFactory;
import tech.qiantong.qdata.common.database.datasource.DefaultDataSourceFactoryBean;
import tech.qiantong.qdata.common.database.dialect.FileDialect;
import tech.qiantong.qdata.common.database.dialect.OracleDialect;
import tech.qiantong.qdata.common.database.dialect.OdpsDialect;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.exception.ServiceException;

import javax.sql.DataSource;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Setter
public abstract class AbstractDbQueryFactory implements DbQuery {

    AbstractDataSourceFactory dataSourceFactory = new DefaultDataSourceFactoryBean();

    protected DataSource dataSource;

    protected JdbcTemplate jdbcTemplate;

    /** 非 JDBC 查询使用的方言客户端及其附加状态。 */
    private Object client;
    private Map<String, Object> clientData;

    private RedisClient redisClient;
    protected StatefulRedisConnection<String, String> redisConnection;


    protected DbDialect dbDialect;

    private DbQueryProperty dbQueryProperty;


    @Override
    public Connection getConnection() {
        try {
            DbType dbType = DbType.getDbType(dbQueryProperty.getDbType());
            String jdbcUrl = trainToJdbcUrl(dbQueryProperty);
            if (DbType.DM8.getDb().equals(dbType.getDb()) && jdbcUrl.startsWith("jdbc:dm")) {
                return DriverManager.getConnection(trainToJdbcUrl(dbQueryProperty), dbQueryProperty.getUsername(),
                        dbQueryProperty.getPassword());
            }
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataQueryException("db.error.connection", "Failed to get database connection");
        }
    }

    @Override
    public boolean valid() {
        if (client != null) {
            return dbDialect.validClient(dbQueryProperty, client, clientData);
        }
        return dbDialect.validConnection(dataSource, dbQueryProperty);
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return dbDialect.quoteIdentifier(identifier);
    }

    @Override
    public void close() {
        if (client != null) {
            dbDialect.closeClient(dbQueryProperty, client, clientData);
            return;
        }
        DbType dbType = DbType.getDbType(dbQueryProperty.getDbType());
        if (DbType.KAFKA.getDb().equals(dbType.getDb())
                || DbType.HDFS.getDb().equals(dbType.getDb())
                || DbType.RABBITMQ.getDb().equals(dbType.getDb())
                || DbType.FTP.getDb().equals(dbType.getDb())
                || DbType.OSS_ALIYUN.getDb().equals(dbType.getDb())) {
            return;
        } else if (DbType.REDIS.getDb().equals(dbType.getDb())) {
            if (redisConnection != null) {
                redisConnection.close();   // Close connection
            }
            if (redisClient != null) {
                redisClient.shutdown();    // Close client resources
            }
            return;
        }

        if (dataSource instanceof HikariDataSource) {
            ((HikariDataSource) dataSource).close();
        } else if (dataSource instanceof SimpleDataSource) {
            ((SimpleDataSource) dataSource).close();
        } else {
            throw new DataQueryException("db.error.invalid.datasource", "Invalid datasource type");
        }
    }

    @Override
    public List<DbColumn> getTableColumns(String dbName, String tableName) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.getTableColumns(dbQueryProperty, tableName);
        }
        String sql = dbDialect.columns(dbName, tableName);
        System.out.println(sql);
        if (dbDialect instanceof OracleDialect) {
            List<DbColumn> longColumns = jdbcTemplate.query(sql, dbDialect.columnLongMapper());
            List<DbColumn> queryColumns = jdbcTemplate.query(sql, dbDialect.columnMapper());
            for (int i = 0; i < longColumns.size(); i++) {
                DbColumn longColumn = longColumns.get(i);
                DbColumn otherColumn = queryColumns.get(i);
                otherColumn.setDataDefault(longColumn.getDataDefault());
            }
            return queryColumns;
        }
        return jdbcTemplate.query(sql, dbDialect.columnMapper());
    }

    @Override
    public List<DbColumn> getDbColumns(DbQueryProperty dbQueryProperty) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.listDbColumns(dbQueryProperty);
        }
        String sql = dbDialect.getDbColumns(dbQueryProperty);
        System.out.println(sql);
        if (dbDialect instanceof OracleDialect) {
            List<DbColumn> longColumns = jdbcTemplate.query(sql, dbDialect.columnLongMapper());
            List<DbColumn> queryColumns = jdbcTemplate.query(sql, dbDialect.columnMapper());
            for (int i = 0; i < longColumns.size(); i++) {
                DbColumn longColumn = longColumns.get(i);
                DbColumn otherColumn = queryColumns.get(i);
                otherColumn.setDataDefault(longColumn.getDataDefault());
            }
            return queryColumns;
        }
        List<DbColumn> query = jdbcTemplate.query(sql, dbDialect.columnMapper());
        if (CollectionUtils.isEmpty(query)) {
            return query;
        }
        if (DbType.DORIS.getDb().equals(dbQueryProperty.getDbType())) {
            // SHOW CREATE TABLE requires a table, and keys must be scoped to that table.
            Map<String, Set<String>> keysByTable = new HashMap<>();
            for (DbColumn column : query) {
                String tableName = column.getTableName();
                Set<String> keys = keysByTable.get(tableName);
                if (keys == null) {
                    keys = getTableColumns(dbQueryProperty, tableName).stream()
                            .filter(c -> Boolean.TRUE.equals(c.getColKey()))
                            .map(DbColumn::getColName)
                            .collect(Collectors.toSet());
                    keysByTable.put(tableName, keys);
                }
                column.setColKey(keys.contains(column.getColName()));
            }
        }
        return query;
    }

    @Override
    public Map<String, List<String>> getPrimaryKeys(DbQueryProperty dbQueryProperty, List<String> tableNameList) {
        Map<String, List<String>> primaryKeys = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(tableNameList)) {
            return primaryKeys;
        }
        for (String tableName : tableNameList) {
            primaryKeys.putIfAbsent(tableName, new ArrayList<>());
        }

        if (DbType.ODPS.getDb().equalsIgnoreCase(dbQueryProperty.getDbType())) {
            for (Map.Entry<String, List<String>> entry : primaryKeys.entrySet()) {
                for (DbColumn column : getTableColumns(dbQueryProperty, entry.getKey())) {
                    if (Boolean.TRUE.equals(column.getColKey())) {
                        entry.getValue().add(column.getColName());
                    }
                }
            }
            return primaryKeys;
        }

        // 表名作为查询值绑定，不拼接标识符；一次查询覆盖所有去重后的表名。
        String sql = dbDialect.getPrimaryKeys(dbQueryProperty);
        Map<String, Object> params = new HashMap<>();
        params.put("dbName", dbQueryProperty.getDbName());
        params.put("sid", dbQueryProperty.getSid());
        params.put("username", dbQueryProperty.getUsername());
        params.put("tableNames", new ArrayList<>(primaryKeys.keySet()));
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        namedJdbcTemplate.query(sql, params, rs -> {
            List<String> columns = primaryKeys.get(rs.getString("TABLENAME"));
            if (columns != null) {
                columns.add(rs.getString("COLNAME"));
            }
        });
        return primaryKeys;
    }

    @Override
    public List<DbColumn> getTableColumns(DbQueryProperty dbQueryProperty, String tableName) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.getTableColumns(dbQueryProperty, tableName);
        }
        String sql = dbDialect.columns(dbQueryProperty, tableName);
        System.out.println(sql);
        if (dbDialect instanceof OracleDialect) {
            List<DbColumn> longColumns = jdbcTemplate.query(sql, dbDialect.columnLongMapper());
            List<DbColumn> queryColumns = jdbcTemplate.query(sql, dbDialect.columnMapper());
            for (int i = 0; i < longColumns.size(); i++) {
                DbColumn longColumn = longColumns.get(i);
                DbColumn otherColumn = queryColumns.get(i);
                otherColumn.setDataDefault(longColumn.getDataDefault());
            }
            return queryColumns;
        }
        List<DbColumn> query = jdbcTemplate.query(sql, dbDialect.columnMapper());
        if (CollectionUtils.isEmpty(query)) {
            return query;
        }
        if (DbType.DORIS.getDb().equals(dbQueryProperty.getDbType())) {
            String pkColumnNames = dbDialect.getPkColumnNames(dbQueryProperty, tableName);
            List<String> pkList = new ArrayList<>();

            jdbcTemplate.query(pkColumnNames, rs -> {
                String createTableSql = rs.getString(2); // Column 2 is the complete DDL
                Pattern pattern = Pattern.compile("(UNIQUE|PRIMARY) KEY\\s*\\(([^)]+)\\)", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(createTableSql);
                if (matcher.find()) {
                    String keys = matcher.group(2);
                    Arrays.stream(keys.split(","))
                            .map(col -> col.replace("`", "").trim())
                            .forEach(pkList::add);
                }
            });
            for (DbColumn column : query) {
                column.setColKey(pkList.contains(column.getColName()));
            }
        }
        return query;
    }

    @Override
    public WarehouseTableMetadata getWarehouseTableMetadata(DbQueryProperty property, String tableName) {
        boolean starRocks = DbType.STAR_ROCKS.getDb().equals(property.getDbType());
        if (!starRocks && !DbType.DORIS.getDb().equals(property.getDbType())) {
            throw new DataQueryException("仅支持读取 Doris 和 StarRocks 的目标表模型");
        }

        String databaseName = property.getDbName();
        Object configuredCatalog = starRocks && property.getDatasourceConfig() != null
                ? property.getDatasourceConfig().get("catalogName") : null;
        String catalog = configuredCatalog == null ? "" : configuredCatalog.toString();
        boolean hasCatalog = !catalog.trim().isEmpty();
        String qualifiedTable = (hasCatalog ? quoteWarehouseIdentifier(catalog) + "." : "")
                + quoteWarehouseIdentifier(databaseName) + "." + quoteWarehouseIdentifier(tableName);
        List<String> definitions = jdbcTemplate.query("SHOW CREATE TABLE " + qualifiedTable,
                (rs, rowNum) -> rs.getString(2));
        if (definitions.isEmpty()) {
            throw new DataQueryException("未读取到目标表定义，请确认目标表存在");
        }
        WarehouseTableKey tableKey = WarehouseTableKey.fromCreateTable(definitions.get(0));

        String columnsSql = "SELECT column_name AS COLNAME, ordinal_position AS COLPOSITION,"
                + " column_default AS DATADEFAULT, is_nullable AS NULLABLE, data_type AS DATATYPE,"
                + " character_maximum_length AS DATALENGTH, numeric_precision AS DATAPRECISION,"
                + " numeric_scale AS DATASCALE, column_comment AS COLCOMMENT, 0 AS COLKEY"
                + " FROM information_schema.columns WHERE table_schema = ? AND table_name = ?"
                + (hasCatalog ? " AND table_catalog = ?" : "") + " ORDER BY ordinal_position";
        Object[] args = hasCatalog ? new Object[]{databaseName, tableName, catalog} : new Object[]{databaseName, tableName};
        List<DbColumn> columns = jdbcTemplate.query(columnsSql, dbDialect.columnMapper(), args);
        if (columns.isEmpty()) {
            throw new DataQueryException("未读取到目标表字段，请检查目标表及读取权限");
        }
        for (DbColumn column : columns) {
            column.setColKey(tableKey.getKeyFields().contains(column.getColName()));
        }
        return new WarehouseTableMetadata(tableKey, columns);
    }

    private static String quoteWarehouseIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty() || identifier.indexOf('\0') >= 0) {
            throw new DataQueryException("库名和表名不能为空或包含无效字符");
        }
        return "`" + identifier.replace("`", "``") + "`";
    }

    @Override
    public int generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        String sql = dbDialect.generateCheckTableExistsSQL(dbQueryProperty, tableName);
        System.out.println(sql);
        //hive does not support
        if (DbType.HIVE.getDb().equals(dbQueryProperty.getDbType())) {
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
            return CollectionUtils.isEmpty(result) ? 0 : result.size();
        } else {
            return this.isTableExists(sql);
        }
    }

    @Override
    public List<String> generateCreateTableSQL(DbQueryProperty dbQueryProperty, String tableName, String tableComment,
                                               List<DbColumn> dbColumnList) {
        List<String> sql = dbDialect.someInternalSqlGenerator(dbQueryProperty, tableName, tableComment, dbColumnList);
        return sql;
    }

    @Override
    public List<String> generateDorisCreateTableSQL(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList, String partitionRule, String bucketRule, Integer replica) {
//        DbDialect otherDialect = DialectFactory.getDialect(DbType.getDbType(dbQueryProperty.getDbType()));
        List<String> sql = dbDialect.someInternalSqlDorisGenerator(dbQueryProperty, tableName, tableComment, dbColumnList, partitionRule, bucketRule, replica);
        return sql;
    }

    @Override
    public int createCollectionWithSchema(DbQueryProperty dbQueryProperty, String tableName, String tableComment,
                                          List<DbColumn> dbColumnList) {

        List<String> sql = dbDialect.someInternalSqlGenerator(dbQueryProperty, tableName, tableComment, dbColumnList);

        for (String string : sql) {
            this.execute(string);
        }
        return 1;
    }

    @Override
    public List<DbTable> getTables(String dbName) {
        if (client != null) {
            return getTables(dbQueryProperty);
        }
        String sql = dbDialect.tables(dbName);
        return jdbcTemplate.query(sql, dbDialect.tableMapper());
    }

    @Override
    public List<DbTable> getTables(DbQueryProperty dbQueryProperty) {
        return getTables(dbQueryProperty, false, false);
    }

    @Override
    public List<DbTable> getTables(DbQueryProperty dbQueryProperty, boolean includeView) {
        return getTables(dbQueryProperty, includeView, false);
    }

    @Override
    public List<DbTable> getTables(DbQueryProperty dbQueryProperty, boolean includeView,
                                   boolean includeColumnCount) {
        if (client != null) {
            return dbDialect.getTables(dbQueryProperty, client, clientData,
                    includeView, includeColumnCount);
        }
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.getTables(dbQueryProperty);
        }
        if (DbType.HIVE.getDb().equals(dbQueryProperty.getDbType())) {
            String sql = dbDialect.tables(dbQueryProperty, includeView, includeColumnCount);
            List<DbTable> query = jdbcTemplate.query(sql, (resultSet, rowNumber) ->
                    mapTableWithType(resultSet, rowNumber, includeView));
            for (DbTable dbTable : query) {
                String tablesCommentSql = dbDialect.tablesComment(dbQueryProperty, dbTable.getTableName());
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(tablesCommentSql);
                String comment = null;
                for (Map<String, Object> row : rows) {
                    if ("comment".equalsIgnoreCase(String.valueOf(row.get("col_name")))) {
                        comment = String.valueOf(row.get("data_type")); // Hive will put the comments in this column
                        break;
                    }
                }
                dbTable.setTableComment(comment);
                if (includeColumnCount) {
                    // 只读取结果集元数据，避免 DESCRIBE 重复统计分区字段。
                    String columnSql = "SELECT * FROM " + quoteHiveIdentifier(dbQueryProperty.getDbName())
                            + "." + quoteHiveIdentifier(dbTable.getTableName()) + " WHERE 1 = 0";
                    dbTable.setColumnCount(jdbcTemplate.query(columnSql,
                            resultSet -> {
                                return Integer.valueOf(resultSet.getMetaData().getColumnCount());
                            }));
                }
            }
            return query;
        } else {
            String sql = dbDialect.tables(dbQueryProperty, includeView, includeColumnCount);
            return jdbcTemplate.query(sql, (resultSet, rowNumber) ->
                    mapTableWithType(resultSet, rowNumber, includeView));
        }
    }

    private DbTable mapTableWithType(ResultSet resultSet, int rowNumber, boolean includeView) throws SQLException {
        DbTable table = dbDialect.tableMapper().mapRow(resultSet, rowNumber);
        if (table != null) {
            String type = includeView && DatabaseUtil.hasColumn(resultSet, "TABLETYPE")
                    ? resultSet.getString("TABLETYPE") : null;
            table.setTableType(StringUtils.hasText(type) ? type : DbObjectType.TABLE);
        }
        return table;
    }

    private String quoteHiveIdentifier(String identifier) {
        return "`" + identifier.replace("`", "``") + "`";
    }

    @Override
    public List<DbName> getDbNames(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (DbType.KINGBASE8.getDb().equals(dbQueryProperty.getDbType())
                || DbType.POSTGRE_SQL.getDb().equals(dbQueryProperty.getDbType())) {

        }

        String sql = dbDialect.getDbName(dbName);
        return jdbcTemplate.query(sql, dbDialect.firstLevelMapper(level));
    }

    @Override
    public List<FileInfo> getFiles(String path) {
        return dbDialect.getFiles(dbQueryProperty, client, clientData, path);
    }

    @Override
    public List<FileInfo> getFiles(String path, Boolean isDirectory) {
        return dbDialect.getFiles(dbQueryProperty, client, clientData, path, isDirectory);
    }

    @Override
    public List<FileInfo> getStreamFiles(String path, Boolean directory) {
        return dbDialect.getStreamFiles(dbQueryProperty, client, clientData, path, directory);
    }

    @Override
    public FileStatistics getFileStatistics(String rootPath) {
        return dbDialect.getFileStatistics(dbQueryProperty, client, clientData, rootPath);
    }

    @Override
    public int executeCountSql(String sql) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.executeCountSql(dbQueryProperty, sql);
        }
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public int count(String sql) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.count(dbQueryProperty, sql);
        }
        return jdbcTemplate.queryForObject(dbDialect.count(sql), Integer.class);
    }

    @Override
    public int count(String sql, Object[] args) {
        return jdbcTemplate.queryForObject(dbDialect.count(sql), args, Integer.class);
    }

    @Override
    public int count(String sql, Map<String, Object> params) {
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        return namedJdbcTemplate.queryForObject(dbDialect.count(sql), params, Integer.class);
    }

    @Override
    public int countNew(String sql, Map<String, Object> params) {
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        return namedJdbcTemplate.queryForObject(dbDialect.countNew(sql, params), params, Integer.class);
    }

    @Override
    public int countNew(String tableName, DbQueryProperty dbQueryProperty, String where) {
        return countNew(dbDialect.buildTableNameByDbType(dbQueryProperty, StringUtils.isEmpty(where) ? tableName : tableName + " where " + where), new HashMap<>());
    }

    @Override
    public List<Map<String, Object>> queryList(String sql) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.queryList(dbQueryProperty, sql);
        }
        return jdbcTemplate.query(sql, new MyRowMapper());
    }

    @Override
    public List<Map<String, Object>> queryDbColumnByList(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty, long offset, long size) {
        String sql = dbDialect.buildQuerySqlFields(columns, tableName, dbQueryProperty);
        String pageSql = dbDialect.buildPaginationSql(sql, offset, size);
        return jdbcTemplate.query(pageSql, new MyRowMapper());
    }

    @Override
    public List<Map<String, Object>> queryDbColumnByList(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty, String where, List<Map> orderByList, long offset, long size) {
        String sql = dbDialect.buildQuerySqlFields(columns, tableName, dbQueryProperty);
        sql = StringUtils.isEmpty(where) ? sql : sql + " where " + where;
        if (CollectionUtils.isNotEmpty(orderByList)) {
            StringBuilder orderBySql = new StringBuilder(" ORDER BY ");
            for (int i = 0; i < orderByList.size(); i++) {
                Map map = orderByList.get(i);
                String orderByColumn = MapUtils.getString(map, "orderByColumn");
                String isAsc = MapUtils.getString(map, "isAsc", "desc");

                if (tech.qiantong.qdata.common.utils.StringUtils.isNotBlank(orderByColumn)) {
                    // Splice table name + field
                    orderBySql = orderBySql.append(orderByColumn).append(" ").append(isAsc);
                    if (i < orderByList.size() - 1) {
                        orderBySql.append(", ");
                    }
                }
            }
            // The final orderBySql
            String finalOrderBy = orderBySql.toString();
            sql += finalOrderBy;
        }
        String pageSql = dbDialect.buildPaginationSql(sql, offset, size);
        return jdbcTemplate.query(pageSql, new MyRowMapper());
    }

    /**
     * Newly added, currently only supports MONGODB
     *
     * @param tableName
     * @param after
     * @return
     */
    @Override
    public int addTableData(String tableName, Map<String, Object> after) {
        return 0;
    }

    @Override
    public int updateTableData(Map<String, Object> after,
                               List<String> setCols,
                               List<String> whereCols,
                               String tableName) {
        return 0;
    }

    @Override
    public List<Map<String, Object>> queryList(String sql, Object[] args) {
        return jdbcTemplate.query(sql, new MyRowMapper(), args);
    }

    @Override
    public PageResult<Map<String, Object>> queryByPage(String sql, long offset, long size) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.queryByPage(dbQueryProperty, sql, offset, size);
        }
        int total = count(sql);
        String pageSql = dbDialect.buildPaginationSql(sql, offset, size);
        Map<String, DbColumn> origins = new LinkedHashMap<>();
        List<Map<String, Object>> records = jdbcTemplate.query(pageSql, new MyRowMapper() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
                if (rowNum == 0) {
                    ResultSetMetaData meta = rs.getMetaData();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        // Match putIfAbsent in MyRowMapper when result labels are duplicated.
                        String label = meta.getColumnLabel(i).toUpperCase(Locale.ROOT);
                        origins.putIfAbsent(label, DbColumn.builder()
                                .tableName(meta.getTableName(i)).colName(meta.getColumnName(i)).build());
                    }
                }
                return super.mapRow(rs, rowNum);
            }
        });
        if (records.size() > 0) {
            records.forEach(record -> {
                if (record.containsKey("__row_number__")) {
                    record.remove("__row_number__");
                }
            });
        }
        return new PageResult<Map<String, Object>>(total, records).setColumnOrigins(origins);
    }

    @Override
    public PageResult<Map<String, Object>> queryByPage(String sql, Object[] args, long offset, long size) {
        int total = count(sql, args);
        String pageSql = dbDialect.buildPaginationSql(sql, offset, size);
        List<Map<String, Object>> records = jdbcTemplate.query(pageSql, new MyRowMapper(), args);
        return new PageResult<>(total, records);
    }

    @Override
    public PageResult<Map<String, Object>> queryByPage(String sql, Map<String, Object> params, long offset, long size,
                                                       Integer cache) {
        int total = count(sql, params);
        String pageSql = dbDialect.buildPaginationSql(sql, offset, size);
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        List<Map<String, Object>> records = namedJdbcTemplate.query(pageSql, params, new MyRowMapper());
        return new PageResult<>(total, records);
    }

    /**
     * Query result list with query parameters
     *
     * @param sql
     * @param params
     * @return
     */
    @Override
    public List<Map<String, Object>> queryList(String sql, Map<String, Object> params, Integer cache) {
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        List<Map<String, Object>> records = namedJdbcTemplate.query(sql, params, new MyRowMapper());
        return records;
    }

    /**
     * Query details results with query parameters
     *
     * @param sql
     * @param params
     * @return
     */
    @Override
    public Map<String, Object> queryOne(String sql, Map<String, Object> params, Integer cache) {
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MyRowMapper mapper = new MyRowMapper();
        return namedJdbcTemplate.query(sql, params, rs -> {
            if (rs.next()) {
                // Only the first row is mapped, the List is no longer assembled
                return mapper.mapRow(rs, 1);
            }
            return null;
        });
    }

    @Override
    public int update(String sql) {
        return jdbcTemplate.update(sql);
    }

    @Override
    public void execute(String sql) {
        jdbcTemplate.execute(sql);
    }

    @Override
    public int[] batchUpdate(String sql) {
        jdbcTemplate.execute(sql);

        return jdbcTemplate.batchUpdate(sql);
    }

    @Override
    public int isTableExists(String sql) {
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        return count == null ? 0 : count;
    }

    protected String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (StringUtils.isEmpty(url)) {
            throw new DataQueryException("db.error.invalid.dbtype", "Invalid database type");
        }
        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        if (DbType.ORACLE.getDb().equals(property.getDbType())
                || DbType.ORACLE_12C.getDb().equals(property.getDbType())) {
            url = url.replace("${sid}", property.getSid());
        } else {
            url = url.replace("${dbName}", property.getDbName());
        }
        return url;
    }

    @Override
    public Integer getDataStorageSize() {
        // Get the database name or schema name
        String dbNameSql = dbDialect.getDbName();
        NamedParameterJdbcTemplate namedJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        List<Map<String, Object>> dbNameResult = namedJdbcTemplate.query(dbNameSql, new MyRowMapper());
        String dbName = null;
        if (dbNameResult.size() > 0) {
            Map<String, Object> data = dbNameResult.get(0);
            if (data.containsKey("databaseName")) {
                dbName = String.valueOf(dbNameResult.get(0).get("databaseName"));
            }
        }
        if (StringUtils.isEmpty(dbName)) {
            throw new DataQueryException("db.error.invalid.dbtype", "Invalid database type");
        }
        String dataStorageSizeSql = dbDialect.getDataStorageSize(dbName);
        List<Map<String, Object>> dataStorageSizeResult = namedJdbcTemplate.query(dataStorageSizeSql, new MyRowMapper());

        // Get storage amount
        Integer dataStorageSize = 0;
        if (dataStorageSizeResult.size() > 0) {
            Map<String, Object> data = dataStorageSizeResult.get(0);
            if (data.containsKey("usedSizeMb")) {
                dataStorageSize = new BigDecimal(String.valueOf(data.get("usedSizeMb"))).intValue();
            }
        }
        return dataStorageSize;
    }

    @Override
    public Boolean copyTable(Connection conn, DbQueryProperty dbQueryProperty, String tableName, String newTableName) {
        try {
            //Determine whether it is Hive
            if (dbQueryProperty.getDbType().equals(DbType.HIVE.getDb())) {
                String sql = "CREATE TABLE " + newTableName + " LIKE " + tableName;
                this.execute(sql);
                return true;
            }
            if (org.apache.commons.lang3.StringUtils.isNotBlank(dbQueryProperty.getDbName())) {
                tableName = org.apache.commons.lang3.StringUtils.replace(tableName, dbQueryProperty.getDbName() + ".", "");
                newTableName = org.apache.commons.lang3.StringUtils.replace(newTableName, dbQueryProperty.getDbName() + ".", "");
            }
            if (org.apache.commons.lang3.StringUtils.equals(DbType.DB2.getDb(), dbQueryProperty.getDbType()) ||
                    org.apache.commons.lang3.StringUtils.equals(DbType.OSCAR.getDb(), dbQueryProperty.getDbType())) {
                tableName = org.apache.commons.lang3.StringUtils.replace(tableName, dbQueryProperty.getSid() + ".", "");
                newTableName = org.apache.commons.lang3.StringUtils.replace(newTableName, dbQueryProperty.getSid() + ".", "");
            }
//            this.dbDialect.get
            List<DbColumn> dbColumnList = this.getTableColumns(dbQueryProperty, tableName);

            //Get table comments
            List<DbTable> dbTableList = this.getTables(dbQueryProperty.getDbName());
            String finalTableName = tableName;
            List<DbTable> dbTable = dbTableList.stream().filter(e -> e.getTableName().equals(finalTableName)).collect(Collectors.toList());
            String tableComment = "";
            if (dbTable.size() > 0 && !StringUtils.isEmpty(dbTable.get(0).getTableComment())) {
                tableComment = dbTable.get(0).getTableComment();
            }
            List<String> tableSQLList = this.generateCreateTableSQL(dbQueryProperty, newTableName, tableComment, dbColumnList);
            for (String sql : tableSQLList) {
                this.execute(sql);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public Boolean copyTableToOtherDb(DbQueryProperty otherDbQueryProperty, String tableName, String newTableName, String newTableComment, List<JSONObject> addColumn, String partitionRule, String bucketRule, Integer replica) {
        try {
            List<DbColumn> dbColumnList = this.getTableColumns(dbQueryProperty, tableName);

            //Get table comments
            List<DbTable> dbTableList = this.getTables(dbQueryProperty.getDbName());
            if (addColumn != null && addColumn.size() > 0) {
                for (JSONObject jsonObject : addColumn) {
                    DbColumn dbColumn = new DbColumn();
                    dbColumn.setColName(jsonObject.getString("columnName"));
                    dbColumn.setColComment(jsonObject.getString("columnComment"));
                    dbColumn.setDataType(jsonObject.getString("columnType"));
                    dbColumn.setDataLength(jsonObject.getString("columnLength"));
                    dbColumn.setDataScale(jsonObject.containsKey("columnScale") ? jsonObject.getString("columnScale") : null);
                    dbColumn.setColKey(jsonObject.getBooleanValue("colKey", false));
                    dbColumn.setNullable(jsonObject.getBooleanValue("nullable", true));
                    dbColumn.setDataDefault(jsonObject.getString("defaultValue"));
                    dbColumnList.add(dbColumn);
                }
            }
            //Extract the primary key to the top
            List<DbColumn> keyColumns = dbColumnList.stream().filter(e -> e.getColKey()).collect(Collectors.toList());
            List<DbColumn> nonKeyColumns = dbColumnList.stream().filter(e -> !e.getColKey()).collect(Collectors.toList());
            dbColumnList.clear();
            dbColumnList.addAll(keyColumns);
            dbColumnList.addAll(nonKeyColumns);
            List<String> tableSQLList = this.generateDorisCreateTableSQL(otherDbQueryProperty, newTableName, newTableComment, dbColumnList, partitionRule, bucketRule, replica);
            DbQuery writerDbQuery = dataSourceFactory.createDbQuery(otherDbQueryProperty);
            for (String sql : tableSQLList) {
                writerDbQuery.execute(sql);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
        if (org.apache.commons.lang3.StringUtils.equals(DbType.KINGBASE8.getDb(), writerProperty.getDbType()) ||
                org.apache.commons.lang3.StringUtils.equals(DbType.SQL_SERVER.getDb(), writerProperty.getDbType()) ||
                org.apache.commons.lang3.StringUtils.equals(DbType.SQL_SERVER2008.getDb(), writerProperty.getDbType()) ||
                org.apache.commons.lang3.StringUtils.equals(DbType.DB2.getDb(), writerProperty.getDbType())) {
            tableName = dbDialect.quoteNamespace(writerProperty.getDbName()) + "."
                    + dbDialect.quoteNamespace(writerProperty.getSid()) + "." + tableName;
        } else if (org.apache.commons.lang3.StringUtils.equals(DbType.OSCAR.getDb(), writerProperty.getDbType())) {
            tableName = writerProperty.getSid() + "." + tableName;
        } else if (!StringUtils.isEmpty(writerProperty.getDbName())) {
            tableName = dbDialect.quoteNamespace(writerProperty.getDbName()) + "." + tableName;
        }
        List<String> valueHolders = new ArrayList<String>(column.size());
        for (int i = 0; i < column.size(); i++) {
            valueHolders.add("?");
        }
        String writeDataSqlTemplate;
        if (dbQueryProperty.getDbType().equals(DbType.MYSQL.getDb())) {
            writeDataSqlTemplate = new StringBuilder()
                    .append("INSERT INTO %s (").append(org.apache.commons.lang3.StringUtils.join(column, ","))
                    .append(") VALUES(").append(org.apache.commons.lang3.StringUtils.join(valueHolders, ","))
                    .append(")")
                    .append(onDuplicateKeyUpdateString(column))
                    .toString();
        } else if (dbQueryProperty.getDbType().equals(DbType.DORIS.getDb())) {
            writeDataSqlTemplate = new StringBuilder()
                    .append("INSERT INTO %s (").append(org.apache.commons.lang3.StringUtils.join(column, ","))
                    .append(") VALUES(").append(org.apache.commons.lang3.StringUtils.join(valueHolders, ","))
                    .append(")")
                    .toString();
        } else if (dbQueryProperty.getDbType().equals(DbType.SQL_SERVER.getDb()) || dbQueryProperty.getDbType().equals(DbType.SQL_SERVER2008.getDb())) {
            writeDataSqlTemplate = new StringBuilder().append(onMergeIntoSQLServerDoString(selectedColumns, column)).append("INSERT (")
                    .append(org.apache.commons.lang3.StringUtils.join(column, ","))
                    .append(") VALUES(").append(org.apache.commons.lang3.StringUtils.join(valueHolders, ","))
                    .append(");").toString();
        } else if (dbQueryProperty.getDbType().equals(DbType.DB2.getDb())) {
            writeDataSqlTemplate = new StringBuilder().append(onMergeIntoDB2DoString(selectedColumns, column)).append("INSERT (")
                    .append(org.apache.commons.lang3.StringUtils.join(column, ","))
                    .append(") VALUES(").append(org.apache.commons.lang3.StringUtils.join(valueHolders, ","))
                    .append(")").toString();
        } else {
            writeDataSqlTemplate = new StringBuilder().append(onMergeIntoDoString(selectedColumns, column)).append("INSERT (")
                    .append(org.apache.commons.lang3.StringUtils.join(column, ","))
                    .append(") VALUES(").append(org.apache.commons.lang3.StringUtils.join(valueHolders, ","))
                    .append(")").toString();
        }
        writeDataSqlTemplate = String.format(writeDataSqlTemplate, tableName);
        return writeDataSqlTemplate;
    }

    public static String onDuplicateKeyUpdateString(List<String> columnHolders) {
        if (columnHolders == null || columnHolders.size() < 1) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(" ON DUPLICATE KEY UPDATE ");
        boolean first = true;
        for (String column : columnHolders) {
            if (!first) {
                sb.append(",");
            } else {
                first = false;
            }
            sb.append(column);
            sb.append("=VALUES(");
            sb.append(column);
            sb.append(")");
        }

        return sb.toString();
    }

    public static String onMergeIntoDoString(List<String> selectedColumns, List<String> column) {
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
                str.append("TMP.").append(columnHolder);
                sb.append("?");
                str.append(" = ");
                sb.append(" AS ");
                str.append("A.").append(columnHolder);
                sb.append(columnHolder);
            }
        }

        for (String columnHolder : column) {
            if (!selectedColumns.contains(columnHolder)) {
                if (!first1) {
                    update.append(",");
                } else {
                    first1 = false;
                }
                update.append(columnHolder);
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

    public static String onMergeIntoDB2DoString(List<String> selectedColumns, List<String> column) {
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
                str.append("TMP.").append(columnHolder);
                sb.append("?");
                str.append(" = ");
                sb.append(" AS ");
                str.append("A.").append(columnHolder);
                sb.append(columnHolder);
            }
        }

        for (String columnHolder : column) {
            if (!selectedColumns.contains(columnHolder)) {
                if (!first1) {
                    update.append(",");
                } else {
                    first1 = false;
                }
                update.append(columnHolder);
                update.append(" = ");
                update.append("?");
            }
        }

        sb.append(" FROM SYSIBM.SYSDUMMY1 ) TMP ON (");
        sb.append(str);
        sb.append(" ) WHEN MATCHED THEN UPDATE SET ");
        sb.append(update);
        sb.append(" WHEN NOT MATCHED THEN ");
        return sb.toString();
    }


    public static String onMergeIntoSQLServerDoString(List<String> selectedColumns, List<String> column) {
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
            columnStr.append(column.get(i));
        }

        Boolean first = true;
        for (int i = 0; i < column.size(); i++) {
            if (selectedColumns.contains(column.get(i))) {
                continue;
            }
            if (!first) {
                updateSetStr.append(",");
            }
            updateSetStr.append(column.get(i)).append(" = TMP.").append(column.get(i));
            if (first) {
                first = false;
            }
        }

        sb.append(" USING ( VALUES (").append(columnValueStr).append(" ) ) AS TMP( ").append(columnStr).append(")");

        sb.append(" ON ");
        for (int i = 0; i < selectedColumns.size(); i++) {
            String selectedColumn = selectedColumns.get(i);
            if (i != 0) {
                sb.append(" AND ");
            }
            sb.append(" A.").append(selectedColumn);
            sb.append(" = ");
            sb.append(" TMP.").append(selectedColumn);
        }

        sb.append(" WHEN MATCHED THEN UPDATE SET ");

        sb.append(updateSetStr);

        sb.append(" WHEN NOT MATCHED THEN ");
        return sb.toString();
    }


    @Override
    public List<DbColumn> getColumnsByQuerySql(String querySql) {
        if (DbType.ODPS.getDb().equals(dbQueryProperty.getDbType())) {
            return OdpsDialect.getColumnsByQuerySql(dbQueryProperty, querySql);
        }
        List<DbColumn> res = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(querySql);

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                res.add(DbColumn.builder()
                        .colName(metaData.getColumnName(i))
                        .dataType(metaData.getColumnTypeName(i))
                        .dataLength(String.valueOf(metaData.getColumnDisplaySize(i)))
                        .dataPrecision(String.valueOf(metaData.getPrecision(i)))
                        .dataScale(String.valueOf(metaData.getScale(i)))
                        .colKey(false)
                        .nullable(metaData.isNullable(i) == 1)
                        .colPosition(i)
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new DataQueryException("db.error.sql.parse", "SQL parsing failed");
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
        }

        return res;
    }

    @Override
    public void uploadFile(String path, MultipartFile file) {
        if (dbDialect instanceof FileDialect) {
            FileDialect fileDialect = (FileDialect) dbDialect;
            fileDialect.uploadFile(dbQueryProperty, path, file);
            return;
        }
        throw new ServiceException("sys.error.datasource.file.upload.unsupported",
                "The current data source does not support file uploads");
    }

    public void downloadFile(String path, OutputStream outputStream) {
        this.dbDialect.downloadFile(this.dbQueryProperty, this.client, this.clientData, path, outputStream);
    }

    public void deleteFile(String path, Boolean directory) {
        this.dbDialect.deleteFile(this.dbQueryProperty, this.client, this.clientData, path, directory);
    }

    public void renameFile(String oldPath, String newPath) {
        this.dbDialect.renameFile(this.dbQueryProperty, this.client, this.clientData, oldPath, newPath);
    }

    public void createDirectory(String path) {
        this.dbDialect.createDirectory(this.dbQueryProperty, this.client, this.clientData, path);
    }

    public Long getRemainingStorage() {
        return this.dbDialect.getRemainingStorage(this.dbQueryProperty, this.client, this.clientData);
    }

    @Override
    public Boolean deleteTable(DbQueryProperty dbQueryProperty, String tableName) {
        try {
            String sql = "DROP TABLE " + dbDialect.getTableName(dbQueryProperty, tableName);
            this.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public List<String> generateUpdateTableSQL(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> sourceDbColumnList) {
        List<String> sqlList = new ArrayList<>();
        //Generate sql to obtain table information
        String getTableInfoSql = dbDialect.table(dbQueryProperty, tableName);
        List<DbTable> dbTableList = jdbcTemplate.query(getTableInfoSql, dbDialect.tableMapper());
        if (dbTableList == null || dbTableList.size() == 0) {
            throw new ServiceException("sys.error.table.notfound", "Table does not exist");
        }
        //Target database table information
        DbTable targetDbTable = dbTableList.get(0);
        // Target database table comments
        String targetTableComment = dbTableList.get(0).getTableComment();
        //Check whether the comments of the query table have been changed
        if (!org.apache.commons.lang3.StringUtils.equals(tableComment, targetTableComment)) {
            sqlList.add(dbDialect.updateTableComment(dbQueryProperty, tableName, tableComment));
        }

        //Generate SQL to get the target field list
        String getTableColumnsSql = dbDialect.columns(dbQueryProperty, tableName);
        List<DbColumn> targetDbColumnList = new ArrayList<>();
        if (dbDialect instanceof OracleDialect) {
            List<DbColumn> longColumns = jdbcTemplate.query(getTableColumnsSql, dbDialect.columnLongMapper());
            List<DbColumn> queryColumns = jdbcTemplate.query(getTableColumnsSql, dbDialect.columnMapper());
            for (int i = 0; i < longColumns.size(); i++) {
                DbColumn longColumn = longColumns.get(i);
                DbColumn otherColumn = queryColumns.get(i);
                otherColumn.setDataDefault(longColumn.getDataDefault());
            }
            targetDbColumnList.addAll(queryColumns);
        } else {
            List<DbColumn> queryColumns = jdbcTemplate.query(getTableColumnsSql, dbDialect.columnMapper());
            targetDbColumnList.addAll(queryColumns);
        }

        // Compare the differences between source and target columns
        Map<String, Object> columnChanges = compareColumnLists(sourceDbColumnList, targetDbColumnList);
        List<DbColumn> columnsToDelete = (List<DbColumn>) columnChanges.get("columnsToDelete");
        List<DbColumn> columnsToModify = (List<DbColumn>) columnChanges.get("columnsToModify");
        List<DbColumn> columnsToAdd = (List<DbColumn>) columnChanges.get("columnsToAdd");
        Boolean updateColKey = (Boolean) columnChanges.get("updateColKey");

        // Process the columns that need to be added
        for (DbColumn column : columnsToAdd) {
            sqlList.addAll(sqlList.size(), dbDialect.addColumn(dbQueryProperty, tableName, column));
        }

        // Process the columns that need to be modified
        for (DbColumn column : columnsToModify) {
            sqlList.addAll(sqlList.size(), dbDialect.modifyColumn(dbQueryProperty, tableName, column));
        }

        // Process the columns that need to be deleted
        for (DbColumn column : columnsToDelete) {
            sqlList.add(dbDialect.dropColumn(dbQueryProperty, tableName, column.getColName()));
        }

        //Handle primary key updates
        if (updateColKey) {
            List<DbColumn> colKeyDbColumnList = sourceDbColumnList.stream()
                    .filter(DbColumn::getColKey)
                    .collect(Collectors.toList());
            //TODO This logic is not needed for the time being - filter the columns that need to be deleted as the primary key
//            List<DbColumn> deleteColKeyColumnList = columnsToDelete.stream()
//                    .filter(DbColumn::getColKey)
//                    .collect(Collectors.toList());
//            if (deleteColKeyColumnList.size() > 0) {
//                colKeyDbColumnList.addAll(deleteColKeyColumnList);
//            }
            sqlList.addAll(sqlList.size(), dbDialect.updateColKey(dbQueryProperty, tableName, colKeyDbColumnList));
        }
        return sqlList;
    }


    /**
     * Compare the source column list and the target column list and return the columns that need to be deleted, modified or added
     *
     * @param sourceDbColumnList source column list
     * @param targetDbColumnList target column list
     * @return Map containing three keys: columnsToDelete (needs to be deleted), columnsToModify (needs to be modified), columnsToAdd (needs to be added)
     */
    private Map<String, Object> compareColumnLists(List<DbColumn> sourceDbColumnList, List<DbColumn> targetDbColumnList) {
        //Deleted fields
        List<DbColumn> columnsToDelete = new ArrayList<>();
        //Modified fields
        List<DbColumn> columnsToModify = new ArrayList<>();
        //Added fields
        List<DbColumn> columnsToAdd = new ArrayList<>();
        //Whether to change the primary key
        Boolean updateColKey = false;

        // Create a Map of the target column, with the column name as the key
        Map<String, DbColumn> targetColumnMap = new HashMap<>();
        if (targetDbColumnList != null) {
            for (DbColumn targetColumn : targetDbColumnList) {
                targetColumnMap.put(targetColumn.getColName(), targetColumn);
            }
        }

        // Create a Map of source columns, with the column name as key
        Map<String, DbColumn> sourceColumnMap = new HashMap<>();
        if (sourceDbColumnList != null) {
            for (DbColumn sourceColumn : sourceDbColumnList) {
                sourceColumnMap.put(sourceColumn.getColName(), sourceColumn);
            }
        }

        // Find the columns that need to be deleted and modified
        if (targetDbColumnList != null) {
            for (DbColumn targetColumn : targetDbColumnList) {
                String colName = targetColumn.getColName();
                if (!sourceColumnMap.containsKey(colName)) {
                    // This column does not exist in the source column and needs to be deleted
                    columnsToDelete.add(targetColumn);
                    if (targetColumn.getColKey()) {
                        updateColKey = true;
                    }
                } else {
                    // The column exists, check if there are any changes that need to be modified
                    DbColumn sourceColumn = sourceColumnMap.get(colName);
                    if (isColumnModified(sourceColumn, targetColumn)) {
                        columnsToModify.add(sourceColumn);
                        if (!java.util.Objects.equals(sourceColumn.getColKey(), targetColumn.getColKey())) {
                            updateColKey = true;
                        }
                    }
                }
            }
        }

        // Find the columns that need to be added
        if (sourceDbColumnList != null) {
            for (DbColumn sourceColumn : sourceDbColumnList) {
                String colName = sourceColumn.getColName();
                if (!targetColumnMap.containsKey(colName)) {
                    //Determine whether it is a primary key
                    if (sourceColumn.getColKey()) {
                        updateColKey = true;
                    }
                    // The column does not exist in the target column and needs to be added.
                    columnsToAdd.add(sourceColumn);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("columnsToDelete", columnsToDelete);
        result.put("columnsToModify", columnsToModify);
        result.put("columnsToAdd", columnsToAdd);
        result.put("updateColKey", updateColKey);
        return result;
    }

    /**
     * Determine whether the column has changed
     *
     * @param sourceColumn source column
     * @param targetColumn target column
     * @return true means there is a change, false means no change
     */
    private boolean isColumnModified(DbColumn sourceColumn, DbColumn targetColumn) {
        //Convert source table field types
        String sourceDataType = dbDialect.getColumnType(targetColumn);

        if (sourceColumn == null || targetColumn == null) {
            return true;
        }

        // Compare data types
        if (!org.apache.commons.lang3.StringUtils.equalsIgnoreCase(sourceDataType, targetColumn.getDataType())) {
            return true;
        }

        // Compare data lengths
        if (!org.apache.commons.lang3.StringUtils.equals(sourceColumn.getDataLength(), targetColumn.getDataLength())) {
            return true;
        }

        // Compare data accuracy
        if (targetColumn.getDataPrecision() != null && !org.apache.commons.lang3.StringUtils.equals(sourceColumn.getDataPrecision() == null ? sourceColumn.getDataLength() : sourceColumn.getDataPrecision(), targetColumn.getDataPrecision())) {
            return true;
        }

        // Compare decimal places
        if (!org.apache.commons.lang3.StringUtils.equals(sourceColumn.getDataScale(), targetColumn.getDataScale())) {
            return true;
        }

        // Compare whether null is allowed
        if (!java.util.Objects.equals(sourceColumn.getNullable(), targetColumn.getNullable())) {
            return true;
        }

        // Compare to default
        if (!org.apache.commons.lang3.StringUtils.equals(sourceColumn.getDataDefault(), targetColumn.getDataDefault())) {
            return true;
        }

        // Compare notes
        if (!org.apache.commons.lang3.StringUtils.equals(sourceColumn.getColComment(), targetColumn.getColComment())) {
            return true;
        }

        if (!java.util.Objects.equals(sourceColumn.getColKey(), targetColumn.getColKey())) {
            return true;
        }

        return false;
    }
}
