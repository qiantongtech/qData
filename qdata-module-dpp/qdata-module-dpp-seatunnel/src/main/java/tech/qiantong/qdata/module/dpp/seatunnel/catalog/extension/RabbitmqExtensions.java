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

import java.util.List;
import java.util.Map;

/**
 * RabbitMQ 连接器（connector-rabbitmq）扩展条件的移植实现。
 */
final class RabbitmqExtensions {

    /**
     * 官方 {@code RabbitmqBaseOptions.QUEUE_NAME}。
     */
    private static final Option<String> QUEUE_NAME =
            Options.key("queue_name").stringType().noDefaultValue()
                    .withDescription("the queue to write the message to");

    /**
     * 官方 {@code RabbitmqBaseOptions.FORMAT}（默认 JSON）。
     */
    private static final MirroredOption<MessageFormat> FORMAT =
            new MirroredOption<>(
                    Options.key("format")
                            .enumType(MessageFormat.class)
                            .defaultValue(MessageFormat.JSON)
                            .withDescription("Data format. The default format is json."),
                    MessageFormat.class,
                    "org.apache.seatunnel.connectors.seatunnel.rabbitmq.config.RabbitmqMessageFormat");

    /**
     * 官方 {@code RabbitmqBaseOptions.PROTOBUF_SCHEMA}。
     */
    private static final Option<String> PROTOBUF_SCHEMA =
            Options.key("protobuf_schema").stringType().noDefaultValue().withDescription("protobuf_schema");

    /**
     * 官方 {@code RabbitmqBaseOptions.PROTOBUF_MESSAGE_NAME}。
     */
    private static final Option<String> PROTOBUF_MESSAGE_NAME =
            Options.key("protobuf_message_name").stringType().noDefaultValue()
                    .withDescription("protobuf_message_name");

    private static final String TABLE_CONFIGS_KEY = ConnectorCommonOptions.TABLE_CONFIGS.key();
    private static final String QUEUE_NAME_KEY = QUEUE_NAME.key();
    private static final String SCHEMA_KEY = ConnectorCommonOptions.SCHEMA.key();
    private static final String FORMAT_KEY = FORMAT.key();
    private static final String PROTOBUF_SCHEMA_KEY = PROTOBUF_SCHEMA.key();
    private static final String PROTOBUF_MESSAGE_NAME_KEY = PROTOBUF_MESSAGE_NAME.key();

    private RabbitmqExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.rabbitmq.config.RabbitmqSingleTableValidator",
                SingleTableValidator::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.rabbitmq.config.RabbitmqTableConfigsValidator",
                TableConfigsValidator::new);
    }

    /**
     * 官方枚举 {@code RabbitmqMessageFormat} 的镜像。
     */
    enum MessageFormat {
        JSON,
        PROTOBUF
    }

    /**
     * 对应官方 {@code RabbitmqSingleTableValidator}，挂在 {@code queue_name} 上：单表模式必须配置 schema。
     */
    static final class SingleTableValidator extends PortedExtension {

        SingleTableValidator() {
            super("requires '" + SCHEMA_KEY + "' to be configured", "必须配置 " + SCHEMA_KEY);
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object queueName) {
            if (!config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
                throw new OptionValidationException(
                        "使用 %2$s 时必须配置 %1$s", SCHEMA_KEY, QUEUE_NAME_KEY);
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code RabbitmqTableConfigsValidator}，挂在 {@code tables_configs} 上：不允许根级 schema；
     * 每个条目须有非空白 queue_name 和 schema，PROTOBUF 格式还须配置 protobuf_schema 与 protobuf_message_name。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("requires each entry to declare a non-blank '"
                            + QUEUE_NAME_KEY
                            + "' and a '"
                            + SCHEMA_KEY
                            + "', and forbids a root-level '"
                            + SCHEMA_KEY
                            + "'",
                    "每一项都必须声明非空白的 " + QUEUE_NAME_KEY + " 和 " + SCHEMA_KEY
                            + "，且不能在根级别配置 " + SCHEMA_KEY);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (config.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
                throw new OptionValidationException(
                        "不能同时配置 %s 和根级别的 %s", TABLE_CONFIGS_KEY, SCHEMA_KEY);
            }
            for (int i = 0; i < entries.size(); i++) {
                ReadonlyConfig entry = ReadonlyConfig.fromMap(entries.get(i));
                String queueName = entry.getOptional(QUEUE_NAME).orElse(null);
                if (queueName == null || queueName.trim().isEmpty()) {
                    throw new OptionValidationException(
                            "%s[%d]：必须配置 %s 且不能为空白",
                            TABLE_CONFIGS_KEY, i, QUEUE_NAME_KEY);
                }

                if (!entry.getOptional(ConnectorCommonOptions.SCHEMA).isPresent()) {
                    throw new OptionValidationException(
                            "%s[%d]：必须配置 %s", TABLE_CONFIGS_KEY, i, SCHEMA_KEY);
                }

                if (FORMAT.get(entry) == MessageFormat.PROTOBUF) {
                    if (!entry.getOptional(PROTOBUF_SCHEMA).isPresent()) {
                        throw new OptionValidationException(
                                "%s[%d]：%4$s 为 PROTOBUF 时必须配置 %3$s",
                                TABLE_CONFIGS_KEY, i, PROTOBUF_SCHEMA_KEY, FORMAT_KEY);
                    }
                    if (!entry.getOptional(PROTOBUF_MESSAGE_NAME).isPresent()) {
                        throw new OptionValidationException(
                                "%s[%d]：%4$s 为 PROTOBUF 时必须配置 %3$s",
                                TABLE_CONFIGS_KEY, i, PROTOBUF_MESSAGE_NAME_KEY, FORMAT_KEY);
                    }
                }
            }
            return true;
        }
    }
}
