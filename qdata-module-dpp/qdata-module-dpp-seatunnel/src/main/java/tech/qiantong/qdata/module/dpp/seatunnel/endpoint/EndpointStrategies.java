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

import java.util.Arrays;
import java.util.List;

/**
 * 按插件选择配置生成策略：专用策略优先，其余插件使用通用策略。
 */
public final class EndpointStrategies {

    private static final List<EndpointStrategy> STRATEGIES =
            Arrays.asList(new JdbcEndpointStrategy(), new CdcEndpointStrategy(), new GenericEndpointStrategy());

    private EndpointStrategies() {
    }

    /**
     * 返回处理该插件的策略。
     */
    public static EndpointStrategy of(PluginDefinition plugin, PluginType pluginType) {
        for (EndpointStrategy strategy : STRATEGIES) {
            if (strategy.supports(plugin, pluginType)) {
                return strategy;
            }
        }
        throw new IllegalStateException("没有适用于 " + plugin + " 的端点处理策略");
    }
}
