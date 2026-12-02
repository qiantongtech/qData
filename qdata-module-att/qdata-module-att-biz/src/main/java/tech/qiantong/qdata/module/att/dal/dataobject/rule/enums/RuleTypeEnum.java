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

package tech.qiantong.qdata.module.att.dal.dataobject.rule.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Rule Type Enum
 */
@Getter
@AllArgsConstructor
public enum RuleTypeEnum {

    CHARACTER_CHECK("1", "字符校验"),
    NUMBER_CHECK("2", "数值校验"),
    NULL_CHECK("3", "空值校验"),
    LENGTH_CHECK("4", "长度校验"),
    DUPLICATE_CHECK("5", "重复检查"),
    FORMAT_CHECK("6", "格式检查");

    private final String type;
    private final String name;

    public static String getNameByType(String type) {
        for (RuleTypeEnum value : RuleTypeEnum.values()) {
            if (value.getType().equals(type)) {
                return value.getName();
            }
        }
        return type;
    }
}
