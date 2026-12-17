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

package tech.qiantong.qdata.module.dm.utils.metric;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitorAdapter;
import com.alibaba.druid.sql.parser.ParserException;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** 使用 Druid 解析 SQL 条件；业务规则仅检查条件类型及来源字段，不执行 SQL。 */
public final class SqlConditionValidator {
    private SqlConditionValidator() {
    }

    public static void validate(String condition, Set<String> fields) {
        if (condition == null || condition.trim().isEmpty()) {
            throw new IllegalArgumentException("请输入计算逻辑");
        }
        SQLExpr expression;
        try {
            expression = SQLUtils.toSQLExpr(condition, DbType.mysql);
        } catch (ParserException e) {
            throw new IllegalArgumentException("计算逻辑 SQL 语法不正确：" + e.getMessage(), e);
        }
        requireBoolean(expression);
        Set<String> names = fields.stream().map(name -> name.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        expression.accept(new MySqlASTVisitorAdapter() {
            @Override
            public boolean visit(SQLIdentifierExpr field) {
                String name = SQLUtils.normalize(field.getName());
                if (!names.contains(name.toLowerCase(Locale.ROOT))) {
                    throw new IllegalArgumentException("字段“" + name + "”不属于来源逻辑表");
                }
                return false;
            }

            @Override
            public boolean visit(SQLPropertyExpr field) {
                throw new IllegalArgumentException("请直接使用来源逻辑表字段名，不要添加表名或别名");
            }

            @Override
            public boolean visit(SQLSelect select) {
                throw new IllegalArgumentException("计算逻辑仅支持来源逻辑表的筛选条件，不支持子查询");
            }

            @Override
            public boolean visit(SQLInListExpr expr) {
                if (expr.getTargetList().isEmpty()) {
                    throw new IllegalArgumentException("IN 条件至少需要一个值");
                }
                return true;
            }

            @Override
            public boolean visit(SQLVariantRefExpr expr) {
                throw new IllegalArgumentException("计算逻辑不支持参数占位符或变量，请填写具体值");
            }

            @Override
            public boolean visit(SQLBinaryOpExpr expr) {
                if (expr.getOperator().isLogical()) {
                    requireBoolean(expr.getLeft());
                    requireBoolean(expr.getRight());
                }
                return true;
            }
        });
    }

    private static void requireBoolean(SQLExpr expression) {
        if (expression instanceof SQLBinaryOpExpr
                && ((SQLBinaryOpExpr) expression).getOperator().isLogical()) {
            SQLBinaryOpExpr logical = (SQLBinaryOpExpr) expression;
            requireBoolean(logical.getLeft());
            requireBoolean(logical.getRight());
            return;
        }
        if (expression instanceof SQLUnaryExpr
                && ((SQLUnaryExpr) expression).getOperator() == SQLUnaryOperator.Not) {
            requireBoolean(((SQLUnaryExpr) expression).getExpr());
            return;
        }
        SQLDataType type = expression.computeDataType();
        if (type == null || !"boolean".equalsIgnoreCase(type.getName())) {
            throw new IllegalArgumentException("请填写完整筛选条件，例如：字段名 = 值");
        }
    }
}
