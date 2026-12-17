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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 官方 CDC Source 的库表参数生成，写法依据 v3.0.0 各 CDC 文档：
 * <ul>
 *   <li>MySQL-CDC、Vitess-CDC：table-names 为 {@code database.table}；</li>
 *   <li>Postgres-CDC、SqlServer-CDC、Oracle-CDC、DB2-CDC、Opengauss-CDC：table-names 为
 *       {@code database.schema.table}，表单中的表需写成 schema.table；</li>
 *   <li>MongoDB-CDC：database 与 collection（{@code database.collection}）列表；</li>
 *   <li>TiDB-CDC：database-name 与 table-name 各一个，官方不支持多表。</li>
 * </ul>
 * 未选择表时不生成正则，要求在 config 中填写官方 table-pattern，避免猜测匹配范围。
 */
public class CdcEndpointStrategy extends GenericEndpointStrategy {

    @Override
    public boolean supports(PluginDefinition plugin, PluginType pluginType) {
        return pluginType == PluginType.SOURCE && plugin.getName().toUpperCase(Locale.ROOT).endsWith("-CDC");
    }

    @Override
    public Map<String, Object> build(EndpointContext ctx) {
        PluginDefinition plugin = ctx.getPlugin();
        LinkedHashMap<String, Object> result = ctx.getConfig();
        PluginOptions.mergeConnection(plugin, result, ctx.getConnection());
        if (ctx.hasFieldSubset()) {
            throw new IllegalArgumentException(plugin + " 采集整行变更，不支持按字段选择；如需裁剪字段请增加转换步骤（如 Filter）");
        }
        List<String> databases = ctx.databases();
        List<String> tables = ctx.tables();
        if (databases.isEmpty() && tables.isEmpty()) {
            return result;
        }
        String name = plugin.getName().toUpperCase(Locale.ROOT);
        switch (name) {
            case "TIDB-CDC":
                if (databases.size() != 1 || tables.size() != 1) {
                    throw new IllegalArgumentException("TiDB-CDC 官方只支持一个 database-name 和一个 table-name");
                }
                PluginOptions.putGenerated(plugin, result, "database-name", databases.get(0));
                PluginOptions.putGenerated(plugin, result, "table-name", tables.get(0));
                return result;
            case "MONGODB-CDC":
                requireTables(plugin, result, tables, "collection");
                PluginOptions.putGenerated(plugin, result, "database", new ArrayList<>(databases));
                PluginOptions.putGenerated(plugin, result, "collection", qualify(databases, tables, false, plugin));
                return result;
            default:
                if (!PluginOptions.declares(plugin, "table-names")) {
                    throw new IllegalArgumentException(plugin + " 没有官方 table-names 参数，请在 config 中填写该插件的库表参数");
                }
                requireTables(plugin, result, tables, "table-pattern");
                boolean withSchema = !name.equals("MYSQL-CDC") && !name.equals("VITESS-CDC");
                if (PluginOptions.declares(plugin, "database-names") && !databases.isEmpty()) {
                    PluginOptions.putGenerated(plugin, result, "database-names", new ArrayList<>(databases));
                }
                PluginOptions.putGenerated(plugin, result, "table-names", qualify(databases, tables, withSchema, plugin));
                return result;
        }
    }

    private void requireTables(PluginDefinition plugin, Map<String, Object> result, List<String> tables,
                               String patternKey) {
        if (tables.isEmpty()) {
            if (result.containsKey(patternKey)) {
                return;
            }
            throw new IllegalArgumentException(plugin + " 需要列出要采集的表，或在 config 中填写官方 " + patternKey);
        }
        if (result.containsKey(patternKey)) {
            throw new IllegalArgumentException(plugin + " 已填写 " + patternKey + "，不能同时通过 dataSourceOption 选择表");
        }
    }

    /**
     * 组合完整表名：已带库名前缀的表原样保留。
     */
    private List<String> qualify(List<String> databases, List<String> tables, boolean withSchema,
                                 PluginDefinition plugin) {
        if (databases.size() > 1 && tables.stream().anyMatch(t -> t.split("\\.").length < (withSchema ? 3 : 2))) {
            throw new IllegalArgumentException(plugin + " 选择多个数据库时，表名需要带库名前缀");
        }
        String database = databases.isEmpty() ? null : databases.get(0);
        List<String> result = new ArrayList<>();
        for (String table : tables) {
            int parts = table.split("\\.").length;
            int expected = withSchema ? 3 : 2;
            if (parts == expected) {
                result.add(table);
            } else if (parts == expected - 1 && database != null) {
                result.add(database + "." + table);
            } else {
                throw new IllegalArgumentException(plugin + " 的表名格式应为 "
                        + (withSchema ? "schema.table 或 database.schema.table" : "table 或 database.table")
                        + "，实际为：" + table);
            }
        }
        return result;
    }
}
