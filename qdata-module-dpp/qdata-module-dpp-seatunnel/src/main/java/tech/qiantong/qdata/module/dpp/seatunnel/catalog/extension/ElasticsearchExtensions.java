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

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 连接器（connector-elasticsearch）扩展条件的移植实现。
 */
final class ElasticsearchExtensions {

    /**
     * 官方 {@code ElasticsearchBaseOptions.INDEX}。
     */
    private static final Option<String> INDEX =
            Options.key("index").stringType().noDefaultValue().withDescription("index");

    /**
     * 官方 {@code ElasticsearchSourceOptions.INDEX_LIST}。
     */
    private static final Option<List<Map<String, Object>>> INDEX_LIST =
            Options.key("index_list")
                    .type(new TypeReference<List<Map<String, Object>>>() {
                    })
                    .noDefaultValue()
                    .withDescription("index_list for multiTable sync");

    private ElasticsearchExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.elasticsearch.config.ElasticsearchValidators$ApiKeyEncodedFormatValidator",
                ApiKeyEncodedFormatValidator::new);
        registrar.add(
                "org.apache.seatunnel.connectors.seatunnel.elasticsearch.source.ElasticsearchSourceFactory$RequireIndexValidator",
                RequireIndexValidator::new);
    }

    /**
     * 对应官方 {@code ElasticsearchValidators$ApiKeyEncodedFormatValidator}，挂在
     * {@code auth.api_key_encoded} 上：非空白时须为 Base64 编码且解码后包含冒号（id:key）。
     *
     * <p>官方在 Base64 解码失败时额外输出一条 warn 日志，校验结果相同，这里不输出日志。
     */
    static final class ApiKeyEncodedFormatValidator extends PortedExtension {

        ApiKeyEncodedFormatValidator() {
            super("'auth.api_key_encoded' must be a Base64-encoded 'id:key' string",
                    "auth.api_key_encoded 必须是 'id:key' 经 Base64 编码后的字符串");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            String text = (String) value;
            if (text == null || text.trim().isEmpty()) {
                return true;
            }
            try {
                byte[] decoded = Base64.getDecoder().decode(text);
                return new String(decoded, StandardCharsets.UTF_8).contains(":");
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
    }

    /**
     * 对应官方 {@code ElasticsearchSourceFactory$RequireIndexValidator}，挂在必填的 {@code hosts} 上：
     * index 与 index_list 至少配置一个。
     */
    static final class RequireIndexValidator extends PortedExtension {

        RequireIndexValidator() {
            super("at least one of 'index' or 'index_list' must be provided",
                    "index 与 index_list 至少要配置一个");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            return config.getOptional(INDEX).isPresent()
                    || config.getOptional(INDEX_LIST).isPresent();
        }
    }
}
