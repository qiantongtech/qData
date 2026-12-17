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
 * @file 字段类型转换校验
 * @description 字段映射用的常规类型兼容判断: 只给提醒, 不拦截提交; 识别不了的类型直接跳过, 宁可漏报不误报。
 * 组件拿不到数据库方言, 规则只按类型名与长度/精度判断。
 */

const KIND_LABELS = {
  string: "字符",
  integer: "整数",
  decimal: "小数",
  date: "日期",
  datetime: "日期时间",
  time: "时间",
  boolean: "布尔",
  binary: "二进制",
};

// 整数类型能容纳的十进制位数, 用于判断溢出
const INTEGER_DIGITS = [
  [/^(tinyint|int1)$/, 3],
  [/^(smallint|int2|smallserial)$/, 5],
  [/^mediumint$/, 7],
  [/^(int|integer|int4|serial)$/, 10],
  [/^(bigint|int8|bigserial|long)$/, 19],
];

/**
 * 解析字段类型; 长度/精度优先取类型文本里的括号, 其次取字段属性
 * @param {Object} field 字段 { type, length, scale }
 * @returns {Object|null} { kind, base, length, precision, scale, floating, digits }, 识别不了返回 null
 */
export function parseFieldType(field) {
  const text = String(field?.type || "").trim().toLowerCase();
  if (!text) return null;
  const base = text
    .replace(/\(.*?\)/g, "")
    .replace(/\b(unsigned|zerofill|signed)\b/g, "")
    .replace(/\s+with(out)?\s+(local\s+)?time\s+zone/g, "")
    .replace(/\s+/g, " ")
    .trim();
  const [, argA, argB] = text.match(/\((\d+)\s*(?:,\s*(\d+))?/) || [];
  const positive = (value) => {
    const num = Number(value);
    return Number.isFinite(num) && num > 0 ? num : null;
  };
  const size = positive(argA ?? field.length);
  const rawScale = argB ?? field.scale;
  // 区分「小数位为 0」与「不知道小数位」: Oracle INTEGER 的小数位是 0, 不带精度的 NUMBER 小数位为空
  const scaleKnown = rawScale !== undefined && rawScale !== null && rawScale !== "" && Number.isFinite(Number(rawScale));
  const scale = Number(rawScale) > 0 ? Number(rawScale) : 0;
  const result = (kind, extra = {}) => ({ kind, base, length: null, precision: null, scale: 0, scaleKnown: false, floating: false, digits: null, ...extra });

  // 后端已把各库布尔统一转成 TINYINT, 达梦/人大金仓 TINYINT 的长度是字节数 1, 不能按 tinyint(1) 当布尔
  if (/^(bool|boolean)$/.test(base) || (base === "bit" && (!size || size === 1))) {
    return result("boolean");
  }
  if (/^(tiny|medium|long)?blob$|binary|^bytea$|^(long )?raw$|^image$/.test(base)) {
    return result("binary");
  }
  if (/char|text|clob|^string$|^enum$|^set$|^uuid$/.test(base)) {
    // text/clob 等不限长类型 length 记为 null, 比较时视为无限长
    return result("string", { length: /text|clob|^string$/.test(base) ? null : size });
  }
  if (/^(datetime|datetime2|smalldatetime|timestamp|timestamptz)/.test(base)) return result("datetime");
  if (base === "date") return result("date");
  if (/^(time|timetz)$/.test(base)) return result("time");
  const intDigits = INTEGER_DIGITS.find(([pattern]) => pattern.test(base))?.[1];
  if (intDigits) return result("integer", { digits: intDigits });
  if (/^(float|float4|float8|double|double precision|real|binary_float|binary_double)$/.test(base)) {
    return result("decimal", { floating: true });
  }
  if (/^(decimal|numeric|number|dec|money)$/.test(base)) {
    // Oracle 不带精度的 NUMBER/INTEGER 只拿得到存储长度 22, 不是精度, 按精度未知处理
    const precision = base === "number" && argA === undefined && size === 22 ? null : size;
    if (base !== "money" && !scale) {
      // NUMBER(p,0) 按 p 位整数; 精度未知但小数位明确为 0(如 Oracle INTEGER) 按位数未知的整数
      if (precision) return result("integer", { digits: precision });
      if (scaleKnown) return result("integer");
    }
    return result("decimal", { precision, scale, scaleKnown });
  }
  return null;
}

const label = (type) => KIND_LABELS[type.kind];

/**
 * 同类/跨类转换规则: 返回 [级别, 文案] 列表; 级别 danger=不兼容, warning=提醒
 * @param {Object} from 来源类型
 * @param {Object} to 目标类型
 * @returns {Array<Array<String>>} 问题列表
 */
function compareTypes(from, to) {
  const pair = `${from.kind}>${to.kind}`;
  const issues = [];
  const incompatible = () => issues.push(["danger", `${label(from)}无法转为${label(to)}`]);

  // 写入字符列: 只在长度明显不够时提醒
  if (to.kind === "string") {
    if (from.kind === "string" && to.length && (!from.length || from.length > to.length)) {
      issues.push(["warning", `长度可能截断：${from.length || "不限"}→${to.length}`]);
    }
    if (from.kind === "datetime" && to.length && to.length < 19) issues.push(["warning", "长度不足以存放日期时间"]);
    if (from.kind === "date" && to.length && to.length < 10) issues.push(["warning", "长度不足以存放日期"]);
    if (from.kind === "binary") issues.push(["warning", "二进制转字符可能乱码"]);
    return issues;
  }

  if (from.kind === "string") {
    if (to.kind === "binary") incompatible();
    else issues.push(["warning", `需确保内容可转为${label(to)}`]);
    return issues;
  }

  switch (pair) {
    case "integer>integer":
      // 任一端位数未知(如 Oracle INTEGER)不比较
      if (from.digits && to.digits && from.digits > to.digits) issues.push(["warning", `可能溢出：${from.base}→${to.base}`]);
      break;
    case "integer>decimal":
      if (from.digits && to.precision && to.precision - to.scale < from.digits) issues.push(["warning", "整数位可能不足"]);
      break;
    case "integer>boolean":
      issues.push(["warning", "仅 0/1 可转为布尔"]);
      break;
    case "decimal>integer":
      issues.push(["warning", "小数部分会被截断"]);
      break;
    case "decimal>decimal":
      if (!from.floating && !to.floating) {
        // 小数位只在目标小数位明确时比较; 整数位要两端精度都已知
        if (to.scaleKnown && from.scale > to.scale) issues.push(["warning", `小数位丢失：${from.scale}→${to.scale}`]);
        if (from.precision && to.precision && from.precision - from.scale > to.precision - to.scale) {
          issues.push(["warning", "整数位可能不足"]);
        }
      }
      break;
    case "datetime>date":
      issues.push(["warning", "时间部分丢失"]);
      break;
    case "datetime>time":
      issues.push(["warning", "日期部分丢失"]);
      break;
    case "date>date":
    case "date>datetime":
    case "datetime>datetime":
    case "time>time":
    case "boolean>boolean":
    case "boolean>integer":
    case "boolean>decimal":
    case "binary>binary":
      break;
    default:
      incompatible();
  }
  return issues;
}

/**
 * 单个映射的转换校验
 * @param {Object} source 来源字段 { type, length, scale, nullable }
 * @param {Object} sink 目标字段, 结构同上
 * @returns {Object} { level: success|warning|danger|info, messages }; 有多条时最严重的排在最前
 */
export function checkConversion(source, sink) {
  const from = parseFieldType(source);
  const to = parseFieldType(sink);
  const issues = from && to ? compareTypes(from, to) : [];
  if (source?.nullable === true && sink?.nullable === false) {
    issues.push(["warning", "来源可空，目标非空"]);
  }
  const danger = issues.filter(([level]) => level === "danger").map(([, text]) => text);
  const warning = issues.filter(([level]) => level === "warning").map(([, text]) => text);
  if (danger.length) return { level: "danger", messages: [...danger, ...warning] };
  if (warning.length) return { level: "warning", messages: warning };
  if (!from || !to) return { level: "info", messages: ["未识别类型，未校验"] };
  return { level: "success", messages: ["正常"] };
}
