/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.module.dpp.utils.ds;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskExecuteEngineEnum;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "ds.jar-engines")
public class DppJarEngineProperties {

    private Map<String, String> spark = new LinkedHashMap<>();
    private Map<String, String> flink = new LinkedHashMap<>();

    public String address(DppTaskExecuteEngineEnum engine, Object code, String defaultAddress) {
        if (code == null || code.toString().trim().isEmpty()) {
            return defaultAddress;
        }
        Map<String, String> addresses;
        switch (engine) {
            case SPARK:
                addresses = spark;
                break;
            case FLINK:
                addresses = flink;
                break;
            default:
                throw new ServiceException("att.resource.unsupportedJarEngine", "The JAR task does not support this compute engine: {0}", engine.getValue());
        }
        String selected = addresses.get(code.toString().trim());
        if (selected == null || selected.trim().isEmpty()) {
            throw new ServiceException("att.resource.engineNotConfigured", "The selected compute engine is not configured: {0}", code);
        }
        return selected;
    }
}
