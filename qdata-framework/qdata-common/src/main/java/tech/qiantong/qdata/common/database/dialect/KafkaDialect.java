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

import cn.hutool.core.lang.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;

import javax.sql.DataSource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-20 16:44
 **/
@Slf4j
public class KafkaDialect extends AbstractDbDialect {

    private static final String TEST_TOPIC = "test-connection-topic";

    @Override
    public RowMapper<DbTable> tableMapper() {
        return null;
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return null;
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return null;
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return null;
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return null;
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return null;
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return null;
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        return null;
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
    public String getDbName(DbName dbName) {
        return null;
    }

    @Override
    public Object createClient(DbQueryProperty dbQueryProperty, Map<String, Object> clientData) {
        Properties props = new Properties();
        props.put("bootstrap.servers", dbQueryProperty.getHost() + ":" + dbQueryProperty.getPort()); // Kafka cluster address
        props.put("default.api.timeout.ms", 10000); // api request timeout
        props.put("request.timeout.ms", 10000); // Set the request timeout to 10 seconds
        props.put("admin.request.timeout.ms", 10000); // Set the management request timeout to 10 seconds
        if (dbQueryProperty.getConfig() != null && !dbQueryProperty.getConfig().isEmpty()) {
            dbQueryProperty.getConfig().forEach((k, v) -> props.put(k, v));
        }
        return AdminClient.create(props);
    }

    @Override
    public void closeClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
        ((AdminClient) client).close();
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        // 直接调用方言时，由方言负责临时客户端的生命周期。
        try (AdminClient admin = (AdminClient) createClient(dbQueryProperty, Collections.emptyMap())) {
            return validClient(dbQueryProperty, admin, Collections.emptyMap());
        }
    }

    @Override
    public Boolean validClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
        String topic = TEST_TOPIC + "-" + UUID.randomUUID();
        AdminClient admin = (AdminClient) client;
        try {
            NewTopic newTopic = new NewTopic(topic, 1, (short) 1);
            //Create topic
            admin.createTopics(Collections.singleton(newTopic)).all().get();
            //Delete topic
            admin.deleteTopics(Collections.singleton(topic)).all().get();
            return true;
        } catch (Exception e) {
            throw new DataQueryException("db.error.connection.retry", "Database connection failed, please try again later");
        }
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return null;
    }
}
