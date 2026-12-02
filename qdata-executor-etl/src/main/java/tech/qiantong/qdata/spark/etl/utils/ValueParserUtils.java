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

package tech.qiantong.qdata.spark.etl.utils;

/**
 * String conversion tool class
 */
public class ValueParserUtils {
    /**
     * Safe parsing of int, illegal return of 0
     */
    public static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Safely parse long, illegally return 0L
     */
    public static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Safely parses double, returns 0.0 illegally
     */
    public static double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }

    /**
     * Safely parse boolean, support true/1 to be recognized as true, others as false
     */
    public static boolean parseBoolean(String value) {
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    /**
     * Escape string for regular matching
     * @param str
     * @return
     */
    public static String escapeLiteral(String str) {
        return str.replaceAll("([\\\\.^$|?*+()\\[\\]{}])", "\\\\$1");
    }


    /**
     * SQL string escaping methods
     * //Replace the single quote with two single quotes to prevent SQL errors.
     * @param str
     * @return
     */
    public static String escapeForSQL(String str) {
        if (str == null) return "";
        // Replace single quotes with two single quotes to prevent SQL errors.
        return str.replace("'", "''");
    }

}
