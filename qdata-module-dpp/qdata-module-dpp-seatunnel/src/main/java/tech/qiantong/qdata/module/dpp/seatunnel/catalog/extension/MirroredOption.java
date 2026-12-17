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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;

import java.util.Optional;

/**
 * 以“镜像类型”重建的官方参数。
 *
 * <p>官方参数的值类型若是插件专有的枚举或对象（运行时类路径中不存在），移植实现使用一个
 * 常量名、顺序、toString() 以及 Jackson 注解都与官方一致的镜像类型重建该参数，再交给官方
 * {@code ReadonlyConfig} 转换。这样大小写匹配、Jackson 按常量名或序号回退解析、未知字段处理
 * 等转换行为与官方完全相同。唯一差别是转换失败时官方异常信息中的类型名，这里替换回官方类名，
 * 使异常类型与信息逐字一致。
 */
final class MirroredOption<T> {

    private final Option<T> option;
    private final String mirrorTypeName;
    private final String officialTypeName;

    MirroredOption(Option<T> option, Class<?> mirrorType, String officialTypeName) {
        this.option = option;
        this.mirrorTypeName = mirrorType.getName();
        this.officialTypeName = officialTypeName;
    }

    Option<T> option() {
        return option;
    }

    String key() {
        return option.key();
    }

    /**
     * 等价于官方 {@code config.get(OFFICIAL_OPTION)}。
     */
    T get(ReadonlyConfig config) {
        try {
            return config.get(option);
        } catch (IllegalArgumentException e) {
            throw translate(e);
        }
    }

    /**
     * 等价于官方 {@code config.getOptional(OFFICIAL_OPTION)}。
     */
    Optional<T> getOptional(ReadonlyConfig config) {
        try {
            return config.getOptional(option);
        } catch (IllegalArgumentException e) {
            throw translate(e);
        }
    }

    private IllegalArgumentException translate(IllegalArgumentException e) {
        String message = e.getMessage();
        if (message == null || !message.contains(mirrorTypeName)) {
            return e;
        }
        return new IllegalArgumentException(
                message.replace(mirrorTypeName, officialTypeName), e.getCause());
    }
}
