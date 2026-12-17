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

package tech.qiantong.qdata.module.dm.utils.model;

import tech.qiantong.qdata.common.exception.ServiceException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** 逻辑模型字段的长度/精度默认值，保存和发布共用（兼容已保存的空值及 0）。 */
public final class DmModelColumnSizeUtils {

    private static final long DEFAULT_NUMBER_PRECISION = 19L;
    private static final long DEFAULT_DECIMAL_PRECISION = 18L;
    private static final long DEFAULT_FIXED_CHARACTER_LENGTH = 1L;
    private static final long DEFAULT_VARIABLE_LENGTH = 255L;

    private static final Set<String> CHARACTER_TYPES = new HashSet<>(Arrays.asList(
            "CHAR", "NCHAR", "VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2",
            "CHARACTER", "CHARACTER VARYING", "BINARY", "VARBINARY"));
    private static final Set<String> DECIMAL_TYPES = new HashSet<>(Arrays.asList("NUMBER", "NUMERIC", "DECIMAL", "DEC"));
    private static final Set<String> FLOAT_TYPES = new HashSet<>(Arrays.asList("FLOAT", "DOUBLE"));

    private DmModelColumnSizeUtils() {
    }

    public static Long precision(String type, Long length, String name) {
        String normalizedType = normalize(type);
        if (length != null && length < 0) {
            throw new ServiceException("字段“" + name + "”的长度或精度不能小于 0");
        }
        if (length != null && length > 0) {
            return length;
        }
        if ("NUMBER".equals(normalizedType)) {
            return DEFAULT_NUMBER_PRECISION;
        }
        if (DECIMAL_TYPES.contains(normalizedType)) {
            return DEFAULT_DECIMAL_PRECISION;
        }
        if ("CHAR".equals(normalizedType) || "NCHAR".equals(normalizedType)
                || "CHARACTER".equals(normalizedType)) {
            return DEFAULT_FIXED_CHARACTER_LENGTH;
        }
        if (CHARACTER_TYPES.contains(normalizedType)) {
            return DEFAULT_VARIABLE_LENGTH;
        }
        // DATE、TEXT、CLOB、整数等无需长度的类型不能把 0 传入 DDL。
        return null;
    }

    public static Long scale(String type, Long precision, Long scale, String name) {
        String normalizedType = normalize(type);
        if (!DECIMAL_TYPES.contains(normalizedType)) {
            // 字符和日期类型没有小数位数；浮点类型保留显式设置以兼容支持该语法的目标库。
            if (scale != null && scale < 0) {
                throw new ServiceException("字段“" + name + "”的小数位数不能小于 0");
            }
            return FLOAT_TYPES.contains(normalizedType) && scale != null && scale > 0 ? scale : null;
        }
        // 各数据库的小数位数范围不同，保留模型显式填写的值。
        return scale == null ? 0L : scale;
    }

    private static String normalize(String type) {
        return type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
    }
}
