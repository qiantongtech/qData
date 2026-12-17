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
 * 配置生成异常，保留原始错误类型及消息格式。
 */
public class SeatunnelException extends RuntimeException {
    /**
     * 本次异常对应的原始错误类型。
     */
    private SeatunnelErrorEnum errorEnum;

    /**
     * 使用原始错误类型和可选格式参数构造异常消息。
     */
    public SeatunnelException(SeatunnelErrorEnum e) {
        super(e.getMsg());
        this.errorEnum = e;
    }

    /**
     * 使用原始错误类型和可选格式参数构造异常消息。
     */
    public SeatunnelException(SeatunnelErrorEnum e, Object... msg) {
        super(String.format(e.getTemplate(), msg));
        this.errorEnum = e;
    }

    /**
     * 使用指定错误类型及可选消息参数创建异常。
     */
    public static SeatunnelException newInstance(SeatunnelErrorEnum e, Object... msg) {
        return new SeatunnelException(e, msg);
    }

    /**
     * 使用指定错误类型及可选消息参数创建异常。
     */
    public static SeatunnelException newInstance(SeatunnelErrorEnum e) {
        return new SeatunnelException(e);
    }

    /**
     * 返回异常对应的原始错误类型。
     */
    public SeatunnelErrorEnum getErrorEnum() {
        return errorEnum;
    }
}
