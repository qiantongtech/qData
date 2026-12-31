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
    <GuideTip tip-id="dpp/tasker/dppEtlTask.list" />
    <el-container>
      <QtTree
        :api="api"
        :editable="true"
        :extraParams="deptTreeExtraParams"
        :leftWidth="leftWidth"
        :placeholder="'请输入任务类目名称'"
        ref="DeptTreeRef"
        title="任务类目"
        @node-click="handleNodeClick"
        wrapHeightClass=".main-content"
      />
      <el-main class="main-content" ref="mainContentRef">
        <StatsCardContainer
          ref="statsCardContainerRef"
          :cards="statsCards"
          :selectedIndex="selectedStatsIndex"
          :showPanel="showRunningTasks"
          :statsTime="statsTime"
          :processType="tableStore.params.processType"
          @cardClick="toggleRunningTasks"
          @refresh="loadStatistics"
        />

        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <el-button type="primary" plain @click="openTaskConfigDialog">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #releaseState="{ row }">
              <div class="flex-column fz12">
                <div class="flex-center mb2">
                  <span class="black-label mr5">任务状态:</span>
                  <el-switch
                    v-model="row.status"
                    active-color="#13ce66"
                    inactive-color="#ff4949"
                    active-value="1"
                    :inactive-value="getStatus(row.status)"
                    @change="handleStatusChange(row.id, row)"
                    :disabled="row.status == '-1'"
                  />
                </div>
                <div class="flex-center">
                  <span class="black-label mr5">调度状态:</span>
                  <el-switch
                    v-model="row.schedulerState"
                    active-color="#13ce66"
                    inactive-color="#ff4949"
                    active-value="1"
                    inactive-value="0"
                    :disabled="row.status != '1'"
                    @change="handleschedulerState(row.id, row)"
                  />
                </div>
              </div>
            </template>
            <template #cronExpression="{ row }">
              <div class="flex-column fz14 grey-black-text">
                <div class="flex-center">
                  <qt-dict-tag
                    size="small"
                    :options="dpp_etl_task_execution_type"
                    :value="row.executionType"
                  />
                </div>
                <div class="flex-center mt7">
                  <el-icon class="mr5" style="color: #3b82f6"
                    ><Clock
                  /></el-icon>
                  <span
                    class="text-ellipsis cron-text"
                    :title="cronToZh(row.cronExpression)"
                  >
                    {{ cronToZh(row.cronExpression) || "-" }}
                  </span>
                </div>
              </div>
            </template>
            <template #lastExecute="{ row }">
              <StatusTag
                size="small"
                :status="row.currentStatus"
                @click="openTaskLogDialog(row)"
              />
              <div class="last-execute-info">
                <div class="last-execute-info__row">
                  <span></span>
                  <span class="last-execute-info__value">{{
                    row.lastExecuteTime ? timeAgo(row.lastExecuteTime) : "-"
                  }}</span>
                  <span class="ml10"></span>
                  <span class="last-execute-info__value">{{
                    row.duration || "-"
                  }}</span>
                </div>
              </div>
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.status == 1"
                @click="routeTo('/dpp/integratioTask/batch/edit', row)"
                >配置</el-button
              >
              <el-button
                link
                type="primary"
                icon="view"
                @click="
                  routeTo('/dpp/integratioTask/batch/detail', {
                    ...row,
                    info: true,
                  })
                "
                >详情</el-button
              >

              <el-popover placement="bottom" :width="150" trigger="click">
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div style="width: 100px" class="butgdlist task-action-list">
                  <el-button
                    link
                    type="primary"
                    icon="Operation"
                    @click="handleJobLog(row)"
                    :disabled="row.schedulerState == '1'"
                    >调度周期</el-button
                  >
                  <el-button
                    link
                    type="primary"
                    icon="Stopwatch"
                    @click="handleDataView(row)"
                    >运行实例</el-button
                  >
                  <el-button
                    link
                    type="primary"
                    icon="CircleClose"
                    :loading="loading"
                    v-if="row.taskInstanceId && row.lastExecuteStatus == 1"
                    @click="handleExecuteStop(row)"
                    >停止任务</el-button
                  >
                  <el-button
                    v-else
                    link
                    type="primary"
                    icon="VideoPlay"
                    :disabled="row.status != 1"
                    :loading="executeLoading[row.id]"
                    @click="handleExecuteOnce(row)"
                    >执行一次</el-button
                  >
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="row.status == 1"
                    :loading="deleteLoading[row.id]"
                    @click="handleDelete(row)"
                    >删除任务</el-button
                  >
                  <el-button
                    link
                    type="primary"
                    icon="CopyDocument"
                    :disabled="row.status == 1"
                    @click="handleClone(row)"
                  >
                    克隆任务
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <RunningTasksPanel
      :visible="showRunningTasks"
      :title="currentPanelTitle"
      :tasks="runningTasks"
      :loading="runningTasksQuery.loading"
      :total="runningTasksQuery.total"
      @update:visible="showRunningTasks = $event"
      @viewRealTimeLog="viewRealTimeLog"
      @viewInstance="viewInstance"
      @taskClick="openTaskDetail"
      @loadMore="loadMoreTasks"
      @refresh="refreshRunningTasks"
    />

    <instance
      :visible="DataView"
      :taskType="1"
      @update:visible="DataView = $event"
      @confirm="submitForm"
      :data="form"
      title="运行实例"
    />
    <TaskLogDialog ref="taskLogDialogRef" />
    <el-dialog
      title="调度周期"
      v-model="openCron"
      :append-to="$refs['app-container']"
      destroy-on-close
      :appendTo="'#app'"
    >
      <ScheduleConfig dialog
        ref="crontabRef"
        @hide="openCron = false"
        @fill="crontabFill"
        :expression="expression"
      >
      </ScheduleConfig>
    </el-dialog>
    <!-- 新增 -->
    <add
      :visible="taskConfigDialogVisible"
      title="新增任务"
      @update:visible="taskConfigDialogVisible = $event"
      @save="handleSave"
      @confirm="handleConfirm"
      :data="nodeData"
      :userList="userList"
      :info="route.query.info"
      :catCode="tableStore.params.catCode"
      :deptOptions="deptOptions"
      mode="batch"
    />
  </div>
</template>

<script setup name="DppIntegratioTask">
import {
  CircleCheck,
  CircleClose,
  InfoFilled,
  Loading,
} from "@element-plus/icons-vue";
import {
  listDppEtlTask,
  delDppEtlTask,
  addDppEtlTask,
  updateDppEtlTask,
  updateReleaseSchedule,
  updateReleaseJobTask,
  releaseTaskCrontab,
  startDppEtlTask,
  createEtlTaskFront,
  copyCreateEtl,
  getEtlTaskStatistics,
  getEtlTaskInstanceList,
  execute,
} from "@/api/dpp/task/index.js";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { showTaskVerifyError } from "@/api/dpp/componentVerify/componentVerify.js";
import { cronToZh } from "@/utils/cronUtils";
import { timeAgo } from "@/utils/time";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import instance from "@/views/dpp/components/logs/instance.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
const userStore = useUserStore();
import { useRoute, useRouter } from "vue-router";
import useUserStore from "@/store/system/user";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat";
import add from "./add/add.vue";
import { deptUserTree } from "@/api/system/system/user.js";
import RunningTasksPanel from "@/views/dpp/components/logs/runningTasksPanel.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import {
  ref,
  reactive,
  computed,
  getCurrentInstance,
  watch,
  onMounted,
  onUnmounted,
  onActivated,
  onDeactivated,
  nextTick,
} from "vue";

const { proxy } = getCurrentInstance();

const deptTreeExtraParams = computed(() => {
  return {
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
  };
});

const executeLoading = reactive({});
const deleteLoading = reactive({});
const loading = ref(false);

// 每个离线任务行维护一个独立的执行状态轮询器，避免多行同时执行时互相覆盖。
const executionPollers = new Map();

// 将实例时间转换为时间戳，用于判断返回的成功记录是否早于本次执行。
const parseExecutionTime = (value) => {
  if (!value) return 0;
  if (value instanceof Date) return value.getTime();
  const timestamp = new Date(String(value).replace(" ", "T")).getTime();
  return Number.isNaN(timestamp) ? 0 : timestamp;
};

// 从接口返回的候选记录中按创建时间和实例 ID 选择最新一条。
const getLatestExecutionInstance = (rows = []) => {
  return (
    [...rows].sort((left, right) => {
      const timeDiff =
        parseExecutionTime(right.createTime) -
        parseExecutionTime(left.createTime);
      if (timeDiff !== 0) return timeDiff;
      return (Number(right.id) || 0) - (Number(left.id) || 0);
    })[0] || null
  );
};
// 停止指定任务的轮询，并清理对应定时器和 Map 记录。
const stopExecutionPoller = (taskId) => {
  const key = String(taskId);
  const poller = executionPollers.get(key);
  // 任务没有对应轮询器时无需执行清理。
  if (!poller) return;
  poller.stopped = true;
  // 存在下一次轮询定时器时，先取消定时器。
  if (poller.timer) {
    clearTimeout(poller.timer);
  }
  executionPollers.delete(key);
};

// 页面卸载时停止所有任务轮询，避免组件销毁后继续请求接口。
const stopAllExecutionPollers = () => {
  [...executionPollers.keys()].forEach(stopExecutionPoller);
};

const api = {
  list: listAttTaskCat,
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};
const {
  dpp_etl_task_status,
  dpp_etl_task_execution_type,
  dpp_task_current_status,
} = proxy.useDict(
  "dpp_etl_task_status",
  "dpp_etl_task_execution_type",
  "dpp_task_current_status"
);

const route = useRoute();
const router = useRouter();

// Table and Search Store
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "任务信息",
      prop: "name",
      align: "left",
      width: 390,
      info: {
        icon: (row) => getDatasourceIcon(row.draftJson),
        title: "name",
        desc: "description",
        click: (row) =>
          routeTo("/dpp/integratioTask/batch/detail", {
            ...row,
            info: true,
          }),
      },
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 190,
      tag: true,
      align: "left",
    },
    {
      label: "最近执行信息",
      width: 180,
      slot: "lastExecute",
      align: "left",
      headerTooltip:
        "点击下方的状态标签，任务运行中可查看实时日志，运行结束可查看最新日志。",
      showHeaderTooltip: true,
    },
    {
      label: "运行控制",
      prop: "status",
      width: 150,
      slot: "releaseState",
      align: "left",
    },
    {
      label: "策略与调度",
      prop: "cronExpression",
      width: 200,
      slot: "cronExpression",
      align: "left",
    },

    {
      label: "责任人",
      width: 120,
      align: "left",
      list: [
        { prop: "personChargeName", class: "person-charge-ellipsis" },
        { prop: "contactNumber" },
      ],
    },
    // {
    //   label: "创建人",
    //   width: 120,
    //   align: "left",
    //   list: [
    //     { prop: "createBy", class: "person-charge-ellipsis" },
    //     { prop: "createUserContactNumber" },
    //   ],
    // },
    // {
    //   label: "创建时间",
    //   prop: "createTime",
    //   sortable: true,
    //   sortableKey: "create_time",
    //   date: true,
    //   width: 150,
    //   align: "left",
    // },

    {
      label: "操作",
      align: "center",
      fixed: "right",
      slot: "action",
      width: 240,
    },
  ],
  events: {
    onDataLoaded: recoverExecutionPollers,
  },
  func: listWrapper,
  params: {
    catCode: null,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    currentStatus: null,
    executeTime: [],
    processType: "2",
  },
});

let userList = ref([]);
let deptOptions = ref([]);
function getDeptTree() {
  console.log("getDeptTree called");
  listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  }).then((response) => {
    deptOptions.value = [];
    var children = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "任务类目",
        value: "",
        id: 0,
        children: children,
      },
    ];
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}

const searchStore = reactive({
  items: [
    {
      label: "任务名称",
      prop: "name",
      align: "left",
      component: { is: "input", placeholder: "请输入任务名称" },
    },
    {
      label: "任务状态",
      prop: "status",
      component: {
        is: "select",
        placeholder: "请选择任务状态",
        options: dpp_etl_task_status,
      },
    },
    {
      label: "执行状态",
      prop: "currentStatus",
      type: "select",
      component: { is: "select", options: dpp_task_current_status },
    },
    {
      label: "执行时间",
      prop: "executeTime",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
    {
      label: "责任人",
      prop: "personCharge",
      component: {
        is: "tree-select",
        data: userList,
        props: { value: "userId", label: "nickName", children: "children" },
        valueKey: "ID",
        placeholder: "请选择责任人",
        checkStrictly: true,
      },
    },
  ],
});

function listWrapper(params) {
  const p = { ...params };
  p.projectId = userStore.projectId;
  p.projectCode = userStore.projectCode;

  if (p.executeTime && p.executeTime.length === 2) {
    p.startTime = `${p.executeTime[0]} 00:00:00`;
    p.endTime = `${p.executeTime[1]} 23:59:59`;
  }
  delete p.executeTime;

  return listDppEtlTask(p);
}

function handleQuery() {
  tableRef.value.getList();
  loadStatistics();
}

function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = "";
  tableStore.params.currentStatus = null; // Clear currentStatus
  tableStore.params.executeTime = []; // Clear executeTime
  handleQuery();
}

// 部门树
const leftWidth = ref(280);
const DeptTreeRef = ref(null);
function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}

import runningTaskIcon from "@/assets/modules/dpp/icons/etl/instance/running-task.svg";
import todayErrorTaskIcon from "@/assets/modules/dpp/icons/etl/instance/today-error-task.svg";
import todayExecutionIcon from "@/assets/modules/dpp/icons/etl/instance/today-execution.svg";
import todaySuccessRateIcon from "@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg";

const statsCards = ref([
  {
    name: "运行中任务",
    value: 0,
    unit: "次",
    iconClass: "icon-blue",
    iconSrc: runningTaskIcon,
    type: "running",
    tip: "当前至少有一个实例正在运行的任务数，按任务去重",
  },
  {
    name: "今日异常任务",
    value: 0,
    unit: "次",
    iconClass: "icon-orange",
    iconSrc: todayErrorTaskIcon,
    type: "failed",
    tip: "最近一次执行结果为失败的任务数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconClass: "icon-blue",
    iconSrc: todayExecutionIcon,
    type: "",
    tip: "今日产生的所有执行实例数量",
  },
  {
    name: "今日成功率",
    value: 0,
    unit: "%",
    iconClass: "icon-green",
    iconSrc: todaySuccessRateIcon,
    type: "success",
    tip: "今日已结束实例中，成功次数 ÷（成功次数 + 失败次数）",
  },
]);
const statsTime = ref("2026-07-08 09:30:00");

const showRunningTasks = ref(false);
const selectedStatsIndex = ref(0);
const runningTasks = ref([]);

const runningTasksQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  status: "running",
  loading: false,
});

const noMoreTasks = computed(
  () =>
    runningTasks.value.length >= runningTasksQuery.total &&
    runningTasksQuery.total > 0
);

async function toggleRunningTasks(index) {
  selectedStatsIndex.value = index;
  showRunningTasks.value = false;

  let status = statsCards.value[index].type;

  tableStore.params.currentStatus = status;
  if (status === "running") {
    tableStore.params.executeTime = [];
  } else {
    const today = proxy.parseTime(new Date(), "{y}-{m}-{d}");
    tableStore.params.executeTime = [today, today];
  }

  handleQuery(); // Refresh the main table

  if (index === 0 && isMountedAndReady.value) {
    try {
      const res = await getEtlTaskInstanceList({
        pageNum: 1,
        pageSize: 1,
        taskType: "1",
        status: "running",
        processType: tableStore.params.processType,
        projectId: userStore.projectId,
        projectCode: userStore.projectCode,
      });
      if (res.code === 200 && res.data.rows && res.data.rows.length > 0) {
        // taskLogDialogRef.value.open(res.data.rows[0].id); // 移除自动打开日志弹窗的逻辑
      }
    } catch (e) {
      console.error("获取运行中任务失败", e);
    }
  }
}

function openTaskDetail(task) {
  handleDataView(task);
}

function viewRealTimeLog(task) {
  if (taskLogDialogRef.value) {
    taskLogDialogRef.value.open(task.id);
  }
}

function viewInstance(task) {
  handleDataView(task);
}

const loadMoreTasks = () => {
  if (noMoreTasks.value || runningTasksQuery.loading) return;
  loadRunningTasks(selectedStatsIndex.value, true);
};

function refreshRunningTasks() {
  loadRunningTasks(selectedStatsIndex.value);
}

const currentPanelTitle = computed(() => {
  if (!showRunningTasks.value) return "";
  return statsCards.value[selectedStatsIndex.value]?.name || "";
});

const loadStatistics = async () => {
  try {
    const p = { ...tableStore.params };
    p.projectId = userStore.projectId;
    p.projectCode = userStore.projectCode;
    if (p.executeTime && p.executeTime.length === 2) {
      p.startTime = `${p.executeTime[0]} 00:00:00`;
      p.endTime = `${p.executeTime[1]} 23:59:59`;
    }
    delete p.executeTime;

    const res = await getEtlTaskStatistics(p);
    if (res.code == 200) {
      const data = res.data || {};
      statsCards.value[0].value = data.runningCount || 0;
      statsCards.value[1].value = data.todayErrorCount || 0;
      statsCards.value[2].value = data.todayExecuteCount || 0;
      statsCards.value[3].value = data.todaySuccessRate || 0;
      statsTime.value = proxy.parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
    }
  } catch (e) {
    console.error(e);
  }
};

const loadRunningTasks = async (index = 0, isLoadMore = false) => {
  if (runningTasksQuery.loading) return;
  runningTasksQuery.loading = true;

  if (!isLoadMore) {
    runningTasksQuery.pageNum = 1;
    runningTasks.value = [];
    runningTasksQuery.total = 0;

    let status = "";
    if (index === 0) status = "running";
    else if (index === 1) status = "6";
    else if (index === 2) status = null;
    else if (index === 3) status = "7";
    runningTasksQuery.status = status;
  } else {
    runningTasksQuery.pageNum++;
  }

  try {
    const res = await getEtlTaskInstanceList({
      pageNum: runningTasksQuery.pageNum,
      pageSize: runningTasksQuery.pageSize,
      taskType: "1",
      status: runningTasksQuery.status,
      processType: tableStore.params.processType,
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    });
    if (res.code === 200) {
      const newTasks = res.data.rows || [];
      if (!isLoadMore) {
        runningTasks.value = newTasks;
      } else {
        runningTasks.value = [...runningTasks.value, ...newTasks];
      }
      runningTasksQuery.total = res.data.total || 0;
    }
  } catch (e) {
    console.error(e);
    if (isLoadMore) runningTasksQuery.pageNum--;
  } finally {
    runningTasksQuery.loading = false;
  }
};

// 将查询到的执行实例字段同步到当前任务行，立即更新页面状态。
const mergeExecutionInstanceToRow = (row, instance) => {
  const patch = {
    taskInstanceId: instance.id,
    lastExecuteTime:
      instance.startTime || instance.createTime || row.lastExecuteTime,
    lastExecuteEndTime: instance.endTime,
    currentStatus: instance.currentStatus,
    duration: instance.duration,
  };
  Object.assign(row, patch);
  // 查询或刷新替换表格数据后，同步更新当前表格中的新行对象。
  tableRef.value?.updateRow?.(row.id, patch);
  return patch;
};

// 为单个离线任务创建独立轮询器，多个任务之间互不共享状态。
const startExecutionPoller = (row, submittedAt) => {
  const taskId = String(row.id);
  // 同一任务重复点击时，先取消旧轮询，确保只保留一个有效轮询器。
  stopExecutionPoller(taskId);

  const poller = {
    taskId: row.id,
    row,
    submittedAt,
    previousInstanceId: Number(row.taskInstanceId) || 0,
    timer: null,
    requesting: false,
    stopped: false,
    emptyResultCount: 0,
    oldInstanceCount: 0,
  };
  executionPollers.set(taskId, poller);

  let poll;
  // 接口成功且状态未结束时安排下一次查询。
  const scheduleNext = () => {
    if (poller.stopped) return;
    poller.timer = setTimeout(poll, 2000);
  };

  // 执行一次轮询请求，查询并同步本任务最新执行实例。
  poll = async () => {
    // 已停止或上一轮请求尚未结束时，跳过本轮，避免并发请求。
    if (poller.stopped || poller.requesting) return;
    poller.requesting = true;

    try {
      const query = {
        taskId: poller.taskId,
        taskType: "1",
        projectId: userStore.projectId,
        projectCode: userStore.projectCode,
        pageNum: 1,
        pageSize: 1,
      };

      const res = await getEtlTaskInstanceList(query);
      // 只有接口成功且返回实例记录时，才继续进行实例匹配和状态同步。
      // 轮询接口返回非 200 时停止当前任务轮询，避免无效请求持续发送。
      if (Number(res?.code) !== 200) {
        stopExecutionPoller(taskId);
        return;
      }
      const rows = res.data?.rows || [];
      if (rows.length === 0) {
        poller.emptyResultCount += 1;
        poller.oldInstanceCount = 0;
        if (poller.emptyResultCount > 30) {
          stopExecutionPoller(taskId);
          return;
        }
        scheduleNext();
        return;
      }
      poller.emptyResultCount = 0;
      const instance = getLatestExecutionInstance(rows);
      if (instance) {
        // 无论旧记录是成功还是失败，只要实例 ID 没有更新，就继续等待本次新实例。
        const instanceCreatedAt = parseExecutionTime(instance.createTime);
        const instanceId = Number(instance.id) || 0;
        const isPreviousInstance =
          poller.submittedAt > 0 && poller.previousInstanceId > 0
            ? instanceId <= poller.previousInstanceId
            : false;
        if (
          isPreviousInstance ||
          (poller.submittedAt > 0 &&
            instanceId === 0 &&
            instanceCreatedAt > 0 &&
            instanceCreatedAt <= poller.submittedAt)
        ) {
          poller.oldInstanceCount += 1;
          if (poller.oldInstanceCount > 30) {
            stopExecutionPoller(taskId);
            return;
          }
          scheduleNext();
          return;
        }
        poller.oldInstanceCount = 0;
        mergeExecutionInstanceToRow(poller.row, instance);
        // 只使用 list 返回的 currentStatus 判断是否继续轮询。
        const currentStatus = instance.currentStatus;
        if (currentStatus !== "running" && currentStatus !== "waiting") {
          stopExecutionPoller(taskId);
          handleQuery();
          return;
        }
      }
    } catch {
      // 请求异常时停止当前任务轮询，不增加任何提示。
      stopExecutionPoller(taskId);
      return;
    } finally {
      // 无论请求成功或失败，都要释放请求锁，允许下一轮查询。
      poller.requesting = false;
    }

    scheduleNext();
  };

  void poll();
};

// 页面首次加载或列表刷新后，根据后端返回的运行状态恢复并重新绑定轮询器。
function recoverExecutionPollers(rows = []) {
  rows
    .filter(
      (row) =>
        row.currentStatus === "running" || row.currentStatus === "waiting"
    )
    .forEach((row) => startExecutionPoller(row, 0));
}

// 任务配置
const taskConfigDialogVisible = ref(false);
let nodeData = ref({ taskConfig: {}, name: null });

const openTaskConfigDialog = () => {
  nodeData.value = { taskConfig: {}, name: null };
  taskConfigDialogVisible.value = true;
};

const handleSave = (form) => {
  const parms = {
    ...form,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    draftJson: JSON.stringify({ ...form }),
  };
  createEtlTaskFront(parms).then((res) => {
    if (res.code == 200) {
      handleQuery();
    }
  });
};

const handleConfirm = (form) => {
  const parms = {
    ...form,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    draftJson: JSON.stringify({ ...form }),
  };
  createEtlTaskFront(parms).then((res) => {
    if ((res.code = 200)) {
      handleQuery();
      routeTo("/dpp/integratioTask/batch/edit", res.data);
    }
  });
};

// Actions
function handleStatusChange(id, row) {
  const text = row.status == "1" ? "上线" : "下线";
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"数据集成任务吗？')
    .then(function () {
      updateReleaseJobTask({
        id,
        releaseState: row.status,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          handleQuery();
        })
        .catch((error) => {
          if (Number(error?.code) === 10001) {
            showTaskVerifyError(error.data);
          }
          row.status = row.status === "1" ? "0" : "1";
        });
    })
    .catch((error) => {
      row.status = row.status === "1" ? "0" : "1";
    });
}

function handleschedulerState(id, row) {
  const text = row.schedulerState == "1" ? "上线" : "下线";
  const cronText = cronToZh(row.cronExpression) || "未配置调度周期";
  proxy.$modal
    .confirm(
      '确认要"' +
        text +
        '","' +
        row.name +
        '"数据集成调度状态吗？\n当前调度周期：' +
        cronText
    )
    .then(function () {
      updateReleaseSchedule({
        id,
        schedulerState: row.schedulerState,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          handleQuery();
        })
        .catch((error) => {
          proxy.$modal.msgError(error?.msg || error?.message || "操作失败");
          row.schedulerState = row.schedulerState == "1" ? "0" : "1";
        });
    })
    .catch((error) => {
      row.schedulerState = row.schedulerState == "1" ? "0" : "1";
    });
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id,
          info: row.info,
        },
      });
    }
  }
}

// Cron and Instance
const openCron = ref(false);
const expression = ref("");
const row = ref({});

function handleJobLog(data) {
  row.value = data || {};
  expression.value = data.cronExpression || "";
  openCron.value = true;
}

function crontabFill(value) {
  row.value.crontab = value;
  releaseTaskCrontab({
    crontab: row.value.crontab,
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
    id: row.value.id,
  }).then((response) => {
    proxy.$modal.msgSuccess("操作成功");
    handleQuery();
  });
}

const DataView = ref(false);
const form = ref({});
const taskLogDialogRef = ref(null);
function handleDataView(row) {
  form.value = row;
  DataView.value = true;
}

function submitForm() {
  handleQuery();
}

const handleExecuteStop = async (row) => {
  if (!row?.taskInstanceId) {
    proxy.$modal.msgWarning("当前任务无法停止，请刷新后重试");
    return;
  }
  loading.value = true;
  try {
    const res = await execute(row.taskInstanceId, "STOP");
    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess("执行成功");
    } else {
      proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
    }
  } finally {
    setTimeout(() => {
      loading.value = false;
      handleQuery();
    }, 2000);
  }
};

const handleExecuteOnce = async (row) => {
  if (!row?.id) {
    proxy.$modal.msgWarning("无效的任务id，请刷新后重试");
    return;
  }
  proxy.$modal
    .confirm(`确认要执行一次数据集成任务【${row.name || row.id}】吗？`)
    .then(async () => {
      executeLoading[row.id] = true;
      try {
        const res = await startDppEtlTask(row.id);
        if (Number(res?.code) === 200) {
          const submittedAt = Date.now();
          proxy.$modal.msgSuccess("执行成功");
          // 启动接口确认成功后，再为当前行创建独立轮询器。
          startExecutionPoller(row, submittedAt);
        } else {
          stopExecutionPoller(row.id);
          proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
        }
      } catch (error) {
        stopExecutionPoller(row.id);
        if (error?.msg) proxy.$modal.msgWarning(error.msg);
      } finally {
        executeLoading[row.id] = false;
      }
    })
    .catch(() => {
      if (row?.id) {
        executeLoading[row.id] = false;
      }
    });
};

function openTaskLogDialog(row) {
  try {
    if (!row?.taskInstanceId) {
      proxy.$modal.msgWarning("暂无最近执行日志");
      return;
    }
    if (taskLogDialogRef.value) {
      taskLogDialogRef.value.open(row.taskInstanceId);
    }
  } catch {
    //
  }
}

const handleClone = (row) => {
  proxy.$modal
    .confirm(`确定要克隆任务【${row.name}】吗？`)
    .then(() => {
      return copyCreateEtl({
        id: Number(row.id),
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
    })
    .then(() => {
      handleQuery();
    })
    .catch(() => {});
};

function handleDelete(row) {
  const ids = row.id;
  proxy.$modal
    .confirm('是否确认删除数据集成任务编号为"' + ids + '"的数据项？')
    .then(function () {
      deleteLoading[row.id] = true;
      return delDppEtlTask(ids);
    })
    .then(() => {
      handleQuery();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {})
    .finally(() => {
      deleteLoading[row.id] = false;
    });
}

const getDatasourceIcon = (json) => {
  let type = json && JSON.parse(json).taskType;
  switch (type) {
    case "FLINK":
      return new URL("@/assets/common/icons/flink.svg", import.meta.url).href;
    case "SPARK":
      return new URL("@/assets/common/icons/spark.svg", import.meta.url).href;
    case "DATAX":
      return new URL("@/assets/common/icons/icon-datax.svg", import.meta.url)
        .href;
    default:
      return null;
  }
};

const getStatus = (status) => {
  if (status == "-1") {
    return "-1";
  } else {
    return "0";
  }
};

const isMountedAndReady = ref(false);

const initializePageData = async () => {
  console.log("initializePageData called");
  await getDeptTree(); // 获取部门树数据
  await loadRunningTasks(selectedStatsIndex.value); // 加载运行中的任务
  handleQuery(); // 调用 handleQuery 确保主表格加载数据
};

onMounted(async () => {
  console.log("onMounted called");
  if (userStore.projectId) {
    await initializePageData();
  }
  await nextTick();
  isMountedAndReady.value = true;
});

watch(
  () => userStore.projectId,
  async (newProjectId) => {
    console.log(
      "watch userStore.projectId called, newProjectId:",
      newProjectId
    );
    if (newProjectId) {
      await initializePageData();
      await nextTick();
      isMountedAndReady.value = true;
    }
  },
  { immediate: true }
);

usePageRefresh("integratioTask", async () => {
  console.log("usePageRefresh callback called");
  await initializePageData();
  await nextTick();
  isMountedAndReady.value = true;
});

onUnmounted(() => {
  stopAllExecutionPollers();
});

onDeactivated(() => {
  stopAllExecutionPollers();
});

onActivated(() => {
  if (isMountedAndReady.value) {
    handleQuery();
  }
});
</script>

<style lang="scss" src="@/styles/common/table-style-optimized.scss"></style>

<style scoped lang="scss">
.task-detail-content {
  .detail-section {
    margin-bottom: 24px;

    .detail-section-title {
      display: flex;
      align-items: center;
      font-size: 16px;
      font-weight: 600;
      color: #1e293b;
      margin-bottom: var(--qt-space-4);

      &::before {
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        margin-right: var(--qt-title-marker-gap);
        border-radius: var(--qt-title-marker-radius);
        background: var(--qt-title-marker-color);
        content: "";
      }
    }

    .detail-info-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: var(--qt-space-4);

      .detail-info-item {
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-1);

        .detail-label {
          font-size: 12px;
          color: #94a3b8;
        }

        .detail-value {
          font-size: var(--qt-font-size-base);
          color: #1e293b;
        }
      }
    }

    .detail-logs {
      background: #f8fafc;
      border-radius: 8px;
      padding: var(--qt-space-3);
      max-height: 300px;
      overflow-y: auto;

      .detail-log-item {
        display: flex;
        align-items: flex-start;
        gap: var(--qt-space-2);
        font-size: 12px;
        margin-bottom: var(--qt-space-2);

        &:last-child {
          margin-bottom: 0;
        }

        .log-time {
          color: #94a3b8;
          flex-shrink: 0;
        }

        .log-level {
          flex-shrink: 0;
          font-weight: 600;

          &.INFO {
            color: #3b82f6;
          }

          &.WARN {
            color: #f59e0b;
          }

          &.ERROR {
            color: #ef4444;
          }
        }

        .log-content {
          color: #475569;
          word-break: break-all;
        }
      }

      .empty-logs {
        text-align: center;
        color: #94a3b8;
        padding: var(--qt-space-4);
      }
    }
  }

  .detail-actions {
    display: flex;
    gap: var(--qt-space-3);
    justify-content: flex-end;
    padding-top: var(--qt-space-4);
    border-top: 1px solid #e2e8f0;
  }
}

.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 auto;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}

.last-execute-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: var(--qt-font-size-base);
  color: #1e293b;
}

.last-execute-info__row {
  display: flex;
  align-items: center;
  min-width: 0;
}

.last-execute-info :deep(.el-tag) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;
}

.last-execute-info :deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.last-execute-info :deep(.status-icon) {
  display: block;
  width: 12px !important;
  height: 12px !important;
}

.last-execute-info :deep(.status-text) {
  position: static;
  top: auto;
}

.last-execute-info :deep(.el-tag--small) {
  height: 20px;
  padding: 3px 6px;
  font-size: 10px !important;
  line-height: 18px;
}

.last-execute-info__label {
  flex: 0 0 auto;
  color: #64748b;
}

.last-execute-info__value {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
