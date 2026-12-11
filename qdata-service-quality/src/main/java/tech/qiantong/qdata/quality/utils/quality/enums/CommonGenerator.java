/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * This file is part of qData Data Middle Platform (Open Source Edition).
 *
 * qData is licensed under Apache License 2.0 with additional qData terms.
 * You may use qData for commercial purposes, but you may not remove, hide,
 * modify, or replace the qData logo, copyright notices, license notices,
 * or attribution information without a separate commercial license.
 *
 * White-label use, OEM distribution, rebranding, or presenting qData as
 * another product requires separate commercial authorization from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * Business License: https://docs.qdata.tech/business/policy.html
 * See the LICENSE file in the project root for full license information.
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
