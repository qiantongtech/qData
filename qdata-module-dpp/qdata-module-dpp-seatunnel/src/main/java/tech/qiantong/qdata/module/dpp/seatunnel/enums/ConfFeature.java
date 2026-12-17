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

/**
 * 使用统一生成核心的三个业务功能。
 */
public enum ConfFeature {
    /**
     * 离线数据集成：默认 BATCH，不允许 STREAMING。
     */
    OFFLINE(BusinessMode.DATA_INTEGRATION, SceneMode.SINGLE_TABLE, ExecutionMode.BATCH),

    /**
     * 实时数据集成：默认 STREAMING，不允许 BATCH。
     */
    REALTIME(BusinessMode.DATA_INTEGRATION, SceneMode.SINGLE_TABLE, ExecutionMode.STREAMING),

    /**
     * 整库同步：必须显式指定 BATCH 或 STREAMING。
     */
    DATABASE_SYNC(BusinessMode.DATA_REPLICA, SceneMode.MULTIPLE_TABLE, null);

    /**
     * 对应的业务模式。
     */
    private final BusinessMode businessMode;

    /**
     * 未指定时使用的处理场景。
     */
    private final SceneMode defaultSceneMode;

    /**
     * 功能固定的执行模式；整库同步为 null，表示必须显式指定。
     */
    private final ExecutionMode fixedMode;

    ConfFeature(BusinessMode businessMode, SceneMode defaultSceneMode, ExecutionMode fixedMode) {
        this.businessMode = businessMode;
        this.defaultSceneMode = defaultSceneMode;
        this.fixedMode = fixedMode;
    }

    public BusinessMode getBusinessMode() {
        return businessMode;
    }

    public SceneMode getDefaultSceneMode() {
        return defaultSceneMode;
    }

    public ExecutionMode getFixedMode() {
        return fixedMode;
    }
}
