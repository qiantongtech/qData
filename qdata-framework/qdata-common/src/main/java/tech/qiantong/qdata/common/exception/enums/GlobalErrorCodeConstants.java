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

package tech.qiantong.qdata.common.exception.enums;


import tech.qiantong.qdata.common.exception.ErrorCode;

/**
 * Global error code enumeration
 * 0-999 system exception coding reserved
 *
 * Generally, use the HTTP response status code https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status
 * Although the HTTP response status code is weak in expressiveness for business use, it is still very good at the system level.
 * What's special is that because 0 has been used as success before, 200 is no longer used.
 *
 * @author taro source code
 */
public interface GlobalErrorCodeConstants {

    ErrorCode SUCCESS = new ErrorCode(200, "Operation successful");
    ErrorCode ERROR = new ErrorCode(500, "Operation failed");

    // ========== Client Error Section ==========

    ErrorCode BAD_REQUEST = new ErrorCode(400, "Invalid request parameters");
    ErrorCode UNAUTHORIZED = new ErrorCode(401, "Account not logged in");
    ErrorCode FORBIDDEN = new ErrorCode(403, "No operation permission");
    ErrorCode NOT_FOUND = new ErrorCode(404, "Request not found");
    ErrorCode METHOD_NOT_ALLOWED = new ErrorCode(405, "Incorrect request method");
    ErrorCode LOCKED = new ErrorCode(423, "Request failed, please try again later"); // Concurrent requests, not allowed
    ErrorCode TOO_MANY_REQUESTS = new ErrorCode(429, "Too many requests, please try again later");

    // ========== Server error section ==========

    ErrorCode NOT_IMPLEMENTED = new ErrorCode(501, "Function not implemented or enabled");
    ErrorCode ERROR_CONFIGURATION = new ErrorCode(502, "Incorrect configuration item");

    // ========== Custom error section ==========
    ErrorCode REPEATED_REQUESTS = new ErrorCode(900, "Duplicate request, please try again later"); // Repeat request
    ErrorCode DEMO_DENY = new ErrorCode(901, "Demo mode prohibits write operations");

    ErrorCode UNKNOWN = new ErrorCode(999, "Unknown error");

}
