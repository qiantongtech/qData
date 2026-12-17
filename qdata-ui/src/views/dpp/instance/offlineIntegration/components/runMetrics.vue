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
  <div class="run-metrics">
    <div class="h2-title mb15">基本信息</div>
    <QtDescriptionsInfo
      :title="''"
      :column="3"
      :data="data"
      :items="basicItems"
      :border="true"
      class="basicInfo mb0"
    >
      <!-- 执行状态: 与列表页同款 StatusTag 标签 -->
      <template #status="{ data: row }">
        <StatusTag v-if="statusTagOf(row)" :status="statusTagOf(row)" />
        <span v-else>-</span>
      </template>
    </QtDescriptionsInfo>
    <div class="h2-title mt15 mb15">数据处理量</div>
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
  </div>
</template>

<script setup name="RunMetrics">
import { computed, getCurrentInstance, toValue } from "vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { formatInstanceDuration, instanceMetricValues } from "@/utils/dpp/model.js";
import {
  EXECUTION_TYPE_OPTIONS,
  formatBytes,
  formatCount,
  formatFlow,
  formatRate,
} from "../model.js";

const props = defineProps({
  data: { type: Object, default: () => ({}) },
});

const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type"
);

const metricValues = computed(() =>
  props.data.rows ? props.data : instanceMetricValues(props.data)
);

// 状态直接取接口 currentStatus (dpp_task_current_status 字典值)
function statusTagOf(row) {
  return row?.currentStatus || "";
}

const basicItems = computed(() => {
  const isMetrics = !!props.data.rows;
  const items = [
    { label: "任务名称", formatter: (_, row) => row.name || row.taskName },
    { label: "执行状态", slot: "status" },
    {
      label: "执行方式",
      key: isMetrics ? "executionMode" : "commandType",
      // 字典返回的是 ref, 放进 items 对象后不会被模板自动解包, 需先取值
      dictOptions: isMetrics
        ? EXECUTION_TYPE_OPTIONS
        : toValue(dpp_etl_task_instance_command_type),
    },
    { label: "开始时间", key: "startTime" },
    { label: "结束时间", key: "endTime" },
    { label: "执行耗时", formatter: (_, row) => formatInstanceDuration(row) },
  ];

  if (hasValue(props.data.queueBacklog)) {
    items.push({
      label: "中间队列积压条数",
      key: "intermediateQueueSize",
      formatter: (value) => countText(value, "条"),
      span: 3,
    });
  }

  return items;
});

// 表格中的缺失指标显示占位符 "-"
function hasValue(value) {
  return value !== null && value !== undefined && value !== "";
}

function countText(value, unit) {
  return hasValue(value) ? `${formatCount(value)} ${unit}` : "-";
}

function bytesText(value) {
  return hasValue(value) ? formatBytes(value) : "-";
}

function rateText(value) {
  return hasValue(value) ? formatRate(value) : "-";
}

function flowText(value) {
  return hasValue(value) ? formatFlow(value) : "-";
}

const volumeRows = computed(() => {
  const { rows = {}, bytes = {} } = metricValues.value;
  return [
    {
      label: "处理行数",
      read: countText(rows.read, "行"),
      write: countText(rows.write, "行"),
    },
    {
      label: "处理字节数",
      read: bytesText(bytes.read),
      write: bytesText(bytes.write),
    },
  ];
});

const rateRows = computed(() => {
  const { rate = {}, flow = {} } = metricValues.value;
  return [
    {
      label: "处理速率",
      read: rateText(rate.read),
      write: rateText(rate.write),
    },
    {
      label: "数据吞吐量",
      read: flowText(flow.read),
      write: flowText(flow.write),
    },
  ];
});
</script>

