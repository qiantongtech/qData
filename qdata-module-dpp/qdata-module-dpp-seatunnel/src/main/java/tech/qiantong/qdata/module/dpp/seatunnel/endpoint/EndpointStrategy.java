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

package tech.qiantong.qdata.module.dpp.seatunnel.endpoint;

import org.apache.seatunnel.common.constants.PluginType;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;

import java.util.Map;

/**
 * 输入、输出插件的配置生成策略：把连接参数、库表选择和表元数据转换为官方插件参数。
 */
public interface EndpointStrategy {

    /**
     * 是否处理该插件。
     */
    boolean supports(PluginDefinition plugin, PluginType pluginType);

    /**
     * 生成插件参数（不含 plugin_input/plugin_output）。
     */
    Map<String, Object> build(EndpointContext context);
}
