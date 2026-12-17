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
package tech.qiantong.qdata.common.database.dialect;

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * openGauss 数据库方言。
 *
 * @author chentangwen
 */
public class OpenGaussDialect extends PostgreDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 与 openGauss 的 key_column_usage 一样展开主键数组，保留联合主键的声明顺序。
        return "SELECT k.relname AS TABLENAME, a.attname AS COLNAME " +
                "FROM (SELECT t.oid, t.relname, information_schema._pg_expandarray(c.conkey) AS key_column " +
                "FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid " +
                "JOIN pg_namespace n ON n.oid = t.relnamespace " +
                "WHERE c.contype = 'p' AND n.nspname = COALESCE(NULLIF(:sid, ''), 'public') " +
                "AND t.relname IN (:tableNames)) k " +
                "JOIN pg_attribute a ON a.attrelid = k.oid AND a.attnum = (k.key_column).x " +
                "ORDER BY k.relname, (k.key_column).n";
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty property, String tableName, List<String> selectedColumns,
                                       List<String> columns) {
        if (selectedColumns.isEmpty() || !columns.containsAll(selectedColumns)) {
            throw new IllegalArgumentException("匹配列不能为空，且必须包含在写入列中");
        }

        List<String> sourceColumns = new ArrayList<>(columns.size());
        List<String> insertColumns = new ArrayList<>(columns.size());
        List<String> insertValues = new ArrayList<>(columns.size());
        List<String> updates = new ArrayList<>();
        // 每个写入列只绑定一次，保持与调用方传入的字段顺序一致。
        for (String column : columns) {
            String quotedColumn = quoteIdentifier(column);
            sourceColumns.add("? AS " + quotedColumn);
            insertColumns.add(quotedColumn);
            insertValues.add("s." + quotedColumn);
            if (!selectedColumns.contains(column)) {
                updates.add(quotedColumn + " = s." + quotedColumn);
            }
        }

        List<String> conditions = new ArrayList<>(selectedColumns.size());
        for (String column : selectedColumns) {
            String quotedColumn = quoteIdentifier(column);
            conditions.add("t." + quotedColumn + " = s." + quotedColumn);
        }

        StringBuilder sql = new StringBuilder("MERGE INTO ").append(getTableName(property, tableName))
                .append(" t USING (SELECT ").append(String.join(",", sourceColumns))
                .append(") s ON (").append(String.join(" AND ", conditions)).append(")");
        if (!updates.isEmpty()) {
            sql.append(" WHEN MATCHED THEN UPDATE SET ").append(String.join(",", updates));
        }
        return sql.append(" WHEN NOT MATCHED THEN INSERT (").append(String.join(",", insertColumns))
                .append(") VALUES (").append(String.join(",", insertValues)).append(")").toString();
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "org.opengauss.Driver";
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        String jdbcUrl = StringUtils.defaultIfBlank(property.getJdbcUrl(), super.trainToJdbcUrl(property));
        jdbcUrl = appendParameter(jdbcUrl, "connectTimeout", property.getConnectTimeout());
        return appendParameter(jdbcUrl, "socketTimeout", property.getSocketTimeout());
    }

    private String appendParameter(String url, String name, Integer value) {
        if (value == null || url.matches(".*[?&]" + name + ".*")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + name + "=" + value;
    }
}
