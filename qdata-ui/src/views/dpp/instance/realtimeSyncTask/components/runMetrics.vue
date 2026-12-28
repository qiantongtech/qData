<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="run-metrics" v-loading="loading">
    <div class="h2-title mb15">基本信息</div>
    <QtDescriptionsInfo
      :title="''"
      :column="3"
      :data="basic"
      :items="basicInfoItems"
      :border="true"
      class="basicInfo mb15"
    >
      <!-- 实例名称: 名称可能很长, 单行省略, 悬浮看全称 -->
      <template #name>
        <span :title="basic.name">{{ basic.name || "-" }}</span>
      </template>

      <!-- 执行状态: 与列表页同款 StatusTag, 状态值按实例口径换算成字典键 -->
      <template #status>
        <StatusTag v-if="statusKey" :status="statusKey" />
        <span v-else>-</span>
      </template>

      <!-- 执行方式: 离线实例由调度或补数触发, 实时实例没有该字段 -->
      <template #execution>
        <qt-dict-tag
          v-if="basic.commandType != null"
          :options="dpp_etl_task_instance_command_type"
          :value="basic.commandType"
        />
        <span v-else>-</span>
      </template>
    </QtDescriptionsInfo>

    <div class="h2-title mb15">整库处理量</div>
    <div class="mb15">
      <qt-table ref="volumeTableRef" v-bind="volumeTableStore" />
    </div>

    <div class="h2-title mb15">处理速率</div>
    <div class="mb15">
      <qt-table ref="rateTableRef" v-bind="rateTableStore" />
    </div>

    <div class="h2-title mb15">运行情况</div>
    <QtDescriptionsInfo
      :title="''"
      :column="3"
      :data="metrics"
      :items="runtimeItems"
      :border="true"
      class="basicInfo mb15"
    />

    <div class="metrics-header mb15">
      <div class="h2-title">分表指标</div>
      <el-input
        v-model="keyword"
        class="metrics-search"
        placeholder="搜索来源表或目标表"
        prefix-icon="Search"
        clearable
        @input="handleSearch"
      />
    </div>

    <qt-table ref="tableRef" v-bind="tableStore">
      <!-- 来源表 / 目标表: 表名一行, 库名一行 -->
      <template #sourceName="{ row }">
        <div v-if="row.sourceName" class="table-cell">
          <span class="text-ellipsis" :title="row.sourceName">
            {{ splitTablePath(row.sourceName).name }}
          </span>
          <span class="text-ellipsis table-cell__sub" :title="row.sourceName">
            {{ splitTablePath(row.sourceName).db }}
          </span>
        </div>
        <span v-else>-</span>
      </template>

      <template #targetName="{ row }">
        <div v-if="row.targetName" class="table-cell">
          <span class="text-ellipsis" :title="row.targetName">
            {{ splitTablePath(row.targetName).name }}
          </span>
          <span class="text-ellipsis table-cell__sub" :title="row.targetName">
            {{ splitTablePath(row.targetName).db }}
          </span>
        </div>
        <span v-else>-</span>
      </template>

      <!-- 指标: 主值行数/行速率, 副值字节量/字节速率 -->
      <template #metric="{ row, column_data }">
        <div class="table-cell">
          <span>{{ row[column_data.prop] }}</span>
          <span class="table-cell__sub">
            {{ row[`${column_data.prop}Sub`] }}
          </span>
        </div>
      </template>
    </qt-table>
  </div>
</template>

<script setup name="RealtimeSyncTaskRunMetrics">
/**
 * 整库同步运行实例的运行指标: 基本信息取实例详情(实时实例的指标接口只给指标,
 * 名称/启动时间另取一次详情), 汇总取实例详情的 committed 指标, 分表取
 * tableMetricsJson 快照; 运行中按 3 秒轮询。
 */
import { computed, getCurrentInstance, reactive, ref, watch } from "vue";
import {
  getSynchronizeInstance,
  getSynchronizeInstanceMetrics,
} from "@/api/dpp/instance/synchronize.js";
import { formatFileSize } from "@/utils";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { syncRunStatus } from "@/utils/dpp/model.js";
import { formatDuration, isOffline, pairTableMetrics, splitTablePath } from "@/utils/dpp/instance/model.js";

const props = defineProps({
  instanceId: { type: [String, Number], default: "" },
  status: { type: String, default: "" },
  // 整库实时实例固定 processType=1, 取整库指标汇总(实时分支)
  processType: { type: String, default: "1" },
});

const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type"
);

const REFRESH_INTERVAL = 3000;
// 实例详情返回的是状态码(1 运行中), 列表传进来的是字典值(running), 两种口径都要认
const RUNNING_STATUSES = ["1", "running"];

const loading = ref(false);
const metrics = ref({});
// 基本信息: 名称/启动时间/执行方式随实例固定, 执行状态与运行时长跟着轮询走
const basic = ref({});
const tableRef = ref(null);
const volumeTableRef = ref(null);
const rateTableRef = ref(null);
const tableRows = ref([]);
const keyword = ref("");
const loaded = ref(false);
let timer = null;

const isRunning = (status) => RUNNING_STATUSES.includes(String(status));

const hasValue = (value) =>
  value !== null && value !== undefined && value !== "";

function formatCount(value) {
  return hasValue(value) ? Number(value).toLocaleString("en-US") : "-";
}

function withUnit(value, unit) {
  return hasValue(value) ? `${formatCount(value)} ${unit}` : "-";
}

// 字节量走系统统一的 1024 进制换算, 0 是有效指标不能当空值
function formatBytes(value) {
  if (!hasValue(value)) return "-";
  return Number(value) === 0 ? "0 B" : formatFileSize(value);
}

function formatRowRate(value) {
  if (!hasValue(value)) return "-";
  const rate = Number(value);
  if (rate === 0) return "0 行 / 秒";
  if (rate > 0 && rate < 0.01) return "<0.01 行 / 秒";
  return `${rate.toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} 行 / 秒`;
}

function formatByteRate(value) {
  return hasValue(value) ? `${formatBytes(value)} / 秒` : "-";
}

function formatMetric(value, unit) {
  if (unit === "行") return withUnit(value, "行");
  if (unit === "行 / 秒") return formatRowRate(value);
  if (unit === "字节 / 秒") return formatByteRate(value);
  return formatBytes(value);
}

// ---------------- 基本信息 ----------------

// 状态值优先取轮询中的指标响应, 其次基础信息, 最后用列表传入的状态
const statusValue = computed(
  () =>
    metrics.value.currentStatus ??
    metrics.value.status ??
    basic.value.currentStatus ??
    props.status
);

// StatusTag 只认字典键, 状态码需要先换算(1 -> running)
const statusKey = computed(() => {
  const status = statusValue.value;
  return status === null || status === undefined || status === ""
    ? ""
    : syncRunStatus({ currentStatus: status });
});

// 运行时长: 接口给了 duration 直接用, 否则按起止时间推算, 运行中算到当前时刻
function durationText() {
  const row = basic.value;
  if (row.duration) return row.duration;
  if (hasValue(row.durationSeconds)) return formatDuration(row.durationSeconds);
  const start = Date.parse(String(row.startTime || "").replace(" ", "T"));
  if (!Number.isFinite(start)) return "-";
  const end = isRunning(statusValue.value)
    ? Date.now()
    : Date.parse(String(row.endTime || "").replace(" ", "T"));
  return Number.isFinite(end) ? formatDuration((end - start) / 1000) : "-";
}

// 一行三项; 名称超长时单行省略, 悬浮看全称
const basicInfoItems = computed(() => [
  { label: "实例名称", slot: "name" },
  { label: "执行状态", slot: "status" },
  { label: "执行方式", slot: "execution" },
  // 负责人: 姓名与联系电话并排展示, 缺失的一项自动省略
  {
    label: "负责人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.personChargeName, data.contactNumber),
  },
  { label: "启动时间", key: "startTime" },
  { label: "运行时长", formatter: () => durationText() },
]);

// ---------------- 分表指标 ----------------

// 列定义: side 指向配对后的来源端或目标端, field / subField 是引擎明细的原始字段,
// 排序与展示共用这一份定义
const METRIC_COLUMNS = [
  {
    prop: "readRows",
    label: "读取量",
    side: "source",
    field: "processedRows",
    unit: "行",
    subField: "processedBytes",
    subUnit: "字节",
  },
  {
    prop: "writeRows",
    label: "写入量（尝试）",
    side: "target",
    field: "processedRows",
    unit: "行",
    subField: "processedBytes",
    subUnit: "字节",
  },
  {
    prop: "commitRows",
    label: "已提交量",
    side: "target",
    field: "committedRows",
    unit: "行",
    subField: "committedBytes",
    subUnit: "字节",
  },
  {
    prop: "readRate",
    label: "读取速率",
    side: "source",
    field: "rowsPerSecond",
    unit: "行 / 秒",
    subField: "bytesPerSecond",
    subUnit: "字节 / 秒",
  },
  {
    prop: "writeRate",
    label: "写入速率",
    side: "target",
    field: "rowsPerSecond",
    unit: "行 / 秒",
    subField: "bytesPerSecond",
    subUnit: "字节 / 秒",
  },
];

/**
 * 实例详情里的分表指标是 JSON 数组字符串, 兼容后端已解析成数组的情况;
 * 老数据没有快照时退回 metrics 里直接下发的两端明细
 * @param {Object} payload 实例指标
 * @returns {Object[]} 引擎原始明细 [{ side, operatorAndTable, processedRows, ... }]
 */
function readTableMetrics(payload) {
  const raw = payload?.tableMetricsJson;
  if (Array.isArray(raw)) return raw;
  if (typeof raw === "string" && raw) {
    try {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) return parsed;
    } catch {
      // 快照损坏时退回旧字段, 不影响汇总指标展示
    }
  }
  return Array.isArray(payload?.tables) ? payload.tables : [];
}

/**
 * 取某一列的原始值, 副值传 sub=true
 * @param {Object} row 配对后的一行
 * @param {Object} column METRIC_COLUMNS 中的一项
 * @param {Boolean} sub 是否取副值字段
 * @returns {Number|null} 原始值, 该端没有指标时返回 null
 */
function metricValue(row, column, sub = false) {
  const endpoint = row[column.side];
  if (!endpoint) return null;
  const value = endpoint[sub ? column.subField : column.field];
  return value === undefined ? null : value;
}

/**
 * 明细摊成表格行: 每个指标列的主值与副值都先格式化成文本,
 * 缺端时是 '-' 而不是 null, 原始两端明细仍挂在 source / target 上供排序取数
 * @param {Object[]} tables 引擎原始明细
 * @returns {Object[]} 表格行
 */
function buildTableRows(tables, tableMappings) {
  return pairTableMetrics({ tables, tableMappings }).map((row, index) => {
    const view = {
      ...row,
      key: `${row.sourceName || "-"}>${row.targetName || "-"}#${index}`,
    };
    for (const column of METRIC_COLUMNS) {
      view[column.prop] = formatMetric(metricValue(row, column), column.unit);
      view[`${column.prop}Sub`] = formatMetric(
        metricValue(row, column, true),
        column.subUnit
      );
    }
    return view;
  });
}

// 明细一次取全, 搜索与排序都在前端做, 分页交给 qt-table 切片
const tableStore = reactive({
  config: {
    initResquest: false,
    autoPagination: true,
    sort: true,
    table: {
      rowKey: "key",
      size: "small",
      defaultSort: { prop: "readRows", order: "descending" },
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    {
      label: "来源表",
      slot: "sourceName",
      minWidth: 200,
      align: "left",
      sortable: "custom",
      sortableKey: "sourceName",
    },
    {
      label: "目标表",
      slot: "targetName",
      minWidth: 200,
      align: "left",
      sortable: "custom",
      sortableKey: "targetName",
    },
    ...METRIC_COLUMNS.map((column) => ({
      label: column.label,
      prop: column.prop,
      slot: "metric",
      minWidth: 150,
      align: "left",
      sortable: "custom",
    })),
  ],
  func: (params) => Promise.resolve({ data: { rows: selectRows(params) } }),
});

/**
 * 按关键字过滤再排序; 缺端的行恒排在最后, 不随升降序翻到最前
 * @param {Object} params qt-table 传入的查询参数
 * @returns {Object[]} 当前应展示的全部行
 */
function selectRows({ orderByColumn, isAsc }) {
  const text = keyword.value.trim().toLowerCase();
  const filtered = text
    ? tableRows.value.filter(
        (row) =>
          String(row.sourceName || "")
            .toLowerCase()
            .includes(text) ||
          String(row.targetName || "")
            .toLowerCase()
            .includes(text)
      )
    : tableRows.value;

  const column = METRIC_COLUMNS.find((item) => item.prop === orderByColumn);
  const valueOf = (row) =>
    column ? metricValue(row, column) : row[orderByColumn];
  const factor = isAsc === "ascending" ? 1 : -1;

  return [...filtered].sort((a, b) => {
    const av = valueOf(a);
    const bv = valueOf(b);
    const aMissing = av === null || av === undefined || av === "";
    const bMissing = bv === null || bv === undefined || bv === "";
    if (aMissing || bMissing) {
      return aMissing && bMissing ? 0 : aMissing ? 1 : -1;
    }
    if (av === bv) return 0;
    return av > bv ? factor : -factor;
  });
}

function handleSearch() {
  tableRef.value?.resetQuery();
}

// ---------------- 汇总指标 ----------------

// 整库处理量: 行数 / 字节数各成一行, 读取 / 写入（尝试）/ 已提交各成一列
const volumeRows = computed(() => {
  const row = metrics.value;
  return [
    {
      label: "处理行数",
      read: withUnit(row.receivedCount, "行"),
      write: withUnit(row.writeCount, "行"),
      committed: withUnit(row.committedCount, "行"),
    },
    {
      label: "处理字节数",
      read: formatBytes(row.receivedBytes),
      write: formatBytes(row.writeBytes),
      committed: formatBytes(row.committedBytes),
    },
  ];
});

// 处理速率: 行速率 / 字节速率各成一行, 三列与处理量对齐
const rateRows = computed(() => {
  const row = metrics.value;
  return [
    {
      label: "行速率",
      read: formatRowRate(row.receivedQps),
      write: formatRowRate(row.writeQps),
      committed: formatRowRate(row.committedQps),
    },
    {
      label: "字节速率",
      read: formatByteRate(row.receivedBytesPerSecond),
      write: formatByteRate(row.writeBytesPerSecond),
      committed: formatByteRate(row.committedBytesPerSecond),
    },
  ];
});

// 汇总表固定两行, 不分页不排序, 指标更新后手动调 getList 刷新
const SUMMARY_TABLE_CONFIG = {
  notPagination: true,
  table: { rowKey: "label", stripe: true, size: "small", fit: true },
};

const SUMMARY_COLUMNS = [
  { label: "指标项", prop: "label", minWidth: 120, align: "left" },
  { label: "读取", prop: "read", minWidth: 140, align: "left" },
  { label: "写入（尝试）", prop: "write", minWidth: 140, align: "left" },
  { label: "已提交", prop: "committed", minWidth: 140, align: "left" },
];

const volumeTableStore = reactive({
  config: SUMMARY_TABLE_CONFIG,
  columns: SUMMARY_COLUMNS,
  func: () => Promise.resolve({ data: volumeRows.value }),
});

const rateTableStore = reactive({
  config: SUMMARY_TABLE_CONFIG,
  columns: SUMMARY_COLUMNS,
  func: () => Promise.resolve({ data: rateRows.value }),
});

// 运行情况只有一项, span 撑满一行, 不留下空单元格
const runtimeItems = computed(() => [
  {
    label: "中间队列积压条数",
    value: formatCount(metrics.value.intermediateQueueSize),
    span: 3,
    unit: "条",
  },
]);

// ---------------- 取数与轮询 ----------------

function stopTimer() {
  if (timer) {
    clearTimeout(timer);
    timer = null;
  }
}

/**
 * 拉一次实例指标: 汇总与分表同源, 避免两块指标时间点不一致
 * @param {String} id 实例 id
 * @param {String} processType 同步方式
 * @returns {Promise<Object>} 实例指标
 */
async function load(id, processType) {
  if (!loaded.value) loading.value = true;
  try {
    const res = await getSynchronizeInstanceMetrics(id, processType);
    return res?.data || {};
  } catch {
    // 请求层已提示错误, 保留上一次指标
    return null;
  } finally {
    loading.value = false;
  }
}

/**
 * 取实例详情补基本信息: 实时实例的指标接口只返回指标, 名称/启动时间/执行方式
 * 需要另取详情; 离线实例详情本身就是指标响应, 在 tick 里直接复用, 不重复请求
 * @param {String} id 实例 id
 * @param {String} processType 同步方式
 * @returns {Promise<void>}
 */
async function loadBasic(id, processType) {
  try {
    const res = await getSynchronizeInstance(id, processType);
    basic.value = res?.data || {};
  } catch {
    // 请求层已提示错误, 基本信息保持空态
  }
}

// 当前实例的取数入口, 供弹窗底部刷新按钮手动触发一次
let reload = null;

watch(
  () => [props.instanceId, props.status, props.processType],
  ([id, , processType], _, onCleanup) => {
    stopTimer();
    reload = null;
    metrics.value = {};
    basic.value = {};
    tableRows.value = [];
    keyword.value = "";
    loaded.value = false;
    if (!id) return;

    if (!isOffline(processType)) loadBasic(id, processType);

    let active = true;
    onCleanup(() => {
      active = false;
      stopTimer();
    });

    async function tick() {
      const data = await load(id, processType);
      if (!active) return;
      if (data) {
        metrics.value = data;
        // 离线详情同时带基本信息, 与指标同一次请求取回
        if (data.name) basic.value = data;
        tableRows.value = buildTableRows(readTableMetrics(data), data.tableMappings);
        loaded.value = true;
        tableRef.value?.getList();
        volumeTableRef.value?.getList();
        rateTableRef.value?.getList();
      }
      // 实例还在跑就继续轮询, 结束后停在最后一次指标上; 请求失败时按入参状态决定是否继续
      const status = data ? data.currentStatus ?? data.status : props.status;
      if (isRunning(status)) timer = setTimeout(tick, REFRESH_INTERVAL);
    }

    reload = tick;
    tick();
  },
  { immediate: true }
);

// 弹窗底部刷新按钮: 立即重跑一次当前实例的取数, 运行中会继续轮询
async function refresh() {
  if (!reload) return;
  // 先停掉已排队的轮询, 避免刷新后出现两条轮询链
  stopTimer();
  await reload();
}

defineExpose({ refresh });
</script>

<style lang="scss" scoped>
.metrics-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
}

.metrics-search {
  width: 240px;
}

/* 分表指标单元格: 主值一行, 副值一行 */
.table-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 20px;
  min-width: 0;
}

.table-cell__sub {
  font-size: 12px;
  color: var(--qt-text-secondary);
}
</style>
