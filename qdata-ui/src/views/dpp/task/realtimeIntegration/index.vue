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
    <GuideTip tip-id="dpp/tasker/realtimeIntegration.list" />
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
              type="danger"
              plain
              icon="Delete"
              :disabled="!selectedRows.length || batchUpdating"
              :loading="batchDeleteLoading"
              @click="handleBatchDelete"
              v-hasPermi="['dpp:realTimeDbSync:remove']"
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
            <!-- 任务信息状态标签: 草稿给草稿, 运行中给运行中, 成功等其他执行状态不展示 -->
            <template #nameStatusTag="{ row }">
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
            <template #readMode="{ row }">
              <qt-dict-tag
                v-if="readModeValue(row)"
                :options="READ_MODE_OPTIONS"
                :value="readModeValue(row)"
              />
              <span v-else class="grey-black-text">-</span>
            </template>

            <!-- 最近执行信息: 标签旁放运行时长, 运行中在标签下方按描述样式追加一行同步速率 -->
            <template #lastRun="{ row }">
              <LastRunInfo
                :row="row"
                :status="lastRunStatus(row)"
                :starting="isStarting(row)"
                :running="isRunning(row)"
                :clickable="canViewLog(row)"
                @click="handleTaskLog(row)"
              />
            </template>

            <!-- 任务状态: 上下线开关, 与离线集成页运行控制同一展示口径 -->
            <template #taskStatus="{ row }">
              <div
                class="flex-center fz12"
                v-hasPermi="['dpp:realTimeDbSync:edit']"
              >
                <span class="black-label mr5">任务状态:</span>
                <el-switch
                  v-model="row.status"
                  active-color="#13ce66"
                  inactive-color="#ff4949"
                  active-value="1"
                  :inactive-value="getInactiveStatus(row.status)"
                  :disabled="!canToggleTaskStatus(row)"
                  @change="handleStatusChange(row)"
                />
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
              <!-- 2. 运行控制: 运行中暂停, 已暂停恢复, 已上线立即执行, 草稿/已下线配置 -->
              <el-button
                v-else-if="isRunning(row)"
                link
                type="warning"
                icon="VideoPause"
                @click="handleRunControl(row, 'pause')"
                v-hasPermi="['dpp:realTimeDbSync:edit']"
              >
                暂停任务
              </el-button>
              <el-button
                v-else-if="
                  row.taskInstanceId && instanceStatus(row) === 'pause'
                "
                link
                type="primary"
                icon="VideoPlay"
                @click="handleRunControl(row, 'resume')"
                v-hasPermi="['dpp:realTimeDbSync:edit']"
              >
                恢复任务
              </el-button>
              <el-button
                v-else-if="String(row.status) === '1'"
                link
                type="primary"
                icon="VideoPlay"
                :loading="executeLoading[row.id]"
                @click="handleExecuteOnce(row)"
                v-hasPermi="['dpp:realTimeDbSync:once']"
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
              <!-- 3. 更多: 第 3 个往后的操作全部收进下拉 -->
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
                  <el-button
                    v-if="canTerminate(row)"
                    link
                    type="danger"
                    :loading="stopLoading[row.taskInstanceId]"
                    icon="CircleClose"
                    @click="handleForceStop(row)"
                    v-hasPermi="['dpp:realTimeDbSync:edit']"
                  >
                    强制停止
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
                  <!-- 执行实例: 弹窗按任务过滤展示执行实例 -->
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
                    type="danger"
                    icon="Delete"
                    :disabled="!canDeleteTask(row)"
                    :loading="deletingRowId === row.id"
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
    <RealtimeSyncAddDialog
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
        :task-type="Number(REALTIME_TASK_TYPE)"
      />
      <el-tabs v-model="instanceTab" class="mb15">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="运行中" name="running" />
        <el-tab-pane label="成功" name="success" />
        <el-tab-pane label="失败" name="failed" />
      </el-tabs>
      <RealtimeInstanceList
        :task-id="instanceRow.id"
        :status="instanceStatusFilter"
        embedded
        hide-detail
        tip="展示当前实时同步任务的历史执行实例，每次执行任务时自动生成记录，可查看实例的执行状态、运行时长及运行日志，便于追踪任务执行情况和排查异常。"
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
      :header-items="REALTIME_LOG_HEADER_ITEMS"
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
        ref="metricsRef"
        :instance-id="metricsRow.taskInstanceId"
        :status="instanceStatus(metricsRow)"
        :duration="metricsRow.duration"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button
            type="primary"
            :loading="metricsRefreshing"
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
        :expression="cronExpression"
        @hide="openCron = false"
        @fill="crontabFill"
      />
    </el-dialog>
  </div>
</template>

<script setup name="RealtimeSyncList">
/**
 * @file index.vue
 * @description 实时同步任务列表，按 /dpp/etlTask/listDBSyncTask (type=2) 的
 *              DppEtlTaskRespVO 扁平字段展示，上下线与删除复用数据集成任务接口。
 */
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import { cronToZh } from "@/utils/cronUtils";
import { checkPermi } from "@/utils/permission";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { isStoppableStatus } from "@/utils/dpp/model.js";
import { useRoute, useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import useUserStore from "@/store/system/user";
import DatasourceLink from "@/components/QtDatasource/DatasourceLink.vue";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import RealtimeInstanceList from "@/views/dpp/instance/realtimeIntegration/index.vue";
import InstanceStatistics from "@/views/dpp/components/logs/instanceStatistics.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import { getSeaTunnelLiveLog } from "@/api/dpp/instance/seatunnelLiveLog.js";
import RunMetrics from "@/views/dpp/instance/realtimeIntegration/components/runMetrics.vue";
import { REALTIME_LOG_HEADER_ITEMS } from "@/views/dpp/instance/realtimeIntegration/model.js";
import RealtimeSyncAddDialog from "./add/index.vue";
import LastRunInfo from "../components/lastRunInfo.vue";
import { READ_MODE_OPTIONS } from "./model.js";

import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat.js";
import {
  REALTIME_TASK_TYPE,
  listRealtimeSyncTask,
  delRealtimeSyncTask,
  changeRealtimeSyncTaskStatus,
  pauseRealtimeSyncTask,
  resumeRealtimeSyncTask,
} from "@/api/dpp/task/realtimeIntegration.js";
import {
  batchDeleteCheck,
  releaseTaskCrontab,
  startDppEtlTask,
  stopDBSyncTask,
} from "@/api/dpp/task/index.js";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";

const router = useRouter();
const userStore = useUserStore();
const canEditTask = computed(() => checkPermi(["dpp:realTimeDbSync:edit"]));
const { proxy } = getCurrentInstance();

// 运行状态搜索下拉: 用运行状态字典 dpp_task_current_status
const { dpp_task_current_status } = proxy.useDict("dpp_task_current_status");

const tableRef = ref(null);
const listPolling = useSyncListPolling(
  listRealtimeSyncTask,
  (row) => isStarting(row) || isRunning(row),
  () => tableRef.value?.getList()
);

const selectedRows = ref([]);
const addDialogVisible = ref(false);
const executeLoading = reactive({});
const isStarting = (row) =>
  executeLoading[row.id] === "starting" ||
  ["starting", "waiting"].includes(row.currentStatus);
const stopLoading = reactive({});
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
const metricsRow = ref({});
const metricsRef = ref(null);
const metricsRefreshing = ref(false);

// 弹窗底部刷新: 让指标组件按当前实例重新取数, 请求期间按钮显示 loading
async function refreshMetrics() {
  if (!metricsRef.value) return;
  metricsRefreshing.value = true;
  try {
    await metricsRef.value.refresh();
  } finally {
    metricsRefreshing.value = false;
  }
}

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

function handleSelectionChange(rows) {
  selectedRows.value = rows;
}

// 批量启用/禁用沿用任务状态开关的校验规则。
const batchUpdating = ref(false);
const isTaskOnline = (row) => String(row?.status) === "1";
const cannotDisable = (row) => !canToggleTaskStatus(row);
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
    update: (row) => changeRealtimeSyncTaskStatus(statusArgs(row, releaseState)),
    entityName: "实时任务",
    unit: "个",
    loading: batchUpdating,
    onDone: () => handleQuery(),
  };
}
function handleBatchEnable() {
  return batchEnable({
    ...batchStatusOptions("1"),
    blocked: (row) => !canToggleTaskStatus(row),
    blockedReason: "启动中、运行中或已暂停",
  });
}
function handleBatchDisable() {
  return batchDisable({
    ...batchStatusOptions("0"),
    blocked: cannotDisable,
    blockedReason: "启动中、运行中或已暂停",
  });
}

// 读取方式: 列表接口从 businessConfig 下发 read_mode, 兼容历史任务的扁平 readMode 字段
function readModeValue(row) {
  let config = row.businessConfig;
  if (typeof config === "string") {
    try {
      config = JSON.parse(config);
    } catch {
      config = null;
    }
  }
  return config?.read_mode || row.readMode || "";
}

// 实例状态码 -> StatusTag 口径, 与后端 fillInstanceDisplayInfo 同一套映射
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

// 当前实例状态: 同步速率等列的展示条件口径
function instanceStatus(row) {
  if (isStarting(row)) return "starting";
  if (row.currentStatus) return row.currentStatus;
  return INSTANCE_STATUS_KEY[row.lastExecuteStatus] || "idle";
}

// 最近一次执行结果: 优先取 lastExecuteStatus, 缺失时回退当前实例状态;
// 实时任务强制停止后回到未运行, 列表不再展示"已终止"
function lastRunStatus(row) {
  if (isStarting(row)) return "starting";
  const status =
    INSTANCE_STATUS_KEY[row.lastExecuteStatus] || instanceStatus(row);
  return status === "stopped" ? "idle" : status;
}

// 标签旁时长: 成功/失败是上次执行耗时, 加 "用时" 前缀; 运行中/暂停是当前时长, 不加
function durationText(row) {
  const prefix = ["success", "failed"].includes(lastRunStatus(row))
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

const isRunning = (row) => instanceStatus(row) === "running";
const canDeleteTask = (row) =>
  ["-1", "0"].includes(String(row.status)) &&
  !isRunning(row) &&
  !isStarting(row);
const canTerminate = (row) =>
  row.status == "1" &&
  Boolean(row.taskInstanceId) &&
  isStoppableStatus(instanceStatus(row));
// 启动中、运行中或最近执行信息为已暂停时，禁用任务状态开关。
const canToggleTaskStatus = (row) =>
  !isRunning(row) && !isStarting(row) && lastRunStatus(row) !== "pause";

/**
 * 任务状态 -1 表示不可再切换的下线态, 开关需保持该值
 */
function getInactiveStatus(status) {
  return status == "-1" ? "-1" : "0";
}

// 上下线接口需要当前项目, 列表行统一从 store 补齐
function statusArgs(row, status) {
  return {
    id: row.id,
    status,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
  };
}

// 表格配置: 列与 DppEtlTaskRespVO 字段一一对应
const tableStore = reactive({
  config: {
    initResquest: true,
    notPagination: false,
    // 排序参数由表格内部维护, 页面 params 不写 orderByColumn/isAsc, 否则会覆盖点击后的排序值
    sort: true,
    table: {
      rowKey: "id",
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  params: {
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
        title: "name",
        click: (row) => handleDetail(row),
        custom: "nameStatusTag",
      },
      // 源库 -> 目标库流向: slot 内容渲染在 info 块下方, 与离线集成页同一组件口径
      slot: "dataLink",
    },
    {
      label: "任务类目",
      prop: "catName",
      width: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "最近执行信息",
      minWidth: 180,
      align: "left",
      slot: "lastRun",
      showHeaderTooltip: true,
    },
    {
      label: "任务状态",
      width: 140,
      align: "left",
      slot: "taskStatus",
    },
    {
      label: "读取方式",
      width: 150,
      align: "left",
      slot: "readMode",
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
      date: true,
      width: 160,
      align: "left",
      sortable: true,
      sortableKey: "lastExecuteTime",
    },
    {
      label: "操作",
      slot: "action",
      width: 280,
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
        options: dpp_task_current_status,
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
function handleAddSuccess(initialTask, configureFlow) {
  addDialogVisible.value = false;
  handleQuery();
  if (!configureFlow) return;
  router.push({
    path: "/dpp/realtimeIntegration/edit",
    query: { id: initialTask.id },
    state: {
      realtimeIntegrationDraft: JSON.parse(JSON.stringify(initialTask)),
    },
  });
}

// 编辑操作: 类型与配置由编辑页按 id 拉详情回填, URL 只带 id
function handleUpdate(row) {
  router.push({
    path: "/dpp/realtimeIntegration/edit",
    query: { id: row.id },
  });
}

// 详情操作
function handleDetail(row) {
  router.push({
    path: "/dpp/realtimeIntegration/detail",
    query: { id: row.id },
  });
}

// 二次确认文案: 操作影响与问句合并为一句, 与离线集成页同一口径
// 任务上下线不走这里的自定义文案, 统一用 proxy.$modal.confirm 与离线集成页同一口径
const CONFIRM_TEXT = {
  runOnce: (name) => ({
    title: "启动任务",
    message: `确定要按当前任务配置启动实时同步任务「${name}」吗？`,
    confirmButtonText: "确认启动",
  }),
  forceStop: (name) => ({
    title: "强制停止确认",
    message: `强制停止将立即终止运行且不保证保存同步进度，可能导致部分数据需要重新同步，确定要强制停止任务「${name}」吗？`,
    confirmButtonText: "强制停止",
  }),
  remove: (name) => ({
    title: "删除任务",
    message: `删除后任务配置将无法恢复，确定要删除任务「${name}」吗？`,
    confirmButtonText: "确认删除",
  }),
};

// 二次确认: 正文按 HTML 之外的原生 VNode 渲染, 支持 \n 换行, 返回是否继续执行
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
  remove: (ids) => delRealtimeSyncTask(ids),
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

// 任务状态开关: 上下线二次确认, 提示口径与离线集成页一致, 取消或失败回滚
async function handleStatusChange(row) {
  const on = row.status === "1";
  const text = on ? "上线" : "下线";
  try {
    await proxy.$modal.confirm(`确认要"${text}","${row.name}"实时任务吗？`);
  } catch {
    row.status = on ? "0" : "1";
    return;
  }
  try {
    await changeRealtimeSyncTaskStatus(statusArgs(row, row.status));
    proxy.$modal.msgSuccess("操作成功");
  } catch {
    row.status = on ? "0" : "1";
  }
  handleQuery();
}

async function handleExecuteOnce(row) {
  const { id } = row;
  if (!id || executeLoading[id]) return;

  executeLoading[id] = true;
  try {
    if (!(await confirmAction(CONFIRM_TEXT.runOnce(row.name || id)))) return;

    executeLoading[id] = "starting";
    listPolling.resume();
    const res = await startDppEtlTask(id);
    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess(res?.msg || "启动请求已提交，正在启动任务");
    } else if (res) {
      proxy.$modal.msgWarning(res.msg || "执行失败，请联系管理员");
    }
  } catch (error) {
    // 通用请求拦截器已提示常规错误，直接抛出的业务响应在此提示。
    if (error?.msg) proxy.$modal.msgWarning(error.msg);
  } finally {
    try {
      if (executeLoading[id] === "starting") await handleQuery();
    } finally {
      delete executeLoading[id];
    }
  }
}

async function handleForceStop(row) {
  const { taskInstanceId } = row;
  if (!canTerminate(row) || stopLoading[taskInstanceId]) return;

  stopLoading[taskInstanceId] = true;
  try {
    if (!(await confirmAction(CONFIRM_TEXT.forceStop(row.name || row.id))))
      return;

    const res = await stopDBSyncTask(taskInstanceId);
    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess("已提交停止请求");
      // 调度器异步更新实例状态，沿用实时脚本的刷新间隔。
      await new Promise((resolve) => setTimeout(resolve, 2000));
      handleQuery();
    } else if (res) {
      proxy.$modal.msgWarning(res.msg || "停止失败，请联系管理员");
    }
  } catch (error) {
    // 通用请求拦截器已提示常规错误。
    if (error?.msg) proxy.$modal.msgWarning(error.msg);
  } finally {
    delete stopLoading[taskInstanceId];
  }
}

// 运行控制二次确认: 按交互规范, 标题是「操作名+确认」, 正文第一行问句第二行说明操作影响
const RUN_CONTROL_CONFIRMS = {
  pause: {
    title: "暂停任务确认",
    confirmText: "确认暂停",
    ask: (name) =>
      `暂停后系统将保存当前同步进度且不再实时同步新数据，确定要暂停任务「${name}」吗？`,
    run: (row) => pauseRealtimeSyncTask(row.taskInstanceId),
  },
  resume: {
    title: "恢复任务确认",
    confirmText: "确认恢复",
    ask: (name) =>
      `恢复后系统将从上次保存的同步进度继续同步新增数据，确定要恢复任务「${name}」吗？`,
    run: (row) => resumeRealtimeSyncTask(row.taskInstanceId),
  },
};

// 暂停/恢复共用流程: 确认 -> 调接口 -> 刷新
function handleRunControl(row, key) {
  const options = RUN_CONTROL_CONFIRMS[key];
  const message = options.ask(row.name);
  ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, message),
    options.title,
    {
      confirmButtonText: options.confirmText,
      cancelButtonText: "取消",
      type: "warning",
    }
  )
    .then(() => options.run(row))
    .then((res) => {
      if (Number(res?.code) === 200) {
        proxy.$modal.msgSuccess("操作成功");
        handleQuery();
      } else {
        proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
      }
    })
    .catch(() => {});
}

function handleRunMetrics(row) {
  if (!row.taskInstanceId) {
    proxy.$modal.msgWarning("该任务暂无执行实例，无法查看运行指标");
    return;
  }
  metricsRow.value = { ...row };
  metricsVisible.value = true;
}

// 仅当行数据带最新实例 id 时, 状态标签才可点击查看日志
function canViewLog(row) {
  return executeLoading[row.id] !== "starting" && Boolean(row.taskInstanceId);
}

function handleTaskLog(row) {
  taskLogTitle.value = isRunning(row) ? "运行日志" : "查看日志";
  taskLogDialogRef.value?.open(row.taskInstanceId, {
    data: { ...row, currentStatus: lastRunStatus(row) },
  });
}

// 执行实例弹窗复用实时任务实例列表(嵌入模式), 按当前任务 taskId 过滤
function handleInstance(row) {
  instanceRow.value = row;
  instanceTab.value = "all";
  instanceVisible.value = true;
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

<style scoped>
/* 标签旁时长: StatusTag 内部 el-tag 为 align-self: flex-start, 文本行高与 20px 小标签同高才能垂直对齐 */
.last-run-duration {
  font-size: 12px;
  line-height: 20px;
}
</style>
