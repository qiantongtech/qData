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
 * Scheduler status enum
 *
 * @author qdata
 * @date 2026-05-11
 */
@Getter
@AllArgsConstructor
public enum SchedulerStatusEnum {

    /**
     * Disabled/offline status
     */
    DISABLED("0", "禁用"),

    /**
     * Enabled/online status
     */
    ENABLED("1", "启用");

    /**
     * Status value
     */
    private final String value;

    /**
     * Status name
     */
    private final String name;

    /**
     * Get enum based on status value
     *
     * @param value status value
     * @return enumeration object
     */
    public static SchedulerStatusEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (SchedulerStatusEnum status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }

    /**
     * Determine whether it is disabled
     *
     * @param value status value
     * @return whether it is disabled
     */
    public static boolean isDisabled(String value) {
        return DISABLED.getValue().equals(value);
    }

    /**
     * Determine whether it is enabled
     *
     * @param value status value
     * @return whether it is enabled
     */
    public static boolean isEnabled(String value) {
        return ENABLED.getValue().equals(value);
    }
}
