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
 * Kafka 连接器（connector-kafka）扩展条件的移植实现，对应官方 {@code KafkaSourceFactory} 的五个私有内部类。
 */
final class KafkaExtensions {

    private static final String SOURCE_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.kafka.source.KafkaSourceFactory";

    /**
     * 官方 {@code KafkaSourceOptions.START_MODE}（objectType(StartMode)，默认 GROUP_OFFSETS）。
     */
    private static final MirroredOption<StartMode> START_MODE =
            new MirroredOption<>(
                    Options.key("start_mode")
                            .objectType(StartMode.class)
                            .defaultValue(StartMode.GROUP_OFFSETS)
                            .withDescription("start_mode"),
                    StartMode.class,
                    "org.apache.seatunnel.connectors.seatunnel.kafka.config.StartMode");

    /**
     * 官方 {@code KafkaSourceOptions.START_MODE_TIMESTAMP}。
     */
    private static final Option<Long> START_MODE_TIMESTAMP =
            Options.key("start_mode.timestamp").longType().noDefaultValue()
                    .withDescription("The time required for consumption mode to be timestamp.");

    /**
     * 官方 {@code KafkaSourceOptions.START_MODE_OFFSETS}。
     */
    private static final Option<Map<String, Long>> START_MODE_OFFSETS =
            Options.key("start_mode.offsets")
                    .type(new TypeReference<Map<String, Long>>() {
                    })
                    .noDefaultValue()
                    .withDescription("The offset required for consumption mode to be specific_offsets.");

    /**
     * 官方 {@code KafkaSourceOptions.START_MODE_END_TIMESTAMP}。
     */
    private static final Option<Long> START_MODE_END_TIMESTAMP =
            Options.key("start_mode.end_timestamp").longType().noDefaultValue()
                    .withDescription("start_mode.end_timestamp");

    /**
     * 官方 {@code KafkaSourceOptions.KEY_PARTITION_DISCOVERY_INTERVAL_MILLIS}。
     */
    private static final Option<Long> KEY_PARTITION_DISCOVERY_INTERVAL_MILLIS =
            Options.key("partition-discovery.interval-millis").longType().defaultValue(-1L)
                    .withDescription("The interval for dynamically discovering topics and partitions.");

    private KafkaExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(SOURCE_FACTORY + "$KafkaPartitionDiscoveryValidator", PartitionDiscoveryValidator::new);
        registrar.add(SOURCE_FACTORY + "$KafkaStartModeValidator", StartModeValidator::new);
        registrar.add(SOURCE_FACTORY + "$KafkaStartModeTimestampValidator", StartModeTimestampValidator::new);
        registrar.add(SOURCE_FACTORY + "$KafkaStartModeOffsetsValidator", StartModeOffsetsValidator::new);
        registrar.add(SOURCE_FACTORY + "$KafkaTableConfigsValidator", TableConfigsValidator::new);
    }

    /**
     * 官方枚举 {@code org.apache.seatunnel.connectors.seatunnel.kafka.config.StartMode} 的镜像：
     * 常量名、顺序一致，toString() 为小写模式名。
     */
    enum StartMode {
        EARLIEST("earliest"),
        GROUP_OFFSETS("group_offsets"),
        LATEST("latest"),
        TIMESTAMP("timestamp"),
        SPECIFIC_OFFSETS("specific_offsets");

        private final String mode;

        StartMode(String mode) {
            this.mode = mode;
        }

        @Override
        public String toString() {
            return mode;
        }
    }

    /**
     * 对应官方 {@code KafkaSourceFactory$KafkaPartitionDiscoveryValidator}，挂在
     * {@code ignore_no_leader_partition} 上：为 true 时分区发现间隔必须大于 0。
     */
    static final class PartitionDiscoveryValidator extends PortedExtension {

        PartitionDiscoveryValidator() {
            super("If [ignore_no_leader_partition] is true, "
                            + "then [partition-discovery.interval-millis] must not be null and greater than 0",
                    "[ignore_no_leader_partition] 为 true 时，[partition-discovery.interval-millis] 必须配置且大于 0");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            if (!(Boolean) value) {
                return true;
            }
            Long partitionDiscoveryIntervalMillis = config.get(KEY_PARTITION_DISCOVERY_INTERVAL_MILLIS);
            return partitionDiscoveryIntervalMillis != null && partitionDiscoveryIntervalMillis > 0;
        }
    }

    /**
     * 对应官方 {@code KafkaSourceFactory$KafkaStartModeValidator}，挂在 {@code start_mode} 上：
     * timestamp 模式须配置 start_mode.timestamp，specific_offsets 模式须配置非空 start_mode.offsets。
     *
     * <p>运行时 start_mode 为字符串，这里按官方枚举语义从配置重新读取（非法取值抛出与官方相同的异常）。
     */
    static final class StartModeValidator extends PortedExtension {

        StartModeValidator() {
            super("if [start_mode] is timestamp then [start_mode.timestamp] must be configured, "
                            + "if [start_mode] is specific_offsets then [start_mode.offsets] must be configured",
                    "[start_mode] 为 timestamp 时必须配置 [start_mode.timestamp]，"
                            + "[start_mode] 为 specific_offsets 时必须配置 [start_mode.offsets]");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object ignored) {
            StartMode value = START_MODE.get(config);
            if (StartMode.TIMESTAMP == value) {
                return config.getOptional(START_MODE_TIMESTAMP).isPresent();
            } else if (StartMode.SPECIFIC_OFFSETS == value) {
                Map<String, Long> startModeOffsets = config.get(START_MODE_OFFSETS);
                return startModeOffsets != null && !startModeOffsets.isEmpty();
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code KafkaSourceFactory$KafkaStartModeTimestampValidator}，挂在
     * {@code start_mode.timestamp} 上：仅在 start_mode=timestamp 时有效且须 >= 0。
     */
    static final class StartModeTimestampValidator extends PortedExtension {

        StartModeTimestampValidator() {
            super("[start_mode.timestamp] is only valid when [start_mode]=timestamp and must be >= 0",
                    "[start_mode.timestamp] 只在 [start_mode]=timestamp 时有效，且必须 >= 0");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            Long timestamp = (Long) value;
            StartMode startMode = START_MODE.getOptional(config).orElse(null);
            return startMode == StartMode.TIMESTAMP && timestamp != null && timestamp >= 0L;
        }
    }

    /**
     * 对应官方 {@code KafkaSourceFactory$KafkaStartModeOffsetsValidator}，挂在
     * {@code start_mode.offsets} 上：仅在 start_mode=specific_offsets 时有效且不能为空。
     */
    static final class StartModeOffsetsValidator extends PortedExtension {

        StartModeOffsetsValidator() {
            super("[start_mode.offsets] is only valid when [start_mode]=specific_offsets and must not be empty",
                    "[start_mode.offsets] 只在 [start_mode]=specific_offsets 时有效，且不能为空");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            Map<String, Long> offsets = (Map<String, Long>) value;
            StartMode startMode = START_MODE.getOptional(config).orElse(null);
            return startMode == StartMode.SPECIFIC_OFFSETS && offsets != null && !offsets.isEmpty();
        }
    }

    /**
     * 对应官方 {@code KafkaSourceFactory$KafkaTableConfigsValidator}，挂在 {@code tables_configs} 与
     * {@code table_list} 上：逐条检查各表的起始消费模式及其参数。
     */
    static final class TableConfigsValidator extends PortedExtension {

        TableConfigsValidator() {
            super("each tables_configs entry: start_mode.timestamp >= 0 when TIMESTAMP, "
                            + "non-empty start_mode.offsets when SPECIFIC_OFFSETS",
                    "tables_configs 的每一项：TIMESTAMP 时 start_mode.timestamp >= 0，"
                            + "SPECIFIC_OFFSETS 时 start_mode.offsets 不能为空");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
            if (entries == null || entries.isEmpty()) {
                return true;
            }
            for (int i = 0; i < entries.size(); i++) {
                ReadonlyConfig entryConfig = ReadonlyConfig.fromMap(entries.get(i));
                StartMode startMode = START_MODE.getOptional(entryConfig).orElse(null);
                if (startMode == StartMode.TIMESTAMP) {
                    Long ts = entryConfig.get(START_MODE_TIMESTAMP);
                    if (ts == null || ts < 0) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start_mode.timestamp 必须 >= 0，实际为：%d",
                                i, ts);
                    }
                    if (entries.get(i).containsKey(START_MODE_OFFSETS.key())) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start_mode.offsets 只在 start_mode=SPECIFIC_OFFSETS 时有效",
                                i);
                    }
                    Long endTs = entryConfig.get(START_MODE_END_TIMESTAMP);
                    if (endTs != null && endTs < 0) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start_mode.end_timestamp 必须 >= 0，实际为：%d",
                                i, endTs);
                    }
                } else if (startMode == StartMode.SPECIFIC_OFFSETS) {
                    Map<String, Long> offsets = entryConfig.get(START_MODE_OFFSETS);
                    if (offsets == null || offsets.isEmpty()) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start_mode=SPECIFIC_OFFSETS 时 start_mode.offsets 不能为空",
                                i);
                    }
                    if (entries.get(i).containsKey(START_MODE_TIMESTAMP.key())) {
                        throw new OptionValidationException(
                                "tables_configs[%d]：start_mode.timestamp 只在 start_mode=TIMESTAMP 时有效",
                                i);
                    }
                } else if (entries.get(i).containsKey(START_MODE_TIMESTAMP.key())
                        || entries.get(i).containsKey(START_MODE_OFFSETS.key())) {
                    throw new OptionValidationException(
                            "tables_configs[%d]：start_mode.timestamp 和 start_mode.offsets 需要配合相应的 start_mode",
                            i);
                }
            }
            return true;
        }
    }
}
