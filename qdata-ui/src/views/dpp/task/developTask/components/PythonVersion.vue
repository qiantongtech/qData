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
  <Teleport v-if="task" :to="target">
    <el-drawer v-model="visible" :size="comparing ? 'min(1280px, 96vw)' : 'min(960px, 96vw)'" @closed="emit('close')">
      <template #header>
        <span class="text-ellipsis" :title="task.name">{{ t("dpp.python.history") }} · {{ task.name }}</span>
      </template>
      <qt-wrap
        v-show="!details.length"
        :columns="columns"
        :config="{ fullContent: false, actions: { table: { show: false } } }"
      >
        <template #actions-data>
          <el-button type="primary" plain icon="Switch" :disabled="selected.length !== 2 || reading" @click="view(selected)">
            {{ t("dpp.python.historyCompare") }}
          </el-button>
          <el-tag v-for="no in selected" :key="no" :closable="!reading" @close="toggle(no)">
            V{{ no }}
          </el-tag>
          <span v-if="selected.length < 2" class="version-hint">{{ t("dpp.python.historyPick") }}</span>
        </template>
        <qt-table
          :columns="columns"
          :func="loadVersions"
          :config="{ table: { rowKey: 'versionNo' }, pagination: { pagerCount: 5, notAutoScroll: true } }"
        >
          <template #empty>
            <el-empty :description="t('dpp.python.historyEmpty')" />
          </template>
          <template #select="{ row }">
            <el-checkbox
              :aria-label="`V${row.versionNo}`"
              :model-value="selected.includes(row.versionNo)"
              :disabled="reading || (selected.length === 2 && !selected.includes(row.versionNo))"
              @change="toggle(row.versionNo)"
            />
          </template>
          <template #versionNo="{ row }">
            V{{ row.versionNo }}
            <el-tag v-if="row.current" size="small" :type="row.online ? 'success' : 'primary'">
              {{ t(row.online ? "dpp.python.historyOnline" : "dpp.python.historyCurrent") }}
            </el-tag>
          </template>
          <template #remark="{ row }">{{ t(reasons[row.remark]) }}</template>
          <template #ds="{ row }">{{ row.taskVersion }} / {{ row.nodeVersion }}</template>
          <template #action="{ row }">
            <el-button link type="primary" icon="View" :disabled="reading" @click="view([row.versionNo])">
              {{ t("common.button.view") }}
            </el-button>
          </template>
        </qt-table>
      </qt-wrap>
      <template v-if="details.length">
        <div class="version-heading">
          <el-button link type="primary" icon="ArrowLeft" @click="details = []">
            {{ t("common.button.return") }}
          </el-button>
          <template v-for="(detail, i) in details" :key="detail.versionNo">
            <span v-if="i">→</span>
            <strong>V{{ detail.versionNo }}</strong>
            <span>{{ detail.createBy }}</span>
            <span>{{ detail.createTime }}</span>
          </template>
          <el-tag v-if="comparing && details[0].snapshot.sql === details[1].snapshot.sql" type="info">
            {{ t("dpp.python.historySameSource") }}
          </el-tag>
        </div>
        <el-tabs v-model="active">
          <el-tab-pane :label="t('dpp.python.historySource')" name="source">
            <template v-if="comparing">
              <div class="version-pair">
                <strong v-for="detail in details" :key="detail.versionNo">V{{ detail.versionNo }}</strong>
              </div>
              <div ref="diffContainer" class="version-source"></div>
            </template>
            <div v-else class="version-source">
              <CodeShow :model-value="details[0].snapshot.sql" language="python" line-numbers="on" />
            </div>
          </el-tab-pane>
          <el-tab-pane :label="t('dpp.python.historyConfig')" name="config" lazy>
            <qt-descriptions v-if="!comparing" :items="configuration(details[0].snapshot)" :column="1" />
            <el-table v-else :data="changes" :empty-text="t('dpp.python.historySame')" border>
              <el-table-column :label="t('dpp.python.historyField')" min-width="165">
                <template #default="{ row }">
                  <el-tag :type="row.type" size="small">{{ t('common.button.' + row.action) }}</el-tag>
                  {{ row.label }}
                </template>
              </el-table-column>
              <el-table-column v-for="(detail, i) in details" :key="detail.versionNo" :label="`V${detail.versionNo}`" min-width="210">
                <template #default="{ row }">
                  <div class="version-value">{{ row.values[i] ?? "—" }}</div>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>
    </el-drawer>
  </Teleport>
</template>

<script setup>
import { computed, onUnmounted, ref, watch } from "vue";
import { editor } from "monaco-editor";
import { useI18n } from "vue-i18n";
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
import { getPythonVersion, getPythonVersions } from "@/api/dpp/task/index.js";

const props = defineProps({
  task: { type: Object, default: null },
});
const emit = defineEmits(["close"]);
const { t } = useI18n();
const target = computed(() => props.task && (document.fullscreenElement || document.body));
const visible = ref(true);
const reading = ref(false);
const selected = ref([]);
const details = ref([]);
const comparing = computed(() => details.value.length === 2);
const diffContainer = ref(null);
const active = ref("source");
const reasons = {
  CREATE: "dpp.python.historyCreate",
  BASELINE: "dpp.python.historyBaseline",
  UPDATE: "dpp.python.historyUpdate",
  CRON: "dpp.python.historySchedule",
};
const columns = computed(() => [
  { slot: "select", width: 46, fixed: "left" },
  { label: t("dpp.python.historyVersion"), slot: "versionNo", minWidth: 155 },
  { label: t("common.texts.remark"), slot: "remark", minWidth: 150 },
  { label: t("dpp.python.historyDS"), slot: "ds", minWidth: 170 },
  { label: t("common.display.createBy"), prop: "createBy", minWidth: 100 },
  { label: t("common.display.createTime"), prop: "createTime", minWidth: 190 },
  { label: t("common.texts.operation"), slot: "action", fixed: "right", width: 95 },
]);

// 抽屉每次重新加载列表，仅复用当前编辑页的只读对比实例。
watch(() => props.task, task => {
  visible.value = !!task;
  selected.value = [];
  details.value = [];
  reading.value = false;
});

function loadVersions({ pageNum, pageSize }) {
  return getPythonVersions(props.task.id, { pageNum, pageSize });
}

// 只保留版本号，允许跨页选择。对比固定左旧右新。
function toggle(no) {
  if (selected.value.includes(no)) {
    selected.value = selected.value.filter(n => n !== no);
  } else {
    selected.value.push(no);
    selected.value.sort((a, b) => a - b);
  }
}

async function view(numbers) {
  if (reading.value) return;
  reading.value = true;
  const task = props.task;
  try {
    const responses = await Promise.all(numbers.map(no => getPythonVersion(task.id, no)));
    if (!visible.value || props.task !== task || responses.some(res => !res?.data?.snapshot)) return;
    active.value = "source";
    details.value = responses.map(res => res.data);
  } catch {
    // 接口错误由统一请求拦截器提示，保留列表供重试。
  } finally {
    if (props.task === task) reading.value = false;
  }
}

let diff;
watch(diffContainer, (container, _, onCleanup) => {
  if (!container) return;
  if (!diff) {
    // 使用独立挂载点，避免 Monaco 持有已关闭的抽屉及其页面数据。
    const host = document.createElement("div");
    host.style.height = "100%";
    container.appendChild(host);
    diff = editor.createDiffEditor(host, {
      readOnly: true,
      automaticLayout: true,
      ignoreTrimWhitespace: false,
      useInlineViewWhenSpaceIsLimited: false,
      renderMarginRevertIcon: false,
      renderGutterMenu: false,
      minimap: { enabled: false },
    });
    diff.setModel({
      original: editor.createModel("", "python"),
      modified: editor.createModel("", "python"),
    });
  } else {
    container.appendChild(diff.getContainerDomNode());
    diff.layout();
  }

  const { original, modified } = diff.getModel();
  original.setValue(details.value[0].snapshot.sql);
  modified.setValue(details.value[1].snapshot.sql);
  for (const side of [diff.getOriginalEditor(), diff.getModifiedEditor()]) {
    side.setPosition({ lineNumber: 1, column: 1 });
    side.setScrollPosition({ scrollTop: 0, scrollLeft: 0 });
  }
  onCleanup(() => {
    original.setValue("");
    modified.setValue("");
    diff.getContainerDomNode().remove();
  });
});

onUnmounted(() => {
  if (!diff) return;
  const { original, modified } = diff.getModel();
  diff.setModel(null);
  diff.dispose();
  original.dispose();
  modified.dispose();
});

// 详情和对比共用配置展示。具名参数按名称匹配并显示顺序，argv 按位置比较。
function configuration(s) {
  const env = s.pythonEnvironment;
  const item = (key, value, pairs = [[0, value]]) => ({
    label: t("dpp.python." + key),
    value,
    entries: new Map(pairs),
  });
  const list = (key, pairs) => item(key, pairs.map(([, value]) => value).join("\n"), pairs);
  return [
    item("environment", env
      ? `${env.name} · Python ${env.version} · ${env.workerGroup} · ${env.code}`
      : t("dpp.python.platformEnvironment")),
    list("files", s.pythonResources.map(path => [path, path])),
    list("requirements", Object.entries(s.pythonRequirements).map(([pkg, version]) => [pkg, `${pkg}==${version}`])),
    item("runMode", t(s.runMode === "2" ? "dpp.python.manual" : "dpp.python.automatic")),
    item("historyCron", `${s.crontab} · ${s.timezoneId}`),
    item("historyPolicy", s.executionType),
    item("historyPriority", s.taskPriority),
    item("historyRetry", `${s.failRetryTimes} / ${s.failRetryInterval}`),
    item("historyDelay", s.delayTime),
    list("schedule", s.scheduleParams.map((p, i) => [
      p.name,
      `${i + 1}. ${p.name} (${p.type}) = ${JSON.stringify(p.value)}${p.allowOverride ? " · " + t("dpp.python.allowOverride") : ""}`,
    ])),
    list("nodeParams", s.localParams.map((p, i) => {
      const input = p.direct === "IN" ? ` · ${p.source || "CONSTANT"} = ${JSON.stringify(p.value)}` : "";
      return [p.prop, `${i + 1}. ${p.direct} · ${p.prop} (${p.type})${input}`];
    })),
    list("scriptArgs", s.scriptArgs.map((p, i) => [i, `argv[${i + 1}] · ${p.source} = ${JSON.stringify(p.value)}`])),
  ];
}

const changes = computed(() => {
  const [before, after] = details.value.map(d => configuration(d.snapshot));
  const rows = [];
  before.forEach((item, i) => {
    const left = item.entries;
    const right = after[i].entries;
    for (const key of new Set([...left.keys(), ...right.keys()])) {
      const oldValue = left.get(key);
      const newValue = right.get(key);
      if (oldValue === newValue) continue;
      const [action, type] = oldValue == null ? ["add", "success"]
        : newValue == null ? ["delete", "danger"] : ["update", "warning"];
      rows.push({ label: item.label, values: [oldValue, newValue], action, type });
    }
  });
  return rows;
});
</script>

<style scoped>
.version-heading {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--qt-space-3, 12px);
}
.version-source {
  height: 68vh;
}
.version-hint {
  color: var(--el-text-color-secondary);
}
.version-pair {
  display: grid;
  grid-template-columns: 1fr 1fr;
  text-align: center;
  margin-bottom: var(--qt-space-2);
}
.version-value,
:deep(.base-content) {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
</style>
