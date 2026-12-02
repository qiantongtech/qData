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

package tech.qiantong.qdata.common.constant;

/**
 * Task scheduling common constants
 *
 * @author qdata
 */
public class ScheduleConstants
{
    /** Quartz scheduler */
    public static final String QUARTZ = "QUARTZ";

    /** DolphinScheduler scheduler */
    public static final String DOLPHINSCHEDULER = "DOLPHINSCHEDULER";

    public static final String TASK_CLASS_NAME = "TASK_CLASS_NAME";

    public static final String QUARTZ_JOB_NAMESPACE = "_QUARTZ_JOB_";

    /** Execute target key */
    public static final String TASK_PROPERTIES = "TASK_PROPERTIES";

    /** default */
    public static final String MISFIRE_DEFAULT = "0";

    /** Trigger execution immediately */
    public static final String MISFIRE_IGNORE_MISFIRES = "1";

    /** Trigger an execution */
    public static final String MISFIRE_FIRE_AND_PROCEED = "2";

    /** Does not trigger immediate execution */
    public static final String MISFIRE_DO_NOTHING = "3";

    public enum Status
    {
        /**
         * Normal
         */
        NORMAL("0"),
        /**
         * Pause
         */
        PAUSE("1");

        private String value;

        private Status(String value)
        {
            this.value = value;
        }

        public String getValue()
        {
            return value;
        }
    }
}
