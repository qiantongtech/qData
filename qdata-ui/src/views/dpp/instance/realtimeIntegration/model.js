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

// 实时同步运行实例的展示口径: 列表、运行指标、详情页共用同一份状态与格式化规则

// 执行方式: 实时实例固定按流式同步, 接口不下发该字段
export const EXECUTION_MODE_LABEL = "实时同步（流式）";

// 日志弹窗头部展示项: 与运行指标弹窗的基本信息口径保持一致
export const REALTIME_LOG_HEADER_ITEMS = [
  { label: "任务名称", key: "name" },
  { label: "执行状态", slot: "statusSlot" },
  { label: "执行方式", value: EXECUTION_MODE_LABEL },
  { label: "启动时间", key: "startTime" },
  { label: "运行时长", key: "runDuration" },
];

// 通用状态判断与格式化收口在上级 model.js, 这里转出口保持页面引用路径不变
export {
  formatCount,
  formatDuration,
  isRunningStatus,
  isStoppableStatus,
} from "@/utils/dpp/model.js";

// 条数速率按接口原值带单位展示, 不做换算
export function formatRate(value, unit) {
  return value === null || value === undefined || value === ""
    ? "-"
    : `${value} ${unit}`;
}
