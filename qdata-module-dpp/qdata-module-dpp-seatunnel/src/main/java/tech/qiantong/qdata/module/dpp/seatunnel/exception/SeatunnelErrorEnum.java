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

package tech.qiantong.qdata.module.dpp.seatunnel.exception;

/**
 * 配置生成过程中使用的原始错误码及消息模板。
 */
public enum SeatunnelErrorEnum {
    /**
     * 连接器配置错误。
     */
    ERROR_CONFIG(99994, "插件配置错误，请检查", "%s"),
    /**
     * 配置状态或参数不合法。
     */
    ILLEGAL_STATE(99998, "状态不合法", "%s"),
    /**
     * 不支持的插件方向。
     */
    UNSUPPORTED_CONNECTOR_TYPE(
            30000,
            "不支持的插件类型",
            "不支持的插件类型 [%s]，目前只支持 source/sink/transform"),
    /**
     * 配置占位符没有可用的替换值。
     */
    JOB_NO_VALUE_FOUND_FOR_PLACEHOLDER(
            40006, "占位符没有可用的值", "占位符没有可用的值：[%s]");

    /**
     * 原始错误码。
     */
    private final int code;
    /**
     * 原始错误说明。
     */
    private final String msg;
    /**
     * 异常消息格式化模板。
     */
    private final String template;

    /**
     * 保存原始错误码、说明及格式化模板。
     */
    SeatunnelErrorEnum(int code, String msg, String template) {
        this.code = code;
        this.msg = msg;
        this.template = template;
    }

    /**
     * 返回原始错误码。
     */
    public int getCode() {
        return code;
    }

    /**
     * 返回原始错误说明。
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 返回格式化异常消息所使用的模板。
     */
    public String getTemplate() {
        return template;
    }
}
