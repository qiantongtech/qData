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

import org.apache.seatunnel.shade.com.fasterxml.jackson.core.type.TypeReference;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;

import java.util.List;
import java.util.Map;

/**
 * RocketMQ 连接器（connector-rocketmq）扩展条件的移植实现。
 */
final class RocketMqExtensions {

    /**
     * 官方 {@code RocketMqSourceOptions.TOPICS}。
     */
    private static final Option<String> TOPICS =
            Options.key("topics").stringType().noDefaultValue().withDescription("RocketMq topic name.");

    /**
     * 官方 {@code RocketMqSourceOptions.START_MODE}（objectType(StartMode)，默认 CONSUME_FROM_GROUP_OFFSETS）。
     */
    private static final MirroredOption<StartMode> START_MODE =
            new MirroredOption<>(
                    Options.key("start.mode")
                            .objectType(StartMode.class)
                            .defaultValue(StartMode.CONSUME_FROM_GROUP_OFFSETS)
                            .withDescription("start.mode"),
                    StartMode.class,
                    "org.apache.seatunnel.connectors.seatunnel.rocketmq.common.StartMode");

    /**
     * 官方 {@code RocketMqSourceOptions.START_MODE_TIMESTAMP}。
     */
    private static final Option<Long> START_MODE_TIMESTAMP =
            Options.key("start.mode.timestamp").longType().noDefaultValue()
                    .withDescription("The time required for consumption mode to be timestamp.");

    /**
     * 官方 {@code RocketMqSourceOptions.START_MODE_OFFSETS}。
     */
    private static final Option<Map<String, Long>> START_MODE_OFFSETS =
            Options.key("start.mode.offsets")
                    .type(new TypeReference<Map<String, Long>>() {
                    })
                    .noDefaultValue()
                    .withDescription("The offset required for consumption mode to be specific offsets.");

    private RocketMqExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.rocketmq.source.RocketMqSourceFactory$TableConfigsValidator",
                TableConfigsValidator::new);
    }

    /**
     * 官方枚举 {@code org.apache.seatunnel.connectors.seatunnel.rocketmq.common.StartMode} 的镜像。
     */
    enum StartMode {
        CONSUME_FROM_LAST_OFFSET,
        CONSUME_FROM_FIRST_OFFSET,
        CONSUME_FROM_GROUP_OFFSETS,
        CONSUME_FROM_TIMESTAMP,
        CONSUME_FROM_SPECIFIC_OFFSETS
    }

    /**
     * 对应官方 {@code RocketMqSourceFactory$TableConfigsValidator}，挂在 {@code tables_configs} 与
     * {@code table_list} 上：每个条目须有 topics，按起始模式检查时间戳或位点。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each tables_configs entry must have valid topics, "
                            + "start.mode.timestamp (>= 0) when CONSUME_FROM_TIMESTAMP, "
                            + "and non-empty start.mode.offsets when CONSUME_FROM_SPECIFIC_OFFSETS",
                    "tables_configs 的每一项都必须有合法的 topics；CONSUME_FROM_TIMESTAMP 时 start.mode.timestamp >= 0，"
                            + "CONSUME_FROM_SPECIFIC_OFFSETS 时 start.mode.offsets 不能为空");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (entries == null || entries.isEmpty()) {
                return true;
            }
            for (int i = 0; i < entries.size(); i++) {
                ReadonlyConfig tableConfig = ReadonlyConfig.fromMap(entries.get(i));
                String topics = tableConfig.get(TOPICS);
                if (topics == null || topics.trim().isEmpty()) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：topics 不能为空", i);
                }
                StartMode startMode = START_MODE.getOptional(tableConfig).orElse(null);
                if (startMode == StartMode.CONSUME_FROM_TIMESTAMP) {
                    Long ts = tableConfig.getOptional(START_MODE_TIMESTAMP).orElse(null);
                    if (ts == null) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start.mode=CONSUME_FROM_TIMESTAMP 时必须配置 start.mode.timestamp",
                                i);
                    }
                    if (ts < 0) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start.mode.timestamp 必须 >= 0，实际为：%d",
                                i, ts);
                    }
                } else if (startMode == StartMode.CONSUME_FROM_SPECIFIC_OFFSETS) {
                    Map<String, Long> offsets = tableConfig.getOptional(START_MODE_OFFSETS).orElse(null);
                    if (offsets == null || offsets.isEmpty()) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start.mode=CONSUME_FROM_SPECIFIC_OFFSETS 时 start.mode.offsets 不能为空",
                                i);
                    }
                }
            }
            return true;
        }
    }
}
