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

<!-- 右侧边栏 -->
<template>
  <el-dialog
    v-model="visibleDialog"
    draggable
    class="medium-dialog"
    :title="title"
    destroy-on-close
    width="1200px"
  >
    <QtGuideTipPanel type="primary">
      <template #title-append>
        <span v-if="activeTab === 'all'">
          当前共有 运行中
          <span class="clickable" @click="openLatestRunningTaskLog">{{
            runningCount
          }}</span>
          个， 成功
          <span class="success">{{ successCount }}</span> 个， 失败
          <span class="failed">{{ failedCount }}</span> 个实例
        </span>
        <span v-else-if="activeTab === 'running'">
          当前共有
          <span class="clickable" @click="openLatestRunningTaskLog">{{
            totalCount
          }}</span>
          个实例运行中
        </span>
        <span v-else-if="activeTab === 'success'">
          当前共有
          <span class="success">{{ totalCount }}</span>
          个实例成功
        </span>
        <span v-else-if="activeTab === 'failed'">
          当前共有
          <span class="failed">{{ totalCount }}</span>
          个实例失败
        </span>
      </template>
      <template #append>
        <div class="refresh-info">
          <span class="refresh-time">最后刷新时间：{{ lastRefreshTime }}</span>
          <el-button
            :icon="Refresh"
            link
            type="primary"
            :loading="isLoading"
            @click="handleRefresh"
          ></el-button>
        </div>
      </template>
    </QtGuideTipPanel>
    <div class="tabs-header">
      <el-tabs
        v-model="activeTab"
        @tab-change="handleTabChange"
        class="instance-tabs"
      >
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="运行中" name="running" />
        <el-tab-pane label="成功" name="success" />
        <el-tab-pane label="失败" name="failed" />
      </el-tabs>
    </div>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #taskInstanceName="scope">
        {{ scope.row.name || "-" }}
      </template>
      <template #commandType="scope">
        <qt-dict-tag
          :options="dpp_etl_task_instance_command_type"
          :value="scope.row.commandType.trim()"
        />
      </template>
      <template #status="scope">
        <div @click="logDetailCatList(scope.row)">
          <StatusTag :status="scope.row.currentStatus.trim()" />
        </div>
      </template>
      <template #startTime="scope">
        <span>{{
          parseTime(scope.row.startTime, "{y}-{m}-{d} {h}:{i}") || "-"
        }}</span>
      </template>
      <template #endTime="scope">
        <span>{{
          parseTime(scope.row.endTime, "{y}-{m}-{d} {h}:{i}") || "-"
        }}</span>
      </template>
      <template #extractionCount> - </template>
      <template #writeCount> - </template>
      <template #personChargeName="scope">
        {{ scope.row.personChargeName || "-" }}
      </template>
      <template #handle="{ row }">
        <el-button v-if="python && String(row.status) === '7'" :loading="loadingOutputId === row.id" link type="primary" @click="showOutputs(row.id)">
          {{ t("dpp.python.outputs") }}
        </el-button>
        <el-button
          link
          type="primary"
          icon="View"
          @click="logDetailCatList(row)"
          >{{
            String(row.status ?? "").trim() === "1" ? "实时日志" : "查看日志"
          }}</el-button
        >
        <el-button
          link
          type="warning"
          @click="handleExport(row)"
          icon="Download"
          @mousedown="(e) => e.preventDefault()"
        >
          下载日志
        </el-button>
        <el-popover
          v-if="taskType === 5"
          v-model:visible="row.actionsVisible"
          placement="bottom"
          :width="150"
          trigger="click"
          popper-class="table-action-popover"
        >
          <template #reference>
            <el-button link type="primary" icon="ArrowDown">更多</el-button>
          </template>
          <div class="butgdlist task-action-list">
            <el-button
              v-hasPermi="['dpp:allDbSyncInstance:query']"
              class="btn-icon-offset" link type="primary" icon="View"
              @click="handleSyncAction(row, 'detail')"
            >详情</el-button>
            <el-button link type="primary" icon="DataLine" @click="handleSyncAction(row, 'metrics')">
              运行指标
            </el-button>
            <el-button v-if="syncRunStatus(row) === 'starting'" link type="primary" loading disabled>
              启动中…
            </el-button>
            <el-button
              v-for="key in syncActions(row)" :key="key"
              link :type="runActions[key].type" :icon="runActions[key].icon"
              :disabled="key === 'resume' && row.savedPoint === false"
              @click="handleSyncAction(row, key)"
            >
              {{ runActions[key].label }}
            </el-button>
          </div>
        </el-popover>
      </template>
    </qt-table>
    <template #footer>
      <div class="dialog-footer-right">
        <el-button @click="visibleDialog = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog v-if="python" v-model="outputVisible" :title="t('dpp.python.outputs')" width="520px" append-to-body>
    <el-table :data="outputs" :empty-text="t('dpp.python.noOutputs')">
      <el-table-column prop="name" :label="t('dpp.python.name')" />
      <el-table-column prop="value" :label="t('dpp.python.value')" />
    </el-table>
  </el-dialog>
  <TaskLogDialog ref="logDialogRef" />
</template>

<script setup>
/**
 * Instance 组件
 * 用于展示任务实例列表的弹窗，支持按状态筛选、刷新、查看日志和下载日志功能。
 *
 * @props {
 *   visible: boolean; // 控制弹窗的显示与隐藏，通过 v-model 双向绑定
 *   title: string;    // 弹窗的标题
 *   taskType: number; // 任务类型
 *   data: Object;     // 任务相关数据，至少包含任务ID `id`
 * }
 *
 * @emits {
 *   (event: 'update:visible', value: boolean): void; // 更新弹窗可见状态
 * }
 */
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  reactive,
  getCurrentInstance,
} from "vue";
import {
  getPythonOutputs,
  listDppEtlTaskInstance,
  getEtlTaskInstanceStatistics,
} from "@/api/dpp/instance/job";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import { canStartSyncInstance, syncRunStatus } from "@/utils/dpp/model.js";
import { CONFIRM_TEXT } from "@/utils/dpp/instance/model.js";
import {
  stopSynchronizeInstance, pauseSynchronizeInstance,
  resumeSynchronizeInstance, forceStopSynchronizeInstance,
} from "@/api/dpp/instance/synchronize.js";
import TaskLogDialog from "./taskLog.vue";
import {
  getRunTaskInstance,
  getLogByTaskInstanceId,
  startDppEtlTask,
} from "@/api/dpp/task/index.js";
import request from "@/utils/request";
import { Refresh } from "@element-plus/icons-vue";
import { parseTime } from "@/utils/anivia";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";

const router = useRouter();
const { proxy } = getCurrentInstance();
const { dpp_etl_node_instance } = proxy.useDict("dpp_etl_node_instance");
const { dpp_etl_node_type, dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_node_type",
  "dpp_etl_task_instance_command_type"
);
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  taskType: { type: Number, default: 1 },
  python: Boolean,
  data: { type: Object, default: () => ({}) },
});

const { t } = useI18n();
const outputVisible = ref(false);
const outputs = ref([]);
const loadingOutputId = ref(null);

async function showOutputs(id) {
  loadingOutputId.value = id;
  try {
    const { data } = await getPythonOutputs(id);
    if (loadingOutputId.value !== id || !props.visible) return;
    outputs.value = Object.entries(data || {}).map(([name, value]) => ({ name, value }));
    outputVisible.value = true;
  } finally {
    if (loadingOutputId.value === id) loadingOutputId.value = null;
  }
}

const tableRef = ref(null);
const logDialogRef = ref(null);
const activeTab = ref("all");
const totalCount = ref(0); // This will hold the count for the current active tab
const lastRefreshTime = ref(parseTime(new Date()));

// These counts will be updated directly from the statistics API
const runningCount = ref(0);
const successCount = ref(0);
const failedCount = ref(0);
const isLoading = ref(false); // New loading state variable

async function fetchStatistics() {
  if (props.data.id) {
    // Ensure taskId is available
    const response = await getEtlTaskInstanceStatistics({
      taskId: props.data.id,
      taskType: props.taskType,
      projectId: props.data.projectId,
      projectCode: props.data.projectCode,
    });
    if (response.code === 200) {
      runningCount.value = response.data.runningCount;
      successCount.value = response.data.successCount;
      failedCount.value = response.data.failCount; // API returns failCount
      lastRefreshTime.value = response.data.refreshTime; // Update refresh time from API
      // When activeTab is 'all', totalCount should reflect allCount from statistics API
      if (activeTab.value === "all") {
        totalCount.value = response.data.allCount;
      }
    }
  }
}

const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      rowKey: "id",
      height: "525px",
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 150, sortable: true },
    {
      label: "任务名称",
      prop: "name",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行类型",
      prop: "commandType",
      width: 100,
      slot: "commandType",
    },
    { label: "执行状态", prop: "status", width: 100, slot: "status" },
    {
      label: "当前节点",
      prop: "currentNode",
      width: 100,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "开始时间",
      prop: "startTime",
      width: 160,
      sortable: true,
      date: true,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "运行时长",
      prop: "duration",
      width: 100,
    },
    {
      label: "操作",
      width: props.taskType === 5 ? 240 : 200,
      className: props.taskType === 5 ? "sync-instance-actions" : undefined,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: async (params) => {
    const queryParams = { ...params };
    if (!queryParams.taskId) {
      totalCount.value = 0; // Ensure totalCount is 0 if no taskId
      return { data: { rows: [], total: 0 } };
    }

    if (queryParams.status === "all") {
      queryParams.status = undefined;
    }

    const response = await listDppEtlTaskInstance(queryParams);
    const rows = Array.isArray(response.data)
      ? response.data
      : response.data?.rows || [];
    totalCount.value = response.data?.total || rows.length;
    return response;
  },
  params: {
    nodeId: undefined,
    taskId: undefined,
    status: undefined,
  },
});

const runActions = {
  retry: { label: "重新执行", type: "primary", icon: "VideoPlay", run: (row) => startDppEtlTask(row.taskId) },
  stop: { label: "终止运行", type: "danger", icon: "CircleClose", run: stopSynchronizeInstance },
  pause: { label: "暂停任务", type: "warning", icon: "VideoPause", run: pauseSynchronizeInstance },
  resume: { label: "恢复任务", type: "success", icon: "RefreshRight", run: resumeSynchronizeInstance },
  forceStop: { label: "终止运行", type: "danger", icon: "CircleClose", run: forceStopSynchronizeInstance },
};

function processTypeOf(row) {
  return String(row.processType ?? props.data.processType ?? "2");
}

function syncActions(row) {
  if (!row.id) return [];
  const realtime = processTypeOf(row) === "1";
  const status = syncRunStatus(row);
  if (status === "running") return realtime ? ["pause", "forceStop"] : ["stop"];
  if (realtime && status === "pause") return ["resume", "forceStop"];
  if (row.taskId && canStartSyncInstance(row) && !(realtime && status === "stopped")) return ["retry"];
  return [];
}

async function handleSyncAction(row, key) {
  row.actionsVisible = false;
  if (key === "detail") {
    const failure = await router.push({
      path: "/dpp/instance/synchronize/detail",
      query: { id: row.id, index: row.id, processType: processTypeOf(row) },
    });
    if (!failure) visibleDialog.value = false;
    return;
  }
  if (key === "metrics") {
    emit("metrics", row);
    return;
  }
  const confirm = CONFIRM_TEXT[key];
  const accepted = await ElMessageBox.confirm(confirm.ask(row), confirm.title, {
    confirmButtonText: confirm.confirmText, cancelButtonText: "取消", type: "warning",
  }).then(() => true, () => false);
  if (!accepted || !syncActions(row).includes(key) || (key === "resume" && row.savedPoint === false)) return;
  const res = await runActions[key].run({ id: row.id, taskId: row.taskId });
  if (Number(res?.code) === 200) {
    proxy.$modal.msgSuccess("操作成功");
    handleRefresh();
  } else {
    proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
  }
}

/** 导出按钮操作 */
async function handleExport(row) {
  proxy.download(
    "/dpp/etlTaskInstance/downloadLog",
    {
      taskInstanceId: row.id,
    },
    `${row.name}.log`
  );
}

async function logDetailCatList(row) {
  if (logDialogRef.value) {
    logDialogRef.value.open(row.id);
  }
}

async function openLatestRunningTaskLog() {
  try {
    const response = await listDppEtlTaskInstance({
      taskId: props.data.id,
      taskType: props.taskType,
      projectId: props.data.projectId,
      projectCode: props.data.projectCode,
      status: "running",
      pageNum: 1,
      pageSize: 1,
    });
    if (
      response.code === 200 &&
      response.data.rows &&
      response.data.rows.length > 0
    ) {
      logDetailCatList(response.data.rows[0]);
    } else {
      proxy.$modal.msgWarning("没有找到运行中的任务实例。");
    }
  } catch (error) {
    console.error("获取最新运行中任务失败:", error);
    proxy.$modal.msgError("获取最新运行中任务失败。");
  }
}

function handleRefresh() {
  isLoading.value = true;
  Promise.all([
    fetchStatistics(), // Fetch statistics
    tableRef.value?.getList(), // Refresh table data
  ]).finally(() => (isLoading.value = false));
}

function handleTabChange(tabName) {
  if (tabName === "all") {
    tableStore.params.status = undefined;
  } else {
    tableStore.params.status = tabName;
  }
  tableRef.value?.getList();
}

const emit = defineEmits(["update:visible", "confirm", "metrics"]);

watch(
  () => props.visible,
  (newVal) => {
    outputVisible.value = false;
    loadingOutputId.value = null;
    if (newVal) {
      if (props.taskType === 3) {
        tableStore.columns.find((item) => item.slot === "handle").width = props.python ? 300 : 200;
      }
      isLoading.value = true; // Set loading true when dialog opens
      activeTab.value = "all";
      totalCount.value = 0; // Reset before fetching
      tableStore.params.taskId = props.data.id;
      tableStore.params.taskType = props.taskType;
      tableStore.params.projectId = props.data.projectId;
      tableStore.params.projectCode = props.data.projectCode;
      tableStore.params.status = undefined;
      Promise.all([
        fetchStatistics(), // Call to fetch statistics
        tableRef.value?.getList(), // And refresh table data
      ]).finally(() => (isLoading.value = false));
    }
  }
);

// 计算属性处理 v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});
</script>

<style lang="scss" scoped>
:deep(td.sync-instance-actions > .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--qt-space-2);
  white-space: nowrap;

  > .el-button + .el-button {
    margin-left: 0;
  }
}

.refresh-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}

.success {
  color: var(--qt-status-success);
}

.failed {
  color: var(--qt-status-danger);
}
.dialog-footer-right {
  text-align: right;
}
</style>
