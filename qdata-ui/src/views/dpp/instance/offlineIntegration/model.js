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

// 离线同步运行实例的展示口径: 列表、运行指标、详情页共用同一份状态与格式化规则

// 公共口径收口到上级 model.js, 这里转出口保持页面引用路径不变
import { formatCount, isRunningStatus } from "@/utils/dpp/model.js";

export { formatCount, isRunningStatus };

// 执行方式: 对应手动执行、调度触发与补数触发三种来源
export const EXECUTION_TYPE_OPTIONS = [
  { label: "手动执行", value: "MANUAL" },
  { label: "调度执行", value: "SCHEDULE" },
  { label: "补数执行", value: "BACKFILL" },
];

const KB = 1024;
const MB = KB * 1024;
const GB = MB * 1024;

/**
 * 数据量: GB 起步展示, 不足 1GB 退回 MB, 与原型「2.45 GB」一致
 */
export function formatBytes(value) {
  if (!value) return "0 B";
  if (value >= GB) return `${(value / GB).toFixed(2)} GB`;
  if (value >= MB) return `${(value / MB).toFixed(1)} MB`;
  if (value >= KB) return `${(value / KB).toFixed(1)} KB`;
  return `${value} B`;
}

export function formatRate(value) {
  return `${formatCount(value)} 行 / 秒`;
}

/**
 * 流量: 固定 MB / s, 与原型「24.5 MB / s」同一单位口径
 */
export function formatFlow(value) {
  if (!value) return "0 MB / s";
  return `${(value / MB).toFixed(1)} MB / s`;
}
