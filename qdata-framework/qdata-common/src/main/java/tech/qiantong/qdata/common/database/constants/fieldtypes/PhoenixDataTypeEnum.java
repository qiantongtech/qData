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
package tech.qiantong.qdata.common.database.constants.fieldtypes;

import java.util.HashMap;
import java.util.Map;

public enum PhoenixDataTypeEnum {

    TINYINT(1, "TINYINT"),
    SMALLINT(2, "SMALLINT"),
    INTEGER(3, "INTEGER"),
    BIGINT(4, "BIGINT"),
    FLOAT(5, "FLOAT"),
    DOUBLE(6, "DOUBLE"),
    DECIMAL(7, "DECIMAL"),
    BOOLEAN(8, "BOOLEAN"),
    VARCHAR(12, "VARCHAR"),
    CHAR(-1, "CHAR"),
    BINARY(-2, "BINARY"),
    VARBINARY(-3, "VARBINARY"),
    DATE(91, "DATE"),
    TIME(92, "TIME"),
    TIMESTAMP(93, "TIMESTAMP"),
    ARRAY(1111, "ARRAY"),
    UNKNOWN(Integer.MIN_VALUE, "UNKNOWN");

    private final int code;
    private final String typeName;

    PhoenixDataTypeEnum(int code, String typeName) {
        this.code = code;
        this.typeName = typeName;
    }

    public int getCode() {
        return code;
    }

    public String getTypeName() {
        return typeName;
    }

    private static final Map<Integer, PhoenixDataTypeEnum> CACHE = new HashMap<>();

    static {
        for (PhoenixDataTypeEnum value : values()) {
            CACHE.put(value.code, value);
        }
    }

    public static String fromCode(int code) {
        return CACHE.getOrDefault(code, UNKNOWN).getTypeName();
    }
}
