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
    :steps="REALTIME_STEPS"
    :active-step="step"
    :loading="detailLoading"
    :saving="saving"
    :next-loading="validating"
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
      <BasicInfoForm
        ref="basicFormRef"
        :model-value="basicModel"
        :show-schedule="false"
        @update:model-value="applyBasic"
      />

      <DataLink
        :source-type="sourceDatasourceType"
        :sink-type="sinkDatasourceType"
        sync-mode="实时同步"
      />
    </div>

    <RealtimeInputForm
      v-show="step === 1"
      ref="inputFormRef"
      v-model="task.source.config"
      :connector-id="task.source.connectorId"
      :sink-type="sinkDatasourceType"
      v-model:source-tables="task.sourceTables"
      class="qt-wizard__section"
    />

    <RealtimeOutputForm
      v-show="step === 2"
      ref="outputFormRef"
      v-model="task.sink.config"
      :connector-id="task.sink.connectorId"
      :source-type="sourceDatasourceType"
      :source-tables="task.sourceTables"
      :selected-tables="task.source.config.selectedTables"
      :sync-scope="task.source.config.syncScope"
      class="qt-wizard__section"
    />

    <RealtimeRunForm
      v-show="step === 3"
      ref="runFormRef"
      v-model="task.runConfig"
      class="qt-wizard__section"
    />
  </TaskWizard>
</template>

<script setup name="RealtimeSyncEditor">
/**
 * @file realtime.vue
 * @description 实时整库同步配置向导，协调表单、步骤及提交。
 */
import { computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";

import {
  REALTIME_STEP_COUNT,
  REALTIME_STEPS,
  useRealtimeEditor,
} from "../useRealtimeEditor.js";
import { getConnector } from "../connectors/index.js";

import TaskWizard from "../../components/taskWizard.vue";
import BasicInfoForm from "../components/basicInfoForm.vue";
import DataLink from "../../components/dataLink.vue";
import RealtimeInputForm from "../components/realtimeInputForm.vue";
import RealtimeOutputForm from "../components/realtimeOutputForm.vue";
import RealtimeRunForm from "../components/realtimeRunForm.vue";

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
} = useRealtimeEditor();

const hasNextStep = computed(() => step.value < REALTIME_STEP_COUNT - 1);

// 暂存(草稿)任务: 向导只在最后一步展示「确认并退出」
const isDraft = computed(() => taskStatus.value === "-1");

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
  await saveDraft();
}

async function handleSubmit() {
  if (await submit()) handleBack();
}

function handleBack() {
  router.push("/dpp/integratioTask/realtimeSyncTask");
}

onMounted(async () => {
  if (route.query.create === "1") {
    const initialTask = window.history.state?.realtimeSyncTaskDraft;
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
