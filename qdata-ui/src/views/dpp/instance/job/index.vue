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
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入任务类目名称'"
        ref="DeptTreeRef"
        @node-click="handleNodeClick"
        wrapHeightClass=".main-content"
      />

      <el-main class="main-content" ref="mainContentRef">
        <StatsCardContainer
          :cards="statsCards"
          :selectedIndex="selectedStatsIndex"
          :showPanel="false"
          :statsTime="statsTime"
          :loading="statsLoading"
          @cardClick="handleStatsCardClick"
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
            <template #commandType="{ row }">
              <qt-dict-tag
                v-if="row.dataType == '1' || row.dataType == '5'"
                :options="toValue(dicts.dpp_etl_task_instance_command_type)"
                :value="row.commandType"
              />
              <span v-else>-</span>
            </template>
            <template #status="{ row }">
              <StatusTag
                :status="getStatusKey(row)"
                class="clickable-status"
                role="button"
                tabindex="0"
                title="点击查看日志"
                @click.stop="openJobLog(row)"
                @keydown.enter.stop="openJobLog(row)"
                @keydown.space.prevent.stop="openJobLog(row)"
              />
            </template>

            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="View"
                @click="openJobLog(row)"
              >
                查看日志
              </el-button>
              <el-button
                icon="Download"
                link
                type="warning"
                @click="downloadLog(row)"
                @mousedown="(e) => e.preventDefault()"
              >
                下载日志
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <TaskLogDialog ref="taskLogDialogRef" />
  </div>
</template>

<script setup name="Job">
import {
  getEtlTaskInstanceStatistics,
  listDppEtlTreeList,
  subNodeList,
} from "@/api/dpp/instance/job";
import useUserStore from "@/store/system/user";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import {
  computed,
  reactive,
  ref,
  getCurrentInstance,
  toValue,
  watch,
} from "vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { syncRunStatus } from "@/utils/dpp/model.js";
import { execute } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
import runningTaskIcon from "@/assets/modules/dpp/icons/etl/instance/running-task.svg";
import todayErrorTaskIcon from "@/assets/modules/dpp/icons/etl/instance/today-error-task.svg";
import todayExecutionIcon from "@/assets/modules/dpp/icons/etl/instance/today-execution.svg";
import todaySuccessRateIcon from "@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg";
const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "dpp_etl_task_instance",
  "dpp_etl_node_instance",
  "dpp_etl_task_instance_command_type"
);

const userStore = useUserStore();
const deptOptions = ref([]);
const leftWidth = ref(280);
const tableRef = ref(null);
const taskLogDialogRef = ref(null);
const statsTime = ref("");
const statsLoading = ref(false);
const selectedStatsIndex = ref(-1);

const statsCards = ref([
  {
    name: "运行中任务",
    value: 0,
    unit: "次",
    iconSrc: runningTaskIcon,
    type: "running",
    tip: "当前正在运行的作业实例数",
  },
  {
    name: "今日异常",
    value: 0,
    unit: "次",
    iconSrc: todayErrorTaskIcon,
    type: "failed",
    tip: "今日执行失败的作业实例数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconSrc: todayExecutionIcon,
    type: "",
    tip: "今日产生的作业实例数",
  },
  {
    name: "今日成功率",
    value: 0,
    unit: "%",
    iconSrc: todaySuccessRateIcon,
    type: "success",
    tip: "今日成功数 ÷（今日成功数 + 今日失败数）",
  },
]);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      onSelectionChange: (rows) => {
        selectedRows.value = rows;
      },
      rowKey: "dataId",
      lazy: true,
      load: load,
      treeProps: { children: "children", hasChildren: "hasChildren" },
      defaultExpandAll: false,
    },
  },
  columns: [
    { type: "selection", width: 55 },
    {
      label: "编号",
      prop: "id",
      sortable: true,
      width: 100,
    },
    {
      label: "作业实例名称",
      prop: "name",
      align: "left",
      width: 400,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "任务名称",
      prop: "taskName",
      width: 300, align: "left" ,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行类型",
      prop: "commandType",
      width: 100,
      slot: "commandType",
    },
    {
      label: "执行状态",
      prop: "status",
      width: 130,
      align: "center",
      slot: "status",
    },
    {
      label: "开始时间",
      prop: "startTime",
      width: 160,
      date: true,
      sortable: true,
    },
    {
      label: "结束时间",
      prop: "endTime",
      width: 160,
      date: true,
      sortable: "custom",
    },
    {
      label: "运行时长",
      prop: "duration",
      width: 80,
    },
    {
      label: "运行次数",
      prop: "runTimes",
      width: 80,
      align: "center",
    },
    {
      label: "创建人",
      prop: "createBy",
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
      width: 220,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: async (params) => {
    const response = await listDppEtlTreeList(params);
    const rows = response.data?.rows || [];
    rows.forEach((item) => {
      item._rootTaskInstanceId = item.id;
      (item.children || []).forEach((child) => {
        child._rootTaskInstanceId = item.id;
      });
    });
    return response;
  },
  events: {
    formatParams(params) {
      if (!params.time || !params.time.length) return params;
      const { time, ...other } = { ...params };
      other.startTime = `${time[0]} 00:00:00`;
      other.endTime = `${time[1]} 23:59:59`;
      return other;
    },
  },
  params: {
    catCode: null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "作业实例名称",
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
      component: { is: "select", options: dicts.dpp_etl_task_instance },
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

//加载子节点
function load(tree, treeNode, resolve) {
  const params = {
    taskInstanceId: tree.taskInstanceId,
    nodeInstanceId: tree.nodeInstanceId,
  };
  subNodeList(params).then((response) => {
    const rootTaskInstanceId = tree._rootTaskInstanceId || tree.id;
    resolve(
      (response.data || []).map((item) => ({
        ...item,
        _rootTaskInstanceId: rootTaskInstanceId,
      }))
    );
  });
}

/** 下拉树结构 */
function getDeptTree() {
  listAttTaskCat({ type: 4, validFlag: true }).then((response) => {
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

function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}

/** 搜索按钮操作 */
// ---------------- 批量停止 / 批量重跑 ----------------
// 状态码口径与后端 DppEtlTaskInstanceServiceImpl.execute 一致:
// 停止: 0 提交成功 / 1 运行中 / 2 准备暂停 / 3 暂停 / 12 延时执行 / 14 串行等待; 重跑: 3 暂停 / 5 停止 / 6 失败 / 7 成功
const STOPPABLE_STATUS = ["0", "1", "2", "3", "12", "14"];
const RERUNNABLE_STATUS = ["3", "5", "6", "7"];
const selectedRows = ref([]);
const batchRunning = ref(false);
// 作业实例是树形结构, 只有根节点(作业实例本身)可停止/重跑, 子节点跳过
const isRootRow = (row) => row.id != null && String(row.id) === String(row._rootTaskInstanceId);

const canStopRow = (row) => isRootRow(row) && STOPPABLE_STATUS.includes(String(row.status));
const canRerunRow = (row) => isRootRow(row) && RERUNNABLE_STATUS.includes(String(row.status));
const canBatchStop = computed(() => selectedRows.value.some(canStopRow));
const canBatchRerun = computed(() => selectedRows.value.some(canRerunRow));

function handleBatchStop() {
  return batchAction({
    rows: selectedRows.value,
    action: "停止",
    entityName: "作业实例",
    canRun: canStopRow,
    skipReason: "子节点或已结束",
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
    entityName: "作业实例",
    canRun: canRerunRow,
    skipReason: "子节点或未结束",
    warning: "重跑将按原实例重新执行一次，请确认不会造成数据重复写入。",
    run: (row) => execute(row.id, "REPEAT_RUNNING"),
    loading: batchRunning,
    onDone: () => tableRef.value?.getList(),
  });
}

function handleQuery() {
  tableRef.value && tableRef.value.getList();
  loadStatistics();
}

async function loadStatistics() {
  statsLoading.value = true;
  try {
    const response = await getEtlTaskInstanceStatistics({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      taskType: "4",
    });
    if (Number(response?.code) === 200) {
      const data = response.data || {};
      statsCards.value[0].value = data.runningCount || 0;
      statsCards.value[1].value = data.todayErrorCount || 0;
      statsCards.value[2].value = data.todayExecuteCount || 0;
      statsCards.value[3].value = data.todaySuccessRate || 0;
      statsTime.value =
        data.refreshTime ||
        proxy.parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
    }
  } finally {
    statsLoading.value = false;
  }
}

function handleStatsCardClick(index) {
  selectedStatsIndex.value = index;
  tableStore.params.status = statsCards.value[index]?.type || null;
  if (index === 0) {
    tableStore.params.time = [];
  } else {
    const today = proxy.parseTime(new Date(), "{y}-{m}-{d}");
    tableStore.params.time = [today, today];
  }
  handleQuery();
}

const DeptTreeRef = ref(null);

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.time = [];
  tableStore.params.catCode = "";
  tableStore.params.startTime = "";
  tableStore.params.endTime = "";
  tableStore.params.status = null;
  selectedStatsIndex.value = -1;
  handleQuery();
}

function getRootTaskInstanceId(row) {
  return row._rootTaskInstanceId || row.taskInstanceId || row.id;
}

// 实例树接口返回的是后端状态码, 需换算成 StatusTag 识别的字典值, 与开发/集成实例列表同一口径
function getStatusKey(row) {
  return syncRunStatus(row) || "idle";
}

function openJobLog(row) {
  taskLogDialogRef.value?.open(getRootTaskInstanceId(row), { mode: "job" });
}

/** 下载按钮操作 */
async function downloadLog(row) {
  proxy.download(
    "/dpp/etlTaskInstance/downloadJobLog",
    {
      taskInstanceId: getRootTaskInstanceId(row),
    },
    `${row.name}.log`
  );
}

watch(
  () => userStore.projectCode,
  (newCode) => {
    if (newCode) {
      tableStore.params.projectCode = newCode;
      tableStore.params.projectId = userStore.projectId;
      handleQuery();
      getDeptTree();
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="scss">
.clickable-status {
  cursor: pointer;
}
</style>
