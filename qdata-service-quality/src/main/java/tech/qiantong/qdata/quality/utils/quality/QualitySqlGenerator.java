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

package tech.qiantong.qdata.quality.utils.quality;


import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql.Parameters;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;

public interface QualitySqlGenerator {
    /** Generates the count query as SQL text. */
    default String generateSql(QualityRuleEntity rule) {
        return generateSql(rule, null);
    }

    /** Generates the problem-data query as SQL text. */
    default String generateErrorSql(QualityRuleEntity rule) {
        return generateErrorSql(rule, null);
    }

    /** Generates the valid-data query as SQL text. */
    default String generateValidDataSql(QualityRuleEntity rule, int limit, int offset) {
        return generateValidDataSql(rule, null, limit, offset);
    }

    String generateSql(QualityRuleEntity rule, Parameters parameters);
    String generateErrorSql(QualityRuleEntity rule, Parameters parameters);
    String generateValidDataSql(QualityRuleEntity rule, Parameters parameters, int limit, int offset);
}
