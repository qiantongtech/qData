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

// JDBC 原生类型归一到分片支持的标准类型；未知类型默认不可选。
const TYPE_ALIASES = {
  INT1: 'TINYINT', INT2: 'SMALLINT', INTEGER: 'INT', INT4: 'INT', INT8: 'BIGINT',
  NUMBER: 'DECIMAL', NUMERIC: 'DECIMAL', DEC: 'DECIMAL',
  'DOUBLE PRECISION': 'DOUBLE', BINARY_DOUBLE: 'DOUBLE', FLOAT8: 'DOUBLE',
  REAL: 'FLOAT', BINARY_FLOAT: 'FLOAT', FLOAT4: 'FLOAT',
  CHAR: 'STRING', VARCHAR: 'STRING', VARCHAR2: 'STRING', NVARCHAR: 'STRING',
  NVARCHAR2: 'STRING', NCHAR: 'STRING', TEXT: 'STRING',
  'CHARACTER VARYING': 'STRING', CHARACTER: 'STRING',
  DATETIME: 'TIMESTAMP',
};
const NUMERIC_TYPES = new Set(['TINYINT', 'SMALLINT', 'INT', 'BIGINT', 'DECIMAL', 'DOUBLE', 'FLOAT']);

export function normalizeJdbcSplitField(field) {
  const name = String(field.engName || field.columnName || field.name || '');
  const type = String(field.columnType || field.type || '').trim();
  const base = type.toUpperCase().replace(/\([^)]*\)/g, '').replace(/\s+UNSIGNED\b/g, '').replace(/\s+/g, ' ').trim();
  const standardType = Object.hasOwn(TYPE_ALIASES, base) ? TYPE_ALIASES[base] : base;
  const supported = NUMERIC_TYPES.has(standardType) || ['STRING', 'DATE'].includes(standardType);
  // 当前动态分片器支持 DATE，不支持 TIMESTAMP；不能通过改名为 DATE 丢弃时间精度。
  const unsupportedReason = supported ? '' : standardType === 'TIMESTAMP'
    ? '当前 JDBC 执行端暂不支持日期时间类型分片'
    : '该类型不支持分片';
  return { name, type, standardType, supported, unsupportedReason };
}
