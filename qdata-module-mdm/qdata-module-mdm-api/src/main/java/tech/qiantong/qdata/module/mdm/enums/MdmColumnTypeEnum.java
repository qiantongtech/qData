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

package tech.qiantong.qdata.module.mdm.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据库字段类型枚举
 * 用于判断字段类型分类：数字、日期、字符串
 * 枚举值必须与系统字典中的类型值完全一致
 *
 * @author qData
 */
@Getter
@AllArgsConstructor
public enum MdmColumnTypeEnum {

    // 数字类型
    TINYINT("TINYINT", "number"),
    INTEGER("INTEGER", "number"),
    BIGINT("BIGINT", "number"),
    DECIMAL("DECIMAL", "number"),
    NUMERIC("NUMERIC", "number"),
    FLOAT("FLOAT", "number"),
    DOUBLE("DOUBLE", "number"),
    NUMBER("NUMBER", "number"),

    // 日期/时间类型
    DATE("DATE", "date"),
    TIMESTAMP("TIMESTAMP", "date"),
    DATETIME("DATETIME", "date"),

    // 字符串类型
    CHAR("CHAR", "string"),
    VARCHAR("VARCHAR", "string"),
    VARCHAR2("VARCHAR2", "string"),
    TEXT("TEXT", "string");

    private final String type;
    private final String category;

    /** 数字类型集合 */
    private static final Set<String> NUMBER_TYPES = Arrays.stream(values())
            .filter(e -> "number".equals(e.getCategory()))
            .map(MdmColumnTypeEnum::getType)
            .collect(Collectors.toSet());

    /** 日期类型集合 */
    private static final Set<String> DATE_TYPES = Arrays.stream(values())
            .filter(e -> "date".equals(e.getCategory()))
            .map(MdmColumnTypeEnum::getType)
            .collect(Collectors.toSet());

    private static final Set<String> STRING_TYPES = Arrays.stream(values())
            .filter(e -> "string".equals(e.getCategory()))
            .map(MdmColumnTypeEnum::getType)
            .collect(Collectors.toSet());

    public static boolean isStringType(String columnType) {
        return columnType != null && STRING_TYPES.contains(columnType.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * 是否为数字类型
     */
    public static boolean isNumberType(String columnType) {
        if (columnType == null) return false;
        return NUMBER_TYPES.contains(columnType.trim());
    }

    /**
     * 是否为日期类型
     */
    public static boolean isDateType(String columnType) {
        if (columnType == null) return false;
        return DATE_TYPES.contains(columnType.trim());
    }
}
