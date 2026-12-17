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
 * 数据源处理场景，区分单表、多表和分表。
 */
public enum SceneMode {
    /**
     * 单表处理场景。
     */
    SINGLE_TABLE,

    /**
     * 多表或整库处理场景。
     */
    MULTIPLE_TABLE,

    /**
     * 分表处理场景。
     */
    SPLIT_TABLE;
}
