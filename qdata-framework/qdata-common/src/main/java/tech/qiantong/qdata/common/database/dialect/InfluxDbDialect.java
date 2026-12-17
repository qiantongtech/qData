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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;

import javax.sql.DataSource;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * InfluxDB 2.x connection dialect.
 *
 * The current implementation supports datasource connection testing only.
 * InfluxDB 2.x uses an HTTP API and is not a JDBC datasource.
 */
@Slf4j
public class InfluxDbDialect extends AbstractDbDialect {

    @Override
    public RowMapper<DbTable> tableMapper() {
        throw unsupported();
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        throw unsupported();
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        throw unsupported();
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        throw unsupported();
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        throw unsupported();
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        throw unsupported();
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        throw unsupported();
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName,
                                       String tableFieldValue, String setValue) {
        throw unsupported();
    }

    @Override
    public Object createClient(DbQueryProperty property, Map<String, Object> clientData) {
        // HTTP 连接仅在校验期间打开，客户端状态只需保存服务端地址。
        return trainToJdbcUrl(property);
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        return validateEndpoint(dbQueryProperty, trainToJdbcUrl(dbQueryProperty));
    }

    @Override
    public Boolean validClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
        return validateEndpoint(property, (String) client);
    }

    private Boolean validateEndpoint(DbQueryProperty dbQueryProperty, String baseUrl) {
        HttpURLConnection connection = null;
        try {
            String url = baseUrl + "/api/v2/buckets?org="
                    + URLEncoder.encode(dbQueryProperty.getUsername(), StandardCharsets.UTF_8.name())
                    + "&name=" + URLEncoder.encode(dbQueryProperty.getDbName(), StandardCharsets.UTF_8.name());
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("Authorization", "Token " + dbQueryProperty.getPassword());

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new DataQueryException("InfluxDB数据库连接失败，请检查地址、Org和Token配置");
            }

            try (InputStream inputStream = connection.getInputStream()) {
                JSONObject result = JSON.parseObject(new String(readAllBytes(inputStream), StandardCharsets.UTF_8));
                JSONArray buckets = result.getJSONArray("buckets");
                if (buckets == null || buckets.isEmpty()) {
                    throw new DataQueryException("InfluxDB连接成功，但未找到指定的Bucket");
                }
            }
            return true;
        } catch (Exception e) {
            log.error("InfluxDB connection test failed, url={}", baseUrl, e);
            if (e instanceof DataQueryException) {
                throw (DataQueryException) e;
            }
            throw new DataQueryException("InfluxDB数据库连接失败，请检查地址、Org、Token和Bucket配置");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        int port = property.getPort() == null ? 8086 : property.getPort();
        return "http://" + property.getHost() + ":" + port;
    }

    private UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("InfluxDB当前仅支持数据源连接测试");
    }

    private byte[] readAllBytes(InputStream inputStream) throws java.io.IOException {
        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, length);
        }
        return outputStream.toByteArray();
    }
}
