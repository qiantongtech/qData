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
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.constants.DbType;

import java.util.EnumMap;
import java.util.Map;

@Slf4j
public class DialectRegistry {

    private final Map<DbType, DbDialect> dialect_enum_map = new EnumMap<>(DbType.class);

    public DialectRegistry() {
        dialect_enum_map.put(DbType.MARIADB, new MariaDBDialect());
        dialect_enum_map.put(DbType.MYSQL, new MySqlDialect());
        dialect_enum_map.put(DbType.ORACLE_12C, new Oracle12cDialect());
        dialect_enum_map.put(DbType.ORACLE, new OracleDialect());
        dialect_enum_map.put(DbType.POSTGRE_SQL, new PostgreDialect());
        dialect_enum_map.put(DbType.SQL_SERVER2008, new SQLServer2008Dialect());
        dialect_enum_map.put(DbType.SQL_SERVER, new SQLServerDialect());
        dialect_enum_map.put(DbType.DM8, new DM8Dialect());
        dialect_enum_map.put(DbType.OTHER, new UnknownDialect());
        dialect_enum_map.put(DbType.KINGBASE8, new Kingbase8Dialect());
        dialect_enum_map.put(DbType.HIVE, new HiveDialect());
        dialect_enum_map.put(DbType.DORIS, new DorisDialect());
        dialect_enum_map.put(DbType.PHOENIX, new PhoenixDialect());
        dialect_enum_map.put(DbType.DB2, new DB2Dialect());
        dialect_enum_map.put(DbType.OSCAR, new OSCARDialect());
        dialect_enum_map.put(DbType.HIGHGO, new HighGoDialect());
        dialect_enum_map.put(DbType.GBASE8A, new GBase8aDialect());
        dialect_enum_map.put(DbType.GBase, new GBase8sDialect());
        dialect_enum_map.put(DbType.KAFKA, new KafkaDialect());
        dialect_enum_map.put(DbType.STAR_ROCKS, new StarRocksDialect());
        dialect_enum_map.put(DbType.ODPS, new OdpsDialect());
        dialect_enum_map.put(DbType.CLICK_HOUSE, new ClickHouseDialect());
        dialect_enum_map.put(DbType.SAP_HANA, new SapHanaDialect());
        dialect_enum_map.put(DbType.PRESTO, new PrestoDialect());
        dialect_enum_map.put(DbType.OCEAN_BASE, new OceanBaseDialect());
        dialect_enum_map.put(DbType.OCEAN_BASE_ORACLE, new OceanBaseOracleDialect());
        dialect_enum_map.put(DbType.TIDB, new TiDBDialect());
        dialect_enum_map.put(DbType.OPEN_GAUSS, new OpenGaussDialect());
        dialect_enum_map.put(DbType.GBASE8C, new GBase8cDialect());
        dialect_enum_map.put(DbType.GAUSS_DB, new GaussDbDialect());
        dialect_enum_map.put(DbType.TDENGINE, new TDengineDialect());
        dialect_enum_map.put(DbType.INFLUXDB, new InfluxDbDialect());
    }
    public DbDialect getDialect(DbType dbType) {
        return dialect_enum_map.get(dbType);
    }

    public static boolean isMongoDBAvailable() {
        try {
            Class.forName("org.bson.conversions.Bson");
            Class.forName("com.mongodb.client.MongoClient");
            return true;
        } catch (ClassNotFoundException e) {
            log.info("无Mongo依赖");
            return false;
        }
    }

    public static boolean isRocketMQAvailable() {
        try {
            Class.forName("org.apache.rocketmq.remoting.RPCHook");
            return true;
        } catch (ClassNotFoundException e) {
            log.info("无RocketMQ依赖");
            return false;
        }
    }
}
