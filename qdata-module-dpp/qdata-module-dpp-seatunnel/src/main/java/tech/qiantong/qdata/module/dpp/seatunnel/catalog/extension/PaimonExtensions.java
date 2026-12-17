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

import org.apache.seatunnel.shade.org.apache.commons.lang3.StringUtils;

import org.apache.seatunnel.api.common.SeaTunnelAPIErrorCode;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.common.exception.SeaTunnelRuntimeException;

import java.util.Map;

/**
 * Paimon 连接器（connector-paimon）扩展条件的移植实现。
 */
final class PaimonExtensions {

    private PaimonExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.paimon.sink.PaimonTableOptionsConditionExtension",
                TableOptionsConditionExtension::new);
    }

    /**
     * 对应官方 {@code PaimonTableOptionsConditionExtension}（委托 {@code PaimonTableOptionsValidator}），
     * 挂在 {@code table_options} 上：键不能为空白、值不能为 null。官方先抛出
     * SeaTunnelRuntimeException 再以其完整信息（含错误码前缀）转为 OptionValidationException，这里保持相同信息。
     */
    static final class TableOptionsConditionExtension extends PortedExtension {

        TableOptionsConditionExtension() {
            super("must use non-blank keys and non-null values; applied only to SaveMode auto-create"
                            + " schema options (not merged into runtime paimon.table.write-props; see Paimon"
                            + " connector docs)",
                    "键不能为空白、值不能为 null；只用于 SaveMode 自动建表的 schema 参数"
                            + "（不会合并到运行期的 paimon.table.write-props，详见 Paimon 连接器文档）");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            Map<String, String> tableOptions = (Map<String, String>) value;
            if (tableOptions == null || tableOptions.isEmpty()) {
                return true;
            }
            try {
                validate(tableOptions);
                return true;
            } catch (SeaTunnelRuntimeException e) {
                throw new OptionValidationException(e.getMessage());
            }
        }

        /**
         * 对应官方 {@code PaimonTableOptionsValidator.validate(ReadonlyConfig, Map)}。
         */
        private static void validate(Map<String, String> tableOptions) {
            for (Map.Entry<String, String> entry : tableOptions.entrySet()) {
                if (StringUtils.isBlank(entry.getKey())) {
                    throw new SeaTunnelRuntimeException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            "Paimon sink 的 table_options 中存在空白的属性名");
                }
                if (entry.getValue() == null) {
                    throw new SeaTunnelRuntimeException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            String.format(
                                    "Paimon sink 的 table_options 属性 '%s' 的值为 null",
                                    entry.getKey()));
                }
            }
        }
    }
}
