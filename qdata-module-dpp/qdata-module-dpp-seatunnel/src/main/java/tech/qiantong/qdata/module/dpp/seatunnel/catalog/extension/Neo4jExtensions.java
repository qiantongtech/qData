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

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Neo4j 连接器（connector-neo4j）扩展条件的移植实现。
 */
final class Neo4jExtensions {

    /**
     * 官方 {@code Neo4jBaseOptions.KEY_USERNAME}。
     */
    private static final Option<String> KEY_USERNAME =
            Options.key("username").stringType().noDefaultValue().withDescription("username of the Neo4j");

    /**
     * 官方 {@code Neo4jBaseOptions.KEY_PASSWORD}。
     */
    private static final Option<String> KEY_PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("password of the Neo4j");

    /**
     * 官方 {@code Neo4jBaseOptions.KEY_BEARER_TOKEN}。
     */
    private static final Option<String> KEY_BEARER_TOKEN =
            Options.key("bearer_token").stringType().noDefaultValue().withDescription("bearer_token");

    /**
     * 官方 {@code Neo4jBaseOptions.KEY_KERBEROS_TICKET}。
     */
    private static final Option<String> KEY_KERBEROS_TICKET =
            Options.key("kerberos_ticket").stringType().noDefaultValue().withDescription("kerberos_ticket");

    /**
     * 官方 {@code Neo4jBaseOptions.KEY_QUERY} 的键。
     */
    private static final String KEY_QUERY = "query";

    private Neo4jExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.neo4j.config.Neo4jAuthenticationConditions$AuthenticationMethodCondition",
                AuthenticationMethodCondition::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.neo4j.config.Neo4jAuthenticationConditions$UsernamePasswordCondition",
                UsernamePasswordCondition::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.neo4j.source.Neo4jSourceFactory$SingleTableConfigValidator",
                SingleTableConfigValidator::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.neo4j.source.Neo4jSourceFactory$TableConfigsValidator",
                TableConfigsValidator::new);
    }

    /**
     * 对应官方 {@code Neo4jAuthenticationConditions$AuthenticationMethodCondition}，挂在 {@code uri} 上：
     * username、bearer_token、kerberos_ticket 至少配置一个。
     */
    static final class AuthenticationMethodCondition extends PortedExtension {

        AuthenticationMethodCondition() {
            super("at least one of 'username', 'bearer_token', or 'kerberos_ticket' must be configured",
                    "username、bearer_token、kerberos_ticket 至少要配置一个");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object uri) {
            return config.getOptional(KEY_USERNAME).isPresent()
                    || config.getOptional(KEY_BEARER_TOKEN).isPresent()
                    || config.getOptional(KEY_KERBEROS_TICKET).isPresent();
        }
    }

    /**
     * 对应官方 {@code Neo4jAuthenticationConditions$UsernamePasswordCondition}，挂在 {@code username} 上：
     * 配置 username 时必须同时配置 password。
     */
    static final class UsernamePasswordCondition extends PortedExtension {

        UsernamePasswordCondition() {
            super("requires 'password' to be configured when 'username' is configured",
                    "配置 username 时必须同时配置 password");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object username) {
            return config.getOptional(KEY_PASSWORD).isPresent();
        }
    }

    /**
     * 对应官方 {@code Neo4jSourceFactory$SingleTableConfigValidator}，挂在 {@code query} 上：
     * 使用根级 query 时必须配置非空的 schema。
     */
    static final class SingleTableConfigValidator extends PortedExtension {

        SingleTableConfigValidator() {
            super("'schema' must be configured when using a root-level 'query'",
                    "在根级别使用 query 时必须配置 schema");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object query) {
            Map<String, Object> schema = config.getOptional(ConnectorCommonOptions.SCHEMA).orElse(null);
            if (schema == null || schema.isEmpty()) {
                throw new OptionValidationException(
                        "在根级别使用 query 时必须配置 schema");
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code Neo4jSourceFactory$TableConfigsValidator}，挂在 {@code tables_configs} 上：
     * 不允许根级 schema；每个条目须有非空白 query、非空 schema 和唯一的 schema.table。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each 'tables_configs' entry must contain a non-blank 'query' and a schema with a unique 'table'",
                    "tables_configs 的每一项都必须包含非空白的 query，以及 table 不重复的 schema");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
                throw new OptionValidationException(
                        "根级别的 schema 不能与 tables_configs 同时使用");
            }

            Set<String> tableIds = new HashSet<>();
            for (int i = 0; i < entries.size(); i++) {
                Map<String, Object> entry = entries.get(i);
                Object query = entry.get(KEY_QUERY);
                if (!(query instanceof String) || ((String) query).trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：必须配置 query 且不能为空白", i);
                }

                Object schemaValue = entry.get(ConnectorCommonOptions.SCHEMA.key());
                if (!(schemaValue instanceof Map) || ((Map<?, ?>) schemaValue).isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：必须配置 schema 且不能为空", i);
                }

                Object tableValue = ((Map<?, ?>) schemaValue).get(ConnectorCommonOptions.TABLE.key());
                if (!(tableValue instanceof String) || ((String) tableValue).trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：必须配置 schema.table 且不能为空白", i);
                }

                String tableId = ((String) tableValue).trim();
                if (!tableIds.add(tableId)) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：schema.table 的取值 '%s' 重复", i, tableId);
                }
            }
            return true;
        }
    }
}
