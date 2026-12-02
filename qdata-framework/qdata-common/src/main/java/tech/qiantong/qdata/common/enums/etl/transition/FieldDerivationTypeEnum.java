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

package tech.qiantong.qdata.common.enums.etl.transition;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FieldDerivationTypeEnum {

    FIELD_DERIVE_CONCAT("FIELD_DERIVE_CONCAT", "拼接"),
    FIELD_DERIVE_SUBSTRING("FIELD_DERIVE_SUBSTRING", "截取"),
    FIELD_DERIVE_REPLACE("FIELD_DERIVE_REPLACE", "替换"),
    FIELD_DERIVE_EXPRESSION("FIELD_DERIVE_EXPRESSION", "表达式"),
    FIELD_DERIVE_HASH("FIELD_DERIVE_HASH", "哈希"),
    FIELD_DERIVE_REGEX("FIELD_DERIVE_REGEX", "正则提取"),
    FIELD_DERIVE_CONSTANT("FIELD_DERIVE_CONSTANT", "常量赋值");

    @Getter
    private String code;
    @Getter
    private String description;

    public static FieldDerivationTypeEnum fromCode(String code) {
        for (FieldDerivationTypeEnum type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unsupported field derivation type code: " + code);
    }
}
