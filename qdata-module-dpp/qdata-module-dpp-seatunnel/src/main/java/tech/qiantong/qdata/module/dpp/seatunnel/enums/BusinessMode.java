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

package tech.qiantong.qdata.module.dpp.seatunnel.enums;

/**
 * 配置生成的业务模式，区分数据集成与数据复制。
 */
public enum BusinessMode {
    /**
     * 数据复制模式，用于整库同步。
     */
    DATA_REPLICA,

    /**
     * 数据集成模式，用于离线或实时集成。
     */
    DATA_INTEGRATION;
}
