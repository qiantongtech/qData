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

import org.apache.seatunnel.api.configuration.util.ConditionExtension;

import tech.qiantong.qdata.module.dpp.seatunnel.catalog.OptionRuleCodec;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Apache SeaTunnel 3.0.0 官方扩展条件（{@code ConditionOperator.EXTENSION}）的移植登记表。
 *
 * <p>扩展条件是写在各连接器 jar 中的自定义代码，规则目录只能记录其类名和说明。本登记表按官方类的
 * 完整类名（内部类使用 {@code $} 分隔）登记逐一移植的实现，供 {@link OptionRuleCodec#decode} 还原
 * 规则时使用；还原后的条件仍由官方 ConfigValidator 执行。
 *
 * <p>未登记的类名直接报错，不以“恒为通过”代替；登记的实现所记录的官方说明文本必须与规则目录记录的一致，
 * 不一致说明规则目录与移植代码不是同一版本，同样报错。
 */
public final class OfficialConditionExtensions implements OptionRuleCodec.ExtensionRegistry {

    /**
     * 共享实例；每次 {@link #resolve} 都返回新的扩展实例。
     */
    public static final OfficialConditionExtensions INSTANCE = new OfficialConditionExtensions();

    private static final Map<String, Supplier<? extends PortedExtension>> PORTS = createPorts();

    @Override
    public ConditionExtension<?> resolve(String extensionClass, String description) {
        Supplier<? extends PortedExtension> supplier = PORTS.get(extensionClass);
        if (supplier == null) {
            throw new IllegalStateException(
                    "SeaTunnel 扩展条件没有对应的移植实现："
                            + extensionClass
                            + "（"
                            + description
                            + "）");
        }
        PortedExtension extension = supplier.get();
        if (description != null && !description.equals(extension.officialDescription())) {
            throw new IllegalStateException(
                    "SeaTunnel 扩展条件 "
                            + extensionClass
                            + " 的说明与规则目录不一致：规则目录为 ["
                            + description
                            + "]，移植实现为 ["
                            + extension.officialDescription()
                            + "]");
        }
        return extension;
    }

    /**
     * 已移植的官方扩展条件类名。
     */
    public static Set<String> supportedClasses() {
        return PORTS.keySet();
    }

    private static Map<String, Supplier<? extends PortedExtension>> createPorts() {
        Map<String, Supplier<? extends PortedExtension>> ports = new LinkedHashMap<>();
        Registrar registrar =
                (officialClass, factory) -> {
                    if (ports.put(officialClass, factory) != null) {
                        throw new IllegalStateException(
                                "SeaTunnel 扩展条件重复登记：" + officialClass);
                    }
                };
        BigQueryExtensions.register(registrar);
        CassandraExtensions.register(registrar);
        EdgeSocketExtensions.register(registrar);
        ElasticsearchExtensions.register(registrar);
        InfluxDbExtensions.register(registrar);
        IoTDbExtensions.register(registrar);
        JdbcExtensions.register(registrar);
        KafkaExtensions.register(registrar);
        Neo4jExtensions.register(registrar);
        PaimonExtensions.register(registrar);
        RabbitmqExtensions.register(registrar);
        RedisExtensions.register(registrar);
        RocketMqExtensions.register(registrar);
        StarRocksExtensions.register(registrar);
        TransformExtensions.register(registrar);
        return Collections.unmodifiableMap(ports);
    }

    /**
     * 各连接器移植类向登记表注册实现的入口。
     */
    @FunctionalInterface
    interface Registrar {
        /**
         * 登记一个官方扩展条件类的移植实现。
         *
         * @param officialClass 官方类完整类名，如 {@code ...KafkaSourceFactory$KafkaStartModeValidator}
         * @param factory 每次创建新实例的工厂
         */
        void add(String officialClass, Supplier<? extends PortedExtension> factory);
    }
}
