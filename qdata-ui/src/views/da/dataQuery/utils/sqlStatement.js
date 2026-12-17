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
 * 数据查询工作台 SQL 语句工具（纯前端，无状态）
 */

/**
 * 按分号拆分 SQL，忽略字符串、标识符引号与注释中的分号。
 * @param {string} text 完整 SQL 文本
 * @returns {{ start: number, end: number, sql: string }[]} start/end 为原文中的偏移，sql 已去除首尾空白与末尾分号
 */
export function splitSqlStatements(text = "") {
  const statements = [];
  let segStart = 0;
  let i = 0;
  const len = text.length;

  const push = (from, to) => {
    const raw = text.slice(from, to);
    // 只有注释和空白的片段不算语句
    const meaningful = stripComments(raw).trim();
    if (!meaningful) return;
    const s = skipLeadingComments(text, from, to);
    let e = to;
    while (e > s && /\s/.test(text[e - 1])) e--;
    statements.push({ start: s, end: e, sql: text.slice(s, e).trim() });
  };

  while (i < len) {
    const ch = text[i];
    const next = text[i + 1];
    if (ch === "-" && next === "-") {
      const nl = text.indexOf("\n", i);
      i = nl < 0 ? len : nl + 1;
      continue;
    }
    if (ch === "/" && next === "*") {
      const close = text.indexOf("*/", i + 2);
      i = close < 0 ? len : close + 2;
      continue;
    }
    if (ch === "'" || ch === '"' || ch === "`") {
      i++;
      while (i < len) {
        if (text[i] === ch) {
          // 连续两个引号视为转义
          if (text[i + 1] === ch) {
            i += 2;
            continue;
          }
          break;
        }
        if (text[i] === "\\" && ch === "'") i++;
        i++;
      }
      i++;
      continue;
    }
    if (ch === ";") {
      push(segStart, i);
      segStart = i + 1;
    }
    i++;
  }
  push(segStart, len);
  return statements;
}

/** 跳过语句开头的空白与注释，使语句起点落在第一个有效字符上 */
function skipLeadingComments(text, from, to) {
  let i = from;
  while (i < to) {
    if (/\s/.test(text[i])) {
      i++;
    } else if (text[i] === "-" && text[i + 1] === "-") {
      const nl = text.indexOf("\n", i);
      i = nl < 0 || nl > to ? to : nl + 1;
    } else if (text[i] === "/" && text[i + 1] === "*") {
      const close = text.indexOf("*/", i + 2);
      i = close < 0 || close > to ? to : close + 2;
    } else {
      break;
    }
  }
  return i;
}

/** 去除 SQL 中的行注释与块注释（用于判断是否为空语句） */
export function stripComments(sql = "") {
  return sql.replace(/\/\*[\s\S]*?\*\//g, "").replace(/--[^\n]*/g, "");
}

/** 去掉语句末尾分号，后端分页查询会把 SQL 包装为子查询 */
export function normalizeStatement(sql = "") {
  const result = sql.trim().replace(/;+\s*$/, "").trim();
  // 末行若是行注释，补换行，避免后端包装子查询时右括号被注释掉
  const lastLine = result.slice(result.lastIndexOf("\n") + 1);
  return lastLine.includes("--") ? `${result}\n` : result;
}

/**
 * 找到光标所在的语句；光标处于两条语句之间时取前一条。
 * @param {string} text
 * @param {number} offset 光标偏移
 */
export function getStatementAtOffset(text, offset) {
  const list = splitSqlStatements(text);
  if (!list.length) return null;
  let hit = null;
  for (const item of list) {
    if (offset >= item.start && offset <= item.end + 1) return item;
    if (item.start <= offset) hit = item;
  }
  return hit || list[0];
}

/** 生成用于日志 / 页签展示的单行摘要 */
export function summarizeSql(sql = "", max = 80) {
  const oneLine = stripComments(sql).replace(/\s+/g, " ").trim();
  return oneLine.length > max ? `${oneLine.slice(0, max)}…` : oneLine;
}
