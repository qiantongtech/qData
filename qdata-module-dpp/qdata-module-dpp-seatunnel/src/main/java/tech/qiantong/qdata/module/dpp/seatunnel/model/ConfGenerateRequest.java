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

import lombok.Data;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.BusinessMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 统一生成请求：三个业务功能的表单经适配后都转换为该请求，由同一个生成器处理。
 */
@Data
public class ConfGenerateRequest {

    /**
     * 业务模式：数据集成（离线、实时）或数据复制（整库同步）。
     */
    private BusinessMode businessMode;

    /**
     * 已归一化的执行模式，生成为官方 env["job.mode"]。
     */
    private ExecutionMode executionMode;

    /**
     * 处理场景：单表、多表或分表。
     */
    private SceneMode sceneMode;

    /**
     * 环境参数，使用官方 env 配置键；job.mode 只能由 executionMode 生成。
     */
    private Map<String, Object> env = new LinkedHashMap<>();

    /**
     * 按处理顺序保存的输入、转换和输出任务。
     */
    private List<JobTask> tasks = new ArrayList<>();

    /**
     * 任务之间的上下游引用，由表单适配器自动建立。
     */
    private List<JobLine> lines = new ArrayList<>();

    /**
     * 平台占位符的取值。
     */
    private Map<String, String> placeholderValues = new LinkedHashMap<>();

    /**
     * 连接参数加密类型（官方 env shade.identifier），默认值表示不加密。
     */
    private String encryptionType = "none";

    /**
     * 需要交由加密函数处理的连接参数键集合。
     */
    private Set<String> keysToEncrypt = new LinkedHashSet<>();
}
