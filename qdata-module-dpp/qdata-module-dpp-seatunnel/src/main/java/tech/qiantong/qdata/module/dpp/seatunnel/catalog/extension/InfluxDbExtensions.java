/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.module.dpp.seatunnel.catalog.extension;

import org.apache.seatunnel.shade.com.typesafe.config.Config;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.ConfigValidator;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.api.options.ConnectorCommonOptions;
import org.apache.seatunnel.api.table.catalog.CatalogTable;
import org.apache.seatunnel.api.table.catalog.CatalogTableUtil;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * InfluxDB 连接器（connector-influxdb）扩展条件的移植实现，对应官方 {@code InfluxDBSourceFactory}
 * 的 {@code SingleTableValidator} 与 {@code TablesValidator}。
 *
 * <p>官方多表校验直接调用工厂中的 {@code buildTables}，其中构造了 {@code InfluxDBSourceTable}，
 * 但校验只关心构造过程中抛出的异常；这里逐行保留其校验与读取顺序（含 {@code SourceConfig.loadConfig}
 * 读取的各参数），只是不保留构造出的对象。
 */
final class InfluxDbExtensions {

    private static final String SOURCE_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.influxdb.source.InfluxDBSourceFactory";

    // ---------------------------------------------------------------- 官方参数（InfluxDBCommonOptions / InfluxDBSourceOptions）

    private static final Option<String> USERNAME =
            Options.key("username").stringType().noDefaultValue().withDescription("the influxdb server username");
    private static final Option<String> PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("the influxdb server password");
    private static final Option<String> URL =
            Options.key("url").stringType().noDefaultValue().withDescription("the influxdb server url");
    private static final Option<Long> CONNECT_TIMEOUT_MS =
            Options.key("connect_timeout_ms").longType().defaultValue(15000L)
                    .withDescription("the influxdb client connect timeout ms");
    private static final Option<Integer> QUERY_TIMEOUT_SEC =
            Options.key("query_timeout_sec").intType().defaultValue(3)
                    .withDescription("the influxdb client query timeout ms");
    private static final Option<String> DATABASES =
            Options.key("database").stringType().noDefaultValue().withDescription("the influxdb server database");
    private static final Option<String> EPOCH =
            Options.key("epoch").stringType().defaultValue("n").withDescription("the influxdb server query epoch");
    private static final Option<String> SQL =
            Options.key("sql").stringType().noDefaultValue().withDescription("the influxdb server query sql");
    private static final Option<String> SQL_WHERE =
            Options.key("where").stringType().noDefaultValue()
                    .withDescription("the influxdb server query sql where condition");
    private static final Option<String> SPLIT_COLUMN =
            Options.key("split_column").stringType().noDefaultValue()
                    .withDescription("the influxdb column which is used as split key");
    private static final Option<Integer> PARTITION_NUM =
            Options.key("partition_num").intType().defaultValue(0).withDescription("the influxdb server partition num");
    private static final Option<Integer> UPPER_BOUND =
            Options.key("upper_bound").intType().noDefaultValue().withDescription("the influxdb server upper bound");
    private static final Option<Integer> LOWER_BOUND =
            Options.key("lower_bound").intType().noDefaultValue().withDescription("the influxdb server lower bound");

    private InfluxDbExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(SOURCE_FACTORY + "$SingleTableValidator", SingleTableValidator::new);
        registrar.add(SOURCE_FACTORY + "$TablesValidator", TablesValidator::new);
    }

    /**
     * 对应官方 {@code InfluxDBSourceFactory.tableRule()}：单表所需参数。
     */
    private static OptionRule tableRule() {
        return OptionRule.builder()
                .required(SQL, DATABASES, ConnectorCommonOptions.SCHEMA)
                .bundled(LOWER_BOUND, UPPER_BOUND, PARTITION_NUM, SPLIT_COLUMN)
                .build();
    }

    /**
     * 对应官方 {@code InfluxDBSourceFactory.buildTables}（只保留校验行为）。
     */
    private static void buildTables(ReadonlyConfig config) {
        if (config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
            throw new OptionValidationException(
                    "根级别的 schema 不能与 tables_configs 同时使用");
        }
        if (config.getOptional(SQL_WHERE).isPresent()) {
            throw new OptionValidationException(
                    "使用 tables_configs 时，WHERE 条件需要写在各项自己的 sql 中，不能单独配置 where 参数");
        }
        for (String key : Arrays.asList("lower_bound", "upper_bound", "partition_num", "split_column")) {
            if (config.toConfig().hasPath(key)) {
                throw new OptionValidationException(
                        "%s 需要在 tables_configs 的每一项内配置", key);
            }
        }
        Set<String> supported =
                new HashSet<>(
                        Arrays.asList(
                                "sql",
                                "database",
                                "schema",
                                "lower_bound",
                                "upper_bound",
                                "partition_num",
                                "split_column"));
        Set<String> ids = new HashSet<>();
        List<Map<String, Object>> entries = config.get(ConnectorCommonOptions.TABLE_CONFIGS);
        if (entries.isEmpty()) {
            throw new OptionValidationException("tables_configs 不能为空");
        }
        Config sharedConfig = config.toConfig().withoutPath(ConnectorCommonOptions.TABLE_CONFIGS.key());
        for (int i = 0; i < entries.size(); i++) {
            Map<String, Object> entry = entries.get(i);
            for (String key : entry.keySet()) {
                if (!supported.contains(key)) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：不支持表级参数 '%s'，连接参数需要配置在根级别",
                            i, key);
                }
            }
            ReadonlyConfig tableConfig =
                    ReadonlyConfig.fromConfig(
                            ReadonlyConfig.fromMap(entry).toConfig().withFallback(sharedConfig));
            try {
                ConfigValidator.of(tableConfig).validate(tableRule());
                String sql = tableConfig.get(SQL);
                String database = tableConfig.get(DATABASES);
                if (sql.trim().isEmpty() || database.trim().isEmpty()) {
                    throw new OptionValidationException("sql 和 database 不能为空白");
                }
                Object table =
                        tableConfig
                                .get(ConnectorCommonOptions.SCHEMA)
                                .get(ConnectorCommonOptions.TABLE.key());
                if (!(table instanceof String) || ((String) table).trim().isEmpty()) {
                    throw new OptionValidationException(
                            "必须配置 schema.table 且不能为空白");
                }
                CatalogTable catalogTable = CatalogTableUtil.buildWithConfig(tableConfig);
                SourceConfig sourceConfig = SourceConfig.loadConfig(tableConfig);
                if (sourceConfig.partitionNum < 0
                        || (sourceConfig.partitionNum > 0
                                && (sourceConfig.lowerBound > sourceConfig.upperBound
                                        || sourceConfig.splitKey.trim().isEmpty()))) {
                    throw new OptionValidationException(
                            "范围切分配置不合法：partition_num 不能为负数，lower_bound <= upper_bound，且 split_column 不能为空白");
                }
                String id = catalogTable.getTableId().toTablePath().toString();
                if (sourceConfig.partitionNum > 0
                        && (!sql.matches(
                                        "(?is)\\s*select\\s+(?:\\*|\\w+(?:\\s*,\\s*\\w+)*)\\s+from\\s+\\w+(?:\\s+where\\s+.+)?\\s*")
                                || sql.matches("(?s).*[\\\"';()/].*")
                                || sql.contains("--")
                                || sql.matches(
                                        "(?is).*\\b(group|order|limit|offset|slimit|soffset|fill|tz)\\b.*"))) {
                    throw new OptionValidationException(
                            "tables_configs 中的范围切分只支持 SELECT 字段 FROM measurement（可带 WHERE 条件）的简单查询；带引号的标识符、字符串字面量、函数、子查询或尾部子句请使用不切分的查询");
                }
                if (!ids.add(id)) {
                    throw new OptionValidationException("表标识 '%s' 重复", id);
                }
            } catch (RuntimeException e) {
                throw new OptionValidationException("tables_configs[%d]：%s", i, e.getMessage());
            }
        }
    }

    /**
     * 对应官方 {@code SourceConfig.loadConfig}（含父类 {@code InfluxDBConfig} 构造器）的读取顺序与取值。
     */
    private static final class SourceConfig {
        private int partitionNum;
        private String splitKey;
        private long lowerBound;
        private long upperBound;

        static SourceConfig loadConfig(ReadonlyConfig config) {
            // InfluxDBConfig(ReadonlyConfig)
            config.get(URL);
            config.get(USERNAME);
            config.get(PASSWORD);
            config.get(DATABASES);
            config.get(EPOCH);
            long connectTimeOut = config.get(CONNECT_TIMEOUT_MS);
            int queryTimeOut = config.get(QUERY_TIMEOUT_SEC);
            // SourceConfig.loadConfig
            SourceConfig sourceConfig = new SourceConfig();
            config.get(SQL);
            sourceConfig.partitionNum = config.get(PARTITION_NUM);
            if (config.getOptional(UPPER_BOUND).isPresent()) {
                sourceConfig.upperBound = config.get(UPPER_BOUND);
            }
            if (config.getOptional(LOWER_BOUND).isPresent()) {
                sourceConfig.lowerBound = config.get(LOWER_BOUND);
            }
            if (config.getOptional(SPLIT_COLUMN).isPresent()) {
                sourceConfig.splitKey = config.get(SPLIT_COLUMN);
            }
            return sourceConfig;
        }
    }

    /**
     * 对应官方 {@code InfluxDBSourceFactory$SingleTableValidator}，挂在根级 {@code sql} 上：
     * 用单表规则（sql、database、schema 必填，分区参数成组）校验整份配置。
     */
    static final class SingleTableValidator extends PortedExtension {

        SingleTableValidator() {
            super("'database' and 'schema' are required with root-level 'sql'",
                    "在根级别配置 sql 时必须配置 database 和 schema");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object sql) {
            ConfigValidator.of(config).validate(tableRule());
            return true;
        }
    }

    /**
     * 对应官方 {@code InfluxDBSourceFactory$TablesValidator}，挂在 {@code tables_configs} 上：
     * 每个表须有查询、database 和 schema，且表标识唯一。
     */
    static final class TablesValidator extends PortedExtension {

        TablesValidator() {
            super("each table needs a query, database, and schema with a unique table identity",
                    "每张表都需要 query、database，以及表标识不重复的 schema");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object entries) {
            buildTables(config);
            return true;
        }
    }
}
