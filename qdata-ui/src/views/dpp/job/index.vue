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
    <GuideTip tip-id="dpp/tasks.list" />

    <el-container>
      <el-main class="main-content" ref="mainContentRef">
        <StatsCardContainer
          :cards="statsCards"
          :selectedIndex="selectedStatsIndex"
          :showPanel="false"
          :statsTime="statsTime"
          :loading="statsLoading"
          processType="2"
          @cardClick="handleStatsCardClick"
          @refresh="loadStatistics"
        />
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQueryClick"
              @reset="handleResetQueryClick"
            />
          </template>
          <template #actions-data>
            <el-button type="primary" plain @click="openTaskConfigDialog">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="success"
              plain
              icon="CircleCheck"
              :loading="batchUpdating"
              :disabled="!canBatchEnable || batchUpdating"
              @click="handleBatchEnable"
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
            >
              批量暂停调度
            </el-button>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :loading="batchDeleteLoading"
              :disabled="!selectedRows.length || batchUpdating"
              @click="handleBatchDelete"
            >
              批量删除
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #releaseState="{ row }">
              <div class="flex-column fz12">
                <div class="flex-center">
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
                :status="isStarting(row) ? 'starting' : row.currentStatus"
                class="clickable-status"
                @click="openTaskLogDialog(row)"
              />
              <div class="last-execute-info">
                <span>{{
                  row.lastExecuteTime ? timeAgo(row.lastExecuteTime) : "-"
                }}</span>
                <span class="ml10">{{ row.duration || "-" }}</span>
              </div>
            </template>
            <template #handle="{ row }">
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.status == 1"
                @click="routeTo('/dpp/job/edit', row)"
                >配置</el-button
              >
              <el-button
                link
                type="primary"
                icon="view"
                @click="
                  routeTo('/dpp/job/detail', {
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
                    >删除</el-button
                  >
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
        <dataViewDialog
          :visible="DataView"
          @update:visible="DataView = $event"
          @confirm="submitForm"
          :data="form"
          title="运行实例"
        />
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
      </el-main>
    </el-container>
    <TaskConfigDialog
      v-model:visible="taskConfigDialogVisible"
      :title="'新增作业'"
      :data="currentTaskInfo"
      :userList="userList"
      :info="false"
      @save="handleSave"
      @confirm="handleConfirm"
    />
    <TaskLogDialog ref="taskLogDialogRef" />
  </div>
</template>

<script setup name="DppJob">
import {
  createEtlTaskFront,
  listDppEtlTask,
  delDppEtlTask,
  addDppEtlTask,
  updateDppEtlTask,
  updateReleaseSchedule,
  updateReleaseJobTask,
  releaseTaskCrontab,
  startDppEtlTask,
  getEtlTaskStatistics,
  batchDeleteCheck,
} from "@/api/dpp/task/index.js";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { cronToZh } from "@/utils/cronUtils";
import { timeAgo } from "@/utils/time";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import dataViewDialog from "@/views/dpp/job/components/dataViewDialog.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import TaskConfigDialog from "./add/index.vue";
import { useRoute, useRouter } from "vue-router";
import useUserStore from "@/store/system/user";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  listAttTaskCat,
  getAttTaskCat,
  delAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat";
import runningTaskIcon from "@/assets/modules/dpp/icons/etl/instance/running-task.svg";
import todayErrorTaskIcon from "@/assets/modules/dpp/icons/etl/instance/today-error-task.svg";
import todayExecutionIcon from "@/assets/modules/dpp/icons/etl/instance/today-execution.svg";
import todaySuccessRateIcon from "@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg";

const userStore = useUserStore();
import {
  ref,
  reactive,
  getCurrentInstance,
  toRefs,
  watch,
  onActivated,
  onMounted,
  onUnmounted,
  nextTick,
  computed,
} from "vue";
const tableRef = ref(null);
const { proxy } = getCurrentInstance();
const executeLoading = reactive({});
// 启动中/运行中判定: executeLoading 置为 starting 表示已提交执行、等待调度端生成实例
const isStarting = (row) =>
  executeLoading[row.id] === "starting" ||
  ["starting", "waiting"].includes(String(row.currentStatus || "").trim());
const isRunning = (row) => String(row.currentStatus || "").trim() === "running";
// 运行中列表轮询: 与数据集成/同步任务页一致, 启动中/运行中的行每 3 秒刷新当前页
const listPolling = useSyncListPolling(
  listWrapper,
  (row) => isStarting(row) || isRunning(row),
  () => tableRef.value?.getList()
);
function handleDetail(row) {
  proxy.$router.push({
    path: "/dpp/job/detail",
    query: {
      id: row.id,
      info: true,
    },
  });
}
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: (rows) => {
        selectedRows.value = rows;
      },
      honRowDblclick: handleDetail,
    },
  },
  columns: [
    { type: "selection", width: 55 },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "任务信息",
      prop: "name",
      align: "left",
      width: 450,
      info: {
        icon: (row) => getDatasourceIcon(row.draftJson),
        title: "name",
        desc: "description",
        click: (row) =>
          routeTo("/dpp/job/detail", {
            ...row,
            info: true,
          }),
      },
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 130,
      align: "left",
    },
    {
      label: "最近执行信息",
      width: 190,
      slot: "lastExecute",
      align: "left",
      headerTooltip:
        "点击下方的状态标签，任务运行中可查看实时日志，运行结束可查看最新日志。",
      showHeaderTooltip: true,
    },
    {
      label: "运行控制",
      prop: "status",
      slot: "releaseState",
      align: "left",
      width: 150,
    },
    {
      label: "调度与策略",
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
    {
      label: "创建人",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "createUserContactNumber" },
      ],
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 150,
      align: "left",
    },
    {
      label: "操作",
      width: 240,
      align: "center",
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listPolling.loadList,
  events: {
    // 列表每次加载后按行状态启停轮询
    onDataLoaded: listPolling.onDataLoaded,
  },
  params: {
    catCode: null,
    name: null,
    status: null,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    currentStatus: null,
    executeTime: [],
  },
});
function listWrapper(params) {
  const p = { ...params };
  p.projectId = userStore.projectId;
  p.projectCode = userStore.projectCode;
  p.type = 4;
  p.processType = "2";
  if (p.executeTime && p.executeTime.length === 2) {
    p.startTime = `${p.executeTime[0]} 00:00:00`;
    p.endTime = `${p.executeTime[1]} 23:59:59`;
  }
  delete p.executeTime;
  return listDppEtlTask(p);
}
const searchStore = reactive({
  items: [
    {
      label: "作业名称",
      prop: "name",
      align: "left",
      component: {
        is: "input",
        placeholder: "请输入作业名称",
        props: {
          maxlength: 50,
          // 可选：开启右下角字数统计
          showWordLimit: true,
        },
      },
    },
    {
      label: "作业状态",
      prop: "status",
      component: {
        is: "select",
        placeholder: "请选择作业状态",
        options: proxy.useDict("dpp_etl_task_status").dpp_etl_task_status,
      },
    },
    {
      label: "执行状态",
      prop: "currentStatus",
      component: {
        is: "select",
        placeholder: "请选择执行状态",
        options: proxy.useDict("dpp_task_current_status")
          .dpp_task_current_status,
      },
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
  ],
});
const {
  dpp_etl_task_status,
  dpp_etl_task_execution_type,
  dpp_etl_task_instance,
} = proxy.useDict(
  "dpp_etl_task_status",
  "dpp_etl_task_execution_type",
  "dpp_etl_task_instance"
);
const deptOptions = ref([]);
const leftWidth = ref(280); // 初始左侧宽度
const isResizing = ref(false); // 判断是否正在拖拽
let startX = 0; // 鼠标按下时的初始位置// 初始左侧宽度
const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  document.addEventListener("mousemove", updateResize);
  document.addEventListener("mouseup", stopResize);
};
const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener("mousemove", updateResize);
  document.removeEventListener("mouseup", stopResize);
};
const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX; // 计算鼠标移动距离
    leftWidth.value += delta; // 修改左侧宽度
    startX = event.clientX; // 更新起始位置
    // 使用 requestAnimationFrame 来减少页面重绘频率
    requestAnimationFrame(() => {});
  }
};

const api = {
  list: listAttTaskCat,
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};

const getDatasourceIcon = (json) => {
  let type = json && JSON.parse(json).taskType;
  switch (type) {
    case "FLINK":
      return new URL("@/assets/common/icons/flink.svg", import.meta.url).href;
    case "SPARK":
      return new URL("@/assets/common/icons/spark.svg", import.meta.url).href;
    default:
      return null;
  }
};

/** 下拉树结构 */
function getDeptTree() {
  deptUserTree({
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
  }).then((res) => {
    userList.value = res.data;
  });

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
}
function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQueryClick();
}
const handleExecuteOnce = async (row) => {
  if (!row?.id) {
    proxy.$modal.msgWarning("无效的任务id，请刷新后重试");
    return;
  }
  try {
    await proxy.$modal.confirm("是否确认运行当前任务？");
  } catch {
    return;
  }
  executeLoading[row.id] = "starting";
  // 先恢复轮询, 等待调度端异步生成实例, 列表拿到运行状态后继续自动刷新
  listPolling.resume();
  try {
    const res = await startDppEtlTask(row.id);

    if (Number(res?.code) === 200) {
      proxy.$modal.msgSuccess("执行成功");
    } else {
      proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
    }
  } finally {
    // 实例由调度端异步创建, 稍等再刷新列表, 避免拿到执行前的状态
    setTimeout(() => {
      executeLoading[row.id] = false;
      handleQueryClick();
    }, 1000);
  }
};

const openTaskConfigDialog = () => {
  currentTaskInfo.value = { taskConfig: {} };
  taskConfigDialogVisible.value = true;
};

const handleSave = (data, callbacks = {}) => {
  data.projectCode = userStore.projectCode;
  data.projectId = userStore.projectId;
  data.type = 4; // Job type
  createEtlTaskFront(data)
    .then((res) => {
      proxy.$modal.msgSuccess("新增成功");
      callbacks.onSuccess?.();
      handleQueryClick();
    })
    .catch((error) => {
      callbacks.onError?.();
    });
};

const handleConfirm = (data, callbacks = {}) => {
  data.projectCode = userStore.projectCode;
  data.projectId = userStore.projectId;
  data.type = 4;
  createEtlTaskFront(data)
    .then((res) => {
      proxy.$modal.msgSuccess("新增成功");
      callbacks.onSuccess?.();
      handleQueryClick();
      // Route to edit page
      if (res.data) {
        proxy.$router.push({
          path: "/dpp/job/edit",
          query: { id: res.data.id },
        });
      }
    })
    .catch((error) => {
      callbacks.onError?.();
    });
};

const route = useRoute();
let openCron = ref(false);
const dppEtlTaskList = ref([]);
const taskConfigDialogVisible = ref(false);
const currentTaskInfo = ref({});
const userList = ref([]);
const taskLogDialogRef = ref(null);
const statsTime = ref("");
const statsLoading = ref(false);
const selectedStatsIndex = ref(-1);
const statsCards = ref([
  {
    name: "运行中作业",
    value: 0,
    unit: "个",
    iconSrc: runningTaskIcon,
    type: "running",
    tip: "当前正在运行的作业数，按作业去重",
  },
  {
    name: "今日异常",
    value: 0,
    unit: "次",
    iconSrc: todayErrorTaskIcon,
    type: "failed",
    tip: "今日执行失败的根作业实例数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconSrc: todayExecutionIcon,
    type: "",
    tip: "今日产生的根作业实例数",
  },
  {
    name: "今日成功率",
    value: 0,
    unit: "%",
    iconSrc: todaySuccessRateIcon,
    type: "success",
    tip: "今日成功数 ÷（成功数 + 失败数）",
  },
]);
let row = ref();
let expression = ref("");

async function loadStatistics() {
  const { projectId, projectCode } = userStore;
  if (!projectId || !projectCode) return;

  statsLoading.value = true;
  try {
    const response = await getEtlTaskStatistics({
      projectId,
      projectCode,
      taskType: "4",
      processType: "2",
    });
    if (Number(response?.code) === 200) {
      const stats = response.data || {};
      statsCards.value[0].value = stats.runningCount || 0;
      statsCards.value[1].value = stats.todayErrorCount || 0;
      statsCards.value[2].value = stats.todayExecuteCount || 0;
      statsCards.value[3].value = stats.todaySuccessRate || 0;
      statsTime.value =
        stats.statisticsTime ||
        proxy.parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
    }
  } finally {
    statsLoading.value = false;
  }
}

function handleStatsCardClick(index) {
  selectedStatsIndex.value = index;
  tableStore.params.currentStatus = statsCards.value[index]?.type || null;
  if (index === 0) {
    tableStore.params.executeTime = [];
  } else {
    const today = proxy.parseTime(new Date(), "{y}-{m}-{d}");
    tableStore.params.executeTime = [today, today];
  }
  // 卡片点击仅刷新列表，统计项无需重新请求
  getList();
}

function openTaskLogDialog(row) {
  if (!row?.taskInstanceId) {
    proxy.$modal.msgWarning("暂无最近执行日志");
    return;
  }
  taskLogDialogRef.value?.open(row.taskInstanceId, { mode: "job" });
}
/** 运行实例按钮操作 */
function handleJobLog(data) {
  row.value = "";
  row.value = data || "";
  openCron.value = true;
  expression.value = data.crontab || "";
  console.log("🚀 ~ handleJobLog ~ expression.value:", expression.value);
}
const getStatus = (status) => {
  if (status == "-1") {
    return "-1";
  } else {
    return "0";
  }
};
function handleschedulerState(id, row, e) {
  const text = row.schedulerState == "1" ? "上线" : "下线";
  const cronText = cronToZh(row.cronExpression) || "未配置调度周期";

  // 弹出确认框
  proxy.$modal
    .confirm(
      '确认要"' +
        text +
        '","' +
        row.name +
        '"作业调度状态吗？<br/>当前调度周期：' +
        cronText
    )
    .then(function () {
      loading.value = true;
      // 调用后台接口更新调度状态
      updateReleaseSchedule({
        id,
        schedulerState: row.schedulerState,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          handleQueryClick();
        })
        .catch((error) => {
          // 处理失败时的恢复操作
          row.schedulerState = row.schedulerState === "1" ? "0" : "1"; // 恢复之前的状态
        })
        .finally(() => {
          loading.value = false; // 无论成功失败都停止加载
        });
    })
    .catch((error) => {
      // 失败时恢复状态
      row.schedulerState = row.schedulerState == "1" ? "0" : "1";
    });
}
/** 改变启用状态值 */
function handleStatusChange(id, row, e) {
  const text = row.status == "1" ? "上线" : "下线";

  // 弹出确认框
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"作业任务吗？')
    .then(function () {
      loading.value = true; // 开始加载
      // 调用后台接口更新发布状态
      updateReleaseJobTask({
        id,
        releaseState: row.status,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          handleQueryClick();
        })
        .catch((error) => {
          // 失败时恢复状态
          row.status = row.status === "1" ? "0" : "1";
        })
        .finally(() => {
          loading.value = false; // 无论成功失败都停止加载
        });
    })
    .catch((error) => {
      // 失败时恢复状态
      row.status = row.status === "1" ? "0" : "1";
    });
}

/** 确定后回传值 */
function crontabFill(value) {
  console.log("🚀 ~ crontabFill ~ row.value:", row.value);
  row.value.crontab = value;
  releaseTaskCrontab({
    crontab: row.value.crontab,
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
    id: row.value.id,
  }).then((response) => {
    proxy.$modal.msgSuccess("操作成功");
    getList();
  });
}
let DataView = ref(false);
/** 运行实例接口 */
function handleDataView(row) {
  form.value = row;
  DataView.value = true;
}

const open = ref(false);
const loading = ref(false);
const deleteLoading = reactive({});
const ids = ref([]);
const router = useRouter();
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    status: null,
    type: 4,
  },
  rules: {},
});

const { queryParams, form, rules } = toRefs(data);

watch(
  [() => userStore.projectId, () => userStore.projectCode],
  ([projectId, projectCode]) => {
    if (!projectId || !projectCode) return;

    handleQueryClick();
    getDeptTree();
  },
  { immediate: true }
);

/** 查询作业作业列表 */
function getList() {
  tableRef.value?.getList();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    type: null,
    name: null,
    status: null,
  };
  proxy.resetForm("dppEtlTaskRef");
}

const DeptTreeRef = ref(null);

function handleQueryClick() {
  tableRef.value?.getList();
  // 查询时同步刷新顶部统计项，保持与列表数据一致
  loadStatistics();
}
function handleResetQueryClick() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = "";
  tableStore.params.name = null;
  tableStore.params.status = null;
  tableStore.params.currentStatus = null;
  tableStore.params.executeTime = [];
  selectedStatsIndex.value = -1;
  handleQueryClick();
}
/** 提交按钮 */
function submitForm() {
  proxy.$refs["dppEtlTaskRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDppEtlTask(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            getList();
          })
          .catch((error) => {});
      } else {
        addDppEtlTask(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            getList();
          })
          .catch((error) => {});
      }
    }
  });
}

// ---------------- 批量操作 ----------------
// 任务状态: 草稿(-1)不可切换, 与行内开关一致; 调度中的任务不能禁用, 需先暂停调度; 文案与结果提示统一走 @/utils/batchEnable
const selectedRows = ref([]);
const batchUpdating = ref(false);
const batchDeleteLoading = ref(false);
const isTaskOnline = (row) => String(row?.status) === "1";
const isDraft = (row) => String(row?.status) === "-1";
const isScheduleOn = (row) => String(row?.schedulerState) === "1";
const cannotDisable = (row) => isScheduleOn(row);
const canBatchEnable = computed(() =>
  selectedRows.value.some((row) => !isTaskOnline(row) && !isDraft(row))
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
    entityName: "作业",
    unit: "个",
    loading: batchUpdating,
    onDone: () => handleQueryClick(),
  };
}
function handleBatchEnable() {
  return batchEnable({
    ...batchStatusOptions("1"),
    blocked: isDraft,
    blockedReason: "草稿状态",
  });
}
function handleBatchDisable() {
  return batchDisable({
    ...batchStatusOptions("0"),
    blocked: cannotDisable,
    blockedReason: "调度中",
  });
}

// 批量启用/暂停调度: 仅任务状态为上线的任务可操作, 与行内调度开关一致
const cannotToggleSchedule = (row) => !isTaskOnline(row);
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
    entityName: "作业",
    unit: "个",
    blocked: cannotToggleSchedule,
    blockedReason: "未上线",
    loading: batchUpdating,
    onDone: () => handleQueryClick(),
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

// 批量删除: 已上线的任务不可删(与行内删除一致), 后端再校验一遍; 确认文案与结果提示统一走 @/utils/batchDelete
function handleBatchDelete() {
  return batchDelete({
    rows: selectedRows.value,
    blocked: (row) => isTaskOnline(row),
    checkApi: (ids) => batchDeleteCheck(ids),
    remove: (ids) => delDppEtlTask(ids),
    loading: batchDeleteLoading,
    onSuccess: () => handleQueryClick(),
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  deleteLoading[row.id] = true;
  proxy.$modal
    .confirm('是否确认删除作业编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDppEtlTask(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {})
    .finally(() => {
      deleteLoading[row.id] = false;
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
usePageRefresh("job", () => getList());
</script>

<style lang="scss" src="@/styles/common/table-style-optimized.scss"></style>
<style scoped>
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
</style>
