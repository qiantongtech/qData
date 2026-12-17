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

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.AnalyticExpression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.JsonAggregateFunction;
import net.sf.jsqlparser.expression.MySQLGroupConcat;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.ParenthesedSelect;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** 基于语法树检查 Sql／Calcite 的逐行处理能力及输入数据集引用。 */
final class DagSqlValidator {
    /** 需要跨行状态的常见聚合函数，包括嵌套在其他表达式中的调用。 */
    private static final Set<String> AGGREGATES = new HashSet<>(Arrays.asList(
            "COUNT", "SUM", "AVG", "MIN", "MAX", "ARRAY_AGG", "STRING_AGG", "LISTAGG", "GROUP_CONCAT",
            "STDDEV", "STDDEV_POP", "STDDEV_SAMP", "VARIANCE", "VAR_POP", "VAR_SAMP", "EVERY", "BOOL_AND", "BOOL_OR"));

    private DagSqlValidator() {
    }

    /**
     * 检查全局 SQL 与 table_transform 中的逐表覆盖配置。
     *
     * <p>FROM 表名规则按 3.0.0 引擎实现：Sql（ZetaSQLEngine）表名与输入表名不一致时只记录警告，
     * 因此不限制；Calcite 以第一个 plugin_input 注册表，FROM 必须为该数据集别名。
     *
     * @param upstream 第一个上游的输出别名，即渲染后 plugin_input 的第一个值
     */
    @SuppressWarnings("unchecked")
    static void check(String plugin, Map<String, Object> config, String upstream) {
        if (!"Sql".equals(plugin) && !"Calcite".equals(plugin)) {
            return;
        }
        boolean calcite = "Calcite".equals(plugin);
        String key = calcite ? "sql" : "query";
        checkQuery(config.get(key), calcite ? upstream : null);
        Object overrides = config.get("table_transform");
        if (overrides instanceof List) {
            for (Object override : (List<?>) overrides) {
                if (override instanceof Map) {
                    // 逐表配置与全局配置共用同一个 plugin_input，Calcite 注册的表名相同。
                    checkQuery(((Map<String, Object>) override).get(key), calcite ? upstream : null);
                }
            }
        }
    }

    /**
     * 检查单条逐行 SELECT 的语法、子句、函数及 FROM 引用。
     *
     * @param query query／sql 参数值；缺失必填项交由插件参数规则校验
     * @param registered 引擎注册的表名；为 null 时不限制 FROM 表名
     */
    private static void checkQuery(Object query, String registered) {
        if (query == null) {
            return; // 缺失必填参数由官方规则检查。
        }
        Statement statement;
        try {
            statement = CCJSqlParserUtil.parse(query.toString());
        } catch (JSQLParserException e) {
            throw new IllegalArgumentException("DAG SQL 语法无法解析");
        }
        if (!(statement instanceof PlainSelect)) {
            unsupported();
        }
        PlainSelect select = (PlainSelect) statement;
        if (select.getJoins() != null && !select.getJoins().isEmpty()
                || select.getGroupBy() != null || select.getHaving() != null || select.getDistinct() != null
                || select.getQualify() != null || select.getTop() != null || select.getLimit() != null
                || select.getOffset() != null || select.getFetch() != null
                || select.getOrderByElements() != null && !select.getOrderByElements().isEmpty()
                || select.getWithItemsList() != null && !select.getWithItemsList().isEmpty()
                || select.getIntoTables() != null && !select.getIntoTables().isEmpty()) {
            unsupported();
        }
        if (select.getFromItem() != null) {
            if (!(select.getFromItem() instanceof Table)) {
                unsupported();
            }
            String table = ((Table) select.getFromItem()).getFullyQualifiedName();
            if (registered != null && !registered.equals(table)) {
                throw new IllegalArgumentException("Calcite 的 FROM 表必须为第一个上游数据集 " + registered);
            }
        }
        // 仅检查 SELECT 子句不足以发现嵌套聚合、窗口函数或 WHERE 中的子查询。
        ExpressionVisitorAdapter visitor = new ExpressionVisitorAdapter() {
            @Override
            public void visit(Function function) {
                if (function.getName() != null && AGGREGATES.contains(function.getName().toUpperCase(Locale.ROOT))) {
                    unsupported();
                }
                super.visit(function);
            }

            @Override
            public void visit(AnalyticExpression expression) {
                unsupported();
            }

            @Override
            public void visit(ParenthesedSelect expression) {
                unsupported();
            }

            @Override
            public void visit(Select expression) {
                unsupported();
            }

            @Override
            public void visit(MySQLGroupConcat expression) {
                unsupported();
            }

            @Override
            public void visit(JsonAggregateFunction expression) {
                unsupported();
            }
        };
        select.getSelectItems().forEach(item -> item.getExpression().accept(visitor));
        if (select.getWhere() != null) {
            select.getWhere().accept(visitor);
        }
    }

    private static void unsupported() {
        throw new IllegalArgumentException("DAG 的 Sql/Calcite 仅支持逐行 SELECT、表达式和 WHERE，不支持 JOIN、聚合、窗口、子查询或全局排序/分页");
    }
}
