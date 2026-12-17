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
import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;
import org.apache.seatunnel.api.sink.SaveModePlaceHolder;
import org.apache.seatunnel.common.exception.SeaTunnelRuntimeException;

import java.util.Map;

/**
 * StarRocks 连接器（connector-starrocks）扩展条件的移植实现。
 */
final class StarRocksExtensions {

    /**
     * 官方 {@code StarRocksSinkOptions.SAVE_MODE_CREATE_TEMPLATE}，默认模板逐字一致。
     */
    private static final Option<String> SAVE_MODE_CREATE_TEMPLATE =
            Options.key("save_mode_create_template")
                    .stringType()
                    .defaultValue(
                            "CREATE TABLE IF NOT EXISTS `"
                                    + SaveModePlaceHolder.DATABASE.getPlaceHolder()
                                    + "`.`"
                                    + SaveModePlaceHolder.TABLE.getPlaceHolder()
                                    + "` (\n"
                                    + SaveModePlaceHolder.ROWTYPE_PRIMARY_KEY.getPlaceHolder()
                                    + ",\n"
                                    + SaveModePlaceHolder.ROWTYPE_FIELDS.getPlaceHolder()
                                    + "\n"
                                    + ") ENGINE=OLAP\n"
                                    + " PRIMARY KEY ("
                                    + SaveModePlaceHolder.ROWTYPE_PRIMARY_KEY.getPlaceHolder()
                                    + ")\n"
                                    + "COMMENT '"
                                    + SaveModePlaceHolder.COMMENT.getPlaceHolder()
                                    + "'\n"
                                    + "DISTRIBUTED BY HASH ("
                                    + SaveModePlaceHolder.ROWTYPE_PRIMARY_KEY.getPlaceHolder()
                                    + ")"
                                    + "PROPERTIES (\n"
                                    + "    \"replication_num\" = \"1\" \n"
                                    + ")")
                    .withDescription("Create table statement template, used to create StarRocks table");

    private StarRocksExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.starrocks.sink.StarRocksTableOptionsConditionExtension",
                TableOptionsConditionExtension::new);
    }

    /**
     * 对应官方 {@code StarRocksTableOptionsConditionExtension}（委托 {@code StarRocksTableOptionsValidator}
     * 与 {@code StarRocksSaveModeUtil.validateTableOptions}），挂在 {@code table_options} 上：不能与自定义
     * save_mode_create_template 同时使用，键不能为空白、值不能为 null。
     */
    static final class TableOptionsConditionExtension extends PortedExtension {

        TableOptionsConditionExtension() {
            super("must be compatible with the default save_mode_create_template (see StarRocks"
                            + " connector docs)",
                    "必须与默认的 save_mode_create_template 兼容（详见 StarRocks 连接器文档）");
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean evaluate(ReadonlyConfig config, Object value) {
            Map<String, String> tableOptions = (Map<String, String>) value;
            if (tableOptions == null || tableOptions.isEmpty()) {
                return true;
            }
            try {
                validateTableOptions(config, tableOptions);
                return true;
            } catch (SeaTunnelRuntimeException e) {
                throw new OptionValidationException(e.getMessage());
            }
        }

        /**
         * 对应官方 {@code StarRocksSaveModeUtil.validateTableOptions}。
         */
        private static void validateTableOptions(ReadonlyConfig config, Map<String, String> tableOptions) {
            if (isCustomCreateTemplate(config)) {
                throw new SeaTunnelRuntimeException(
                        SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                        "StarRocks sink 的 table_options 不能与自定义的 save_mode_create_template 同时使用");
            }
            for (Map.Entry<String, String> entry : tableOptions.entrySet()) {
                if (StringUtils.isBlank(entry.getKey())) {
                    throw new SeaTunnelRuntimeException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            "StarRocks sink 的 table_options 中存在空白的属性名");
                }
                if (entry.getValue() == null) {
                    throw new SeaTunnelRuntimeException(
                            SeaTunnelAPIErrorCode.CONFIG_VALIDATION_FAILED,
                            String.format(
                                    "StarRocks sink 的 table_options 属性 '%s' 的值为 null",
                                    entry.getKey()));
                }
            }
        }

        private static boolean isCustomCreateTemplate(ReadonlyConfig config) {
            return config.getOptional(SAVE_MODE_CREATE_TEMPLATE)
                    .map(template -> !template.equals(SAVE_MODE_CREATE_TEMPLATE.defaultValue()))
                    .orElse(false);
        }
    }
}
