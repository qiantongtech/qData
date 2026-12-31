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
  <div class="app-container" ref="app-container">
    <GuideTip tip-id="dpp/tasker/offlineIntegration.list" />
    <el-container>
      <QtTree
        :api="catApi"
        :editable="true"
        :extraParams="catTreeExtraParams"
        :leftWidth="leftWidth"
        placeholder="请输入任务类目名称"
        ref="DeptTreeRef"
        title="任务类目"
        wrapHeightClass=".main-content"
        @node-click="handleNodeClick"
      />
      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <!-- 搜索栏插槽 -->
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              :tableRef="tableRef"
              @reset="resetQuery"
            />
          </template>

          <!-- 顶部操作按钮插槽 -->
          <template #actions-data>
            <el-button
              type="primary"
              plain
              @click="handleAdd"
              v-hasPermi="['dpp:offlineDbSync:remove']"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="success"
              plain
              icon="CircleCheck"
              :loading="batchUpdating"
              :disabled="!canBatchEnable || batchUpdating"
              @click="handleBatchEnable"
              v-hasPermi="['dpp:offlineDbSync:edit']"
            >
              批量启用
            </el-button>
            <el-button
              type="warning"
              plain
              icon="CircleClose"
              :loading="batchUpdating"
              :disabled="!canBatchDisable || batchUpdating"
              @click="handleBatchDisable"
              v-hasPermi="['dpp:offlineDbSync:edit']"
            >
              批量禁用
            </el-button>
            <el-button
              type="primary"
              plain
              icon="VideoPlay"
              :loading="batchUpdating"
              :disabled="!canBatchStartSchedule || batchUpdating"
              @click="handleBatchStartSchedule"
              v-hasPermi="['dpp:offlineDbSync:edit']"
            >
              批量启用调度
            </el-button>
            <el-button
              type="warning"
              plain
              icon="VideoPause"
              :loading="batchUpdating"
              :disabled="!canBatchStopSchedule || batchUpdating"
              @click="handleBatchStopSchedule"
              v-hasPermi="['dpp:offlineDbSync:edit']"
            >
              批量暂停调度
            </el-button>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!selectedRows.length || batchUpdating"
              :loading="batchDeleteLoading"
              @click="handleBatchDelete"
              v-hasPermi="['dpp:offlineDbSync:remove']"
            >
              批量删除
            </el-button>
          </template>

          <!-- 表格组件 -->
          <qt-table
            v-bind="tableStore"
            ref="tableRef"
            :params="tableStore.params"
          >
            <!-- 任务信息列图标: 设计切图原色 -->
            <template #taskInfoIcon>
              <img :src="iconOffline" alt="" class="info-icon" />
            </template>
            <!-- 任务信息状态标签: 仅草稿展示, 启动中/运行中/成功等其他执行状态不展示 -->
            <template #taskStatus="{ row }">
              <StatusTag
                v-if="row.status == '-1'"
                size="small"
                class="ml5"
                status="draft"
              />
            </template>

            <!-- 任务信息列下方: 源库 -> 目标库流向, 与整库同步页 dataLink 同一组件口径 -->
            <template #dataLink="{ row }">
              <DatasourceLink
                :source-type="row.originType || row.datasourceType || ''"
                :source-label="row.originDb || '-'"
                :target-type="row.targetType || row.datasourceType || ''"
                :target-label="row.targetDb || '-'"
              />
            </template>

            <template #execution="{ row }">
              <ExecutionPlan
                :run-mode="row.runMode"
                :mode="row.executionMode"
                :expression="row.cronExpression"
              />
            </template>

            <!-- 最近执行信息: 标签旁放运行时长, 运行中在标签下方按描述样式追加一行同步速率 -->
            <template #lastRun="{ row }">
              <LastRunInfo
                :row="row"
                :status="isStarting(row) ? 'starting' : row.currentStatus"
                :starting="isStarting(row)"
                :running="isRunning(row)"
                :clickable="canViewLog(row)"
                @click="handleTaskLog(row)"
              />
            </template>

            <!-- 运行控制: 手动执行任务仅显示任务状态 -->
            <template #runControl="{ row }">
              <div class="flex-column fz12">
                <div
                  class="flex-center mb2"
                  v-hasPermi="['dpp:offlineDbSync:edit']"
                >
                  <span class="black-label mr5">任务状态:</span>
                  <el-switch
                    v-model="row.status"
                    active-color="#13ce66"
                    inactive-color="#ff4949"
                    active-value="1"
                    :inactive-value="getStatus(row.status)"
                    :disabled="!canToggleTaskStatus(row)"
                    @change="handleStatusChange(row)"
                  />
                </div>
                <div
                  v-if="!isManualExecution(row)"
                  class="flex-center"
                  v-hasPermi="['dpp:offlineDbSync:edit']"
                >
                  <span class="black-label mr5">调度状态:</span>
                  <el-tooltip
                    :content="scheduleDisabledReason(row)"
                    :disabled="canToggleSchedule(row)"
                    placement="top"
                  >
                    <el-switch
                      v-model="row.schedulerState"
                      active-color="#13ce66"
                      inactive-color="#ff4949"
                      active-value="1"
                      inactive-value="0"
                      :disabled="!canToggleSchedule(row)"
                      @change="handleschedulerState(row)"
                    />
                  </el-tooltip>
                </div>
              </div>
            </template>

            <!-- 操作列：任务详情、当前任务状态对应的操作、更多 -->
            <template #action="{ row }">
              <!-- 1. 任务详情: 始终可点击 -->
              <el-button
                link
                type="primary"
                icon="View"
                @click="handleDetail(row)"
                v-hasPermi="['dpp:offlineDbSync:detail']"
              >
                任务详情
              </el-button>
              <el-button
                v-if="isStarting(row)"
                link
                type="primary"
                loading
                disabled
              >
                启动中…
              </el-button>
              <template v-else-if="isRunning(row)">
                <el-button
                  v-if="canTerminate(row)"
                  link
                  type="danger"
                  icon="CircleClose"
                  :loading="Boolean(executeLoading[row.id])"
                  @click="handleTerminate(row)"
                  v-hasPermi="['dpp:offlineDbSync:edit']"
                >
                  终止运行
                </el-button>
              </template>
              <el-button
                v-else-if="String(row.status) === '1'"
                link
                type="primary"
                :loading="Boolean(executeLoading[row.id])"
                icon="VideoPlay"
                @click="handleExecuteOnce(row)"
                v-hasPermi="['dpp:offlineDbSync:once']"
              >
                立即执行
              </el-button>
              <el-button
                v-else-if="
                  canEditTask && ['-1', '0'].includes(String(row.status))
                "
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
              >
                配置任务
              </el-button>
              <!-- 3. 更多: popover 始终可展开 -->
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="table-action-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div class="butgdlist task-action-list">
                  <!-- 调度配置: 手动执行任务不展示, 已停用时可配置，已启用时禁用 -->
                  <el-button
                    v-if="!isManualExecution(row)"
                    link
                    type="primary"
                    :disabled="
                      row.status == '1' || isRunning(row) || isStarting(row)
                    "
                    icon="Clock"
                    @click="handleCrontab(row)"
                    v-hasPermi="['dpp:offlineDbSync:scheduler']"
                  >
                    调度配置
                  </el-button>
                  <!-- 暂停调度: 手动执行任务不展示, 调度已启用时展示, 任务未上线时禁用 -->
                  <el-button
                    v-if="!isManualExecution(row) && row.schedulerState == '1'"
                    link
                    type="primary"
                    :disabled="!canToggleSchedule(row)"
                    icon="VideoPause"
                    @click="handleScheduleToggle(row, '0')"
                    v-hasPermi="['dpp:offlineDbSync:edit']"
                  >
                    暂停调度
                  </el-button>
                  <!-- 启用调度: 手动执行任务不展示, 调度已暂停时展示, 任务未上线时禁用 -->
                  <el-button
                    v-else-if="!isManualExecution(row)"
                    link
                    type="primary"
                    :disabled="!canToggleSchedule(row)"
                    icon="VideoPlay"
                    @click="handleScheduleToggle(row, '1')"
                    v-hasPermi="['dpp:offlineDbSync:edit']"
                  >
                    启用调度
                  </el-button>
                  <el-button
                    :disabled="!row.taskInstanceId"
                    link
                    type="primary"
                    icon="DataLine"
                    @click="handleRunMetrics(row)"
                  >
                    运行指标
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    icon="Stopwatch"
                    :disabled="!row.taskInstanceId"
                    @click="handleInstance(row)"
                    v-hasPermi="['dpp:offlineDbSync:instance']"
                  >
                    执行实例
                  </el-button>
                  <!-- 运行日志: 有实例记录时始终可点击 -->
                  <el-button
                    :disabled="!canViewLog(row)"
                    link
                    type="primary"
                    icon="Document"
                    @click="handleTaskLog(row)"
                  >
                    {{ isRunning(row) ? "运行日志" : "查看日志" }}
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    :disabled="
                      row.status != '1' || isRunning(row) || isStarting(row)
                    "
                    icon="Refresh"
                    @click="handleRangeSupplement(row)"
                  >
                    范围补数
                  </el-button>
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="!canDeleteTask(row)"
                    :loading="deletingRowId === row.id"
                    @click="handleDelete(row)"
                    v-hasPermi="['dpp:offlineDbSync:remove']"
                  >
                    删除任务
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <OfflineSyncAddDialog
      v-model="addDialogVisible"
      @success="handleAddSuccess"
    />
    <el-dialog
      v-model="instanceVisible"
      title="执行实例"
      class="max-dialog"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @close="handleQuery"
    >
      <InstanceStatistics
        :task-id="instanceRow.id"
        :task-type="Number(OFFLINE_TASK_TYPE)"
      />
      <el-tabs v-model="instanceTab" class="mb15">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="运行中" name="running" />
        <el-tab-pane label="成功" name="success" />
        <el-tab-pane label="失败" name="failed" />
      </el-tabs>
      <OfflineInstanceList
        :task-id="instanceRow.id"
        :status="instanceStatusFilter"
        embedded
        hide-detail
        tip="展示当前离线同步任务的历史运行实例，每次执行任务时自动生成记录，可查看实例的执行状态、运行时长及运行日志，便于追踪任务执行情况和排查异常。"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="instanceVisible = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
    <TaskLogDialog
      ref="taskLogDialogRef"
      :title="taskLogTitle"
      :log-api="getSeaTunnelLiveLog"
    />
    <el-dialog
      v-model="metricsVisible"
      title="运行指标"
      width="1200px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <RunMetrics v-loading="metricsLoading" :data="metrics" />
      <template #footer>
        <div class="dialog-footer">
          <el-button
            type="primary"
            :loading="metricsLoading"
            @click="refreshMetrics"
          >
            刷 新
          </el-button>
          <el-button @click="metricsVisible = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog
      v-model="openCron"
      title="调度周期"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <ScheduleConfig dialog
        show-schedule-summary
        :expression="cronExpression"
        @hide="openCron = false"
        @fill="crontabFill"
      />
    </el-dialog>
  </div>
</template>

<script setup name="OfflineSyncList">
/**
 * @file index.vue
 * @description 离线集成任务列表，按 /dpp/etlTask/listDBSyncTask (type=1) 的
 *              DppEtlTaskRespVO 字段展示，运行控制与整库同步页共用同一套接口。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import ExecutionPlan from "../components/executionPlan.vue";
import LastRunInfo from "../components/lastRunInfo.vue";
import { useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import useUserStore from "@/store/system/user";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { checkPermi } from "@/utils/permission";
import DatasourceLink from "@/components/QtDatasource/DatasourceLink.vue";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import OfflineInstanceList from "@/views/dpp/instance/offlineIntegration/index.vue";
import InstanceStatistics from "@/views/dpp/components/logs/instanceStatistics.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import { getSeaTunnelLiveLog } from "@/api/dpp/instance/seatunnelLiveLog.js";
import RunMetrics from "@/views/dpp/instance/offlineIntegration/components/runMetrics.vue";
import OfflineSyncAddDialog from "./add/index.vue";
import {
  batchDeleteCheck,
  delDppEtlTask,
  updateReleaseJobTask,
  updateReleaseSchedule,
  releaseTaskCrontab,
  startDppEtlTask,
  stopDBSyncTask,
} from "@/api/dpp/task/index.js";
import {
  OFFLINE_TASK_TYPE,
  listOfflineSyncTask,
} from "@/api/dpp/task/offlineIntegration.js";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";
import { getDppEtlTaskInstance } from "@/api/dpp/instance/job.js";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat.js";

// 任务信息列图标: 设计切图原色(离线), 经 Vite 以 URL 方式引入后用 img 渲染
import iconOffline from "@/assets/modules/dpp/icons/task/offline.svg";

const router = useRouter();
const userStore = useUserStore();
const canEditTask = computed(() => checkPermi(["dpp:offlineDbSync:edit"]));
const { proxy } = getCurrentInstance();

// 运行状态搜索下拉用运行状态字典 dpp_task_current_status
const { dpp_task_current_status } = proxy.useDict("dpp_task_current_status");

// 离线任务没有暂停场景, 运行状态筛选项过滤掉字典中的「已暂停」
const statusFilterOptions = computed(() =>
  (dpp_task_current_status.value || []).filter((item) => item.value !== "pause")
);

const tableRef = ref(null);
const listPolling = useSyncListPolling(
  listOfflineSyncTask,
  (row) => isStarting(row) || isRunning(row),
  () => tableRef.value?.getList(),
  // 已上线且开启调度的任务会被调度器启动, 低频轮询以便列表及时展示运行状态
  (row) =>
    row.status == "1" && row.schedulerState == "1" && !isManualExecution(row)
);

const selectedRows = ref([]);
const addDialogVisible = ref(false);
const executeLoading = reactive({});
const isStarting = (row) =>
  executeLoading[row.id] === "starting" ||
  ["starting", "waiting"].includes(row.currentStatus);
const instanceVisible = ref(false);
const instanceRow = ref({});
// 执行实例弹窗状态页签: all 传空给列表接口, 其余按字典值过滤
const instanceTab = ref("all");
const instanceStatusFilter = computed(() =>
  instanceTab.value === "all" ? "" : instanceTab.value
);
const taskLogDialogRef = ref(null);
// 日志弹窗标题: 运行中为「运行日志」, 其他状态为「查看日志」
const taskLogTitle = ref("查看日志");
const metricsVisible = ref(false);
const metricsLoading = ref(false);
const metrics = ref({});
// 指标弹窗当前查看的任务行, 刷新按钮按该行重新取数
const metricsRow = ref({});

// 左树: 与向导第一步「任务类目」同一数据源, 点节点按 catCode 过滤列表
const catApi = {
  list: listAttTaskCat,
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};
const leftWidth = ref(280);
const DeptTreeRef = ref(null);
const catTreeExtraParams = computed(() => ({
  projectCode: userStore.projectCode,
  projectId: userStore.projectId,
}));

function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}

// 运行状态直接用后端 currentStatus, StatusTag 内部兜底空闲
const isRunning = (row) => row.currentStatus === "running";
// 执行计划口径与 ExecutionPlan 组件一致: runMode 1 自动调度, 2 手动执行
const isManualExecution = (row) => {
  switch (String(row.runMode)) {
    case "1":
      return false;
    case "2":
      return true;
    default:
      return row.executionMode === "MANUAL";
  }
};
const canDeleteTask = (row) =>
  ["-1", "0"].includes(String(row.status)) &&
  !isRunning(row) &&
  !isStarting(row);
const canTerminate = (row) =>
  row.status == "1" && isRunning(row) && Boolean(row.taskInstanceId);
const canToggleSchedule = (row) =>
  row.status == "1" && !isRunning(row) && !isStarting(row);
// 调度开关禁用原因, 悬浮提示用
const scheduleDisabledReason = (row) => {
  if (row.status != "1") return "任务未上线，无法开启调度";
  if (isStarting(row) || isRunning(row)) return "任务执行中，暂不可切换调度";
  return "";
};
// 任务状态开关: 启动中/运行中禁用, 其余状态(含草稿/下线/上线)均可修改
const canToggleTaskStatus = (row) => !isRunning(row) && !isStarting(row);

// 标签旁时长: 成功/失败是上次执行耗时, 加 "用时" 前缀; 运行中是当前运行时长, 不加
function durationText(row) {
  const prefix = ["success", "failed"].includes(row.currentStatus)
    ? "用时 "
    : "";
  return `${prefix}${row.duration}`;
}

// 运行中第二行描述: 写入条速与字节速率拼成一行, 形如 "写入 4,320 条/s · 18.6 MB / s"
function syncDescText(row) {
  const records =
    row.syncRateRecords === undefined ||
    row.syncRateRecords === null ||
    row.syncRateRecords === ""
      ? ""
      : `写入 ${Number(row.syncRateRecords).toLocaleString()} 条/s`;
  const bytes = formatSyncRate(row.syncRate);
  return (
    [records, bytes === "-" ? "" : bytes].filter(Boolean).join(" · ") || "-"
  );
}

function getStatus(status) {
  return status == "-1" ? "-1" : "0";
}

function handleSelectionChange(rows) {
  selectedRows.value = rows;
}

// 批量启用/禁用(上线/下线): 跳过已是目标状态、运行中的任务; 调度中的任务不能禁用, 文案与结果提示统一走 @/utils/batchEnable
const batchUpdating = ref(false);
const isTaskOnline = (row) => String(row?.status) === "1";
// 调度中(已开启调度)的任务不能禁用, 需先暂停调度
const isScheduling = (row) =>
  row.schedulerState == "1" && !isManualExecution(row);
const cannotDisable = (row) => !canToggleTaskStatus(row) || isScheduling(row);
const canBatchEnable = computed(() =>
  selectedRows.value.some(
    (row) => !isTaskOnline(row) && canToggleTaskStatus(row)
  )
);
const canBatchDisable = computed(() =>
  selectedRows.value.some((row) => isTaskOnline(row) && !cannotDisable(row))
);
function batchStatusOptions(releaseState) {
  return {
    rows: selectedRows.value,
    isEnabled: isTaskOnline,
    update: (row) =>
      updateReleaseJobTask({
        id: row.id,
        releaseState,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      }),
    entityName: "离线任务",
    unit: "个",
    loading: batchUpdating,
    onDone: () => handleQuery(),
  };
}
function handleBatchEnable() {
  return batchEnable({
    ...batchStatusOptions("1"),
    blocked: (row) => !canToggleTaskStatus(row),
    blockedReason: "运行中",
  });
}
function handleBatchDisable() {
  return batchDisable({
    ...batchStatusOptions("0"),
    blocked: cannotDisable,
    blockedReason: "调度中或运行中",
  });
}

// 批量启用/暂停调度: 仅任务状态为上线、非手动执行且未在运行的任务可操作, 跳过已是目标调度状态的任务
const isScheduleOn = (row) => String(row?.schedulerState) === "1";
const cannotToggleSchedule = (row) =>
  isManualExecution(row) || !canToggleSchedule(row);
const canBatchStartSchedule = computed(() =>
  selectedRows.value.some(
    (row) => !isScheduleOn(row) && !cannotToggleSchedule(row)
  )
);
const canBatchStopSchedule = computed(() =>
  selectedRows.value.some(
    (row) => isScheduleOn(row) && !cannotToggleSchedule(row)
  )
);
function batchScheduleOptions(schedulerState) {
  return {
    rows: selectedRows.value,
    isEnabled: isScheduleOn,
    update: (row) =>
      updateReleaseSchedule({
        id: row.id,
        schedulerState,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      }),
    entityName: "离线任务",
    unit: "个",
    blocked: cannotToggleSchedule,
    blockedReason: "未上线、手动执行或运行中",
    loading: batchUpdating,
    onDone: () => handleQuery(),
  };
}
function handleBatchStartSchedule() {
  return batchEnable({
    ...batchScheduleOptions("1"),
    action: "启用调度",
    doneState: "启用调度",
  });
}
function handleBatchStopSchedule() {
  return batchDisable({
    ...batchScheduleOptions("0"),
    action: "暂停调度",
    doneState: "暂停调度",
  });
}

// 表格配置: 列与 DppEtlTaskRespVO 字段一一对应
const tableStore = reactive({
  config: {
    initResquest: true,
    notPagination: false,
    // 排序参数由表格内部维护, 页面 params 不要再写 orderByColumn/isAsc, 否则会覆盖点击后的排序值
    sort: true,
    table: {
      rowKey: "id",
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  params: {
    type: OFFLINE_TASK_TYPE,
    name: "",
    originDb: "",
    targetDb: "",
    currentStatus: "",
    catCode: "",
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
  },
  func: listPolling.loadList,
  events: {
    // 启动中也继续轮询，直到实例进入运行或结束状态
    onDataLoaded: listPolling.onDataLoaded,
  },
  columns: [
    { type: "selection", width: 55 },
    {
      label: "编号",
      prop: "id",
      width: 80,
      sortable: true,
      sortableKey: "id",
    },
    {
      label: "任务信息",
      prop: "name",
      minWidth: 300,
      align: "left",
      info: {
        // iconSlot: "taskInfoIcon",
        title: "name",
        click: (row) => handleDetail(row),
        custom: "taskStatus",
      },
      // 源库 -> 目标库流向: slot 内容渲染在 info 块下方, 与整库同步页同一组件口径
      slot: "dataLink",
    },
    {
      label: "任务类目",
      prop: "catName",
      align: "left",
      width: 150,
    },
    {
      label: "最近执行信息",
      minWidth: 180,
      slot: "lastRun",
      align: "left",
      showHeaderTooltip: true,
    },
    {
      label: "运行控制",
      width: 140,
      align: "left",
      slot: "runControl",
    },
    {
      label: "执行计划",
      minWidth: 200,
      align: "left",
      slot: "execution",
    },
    {
      label: "负责人",
      prop: "personCharge",
      width: 130,
      align: "left",
      list: [{ prop: "personChargeName" }, { prop: "contactNumber" }],
    },
    {
      label: "最近执行时间",
      prop: "lastExecuteTime",
      width: 160,
      align: "left",
      sortable: true,
      sortableKey: "lastExecuteTime",
      date: true,
    },
    {
      label: "操作",
      slot: "action",
      width: 320,
      fixed: "right",
    },
  ],
});

// 数据连接类型口径, 与数据连接管理页 (da/datasource) 一致
const DatasourceFlag = "datasource";

// 搜索栏配置: originDb/targetDb 按数据连接类型筛选, 后端按 DATASOURCE_TYPE 过滤
const searchStore = reactive({
  items: [
    {
      label: "任务名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入任务名称" },
    },
    {
      label: "源数据库",
      prop: "originDb",
      component: {
        is: "DatasourceList",
        placeholder: "请选择源数据库",
        selectionMode: "type",
        hideTypeCount: true,
        flag: DatasourceFlag,
      },
    },
    {
      label: "目标数据库",
      prop: "targetDb",
      component: {
        is: "DatasourceList",
        placeholder: "请选择目标数据库",
        selectionMode: "type",
        hideTypeCount: true,
        flag: DatasourceFlag,
      },
    },
    {
      label: "运行状态",
      prop: "currentStatus",
      component: {
        is: "select",
        placeholder: "请选择运行状态",
        options: statusFilterOptions,
      },
    },
  ],
});

// 搜索操作
function handleQuery() {
  return tableRef.value?.getList();
}

function resetQuery() {
  tableStore.params.name = "";
  tableStore.params.originDb = "";
  tableStore.params.targetDb = "";
  tableStore.params.currentStatus = "";
  handleQuery();
}

// 新增操作: 弹窗只落任务基本信息与两端数据源类型
function handleAdd() {
  addDialogVisible.value = true;
}

// 新增会话携带真实草稿 ID 和初始配置。
function handleAddSuccess(initialTask, isConfigFlow = true) {
  addDialogVisible.value = false;
  handleQuery(); // 刷新列表
  if (isConfigFlow) {
    router.push({
      path: "/dpp/offlineIntegration/edit",
      query: { id: initialTask.id },
      state: {
        offlineIntegrationDraft: JSON.parse(JSON.stringify(initialTask)),
      },
    });
  }
}

// 编辑操作: 类型与配置由编辑页按 id 拉详情回填, URL 只带 id
function handleUpdate(row) {
  router.push({
    path: "/dpp/offlineIntegration/edit",
    query: { id: row.id },
  });
}

// 详情操作
function handleDetail(row) {
  router.push({
    path: "/dpp/offlineIntegration/detail",
    query: { id: row.id },
  });
}

// 二次确认文案: 操作影响与问句合并为一句, 与实例页同一口径
const CONFIRM_TEXT = {
  runOnce: (row) => ({
    title: "立即运行",
    message: `确定按照现有配置立即运行一次离线任务「${
      row.name || row.id
    }」吗？`,
    confirmButtonText: "确认运行",
  }),
  terminate: (row) => ({
    title: "终止运行",
    message: `终止后已写入的数据不会自动回滚，确定终止离线任务「${
      row.name || row.id
    }」的运行实例 #${row.taskInstanceId} 吗？`,
    confirmButtonText: "确认终止",
  }),
  remove: (name) => ({
    title: "删除任务",
    message: `删除后任务配置将无法恢复，确定要删除任务「${name}」吗？`,
    confirmButtonText: "确认删除",
  }),
};

// 二次确认: 正文用原生 VNode 渲染, 支持 \n 换行, 返回是否继续执行
function confirmAction(conf) {
  return ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, conf.message),
    conf.title,
    {
      confirmButtonText: conf.confirmButtonText,
      cancelButtonText: "取消",
      type: "warning",
    }
  )
    .then(() => true)
    .catch(() => false);
}

// ==================== 删除 ====================
// 行内"删除任务"(单条) 与 顶部"批量删除"共用同一套校验口径和同一个删除接口,
// 区别只有两点: 传进去的 rows 不同、按钮 loading 绑定的变量不同。
// 文案/提示颜色全部由 @/utils/batchDelete 内部统一, 业务侧不用再写 confirm。
const DELETE_BASE = {
  // 前端只校验状态: 未上线且没有运行中实例才可删
  blocked: (row) => !canDeleteTask(row),
  // 后端可删性校验, 返回 { canDeleteCount, cannotDeleteCount, canDeleteIds }
  checkApi: (ids) => batchDeleteCheck(ids),
  // 批量删除接口
  remove: (ids) => delDppEtlTask(ids),
  onSuccess: () => handleQuery(),
};

// 顶部"批量删除": 只要勾选就可以点, 能不能删交给 blocked + checkApi 判定
const batchDeleteLoading = ref(false);
function handleBatchDelete() {
  return batchDelete({
    ...DELETE_BASE,
    rows: selectedRows.value,
    loading: batchDeleteLoading,
  });
}

// 行内"删除任务": 只删这一行, 保留带任务名的确认文案, loading 只锁当前行
const deletingRowId = ref(null);
function handleDelete(row) {
  deletingRowId.value = row.id;
  return batchDelete({
    ...DELETE_BASE,
    rows: [row],
    texts: {
      title: "删除任务",
      confirm: () => CONFIRM_TEXT.remove(row.name).message,
      success: () => "删除成功",
      fail: () => "删除失败，任务未被删除，请修改后重试。",
    },
  }).finally(() => {
    deletingRowId.value = null;
  });
}

// 任务状态上下线: 与整库同步页同一接口, 提示口径与 stream.vue 一致, 失败或取消都回滚开关
async function handleStatusChange(row) {
  const on = row.status == "1";
  const text = on ? "上线" : "下线";
  try {
    await proxy.$modal.confirm(`确认要"${text}","${row.name}"离线任务吗？`);
  } catch {
    row.status = on ? "0" : "1";
    return;
  }
  try {
    await updateReleaseJobTask({
      id: row.id,
      releaseState: row.status,
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    proxy.$modal.msgSuccess("操作成功");
  } catch {
    row.status = on ? "0" : "1";
  }
  handleQuery();
}

// 调度状态开关: 与整库同步页同一接口, 提示口径与 stream.vue 一致, 失败或取消都回滚开关
async function handleschedulerState(row) {
  const on = row.schedulerState == "1";
  const text = on ? "上线" : "下线";
  try {
    await proxy.$modal.confirm(`确认要"${text}","${row.name}"离线调度状态吗？`);
  } catch {
    row.schedulerState = on ? "0" : "1";
    return;
  }
  try {
    await updateReleaseSchedule({
      id: row.id,
      schedulerState: row.schedulerState,
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    proxy.$modal.msgSuccess("操作成功");
  } catch {
    row.schedulerState = on ? "0" : "1";
  }
  handleQuery();
}

// 立即执行: 已上线的任务才允许手动补跑
async function handleExecuteOnce(row) {
  const id = row?.id;
  if (
    !id ||
    executeLoading[id] ||
    isStarting(row) ||
    isRunning(row) ||
    row.status != "1"
  )
    return;
  executeLoading[id] = true;
  try {
    if (!(await confirmAction(CONFIRM_TEXT.runOnce(row)))) return;
    if (isStarting(row) || isRunning(row)) return;
    executeLoading[id] = "starting";
    listPolling.resume();
    const res = await startDppEtlTask(id);
    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess(res?.msg || "启动请求已提交，正在启动任务");
    } else if (res) {
      proxy.$modal.msgWarning(res.msg || "执行失败，请联系管理员");
    }
  } catch (error) {
    if (error?.msg) proxy.$modal.msgWarning(error.msg);
  } finally {
    try {
      if (executeLoading[id] === "starting") await handleQuery();
    } finally {
      delete executeLoading[id];
    }
  }
}

async function handleTerminate(row) {
  const { id, taskInstanceId } = row;
  if (!canTerminate(row) || executeLoading[id]) return;
  executeLoading[id] = true;
  try {
    if (!(await confirmAction(CONFIRM_TEXT.terminate(row)))) return;
    const res = await stopDBSyncTask(taskInstanceId);
    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess("已提交终止请求");
      handleQuery();
    } else {
      proxy.$modal.msgWarning(res?.msg || "终止运行失败");
    }
  } catch (error) {
    if (error?.msg) proxy.$modal.msgWarning(error.msg);
  } finally {
    delete executeLoading[id];
  }
}

// 暂停/启用调度: 与调度状态开关同一接口, 二次确认后按目标状态落库并刷新列表
async function handleScheduleToggle(row, schedulerState) {
  const text = schedulerState === "1" ? "启用调度" : "暂停调度";
  try {
    await proxy.$modal.confirm(
      `确认要"${text}","${row.name}"离线任务的调度吗？`
    );
  } catch {
    return;
  }
  try {
    await updateReleaseSchedule({
      id: row.id,
      schedulerState,
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    proxy.$modal.msgSuccess("操作成功");
  } catch {
    return;
  }
  handleQuery();
}

// 仅当行数据带最新实例 id 时, 状态标签才可点击查看日志
function canViewLog(row) {
  return executeLoading[row.id] !== "starting" && Boolean(row.taskInstanceId);
}

function handleTaskLog(row) {
  taskLogTitle.value = isRunning(row) ? "运行日志" : "查看日志";
  taskLogDialogRef.value?.open(row.taskInstanceId);
}

// 执行实例弹窗复用离线任务实例列表(嵌入模式), 按当前任务 taskId 过滤
function handleInstance(row) {
  instanceRow.value = row;
  instanceTab.value = "all";
  instanceVisible.value = true;
}

// 调度周期: 复用公共 Crontab 组件, 填充表达式后落库
const openCron = ref(false);
const cronExpression = ref("");
const crontabRow = ref({});

function handleCrontab(row) {
  crontabRow.value = row;
  cronExpression.value = row.cronExpression || "";
  openCron.value = true;
}

async function crontabFill(value) {
  const res = await releaseTaskCrontab({
    id: crontabRow.value.id,
    crontab: value,
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
  });
  if (Number(res?.code) === 200) {
    proxy.$modal.msgSuccess("操作成功");
    handleQuery();
  } else {
    proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
  }
}

// 实例状态码 -> 运行指标弹窗的状态值, 与 model.js 的 INSTANCE_STATUS_OPTIONS 对齐
const INSTANCE_STATUS_BY_CODE = {
  0: "RUNNING",
  1: "RUNNING",
  6: "FAILED",
  7: "SUCCESS",
  12: "RUNNING",
  14: "RUNNING",
};

// 运行类型 commandType -> 执行方式: 6 调度执行, 5 补数执行, 其余按手动执行
function executionModeOf(commandType) {
  const code = String(commandType ?? "").trim();
  if (code === "6") return "SCHEDULE";
  if (code === "5") return "BACKFILL";
  return "MANUAL";
}

// 运行指标: 取列表行的最近实例 id, 按 /dpp/etlTaskInstance/{id} 拉实例指标后弹窗展示
async function handleRunMetrics(row) {
  if (!row.taskInstanceId) {
    proxy.$modal.msgWarning("该任务暂无运行实例，无法查看运行指标");
    return;
  }
  metricsRow.value = row;
  metricsVisible.value = true;
  metricsLoading.value = true;
  metrics.value = {};
  try {
    const res = await getDppEtlTaskInstance(row.taskInstanceId);
    const data = res?.data || {};
    metrics.value = {
      taskName: data.name,
      status: INSTANCE_STATUS_BY_CODE[String(data.status).trim()] || "NOT_RUN",
      // 运行指标弹窗的状态标签直接认 currentStatus (字典值), 不传会退化成 "-"
      currentStatus: data.currentStatus,
      executionMode: executionModeOf(data.commandType),
      startTime: data.startTime,
      endTime: data.endTime,
      // 实例详情接口不返回运行时长, 回退到任务列表行已算好的 duration
      duration: data.duration || row.duration,
      rows: { read: data.receivedCount, write: data.writeCount },
      bytes: { read: data.receivedBytes, write: data.writeBytes },
      rate: { read: data.receivedQps, write: data.writeQps },
      flow: {
        read: data.receivedBytesPerSecond,
        write: data.writeBytesPerSecond,
      },
    };
  } finally {
    metricsLoading.value = false;
  }
}

// 弹窗底部刷新: 重新拉当前任务的运行指标
function refreshMetrics() {
  if (metricsRow.value.taskInstanceId) handleRunMetrics(metricsRow.value);
}

// 范围补数接口尚未接入。
function handleRangeSupplement(row) {
  proxy.$modal.msg("开发中");
}

// 切换项目后按新项目重新取数
watch(
  () => userStore.projectId,
  () => {
    tableStore.params.projectId = userStore.projectId;
    tableStore.params.projectCode = userStore.projectCode;
    handleQuery();
  }
);
</script>

