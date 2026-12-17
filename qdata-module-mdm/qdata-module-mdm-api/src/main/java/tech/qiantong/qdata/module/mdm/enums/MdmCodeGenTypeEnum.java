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

/**
 * 编码生成方式枚举
 * 对应字段: MDM_MODEL_COLUMN.CODE_GEN_TYPE
 * 字典: mdm_model_column_code_gen_type
 *
 * @author qData
 */
@Getter
@AllArgsConstructor
public enum MdmCodeGenTypeEnum {

    AUTO("1", "自动生成"),
    MANUAL("2", "手工录入");

    private final String value;
    private final String name;

    /**
     * 判断给定值是否表示"自动生成"
     */
    public static boolean isAuto(String value) {
        return AUTO.getValue().equals(value);
    }
}
