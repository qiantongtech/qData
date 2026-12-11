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

package tech.qiantong.qdata.quality.utils.qualityDB.dialect;

import cn.hutool.core.lang.Assert;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql.Parameters;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;
import tech.qiantong.qdata.quality.utils.SqlBuilderUtils;

import java.util.*;
import java.util.stream.Collectors;

public interface QualityFragSql {

    default boolean ignoreNullValue(QualityRuleEntity rule) {
        Map<String, Object> ruleConfig = rule.getConfig();
        Boolean ignoreNullValue = SqlBuilderUtils.parseBoolean(ruleConfig.get("ignoreNullValue"));
        return ignoreNullValue != null && ignoreNullValue;
    }

    default String pos(String frag, QualityRuleEntity rule) {
        if (ignoreNullValue(rule)) {
            return String.format("(%s is null or (%s))", rule.getRuleColumn(), frag);
        }
        return frag;
    }

    default String neg(String frag, QualityRuleEntity rule) {
        if (ignoreNullValue(rule)) {
            return String.format("not (%s)", frag);
        }
        return String.format("(%s is null or not (%s))", rule.getRuleColumn(), frag);
    }

    default String fragCharacter(QualityRuleEntity rule, Parameters parameters) {
        String column = rule.getRuleColumn();
        String regex = (String) rule.getConfig().get("regex");
        return regex(column, Parameters.literal(parameters, regex));
    }

    default String regex(String column, String literal) {
        return String.format("REGEXP_LIKE(%s, %s)", column, literal);
    }

    default String fragLength(QualityRuleEntity rule) {
        String column = rule.getRuleColumn();
        Map<String, Object> ruleConfig = rule.getConfig();
        Integer min = MapUtils.getInteger(ruleConfig, "minLength");
        Integer max = MapUtils.getInteger(ruleConfig, "maxLength");
        List<String> tmp = new ArrayList<>();
        if (min != null) {
            tmp.add(String.format("LENGTH(%s)>=%d", column, min));
        }
        if (max != null) {
            tmp.add(String.format("LENGTH(%s)<=%d", column, max));
        }
        return String.join(" and ", tmp);
    }

    default String fragDecimalPrecision(QualityRuleEntity rule) {
        String column = rule.getRuleColumn();
        Map<String, Object> ruleConfig = rule.getConfig();
        boolean skipInteger = SqlBuilderUtils.parseBoolean(ruleConfig.get("skipInteger"));
        int scale = Integer.parseInt(ruleConfig.get("scale").toString());
        String frag = String.format("(LENGTH(%s)-INSTR(%s, '.'))=%d AND INSTR(%s,'.')>0", column, column, scale, column);
        if (skipInteger) {
            frag = String.format("INSTR(%s,'.')=0 OR %s", column, frag);
        }
        return frag;
    }

    default String fragEnum(QualityRuleEntity rule, Parameters parameters) {
        String column = rule.getRuleColumn();
        Map<String, Object> ruleConfig = rule.getConfig();
        List<String> values = (List<String>) ruleConfig.get("validValues");
        boolean ignoreCase = SqlBuilderUtils.parseBoolean(rule.getConfig().get("ignoreCase"));
        Set<String> distinct = ignoreCase
                ? values.stream().map(String::toUpperCase).collect(Collectors.toSet())
                : new HashSet<>(values);
        String literals = distinct.isEmpty() ? Parameters.literal(parameters, "")
                : distinct.stream().map(value -> Parameters.literal(parameters, value)).collect(Collectors.joining(", "));
        String field = ignoreCase ? "UPPER(" + column + ")" : column;
        return String.format("%s in(%s)", field, literals);
    }

    default String fragNumericRange(QualityRuleEntity rule) {
        Map<String, Object> ruleConfig = rule.getConfig();
        String column = rule.getRuleColumn();
        Double min = MapUtils.getDouble(ruleConfig, "minValue");
        Double max = MapUtils.getDouble(ruleConfig, "maxValue");
        Assert.isFalse(min == null && max == null);
        boolean include = SqlBuilderUtils.parseBoolean(ruleConfig.get("includeBoundary"));
        List<String> exp = new ArrayList<>();
        if (include) {
            if (max != null) {
                exp.add(String.format("%s<=%f", column, max));
            }
            if (min != null) {
                exp.add(String.format("%s>=%f", column, min));
            }
        } else {
            if (max != null) {
                exp.add(String.format("%s<%f", column, max));
            }
            if (min != null) {
                exp.add(String.format("%s>%f", column, min));
            }
        }
        return String.join(" AND ", exp);
    }

    default String fragFieldCompleteness(List<String> columns, int fillStrategy) {
        String frag;
        if (fillStrategy == 1) {
            frag = columns.stream()
                    .map(col -> String.format("%s IS NOT NULL", col))
                    .collect(Collectors.joining(" AND "));
        } else if (fillStrategy == 2) {
            String allNull = columns.stream()
                    .map(col -> String.format("%s IS NULL", col))
                    .collect(Collectors.joining(" AND "));
            String allNotNull = columns.stream()
                    .map(col -> String.format("%s IS NOT NULL", col))
                    .collect(Collectors.joining(" AND "));
            frag = String.format("(%s) OR (%s)", allNull, allNotNull);
        } else {
            throw new IllegalArgumentException("Unsupported fillStrategy: " + fillStrategy);
        }
        return frag;
    }

    default String fragDatetime(QualityRuleEntity rule, Parameters parameters) {
        String column = rule.getRuleColumn();
        Collection<?> dateformat = (Collection<?>) rule.getConfig().get("dateformat");
        Collection<?> dateformatError = (Collection<?>) rule.getConfig().get("dateformatError");

        // Format pattern mapping
        Map<String, String> formatPatterns = new HashMap<>(8);
        formatPatterns.put("yyyy-MM-dd", "^[0-9]{4}-[0-9]{2}-[0-9]{2}$");
        formatPatterns.put("yyyy-MM-dd HH:mm:ss", "^[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}$");

        // Build format conditions
        List<String> formatConditions = CollectionUtils.isEmpty(dateformat) ?
                Collections.emptyList() :
                dateformat.stream()
                        .map(Object::toString)
                        .map(formatPatterns::get)
                        .filter(Objects::nonNull)
                        .map(pattern -> regex(column, Parameters.literal(parameters, pattern)))
                        .collect(Collectors.toList());

        // Build error format exclusions
        List<String> errorConditions = CollectionUtils.isEmpty(dateformatError) ?
                Collections.emptyList() :
                dateformatError.stream()
                        .map(error -> String.format("%s <> %s", column, Parameters.literal(parameters, error.toString())))
                        .collect(Collectors.toList());

        // Combine all conditions
        List<String> allConditions = new ArrayList<>();
        if (!formatConditions.isEmpty()) {
            allConditions.add("(" + String.join(" or ", formatConditions) + ")");
        }
        if (!errorConditions.isEmpty()) {
            allConditions.addAll(errorConditions);
        }
        return allConditions.isEmpty() ? "" : String.join(" and ", allConditions);
    }

    default String fragMasterExist(QualityRuleEntity rule) {
        String column = rule.getRuleColumn();
        String masterTable = (String) rule.getConfig().get("relatedTable");
        String masterColumn = (String) rule.getConfig().get("relatedColumn");
        Assert.notBlank(masterTable);
        Assert.notBlank(masterColumn);
        return String.format("EXISTS (SELECT 1 FROM %s WHERE %s.%s = %s.%s)", masterTable, masterTable, masterColumn, rule.getTableName(), column);
    }

}
