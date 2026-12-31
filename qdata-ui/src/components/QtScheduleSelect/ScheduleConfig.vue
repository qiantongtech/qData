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
  <el-form-item v-if="!readonly" label="调度配置方式" :label-width="dialog ? 120 : undefined" :class="{ 'row-full': full }">
    <el-radio-group v-model="mode" @change="changeMode">
      <el-radio value="EXISTING">选择已有调度</el-radio>
      <el-radio value="CUSTOM">自定义配置</el-radio>
    </el-radio-group>
  </el-form-item>
  <el-form-item
    v-if="existing"
    ref="field"
    label="调度周期"
    :label-width="dialog ? 120 : undefined" :class="{ 'row-full': full }"
    :prop="prop"
    :rules="[{ required: true, message: '请选择调度周期', trigger: 'change' }]"
  >
    <ScheduleSelect
      :model-value="selected?.id"
      :label="selected ? selected.name + ' / ' + formatScheduleTime(selected.cronExpression) : ''"
      :options="options"
      :loading="loading"
      @select="select"
    />
  </el-form-item>
  <slot v-else-if="!dialog" />
  <component
    v-if="dialog && !existing"
    :is="editor"
    ref="cronEditor"
    :expression="expression"
    :btn="btn"
    @fill="emit('fill', $event)"
    @hide="emit('hide')"
  />
  <div v-else-if="dialog && btn" class="el-dialog__footer schedule-actions">
    <el-button type="warning" plain @click="clearCron">重置</el-button>
    <el-button @click="emit('hide')">取消</el-button>
    <el-button type="primary" @click="submitFill">确定</el-button>
  </div>
</template>

<script setup>
import { computed, ref } from "vue";
import { ElMessage } from "element-plus";
import Crontab from "@/components/QtCrontab/index.vue";
import ScheduleSelect from "./index.vue";
import { fetchScheduleOptions } from "@/utils/dpp/task/model";
import { formatScheduleTime } from "@/utils/cronUtils";

const props = defineProps({
  dialog: Boolean,
  expression: String,
  editor: { type: Object, default: () => Crontab },
  btn: { type: Boolean, default: true },
  modelValue: String,
  prop: String,
  readonly: Boolean,
  full: Boolean,
});
const emit = defineEmits(["update:modelValue", "fill", "hide"]);
const mode = ref("CUSTOM");
const existing = computed(() => !props.readonly && mode.value === "EXISTING");
const cronEditor = ref(null);
const field = ref(null);
const options = ref([]);
const loading = ref(false);
const selected = ref(null);
let custom = "";

async function changeMode() {
  if (!existing.value) {
    if (!props.dialog) emit("update:modelValue", custom);
    return;
  }
  custom = props.modelValue;
  selected.value = null;
  if (!props.dialog) emit("update:modelValue", "");
  if (loading.value) return;
  loading.value = true;
  try {
    options.value = await fetchScheduleOptions();
  } catch {
    options.value = [];
  } finally {
    loading.value = false;
  }
}

function select(id) {
  selected.value = options.value.find((item) => item.id === id);
  if (!props.dialog) emit("update:modelValue", selected.value?.cronExpression || "");
  field.value?.clearValidate();
}

function clearCron() {
  if (existing.value) select(null);
  else cronEditor.value.clearCron();
}

function submitFill() {
  if (!existing.value) return cronEditor.value.submitFill();
  if (!selected.value?.cronExpression) return ElMessage.warning("请选择调度周期");
  emit("fill", selected.value?.cronExpression);
  emit("hide");
}

defineExpose({ clearCron, submitFill });
</script>

<style scoped>
:global(.el-dialog > .el-dialog__body:has(> .schedule-actions)) {
  padding: 15px 0 0 !important;
}

:global(.el-dialog__body:has(> .schedule-actions) > .el-form-item) {
  margin-inline: 40px;
  margin-bottom: var(--qt-space-4);
}

.schedule-actions {
  border-top: 1px solid #efefef;
  padding: 10px var(--qt-space-5) var(--qt-space-5);
  text-align: right;
}
</style>
