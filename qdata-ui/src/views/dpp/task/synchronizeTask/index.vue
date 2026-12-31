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
    <GuideTip tip-id="dpp/tasker/synchronizeTask.list" />
    <el-container>
      <QtTree
        ref="DeptTreeRef"
        :api="catApi"
        :editable="true"
        :extraParams="catTreeExtraParams"
        :leftWidth="leftWidth"
        placeholder="请输入任务类目名称"
        title="任务类目"
        wrapHeightClass=".main-content"
        @node-click="handleNodeClick"
      />
      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <!-- 搜索区: 筛选条件在上, 与原型结构一致 -->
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
              v-hasPermi="['dpp:realTimeDbSync:remove']"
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
              v-hasPermi="['dpp:realTimeDbSync:edit']"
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
              v-hasPermi="['dpp:realTimeDbSync:edit']"
            >
              批量禁用
            </el-button>
            <el-button
              v-if="isOffline"
              type="primary"
              plain
              icon="VideoPlay"
              :loading="batchUpdating"
              :disabled="!canBatchStartSchedule || batchUpdating"
              @click="handleBatchStartSchedule"
              v-hasPermi="['dpp:realTimeDbSync:edit']"
            >
              批量启用调度
            </el-button>
            <el-button
              v-if="isOffline"
              type="warning"
              plain
              icon="VideoPause"
              :loading="batchUpdating"
              :disabled="!canBatchStopSchedule || batchUpdating"
              @click="handleBatchStopSchedule"
              v-hasPermi="['dpp:realTimeDbSync:edit']"
            >
              批量暂停调度
            </el-button>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!selectedRows.length || batchUpdating"
              @click="handleBatchDelete"
              v-hasPermi="['dpp:realTimeDbSync:remove']"
            >
              批量删除
            </el-button>
          </template>

          <qt-table
            v-bind="tableStore"
            ref="tableRef"
            :params="tableStore.params"
          >
            <!-- 任务信息状态标签: 草稿给草稿, 运行中给运行中, 成功等其他执行状态不展示 -->
            <template #taskStatus="{ row }">
              <StatusTag
                v-if="row.status == '-1'"
                size="small"
                class="ml5"
                status="draft"
              />
            </template>

            <!-- 任务信息列下方: 源库 -> 目标库流向, 与离线集成页 dataLink 同一组件口径 -->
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
                :status="instanceStatus(row)"
                :starting="isStarting(row)"
                :running="isRunning(row)"
                :clickable="canViewLog(row)"
                @click="handleTaskLog(row)"
              />
            </template>
            <!-- 运行控制: 仅离线页签的自动调度任务显示调度状态 -->
            <template #runControl="{ row }">
              <div class="flex-column fz12">
                <div
                  class="flex-center"
                  v-hasPermi="['dpp:realTimeDbSync:edit']"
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
                <!-- 离线页签固定两行, 手动执行任务的调度位显示 - -->
                <div
                  class="flex-center mt2"
                  v-if="isOffline && !isManualExecution(row)"
                  v-hasPermi="['dpp:realTimeDbSync:edit']"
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
                      @change="handleScheduleChange(row)"
                    />
                  </el-tooltip>
                </div>
              </div>
            </template>

            <template #action="{ row }">
              <!-- 1. 任务详情: 始终可点击 -->
              <el-button
                link
                type="primary"
                icon="View"
                @click="handleDetail(row)"
                v-hasPermi="['dpp:realTimeDbSync:detail']"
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
              <!-- 2. 运行中/已暂停: 终止运行, 与实时同步列表的强制停止同一口径 -->
              <el-button
                v-else-if="canTerminate(row)"
                link
                type="danger"
                icon="CircleClose"
                :loading="Boolean(runLoading[row.id])"
                @click="handleRun(row, 'terminate')"
                v-hasPermi="['dpp:realTimeDbSync:edit']"
              >
                终止运行
              </el-button>
              <!-- 3. 已上线: 立即执行 -->
              <el-button
                v-else-if="String(row.status) === '1'"
                link
                type="primary"
                icon="VideoPlay"
                :loading="Boolean(runLoading[row.id])"
                @click="handleRun(row, isOffline ? 'runOnce' : 'start')"
                v-hasPermi="['dpp:realTimeDbSync:once']"
              >
                立即执行
              </el-button>
              <!-- 4. 草稿/已下线: 配置任务 -->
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
                  <!-- 调度配置: 仅离线页签且非手动执行, 已启用时置灰 -->
                  <el-button
                    v-if="isOffline && !isManualExecution(row)"
                    link
                    type="primary"
                    :disabled="
                      isOnline(row) || isRunning(row) || isStarting(row)
                    "
                    icon="Clock"
                    @click="handleCrontab(row)"
                    v-hasPermi="['dpp:realTimeDbSync:scheduler']"
                  >
                    调度配置
                  </el-button>
                  <!-- 暂停/启用调度: 手动执行任务无调度, 不展示 -->
                  <el-button
                    v-if="
                      isOffline &&
                      !isManualExecution(row) &&
                      row.schedulerState == '1'
                    "
                    link
                    type="primary"
                    :disabled="!canToggleSchedule(row)"
                    icon="VideoPause"
                    @click="handleScheduleToggle(row, '0')"
                    v-hasPermi="['dpp:realTimeDbSync:edit']"
                  >
                    暂停调度
                  </el-button>
                  <el-button
                    v-else-if="isOffline && !isManualExecution(row)"
                    link
                    type="primary"
                    :disabled="!canToggleSchedule(row)"
                    icon="VideoPlay"
                    @click="handleScheduleToggle(row, '1')"
                    v-hasPermi="['dpp:realTimeDbSync:edit']"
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
                    v-hasPermi="['dpp:realTimeDbSync:instance']"
                  >
                    执行实例
                  </el-button>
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
                    type="danger"
                    icon="Delete"
                    :disabled="!canDeleteTask(row)"
                    @click="handleDelete(row)"
                    v-hasPermi="['dpp:realTimeDbSync:remove']"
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

    <SynchronizeTaskAddDialog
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
      <InstanceStatistics :task-id="instanceRow.id" :task-type="5" />
      <el-tabs v-model="instanceTab" class="mb15">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="运行中" name="running" />
        <el-tab-pane label="成功" name="success" />
        <el-tab-pane label="失败" name="failed" />
      </el-tabs>
      <SynchronizeInstanceList
        :task-id="instanceRow.id"
        :process-type="instanceRow.processType"
        :status="instanceStatusFilter"
        embedded
        hide-detail
        tip="展示当前整库同步任务的历史运行实例，每次执行任务时自动生成记录，可查看实例的执行状态、运行时长及运行日志，便于追踪任务执行情况和排查异常。"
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
      <RunMetrics
        v-if="metricsVisible"
        :instance-id="metricsInstance.id"
        :status="metricsInstance.status"
      />
      <template #footer>
        <el-button @click="metricsVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <el-dialog
      title="调度周期"
      v-model="openCron"
      :append-to="$refs['app-container']"
      :appendTo="'#app'"
      destroy-on-close
      draggable
    >
      <ScheduleConfig dialog
        show-schedule-summary
        ref="crontabRef"
        :expression="cronExpression"
        @hide="openCron = false"
        @fill="crontabFill"
      />
    </el-dialog>
  </div>
</template>

<script setup name="SynchronizeTaskList">
/**
 * 整库同步任务列表: 离线同步/实时同步两个页签共用 type=5 任务列表,
 * 列、运行控制与操作按页签切换, 二次确认文案集中在 model.js。
 */
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import ExecutionPlan from "../components/executionPlan.vue";
import LastRunInfo from "../components/lastRunInfo.vue";
import { useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import useUserStore from "@/store/system/user";
import { checkPermi } from "@/utils/permission";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { isStoppableStatus } from "@/utils/dpp/model.js";
import DatasourceLink from "@/components/QtDatasource/DatasourceLink.vue";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import SynchronizeInstanceList from "@/views/dpp/instance/synchronize/index.vue";
import InstanceStatistics from "@/views/dpp/components/logs/instanceStatistics.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import { getSeaTunnelLiveLog } from "@/api/dpp/instance/seatunnelLiveLog.js";
import RunMetrics from "./components/runMetrics.vue";
import SynchronizeTaskAddDialog from "./add/index.vue";
import { readSyncBusinessDetail } from "./payload/offlineRequest.js";
import {
  delDppEtlTask,
  updateReleaseJobTask,
  updateReleaseSchedule,
  releaseTaskCrontab,
  startDppEtlTask,
  stopDBSyncTask,
} from "@/api/dpp/task/index.js";
import { listSynchronizeTask } from "@/api/dpp/task/offlineIntegration.js";
import { listRealtimeSyncTask } from "@/api/dpp/task/realtimeIntegration.js";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat.js";
import { SYNC_MODE_TABS, TASK_CONFIRM_TEXT } from "./model.js";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";

const router = useRouter();
const userStore = useUserStore();
const canEditTask = computed(() => checkPermi(["dpp:realTimeDbSync:edit"]));
const { proxy } = getCurrentInstance();

// 运行状态搜索下拉用运行状态字典 dpp_task_current_status
const { dpp_task_current_status } = proxy.useDict("dpp_task_current_status");

// 运行状态筛选项过滤掉字典中的「已暂停」
const statusFilterOptions = computed(() =>
  (dpp_task_current_status.value || []).filter((item) => item.value !== "pause")
);

// 整库同步任务类型: 后端 DPP_ETL_TASK.TYPE
const SYNC_TASK_TYPE = "5";

const tableRef = ref(null);
function fetchSyncTasks(params) {
  return params.processType === SYNC_MODE_TABS[1].value
    ? listRealtimeSyncTask(params)
    : listSynchronizeTask(params);
}

const listPolling = useSyncListPolling(
  fetchSyncTasks,
  (row) => isStarting(row) || isRunning(row),
  () => tableRef.value?.getList(),
  // 已上线且开启调度的任务会被调度器启动, 低频轮询以便列表及时展示运行状态
  (row) => row.status == "1" && row.schedulerState == "1" && !isManualExecution(row)
);

const selectedRows = ref([]);
const addDialogVisible = ref(false);
const runLoading = reactive({});
const isStarting = (row) =>
  runLoading[row.id] === "starting" ||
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
const metricsInstance = ref({});

// 左树: 与新增弹窗「任务类目」同一数据源, 点节点按 catCode 过滤列表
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

// 实例状态码 -> dpp_task_current_status 字典值, 与后端 fillInstanceDisplayInfo 同一套映射
const INSTANCE_STATUS_KEY = {
  0: "starting",
  12: "starting",
  1: "running",
  3: "pause",
  7: "success",
  6: "failed",
  5: "stopped",
  9: "stopped",
};

function instanceStatus(row) {
  if (isStarting(row)) return "starting";
  if (row.currentStatus) return row.currentStatus;
  return INSTANCE_STATUS_KEY[row.lastExecuteStatus] || "idle";
}

const isOnline = (row) => row.status == "1";
const isRunning = (row) => instanceStatus(row) === "running";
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
  isOnline(row) &&
  Boolean(row.taskInstanceId) &&
  (isOffline.value ? isRunning(row) : isStoppableStatus(instanceStatus(row)));
const canToggleSchedule = (row) =>
  isOnline(row) && !isRunning(row) && !isStarting(row);
// 调度开关禁用原因, 悬浮提示用
const scheduleDisabledReason = (row) => {
  if (!isOnline(row)) return "任务未上线，无法开启调度";
  if (isStarting(row) || isRunning(row)) return "任务执行中，暂不可切换调度";
  return "";
};
// 任务状态开关: 启动中/运行中禁用, 其余状态(含草稿/下线/上线)均可修改
const canToggleTaskStatus = (row) => !isRunning(row) && !isStarting(row);

function getStatus(status) {
  return status == "-1" ? "-1" : "0";
}

function canRunImmediately(row) {
  if (!isOnline(row) || isRunning(row) || isStarting(row)) return false;
  return (
    isOffline.value ||
    !["starting", "pause", "stopped"].includes(instanceStatus(row))
  );
}

function handleSelectionChange(rows) {
  selectedRows.value = rows;
}

// 批量启用/禁用(上线/下线): 跳过已是目标状态、运行中的任务; 调度中的任务不能禁用, 文案与结果提示统一走 @/utils/batchEnable
const batchUpdating = ref(false);
const isTaskOnline = (row) => String(row?.status) === "1";
// 调度中(已开启调度)的任务不能禁用, 需先暂停调度
const isScheduling = (row) => isOffline.value && row.schedulerState == "1" && !isManualExecution(row);
const cannotDisable = (row) => !canToggleTaskStatus(row) || isScheduling(row);
const canBatchEnable = computed(() =>
  selectedRows.value.some((row) => !isTaskOnline(row) && canToggleTaskStatus(row))
);
const canBatchDisable = computed(() =>
  selectedRows.value.some(
    (row) => isTaskOnline(row) && !cannotDisable(row)
  )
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
    entityName: "同步任务",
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
  selectedRows.value.some((row) => !isScheduleOn(row) && !cannotToggleSchedule(row))
);
const canBatchStopSchedule = computed(() =>
  selectedRows.value.some((row) => isScheduleOn(row) && !cannotToggleSchedule(row))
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
    entityName: "同步任务",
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

// 两个页签共用的列: 勾选、编号、任务信息(含源→目标流向)、任务类目、最近执行信息、运行控制
function commonColumns() {
  return [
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
        title: "name",
        click: (row) => handleDetail(row),
        custom: "taskStatus",
      },
      // 源库 -> 目标库流向: slot 内容渲染在 info 块下方, 与离线集成页同一组件口径
      slot: "dataLink",
    },
    {
      label: "任务类目",
      prop: "catName",
      width: 150,
      align: "left",
    },
    {
      label: "最近执行信息",
      minWidth: 180,
      align: "left",
      slot: "lastRun",
      showHeaderTooltip: true,
    },
    {
      label: "运行控制",
      width: 140,
      align: "left",
      slot: "runControl",
    },
  ];
}

// 两个页签各自持有一份列对象: 显隐列勾选会给列写 hide, 不能跨页签共用同一个对象
function actionColumn() {
  return {
    label: "操作",
    slot: "action",
    width: 320,
    fixed: "right",
  };
}

function personColumn() {
  return {
    label: "负责人",
    prop: "personCharge",
    width: 130,
    align: "left",
    list: [{ prop: "personChargeName" }, { prop: "contactNumber" }],
  };
}

// 离线页签独有列: 执行计划
const OFFLINE_COLUMNS = [
  {
    label: "执行计划",
    minWidth: 200,
    align: "left",
    slot: "execution",
  },
];

const REALTIME_COLUMNS = [];

// 尾部公共列: 负责人、最近执行时间、操作
function footerColumns() {
  return [
    personColumn(),
    {
      label: "最近执行时间",
      prop: "lastExecuteTime",
      width: 160,
      align: "left",
      sortable: true,
      sortableKey: "lastExecuteTime",
      date: true,
    },
    actionColumn(),
  ];
}

// 表格配置: processType 同时是页签值, 后端口径 1 流处理 2 批处理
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
    // 离线同步 tab 走 listSynchronizeTask (type=5); 实时同步 tab 走 listRealtimeSyncTask (type=2),
    // 两个页签均为真实接口 /dpp/etlTask/listDBSyncTask, params 里的 type 仅作为离线页签兜底
    type: SYNC_TASK_TYPE,
    processType: SYNC_MODE_TABS[0].value,
    name: "",
    originDb: "",
    targetDb: "",
    currentStatus: "",
    catCode: "",
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
  },
  // 接口选择使用入队时的参数快照，切换页签不会改变已排队请求的同步方式。
  func: listPolling.loadList,
  events: {
    // 启动中也继续轮询，直到实例进入运行或结束状态
    onDataLoaded: listPolling.onDataLoaded,
  },
  columns: [...commonColumns(), ...OFFLINE_COLUMNS, ...footerColumns()],
});

const isOffline = computed(
  () => tableStore.params.processType === SYNC_MODE_TABS[0].value
);

// 页签切换: 换 processType -> 换列 -> 只发一次请求
const activeSyncMode = computed({
  get: () => tableStore.params.processType,
  set: (value) => {
    tableStore.params.processType = value;
    tableStore.columns = [
      ...commonColumns(),
      ...(value === SYNC_MODE_TABS[0].value
        ? OFFLINE_COLUMNS
        : REALTIME_COLUMNS),
      ...footerColumns(),
    ];
    handleQuery();
  },
});

// 数据连接类型口径, 与实时同步列表 (realtimeIntegration) 一致
const DatasourceFlag = "datasource";

// 搜索栏配置: originDb/targetDb 按数据连接类型筛选, 与实时同步列表同一套下拉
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
function handleQuery() {
  return tableRef.value?.getList();
}

// 重置只清搜索条字段: 同步方式属于页签, 不参与重置
function resetQuery() {
  tableStore.params.name = "";
  tableStore.params.originDb = "";
  tableStore.params.targetDb = "";
  tableStore.params.currentStatus = "";
  handleQuery();
}

// 二次确认: 标题/正文/按钮取自 model.js, 正文按原生 VNode 渲染支持 \n 换行, 返回是否继续执行
function confirmAction(conf, count) {
  const message = conf.message.replace("{count}", count ?? "");
  return ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, message),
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

// 运行控制: 一个 key 对应一组确认文案 + 一个后端动作
const RUN_ACTIONS = {
  runOnce: {
    confirm: TASK_CONFIRM_TEXT.runOnce,
    run: (row) => startDppEtlTask(row.id),
  },
  terminate: {
    confirm: TASK_CONFIRM_TEXT.terminate,
    run: (row) => stopDBSyncTask(row.taskInstanceId),
  },
  start: {
    confirm: TASK_CONFIRM_TEXT.start,
    run: (row) => startDppEtlTask(row.id),
  },
};

async function handleRun(row, key) {
  const action = RUN_ACTIONS[key];
  const starting = ["runOnce", "start"].includes(key);
  if (!action || runLoading[row.id] || isStarting(row)) return;
  if (starting && !canRunImmediately(row)) return;
  if (key === "terminate" && !canTerminate(row)) return;
  runLoading[row.id] = true;
  try {
    if (!(await confirmAction(action.confirm))) return;
    if (starting && !canRunImmediately(row)) return;
    const res = await action.run(row);
    if (Number(res?.code) === 200) {
      if (starting) {
        runLoading[row.id] = "starting";
        listPolling.resume();
      }
      proxy.$modal.msgSuccess(res?.msg || "操作成功");
    } else {
      proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
    }
  } catch (error) {
    if (error?.msg) proxy.$modal.msgWarning(error.msg);
  } finally {
    try {
      // 终止由调度器异步更新实例状态, 稍等再刷新列表, 与实时同步列表强制停止同一口径
      if (key === "terminate") {
        await new Promise((resolve) => setTimeout(resolve, 2000));
      }
      await handleQuery();
    } finally {
      delete runLoading[row.id];
    }
  }
}

// 任务状态开关: 取消或失败回滚开关
async function handleStatusChange(row) {
  const on = row.status == "1";
  if (
    !(await confirmAction(
      on ? TASK_CONFIRM_TEXT.enable : TASK_CONFIRM_TEXT.disable
    ))
  ) {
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

// 调度状态开关: 取消或失败回滚开关
async function handleScheduleChange(row) {
  const on = row.schedulerState == "1";
  if (
    !(await confirmAction(
      on ? TASK_CONFIRM_TEXT.startSchedule : TASK_CONFIRM_TEXT.stopSchedule
    ))
  ) {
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

// 暂停/启用调度: 与调度状态开关同一接口, 按目标状态落库并刷新列表
async function handleScheduleToggle(row, schedulerState) {
  const conf =
    schedulerState === "1"
      ? TASK_CONFIRM_TEXT.startSchedule
      : TASK_CONFIRM_TEXT.stopSchedule;
  if (!(await confirmAction(conf))) return;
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

// 新增: 弹窗只落任务基本信息与两端数据源类型
function handleAdd() {
  addDialogVisible.value = true;
}

// 新增成功携带真实草稿 ID 与初始配置跳转配置向导
function handleAddSuccess(initialTask, configure) {
  addDialogVisible.value = false;
  if (!configure) {
    proxy.$modal.msgSuccess("草稿已保存");
    handleQuery();
    return;
  }
  const isRealtime = initialTask.processType === SYNC_MODE_TABS[1].value;
  router.push({
    path: isRealtime
      ? "/dpp/synchronizeTask/realtimeEdit"
      : "/dpp/synchronizeTask/edit",
    query: { id: initialTask.id },
    state: { synchronizeTaskDraft: JSON.parse(JSON.stringify(initialTask)) },
  });
}

// 编辑: 类型与配置由编辑页按 id 拉详情回填, URL 只带 id
function handleUpdate(row) {
  const processType =
    readSyncBusinessDetail(row)?.processType ??
    row.processType ??
    tableStore.params.processType;
  const path =
    String(processType) === SYNC_MODE_TABS[1].value
      ? "/dpp/synchronizeTask/realtimeEdit"
      : "/dpp/synchronizeTask/edit";
  router.push({ path, query: { id: row.id } });
}

function handleDetail(row) {
  router.push({ path: "/dpp/synchronizeTask/detail", query: { id: row.id } });
}

// 单条与批量删除使用相同的可用条件。
async function handleDelete(row) {
  if (!canDeleteTask(row)) {
    proxy.$modal.msgWarning("仅可删除未上线且没有运行中实例的任务");
    return;
  }
  if (!(await confirmAction(TASK_CONFIRM_TEXT.remove))) return;
  await delDppEtlTask(String(row.id));
  proxy.$modal.msgSuccess("删除成功");
  handleQuery();
}

// 批量删除: 前端按任务状态校验, 确认文案与结果提示统一走 @/utils/batchDelete
function handleBatchDelete() {
  return batchDelete({
    rows: selectedRows.value,
    blocked: (row) => !canDeleteTask(row),
    remove: (ids) => delDppEtlTask(ids),
    onSuccess: () => handleQuery(),
  });
}

// 调度配置: 复用公共 Crontab 组件, 填充表达式后落库
const openCron = ref(false);
const cronExpression = ref("");
const crontabRow = ref({});

function handleCrontab(row) {
  crontabRow.value = row;
  cronExpression.value = row.cronExpression || "";
  openCron.value = true;
}

function crontabFill(value) {
  releaseTaskCrontab({
    id: crontabRow.value.id,
    crontab: value,
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
  }).then(() => {
    proxy.$modal.msgSuccess("操作成功");
    handleQuery();
  });
}

// 仅当行数据带最新实例 id 时, 状态标签才可点击查看日志
function canViewLog(row) {
  return runLoading[row.id] !== "starting" && Boolean(row.taskInstanceId);
}

function handleTaskLog(row) {
  taskLogTitle.value = isRunning(row) ? "运行日志" : "查看日志";
  taskLogDialogRef.value?.open(row.taskInstanceId);
}

// 执行实例弹窗复用整库同步实例列表(嵌入模式), 按当前任务 taskId + processType 过滤
function handleInstance(row) {
  instanceRow.value = {
    ...row,
    processType:
      readSyncBusinessDetail(row)?.processType ??
      row.processType ??
      activeSyncMode.value,
  };
  instanceVisible.value = true;
  instanceTab.value = "all";
}

function handleRunMetrics(row, instance) {
  const id = instance?.id ?? row.taskInstanceId;
  if (!id) {
    proxy.$modal.msgWarning("该任务暂无运行实例，无法查看运行指标");
    return;
  }

  metricsInstance.value = {
    id,
    status: String(
      instance?.currentStatus ??
        instance?.status ??
        row.lastExecuteStatus ??
        row.currentStatus ??
        ""
    ),
  };
  metricsVisible.value = true;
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
