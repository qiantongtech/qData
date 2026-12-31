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

package tech.qiantong.qdata.common.database.datasource;


import cn.hutool.db.ds.simple.SimpleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.dialect.HiveDialect;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.query.AbstractDbQueryFactory;
import tech.qiantong.qdata.common.database.query.CacheDbQueryFactoryBean;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractDataSourceFactory implements DataSourceFactory {

    @Override
    public DbQuery createDbQuery(DbQueryProperty property) {
        property.viald();
        DbType dbType = DbType.getDbType(property.getDbType());
        DataSource dataSource = null;
        Object client = null;
        Map<String, Object> clientData = new HashMap<>();
        // 数据库走 JDBC，其余数据源由方言创建客户端。
        if (dbType.getType() == DbType.Type.DB) {
            dataSource = createDataSource(property);
        } else {
            client = createClient(property, dbType, clientData);
        }
        DbQuery dbQuery = null;
        if (dataSource != null) {
            dbQuery = createDbQuery(property, dataSource, dbType);
        } else if (client != null) {
            dbQuery = createClientQuery(property, dbType, client, clientData);
        }
        return dbQuery;
    }

    public DbQuery createDbQuery(DbQueryProperty dbQueryProperty, DataSource dataSource, DbType dbType) {
        DbDialect dbDialect = requireDialect(dbType);
        AbstractDbQueryFactory dbQuery = new CacheDbQueryFactoryBean();
        dbQuery.setDbQueryProperty(dbQueryProperty);
        dbQuery.setDataSource(dataSource);
        dbQuery.setDbDialect(dbDialect);
        if (dbType.getType() == DbType.Type.DB) {
            dbQuery.setJdbcTemplate(new JdbcTemplate(dataSource));
        }
        return dbQuery;
    }

    public Object createClient(DbQueryProperty property, DbType dbType, Map<String, Object> clientData) {
        DbDialect dbDialect = requireDialect(dbType);
        try {
            return dbDialect.createClient(property, clientData);
        } catch (DataQueryException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new DataQueryException("创建连接失败", exception);
        }
    }

    public DbQuery createClientQuery(DbQueryProperty property, DbType dbType, Object client, Map<String, Object> clientData) {
        DbDialect dbDialect = requireDialect(dbType);
        AbstractDbQueryFactory dbQuery = new CacheDbQueryFactoryBean();
        dbQuery.setDbQueryProperty(property);
        dbQuery.setClient(client);
        dbQuery.setClientData(clientData);
        dbQuery.setDbDialect(dbDialect);
        return dbQuery;
    }

    private DbDialect requireDialect(DbType dbType) {
        DbDialect dbDialect = DialectFactory.getDialect(dbType);
        if (dbDialect == null) {
            throw new DataQueryException("db.error.datasource.dev", "This database type is under development");
        }
        return dbDialect;
    }

    public DataSource createDataSource(DbQueryProperty property) {
        SimpleDataSource dataSource = null;
        if (DbType.HIVE.getDb().equals(property.getDbType())) {
            HiveDialect.registerKerberosIfNeeded(property);
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "org.apache.hive.jdbc.HiveDriver");
        } else if (DbType.DB2.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.ibm.db2.jcc.DB2Driver");
        } else if (DbType.SQL_SERVER2008.getDb()
                .equals(property.getDbType()) && tech.qiantong.qdata.common.utils.StringUtils.startsWith(property.trainToJdbcUrl(), "jdbc:jtds:sqlserver")) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "net.sourceforge.jtds.jdbc.Driver");
        } else if (DbType.TDENGINE.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.taosdata.jdbc.ws.WebSocketDriver");
        } else if (DbType.GBase.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.gbasedbt.jdbc.Driver");
        } else if (DbType.STAR_ROCKS.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.starrocks.cj.jdbc.Driver");
        } else if (DbType.SAP_HANA.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.sap.db.jdbc.Driver");
        } else if (DbType.OCEAN_BASE.getDb().equals(property.getDbType())) {
            // OceanBase MySQL 兼容租户使用 MySQL 协议。通用 JDBC 连接工厂与 Spark
            // 保持一致，将平台内部的 jdbc:oceanbase: 前缀转为 MySQL 驱动可识别的前缀。
            String jdbcUrl = property.trainToJdbcUrl().replaceFirst("^jdbc:oceanbase:", "jdbc:mysql:");
            dataSource = new SimpleDataSource(jdbcUrl, property.getUsername(), property.getPassword(), "com.mysql.cj.jdbc.Driver");
        } else if (DbType.OCEAN_BASE_ORACLE.getDb().equals(property.getDbType())) {
            // OceanBase Oracle 兼容租户使用 OceanBase Oracle JDBC 驱动。
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.oceanbase.jdbc.Driver");
        } else if (DbType.PRESTO.getDb().equals(property.getDbType())) {
            // 空字符串也会被 Presto JDBC 当成 password 属性，因此必须转为 null。
            String password = tech.qiantong.qdata.common.utils.StringUtils.isBlank(property.getPassword()) ? null : property.getPassword();
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), password, "com.facebook.presto.jdbc.PrestoDriver");
        } else if (DbType.OPEN_GAUSS.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "org.opengauss.Driver");
        } else if (DbType.GBASE8A.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), property.getDriver());
        } else if (DbType.GBASE8C.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.gbase8c.Driver");
        } else if (DbType.GAUSS_DB.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.huawei.gauss200.jdbc.Driver");
        } else if (DbType.HIGHGO.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.highgo.jdbc.Driver");
        } else {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword());
        }
        return dataSource;
    }

    protected String trainToJdbcUrl(DbQueryProperty property) {
        String url = DbType.getDbType(property.getDbType()).getUrl();
        if (StringUtils.isEmpty(url)) {
            throw new DataQueryException("db.error.invalid.dbtype", "Invalid database type");
        }
        url = url.replace("${host}", property.getHost());
        url = url.replace("${port}", String.valueOf(property.getPort()));
        if (DbType.ORACLE.getDb().equals(property.getDbType()) || DbType.ORACLE_12C.getDb()
                .equals(property.getDbType())) {
            url = url.replace("${sid}", property.getSid());
        } else if (!StringUtils.isEmpty(property.getDbName())) {
            url = url.replace("${dbName}", property.getDbName());
        }
        return url;
    }
}
