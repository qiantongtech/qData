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

package tech.qiantong.qdata.module.mdm.api.push.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 主数据推送结果枚举
 *
 * @author FXB
 * @date 2026-05-25
 */
@Getter
@AllArgsConstructor
public enum MdmPushResultEnum {

    /**
     * 推送中
     */
    PUSHING("1", "推送中"),

    /**
     * 失败
     */
    FAIL("2", "失败"),

    /**
     * 成功
     */
    SUCCESS("9", "成功");

    /**
     * 推送结果值
     */
    private final String value;

    /**
     * 推送结果名称
     */
    private final String name;

    /**
     * 根据值获取枚举
     *
     * @param value 推送结果值
     * @return 枚举对象
     */
    public static MdmPushResultEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (MdmPushResultEnum e : values()) {
            if (e.getValue().equals(value)) {
                return e;
            }
        }
        return null;
    }
}
