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

package tech.qiantong.qdata.common.database.exception;

import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;

/**
 * Data query exception.
 * Supports i18n internationalization: prioritizes retrieving localized text from resource files.
 *
 * @author qdata
 */
public class DataQueryException extends RuntimeException {

    /**
     * i18n message key
     */
    private String i18nCode;

    /**
     * Message formatting arguments
     */
    private Object[] args;

    /**
     * Plain text constructor
     */
    /** 包装数据库操作失败并保留原始异常。 */
    public DataQueryException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataQueryException(String message) {
        super(message);
    }

    /**
     * Construct with i18n message key + fallback message
     *
     * @param i18nCode       message key (e.g., "db.error.connection")
     * @param defaultMessage fallback message
     * @param args           formatting arguments
     */
    public DataQueryException(String i18nCode, String defaultMessage, Object... args) {
        super(defaultMessage);
        this.i18nCode = i18nCode;
        this.args = args;
    }

    @Override
    public String getMessage() {
        String defaultMsg = super.getMessage();
        if (!StringUtils.isEmpty(i18nCode)) {
            return MessageUtils.messageWithFallback(i18nCode, defaultMsg, args);
        }
        return defaultMsg;
    }
}
