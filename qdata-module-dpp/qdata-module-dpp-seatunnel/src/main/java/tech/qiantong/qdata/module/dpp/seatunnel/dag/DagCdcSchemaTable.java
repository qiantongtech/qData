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

package tech.qiantong.qdata.module.dpp.seatunnel.dag;

import org.apache.seatunnel.common.constants.PluginType;
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginDefinition;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 为使用显式 schema 的 CDC 来源补齐表标识。
 *
 * <p>CDC 变更行的表标识来自变更事件（如 shop.orders），而 schema 未写 table 时，
 * 官方按数据集别名生成 CatalogTable（如 null.Tablecdc）。3.0.0 的转换与 Sink 按表标识路由，
 * 两者不一致时行会被静默丢弃。只选择一张表时补齐 schema.table；选择多张表时要求使用 tables_configs。
 */
final class DagCdcSchemaTable {
    /** 按出现顺序查找已选表：MongoDB-CDC 为 collection，其余 CDC 为 table-names。 */
    private static final List<String> TABLE_KEYS = Arrays.asList("collection", "table-names");

    private DagCdcSchemaTable() {
    }

    /**
     * 在 schema 缺少 table 时写入唯一的已选表。
     *
     * @throws IllegalArgumentException 选择了多张表但只给出一个不带 table 的 schema
     */
    @SuppressWarnings("unchecked")
    static void apply(PluginDefinition plugin, PluginType type, Map<String, Object> body) {
        if (type != PluginType.SOURCE || !plugin.getName().toUpperCase(Locale.ROOT).endsWith("-CDC")
                || !(body.get("schema") instanceof Map)) {
            return;
        }
        Map<String, Object> schema = (Map<String, Object>) body.get("schema");
        if (schema.get("table") != null) {
            return;
        }
        List<?> tables = null;
        for (String key : TABLE_KEYS) {
            if (body.get(key) instanceof List) {
                tables = (List<?>) body.get(key);
                break;
            }
        }
        if (tables == null || tables.isEmpty()) {
            return;
        }
        if (tables.size() > 1) {
            throw new IllegalArgumentException(plugin.getName() + " 选择了多张表时，schema 需要写明 table，或改用 tables_configs 为每张表单独定义结构");
        }
        Map<String, Object> filled = new LinkedHashMap<>();
        filled.put("table", tables.get(0).toString());
        filled.putAll(schema);
        body.put("schema", filled);
    }
}
