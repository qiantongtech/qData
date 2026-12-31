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

package tech.qiantong.qdata.common.database.constants;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;

import java.io.Serializable;
import java.net.URI;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DbQueryProperty implements Serializable {

    private static final long serialVersionUID = 1L;

    @JSONField(alternateNames = {"type"})
    private String dbType;
    private String host;
    private String username;
    private String password;
    private Integer port;
    private String dbName;
    private String sid;
    //kafka配置或生成表sql时所需的配置
    private Map<String, Object> config;

    /**
     * 配置
     */
    private Map<String, Object> datasourceConfig;

    /** 厂商提供的完整 JDBC 地址，存在时优先于按主机、端口拼接的地址。 */
    private String jdbcUrl;
    /** 数据库 schema，兼容前端的 sid 字段。 */
    private String schema;
    /** JDBC 建连超时时间，单位由对应驱动定义。 */
    private Integer connectTimeout;
    /** JDBC socket 超时时间，单位由对应驱动定义。 */
    private Integer socketTimeout;
    /** Neo4j 等非 JDBC 数据源的完整连接地址。 */
    private String url;
    /** 数据源连接方式。 */
    private String connectionType;
    /** Milvus 服务地址列表，使用首个地址建立基础连接。 */
    private List<Map<String, Object>> serverAddresses;
    /** 数据源认证方式。 */
    private String authType;
    /** TLS 模式。 */
    private String tlsMode;

    /**
     * Constructor without decryption
     *
     * @param dbType
     * @param host
     * @param username
     * @param password
     * @param port
     * @param dbName
     * @param sid
     */
    public DbQueryProperty(String dbType, String host, String username, String password, Integer port, String dbName, String sid) {
        this.dbType = dbType;
        this.host = host;
        this.username = username;
        this.password = password;
        this.port = port;
        this.dbName = dbName;
        this.sid = sid;
    }

    public DbQueryProperty copy() {
        DbQueryProperty p = new DbQueryProperty(
                this.dbType,
                this.host,
                this.username,
                this.password,
                this.port,
                this.dbName,
                this.sid
        );
        p.config = this.config;
        p.datasourceConfig = this.datasourceConfig;
        p.jdbcUrl = this.jdbcUrl;
        p.schema = this.schema;
        p.connectTimeout = this.connectTimeout;
        p.socketTimeout = this.socketTimeout;
        p.url = this.url;
        p.connectionType = this.connectionType;
        p.serverAddresses = this.serverAddresses;
        p.authType = this.authType;
        p.tlsMode = this.tlsMode;
        return p;
    }

    /**
     * Parameter validation
     */
    public void viald() {
        if (StringUtils.isBlank(dbType)) {
            throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
        }
        DbType dbTypeEnum = DbType.getDbType(dbType);
        switch (dbTypeEnum) {
            case MYSQL:
            case ORACLE:
            case ORACLE_12C:
            case POSTGRE_SQL:
            case HIGHGO:
            case SQL_SERVER2008:
            case SQL_SERVER:
            case DM8:
            case KINGBASE8:
            case GBASE8A:
            case GBase:
            case PHOENIX:
            case DORIS:
            case DB2:
            case OSCAR:
            case CLICK_HOUSE:
            case OCEAN_BASE:
            case OCEAN_BASE_ORACLE:
            case TIDB:
            case SAP_HANA:
            case OPEN_GAUSS:
            case GBASE8C:
            case GAUSS_DB:
                if (StringUtils.isBlank(host)
                        || StringUtils.isBlank(username)
                        || StringUtils.isBlank(password)
                        || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                validatePortRange();
                break;
            case PRESTO:
                // 默认 Presto 可仅使用用户名通过 HTTP 连接，密码不是必填项。
                if (StringUtils.isBlank(host)
                        || StringUtils.isBlank(username)
                        || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case INFLUXDB:
                // InfluxDB 2.x uses Org, Token, and Bucket instead of JDBC credentials.
                if (StringUtils.isBlank(host)
                        || StringUtils.isBlank(username)
                        || StringUtils.isBlank(password)
                        || StringUtils.isBlank(dbName)
                        || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case REDIS:
                if (StringUtils.isBlank(host)
                        || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case HIVE:
                if (StringUtils.isBlank(host) || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case HDFS:
            case KAFKA:
            case RABBITMQ:
            case FTP:
                if (StringUtils.isAnyBlank(host, username, password) || port == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case OSS_ALIYUN:
                if (datasourceConfig == null
                        || datasourceConfig.get("keyId") == null
                        || datasourceConfig.get("keySecret") == null
                        || datasourceConfig.get("bucket") == null
                        || datasourceConfig.get("endpoint") == null) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case ODPS:
                if (datasourceConfig == null
                        || firstNotBlank(datasourceConfig, "projectName", "project_name", "dbname") == null
                        || firstNotBlank(datasourceConfig, "endpoint", "endPoint", "end_point") == null
                        || StringUtils.isBlank(StringUtils.defaultIfBlank(firstNotBlank(datasourceConfig, "accessId", "access_id", "accessKeyId", "username"), username))
                        || StringUtils.isBlank(StringUtils.defaultIfBlank(firstNotBlank(datasourceConfig, "accessKey", "access_key", "accessKeySecret", "password"), password))) {
                    throw new DataQueryException("db.error.params.incomplete", "Incomplete parameters");
                }
                break;
            case OTHER:
                throw new DataQueryException("不支持的数据库类型");
        }
    }

    private String firstNotBlank(Map<String, Object> config, String... keys) {
        for (String key : keys) {
            Object value = config.get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }

    /**
     * @param datasourceType   type
     * @param ip               ip
     * @param port             port
     * @param datasourceConfig configuration info (JSON string)
     */
    public DbQueryProperty(String datasourceType, String ip, Long port, String datasourceConfig) {
        if (org.apache.commons.lang.StringUtils.isEmpty(datasourceType)) {
            throw new DataQueryException("db.error.datasource.type.empty", "Database type cannot be empty");
        }
        if (StringUtils.isEmpty(datasourceConfig)) {
            throw new DataQueryException("db.error.datasource.config.empty", "Datasource configuration cannot be empty");
        }
        if (DbType.getDbType(datasourceType) == null) {
            throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
        }

        JSONObject configJson;
        try {
            configJson = JSON.parseObject(datasourceConfig);
        } catch (Exception e) {
            throw new DataQueryException("db.error.datasource.config.json", "Invalid datasource configuration format, must be valid JSON");
        }
        this.datasourceConfig = configJson;

        this.dbType = datasourceType;
        this.host = ip;
        if (port != null) {
            this.port = port.intValue();
        }

        this.username = configJson.getString("username");

        String passwordAes = configJson.getString("password");
        if (StringUtils.isNotBlank(passwordAes)) {
            try {
                this.password = AesEncryptUtil.desEncrypt(configJson.getString("password")).trim();
            } catch (Exception e) {
                this.password = configJson.getString("password");
            }
        }
        //        this.password = passwordAes;
        this.sid = configJson.getString("sid");
        this.dbName = configJson.getString("dbname");
        this.jdbcUrl = configJson.getString("jdbcUrl");
        this.schema = configJson.getString("schema");
        this.connectTimeout = configJson.getInteger("connectTimeout");
        this.socketTimeout = configJson.getInteger("socketTimeout");
        this.url = configJson.getString("url");
        this.connectionType = configJson.getString("type");
        this.authType = configJson.getString("authType");
        this.tlsMode = configJson.getString("tlsMode");
        if (configJson.getJSONArray("serverAddresses") != null) {
            this.serverAddresses = (List) configJson.getJSONArray("serverAddresses").toJavaList(Map.class);
        }

        DbType currentType = DbType.getDbType(datasourceType);
        if (currentType == DbType.OPEN_GAUSS || currentType == DbType.GBASE8C || currentType == DbType.GAUSS_DB) {
            parseEndpoint(this.jdbcUrl, true);
            this.schema = StringUtils.defaultIfBlank(this.schema, this.sid);
            this.schema = StringUtils.defaultIfBlank(this.schema, "public");
            this.sid = this.schema;
        }
        if (currentType == DbType.OPEN_GAUSS || currentType == DbType.GBASE8C
                || currentType == DbType.GAUSS_DB) {
            validatePortRange();
        }
        validateTimeouts();
        String config = configJson.getString("config");
        if (StringUtils.isNotBlank(config)) {
            this.config = JSONObject.parseObject(config);
        }

        if (StringUtils.equals(DbType.MONGODB.getDb(), dbType)) {
            this.sid = StringUtils.isNotEmpty(this.sid) ? this.sid : "admin";
        }

        if (!StringUtils.equals(DbType.KAFKA.getDb(), dbType) && !StringUtils.equals(DbType.HIVE.getDb(), dbType)
                && !StringUtils.equals(DbType.HDFS.getDb(), dbType)
                && !StringUtils.equals(DbType.REDIS.getDb(), dbType)
                && !StringUtils.equals(DbType.RABBITMQ.getDb(), dbType)
                && !StringUtils.equals(DbType.OSS_ALIYUN.getDb(), dbType)
                && !StringUtils.equals(DbType.ODPS.getDb(), dbType)
                && !StringUtils.equals(DbType.STAR_ROCKS.getDb(), dbType)
                && !StringUtils.equals(DbType.PRESTO.getDb(), dbType)
                && !StringUtils.equals(DbType.INFLUXDB.getDb(), dbType)) {
            if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
                throw new DataQueryException("db.error.datasource.config.auth", "Datasource configuration must include username and password");
            }
        }
    }

    private void parseFirstServerAddress() {
        if (CollectionUtils.isEmpty(serverAddresses)) {
            return;
        }
        Map<String, Object> address = serverAddresses.get(0);
        if (address == null) {
            throw new DataQueryException("Milvus服务地址格式错误");
        }
        Object addressHost = address.get("host");
        if (addressHost == null) {
            addressHost = address.get("ip");
        }
        Object addressPort = address.get("port");
        if (addressHost != null) {
            this.host = String.valueOf(addressHost);
        }
        if (addressPort != null) {
            try {
                this.port = Integer.valueOf(String.valueOf(addressPort));
            } catch (NumberFormatException e) {
                throw new DataQueryException("Milvus端口格式错误", e);
            }
        }
    }

    private void validatePortRange() {
        if (port == null || port < 1 || port > 65535) {
            throw new DataQueryException("端口配置不正确");
        }
    }

    private void validateTimeouts() {
        if (connectTimeout != null && connectTimeout < 0) {
            throw new DataQueryException("connectTimeout不能为负数");
        }
        if (socketTimeout != null && socketTimeout < 0) {
            throw new DataQueryException("socketTimeout不能为负数");
        }
    }

    private void parseEndpoint(String endpoint, boolean parseDatabase) {
        if (StringUtils.isBlank(endpoint)) {
            return;
        }
        try {
            String uriValue = endpoint.startsWith("jdbc:") ? endpoint.substring(5) : endpoint;
            URI uri = URI.create(uriValue);
            if (StringUtils.isBlank(uri.getHost())) {
                throw new DataQueryException("连接地址缺少主机名");
            }
            this.host = uri.getHost();
            this.port = uri.getPort() < 0 ? null : uri.getPort();
            if (parseDatabase && StringUtils.isNotBlank(uri.getPath())) {
                this.dbName = StringUtils.removeStart(uri.getPath(), "/");
            }
        } catch (RuntimeException e) {
            throw new DataQueryException("连接地址格式错误", e);
        }
    }

    /**
     * 用于查询dbName下信息，部分数据库只支持切换链接后查询
     *
     * @param dbNameVO
     */
    public void routeTo(DbName dbNameVO) {
        int level = dbNameVO == null ? 1 : dbNameVO.getLevel() + 1;
        if (level != 2) {
            return;
        }
        if (StringUtils.equals(DbType.KINGBASE8.getDb(), dbType)
                || StringUtils.equals(DbType.POSTGRE_SQL.getDb(), dbType)
                || StringUtils.equals(DbType.HIGHGO.getDb(), dbType)) {
            this.dbName = dbNameVO.getDbName();
            this.sid = "public";
        }
    }


    public String trainToJdbcUrl() {
        DbType dbType = DbType.getDbType(this.getDbType());
        if (dbType == null) {
            throw new DataQueryException("db.error.invalid.dbtype", "Invalid database type");
        }
        DbDialect dbDialect = DialectFactory.getDialect(dbType);
        return dbDialect.trainToJdbcUrl(this);
    }

    @Deprecated
    public String trainToJdbcWriterName() {
        if (DbType.ORACLE.getDb().equals(this.getDbType())) {
            return "oraclewriter"; // Oracle type returns "oraclewriter"
        } else if (DbType.MYSQL.getDb().equals(this.getDbType())) {
            return "mysqlwriter"; // MySQL type returns "mysqlwriter"
        } else if (DbType.POSTGRE_SQL.getDb().equals(this.getDbType())
                || DbType.HIGHGO.getDb().equals(this.getDbType())) {
            return "postgresqlwriter"; // PostgreSQL type returns "postgresqlwriter"
        } else if (DbType.SQL_SERVER.getDb().equals(this.getDbType())) {
            return "sqlserverwriter"; // SQLServer type returns "sqlserverwriter"
        } else if (DbType.DM8.getDb().equals(this.getDbType())) {
            return "rdbmswriter"; // 达梦8 type returns "rdbmswriter"
        } else if (DbType.KINGBASE8.getDb().equals(this.getDbType())) {
            return "kingbaseeswriter"; // 人大金仓 type returns "rdbmswriter"
        } else {
            return "defaultwriter"; // 默认返回 "defaultwriter"
        }
    }

    @Deprecated
    public String trainToJdbcReaderName() {
        if (DbType.ORACLE.getDb().equals(this.getDbType())) {
            return "oraclereader"; // Oracle type returns "oraclewriter"
        } else if (DbType.MYSQL.getDb().equals(this.getDbType())) {
            return "mysqlreader"; // MySQL type returns "mysqlwriter"
        } else if (DbType.POSTGRE_SQL.getDb().equals(this.getDbType())
                || DbType.HIGHGO.getDb().equals(this.getDbType())) {
            return "postgresqlreader"; // PostgreSQL type returns "postgresqlwriter"
        } else if (DbType.SQL_SERVER.getDb().equals(this.getDbType())) {
            return "sqlserverreader"; // SQLServer type returns "sqlserverwriter"
        } else if (DbType.DM8.getDb().equals(this.getDbType())) {
            return "rdbmsreader"; // 达梦8 type returns "rdbmswriter"
        } else if (DbType.KINGBASE8.getDb().equals(this.getDbType())) {
            return "kingbaseesreader"; // 人大金仓 type returns "rdbmswriter"
        } else {
            return "defaultreader"; // 默认返回 "defaultwriter"
        }
    }

    @Deprecated
    public String getDbNameTableName(String tableName) {
        if (DbType.ORACLE.getDb().equals(this.getDbType())) {
            return this.dbName + "." + tableName;
        } else if (DbType.MYSQL.getDb().equals(this.getDbType())) {
            return tableName;
        } else if (DbType.POSTGRE_SQL.getDb().equals(this.getDbType())) {
            return tableName;
        } else if (DbType.KINGBASE8.getDb().equals(this.getDbType())) {
            //            return this.sid + "." +  tableName;
            return tableName;
        } else if (DbType.SQL_SERVER.getDb().equals(this.getDbType())) {
            return tableName;
        } else if (DbType.DM8.getDb().equals(this.getDbType())) {
            return this.dbName + "." + tableName;
        } else {
            return tableName;
        }
    }

    @Deprecated
    public String trainToJdbcWriteMode(Object columns, String writeModeType, String dbType) {
        // writeModeType: 1 full write, 2 incremental write, 3 update-or-insert write
        if ("1".equals(writeModeType) || "2".equals(writeModeType)) {
            return "insert"; // Full write or incremental write both use insert
        } else if ("3".equals(writeModeType)) {
            List<String> columnList = (List<String>) columns;
            if (CollectionUtils.isNotEmpty(columnList) && DbType.DM8.getDb().equals(dbType)) {
                // If columns is not empty, return update with field names
                return "update-dm (" + String.join(",", columnList) + ")";
            } else if (CollectionUtils.isNotEmpty(columnList)) {
                // If columns is not empty, return update with field names
                return "update (" + String.join(",", columnList) + ")";
            } else {
                // If columns is empty, return default update
                return "insert";
            }
        } else {
            return "insert"; // Invalid writeModeType
        }
    }

    @Deprecated
    public String trainToJdbcTruncateTable(String tableName) {
        // Get database type
        DbType dbTypeEnum = DbType.getDbType(dbType);

        // Validate whether the database type exists
        if (dbTypeEnum == null) {
            throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
        }

        // Generate truncate table statement based on database type
        switch (dbTypeEnum) {
            case MYSQL:
            case MARIADB:
            case POSTGRE_SQL:
            case HIGHGO:
            case SQL_SERVER:
            case SQL_SERVER2008:
            case OTHER:
            case OCEAN_BASE:
            case OCEAN_BASE_ORACLE:
            case TIDB:
                return "DELETE FROM " + tableName + ""; // 通用的清空表语句（MySQL, MariaDB, PostgreSQL, SQLServer, 等等）
            case ORACLE:
            case ORACLE_12C:
                return "DELETE FROM " + tableName + ""; // Oracle 数据库的 TRUNCATE 语句（包括 CASCADE CONSTRAINTS）
            case DM8:
                return "DELETE FROM " + tableName + ""; // 达梦8的清空表语句
            case KINGBASE8:
                return "DELETE FROM " + tableName + ""; // 人大金仓数据库的 TRUNCATE 语句，可能需要加上 RESTART IDENTITY（清空自增字段）
            default:
                throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
        }
    }

    public String trainToHostPort() {
        return host + ":" + port;
    }

    /**
     * 获取 JDBC 驱动类名；不使用 JDBC 的数据源返回 null。
     */
    public String getDriver() {
        DbType dbType = DbType.getDbType(this.getDbType());
        DbDialect dbDialect = DialectFactory.getDialect(dbType);
        // 可选依赖未安装时，对应的非 JDBC 方言可能未注册。
        return dbDialect == null ? null : dbDialect.getDriver();
    }
}
