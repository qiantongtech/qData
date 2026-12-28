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
  <TaskWizard
    class="db-sync-editor"
    :steps="STEPS"
    :active-step="step"
    :loading="detailLoading"
    :saving="saving"
    :next-loading="validating || (step === 2 && targetMatching)"
    :next-disabled="step === 2 && targetMatchBlocked"
    :submit-disabled="targetMatching || (step === 2 && targetMatchBlocked)"
    :has-next-step="hasNextStep"
    :is-draft="isDraft"
    @saveDraft="handleSaveDraft"
    @back="handleBack"
    @previous="previousStep"
    @next="nextStep"
    @stepChange="jumpToStep"
    @submit="handleSubmit"
  >
    <div v-show="step === 0" class="qt-wizard__section">
      <DataLink
        :source-type="sourceDatasourceType"
        :sink-type="sinkDatasourceType"
        sync-mode="离线同步"
      />
      <BasicInfoForm
        ref="basicFormRef"
        :model-value="basicModel"
        @update:model-value="applyBasic"
      />
    </div>

    <component
      :is="inputFormComponent"
      v-show="step === 1"
      ref="inputFormRef"
      v-model="task.source.config"
      :connector-id="task.source.connectorId"
      :target-connector-id="task.sink.connectorId"
      :parallelism="task.runConfig.parallelism"
      v-model:source-tables="task.sourceTables"
      class="qt-wizard__section"
    />

    <component
      :is="outputFormComponent"
      v-show="step === 2"
      ref="outputFormRef"
      v-model="task.sink.config"
      :connector-id="task.sink.connectorId"
      :source-connector-id="task.source.connectorId"
      :source-tables="task.sourceTables"
      :selected-tables="task.source.config.selectedTables"
      :sync-scope="task.source.config.syncScope"
      :frozen-tables="task.source.config.frozenTables"
      :source-form="outputSourceForm"
      class="qt-wizard__section"
    />

    <RunConfigForm
      v-show="step === 3"
      ref="runFormRef"
      v-model="task.runConfig"
      class="qt-wizard__section"
    />
  </TaskWizard>

  <GlobalParamsDialog
    v-model:visible="globalParamsVisible"
    v-model:list="task.globalParams"
  />
</template>

<script setup name="OfflineSyncEditor">
/**
 * @file index.vue
 * @description 离线集成配置向导，协调表单、步骤及提交预览。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, onMounted, provide, ref } from "vue";
import { useRoute, useRouter } from "vue-router";

import { STEP_COUNT, STEPS, useEditor } from "../useEditor.js";
import { getConnector } from "../connectors/index.js";

import TaskWizard from "../../components/taskWizard.vue";
import BasicInfoForm from "../components/basicInfoForm.vue";
import DataLink from "../../components/dataLink.vue";
import OfflineInputForm from "../components/offlineInputForm.vue";
import OfflineOutputForm from "../components/offlineOutputForm.vue";
import DorisOfflineInputForm from "../connectors/doris/sourceForm.vue";
import DorisOfflineOutputForm from "../connectors/doris/sinkForm.vue";
import StarRocksOfflineInputForm from "../connectors/starrocks/offlineInputForm.vue";
import StarRocksOfflineOutputForm from "../connectors/starrocks/offlineOutputForm.vue";
import RunConfigForm from "../components/runConfigForm.vue";
import GlobalParamsDialog from "../components/globalParamsDialog.vue";
import { MOCK_TASK_BUILDERS } from "../mockTask.js";

const route = useRoute();
const router = useRouter();

const {
  step,
  task,
  basicFormRef,
  inputFormRef,
  outputFormRef,
  runFormRef,
  detailLoading,
  saving,
  validating,
  taskStatus,
  basicModel,
  applyBasic,
  initFromDraft,
  loadTask,
  previousStep,
  nextStep,
  jumpToStep,
  saveDraft,
  submit,
} = useEditor();

const inputForms = {
  doris: DorisOfflineInputForm,
  starrocks: StarRocksOfflineInputForm,
};
const outputForms = {
  doris: DorisOfflineOutputForm,
  starrocks: StarRocksOfflineOutputForm,
};
const inputFormComponent = computed(
  () => inputForms[task.source.connectorId] ?? OfflineInputForm
);
const outputFormComponent = computed(
  () => outputForms[task.sink.connectorId] ?? OfflineOutputForm
);
const outputSourceForm = computed(() =>
  outputFormComponent.value === OfflineOutputForm
    ? inputFormRef.value?.getData() ?? task.source.config
    : task.source.config
);

const globalParamsVisible = ref(false);
// 过滤条件编辑器的「任务参数」: 只读注入, 避免向各连接器输入表单逐层透传
provide(
  "syncTaskGlobalParams",
  computed(() => task.globalParams || [])
);

const hasNextStep = computed(() => step.value < STEP_COUNT - 1);
const targetMatching = computed(() =>
  Boolean(outputFormRef.value?.targetMatching)
);
const targetMatchBlocked = computed(
  // 临时联调: 输出步目标表匹配阻塞校验先去掉, 恢复时还原为 Boolean(outputFormRef.value?.existingTargetMatchIssue)
  () => false
);

// 暂存(草稿)任务: 向导只在最后一步展示「确认并退出」
const isDraft = computed(() => taskStatus.value === "-1");

// 数据链路卡片按平台数据源类型展示: 新建任务由 add 页写入 config.datasourceType,
// 历史任务回退到连接器声明的默认类型
const sourceDatasourceType = computed(
  () =>
    task.source.config?.datasourceType ||
    getConnector(task.source.connectorId)?.datasourceTypes?.[0] ||
    ""
);
const sinkDatasourceType = computed(
  () =>
    task.sink.config?.datasourceType ||
    getConnector(task.sink.connectorId)?.datasourceTypes?.[0] ||
    ""
);

async function handleSaveDraft() {
  if (await saveDraft()) handleBack();
}

async function handleSubmit() {
  if (await submit()) handleBack();
}

function handleBack() {
  router.push("/dpp/integratioTask/realtimeSyncTask");
}

onMounted(async () => {
  // 联调临时假数据: 不请求后端详情, 直接用本地假草稿填充向导
  const mockBuilder = MOCK_TASK_BUILDERS[String(route.query.id)];
  if (mockBuilder) {
    initFromDraft(mockBuilder());
    taskStatus.value = "-1";
    return;
  }
  if (route.query.create === "1") {
    const initialTask = window.history.state?.synchronizeTaskDraft;
    if (initialTask && String(initialTask.id) === String(route.query.id)) {
      initFromDraft(initialTask);
    }
    // 与 offline 同口径: 校验草稿后仍拉详情兜底回填（详情缺失时保留草稿状态）
    await loadTask(route.query.id);
    return;
  }
  loadTask(route.query.id);
});
</script>
