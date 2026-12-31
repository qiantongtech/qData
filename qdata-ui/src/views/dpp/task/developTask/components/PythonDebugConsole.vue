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
  <div class="debug-console">
    <div class="debug-actions">
      <el-radio-group v-model="view" size="small">
        <el-radio-button value="log">{{ t("dpp.python.debugLog") }}</el-radio-button>
        <el-radio-button value="outputs">{{ t("dpp.python.outputs") }}</el-radio-button>
      </el-radio-group>
      <span class="debug-task" :title="run.name">{{ run.name }}</span>
      <span role="status">{{ t(`dpp.python.debugStatus.${run.status}`) }}</span>
      <el-button
        v-if="pending"
        size="small"
        type="danger"
        plain
        :loading="stopping"
        :disabled="!canStop"
        @click="emit('stop')"
      >
        {{ t("dpp.python.stopDebug") }}
      </el-button>
      <el-button size="small" link type="primary" :loading="reading" @click="refresh">
        {{ t("dpp.python.refreshLog") }}
      </el-button>
    </div>
    <div v-if="view === 'log' && error" class="debug-actions">
      <el-button size="small" link type="primary" @click="emit('locate', error)">
        {{ t("dpp.python.locateLine", { line: error.line }) }}
      </el-button>
      <span class="debug-task debug-error" :title="error.message">{{ error.message }}</span>
    </div>
    <div v-if="notice" class="debug-notice">{{ notice }}</div>
    <div v-if="view === 'log'" class="debug-body">
      <CodeShow v-if="log" :model-value="log" language="javalog" enable-auto-scroll />
      <el-empty v-else :image-size="50" :description="emptyMessage" />
    </div>
    <el-table v-else :data="outputs" height="100%" :empty-text="emptyMessage" class="debug-body">
      <el-table-column prop="name" :label="t('dpp.python.name')" width="220" />
      <el-table-column prop="value" :label="t('dpp.python.value')" />
    </el-table>
  </div>
</template>

<script setup>
import { computed, onActivated, onBeforeUnmount, onDeactivated, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
import { parsePythonTraceback } from "../edit/utils/pythonTraceback.js";
import { getPythonDebugLog } from "@/api/dpp/task/index.js";

const props = defineProps({
  run: { type: Object, required: true },
  pending: Boolean,
  canStop: Boolean,
  stopping: Boolean,
});
const emit = defineEmits(["stop", "locate"]);
const { t } = useI18n();
const view = ref("log");
const log = ref("");
const error = computed(() => props.run.status === "FAILURE"
  ? parsePythonTraceback(log.value, props.run.debugId)
  : null);
const outputs = ref([]);
const state = ref("");
const reading = ref(false);
const maxChars = 512 * 1024;
const clipped = ref(false);
const notice = computed(() => {
  if (state.value === "EXPIRED") return t("dpp.python.debugExpired");
  if (state.value === "UNAVAILABLE") return t("dpp.python.debugUnavailable");
  if (clipped.value && view.value === "log") return t("dpp.python.logClipped");
  return "";
});
const emptyMessage = computed(() => {
  if (props.pending || reading.value) return t("dpp.python.debugWaiting");
  return t(view.value === "log" ? "dpp.python.noDebugLog" : "dpp.python.noOutputs");
});

let offset = 0;
let timer;
let active = true;
let finalReads = 0;
let reload = false;
function schedule(delay) {
  clearTimeout(timer);
  if (active) timer = setTimeout(readPage, delay);
}

async function readPage() {
  if (!active || reading.value || props.run.status === "REJECTED") return;
  reading.value = true;
  const wasPending = props.pending;
  let more = false;
  try {
    const { data } = await getPythonDebugLog(props.run.taskId, props.run.debugId, offset);
    if (!active) return;
    state.value = data.logState;
    outputs.value = Object.entries(data.outputs || {}).map(([name, value]) => ({ name, value }));
    const text = log.value + (data.message || "");
    if (text.length > maxChars) clipped.value = true;
    log.value = text.slice(-maxChars);
    more = data.hasMore && data.nextOffset > offset;
    offset = data.nextOffset;
  } catch {
    state.value = "UNAVAILABLE";
  } finally {
    reading.value = false;
    if (reload || more || (wasPending && !props.pending)) {
      reload = false;
      schedule(100);
    } else if (props.pending) {
      schedule(state.value === "UNAVAILABLE" ? 10000 : 3000);
    } else if (state.value !== "EXPIRED" && finalReads++ === 0) {
      // 流程终态可能早于 Worker 最后一批日志或节点输出落盘。
      schedule(2000);
    }
  }
}

function refresh() {
  finalReads = 0;
  if (reading.value) reload = true;
  else schedule(0);
}

function pause() {
  active = false;
  clearTimeout(timer);
}
watch(() => props.pending, refresh, { immediate: true });
onDeactivated(pause);
onBeforeUnmount(pause);
onActivated(() => {
  active = true;
  refresh();
});
</script>

<style scoped lang="scss">
.debug-console {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.debug-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  .el-button { margin-left: 0; }
}
.debug-task {
  min-width: 0;
  flex: 1;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.debug-error {
  color: var(--el-color-danger);
}
.debug-body {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
.debug-notice {
  color: var(--qt-text-secondary);
}
</style>
