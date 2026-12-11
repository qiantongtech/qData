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

package tech.qiantong.qdata.quality.dal.dataobject.quality;

import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql.Parameters;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ColumnExpression {

    private String columnName;

    /**
     * IS_NULL
     * NOT_NULL
     * "=", "<", ">", "<=", ">=", "<>"
     */
    private String operator;

    private Object value;

    private static final Set<String> OP = Sets.newHashSet("=", "<", ">", "<=", ">=", "<>");

    public String toExpression() {
        return toExpression(null);
    }

    /** Generates a single precondition and registers its parameters when executing the query. */
    private String toExpression(Parameters parameters) {
        if ("IS_NULL".equals(operator)) {
            return String.format("%s IS NULL", columnName);
        }
        if ("NOT_NULL".equals(operator)) {
            return String.format("%s IS NOT NULL", columnName);
        }
        if (OP.contains(operator)) {
            String literal = Parameters.literal(parameters, String.valueOf(value));
            return String.format("%s%s%s", columnName, operator, literal);
        }
        throw new IllegalArgumentException("operator is not supported: " + operator);
    }

    public String toExpressionNeg() {
        if ("IS_NULL".equals(operator)) {
            return String.format("%s IS NOT NULL", columnName);
        }
        if ("NOT_NULL".equals(operator)) {
            return String.format("%s IS NULL", columnName);
        }
        if (OP.contains(operator)) {
            return String.format("(%s is null or not %s%s'%s')", columnName, columnName, operator, value);
        }
        throw new IllegalArgumentException("operator is not supported: " + operator);
    }

    public static String toExpressions(List<ColumnExpression> expressions) {
        return expressions.stream().map(ColumnExpression::toExpression).collect(Collectors.joining(" AND "));
    }

    /** Combines the preconditions with AND and shares the current rule's parameter set. */
    public static String toExpressions(List<ColumnExpression> expressions, Parameters parameters) {
        return expressions.stream().map(expression -> expression.toExpression(parameters))
                .collect(Collectors.joining(" AND "));
    }

    public static String toExpressionsNeg(List<ColumnExpression> expressions) {
        return expressions.stream().map(ColumnExpression::toExpressionNeg).collect(Collectors.joining(" or "));
    }

    public ColumnExpression(String columnName, String operator) {
        this.columnName = columnName;
        this.operator = operator;
    }

}
