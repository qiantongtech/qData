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

import tech.qiantong.qdata.common.database.exception.DataQueryException;

/**
 * Database type
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public enum DbType {

    /**
     * MYSQL
     */
    MYSQL("MySql", "MySql数据库", "jdbc:mysql://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8", Type.DB),
    /**
     * MARIADB
     */
    MARIADB("2", "MariaDB数据库", "jdbc:mariadb://${host}:${port}/${dbName}", Type.DB),
    /**
     * ORACLE
     */
    ORACLE("Oracle11", "Oracle11g及以下数据库", "jdbc:oracle:thin:@${host}:${port}:${sid}", Type.DB),
    /**
     * oracle12c new pagination
     */
    ORACLE_12C("Oracle", "Oracle12c+数据库", "jdbc:oracle:thin:@${host}:${port}:${sid}", Type.DB),
    /**
     * POSTGRESQL
     */
    POSTGRE_SQL("PostgreSQL", "PostgreSQL数据库", "jdbc:postgresql://${host}:${port}/${dbName}?stringtype=unspecified", Type.DB),
    /**
     * SQLServer 2008 and below
     */
    SQL_SERVER2008("SQL_Server2008", "SQLServer2008及以下数据库", "jdbc:jtds:sqlserver://${host}:${port}/${dbName};ssl=off", Type.DB),
    /**
     * SQLSERVER
     */
    SQL_SERVER("SQL_Server", "SQLServer2012+数据库", "jdbc:sqlserver://${host}:${port};DatabaseName=${dbName};encrypt=false;trustServerCertificate=true", Type.DB),
    /**
     * UNKONWN DB
     */
    OTHER("8", "其他数据库", "", Type.DB),
    /**
     * DM8 (Dameng8)
     */
    DM8("DM8", "达梦8", "jdbc:dm://${host}:${port}?schema=${dbName}", Type.DB),
    /**
     * KingbaseES database
     */
    KINGBASE8("Kingbase8", "人大金仓数据库", "jdbc:kingbase8://${host}:${port}/${dbName}?stringtype=unspecified", Type.DB),
    /**
     * KingbaseES database
     */
    HIVE("Hive", "Hive on HBase", "jdbc:hive2://${host}:${port}/${dbName}", Type.DB),
    /**
     * HDFS database
     */
    HDFS("HDFS", "HDFS数据库", "jdbc:kingbase8://${host}:${port}", Type.FILE),
    /**
     * Kafka
     */
    KAFKA("Kafka", "人大金仓数据库", "${host}:${port}", Type.OTHER),

    /**
     * Phoenix(HBase)
     */
    PHOENIX("Phoenix", "Phoenix数据库", "jdbc:phoenix:${host}:${port}:/${dbName}", Type.DB),

    /**
     * Doris
     */
    DORIS("Doris", "Doris数据库", "jdbc:mysql://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&useSSL=false&rewriteBatchedStatements=true&useServerPrepStmts=true&serverTimezone=GMT%2B8", Type.DB),

    /**
     * ClickHouse
     */
    CLICK_HOUSE("ClickHouse", "ClickHouse数据库", "jdbc:clickhouse://${host}:${port}/${dbName}", Type.DB),
    /**
     * MongoDB (official Java Driver)
     */
    MONGODB("MongoDB", "MongoDB数据库", "mongodb://${user}:${password}@${host}:${port}/${dbName}?authSource=${authDb}", Type.OTHER),

    /**
     * OSCAR database (official Java Driver)
     */
    OSCAR("OSCAR", "神通数据库", "jdbc:oscar://${host}:${port}/${dbName}", Type.DB),

    /**
     * DB2 idm
     */
    DB2("DB2", "DB2", "jdbc:db2://${host}:${port}/${dbName}", Type.DB),
    /**
     * Redis
     */
    REDIS("Redis", "Redis", "", Type.OTHER),
    /**
     * RabbitMQ
     */
    RABBITMQ("RabbitMQ", "RabbitMQ消息队列", "", Type.OTHER),
    /**
     * RocketMQ
     */
    ROCKETMQ("RocketMQ", "RocketMQ消息队列", "", Type.OTHER),
    /**
     * FTP
     */
    FTP("FTP", "FTP", "", Type.FILE),
    /**
     * FTP
     */
    OSS_ALIYUN("OSS-ALIYUN", "OSS(阿里云)", "", Type.FILE),

    HIGHGO("HighGo", "瀚高数据库（HGDB）", "jdbc:highgo://${host}:${port}/${dbName}?stringtype=unspecified&sslmode=disable", Type.DB),

    GBASE8A("GBase8a", "GBase 8a", "jdbc:gbase://${host}:${port}/${dbName}", Type.DB),

    GBase("GBase", "GBase 8s", "jdbc:gbasedbt-sqli://${host}:${port}/${dbName}:GBASEDBTSERVER=gbase01;DB_LOCALE=zh_CN.utf8;CLIENT_LOCALE=zh_CN.utf8;DELIMIDENT=y;IGNORECASE=TRUE", Type.DB),

    TDENGINE("TDengine", "TDengine", "jdbc:TAOS-WS://${host}:${port}/${dbName}?timezone=Asia/Shanghai&charset=UTF-8&varcharAsString=true", Type.DB),

    INFLUXDB("InfluxDB", "InfluxDB", "http://${host}:${port}", Type.OTHER),

    STAR_ROCKS("StarRocks", "StarRocks", "jdbc:starrocks://${host}:${port}/${dbName}?rewriteBatchedStatements=true&useLocalSessionState=true&elideSetAutoCommits=true&connectTimeout=5000&socketTimeout=60000", Type.DB), ODPS("ODPS", "ODPS(阿里云)", "", Type.OTHER), SAP_HANA("SAP-HANA", "SAPHANA内存列式数据库，以Schema作为业务数据隔离单元，新建Schema等同于新建业务数据库，适配SAP ERP、S/4HANA及企业实时分析数仓接入", "jdbc:sap://${host}:${port}/", Type.DB), PRESTO("PRESTO", "Presto分布式交互式SQL查询引擎，层级结构为Catalog->Schema->Table，跨多数据源联邦查询，用于数据湖、多源数据联合分析场景", "jdbc:presto://${host}:${port}/${catalog}", Type.DB), OCEAN_BASE("OCEANBASE", "OceanBase分布式数据库【MySQL兼容租户】", "jdbc:oceanbase://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf8&rewriteBatchedStatements=true&useSSL=false", Type.DB), OCEAN_BASE_ORACLE("OCEANBASE_ORACLE", "OceanBase分布式数据库【Oracle兼容租户】", "jdbc:oceanbase:oracle://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf8&useSSL=false", Type.DB), TIDB("TIDB", "TiDB分布式数据库", "jdbc:mysql://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf8&rewriteBatchedStatements=true&useSSL=false&serverTimezone=Asia/Shanghai", Type.DB), OPEN_GAUSS("openGauss", "openGauss数据库", "jdbc:opengauss://${host}:${port}/${dbName}", Type.DB), GBASE8C("GBase8c", "GBase 8c数据库", "jdbc:gbase8c://${host}:${port}/${dbName}", Type.DB), GAUSS_DB("GaussDB", "GaussDB(DWS)数据库", "jdbc:gaussdb://${host}:${port}/${dbName}", Type.DB);


    /**
     * Database name
     */
    private final String db;

    /**
     * Description
     */
    private final String desc;

    /**
     * url
     */
    private final String url;

    /**
     * 数据源分类，用于区分 JDBC 连接和方言客户端。
     */
    private final Type type;

    public enum Type {
        DB("db", "数据库"), FILE("file", "文件"), OTHER("other", "其他");

        private final String code;
        private final String desc;

        Type(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public String getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    public Type getType() {
        return type;
    }


    public String getDb() {
        return this.db;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getUrl() {
        return this.url;
    }

    DbType(String db, String desc, String url, Type type) {
        this.db = db;
        this.desc = desc;
        this.url = url;
        this.type = type;
    }

    /**
     * Get database type
     *
     * @param dbType Database type string
     */
    public static DbType getDbType(String dbType) {
        for (DbType type : DbType.values()) {
            if (type.db.equals(dbType)) {
                return type;
            }
        }
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }
}
