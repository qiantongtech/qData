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

package tech.qiantong.qdata.module.dpp.seatunnel.enums;

import java.util.Locale;

/**
 * 业务表单的执行模式，生成时转换为官方 env["job.mode"]，不作为连接器参数输出。
 */
public enum ExecutionMode {
    /**
     * 离线批处理。
     */
    BATCH,

    /**
     * 实时流处理。
     */
    STREAMING;

    /**
     * 按名称解析执行模式，忽略大小写；空值返回 null，非法值明确报错。
     */
    public static ExecutionMode parse(Object value, String field) {
        if (value == null || value.toString().trim().isEmpty()) {
            return null;
        }
        String text = value.toString().trim().toUpperCase(Locale.ROOT);
        for (ExecutionMode mode : values()) {
            if (mode.name().equals(text)) {
                return mode;
            }
        }
        throw new IllegalArgumentException(
                field + " 只能是 BATCH 或 STREAMING，实际为：" + value);
    }
}
