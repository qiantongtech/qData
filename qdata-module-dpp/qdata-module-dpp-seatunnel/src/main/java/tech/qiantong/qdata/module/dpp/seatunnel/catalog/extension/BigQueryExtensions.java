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

import org.apache.seatunnel.api.configuration.ReadonlyConfig;

/**
 * BigQuery 连接器（connector-bigquery）扩展条件的移植实现。
 */
final class BigQueryExtensions {

    /**
     * 官方 {@code BigQuerySinkBatchWriter.BATCH}。
     */
    private static final String BATCH = "batch";

    /**
     * 官方 {@code BigQuerySinkStreamWriter.STREAMING}。
     */
    private static final String STREAMING = "streaming";

    private BigQueryExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.bigquery.sink.BigQuerySinkFactory$1",
                WriteModeValidator::new);
    }

    /**
     * 对应官方 {@code BigQuerySinkFactory$1}（{@code WRITE_MODE_VALIDATOR} 匿名类），
     * 挂在 {@code write_mode} 上：取值只能是 batch 或 streaming（区分大小写）。
     */
    static final class WriteModeValidator extends PortedExtension {

        WriteModeValidator() {
            super("must be either 'batch' or 'streaming'", "取值只能是 'batch' 或 'streaming'");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            return BATCH.equals(value) || STREAMING.equals(value);
        }
    }
}
