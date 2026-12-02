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
 * Collection mode enumeration
 *
 * @author qdata
 * @date 2026-04-27
 */
@Getter
@AllArgsConstructor
public enum CollectionModeEnum {

    /**
     * Full collection
     */
    FULL("0", "全量采集"),

    /**
     * Incremental acquisition
     */
    INCREMENTAL("1", "增量采集");

    /**
     * Acquisition mode value
     */
    private final String mode;

    /**
     * Collection mode name
     */
    private final String name;

    /**
     * Get enum based on pattern value
     *
     * @param mode mode value
     * @return enumeration object
     */
    public static CollectionModeEnum getByMode(String mode) {
        if (mode == null) {
            return null;
        }
        for (CollectionModeEnum value : values()) {
            if (value.getMode().equals(mode)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Determine whether it is full collection
     *
     * @param mode mode value
     * @return Whether it is full collection
     */
    public static boolean isFull(String mode) {
        return FULL.getMode().equals(mode);
    }

    /**
     * Determine whether it is incremental collection
     *
     * @param mode mode value
     * @return Whether it is incremental collection
     */
    public static boolean isIncremental(String mode) {
        return INCREMENTAL.getMode().equals(mode);
    }
}
