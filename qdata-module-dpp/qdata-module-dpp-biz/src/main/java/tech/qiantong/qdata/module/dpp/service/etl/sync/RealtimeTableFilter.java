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

package tech.qiantong.qdata.module.dpp.service.etl.sync;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.*;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.*;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 只接受单行可计算的条件，预检和保存都按当前表的字段校验。 */
final class RealtimeTableFilter {

    private RealtimeTableFilter() {
    }

    static void validate(String table, String condition, List<DppRealtimeSyncPlanRespVO.Column> columns) {
        // 条件只在流式转换中求值，禁止在脚本生成后再次替换参数。
        if (condition.length() > 1000 || StringUtils.containsAny(condition, ";", "--", "/*", "${", "$[", "#{")) {
            throw invalid(table);
        }
        Set<String> fields = new HashSet<>();
        try {
            if (!predicate(CCJSqlParserUtil.parseCondExpression(condition, false), fields)) {
                throw invalid(table);
            }
        } catch (JSQLParserException | IllegalArgumentException e) {
            throw invalid(table);
        }
        columns.forEach(column -> fields.remove(column.getName()));
        if (!fields.isEmpty()) {
            throw new ServiceException("dpp.sync.filterColumn", "请检查来源表 {0} 的过滤字段名称及大小写", table);
        }
    }

    private static ServiceException invalid(String table) {
        return new ServiceException("dpp.sync.filter", "请检查来源表 {0} 的过滤条件，仅支持比较、IN、LIKE、IS NULL 及 AND、OR 组合", table);
    }

    private static boolean predicate(Expression expr, Set<String> fields) {
        if (expr instanceof Parenthesis) {
            return predicate(((Parenthesis) expr).getExpression(), fields);
        }
        if (expr instanceof IsNullExpression) {
            return column(((IsNullExpression) expr).getLeftExpression(), fields);
        }
        if (expr instanceof InExpression) {
            InExpression in = (InExpression) expr;
            if (!(in.getRightExpression() instanceof ExpressionList) || !column(in.getLeftExpression(), fields)) {
                return false;
            }
            ExpressionList<?> list = (ExpressionList<?>) in.getRightExpression();
            return !list.isEmpty() && list.stream().allMatch(RealtimeTableFilter::literal);
        }
        if (!(expr instanceof BinaryExpression)) {
            return false;
        }
        Expression left = ((BinaryExpression) expr).getLeftExpression();
        Expression right = ((BinaryExpression) expr).getRightExpression();
        if (expr instanceof AndExpression || expr instanceof OrExpression) {
            return predicate(left, fields) && predicate(right, fields);
        }
        if (!column(left, fields)) {
            return false;
        }
        if (expr instanceof LikeExpression) {
            LikeExpression like = (LikeExpression) expr;
            return like.getLikeKeyWord() == LikeExpression.KeyWord.LIKE && like.getEscape() == null && right instanceof StringValue;
        }
        return (expr instanceof EqualsTo || expr instanceof NotEqualsTo || expr instanceof GreaterThan
                || expr instanceof GreaterThanEquals || expr instanceof MinorThan || expr instanceof MinorThanEquals)
                && (literal(right) || column(right, fields));
    }

    private static boolean column(Expression expr, Set<String> fields) {
        if (!(expr instanceof Column) || ((Column) expr).getTable() != null) {
            return false;
        }
        fields.add(StringUtils.unwrap(((Column) expr).getColumnName(), '`'));
        return true;
    }

    private static boolean literal(Expression expr) {
        if (expr instanceof StringValue) {
            return true;
        }
        Expression number = expr instanceof SignedExpression ? ((SignedExpression) expr).getExpression() : expr;
        return number instanceof LongValue || number instanceof DoubleValue;
    }
}
