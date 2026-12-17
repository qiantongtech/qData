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

import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;

import java.util.List;
import java.util.Map;

/**
 * Cassandra 连接器（connector-cassandra）扩展条件的移植实现。
 */
final class CassandraExtensions {

    /**
     * 官方 {@code CassandraSourceOptions.CQL} 的键。
     */
    private static final String CQL_KEY = "cql";

    private CassandraExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.cassandra.source.CassandraSourceFactory$TableConfigsValidator",
                TableConfigsValidator::new);
    }

    /**
     * 对应官方 {@code CassandraSourceFactory$TableConfigsValidator}，挂在 {@code tables_configs} 上：
     * 每个条目必须带非空白的 cql 字符串。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each 'tables_configs' entry must contain a non-blank 'cql'",
                    "tables_configs 的每一项都必须包含非空白的 cql");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (entries == null || entries.isEmpty()) {
                return true;
            }
            for (int i = 0; i < entries.size(); i++) {
                Map<String, Object> tableConfig = entries.get(i);
                Object cql = tableConfig == null ? null : tableConfig.get(CQL_KEY);
                if (!(cql instanceof String) || ((String) cql).trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：cql 不能为空白", i);
                }
            }
            return true;
        }
    }
}
