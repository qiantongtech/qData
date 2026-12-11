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

package tech.qiantong.qdata.quality.utils.quality.enums;

import org.apache.commons.collections4.CollectionUtils;
import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql.Parameters;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.quality.dal.dataobject.quality.ColumnExpression;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;

import java.util.ArrayList;
import java.util.List;

public interface CommonGenerator {

    static String generateSql(QualityRuleEntity rule, Parameters parameters, String frag) {
        String table = rule.getTableName();
        List<String> where = new ArrayList<>();
        String whereClause = rule.getWhereClause();
        List<ColumnExpression> preconditions = BeanUtils.toBean((List<?>) rule.getConfig().get("preconditions"), ColumnExpression.class);
        StringBuilder query = new StringBuilder()
                .append("SELECT COUNT(*) AS totalCount, ")
                .append("COUNT(CASE WHEN ");
        query.append("(").append(frag).append(") THEN 1 END) AS errorCount ")
                .append("FROM ").append(table);
        if (StringUtils.isNotBlank(whereClause)) {
            where.add(whereClause);
        }
        if (CollectionUtils.isNotEmpty(preconditions)) {
            where.add(ColumnExpression.toExpressions(preconditions, parameters));
        }
        if (!where.isEmpty()) {
            query.append(" WHERE (").append(String.join(") and (", where)).append(")");
        }
        return query.toString();
    }

    static String generateDataSql(QualityRuleEntity rule, Parameters parameters, String frag) {
        String table = rule.getTableName();
        String whereClause = rule.getWhereClause();
        List<ColumnExpression> preconditions = BeanUtils.toBean((List<?>) rule.getConfig().get("preconditions"), ColumnExpression.class);
        StringBuilder query = new StringBuilder()
                .append("SELECT * FROM ").append(table)
                .append(" WHERE (").
                append(frag)
                .append(")");
        if (StringUtils.isNotBlank(whereClause)) {
            query.append(" AND (").append(whereClause).append(")");
        }
        if (CollectionUtils.isNotEmpty(preconditions)) {
            query.append(" AND (").append(ColumnExpression.toExpressions(preconditions, parameters)).append(")");
        }
        return query.toString();
    }

}
