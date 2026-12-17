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

package tech.qiantong.qdata.module.dpp.seatunnel.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一生成器使用的任务模型：一个输入、转换或输出节点。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobTask {

    /**
     * 请求内部唯一的任务标识，用于生成表引用。
     */
    private String pluginId;

    /**
     * 插件方向：source、transform 或 sink。
     */
    private String type;

    /**
     * 官方插件名（Source、Sink 或 Transform 的工厂标识）。
     */
    private String connectorType;

    /**
     * 连接参数，使用官方参数键；转换任务为空。
     */
    @Builder.Default
    private Map<String, Object> connection = new LinkedHashMap<>();

    /**
     * 插件参数，使用官方参数键，保留 JSON 原始类型。
     */
    @Builder.Default
    private Map<String, Object> config = new LinkedHashMap<>();

    /**
     * 选库选表信息。
     */
    private DataSourceOption dataSourceOption;

    /**
     * 字段选择条件。
     */
    private SelectTableFields selectTableFields;
}
