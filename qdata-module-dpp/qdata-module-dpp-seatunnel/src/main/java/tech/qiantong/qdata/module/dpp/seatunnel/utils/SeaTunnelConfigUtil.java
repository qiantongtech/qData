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

package tech.qiantong.qdata.module.dpp.seatunnel.utils;

/**
 * 按照原始模板拼接环境、输入、转换和输出四段配置。
 */
public class SeaTunnelConfigUtil {

    /**
     * 按环境、输入、转换、输出顺序组织的原始配置模板。
     */
    private static final String CONFIG_TEMPLATE =
            "env {\n"
                    + "env_placeholder"
                    + "}\n"
                    + "source {\n"
                    + "source_placeholder"
                    + "}\n"
                    + "transform {\n"
                    + "transform_placeholder"
                    + "}\n"
                    + "sink {\n"
                    + "sink_placeholder"
                    + "}\n";

    /**
     * 将四段已生成的内容写入原始配置模板。
     */
    public static String generateConfig(
            String env, String sources, String transforms, String sinks) {
        return CONFIG_TEMPLATE
                .replace("env_placeholder", env)
                .replace("source_placeholder", sources)
                .replace("transform_placeholder", transforms)
                .replace("sink_placeholder", sinks);
    }
}
