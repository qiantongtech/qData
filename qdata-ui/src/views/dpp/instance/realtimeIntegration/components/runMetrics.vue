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
      :data="data"
      :items="basicItems"
      :border="true"
      class="basicInfo mb0"
    >
      <!-- 执行状态: 与列表页同款 StatusTag 标签, 点击打开运行日志 -->
      <template #status="{ data: row }">
        <StatusTag
          v-if="row.id"
          :status="instanceStatus(row)"
          @click="openLog"
        />
        <span v-else>-</span>
      </template>
    </QtDescriptionsInfo>

    <div class="h2-title mt15 mb15">数据处理指标</div>
    <el-table :data="volumeRows" stripe size="small">
      <el-table-column label="指标项" prop="label" min-width="120" />
      <el-table-column label="读取" prop="read" min-width="140" />
      <el-table-column label="写入（尝试）" prop="write" min-width="140" />
      <!-- 提交指标暂用写入（尝试）的数据 -->
      <el-table-column label="已提交" prop="write" min-width="140" />
    </el-table>

    <div class="h2-title mt15 mb15">处理速率</div>
    <el-table :data="rateRows" stripe size="small">
      <el-table-column label="指标项" prop="label" min-width="120" />
      <el-table-column label="读取" prop="read" min-width="140" />
      <el-table-column label="写入（尝试）" prop="write" min-width="140" />
      <el-table-column label="提交" prop="write" min-width="140" />
    </el-table>

    <div class="h2-title mt15 mb15">运行情况</div>
    <QtDescriptionsInfo
      :title="''"
      :column="2"
      :data="data"
      :items="runtimeItems"
      :border="true"
      class="basicInfo"
    />

    <!-- 运行日志: 组件内自持弹窗, 列表/任务/详情三处复用同一入口 -->
    <TaskLogDialog
      ref="logDialogRef"
      :title="logDialogTitle"
      :header-items="REALTIME_LOG_HEADER_ITEMS"
      :log-api="getRealtimeSyncInstanceLog"
      :download-url="LOG_DOWNLOAD_URL"
    />
  </div>
</template>

<script setup name="RealtimeInstanceRunMetrics">
import { computed, onBeforeUnmount, ref, watch } from "vue";
import { formatFileSize, formatSyncRate } from "@/utils";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import {
  LOG_DOWNLOAD_URL,
  getRealtimeSyncInstance,
  getRealtimeSyncInstanceLog,
} from "@/api/dpp/instance/realtimeIntegration.js";
import { REALTIME_LOG_HEADER_ITEMS } from "../model.js";
import {
  formatInstanceDuration,
  instanceMetricValues,
  instanceStatus,
} from "@/utils/dpp/model.js";
import {
  EXECUTION_MODE_LABEL,
  formatCount,
  formatRate,
  isRunningStatus,
} from "../model.js";

// 指标由组件自己按实例取: 列表弹窗与详情页签共用同一份取数与轮询规则
const props = defineProps({
  instanceId: { type: [String, Number], default: "" },
  status: { type: String, default: "" },
  // 列表行已格式化的运行时长: 详情接口不返回 duration, 由父级传入保证与列表一致
  duration: { type: String, default: "" },
});

// 运行时长口径: 父级传入 > 接口返回 > 按起止时间推算
function durationText(row) {
  return props.duration || row.duration || formatInstanceDuration(row);
}

// 原型口径: 运行中的任务每 3 秒刷新一次指标
const REFRESH_INTERVAL = 3000;

const data = ref({});
const loading = ref(false);
const logDialogRef = ref(null);
// 日志弹窗标题: 运行中为「运行日志」, 其他状态为「查看日志」
const logDialogTitle = ref("查看日志");
let timer = null;

// 打开运行日志: 头部取当前指标数据, 状态按实例口径换算
function openLog() {
  logDialogTitle.value =
    instanceStatus(data.value) === "running" ? "运行日志" : "查看日志";
  logDialogRef.value?.open(data.value.id, {
    data: {
      ...data.value,
      currentStatus: instanceStatus(data.value),
      runDuration: durationText(data.value),
    },
  });
}

function stopTimer() {
  if (timer) {
    clearInterval(timer);
    timer = null;
  }
}

async function load() {
  loading.value = true;
  try {
    const res = await getRealtimeSyncInstance(props.instanceId);
    data.value = res?.data || {};
  } catch {
    stopTimer();
  } finally {
    loading.value = false;
  }
}

watch(
  () => [props.instanceId, props.status],
  ([id, status]) => {
    stopTimer();
    if (!id) return;
    load();
    if (isRunningStatus(status)) timer = setInterval(load, REFRESH_INTERVAL);
  },
  { immediate: true }
);

onBeforeUnmount(stopTimer);

// 弹窗底部刷新按钮: 按当前实例重新取一次指标
async function refresh() {
  if (props.instanceId) await load();
}

defineExpose({ refresh });

// 计数带单位: 指标未回来时只显示占位, 不拼出「- 行」
function withUnit(value, unit) {
  return value === null || value === undefined
    ? "-"
    : `${formatCount(value)} ${unit}`;
}

const basicItems = computed(() => [
  { label: "任务名称", key: "name" },
  { label: "执行状态", slot: "status" },
  { label: "执行方式", formatter: () => EXECUTION_MODE_LABEL },
  { label: "启动时间", key: "startTime" },
  {
    label: "运行时长",
    formatter: (_value, row) => durationText(row),
  },
]);

const volumeRows = computed(() => {
  const { rows, bytes } = instanceMetricValues(data.value);
  return [
    {
      label: "处理行数",
      read: withUnit(rows.read, "行"),
      write: withUnit(rows.write, "行"),
    },
    {
      label: "处理字节数",
      read: formatFileSize(bytes.read),
      write: formatFileSize(bytes.write),
    },
  ];
});

// 行速率按接口原值展示, 字节速率走 1024 进制换算
const rateRows = computed(() => {
  const { rate, flow } = instanceMetricValues(data.value);
  return [
    {
      label: "速率（行 / 秒）",
      read: formatRate(rate.read, "行 / 秒"),
      write: formatRate(rate.write, "行 / 秒"),
      committed: formatRate(rate.committed, "行 / 秒"),
    },
    {
      label: "速率（字节 / 秒）",
      read: formatSyncRate(flow.read),
      write: formatSyncRate(flow.write),
    },
  ];
});

const runtimeItems = computed(() => [
  {
    label: "中间队列积压条数",
    formatter: (_value, row) => withUnit(row.intermediateQueueSize, "条"),
  },
]);
</script>

