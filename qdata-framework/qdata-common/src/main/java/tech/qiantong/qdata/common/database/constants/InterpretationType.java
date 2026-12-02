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

package tech.qiantong.qdata.common.database.constants;

/**
 * <P>
 * Purpose: Interpretation type
 * </p>
 *
 * @author: FXB
 * @create: 2024-07-31 15:56
 **/
public enum InterpretationType {

    GE("1", "大于等于", ">="),
    GT("2", "大于", ">"),
    LE("3", "小于等于", "<="),
    LT("4", "小于", "<"),
    EQ("5", "等于", "="),
    NE("6", "不等于", "!="),
    SCOPE("9", "范围", ""),
    OUTSIDE_RANGE("10", "范围外", "");

    /**
     * Value
     */
    private final String value;

    /**
     * Description
     */
    private final String desc;

    /**
     * url
     */
    private final String symbol;


    public String getValue() {
        return this.value;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getSymbol() {
        return this.symbol;
    }

    InterpretationType(String value, String desc, String symbol) {
        this.value = value;
        this.desc = desc;
        this.symbol = symbol;
    }

    /**
     * Get interpretation type
     */
    public static InterpretationType getInterpretationType(String dbType) {
        for (InterpretationType type : InterpretationType.values()) {
            if (type.value.equals(dbType)) {
                return type;
            }
        }
        return null;
    }
}
