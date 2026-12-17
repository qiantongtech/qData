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
    :steps="stepsList"
    :active-step="step"
    :loading="detailLoading"
    :saving="saving"
    :next-loading="validating"
    :has-next-step="hasNextStep"
    :is-draft="isDraft"
    @saveDraft="handleSaveDraft"
    @back="handleBack"
    @stepChange="jumpToStep"
    @previous="previousStep"
    @next="nextStep"
    @submit="handleSubmit"
  >
    <div v-show="step === 0" class="qt-wizard__section">
      <DataLink
        :source-type="sourceDatasourceType"
        :sink-type="sinkDatasourceType"
        sync-mode="实时同步"
      />
      <BasicInfoForm
        ref="basicFormRef"
        :model-value="basicModel"
        @update:model-value="applyBasic"
      />
    </div>

    <EndpointPanel
      v-show="step === 1"
      ref="sourceRef"
      v-model="task.source.config"
      :connector-id="task.source.connectorId"
      :sink-connector-id="task.sink.connectorId"
      :insert-only-capture="insertOnlyCapture"
      direction="source"
      :draft-type="task.originType"
      class="qt-wizard__section"
      @schemaChange="handleSchemaChange('source', $event)"
    />

    <EndpointPanel
      v-show="step === 2"
      ref="sinkRef"
      v-model="task.sink.config"
      :connector-id="task.sink.connectorId"
      direction="sink"
      :upstream-fields="task.source.fields"
      :mapped-fields="mappedWarehouseFields"
      :upstream-table-name="upstreamTableName"
      :warehouse-context="warehouseContext"
      :draft-type="task.targetType"
      class="qt-wizard__section"
      @schemaChange="handleSchemaChange('sink', $event)"
    />

    <FieldMapping
      ref="mappingRef"
      v-show="step === 3"
      v-model="task.mappings"
      :source-fields="task.source.fields"
      :sink-fields="task.sink.fields"
      class="qt-wizard__section"
      @refresh="refreshFields"
      @validate="checkMappings"
    />

    <FieldRules
      v-show="step === 3"
      v-model="task.fieldRules"
      :source-fields="task.source.fields"
      :locked="ddlSyncEnabled"
      class="qt-wizard__section"
    />

    <RunConfigForm
      v-show="step === 4"
      v-model="task.runConfig"
      :server-id-capacity-error="serverIdCapacityError"
      class="qt-wizard__section"
    />
  </TaskWizard>
</template>

<script setup name="RealtimeSyncEditor">
/**
 * @file index.vue
 * @description 实时同步配置向导，协调表单、步骤及提交预览。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";

import { STEP_COUNT, useEditor } from "../useEditor.js";
import { parseTaskDetail } from "../payload.js";
import { getConnector } from "../connectors/index.js";
import { isDdlSyncEnabled } from "../model.js";

import TaskWizard from "../../components/taskWizard.vue";
import BasicInfoForm from "../components/basicInfoForm.vue";
import DataLink from "../../components/dataLink.vue";
import EndpointPanel from "../components/endpointPanel.vue";
import FieldMapping from "../../components/fieldMapping.vue";
import FieldRules from "../../components/fieldRules.vue";
import RunConfigForm from "../components/runConfigForm.vue";

const stepsList = [
  { title: "任务配置", id: 0 },
  { title: "输入配置", id: 1 },
  { title: "输出配置", id: 2 },
  { title: "字段映射", id: 3 },
  { title: "运行管理", id: 4 },
];

// 基本信息表单只负责这些键, 其余业务数据仍由本页持有
const BASIC_KEYS = [
  "catCode",
  "name",
  "description",
  "personCharge",
  "contactNumber",
  "releaseState",
];

const route = useRoute();
const router = useRouter();

const {
  step,
  task,
  serverIdCapacityError,
  basicFormRef,
  sourceRef,
  sinkRef,
  mappingRef,
  detailLoading,
  saving,
  validating,
  taskStatus,
  newTaskSession,
  insertOnlyCapture,
  loadTask,
  handleSchemaChange,
  refreshFields,
  checkMappings,
  previousStep,
  nextStep,
  jumpToStep,
  saveDraft,
  submit,
} = useEditor();

const hasNextStep = computed(() => step.value < STEP_COUNT - 1);

// 暂存(草稿)任务: 向导只在最后一步展示「确认并退出」
const isDraft = computed(() => taskStatus.value === "-1");

// 数据链路卡片按平台数据源类型展示: 新建任务由 add 页写入 config.datasourceType,
// 历史任务回退到连接器声明的默认类型
const sourceDatasourceType = computed(
  () =>
    task.source.config?.datasourceType ||
    getConnector(task.source.connectorId, "source")?.datasourceTypes?.[0] ||
    ""
);
const sinkDatasourceType = computed(
  () =>
    task.sink.config?.datasourceType ||
    getConnector(task.sink.connectorId, "sink")?.datasourceTypes?.[0] ||
    ""
);

const basicModel = computed(() =>
  BASIC_KEYS.reduce((model, key) => ({ ...model, [key]: task[key] }), {})
);

// 输入端已开启 DDL 结构变更同步: 两端表结构需完全一致, 字段处理规则整体锁定且不允许存在
const ddlSyncEnabled = computed(() =>
  isDdlSyncEnabled(task.source.config, getConnector(task.source.connectorId, "source")?.cdc, task.sink.connectorId)
);

// 输出端自动建表时目标表名默认沿用输入端选的表名:
// 仅 JDBC 类输入端有明确的选表字段(tables 单选取第一项), 其余输入端给空由用户自填
const upstreamTableName = computed(() => task.source.config?.tables?.[0] || "");
const mappedWarehouseFields = computed(() => {
  if (!["doris", "starrocks"].includes(task.sink.connectorId) || task.sink.config.target_table_mode !== "new" || !task.mappings.length) return undefined;
  const mappedIds = new Set(task.mappings.map(({ sinkFieldId }) => sinkFieldId));
  return task.sink.fields.filter(({ id }) => mappedIds.has(id));
});
const warehouseContext = computed(() => ({
  engine: import.meta.env.VITE_SEATUNNEL_ENGINE || "",
  newTask: newTaskSession.value,
  // 来源端已选的变更事件: 输出端据此判断目标表模型是否兼容
  captureEvents: task.source.config?.capture_events || [],
}));

/**
 * 写回基本信息表单的改动
 * @param {Object} value 表单给出的新配置
 */
function applyBasic(value) {
  BASIC_KEYS.forEach((key) => {
    task[key] = value[key];
  });
}

async function handleSaveDraft() {
  if (await saveDraft()) handleBack();
}

async function handleSubmit() {
  if (await submit()) handleBack();
}

function handleBack() {
  router.push("/dpp/realtimeIntegration");
}

onMounted(async () => {
  if (route.query.create === "1") {
    const initialTask = window.history.state?.realtimeIntegrationDraft;
    if (initialTask && String(initialTask.id) === String(route.query.id)) {
      Object.assign(task, parseTaskDetail(initialTask));
      newTaskSession.value = true;
    }
    await loadTask(route.query.id);
    return;
  }
  loadTask(route.query.id);
});
</script>
