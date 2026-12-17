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

package tech.qiantong.qdata.module.dpp.seatunnel.form;

import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;

import java.util.Map;
import java.util.Objects;

/**
 * 运行模式归一化：由业务表单的 executionMode 得出唯一的执行模式。
 *
 * <ul>
 *   <li>离线数据集成：未填写时为 BATCH，填写 STREAMING 报错；</li>
 *   <li>实时数据集成：未填写时为 STREAMING，填写 BATCH 报错；</li>
 *   <li>整库同步：必须显式填写 BATCH 或 STREAMING，不提供默认值；</li>
 *   <li>env 中不能填写 job.mode，运行模式只有 executionMode 一个来源。</li>
 * </ul>
 */
public final class ExecutionModeResolver {

    /**
     * 官方环境配置中的运行模式键。
     */
    public static final String JOB_MODE = "job.mode";

    private ExecutionModeResolver() {
    }

    /**
     * 按功能规则得出执行模式。
     *
     * @param feature 业务功能
     * @param executionMode 表单字段 executionMode，可为空
     * @param env 表单环境参数，可为空
     * @return 归一化后的执行模式
     */
    public static ExecutionMode resolve(ConfFeature feature, Object executionMode, Map<String, Object> env) {
        Objects.requireNonNull(feature, "feature 不能为空");
        if (env != null && env.containsKey(JOB_MODE)) {
            throw new IllegalArgumentException("env 中不能填写 job.mode，请使用表单字段 executionMode 指定 BATCH 或 STREAMING");
        }
        ExecutionMode requested = ExecutionMode.parse(executionMode, "executionMode");
        ExecutionMode fixed = feature.getFixedMode();
        if (fixed == null) {
            if (requested == null) {
                throw new IllegalArgumentException(
                        "整库同步必须显式指定 executionMode 为 BATCH 或 STREAMING，不会默认使用任一模式");
            }
            return requested;
        }
        if (requested != null && requested != fixed) {
            throw new IllegalArgumentException(String.format(
                    "%s 只支持 %s，不能使用 %s", featureName(feature), fixed, requested));
        }
        return fixed;
    }

    private static String featureName(ConfFeature feature) {
        switch (feature) {
            case OFFLINE:
                return "离线数据集成";
            case REALTIME:
                return "实时数据集成";
            default:
                return "整库同步";
        }
    }
}
