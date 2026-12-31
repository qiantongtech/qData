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
  <el-tabs v-model="tab">
    <el-tab-pane :label="t('dpp.shell.codeInfo')" name="code" lazy>
      <p v-if="!task.version">{{ t('dpp.shell.draftShown') }}</p>
      <div class="shell-code"><Editor :model-value="config.rawScript" language="shell" read-only :enable-query="false" /></div>
    </el-tab-pane>
    <el-tab-pane :label="t('dpp.shell.configInfo')" name="config" lazy>
      <ShellConfig :task-id="task.id" :config="config" readonly />
    </el-tab-pane>
    <el-tab-pane :label="t('dpp.shell.versionHistory')" name="versions" lazy>
      <el-table :data="versions">
        <el-table-column prop="version" :label="t('dpp.shell.version')" width="100" />
        <el-table-column prop="createdAt" :label="t('dpp.shell.savedAt')" />
        <el-table-column prop="createdBy" :label="t('dpp.shell.savedBy')" />
        <el-table-column :label="t('dpp.shell.actions')" width="240">
          <template #default="{ row }">
            <el-button link type="primary" @click="compare(row.version)">{{ t('dpp.shell.compareCurrent') }}</el-button>
            <el-button v-if="!readonly" link type="primary" @click="restore(row.version)">{{ t('dpp.shell.restoreDraft') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-tab-pane>
    <el-tab-pane :label="t('dpp.shell.instances')" name="instances" lazy>
      <el-button @click="loadInstances">{{ t('dpp.shell.refresh') }}</el-button>
      <el-table :data="instances">
        <el-table-column prop="taskVersion" :label="t('dpp.shell.version')" width="72" />
        <el-table-column prop="commandType" :label="t('dpp.shell.trigger')" min-width="125">
          <template #default="{ row }">{{ commandLabel(row.commandType) }}</template>
        </el-table-column>
        <el-table-column prop="currentStatus" :label="t('dpp.shell.status')" min-width="115">
          <template #default="{ row }"><StatusTag :status="row.currentStatus || row.status" /></template>
        </el-table-column>
        <el-table-column prop="startTime" :label="t('dpp.shell.startTime')" min-width="145" />
        <el-table-column prop="endTime" :label="t('dpp.shell.endTime')" min-width="145" />
        <el-table-column :label="t('dpp.shell.duration')" width="95">
          <template #default="{ row }">{{ instanceDuration(row) }}</template>
        </el-table-column>
        <el-table-column prop="runTimes" :label="t('dpp.shell.attempts')" width="95" />
        <el-table-column :label="t('dpp.shell.actions')" min-width="110">
          <template #default="{ row }"><el-button link type="primary" @click="showLog(row)">{{ t('dpp.shell.view') }}</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 10" v-model:current-page="page" :total="total" :page-size="10"
        layout="prev, pager, next" @current-change="loadInstances" />
    </el-tab-pane>
    <el-tab-pane :label="t('dpp.shell.basicInfo')" name="basics" lazy>
      <el-descriptions :column="2" border>
        <el-descriptions-item :label="t('dpp.shell.name')">{{ task.name }}</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.scriptType')">Shell</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.category')">{{ task.catName || "—" }}</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.owner')">{{ task.personChargeName || "—" }}</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.publishedVersion')">{{ task.version || t('dpp.shell.unsaved') }}</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.scheduleStatus')">{{ task.schedulerState === "1" ? t('dpp.shell.enabled') : t('dpp.shell.disabled') }}</el-descriptions-item>
        <el-descriptions-item :label="t('dpp.shell.description')" :span="2">{{ task.description || "—" }}</el-descriptions-item>
      </el-descriptions>
    </el-tab-pane>
  </el-tabs>
  <el-dialog v-model="compareVisible" :title="t('dpp.shell.versionCompare')" width="min(1100px, 90vw)" append-to-body destroy-on-close>
    <p>{{ t('dpp.shell.comparison', { left: compareVersion, right: task.version }) }}</p>
    <el-tabs v-model="diffTab">
      <el-tab-pane :label="t('dpp.shell.code')" name="script" />
      <el-tab-pane :label="t('dpp.shell.config')" name="config" />
    </el-tabs>
    <div ref="diffContainer" class="shell-diff"></div>
  </el-dialog>
  <el-dialog v-model="logVisible" :title="t('dpp.shell.runLog')" width="850px" append-to-body>
    <pre class="shell-log">{{ log }}</pre>
  </el-dialog>
</template>

<script setup>
import { useI18n } from "vue-i18n";
import { computed, nextTick, onBeforeUnmount, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import * as monaco from "monaco-editor";
import Editor from "@/components/QtSqlEditor/editor/index.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { shellRequest } from "@/api/dpp/task/shell";
import ShellConfig from "./ShellConfig.vue";
import { shellConfig } from "./shellConfig";

const { t } = useI18n();

const props = defineProps({ task: { type: Object, required: true }, readonly: Boolean });
const emit = defineEmits(["restored"]);
const tab = ref("code");
const versions = ref([]);
const instances = ref([]);
const page = ref(1);
const total = ref(0);
const compareVisible = ref(false);
const compareVersion = ref(null);
const compareConfig = ref(null);
const diffTab = ref("script");
const diffContainer = ref(null);
const logVisible = ref(false);
const log = ref("");
let diffEditor;
let diffModels = [];

const config = computed(() => {
  const published = props.task.taskDefinitionList?.[0]?.taskParams;
  const draft = JSON.parse(props.task.draftJson || "{}");
  const current = shellConfig(published || props.task.shell || draft.shellDraft);
  return { ...current, crontab: props.task.crontab || current.crontab };
});

async function loadInstances() {
  const { data } = await shellRequest(props.task.id, `instances?page=${page.value}`);
  instances.value = data?.rows || [];
  total.value = data?.total || 0;
}

watch(tab, async (value) => {
  if (value === "instances") await loadInstances();
  if (value === "versions") versions.value = (await shellRequest(props.task.id, "versions")).data || [];
});

function commandLabel(value) {
  return { 0: t('dpp.shell.manualRun'), 5: t('dpp.shell.backfill'), 6: t('dpp.shell.scheduledRun'), 7: t('dpp.shell.rerun') }[value] || value || "—";
}

function instanceDuration(row) {
  if (row.duration) return row.duration;
  if (!row.startTime || !row.endTime) return "—";
  const seconds = Math.max(0, Math.floor((new Date(row.endTime) - new Date(row.startTime)) / 1000));
  return Number.isNaN(seconds) ? "—" : t('dpp.shell.elapsedSeconds', { seconds });
}

async function showLog(row) {
  log.value = t('dpp.shell.readingLog');
  logVisible.value = true;
  try {
    const { data } = await shellRequest(props.task.id, `instances/${row.id}/log`);
    log.value = data || t('dpp.shell.noLog');
  } catch {
    log.value = t('dpp.shell.logError');
  }
}

async function compare(version) {
  compareVersion.value = version;
  compareConfig.value = shellConfig((await shellRequest(props.task.id, `versions/${version}`)).data);
  diffTab.value = "script";
  compareVisible.value = true;
}

function disposeDiff() {
  diffEditor?.dispose();
  diffEditor = undefined;
  diffModels.forEach((model) => model.dispose());
  diffModels = [];
}

watch([diffContainer, diffTab], async () => {
  disposeDiff();
  await nextTick();
  if (!diffContainer.value || !compareConfig.value) return;
  const scriptDiff = diffTab.value === "script";
  function text(value) {
    if (scriptDiff) return value.rawScript;
    const { rawScript, ...settings } = value;
    return JSON.stringify(settings, null, 2);
  }
  diffModels = [compareConfig.value, config.value].map((value) =>
    monaco.editor.createModel(text(value), scriptDiff ? "shell" : "json")
  );
  diffEditor = monaco.editor.createDiffEditor(diffContainer.value, {
    automaticLayout: true, readOnly: true, originalEditable: false, renderSideBySide: true,
  });
  diffEditor.setModel({ original: diffModels[0], modified: diffModels[1] });
}, { flush: "post" });

async function restore(version) {
  try {
    await ElMessageBox.confirm(t('dpp.shell.restoreConfirm', { version }));
  } catch {
    return;
  }
  const { data } = await shellRequest(props.task.id, `versions/${version}/restore`, "post");
  ElMessage.success(t('dpp.shell.restored'));
  emit("restored", data);
}

onBeforeUnmount(disposeDiff);
</script>

<style scoped>
.shell-code, .shell-diff { height: 380px; }
.shell-log { max-height: 460px; overflow: auto; white-space: pre-wrap; }
</style>
