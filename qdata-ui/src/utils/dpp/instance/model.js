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

// 整库同步运行实例的展示口径: 列表、运行指标、分表指标、详情页共用同一份状态与格式化规则
import { formatDuration, formatFileSize } from "@/utils";

// 运行时长格式化统一走全局工具, 这里保留出口供页面复用
export { formatDuration };

// 同步方式页签: value 沿用任务侧 processType 口径 (2 批处理 1 流处理)
export const SYNC_MODE_TABS = [
  { label: "离线实例", value: "2" },
  { label: "实时实例", value: "1" },
];

export function isOffline(processType) {
  return String(processType) === SYNC_MODE_TABS[0].value;
}

// 执行方式: 只有离线实例由调度或补数触发, 实时实例固定人工启动
export const EXECUTION_MODE_OPTIONS = [
  { label: "手动执行", value: "MANUAL", elTagType: "info" },
  { label: "调度执行", value: "SCHEDULE", elTagType: "primary" },
  { label: "补数执行", value: "BACKFILL", elTagType: "warning" },
];

export const REALTIME_EXECUTION_LABEL = "实时同步（流式）";

// 状态行为判断收口到 dpp 公共 model.js, 统一按 dpp_task_current_status 字典值口径
export { isRunningStatus, isStoppableStatus } from "@/utils/dpp/model.js";

// 恢复任务要有保存点: 暂停时一定生成, 失败时视引擎是否留下保存点
export function canResume(row) {
  return (
    (row?.status === "PAUSED" || row?.status === "FAILED") && !!row?.savedPoint
  );
}

function hasValue(value) {
  return value !== null && value !== undefined && value !== "";
}

export function formatCount(value) {
  return hasValue(value) ? Number(value).toLocaleString("en-US") : "-";
}

/**
 * 计数带单位: 指标未回来时只显示占位, 不拼出「- 行」
 */
export function withUnit(value, unit) {
  return hasValue(value) ? `${formatCount(value)} ${unit}` : "-";
}

/**
 * 字节量走系统统一的 1024 进制换算; 0 与空值要分开, 0 是有效指标
 */
export function formatBytes(value) {
  if (!hasValue(value)) return "-";
  return Number(value) === 0 ? "0 B" : formatFileSize(value);
}

export function formatByteRate(value) {
  return hasValue(value) ? `${formatBytes(value)} / 秒` : "-";
}

/**
 * 行速率保留两位小数; 不足 0.01 的非零速率按原型显示「<0.01 行 / 秒」而不是 0.00
 */
export function formatRowRate(value) {
  if (!hasValue(value)) return "-";
  const rate = Number(value);
  if (rate === 0) return "0 行 / 秒";
  if (rate > 0 && rate < 0.01) return "<0.01 行 / 秒";
  return `${rate.toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} 行 / 秒`;
}

/**
 * 按单位选格式化口径: 行数、字节量、行速率、字节速率四种
 */
export function formatMetric(value, unit) {
  if (unit === "行") return withUnit(value, "行");
  if (unit === "行 / 秒") return formatRowRate(value);
  if (unit === "B / 秒") return formatByteRate(value);
  return formatBytes(value);
}

// 二次确认口径: 标题是操作名, 正文说清影响范围, 按钮文案与操作名一致
export const CONFIRM_TEXT = {
  retry: {
    title: "重新运行",
    confirmText: "确认运行",
    ask: (row) =>
      `重新运行将按当前任务配置创建新的运行实例（不覆盖 #${row.id} 历史记录，已提交到目标库的数据会保留），确定要重新运行任务「${row.name}」吗？`,
  },
  stop: {
    title: "终止运行",
    confirmText: "确认终止",
    ask: (row) =>
      `终止后已提交到目标库的数据会保留且不影响任务配置及后续调度，确定要终止正在运行的实例 #${row.id} 吗？`,
  },
  pause: {
    title: "暂停任务",
    confirmText: "确认暂停",
    ask: (row) =>
      `暂停将保存当前同步进度并停止采集（稍后可从保存点恢复），确定要暂停任务「${row.name}」吗？`,
  },
  resume: {
    title: "恢复任务",
    confirmText: "确认恢复",
    ask: (row) =>
      `恢复后将从已有保存点继续采集并持续同步新增数据，确定要恢复任务「${row.name}」吗？`,
  },
  forceStop: {
    title: "终止运行",
    confirmText: "确认终止",
    ask: (row) =>
      `终止后系统将立即结束运行且不保证保存同步进度，可能导致部分数据需要重新同步，确定终止运行任务「${row.name}」吗？`,
  },
};

// ---------------- 分表指标 ----------------

// 对照依据: 优先按任务表映射配对, 没有映射时退回两端唯一同名表
export const PAIR_METHOD = {
  MAPPING: "任务表映射",
  SAME_NAME: "唯一同名表对照",
  SOURCE_ONLY: "仅来源端指标",
  TARGET_ONLY: "仅目标端指标",
};

// 分表指标列: 每格主值一行、副值一行, side 指向配对结果的来源端或目标端,
// field / subField 直接是引擎明细的原始字段, 排序与展示共用这一份定义
export const TABLE_METRIC_COLUMNS = [
  {
    prop: "readRows",
    label: "读取量",
    side: "source",
    field: "processedRows",
    unit: "行",
    subField: "processedBytes",
    subUnit: "B",
  },
  {
    prop: "writeRows",
    label: "写入量（尝试）",
    side: "target",
    field: "processedRows",
    unit: "行",
    subField: "processedBytes",
    subUnit: "B",
  },
  {
    prop: "commitRows",
    label: "已提交量",
    side: "target",
    field: "committedRows",
    unit: "行",
    subField: "committedBytes",
    subUnit: "B",
  },
  {
    prop: "readRate",
    label: "读取速率",
    side: "source",
    field: "rowsPerSecond",
    unit: "行 / 秒",
    subField: "bytesPerSecond",
    subUnit: "B / 秒",
  },
  {
    prop: "writeRate",
    label: "写入速率",
    side: "target",
    field: "rowsPerSecond",
    unit: "行 / 秒",
    subField: "bytesPerSecond",
    subUnit: "B / 秒",
  },
];

/**
 * 取某一列的原始值, 副值传 sub=true
 * @param {Object} row 配对后的一行
 * @param {Object} column TABLE_METRIC_COLUMNS 中的一项
 * @param {Boolean} sub 是否取副值字段
 * @returns {Number|null} 原始值, 该端没有指标时返回 null
 */
export function metricValue(row, column, sub = false) {
  const endpoint = row[column.side];
  if (!endpoint) return null;
  const value = endpoint[sub ? column.subField : column.field];
  return value === undefined ? null : value;
}

// 去掉算子前缀, 只留 库.表 路径
function tablePath(table) {
  return String(table.operatorAndTable || "").replace(
    /^(?:Source|Sink)\[\d+\]\./i,
    ""
  );
}

function baseName(path) {
  return path.slice(path.lastIndexOf(".") + 1);
}

/**
 * 拆 库.表 路径供两行展示: 表名一行, 库名一行
 * @param {String} path 表路径
 * @returns {Object} { name, db }
 */
export function splitTablePath(path) {
  const text = String(path || "");
  const index = text.lastIndexOf(".");
  return { name: text.slice(index + 1), db: index < 0 ? "" : text.slice(0, index) };
}

/**
 * 解析分表指标快照: 兼容后端已解析成数组的情况, 空值与损坏的快照按无指标处理
 * @param {Object} row 实例数据
 * @returns {Object[]} 引擎原始明细 [{ side, operatorAndTable, ... }]
 */
function readTableMetrics(row) {
  const raw = row?.tableMetricsJson;
  if (Array.isArray(raw)) return raw;
  if (typeof raw === "string" && raw) {
    try {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) return parsed;
    } catch {
      return [];
    }
  }
  return [];
}

/**
 * 来源 / 目标表数: 列表接口只下发分表指标快照, 按两端去重后的表路径计数
 * @param {Object} row 实例列表行
 * @returns {{ source: Number, target: Number }} 两端表数
 */
export function tableCounts(row) {
  const tables = readTableMetrics(row);
  const countOf = (side) =>
    new Set(
      tables.filter((item) => item.side === side).map((item) => tablePath(item))
    ).size;
  return { source: countOf("SOURCE"), target: countOf("SINK") };
}

function groupBy(items, getKey) {
  const result = new Map();
  for (const item of items) {
    const key = getKey(item);
    if (!result.has(key)) result.set(key, []);
    result.get(key).push(item);
  }
  return result;
}

/**
 * 有历史配置时按确认的映射配对，缺少历史配置时按两端唯一同名表配对。
 * 配不上的表各自单独成行, 保证两端指标都不丢
 * @param {Object} payload { tables, tableMappings }
 * @returns {Object[]} [{ source, target, sourceName, targetName, method }]
 */
export function pairTableMetrics(payload) {
  const tables = Array.isArray(payload?.tables) ? payload.tables : [];
  const sources = tables.filter((item) => item?.side === "SOURCE");
  const targets = tables.filter((item) => item?.side === "SINK");
  const mappings = payload?.tableMappings;
  const rows = [];
  const used = new Set();

  function add(source, target, sourceName, targetName, method) {
    rows.push({ source, target, sourceName, targetName, method });
    if (source) used.add(source);
    if (target) used.add(target);
  }

  // 空数组表示后端已检查历史配置，但没有可确认的映射。
  if (Array.isArray(mappings)) {
    const bySource = groupBy(sources, tablePath);
    const byTarget = groupBy(targets, tablePath);
    const sourceLinks = groupBy(mappings, (item) => item.source);
    const targetLinks = groupBy(mappings, (item) => item.target);
    for (const mapping of mappings) {
      // 重复的映射留作独立行，保留两端原始指标。
      if (
        sourceLinks.get(mapping.source)?.length !== 1 ||
        targetLinks.get(mapping.target)?.length !== 1
      ) {
        continue;
      }
      const from = bySource.get(mapping.source) || [];
      const to = byTarget.get(mapping.target) || [];
      if (from.length <= 1 && to.length <= 1 && (from.length || to.length)) {
        add(from[0], to[0], mapping.source, mapping.target, PAIR_METHOD.MAPPING);
      }
    }
  } else {
    const bySource = groupBy(sources, (item) => baseName(tablePath(item)));
    const byTarget = groupBy(targets, (item) => baseName(tablePath(item)));
    for (const [name, from] of bySource) {
      const to = byTarget.get(name);
      if (name && from.length === 1 && to?.length === 1) {
        add(
          from[0],
          to[0],
          tablePath(from[0]),
          tablePath(to[0]),
          PAIR_METHOD.SAME_NAME
        );
      }
    }
  }

  for (const item of sources) {
    if (!used.has(item)) {
      add(item, null, tablePath(item), null, PAIR_METHOD.SOURCE_ONLY);
    }
  }
  for (const item of targets) {
    if (!used.has(item)) {
      add(null, item, null, tablePath(item), PAIR_METHOD.TARGET_ONLY);
    }
  }

  return rows;
}

/**
 * 对照依据提示: 只有真的用到了同名表兜底才提示, 按映射配对时不需要解释
 */
export function pairBasisText(rows) {
  return rows.some((row) => row.method === PAIR_METHOD.SAME_NAME)
    ? "按两端唯一同名表对照"
    : "";
}

/**
 * 配对结果摊成表格行: 每个指标列的主值与副值都先格式化成文本,
 * 缺端时是 '-' 而不是 null, 避免 qt-table 的空值占位与插槽内容重复渲染
 * @param {Object} payload { tables, tableMappings }
 * @returns {Object[]} 表格行, 原始两端明细仍挂在 source / target 上供排序取数
 */
export function buildTableMetricRows(payload) {
  return pairTableMetrics(payload).map((row, index) => {
    const view = {
      ...row,
      key: `${row.sourceName || "-"}>${row.targetName || "-"}#${index}`,
    };
    for (const column of TABLE_METRIC_COLUMNS) {
      view[column.prop] = formatMetric(metricValue(row, column), column.unit);
      view[`${column.prop}Sub`] = formatMetric(
        metricValue(row, column, true),
        column.subUnit
      );
    }
    return view;
  });
}
