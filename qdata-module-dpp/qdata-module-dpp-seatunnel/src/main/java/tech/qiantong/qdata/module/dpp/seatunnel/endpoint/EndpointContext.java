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

import lombok.Builder;
import lombok.Getter;
import org.apache.seatunnel.common.constants.PluginType;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.BusinessMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.model.DataSourceOption;
import tech.qiantong.qdata.module.dpp.seatunnel.model.SelectTableFields;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 生成单个输入或输出插件配置所需的上下文。
 */
@Getter
@Builder
public class EndpointContext {

    /**
     * 官方插件定义。
     */
    private final PluginDefinition plugin;

    /**
     * 插件方向。
     */
    private final PluginType pluginType;

    /**
     * 业务模式。
     */
    private final BusinessMode businessMode;

    /**
     * 执行模式。
     */
    private final ExecutionMode executionMode;

    /**
     * 处理场景。
     */
    private final SceneMode sceneMode;

    /**
     * 已校验的插件参数（可修改的副本）。
     */
    private final LinkedHashMap<String, Object> config;

    /**
     * 已校验的连接参数。
     */
    private final LinkedHashMap<String, Object> connection;

    /**
     * 选中的库表。
     */
    private final DataSourceOption dataSourceOption;

    /**
     * 字段选择。
     */
    private final SelectTableFields selectTableFields;



    /**
     * 选中的数据库列表，未选择时为空列表。
     */
    public List<String> databases() {
        return dataSourceOption == null || dataSourceOption.getDatabases() == null
                ? Collections.emptyList() : dataSourceOption.getDatabases();
    }

    /**
     * 选中的表列表，未选择时为空列表。
     */
    public List<String> tables() {
        return dataSourceOption == null || dataSourceOption.getTables() == null
                ? Collections.emptyList() : dataSourceOption.getTables();
    }

    /**
     * 是否选择了部分字段。
     */
    public boolean hasFieldSubset() {
        return selectTableFields != null && !selectTableFields.isAll()
                && selectTableFields.getTableFields() != null && !selectTableFields.getTableFields().isEmpty();
    }

    /**
     * 是否为整库同步（数据复制）。
     */
    public boolean isReplica() {
        return businessMode == BusinessMode.DATA_REPLICA;
    }
}
