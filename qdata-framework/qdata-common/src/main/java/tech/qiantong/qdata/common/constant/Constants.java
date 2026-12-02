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

import io.jsonwebtoken.Claims;

import java.util.Locale;

/**
 * Common constant information
 *
 * @author qdata
 */
public class Constants
{
    /**
     * UTF-8 character set
     */
    public static final String UTF8 = "UTF-8";

    /**
     * GBK character set
     */
    public static final String GBK = "GBK";

    /**
     * System language
     */
    public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;

    /**
     * www main domain
     */
    public static final String WWW = "www.";

    /**
     * http request
     */
    public static final String HTTP = "http://";

    /**
     * https request
     */
    public static final String HTTPS = "https://";

    /**
     * Universal success mark
     */
    public static final String SUCCESS = "0";

    /**
     * Common failure flag
     */
    public static final String FAIL = "1";

    /**
     * Login successful
     */
    public static final String LOGIN_SUCCESS = "Success";

    /**
     * Log out
     */
    public static final String LOGOUT = "Logout";

    /**
     * Register
     */
    public static final String REGISTER = "Register";

    /**
     * Login failed
     */
    public static final String LOGIN_FAIL = "Error";

    /**
     * All permission identifiers
     */
    public static final String ALL_PERMISSION = "*:*:*";

    /**
     * Administrator role permission ID
     */
    public static final String SUPER_ADMIN = "admin";

    /**
     * Role permission separator
     */
    public static final String ROLE_DELIMETER = ",";

    /**
     * Permission identifier separator
     */
    public static final String PERMISSION_DELIMETER = ",";

    /**
     * Verification code validity period (minutes)
     */
    public static final Integer CAPTCHA_EXPIRATION = 2;

    /**
     * Token
     */
    public static final String TOKEN = "token";

    /**
     * Token prefix
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Token prefix
     */
    public static final String LOGIN_USER_KEY = "login_user_key";

    /**
     * User ID
     */
    public static final String JWT_USERID = "userid";

    /**
     * Username
     */
    public static final String JWT_USERNAME = Claims.SUBJECT;

    /**
     * User avatar
     */
    public static final String JWT_AVATAR = "avatar";

    /**
     * Creation time
     */
    public static final String JWT_CREATED = "created";

    /**
     * User permissions
     */
    public static final String JWT_AUTHORITIES = "authorities";

    /**
     * Resource mapping path prefix
     */
    public static final String RESOURCE_PREFIX = "/profile";

    /**
     * RMI remote method invocation
     */
    public static final String LOOKUP_RMI = "rmi:";

    /**
     * LDAP remote method invocation
     */
    public static final String LOOKUP_LDAP = "ldap:";

    /**
     * LDAPS remote method invocation
     */
    public static final String LOOKUP_LDAPS = "ldaps:";

    /**
     * Automatically identify json object whitelist configuration (only parsed package names are allowed, the smaller the range, the safer)
     */
    public static final String[] JSON_WHITELIST_STR = { "org.springframework", "tech.qiantong" };

    /**
     * Scheduled task whitelist configuration (only the package names that are allowed to be accessed, you can add it yourself if needed)
     */
    public static final String[] JOB_WHITELIST_STR = { "tech.qiantong.quartz.task" };

    /**
     * Characters that violate scheduled tasks
     */
    public static final String[] JOB_ERROR_STR = { "java.net.URL", "javax.naming.InitialContext", "org.yaml.snakeyaml",
            "org.springframework", "org.apache", "tech.qiantong.common.utils.file", "tech.qiantong.common.config", "tech.qiantong.generator" };
}
