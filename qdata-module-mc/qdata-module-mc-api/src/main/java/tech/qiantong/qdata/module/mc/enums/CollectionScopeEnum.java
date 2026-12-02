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

package tech.qiantong.qdata.module.mc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Collection range enumeration
 *
 * @author qdata
 * @date 2026-04-27
 */
@Getter
@AllArgsConstructor
public enum CollectionScopeEnum {

    /**
     * All databases
     */
    ALL("2", "全部库"),

    /**
     * Custom library
     */
    CUSTOM("1", "自定义库");

    /**
     * Collection range value
     */
    private final String scope;

    /**
     * Collection range name
     */
    private final String name;

    /**
     * Get enum based on range value
     *
     * @param scope scope value
     * @return enumeration object
     */
    public static CollectionScopeEnum getByScope(String scope) {
        if (scope == null) {
            return null;
        }
        for (CollectionScopeEnum value : values()) {
            if (value.getScope().equals(scope)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Determine whether it is all databases
     *
     * @param scope scope value
     * @return whether it is all databases
     */
    public static boolean isAll(String scope) {
        return ALL.getScope().equals(scope);
    }

    /**
     * Determine whether it is a custom library
     *
     * @param scope scope value
     * @return whether it is a custom library
     */
    public static boolean isCustom(String scope) {
        return CUSTOM.getScope().equals(scope);
    }
}
