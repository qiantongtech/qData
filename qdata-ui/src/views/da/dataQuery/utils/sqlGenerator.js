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

/**
 * 数据查询工作台：根据库表元数据生成常用 SQL（纯前端）
 *
 * 字段元数据取自 /da/dataSource/columnsAsAssetColumnList：
 * { columnName, columnType, columnLength, columnScale, nullableFlag, pkFlag, defaultValue, columnComment }
 */

const NUMERIC_TYPE = /int|number|numeric|decimal|float|double|real|money|serial|bit/i;
const DATETIME_TYPE = /date|time/i;
const SIZED_TYPE = /char|binary|decimal|numeric|number|float|double/i;

const isYes = (flag) => flag === true || String(flag) === "1" || String(flag).toUpperCase() === "Y";

/**
 * 生成带库/模式前缀的表名，规则与原树组件右键 SELECT 保持一致。
 * @param {object} ds 数据源节点数据 { datasourceType, dbname, sid, catalogName }
 * @param {string} tableName
 */
export function qualifyTableName(ds = {}, tableName = "") {
  const { datasourceType: type, dbname, sid, catalogName } = ds;
  if (["Kingbase8", "SQL_Server", "SQL_Server2008", "PostgreSQL", "DB2"].includes(type)) {
    return dbname ? `${dbname}.${sid}.${tableName}` : tableName;
  }
  if (type === "OSCAR") {
    return dbname ? `${sid}.${tableName}` : tableName;
  }
  if (type === "StarRocks") {
    if (catalogName) return `${catalogName}.${dbname}.${tableName}`;
    return dbname ? `${dbname}.${tableName}` : tableName;
  }
  return dbname ? `${dbname}.${tableName}` : tableName;
}

/** 字段类型展示：VARCHAR(50)、DECIMAL(18,2) */
export function formatColumnType(col = {}) {
  const type = col.columnType || "";
  if (!type) return "";
  if (type.includes("(") || !SIZED_TYPE.test(type) || !col.columnLength) return type;
  return col.columnScale ? `${type}(${col.columnLength},${col.columnScale})` : `${type}(${col.columnLength})`;
}

/** 按字段类型给出可直接修改的占位值 */
function placeholder(col) {
  const type = col.columnType || "";
  if (NUMERIC_TYPE.test(type)) return "0";
  if (DATETIME_TYPE.test(type)) return "CURRENT_TIMESTAMP";
  return "''";
}

function columnNote(col) {
  return [formatColumnType(col), col.columnComment].filter(Boolean).join(" ");
}

/** 多行列表，每行末尾带字段说明注释（逗号放在注释前） */
function listWithNotes(items, indent = "  ") {
  return items
    .map(({ text, note }, i) => {
      const comma = i < items.length - 1 ? "," : "";
      return `${indent}${text}${comma}${note ? ` -- ${note}` : ""}`;
    })
    .join("\n");
}

function whereClause(columns) {
  const pks = columns.filter((c) => isYes(c.pkFlag));
  const keys = pks.length ? pks : columns.slice(0, 1);
  const tip = pks.length ? "" : "-- 未识别到主键，请确认 WHERE 条件\n";
  return `${tip}WHERE ${keys.map((c) => `${c.columnName} = ${placeholder(c)}`).join("\n  AND ")}`;
}

export function buildSelectSql(table, columns = []) {
  const fields = columns.length ? `\n${listWithNotes(columns.map((c) => ({ text: c.columnName })))}\n` : " * ";
  return `SELECT${fields}FROM ${table};`;
}

/** 预览数据不拼 LIMIT（各库方言不同），由后端分页控制条数 */
export function buildPreviewSql(table) {
  return `SELECT * FROM ${table};`;
}

export function buildCountSql(table) {
  return `SELECT COUNT(*) AS total FROM ${table};`;
}

export function buildInsertSql(table, columns = []) {
  if (!columns.length) return `INSERT INTO ${table} VALUES ();`;
  const names = listWithNotes(columns.map((c) => ({ text: c.columnName })));
  const values = listWithNotes(columns.map((c) => ({ text: placeholder(c), note: `${c.columnName} ${columnNote(c)}`.trim() })));
  return `INSERT INTO ${table} (\n${names}\n) VALUES (\n${values}\n);`;
}

export function buildUpdateSql(table, columns = []) {
  if (!columns.length) return `UPDATE ${table}\nSET column = value\nWHERE condition;`;
  const pkNames = columns.filter((c) => isYes(c.pkFlag)).map((c) => c.columnName);
  const setCols = columns.filter((c) => !pkNames.includes(c.columnName));
  const sets = listWithNotes((setCols.length ? setCols : columns).map((c) => ({ text: `${c.columnName} = ${placeholder(c)}`, note: columnNote(c) })));
  return `UPDATE ${table}\nSET\n${sets}\n${whereClause(columns)};`;
}

export function buildDeleteSql(table, columns = []) {
  if (!columns.length) return `DELETE FROM ${table}\nWHERE condition;`;
  return `DELETE FROM ${table}\n${whereClause(columns)};`;
}

/** 根据字段元数据生成参考建表语句，类型以源库为准 */
export function buildDdlSql(table, columns = []) {
  const defs = columns.map((c) => {
    const parts = [c.columnName, formatColumnType(c) || "VARCHAR(255)"];
    if (c.nullableFlag !== undefined && c.nullableFlag !== null && !isYes(c.nullableFlag)) parts.push("NOT NULL");
    if (c.defaultValue !== undefined && c.defaultValue !== null && c.defaultValue !== "") parts.push(`DEFAULT ${c.defaultValue}`);
    return { text: parts.join(" "), note: c.columnComment || "" };
  });
  const pks = columns.filter((c) => isYes(c.pkFlag)).map((c) => c.columnName);
  if (pks.length) defs.push({ text: `PRIMARY KEY (${pks.join(", ")})` });
  return `-- 根据字段元数据生成，仅供参考，类型与语法以源库为准\nCREATE TABLE ${table} (\n${listWithNotes(defs)}\n);`;
}
