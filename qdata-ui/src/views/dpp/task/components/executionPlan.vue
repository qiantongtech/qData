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
  <div class="flex-column fz14 grey-black-text">
    <div class="flex-center">
      <qt-dict-tag v-if="executionMode" size="small" :options="EXECUTION_MODE_OPTIONS" :value="executionMode" />
      <span v-else>未设置</span>
    </div>
    <div v-if="executionMode === 'CRON'" class="flex-center mt7">
      <el-icon class="mr5 blue-text"><Clock /></el-icon>
      <span class="text-ellipsis" :title="scheduleText">{{ scheduleText }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { Clock } from "@element-plus/icons-vue";
import { EXECUTION_MODE_OPTIONS } from "@/utils/dpp/task/model.js";
import { formatScheduleTime } from "@/utils/cronUtils";

const props = defineProps({
  runMode: [String, Number],
  mode: String,
  expression: String,
});

// 列表接口用 runMode 表示执行方式。手动任务也可能带有默认调度时间。
const executionMode = computed(() => {
  switch (String(props.runMode)) {
    case "1": return "CRON";
    case "2": return "MANUAL";
    default: return EXECUTION_MODE_OPTIONS.find(option => option.value === props.mode)?.value;
  }
});
const scheduleText = computed(() => formatScheduleTime(props.expression) || "未设置执行时间");
</script>
