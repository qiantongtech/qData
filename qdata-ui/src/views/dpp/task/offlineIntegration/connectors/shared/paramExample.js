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
 * 调度参数示例值计算: 以给定时间作为调度时间, 推算 DolphinScheduler 内置参数与 $[...] 时间表达式的取值。
 * 仅用于页面示例展示, 实际取值以调度运行时为准; 无法推算的表达式（如任务实例 ID）返回 null, 由调用方回退静态示例。
 */

const DAY_MS = 24 * 60 * 60 * 1000;

const pad = (value, length = 2) => String(value).padStart(length, "0");

/**
 * 按 DolphinScheduler 日期格式输出: 支持 yyyy / MM / dd / HH / mm / ss
 * @param {Date} date 时间
 * @param {string} format 格式
 * @returns {string}
 */
function formatDate(date, format) {
  const tokens = {
    yyyy: String(date.getFullYear()),
    MM: pad(date.getMonth() + 1),
    dd: pad(date.getDate()),
    HH: pad(date.getHours()),
    mm: pad(date.getMinutes()),
    ss: pad(date.getSeconds()),
  };
  return format.replace(/yyyy|MM|dd|HH|mm|ss/g, (token) => tokens[token]);
}

const addDays = (date, days) => new Date(date.getTime() + days * DAY_MS);

/**
 * 加减月份, 日超过目标月天数时取月末（与 Java Calendar.add 一致）
 * @param {Date} date 时间
 * @param {number} months 月数
 * @returns {Date}
 */
function addMonths(date, months) {
  const result = new Date(date.getTime());
  const day = result.getDate();
  result.setDate(1);
  result.setMonth(result.getMonth() + months);
  const lastDay = new Date(result.getFullYear(), result.getMonth() + 1, 0).getDate();
  result.setDate(Math.min(day, lastDay));
  return result;
}

/**
 * 周一为一周首日, 取 date 所在周（再偏移 weeks 周）的周一 / 周日
 * @param {Date} date 时间
 * @param {number} weeks 周偏移
 * @param {boolean} last 是否取周日
 * @returns {Date}
 */
function weekEdge(date, weeks, last) {
  const mondayOffset = (date.getDay() + 6) % 7;
  const monday = addDays(date, -mondayOffset + weeks * 7);
  return last ? addDays(monday, 6) : monday;
}

/**
 * 取 date 所在月（再偏移 months 月）的首日 / 末日
 * @param {Date} date 时间
 * @param {number} months 月偏移
 * @param {boolean} last 是否取末日
 * @returns {Date}
 */
function monthEdge(date, months, last) {
  const first = new Date(date.getFullYear(), date.getMonth() + months, 1, date.getHours(), date.getMinutes(), date.getSeconds());
  return last ? new Date(first.getFullYear(), first.getMonth() + 1, 0, date.getHours(), date.getMinutes(), date.getSeconds()) : first;
}

/**
 * 年内周次: 一周首日可配置（1 到 7 表示周一到周日）, 首周至少含 4 天, 结果形如 2026-45
 * @param {Date} date 时间
 * @param {number} firstDay 一周首日
 * @returns {string}
 */
function yearWeek(date, firstDay = 1) {
  const startIndex = firstDay % 7; // JS getDay: 0 为周日
  const day = new Date(date.getFullYear(), date.getMonth(), date.getDate());
  const firstWeekStart = (year) => {
    const jan1 = new Date(year, 0, 1);
    const offset = (jan1.getDay() - startIndex + 7) % 7;
    const start = addDays(jan1, -offset);
    return 7 - offset >= 4 ? start : addDays(start, 7);
  };
  const year = day.getFullYear();
  let start = firstWeekStart(year);
  if (day < start) start = firstWeekStart(year - 1);
  const nextStart = firstWeekStart(year + 1);
  const week = day >= nextStart ? 1 : Math.floor(Math.round((day - start) / DAY_MS) / 7) + 1;
  return `${year}-${week}`;
}

/**
 * 解析尾部偏移量: -1 / +7 / -1/24 / +1/24/60, 单位为天
 * @param {string} text 偏移文本
 * @returns {number}
 */
function parseOffset(text) {
  const sign = text.startsWith("-") ? -1 : 1;
  const [head, ...divisors] = text.slice(1).split("/").map(Number);
  return sign * divisors.reduce((value, divisor) => value / divisor, head);
}

/**
 * 计算 $[...] 内部表达式
 * @param {string} body 表达式主体
 * @param {Date} base 调度时间
 * @returns {string|null}
 */
function evaluateTimeExpression(body, base) {
  const fn = body.match(/^(\w+)\((.*)\)$/);
  if (fn) {
    const [, name, rawArgs] = fn;
    const args = rawArgs.split(",").map((item) => item.trim());
    const format = args[0];
    const amount = Number(args[1] || 0);
    switch (name) {
      case "add_months":
        return formatDate(addMonths(base, amount), format);
      case "this_day":
        return formatDate(base, format);
      case "last_day":
        return formatDate(addDays(base, -1), format);
      case "week_first_day":
        return formatDate(weekEdge(base, amount, false), format);
      case "week_last_day":
        return formatDate(weekEdge(base, amount, true), format);
      case "month_first_day":
        return formatDate(monthEdge(base, amount, false), format);
      case "month_last_day":
        return formatDate(monthEdge(base, amount, true), format);
      case "year_week":
        return yearWeek(base, args[1] ? amount : 1);
      default:
        return null;
    }
  }
  const match = body.match(/^(.*?)([+-]\d+(?:\/\d+)*)?$/);
  if (!match || !/yyyy|MM|dd|HH|mm|ss/.test(match[1])) return null;
  const date = match[2] ? addDays(base, parseOffset(match[2])) : base;
  return formatDate(date, match[1]);
}

/**
 * 计算参数引用表达式的示例值
 * @param {string} expression 如 ${system.biz.date}、$[yyyy-MM-dd-1]
 * @param {Date} [base] 调度时间, 默认当前时间
 * @returns {string|null} 无法推算时返回 null
 */
export function evaluateParamExample(expression, base = new Date()) {
  const text = String(expression || "").trim();
  const system = text.match(/^\$\{system\.(biz\.date|biz\.curdate|datetime)\}$/);
  if (system) {
    if (system[1] === "biz.date") return formatDate(addDays(base, -1), "yyyyMMdd");
    if (system[1] === "biz.curdate") return formatDate(base, "yyyyMMdd");
    return formatDate(base, "yyyyMMddHHmmss");
  }
  const time = text.match(/^\$\[(.+)\]$/);
  return time ? evaluateTimeExpression(time[1], base) : null;
}

/**
 * 把文本里的参数引用替换为示例值, 用于「预计执行 SQL」预览
 * - ${system.*} / $[...]: 按 base 推算
 * - ${参数名}: 取任务全局参数的值, 值本身含参数引用时再推算一层
 * - 无法推算的引用保持原样, 并在 unresolved 中列出
 * @param {string} text 含参数引用的文本
 * @param {Object} [options]
 * @param {Array<{name: string, value: string, enabled?: boolean}>} [options.taskParams] 任务全局参数
 * @param {Date} [options.base] 调度时间, 默认当前时间
 * @returns {{text: string, unresolved: string[]}}
 */
export function resolveParamText(text, { taskParams = [], base = new Date() } = {}) {
  const values = new Map(
    taskParams
      .filter((item) => item && item.enabled !== false && String(item.name || "").trim())
      .map((item) => [String(item.name).trim(), String(item.value ?? "")])
  );
  const unresolved = new Set();
  const pattern = /\$\{([^}]+)\}|\$\[([^\]]+)\]/g;
  const resolve = (source, depth) =>
    String(source || "").replace(pattern, (whole, name) => {
      const builtin = evaluateParamExample(whole, base);
      if (builtin != null) return builtin;
      const key = name?.trim();
      if (key && values.has(key)) {
        return depth > 0 ? resolve(values.get(key), depth - 1) : values.get(key);
      }
      unresolved.add(whole);
      return whole;
    });
  return { text: resolve(text, 1), unresolved: [...unresolved] };
}
