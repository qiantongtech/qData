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

/**
 * 官方扩展条件移植实现的公共基类。
 *
 * <p>官方说明文本（{@link #officialDescription()}）与官方 {@link ConditionExtension#description()}
 * 逐字一致，用于与规则目录中记录的说明做一致性核对；{@link #description()} 返回中文说明，
 * 它会出现在官方 ConfigValidator 的错误信息中（{@code key + " " + description}）。
 *
 * <p>运行时条件所在参数的取值类型与官方不同（插件枚举为 String、插件对象为 Map），
 * 因此统一以 {@code Object} 接收；需要官方类型语义时由各实现从 ReadonlyConfig 重新读取。
 */
abstract class PortedExtension implements ConditionExtension<Object> {

    private final String officialDescription;

    private final String description;

    PortedExtension(String officialDescription, String description) {
        this.officialDescription = officialDescription;
        this.description = description;
    }

    /**
     * 官方实现的说明文本，与规则目录中记录的一致。
     */
    final String officialDescription() {
        return officialDescription;
    }

    @Override
    public final String description() {
        return description;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + description + ")";
    }
}
