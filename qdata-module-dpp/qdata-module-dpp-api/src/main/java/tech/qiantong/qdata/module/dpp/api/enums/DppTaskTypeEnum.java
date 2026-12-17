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

package tech.qiantong.qdata.module.dpp.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DPP 任务类型枚举。
 *
 * @author qdata
 */
@Getter
@AllArgsConstructor
public enum DppTaskTypeEnum {

    DATA_INTEGRATION("1", "数据集成"),
    REAL_TIME("2", "实时任务"),
    DATA_DEVELOPMENT("3", "数据开发"),
    JOB("4", "作业任务"),
    DATABASE_SYNC("5", "整库同步");

    /** 数据库存储值。 */
    private final String value;

    /** 中文名称。 */
    private final String name;

    public static DppTaskTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (DppTaskTypeEnum taskType : values()) {
            if (taskType.value.equals(value)) {
                return taskType;
            }
        }
        return null;
    }

    /**
     * 是否需要写入任务实例统计表。
     */
    public boolean supportsInstanceStatistics() {
        return this == DATA_INTEGRATION
                || this == REAL_TIME
                || this == DATA_DEVELOPMENT
                || this == JOB
                || this == DATABASE_SYNC;
    }

}
