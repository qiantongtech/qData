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

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Redis 连接器（connector-redis）扩展条件的移植实现。
 */
final class RedisExtensions {

    private static final String CONFIG_PACKAGE = "org.apache.seatunnel.connectors.seatunnel.redis.config.";

    /**
     * 官方 {@code RedisBaseOptions.MIN_PORT}。
     */
    private static final int MIN_PORT = 1;

    /**
     * 官方 {@code RedisBaseOptions.MAX_PORT}。
     */
    private static final int MAX_PORT = 65535;

    /**
     * 官方 {@code RedisBaseOptions.KEY_PATTERN}。
     */
    private static final Option<String> KEY_PATTERN =
            Options.key("keys").stringType().noDefaultValue().withDescription("keys pattern");

    /**
     * 官方 {@code RedisBaseOptions.DATA_TYPE}（无默认值）。
     */
    private static final MirroredOption<DataType> DATA_TYPE =
            new MirroredOption<>(
                    Options.key("data_type")
                            .enumType(DataType.class)
                            .noDefaultValue()
                            .withDescription("redis data types, support string hash list set zset."),
                    DataType.class,
                    CONFIG_PACKAGE + "RedisDataType");

    private RedisExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(CONFIG_PACKAGE + "RedisNodesValidator", NodesValidator::new);
        registrar.add(CONFIG_PACKAGE + "RedisSingleTableDataTypeValidator", SingleTableDataTypeValidator::new);
        registrar.add(CONFIG_PACKAGE + "RedisTableConfigsValidator", TableConfigsValidator::new);
    }

    /**
     * 官方枚举 {@code RedisDataType} 的镜像（常量名与顺序一致，官方常量带有读写实现的类体，不影响取值转换）。
     */
    enum DataType {
        KEY,
        STRING,
        HASH,
        LIST,
        SET,
        ZSET
    }

    /**
     * 对应官方 {@code RedisNodesValidator}，挂在 {@code nodes} 上：每个节点为 host:port，端口在 [1, 65535]。
     */
    static final class NodesValidator extends PortedExtension {

        private static final Pattern NODE_PATTERN = Pattern.compile("^[^:]+:\\d+$");

        NodesValidator() {
            super("each node must be in 'host:port' format with port in ["
                            + MIN_PORT
                            + ", "
                            + MAX_PORT
                            + "]",
                    "每个节点都必须是 host:port 格式，端口范围为 [" + MIN_PORT + ", " + MAX_PORT + "]");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<String> nodes = (List<String>) value;
            for (int i = 0; i < nodes.size(); i++) {
                String node = nodes.get(i);
                if (node == null || !NODE_PATTERN.matcher(node).matches()) {
                    throw new OptionValidationException(
                            "nodes[%d]：必须是 host:port 格式，实际为：%s", i, node);
                }
                int colon = node.indexOf(':');
                String host = node.substring(0, colon);
                if (host.trim().isEmpty()) {
                    throw new OptionValidationException(
                            "nodes[%d]：host:port 中的 host 不能为空白，实际为：%s", i, node);
                }
                String portStr = node.substring(colon + 1);
                int port;
                try {
                    port = Integer.parseInt(portStr);
                } catch (NumberFormatException e) {
                    throw new OptionValidationException(
                            "nodes[%d]：端口 '%s' 超出范围 [%d, %d]",
                            i, portStr, MIN_PORT, MAX_PORT);
                }
                if (port < MIN_PORT || port > MAX_PORT) {
                    throw new OptionValidationException(
                            "nodes[%d]：端口 %d 超出范围 [%d, %d]",
                            i, port, MIN_PORT, MAX_PORT);
                }
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code RedisSingleTableDataTypeValidator}，挂在 {@code keys} 上：配置 keys 时必须配置 data_type。
     */
    static final class SingleTableDataTypeValidator extends PortedExtension {

        SingleTableDataTypeValidator() {
            super("'data_type' must be configured when 'keys' is set", "配置 keys 时必须同时配置 data_type");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object keys) {
            return DATA_TYPE.getOptional(config).isPresent();
        }
    }

    /**
     * 对应官方 {@code RedisTableConfigsValidator}，挂在 {@code tables_configs} 上：
     * 每个条目须有非空白 keys 和 data_type。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each 'tables_configs' entry must declare a non-blank 'keys' and a 'data_type'",
                    "tables_configs 的每一项都必须声明非空白的 keys 和 data_type");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            for (int i = 0; i < entries.size(); i++) {
                ReadonlyConfig entry = ReadonlyConfig.fromMap(entries.get(i));
                String keys = entry.getOptional(KEY_PATTERN).orElse(null);
                if (keys == null || keys.trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：必须配置 keys 且不能为空白", i);
                }
                if (!DATA_TYPE.getOptional(entry).isPresent()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：必须配置 data_type", i);
                }
            }
            return true;
        }
    }
}
