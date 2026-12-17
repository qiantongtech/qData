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

import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.ReadonlyConfig;
import org.apache.seatunnel.api.configuration.util.OptionValidationException;

import java.util.Base64;

/**
 * EdgeSocket 连接器（connector-edge-socket）扩展条件的移植实现。
 */
final class EdgeSocketExtensions {

    private static final String SOURCE_FACTORY =
            "org.apache.seatunnel.connectors.seatunnel.edgesocket.source.EdgeSocketSourceFactory";

    /**
     * 官方 {@code EdgeSocketSourceOptions.PACKET_MODE}（单选，默认 RAW）。
     */
    private static final MirroredOption<PacketMode> PACKET_MODE =
            new MirroredOption<>(
                    Options.key("packet_mode")
                            .enumType(PacketMode.class)
                            .defaultValue(PacketMode.RAW)
                            .withDescription("packet_mode"),
                    PacketMode.class,
                    "org.apache.seatunnel.connectors.seatunnel.edgesocket.serialize.EdgeSocketPacketMode");

    private EdgeSocketExtensions() {
    }

    static void register(OfficialConditionExtensions.Registrar registrar) {
        registrar.add(SOURCE_FACTORY + "$EndpointValidator", EndpointValidator::new);
        registrar.add(SOURCE_FACTORY + "$SecretKeyValidator", SecretKeyValidator::new);
    }

    /**
     * 官方枚举 {@code EdgeSocketPacketMode} 的镜像：常量名、顺序一致，toString() 即常量名。
     */
    enum PacketMode {
        RAW,
        PACKET
    }

    /**
     * 对应官方 {@code EdgeSocketSourceFactory$EndpointValidator}，挂在 {@code endpoint} 上：
     * 空白或 host:port 格式，端口须能解析为 int。
     */
    static final class EndpointValidator extends PortedExtension {

        EndpointValidator() {
            super("must be blank or in host:port format", "必须为空或符合 host:port 格式");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            String endpoint = (String) value;
            if (endpoint == null || endpoint.trim().isEmpty()) {
                return true;
            }
            int separatorIndex = endpoint.lastIndexOf(':');
            if (separatorIndex <= 0 || separatorIndex >= endpoint.length() - 1) {
                throw new OptionValidationException(
                        "endpoint 不合法：%s，应为 host:port 格式", endpoint);
            }
            String endpointPort = endpoint.substring(separatorIndex + 1);
            try {
                Integer.parseInt(endpointPort);
            } catch (NumberFormatException parseException) {
                throw new OptionValidationException(
                        String.format("endpoint 中的端口不合法：%s", endpoint),
                        parseException);
            }
            return true;
        }
    }

    /**
     * 对应官方 {@code EdgeSocketSourceFactory$SecretKeyValidator}，挂在 {@code secret_key} 上：
     * packet_mode 为 PACKET 时，密钥须为 Base64 且解码后恰好 32 字节；packet_mode 无法解析时视为通过。
     */
    static final class SecretKeyValidator extends PortedExtension {

        SecretKeyValidator() {
            super("must decode to exactly 32 bytes when packet_mode is PACKET",
                    "packet_mode 为 PACKET 时，Base64 解码后必须恰好为 32 字节");
        }

        @Override
        public boolean evaluate(ReadonlyConfig config, Object value) {
            String secretKey = (String) value;
            if (secretKey == null) {
                return true;
            }
            PacketMode packetMode;
            try {
                packetMode = PACKET_MODE.get(config);
            } catch (IllegalArgumentException exception) {
                return true;
            }
            if (packetMode != PacketMode.PACKET) {
                return true;
            }
            byte[] secretKeyBytes;
            try {
                secretKeyBytes = Base64.getDecoder().decode(secretKey);
            } catch (IllegalArgumentException exception) {
                throw new OptionValidationException("secret_key 不合法：不是 Base64 编码");
            }
            if (secretKeyBytes.length != 32) {
                throw new OptionValidationException(
                        "secret_key 不合法：AES-256 要求恰好 32 字节，"
                                + "但 Base64 解码后为 %d 字节",
                        secretKeyBytes.length);
            }
            return true;
        }
    }
}
