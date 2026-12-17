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

// 运行实例的公共展示口径: 状态判断与通用格式化规则只留这一份,
// 离线/实时实例各自差异化的状态集合与指标口径仍留在各自目录的 model.js 中

import { formatDuration } from "@/utils";

// 运行时长格式化统一走全局工具, 这里保留出口供任务侧复用
export { formatDuration };

// 行为判断只看字典值
export function isRunningStatus(status) {
  return String(status) === "running";
}

// 强制停止对运行中与已暂停都可用, 已终止或已失败的实例没有可停的进程
export function isStoppableStatus(status) {
  return ["running", "pause"].includes(String(status));
}

export function instanceStatus(row) {
  return row.currentStatus || "idle";
}

// 实例列表的操作列同时接收后端状态码和模拟数据的状态名。
const runStatusAliases = {
  0: "starting", 12: "starting", 14: "starting", 17: "starting", waiting: "starting",
  1: "running", 3: "pause", paused: "pause",
  5: "stopped", 9: "stopped", canceled: "stopped",
  6: "failed", 7: "success", finished: "success", not_run: "idle",
};

export function syncRunStatus(row) {
  const status = String(row.currentStatus || (row.status ?? "")).toLowerCase();
  return runStatusAliases[status] || status;
}

export function canStartSyncInstance(row) {
  return Boolean(row.id) && ["idle", "success", "failed", "stopped"].includes(syncRunStatus(row));
}

export function instanceMetricValues(instance) {
  return {
    rows: { read: instance.receivedCount, write: instance.writeCount },
    bytes: { read: instance.receivedBytes, write: instance.writeBytes },
    rate: { read: instance.receivedQps, write: instance.writeQps },
    flow: { read: instance.receivedBytesPerSecond, write: instance.writeBytesPerSecond },
  };
}

export function formatInstanceDuration(row) {
  if (row.duration) return row.duration;
  if (row.durationSeconds != null) return formatDuration(row.durationSeconds);
  const start = Date.parse(row.startTime?.replace(" ", "T"));
  const end = isRunningStatus(row.currentStatus || row.status)
    ? Date.now()
    : Date.parse(row.endTime?.replace(" ", "T"));
  return formatDuration((end - start) / 1000);
}

export function formatCount(value) {
  if (value === null || value === undefined) return "-";
  return Number(value).toLocaleString("en-US");
}
