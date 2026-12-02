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

const DANGEROUS_SQL_KEYWORDS = /\b(select|insert|update|delete|drop|truncate|alter|create|merge|grant|revoke|call|execute|exec)\b/i;

export function validateWhereCondition(value) {
  const condition = String(value || "").trim();
  if (!condition) return { valid: true };
  if (condition.includes(";") || condition.includes("--") || condition.includes("/*") || condition.includes("*/")) {
    return { valid: false, message: "Where 条件格式不正确，请仅填写过滤条件，不要填写完整 SQL 或分号。" };
  }
  if (DANGEROUS_SQL_KEYWORDS.test(condition)) {
    return { valid: false, message: "Where 条件包含危险 SQL 关键字，请仅填写过滤条件。" };
  }
  return { valid: true };
}

export function isDateColumnType(columnType) {
  return /DATE|TIME|TIMESTAMP|YEAR/i.test(String(columnType || ""));
}

export function isNumericColumnType(columnType) {
  return /INT|NUMBER|NUMERIC|DECIMAL|FLOAT|DOUBLE|REAL|LONG|SHORT/i.test(String(columnType || ""));
}

export function isTextColumnType(columnType) {
  return /CHAR|TEXT|STRING|VARCHAR|CLOB/i.test(String(columnType || ""));
}
