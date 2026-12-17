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
import tech.qiantong.qdata.common.enums.CommandType;

/**
 * DPP 任务触发方式枚举。
 *
 * @author qdata
 */
@Getter
@AllArgsConstructor
public enum DppTaskTriggerTypeEnum {

    MANUAL("MANUAL", "手动执行"),
    SCHEDULE("SCHEDULE", "定时调度"),
    COMPLEMENT_DATA("COMPLEMENT_DATA", "补数执行"),
    RERUN("RERUN", "任务重跑"),
    FAULT_RECOVERY("FAULT_RECOVERY", "容错恢复"),
    RESUME("RESUME", "恢复暂停流程"),
    PAUSE("PAUSE", "暂停命令"),
    STOP("STOP", "停止命令"),
    WAITING_THREAD_RECOVERY("WAITING_THREAD_RECOVERY", "恢复等待线程"),
    SERIAL_WAIT_RECOVERY("SERIAL_WAIT_RECOVERY", "恢复串行等待"),
    SINGLE_TASK("SINGLE_TASK", "单任务执行"),
    DYNAMIC_GENERATION("DYNAMIC_GENERATION", "动态生成执行"),
    UNKNOWN("UNKNOWN", "未知触发方式");

    /** 数据库存储值。 */
    private final String value;

    /** 中文名称。 */
    private final String name;

    /**
     * 将 DolphinScheduler 命令类型转换为统计表使用的触发方式。
     */
    public static DppTaskTriggerTypeEnum fromCommandType(CommandType commandType) {
        if (commandType == null) {
            return UNKNOWN;
        }
        switch (commandType) {
            case START_PROCESS:
                return MANUAL;
            case SCHEDULER:
                return SCHEDULE;
            case COMPLEMENT_DATA:
                return COMPLEMENT_DATA;
            case START_CURRENT_TASK_PROCESS:
            case START_FAILURE_TASK_PROCESS:
            case REPEAT_RUNNING:
                return RERUN;
            case RECOVER_TOLERANCE_FAULT_PROCESS:
                return FAULT_RECOVERY;
            case RECOVER_SUSPENDED_PROCESS:
                return RESUME;
            case PAUSE:
                return PAUSE;
            case STOP:
                return STOP;
            case RECOVER_WAITING_THREAD:
                return WAITING_THREAD_RECOVERY;
            case RECOVER_SERIAL_WAIT:
                return SERIAL_WAIT_RECOVERY;
            case EXECUTE_TASK:
                return SINGLE_TASK;
            case DYNAMIC_GENERATION:
                return DYNAMIC_GENERATION;
            default:
                return UNKNOWN;
        }
    }

    public static DppTaskTriggerTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (DppTaskTriggerTypeEnum triggerType : values()) {
            if (triggerType.value.equalsIgnoreCase(value)) {
                return triggerType;
            }
        }
        return null;
    }
}
