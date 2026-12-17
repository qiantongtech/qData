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
    <el-container>
      <QtTree
        ref="DeptTreeRef"
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入任务类目名称'"
        @node-click="handleNodeClick"
        wrapHeightClass=".main-content"
      />
      <el-main class="main-content" ref="mainContentRef">
        <StatsCardContainer
          :cards="statsCards"
          :selectedIndex="selectedStatsIndex"
          :showPanel="showRunningTasks"
          :statsTime="statsTime"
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
            <el-button
              type="danger"
              plain
              icon="CircleClose"
              :loading="batchRunning"
              :disabled="!canBatchStop || batchRunning"
              @click="handleBatchStop"
            >
              批量停止
            </el-button>
            <el-button
              type="primary"
              plain
              icon="RefreshRight"
              :loading="batchRunning"
              :disabled="!canBatchRerun || batchRunning"
              @click="handleBatchRerun"
            >
              批量重跑
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #status="{ row }">
              <div class="flex-column fz14 last-execute-col">
                <template v-if="row.createTime">
                  <StatusTag
                    :status="row.currentStatus"
                    @click="logDetailCatList(row)"
                  />
                </template>
              </div>
            </template>
            <template #executeTimeCombinedSlot="{ row }">
              <div>
                <span>{{
                  row.startTime === "-" || !row.startTime
                    ? "-"
                    : proxy.parseTime(row.startTime)
                }}</span>
                <span> - </span>
                <span>{{
                  row.endTime === "-" || !row.endTime
                    ? "-"
                    : proxy.parseTime(row.endTime)
                }}</span>
              </div>
            </template>
            <template #durationSlot="{ row }">
              <span>{{ row.duration || "-" }}</span>
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="
                  routeTo('/dpp/instance/integratio/detail', {
                    ...row,
                    info: true,
                  })
                "
                >详情</el-button
              >
              <el-button
                link
                type="warning"
                icon="Download"
                @click="handleExport(row)"
                @mousedown="(e) => e.preventDefault()"
              >
                下载日志
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>

        <el-dialog
          title="查看日志"
          v-model="open"
          width="1200px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
          <div v-html="formattedText"></div>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="cancel">关 闭</el-button>
            </div>
          </template>
        </el-dialog>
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

    <TaskLogDialog ref="logDialogRef" @task-completed="handleTaskCompleted" />
  </div>
</template>

<script setup name="Integratio">
import {
  ref,
  reactive,
  computed,
  watch,
  onMounted,
  onUnmounted,
  nextTick,
} from "vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import {
} from "@/api/dpp/instance/integratio";
import { listDppEtlTaskInstance } from "@/api/dpp/instance/job";
import { getToken } from "@/utils/auth.js";
import useUserStore from "@/store/system/user";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import {
  getEtlTaskInstanceList,
  getEtlTaskInstanceStatistics,
} from "@/api/dpp/task/index.js";
import RunningTasksPanel from "@/views/dpp/components/logs/runningTasksPanel.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { execute } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
const { proxy } = getCurrentInstance();
let activeName = ref("first");
const dicts = proxy.useDict(
  "dpp_etl_node_instance",
  "dpp_etl_task_instance_command_type",
  "dpp_task_current_status"
);

const userStore = useUserStore();
const open = ref(false);
const openDetail = ref(false);
const tableRef = ref(null);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const emit = defineEmits(["resetCat"]);
const props = defineProps({
  fixedProcessType: { type: String, default: undefined },
});

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "start_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    { type: "selection", width: 55 },
    {
      label: "编号",
      prop: "id",
      sortable: true,
      width: 155,
    },
    {
      label: "任务实例名称",
      prop: "name",
      align: "left",
      width: 400,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行类型",
      prop: "commandType",
      width: 120,
      dict: "dpp_etl_task_instance_command_type",
    },
    {
      label: "执行状态",
      prop: "status",
      minWidth: 130,

      slot: "status",
    },
    {
      label: "最近执行时间",
      prop: "startTime",
      width: 320,
      sortable: true,
      slot: "executeTimeCombinedSlot",
    },
    {
      label: "运行时长",
      prop: "duration",
      width: 140,
      slot: "durationSlot",
    },
    {
      label: "责任人",
      prop: "personChargeName",
      width: 100,
    },
    {
      label: "创建人",
      prop: "createBy",
      width: 100,
      showOverflowTooltip: true,
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 160,
    },
    {
      label: "操作",
      width: 200,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listDppEtlTaskInstance,
  params: {
    catCode: null,
    taskType: 1,
  },
  events: {
    formatParams({ time, ...params }) {
      params.processType = props.fixedProcessType;
      if (time?.length) {
        params.startTime = `${time[0]} 00:00:00`;
        params.endTime = `${time[1]} 23:59:59`;
      }
      return params;
    },
  },
});

function handleTimeChange(value) {
  if (!value) {
    handleTimeClear();
    return;
  }
  tableStore.params.startTime = value[0] + " 00:00:00";
  tableStore.params.endTime = value[1] + " 23:59:59";
  handleQuery();
}
function handleTimeClear() {
  tableStore.params.startTime = null;
  tableStore.params.endTime = null;
}

const searchStore = reactive({
  items: [
    {
      label: "任务实例名称",
      prop: "name",
      align: "left",
      component: {
        is: "input",
      },
    },
    {
      label: "执行状态",
      prop: "status",
      type: "select",
      component: { is: "select", options: dicts.dpp_task_current_status },
    },
    {
      label: "执行时间",
      prop: "time",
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

const logDialogRef = ref(null);

// 打开日志弹窗
const logDetailCatList = (row) => {
  logDialogRef.value.open(row.id);
};

const formattedText = computed(() => {
  return ""; // 当前版本未使用，保留以备后用
});
function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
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

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
}

let deptOptions = ref([]);
/** 下拉树结构 */
function getDeptTree() {
  listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "任务类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}
/** 搜索按钮操作 */
// ---------------- 批量停止 / 批量重跑 ----------------
// 状态码口径与后端 DppEtlTaskInstanceServiceImpl.execute 一致:
// 停止: 0 提交成功 / 1 运行中 / 2 准备暂停 / 3 暂停 / 12 延时执行 / 14 串行等待; 重跑: 3 暂停 / 5 停止 / 6 失败 / 7 成功
const STOPPABLE_STATUS = ["0", "1", "2", "3", "12", "14"];
const RERUNNABLE_STATUS = ["3", "5", "6", "7"];
const selectedRows = ref([]);
const batchRunning = ref(false);
const canStopRow = (row) => STOPPABLE_STATUS.includes(String(row.status));
const canRerunRow = (row) => RERUNNABLE_STATUS.includes(String(row.status));
const canBatchStop = computed(() => selectedRows.value.some(canStopRow));
const canBatchRerun = computed(() => selectedRows.value.some(canRerunRow));

function handleBatchStop() {
  return batchAction({
    rows: selectedRows.value,
    action: "停止",
    entityName: "实例",
    canRun: canStopRow,
    skipReason: "已结束",
    warning: "停止后本次运行将终止，已写入的数据不会自动回滚（不影响任务配置及后续调度）。",
    run: (row) => execute(row.id, "STOP"),
    loading: batchRunning,
    onDone: () => tableRef.value?.getList(),
  });
}

function handleBatchRerun() {
  return batchAction({
    rows: selectedRows.value,
    action: "重跑",
    entityName: "实例",
    canRun: canRerunRow,
    skipReason: "未结束",
    warning: "重跑将按原实例重新执行一次，请确认不会造成数据重复写入。",
    run: (row) => execute(row.id, "REPEAT_RUNNING"),
    loading: batchRunning,
    onDone: () => tableRef.value?.getList(),
  });
}

function handleQuery() {
  tableRef.value && tableRef.value.getList();
}
const DeptTreeRef = ref(null); /** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  handleTimeClear();
  tableStore.params.catCode = null;
  tableStore.params.time = [];
  emit("resetCat");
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
    tip: "当前至少有一个实例正在运行的任务数，按任务去重",
  },
  {
    name: "今日异常任务",
    value: 0,
    unit: "次",
    iconClass: "icon-orange",
    iconSrc: todayErrorTaskIcon,
    tip: "最近一次执行结果为失败的任务数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconClass: "icon-blue",
    iconSrc: todayExecutionIcon,
    tip: "今日产生的所有执行实例数量",
  },
  {
    name: "今日成功率",
    value: 0,
    unit: "%",
    iconClass: "icon-green",
    iconSrc: todaySuccessRateIcon,
    tip: "今日已结束实例中，成功次数 ÷（成功次数 + 失败次数）",
  },
]);
const statsTime = ref("");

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

function toggleRunningTasks(index) {
  selectedStatsIndex.value = index;
  showRunningTasks.value = false; // 始终隐藏运行中任务面板

  let status = "";
  if (index === 0) status = "running";
  else if (index === 1) status = "failed"; // 今日异常任务 -> failed
  else if (index === 2) status = "";
  else if (index === 3) status = "success"; // 今日成功率 -> success

  tableStore.params.status = status;

  const today = proxy.parseTime(new Date(), "{y}-{m}-{d}");
  tableStore.params.time = [today, today];

  handleQuery();
}

function openTaskDetail(task) {
  routeTo("/dpp/instance/integratio/detail", { ...task, info: true });
}

function viewRealTimeLog(task) {
  if (logDialogRef.value) {
    logDialogRef.value.open(task.id);
  }
}

function viewInstance(task) {
  routeTo("/dpp/instance/integratio/detail", { ...task, info: true });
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
    const res = await getEtlTaskInstanceStatistics({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      taskType: "1",
      processType: props.fixedProcessType,
    });
    if (res.code === 200) {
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
    else if (index === 2) status = "";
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
      processType: props.fixedProcessType,
      status: runningTasksQuery.status,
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

// 多选框选中数据
function handleSelectionChange(selection) {
  selectedRows.value = selection;
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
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

// 监听projectCode数据变化
watch(
  () => userStore.projectCode,
  (projectCode) => {
    if (projectCode) {
      tableStore.params.projectCode = projectCode;
      handleQuery();
      getDeptTree();
      loadStatistics();
      loadRunningTasks(selectedStatsIndex.value);
    }
  },
  { immediate: true }
);
getDeptTree();
if (userStore.projectCode) {
  loadStatistics();
  loadRunningTasks(selectedStatsIndex.value);
}
</script>
