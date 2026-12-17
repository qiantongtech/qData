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

package tech.qiantong.qdata.common.database.core;

import tech.qiantong.qdata.common.database.exception.DataQueryException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WarehouseTableKey {
    // Consume quoted text and comments as whole tokens before looking at table-level clauses.
    private static final Pattern TOKEN = Pattern.compile(
            "`(?:``|[^`])*`|'(?:''|\\\\.|[^'\\\\])*'|\"(?:\"\"|\\\\.|[^\"\\\\])*\""
                    + "|/\\*.*?\\*/|--[^\\r\\n]*|#[^\\r\\n]*|[A-Za-z_][A-Za-z_0-9]*|[()]",
            Pattern.DOTALL);
    private static final Pattern KEY_CLAUSE = Pattern.compile(
            "(PRIMARY|UNIQUE|DUPLICATE|AGGREGATE)\\s+KEY\\s*\\(", Pattern.CASE_INSENSITIVE);
    private static final Pattern KEY_FIELD = Pattern.compile("\\s*(`(?:``|[^`])+`|[\\p{L}\\p{N}_$]+)\\s*([,)])");
    private static final Pattern DUPLICATE_WITHOUT_KEYS = Pattern.compile(
            "\"enable_duplicate_without_keys_by_default\"\\s*=\\s*\"true\"\\s*(?=[,)])",
            Pattern.CASE_INSENSITIVE);

    private final String tableModel;
    private final List<String> keyFields;

    private WarehouseTableKey(String tableModel, List<String> keyFields) {
        this.tableModel = tableModel;
        this.keyFields = Collections.unmodifiableList(keyFields);
    }

    public String getTableModel() {
        return tableModel;
    }

    public List<String> getKeyFields() {
        return keyFields;
    }

    public static WarehouseTableKey fromCreateTable(String ddl) {
        if (ddl != null) {
            Matcher tokens = TOKEN.matcher(ddl);
            int depth = 0;
            boolean columnsEnded = false;
            boolean tableProperties = false;
            while (tokens.find()) {
                String token = tokens.group();
                if ("(".equals(token)) {
                    depth++;
                } else if (")".equals(token)) {
                    columnsEnded |= --depth == 0;
                    if (depth == 0) {
                        tableProperties = false;
                    }
                } else if (columnsEnded && depth == 0) {
                    Matcher clause = KEY_CLAUSE.matcher(ddl).region(tokens.start(), ddl.length());
                    if (clause.lookingAt()) {
                        return parseFields(ddl, clause.end(), clause.group(1).toUpperCase(Locale.ROOT) + " KEY");
                    }
                    tableProperties = "PROPERTIES".equalsIgnoreCase(token);
                } else if (tableProperties && depth == 1
                        && DUPLICATE_WITHOUT_KEYS.matcher(ddl).region(tokens.start(), ddl.length()).lookingAt()) {
                    return new WarehouseTableKey("DUPLICATE KEY", Collections.emptyList());
                }
            }
        }
        throw new DataQueryException("无法识别目标表模型，请确认目标对象为 Doris 或 StarRocks 的数据表");
    }

    private static WarehouseTableKey parseFields(String ddl, int start, String model) {
        List<String> keys = new ArrayList<>();
        if ("DUPLICATE KEY".equals(model) && ddl.substring(start).trim().startsWith(")")) {
            return new WarehouseTableKey(model, keys);
        }
        Matcher field = KEY_FIELD.matcher(ddl);
        while (field.region(start, ddl.length()).lookingAt()) {
            String name = field.group(1);
            keys.add(name.startsWith("`") ? name.substring(1, name.length() - 1).replace("``", "`") : name);
            if (")".equals(field.group(2))) {
                return new WarehouseTableKey(model, keys);
            }
            start = field.end();
        }
        throw new DataQueryException("无法识别目标表的键字段");
    }
}
