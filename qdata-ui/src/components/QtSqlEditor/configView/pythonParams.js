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

// 面板按需挂载，运行参数跟随编辑标签保存。节点外层字段为 DS 已保存的值。
export function pythonRuntime(node = {}) {
  const params = node.taskParams || {};
  return {
    taskPriority: node.priority || params.taskPriority || "MEDIUM",
    failRetryTimes: Number(node.failRetryTimes ?? params.failRetryTimes ?? 0),
    failRetryInterval: Number(node.failRetryInterval ?? params.failRetryInterval ?? 1),
    delayTime: Number(node.delayTime ?? params.delayTime ?? 0),
    localParams: params.localParams || [],
    scriptArgs: params.scriptArgs || [],
  };
}

export function validParamName(name) {
  return typeof name === "string" && /^[A-Za-z_][A-Za-z0-9_]{0,63}$/.test(name) && !/^(bizdate|system)$/i.test(name);
}

function validDate(value) {
  if (!/^[1-9]\d{7}$/.test(value)) return false;
  const day = value.slice(0, 4) + "-" + value.slice(4, 6) + "-" + value.slice(6);
  const date = new Date(day);
  return !Number.isNaN(date.getTime()) && date.toISOString().startsWith(day);
}

export function validPythonValue({ type, value }) {
  if (typeof value !== "string") return false;
  if (type === "BIZDATE") return ["PREVIOUS_DAY", "TODAY"].includes(value) || validDate(value);
  if (type === "DATE") return validDate(value);
  if (type === "INTEGER") {
    return /^-?(0|[1-9]\d{0,9})$/.test(value) && Number(value) >= -2147483648 && Number(value) <= 2147483647;
  }
  return type === "STRING" && /^[A-Za-z0-9_.-]{1,128}$/.test(value);
}

export function matchesSchedule(row, param) {
  return row.type === "VARCHAR" || row.type === param.type || (row.type === "DATE" && param.type === "BIZDATE");
}

export function scriptArgOptions(schedule, localParams) {
  return {
    SCHEDULE: schedule.map((row) => row.name).filter(Boolean),
    INPUT: localParams.filter((row) => row.direct === "IN").map((row) => row.prop).filter(Boolean),
  };
}

export function pythonParamError(runtime, rows, t) {
  const numbers = [runtime.failRetryTimes, runtime.failRetryInterval, runtime.delayTime];
  if (numbers.some((n) => !Number.isInteger(n) || n < 0 || n > 2147483647)) {
    return t("dpp.python.invalidRuntime");
  }
  const names = new Set();
  for (const row of rows) {
    const name = row.name.toLowerCase();
    if (row.type === "BIZDATE" ? row.name !== "bizdate" : !validParamName(row.name)) {
      return t("dpp.python.invalidName");
    }
    if (names.has(name)) return t("dpp.python.duplicate", { name: row.name });
    if (!validPythonValue(row)) return t("dpp.python.invalidValue", { name: row.name });
    names.add(name);
  }
  for (const row of runtime.localParams) {
    if (!validParamName(row.prop)) return t("dpp.python.invalidName");
    const name = row.prop.toLowerCase();
    if (names.has(name)) return t("dpp.python.duplicate", { name: row.prop });
    names.add(name);
    const error = t("dpp.python.nodeInvalid", { name: row.prop });
    if (!["INTEGER", "DATE", "VARCHAR"].includes(row.type)) return error;
    if (row.direct === "OUT") {
      if (row.value || row.source) return error;
    } else if (row.direct !== "IN") {
      return error;
    } else if (row.source === "SCHEDULE") {
      if (!rows.some((item) => item.name === row.value && matchesSchedule(row, item))) return error;
    } else if (row.source === "UPSTREAM") {
      return t("dpp.python.upstreamTip");
    } else if ((row.source && row.source !== "CONSTANT") ||
      !validPythonValue({ type: row.type === "VARCHAR" ? "STRING" : row.type, value: row.value })) {
      return error;
    }
  }
  const options = scriptArgOptions(rows, runtime.localParams);
  for (const [index, arg] of (runtime.scriptArgs || []).entries()) {
    if (typeof arg.value !== "string" || arg.value.includes("\0") ||
        (arg.source !== "CONSTANT" && !options[arg.source]?.includes(arg.value))) {
      return t("dpp.python.invalidArg", { index: index + 1 });
    }
  }
  return "";
}
