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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.api.options.ConnectorCommonOptions;
import org.apache.seatunnel.api.table.catalog.CatalogTable;
import org.apache.seatunnel.api.table.catalog.CatalogTableUtil;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * IoTDB 连接器（connector-iotdb）扩展条件的移植实现，对应官方 {@code IoTDBSourceFactory}
 * 的 {@code SingleTableValidator} 与 {@code TableConfigsValidator}。
 */
final class IoTDbExtensions {

    private static final String SOURCE_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.iotdb.source.IoTDBSourceFactory";

    // ---------------------------------------------------------------- 官方参数（IoTDBSourceOptions）

    private static final Option<String> SQL =
            Options.key("sql").stringType().noDefaultValue().withDescription("sql");
    private static final Option<String> USERNAME =
            Options.key("username").stringType().noDefaultValue().withDescription("usernam");
    private static final Option<String> PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("password");
    private static final Option<String> NODE_URLS =
            Options.key("node_urls").stringType().noDefaultValue().withDescription("node urls");
    private static final Option<Integer> FETCH_SIZE =
            Options.key("fetch_size").intType().noDefaultValue().withDescription("fetch size");
    private static final Option<Integer> THRIFT_DEFAULT_BUFFER_SIZE =
            Options.key("thrift_default_buffer_size").intType().noDefaultValue()
                    .withDescription(" default thrift buffer size of iot db ");
    private static final Option<Integer> THRIFT_MAX_FRAME_SIZE =
            Options.key("thrift_max_frame_size").intType().noDefaultValue()
                    .withDescription("thrift max frame size ");
    private static final Option<Boolean> ENABLE_CACHE_LEADER =
            Options.key("enable_cache_leader").booleanType().noDefaultValue()
                    .withDescription("enable cache leader ");
    private static final Option<String> VERSION =
            Options.key("version").stringType().noDefaultValue().withDescription("version");
    private static final Option<Long> LOWER_BOUND =
            Options.key("lower_bound").longType().noDefaultValue().withDescription("low bound");
    private static final Option<Long> UPPER_BOUND =
            Options.key("upper_bound").longType().noDefaultValue().withDescription("upper bound");
    private static final Option<Integer> NUM_PARTITIONS =
            Options.key("num_partitions").intType().noDefaultValue().withDescription("num partitions");

    private IoTDbExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(SOURCE_FACTORY + "$SingleTableValidator", SingleTableValidator::new);
        registrar.add(SOURCE_FACTORY + "$TableConfigsValidator", TableConfigsValidator::new);
    }

    /**
     * 对应官方 {@code IoTDBSourceFactory$SingleTableValidator}，挂在根级 {@code sql} 上：必须配置 schema。
     */
    static final class SingleTableValidator extends PortedExtension {

        SingleTableValidator() {
            super("root-level sql requires schema", "在根级别配置 sql 时必须配置 schema");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object sql) {
            if (!config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
                throw new OptionValidationException(
                        "在根级别配置 sql 时必须配置 schema");
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code IoTDBSourceFactory$TableConfigsValidator}，挂在 {@code tables_configs} 上：
     * schema 与时间分区只能写在各条目中；连接参数只能写在根级；每个条目须有 sql 与 schema.table，
     * 表标识唯一；配置时间分区时 SQL 须为简单查询且分区参数完整有效。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each tables_configs entry requires sql and a schema with a unique table identity",
                    "tables_configs 的每一项都需要 sql，以及表标识不重复的 schema");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()
                    || config.getOptional(LOWER_BOUND).isPresent()
                    || config.getOptional(UPPER_BOUND).isPresent()
                    || config.getOptional(NUM_PARTITIONS).isPresent()) {
                throw new OptionValidationException(
                        "使用 tables_configs 时，schema 与时间分区参数需要在每一项内分别配置");
            }
            Set<String> tableIds = new HashSet<>();
            for (int i = 0; i < entries.size(); i++) {
                ReadonlyConfig table = ReadonlyConfig.fromMap(entries.get(i));
                for (Option<?> connectionOption :
                        new Option<?>[]{
                            NODE_URLS,
                            USERNAME,
                            PASSWORD,
                            FETCH_SIZE,
                            THRIFT_DEFAULT_BUFFER_SIZE,
                            THRIFT_MAX_FRAME_SIZE,
                            ENABLE_CACHE_LEADER,
                            VERSION
                        }) {
                    if (table.getOptional(connectionOption).isPresent()) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：%s 必须在 source 级别配置",
                                i, connectionOption.key());
                    }
                }
                String sql = table.getOptional(SQL).orElse("");
                Map<String, Object> schema =
                        table.getOptional(ConnectorCommonOptions.SCHEMA).orElse(Collections.emptyMap());
                Object name = schema.get(ConnectorCommonOptions.TABLE.key());
                if (sql.trim().isEmpty()
                        || !(name instanceof String)
                        || ((String) name).trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d] 需要非空白的 sql 和 schema.table", i);
                }
                CatalogTable catalog = CatalogTableUtil.buildWithConfig(table);
                if (!tableIds.add(catalog.getTablePath().toString())) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：表标识 '%s' 重复",
                            i, catalog.getTablePath());
                }
                if (table.getOptional(NUM_PARTITIONS).isPresent()
                        || table.getOptional(LOWER_BOUND).isPresent()
                        || table.getOptional(UPPER_BOUND).isPresent()) {
                    if (!sql.matches("(?is)^\\s*select\\s+.+\\s+from\\s+.+")
                            || sql.matches("(?is).*\\bselect\\b.*\\bselect\\b.*")
                            || sql.split("(?i)\\bfrom\\b", 2)[0].contains("(")
                            || sql.contains("--")
                            || sql.contains("/*")
                            || sql.contains("*/")
                            || sql.matches("(?s).*[\"'`;].*")
                            || sql.matches(
                                    "(?is).*\\b(group\\s+by|order\\s+by|limit|offset|slimit|soffset|fill|into)\\b.*")) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：时间分区只支持简单的 SELECT（可带 WHERE 与 ALIGN BY）；带引号的表达式或其他 SQL 子句请使用不分区的查询",
                                i);
                    }
                    if (!table.getOptional(NUM_PARTITIONS).isPresent()
                            || !table.getOptional(LOWER_BOUND).isPresent()
                            || !table.getOptional(UPPER_BOUND).isPresent()
                            || table.get(NUM_PARTITIONS) <= 0
                            || table.get(LOWER_BOUND) >= table.get(UPPER_BOUND)
                            || table.get(UPPER_BOUND) == Long.MAX_VALUE
                            || table.get(UPPER_BOUND) - table.get(LOWER_BOUND) < 0
                            || table.get(UPPER_BOUND) - table.get(LOWER_BOUND) == Long.MAX_VALUE) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：请提供正数的 num_partitions，以及满足 lower_bound < upper_bound 的有效时间范围",
                                i);
                    }
                }
            }
            return true;
        }
    }
}
