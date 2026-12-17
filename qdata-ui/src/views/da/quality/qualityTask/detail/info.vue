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
  <div class="basicInfo">
    <!-- 使用全局描述组件，保证统一风格与用法 -->
    <QtDescriptionsInfo
      :title="''"
      :column="2"
      :data="detailData"
      :items="items"
      :border="true"
    />
  </div>
</template>
<script setup name="BasicInfo">
import { ref, computed, getCurrentInstance } from "vue";

const { proxy } = getCurrentInstance();
const { dpp_etl_task_execution_type, da_discovery_task_status } = proxy.useDict(
  "dpp_etl_task_execution_type",
  "da_discovery_task_status"
);

const props = defineProps({
  form1: { type: Object, default: () => ({}) },
});

const priorityOptions = [
  { label: "高", value: "high" },
  { label: "中", value: "medium" },
  { label: "低", value: "low" },
];

const items = ref([
  { key: "priority", label: "任务优先级" },
  { key: "workerGroup", label: "Worker分组" },
  { key: "retryTimes", label: "失败重试次数" },
  // { key: "retryInterval", label: "失败重试间隔" },
  { key: "delayTime", label: "延迟执行时间" },
  { key: "contactName", label: "责任人" },
  { key: "contactPhone", label: "联系电话" },
  { key: "updateBy", label: "更新人" },
  // { key: "lastExecutionTime", label: "上次执行时间", type: "time" },
  { key: "nextExecutionTime", label: "最近运行时间", type: "time" },
]);

const detailData = computed(() => {
  const src = props.form1.form || {};
  let detail = { ...src };
  if (detail.strategy) {
    const found = dpp_etl_task_execution_type.value.find(
      (d) => d.value == detail.strategy
    );
    if (found) detail.strategy = found.label;
  }

  if (detail.status) {
    const found = da_discovery_task_status.value.find(
      (d) => d.value == detail.status
    );
    if (found) detail.status = found.label;
  }

  if (detail.priority) {
    const found = priorityOptions.find((d) => d.value == detail.priority);
    if (found) detail.priority = found.label;
  }
  if (detail.retryTimes !== undefined && detail.retryTimes !== null) {
    detail.retryTimes = detail.retryTimes + " 次";
  }

  return detail;
});
</script>
