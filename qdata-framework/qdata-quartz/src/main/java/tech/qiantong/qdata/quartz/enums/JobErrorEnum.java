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

package tech.qiantong.qdata.quartz.enums;

/**
 * Task operation error information enumeration
 *
 * @author qdata
 */
public enum JobErrorEnum {

    CRON_INVALID(-1L, "Cron表达式不正确"),
    RMI_NOT_ALLOWED(-2L, "目标字符串不允许'rmi'调用"),
    LDAP_NOT_ALLOWED(-3L, "目标字符串不允许'ldap(s)'调用"),
    HTTP_NOT_ALLOWED(-4L, "目标字符串不允许'http(s)'调用"),
    INVALID_TARGET(-5L, "目标字符串存在违规"),
    NOT_IN_WHITELIST(-6L, "目标字符串不在白名单内");

    private final Long code;
    private final String message;

    JobErrorEnum(Long code, String message) {
        this.code = code;
        this.message = message;
    }

    public Long getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getMessage(String jobName, String operationType) {
        return String.format("%s任务'%s'失败，%s", operationType, jobName, this.message);
    }

    /**
     * Get enumeration based on error code
     */
    public static JobErrorEnum getByCode(Long code) {
        for (JobErrorEnum error : values()) {
            if (error.getCode().equals(code)) {
                return error;
            }
        }
        return null;
    }
}
