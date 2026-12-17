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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用策略：适用于没有专用策略的全部官方插件。
 *
 * <p>插件参数直接使用官方参数键；连接参数并入插件参数；库表选择只在插件声明了对应的通用参数时转换，
 * 否则明确报错，提示改用该插件的官方参数，不猜测插件专有的多表结构。
 */
public class GenericEndpointStrategy implements EndpointStrategy {

    @Override
    public boolean supports(PluginDefinition plugin, PluginType pluginType) {
        return true;
    }

    @Override
    public Map<String, Object> build(EndpointContext ctx) {
        PluginDefinition plugin = ctx.getPlugin();
        LinkedHashMap<String, Object> result = ctx.getConfig();
        PluginOptions.mergeConnection(plugin, result, ctx.getConnection());
        if (ctx.getSelectTableFields() != null) {
            throw new IllegalArgumentException(plugin + " 不支持按 selectTableFields 生成参数（仅 Jdbc 输入端用于生成查询）；"
                    + "请在 config 中填写该插件的官方参数，如 schema、read_columns");
        }
        applyTableSelection(ctx, result);
        return result;
    }

    /**
     * 库表选择：按插件声明的通用参数（database、table、table_path、table_name、collection、index、topic）转换。
     */
    protected void applyTableSelection(EndpointContext ctx, Map<String, Object> result) {
        List<String> databases = ctx.databases();
        List<String> tables = ctx.tables();
        if (databases.isEmpty() && tables.isEmpty()) {
            return;
        }
        PluginDefinition plugin = ctx.getPlugin();
        if (databases.size() > 1) {
            throw new IllegalArgumentException(plugin + " 每个任务只能选择一个数据库");
        }
        String database = databases.isEmpty() ? null : databases.get(0);
        if (ctx.isReplica() && ctx.getPluginType() == PluginType.SINK) {
            // 整库同步的输出端：库名固定，表名使用官方运行期占位符，由引擎按上游表替换。
            boolean applied = false;
            if (database != null && PluginOptions.declares(plugin, "database")) {
                PluginOptions.putGenerated(plugin, result, "database", database);
                applied = true;
            }
            if (!tables.isEmpty()) {
                throw new IllegalArgumentException(plugin + " 整库同步输出端不选择具体表，表名由 ${table_name} 等官方占位符决定；"
                        + "如需自定义请在 config 中填写");
            }
            if (PluginOptions.declares(plugin, "table") && !result.containsKey("table")) {
                result.put("table", "${table_name}");
                applied = true;
            }
            if (!applied) {
                throw unsupportedSelection(plugin);
            }
            return;
        }
        if (tables.size() > 1) {
            throw new IllegalArgumentException(plugin + " 没有可由平台生成的多表参数；请在 config 中使用该插件的官方多表参数"
                    + "（如 table_list、tables_configs），或改为单表");
        }
        if (tables.isEmpty()) {
            if (database != null && PluginOptions.declares(plugin, "database")) {
                PluginOptions.putGenerated(plugin, result, "database", database);
                return;
            }
            throw unsupportedSelection(plugin);
        }
        String table = tables.get(0);
        String qualified = database == null || table.contains(".") ? table : database + "." + table;
        if (PluginOptions.declares(plugin, "table_path")) {
            PluginOptions.putGenerated(plugin, result, "table_path", qualified);
        } else if (PluginOptions.declares(plugin, "table_name")) {
            PluginOptions.putGenerated(plugin, result, "table_name", qualified);
        } else if (PluginOptions.declares(plugin, "database") && PluginOptions.declares(plugin, "table")) {
            if (database == null) {
                throw new IllegalArgumentException(plugin + " 需要同时选择数据库和表");
            }
            PluginOptions.putGenerated(plugin, result, "database", database);
            PluginOptions.putGenerated(plugin, result, "table", table);
        } else if (PluginOptions.declares(plugin, "database") && PluginOptions.declares(plugin, "collection")) {
            PluginOptions.putGenerated(plugin, result, "database", database);
            PluginOptions.putGenerated(plugin, result, "collection", table);
        } else if (database == null && PluginOptions.declares(plugin, "index")) {
            PluginOptions.putGenerated(plugin, result, "index", table);
        } else if (database == null && PluginOptions.declares(plugin, "topic")) {
            PluginOptions.putGenerated(plugin, result, "topic", table);
        } else {
            throw unsupportedSelection(plugin);
        }
    }

    private IllegalArgumentException unsupportedSelection(PluginDefinition plugin) {
        return new IllegalArgumentException(plugin + " 没有可由 dataSourceOption 生成的通用库表参数，"
                + "请在 config 中直接填写该插件的官方库表参数");
    }
}
