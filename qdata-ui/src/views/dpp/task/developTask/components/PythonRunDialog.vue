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
  <el-dialog
    v-model="visible"
    :title="t('dpp.python.runTitle')"
    width="min(720px, 94vw)"
    class="dialog python-run-dialog"
    :append-to="fullscreenTarget"
    draggable
    destroy-on-close
    :close-on-click-modal="false"
    :close-on-press-escape="!submitting"
    :show-close="!submitting"
    @closed="reset"
  >
    <div class="task-name mb10">
      <span class="text-ellipsis" :title="taskName">{{ taskName }}</span>
      <el-tag type="info">{{ debug ? t("dpp.python.currentSource") : t("dpp.python.runVersion", { version }) }}</el-tag>
    </div>
    <QtGuideTipPanel
      type="hint"
      allow-wrap
      :class="{ mb15: rows.length }"
      :title="t(debug ? 'dpp.python.debugTip' : 'dpp.python.runTip')"
    />
    <el-form v-if="rows.length" :disabled="submitting" @submit.prevent>
      <qt-wrap
        :columns="columns"
        :config="{ fullContent: false, actions: { show: false } }"
      >
        <qt-table
          :columns="columns"
          :func="loadRows"
          :config="{ notPagination: true, table: { rowKey: 'name', maxHeight: '42vh' } }"
        >
          <template #value="{ row }">{{ defaultLabel(row) }}</template>
          <template #input="{ row }">
            <el-date-picker
              v-if="row.type === 'BIZDATE' || row.type === 'DATE'"
              v-model="row.input"
              type="date"
              value-format="YYYYMMDD"
              :editable="false"
              :append-to="fullscreenTarget"
              :placeholder="t('dpp.python.runDate')"
              :aria-label="row.name"
              class="w100"
            />
            <el-input
              v-else
              v-model="row.input"
              clearable
              :aria-label="row.name"
              :maxlength="row.type === 'INTEGER' ? 11 : 128"
              :placeholder="t(row.type === 'INTEGER' ? 'dpp.python.runInteger' : 'dpp.python.runString')"
            />
          </template>
        </qt-table>
      </qt-wrap>
    </el-form>
    <template #footer>
      <div class="text-right">
        <el-button icon="Close" :disabled="submitting" @click="visible = false">
          {{ t("common.button.cancel") }}
        </el-button>
        <el-button type="primary" icon="CircleCheck" :loading="submitting" @click="confirm">
          {{ t(debug ? "dpp.python.debugConfirm" : "dpp.python.runConfirm") }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, onDeactivated, ref, shallowRef } from "vue";
import { useI18n } from "vue-i18n";
import { validPythonValue } from "@/components/QtSqlEditor/configView/pythonParams";

const { t } = useI18n();
const { proxy } = getCurrentInstance();
const visible = ref(false);
const debug = ref(false);
const submitting = ref(false);
const taskName = ref("");
const version = ref();
const rows = ref([]);
const fullscreenTarget = shallowRef();
const columns = computed(() => [
  { label: t("dpp.python.name"), prop: "name", minWidth: 90, align: "left" },
  { label: t("dpp.python.defaultValue"), prop: "value", slot: "value", minWidth: 100, align: "left" },
  { label: t("dpp.python.runValue"), slot: "input", minWidth: 150, align: "left" },
]);
let execute;

function loadRows() {
  return Promise.resolve({ data: rows.value });
}

function defaultLabel(row) {
  if (row.type === "BIZDATE") {
    if (row.value === "PREVIOUS_DAY") return t("dpp.python.previous");
    if (row.value === "TODAY") return t("dpp.python.today");
  }
  return row.value;
}

// 正式运行只读已上线定义。试运行使用编辑器快照，不修改原表单。
function open(task, run, debugParams) {
  if (visible.value || submitting.value) return true;
  try {
    debug.value = debugParams !== undefined;
    const params = debugParams ?? JSON.parse(task.draftJson).schedulePanel?.scheduleParams ?? [];
    rows.value = params
      .filter((item) => item.allowOverride === true)
      .map((item) => ({ ...item, input: "" }));
  } catch {
    proxy.$modal.msgWarning(t("dpp.python.runLoadError"));
    return true;
  }
  if (!debug.value && task.version == null) {
    proxy.$modal.msgWarning(t("dpp.python.runLoadError"));
    return true;
  }
  if (!debug.value && !rows.value.length) return false;
  taskName.value = task.name;
  version.value = task.version;
  // 普通模式沿用两个入口的 app-container，全屏时弹窗和日历都挂在全屏元素内。
  fullscreenTarget.value = document.fullscreenElement || undefined;
  execute = run;
  visible.value = true;
  return true;
}

function reset() {
  if (visible.value) return;
  fullscreenTarget.value = undefined;
  rows.value = [];
  execute = undefined;
}

async function confirm() {
  if (submitting.value || !execute) return;
  const overrides = Object.create(null);
  for (const { name, type, value, input } of rows.value) {
    if (!input || input === value) continue;
    if (!validPythonValue({ type: type === "BIZDATE" ? "DATE" : type, value: input })) {
      proxy.$modal.msgWarning(t("dpp.python.runInvalid", { name }));
      return;
    }
    overrides[name] = input;
  }
  submitting.value = true;
  try {
    const params = debug.value ? { overrides } : { version: version.value, overrides };
    if (await execute(params)) visible.value = false;
  } finally {
    submitting.value = false;
  }
}

onDeactivated(() => {
  visible.value = false;
});
defineExpose({ open });
</script>

<style scoped lang="scss">
.task-name {
  display: flex;
  align-items: center;
  gap: 8px;

  .el-tag {
    flex-shrink: 0;
  }
}

.qt-wrap :deep(.el-table th .cell) {
  white-space: normal !important;
  word-break: normal;
}

@media (max-width: 520px) {
  :global(.app-container .el-dialog.python-run-dialog .el-dialog__body) {
    padding-inline: 12px !important;
  }
}
</style>
