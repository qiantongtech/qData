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

package tech.qiantong.qdata.module.dpp.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.seatunnel.utils.JdbcUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 按连接器类型将平台数据源转换为 SeaTunnel 连接参数。
 */
public final class SeaTunnelDatasourceConfigUtils {

    /** 已提供平台字段映射的插件；其余插件由独立生成入口保留原参数。 */
    private static final Set<String> MAPPED_CONNECTORS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "jdbc", "ftpfile", "rabbitmq", "redis", "kafka", "rocketmq", "mongodb", "neo4j", "milvus",
            "clickhouse", "doris", "starrocks", "hive", "tdengine", "influxdb", "maxcompute",
            "hdfsfile", "s3file", "ossfile")));

    private SeaTunnelDatasourceConfigUtils() {
    }

    /** 单表沿用数据源默认库，整库按选择的库生成连接。 */
    public static JSONObject resolveCdcConnection(String plugin, DbQueryProperty property, String database) {
        String url;
        if ("Opengauss-CDC".equalsIgnoreCase(plugin)) {
            url = "jdbc:postgresql://" + property.getHost() + ":" + property.getPort() + "/"
                    + (database == null ? property.getDbName() : database);
        } else {
            url = property.trainToJdbcUrl();
            if (database != null && "MySQL-CDC".equalsIgnoreCase(plugin)
                    && DbType.OCEAN_BASE.getDb().equalsIgnoreCase(property.getDbType())) {
                url = url.replace("jdbc:oceanbase://", "jdbc:mysql://");
            }
            if (database != null) {
                url = JdbcUtils.replicaTargetUrl(url, database);
            }
        }
        return JSONObject.of("url", url, "username", property.getUsername(), "password", property.getPassword());
    }

    /** 补齐离线任务输入、输出的数据源连接参数，并返回原参数对象。 */
    public static void resolveOfflineDatasourceConfig(Map<String, Object> params) {
        if (params == null) {
            throw new IllegalArgumentException("离线同步参数不能为空");
        }
        resolveEndpoint(params, "source");
        resolveEndpoint(params, "sink");
    }

    /** 分别解析输入、输出，空端点不需要查询数据源。 */
    @SuppressWarnings("unchecked")
    public static void resolveEndpoint(Map<String, Object> params, String role) {
        Object value = params.get(role);
        if (value == null) {
            return;
        }
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException(role + " 必须是对象");
        }
        Map<String, Object> node = (Map<String, Object>) value;
        if (node.isEmpty()) {
            return;
        }
        JSONObject endpoint = new JSONObject(node);
        String connector = endpoint.getString("connectorType");
        if (connector == null || connector.trim().isEmpty()) {
            throw new IllegalArgumentException(role + ".connectorType 不能为空");
        }
        Long datasourceId = endpoint.getLong("datasourceId");
        if (datasourceId == null) {
            // 独立配置生成允许直接填写连接参数，无需引用平台数据源。
            if (endpoint.getJSONObject("datasourceConfig") == null
                    || endpoint.getJSONObject("datasourceConfig").isEmpty()) {
                throw new IllegalArgumentException(role + " 需要填写 datasourceId 或 datasourceConfig");
            }
            return;
        }
        DaDatasourceRespDTO datasource = SpringUtil.getBean(IDaDatasourceApiService.class)
                .getDatasourceById(datasourceId);
        if (datasource == null) {
            throw new IllegalArgumentException(role + " 引用的数据源不存在：" + datasourceId);
        }
        if (!MAPPED_CONNECTORS.contains(connector.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("不支持的离线连接器：" + connector);
        }
        JSONObject connection = resolveDatasourceConfig(connector, role, datasource,
                endpoint.getJSONObject("datasourceConfig"), endpoint.getJSONObject("config"));
        node.put("datasourceConfig", connection);
    }

    /** 使用已查询的数据源生成连接参数，供业务入口复用，不依赖 Spring 容器查询。 */
    public static JSONObject resolveDatasourceConfig(String connector, String role, DaDatasourceRespDTO datasource,
                                                     Map<String, Object> explicit, Map<String, Object> options) {
        JSONObject stored = JSONObject.parseObject(datasource.getDatasourceConfig());
        if (stored == null) {
            stored = new JSONObject();
        }
        String password = stored.getString("password");
        if (password != null && !password.isEmpty()) {
            try {
                String decrypted = AesEncryptUtil.desEncrypt(password);
                if (decrypted != null) {
                    stored.put("password", decrypted);
                }
            } catch (Exception exception) {
                // 与 DbQueryProperty 保持一致，兼容历史明文密码。
                stored.put("password", password);
            }
        }
        // 节点填写的正式连接参数优先；平台字段只参与映射，不能整体传给 SeaTunnel。
        if (explicit != null) {
            stored.putAll(explicit);
        }
        if ("Redis".equalsIgnoreCase(connector) && options != null && options.containsKey("db_num")) {
            // 任务选择的数据库优先于数据源默认库，避免连接参数与插件参数冲突。
            stored.put("db_num", options.get("db_num"));
        }
        // 未建立映射的官方插件沿用原参数，避免限制独立生成入口的插件范围。
        JSONObject connection = MAPPED_CONNECTORS.contains(connector.toLowerCase(Locale.ROOT))
                ? buildConnection(connector, role, datasource, stored) : stored;
        if (explicit != null) {
            connection.putAll(explicit);
        }
        return connection;
    }

    /** 根据官方离线插件名生成连接参数，禁止非 JDBC 连接器进入数据库方言逻辑。 */
    private static JSONObject buildConnection(String connector, String role, DaDatasourceRespDTO datasource,
                                       JSONObject stored) {
        JSONObject result = new JSONObject();
        String address = address(datasource.getIp(), datasource.getPort());
        switch (connector.toLowerCase(Locale.ROOT)) {
            case "jdbc":
                copy(result, stored, "url", "jdbcUrl");
                copy(result, stored, "driver");
                if (!result.containsKey("url") || !result.containsKey("driver")) {
                    DbQueryProperty property = datasource.getDbQueryProperty();
                    if ("sink".equalsIgnoreCase(role) && StringUtils.equals(DbType.DM8.getDb(), property.getDbType())) {
                        // 达梦 JDBC 输出端需要实际库名，输入端按表路径读取。
                        String sql = "SELECT NAME FROM V$DATABASE";
                        DbQuery dbQuery = SpringUtil.getBean(DataSourceFactory.class).createDbQuery(property);
                        try {
                            Map<String, Object> databaseInfo = dbQuery.queryOne(sql, Collections.emptyMap(), 0);
                            Object databaseName = databaseInfo == null ? null : databaseInfo.get("NAME");
                            if (databaseName != null && StringUtils.isNotBlank(databaseName.toString())) {
                                result.put("database", databaseName.toString());
                            }
                        } finally {
                            dbQuery.close();
                        }
                    }
                    if (StringUtils.equals(DbType.SQL_SERVER2008.getDb(), property.getDbType())) {
                        property.setDbType(DbType.SQL_SERVER.getDb());
                    }
                    if (!result.containsKey("url")) {
                        putMissing(result, "url", property.trainToJdbcUrl());
                    }
                    if (StringUtils.equals(DbType.OCEAN_BASE_ORACLE.getDb(), property.getDbType())) {
                        result.put("url", result.getString("url").replace("jdbc:oceanbase:oracle:", "jdbc:oceanbase:"));
                    }
                    if (!result.containsKey("driver")) {
                        putMissing(result, "driver", property.getDriver());
                    }
                }
                authentication(result, stored);
                copy(result, stored, "compatible_mode", "compatibleMode");
                if ("OCEANBASE_ORACLE".equalsIgnoreCase(datasource.getDatasourceType())) {
                    putMissing(result, "compatible_mode", "oracle");
                } else if ("OCEANBASE".equalsIgnoreCase(datasource.getDatasourceType())) {
                    putMissing(result, "compatible_mode", "mysql");
                }
                require(result, connector, "url", "driver");
                break;
            case "ftpfile":
                hostPort(result, stored, datasource);
                copy(result, stored, "user", "username");
                copy(result, stored, "password");
                require(result, connector, "host", "port", "user");
                break;
            case "rabbitmq":
                hostPort(result, stored, datasource);
                authentication(result, stored);
                copy(result, stored, "virtual_host", "virtualHost");
                require(result, connector, "host", "port");
                break;
            case "redis":
                hostPort(result, stored, datasource);
                copy(result, stored, "user", "username");
                copy(result, stored, "auth", "password");
                copy(result, stored, "db_num", "dbname");
                if (result.containsKey("db_num")) {
                    result.put("db_num", result.getInteger("db_num"));
                }
                require(result, connector, "host", "port");
                break;
            case "kafka":
                copy(result, stored, "bootstrap.servers", "bootstrapServers");
                putMissing(result, "bootstrap.servers", address);
                copy(result, stored, "kafka.config", "config");
                if (result.get("kafka.config") instanceof String) {
                    result.put("kafka.config", JSONObject.parseObject(result.getString("kafka.config")));
                }
                require(result, connector, "bootstrap.servers");
                break;
            case "rocketmq":
                copy(result, stored, "name.srv.addr", "nameServerAddress");
                putMissing(result, "name.srv.addr", address);
                copy(result, stored, "access.key", "username");
                copy(result, stored, "secret.key", "password");
                copy(result, stored, "acl.enabled");
                if (stored.getString("username") != null && !stored.getString("username").isEmpty()) {
                    putMissing(result, "acl.enabled", true);
                }
                require(result, connector, "name.srv.addr");
                break;
            case "mongodb":
                copy(result, stored, "uri");
                if (!result.containsKey("uri") && address != null) {
                    String username = stored.getString("username");
                    String credentials = username == null || username.isEmpty() ? ""
                            : encode(username) + ":" + encode(stored.getString("password")) + "@";
                    String database = stored.getString("dbname");
                    putMissing(result, "uri", "mongodb://" + credentials + address
                            + (database == null || database.isEmpty() ? "" : "/?authSource=" + encode(database)));
                }
                require(result, connector, "uri");
                break;
            case "neo4j":
                copy(result, stored, "uri");
                putMissing(result, "uri", address == null ? null : "bolt://" + address);
                authentication(result, stored);
                require(result, connector, "uri");
                break;
            case "milvus":
                copy(result, stored, "url");
                putMissing(result, "url", address == null ? null : "http://" + address);
                copy(result, stored, "token");
                // Milvus 表单允许匿名连接，空账号密码不能拼接成无效的冒号令牌。
                if (stored.getString("username") != null && !stored.getString("username").isEmpty()
                        && stored.getString("password") != null && !stored.getString("password").isEmpty()) {
                    putMissing(result, "token", stored.getString("username") + ":" + stored.getString("password"));
                }
                require(result, connector, "url");
                break;
            case "clickhouse":
                copy(result, stored, "host");
                putMissing(result, "host", address);
                authentication(result, stored);
                require(result, connector, "host");
                break;
            case "doris":
                copy(result, stored, "fenodes");
                putMissing(result, "fenodes", address(datasource.getIp(), stored.getLong("feHttpPort")));
                authentication(result, stored);
                require(result, connector, "fenodes");
                putMissing(result, "query-port", datasource.getPort());
                break;
            case "starrocks":
                copy(result, stored, "nodeUrls");
                String httpAddress = address(datasource.getIp(), stored.getLong("feHttpPort"));
                if (httpAddress != null) {
                    putMissing(result, "nodeUrls", Collections.singletonList(httpAddress));
                }
                DbQueryProperty dbQueryProperty = datasource.getDbQueryProperty();
                dbQueryProperty.setDbType(DbType.MYSQL.getDb());
                authentication(result, stored);
                if ("sink".equals(role)) {
                    copy(result, stored, "base-url", "jdbcUrl");
                    if (!result.containsKey("base-url")) {
                        putMissing(result, "base-url", dbQueryProperty.trainToJdbcUrl());
                    }
                    require(result, connector, "base-url");
                }
                require(result, connector, "nodeUrls");
                break;
            case "hive":
                copy(result, stored, "metastore_uri", "metastoreUri");
                String metastore = address(datasource.getIp(), stored.getLong("metastorePort"));
                putMissing(result, "metastore_uri", metastore == null ? null : "thrift://" + metastore);
                copy(result, stored, "kerberos_principal");
                copy(result, stored, "kerberos_keytab_path");
                if (Integer.valueOf(1).equals(stored.getInteger("useKerberos"))) {
                    JSONObject kerberos = stored.getJSONObject("kerberosConfig");
                    if (kerberos != null) {
                        // 客户端 Principal 用于登录，服务端 principal 不能替代客户端身份。
                        putMissing(result, "kerberos_principal", kerberos.getString("clientPrincipal"));
                        putMissing(result, "kerberos_keytab_path", kerberos.getString("keytabPath"));
                    }
                    require(result, connector, "kerberos_principal", "kerberos_keytab_path");
                }
                require(result, connector, "metastore_uri");
                break;
            case "tdengine":
                copy(result, stored, "url", "jdbcUrl");
                if (!result.containsKey("url")) {
                    putMissing(result, "url", datasource.getDbQueryProperty().trainToJdbcUrl());
                }
                authentication(result, stored);
                require(result, connector, "url");
                break;
            case "influxdb":
                copy(result, stored, "url");
                putMissing(result, "url", address == null ? null : "http://" + address);
                authentication(result, stored);
                require(result, connector, "url");
                break;
            case "maxcompute":
                copy(result, stored, "endpoint");
                copy(result, stored, "accessId");
                copy(result, stored, "accesskey", "accessKey");
                require(result, connector, "endpoint", "accessId", "accesskey");
                break;
            case "hdfsfile":
                // 前端将扩展参数序列化在 config 中，既支持 JSON 字符串也支持对象。
                JSONObject hdfs = stored.getJSONObject("config");
                hdfs = hdfs == null ? new JSONObject() : new JSONObject(hdfs);
                hdfs.putAll(stored);
                copy(result, hdfs, "fs.defaultFS", "defaultFS");
                putMissing(result, "fs.defaultFS", address == null ? null : "hdfs://" + address);
                copy(result, hdfs, "hdfs_site_path", "hdfsSitePath");
                copy(result, hdfs, "kerberos_principal", "kerberosPrincipal");
                copy(result, hdfs, "kerberos_keytab_path", "kerberosKeytabFilePath");
                copy(result, hdfs, "krb5_path", "krb5Path");
                copy(result, hdfs, "remote_user");
                require(result, connector, "fs.defaultFS");
                break;
            case "s3file":
                copy(result, stored, "fs.s3a.endpoint", "endpoint");
                putMissing(result, "fs.s3a.endpoint", address == null ? null : "http://" + address);
                copy(result, stored, "fs.s3a.aws.credentials.provider");
                putMissing(result, "fs.s3a.aws.credentials.provider",
                        "org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider");
                copy(result, stored, "access_key", "username");
                copy(result, stored, "secret_key", "password");
                require(result, connector, "fs.s3a.endpoint", "access_key", "secret_key");
                break;
            case "ossfile":
                copy(result, stored, "endpoint");
                copy(result, stored, "access_key", "keyId");
                copy(result, stored, "access_secret", "keySecret");
                require(result, connector, "endpoint", "access_key", "access_secret");
                break;
            default:
                throw new IllegalArgumentException("不支持的离线连接器：" + connector);
        }
        return result;
    }

    /** 正式参数名优先于平台别名，空密码及数值零仍保留。 */
    private static void copy(JSONObject target, JSONObject source, String key, String... aliases) {
        if (source.get(key) != null) {
            target.put(key, source.get(key));
            return;
        }
        for (String alias : aliases) {
            if (source.get(alias) != null) {
                target.put(key, source.get(alias));
                return;
            }
        }
    }

    private static void authentication(JSONObject target, JSONObject stored) {
        copy(target, stored, "username");
        copy(target, stored, "password");
    }

    private static void hostPort(JSONObject target, JSONObject stored, DaDatasourceRespDTO datasource) {
        copy(target, stored, "host");
        copy(target, stored, "port");
        putMissing(target, "host", datasource.getIp());
        putMissing(target, "port", datasource.getPort());
    }

    private static void putMissing(JSONObject target, String key, Object value) {
        if (value != null && !target.containsKey(key)) {
            target.put(key, value);
        }
    }

    /** 不用 JDBC 端口猜测 HTTP 或 metastore 端口，缺失时由调用方补充正式参数。 */
    private static void require(JSONObject config, String connector, String... keys) {
        for (String key : keys) {
            Object value = config.get(key);
            if (value == null || value.toString().trim().isEmpty()) {
                throw new IllegalArgumentException(connector + " 缺少连接参数 " + key
                        + "，请在数据源配置或 datasourceConfig 中填写");
            }
        }
    }

    private static String address(String host, Long port) {
        if (host == null || host.trim().isEmpty() || port == null) {
            return null;
        }
        // IPv6 地址拼接端口时需要方括号。
        return (host.contains(":") && !host.startsWith("[") ? "[" + host + "]" : host) + ":" + port;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name())
                    .replace("+", "%20");
        } catch (UnsupportedEncodingException exception) {
            throw new IllegalStateException("当前环境不支持 UTF-8", exception);
        }
    }

}
