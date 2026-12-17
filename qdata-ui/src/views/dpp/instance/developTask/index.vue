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
          :showPanel="false"
          :statsTime="statsTime"
          :loading="statsLoading"
          :processType="tableStore.params.processType"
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
            <template #status="{ row }">
              <StatusTag
                :status="row.currentStatus"
                class="clickable-status"
                @click="logDetailCatList(row)"
              />
            </template>
            <template #executeTime="{ row }">
              <div class="execute-time">
                <span>{{
                  row.startTime ? proxy.parseTime(row.startTime) : "-"
                }}</span>
                <span> - </span>
                <span>{{
                  row.endTime ? proxy.parseTime(row.endTime) : "-"
                }}</span>
              </div>
            </template>
            <template #duration="{ row }">{{ row.duration || "-" }}</template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="View"
                @click="logDetailCatList(row)"
                >查看日志</el-button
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
      </el-main>
    </el-container>
    <TaskLogDialog ref="logDialogRef" />
  </div>
</template>

<script setup name="Develop">
import { computed, getCurrentInstance, reactive, ref, watch } from "vue";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import {
  getEtlTaskInstanceStatistics,
  listDppEtlTaskInstance,
} from "@/api/dpp/instance/job";
import useUserStore from "@/store/system/user";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { execute } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
import runningTaskIcon from "@/assets/modules/dpp/icons/etl/instance/running-task.svg";
import todayErrorTaskIcon from "@/assets/modules/dpp/icons/etl/instance/today-error-task.svg";
import todayExecutionIcon from "@/assets/modules/dpp/icons/etl/instance/today-execution.svg";
import todaySuccessRateIcon from "@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg";

const props = defineProps({
  fixedProcessType: { type: String, default: null },
});

const { proxy } = getCurrentInstance();
proxy.useDict("dpp_etl_task_instance_command_type");
const userStore = useUserStore();
const tableRef = ref(null);
const logDialogRef = ref(null);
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
    tip: "当前正在运行的数据开发任务数，按任务去重",
  },
  {
    name: "今日异常",
    value: 0,
    unit: "次",
    iconSrc: todayErrorTaskIcon,
    type: "failed",
    tip: "今日执行失败的数据开发实例数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconSrc: todayExecutionIcon,
    type: "",
    tip: "今日产生的数据开发实例数",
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

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      onSelectionChange: (rows) => {
        selectedRows.value = rows;
      },
      rowKey: "id",
      defaultSort: { prop: "start_time", order: "descending" },
    },
  },
  columns: [
    { type: "selection", width: 55 },
    {
      label: "编号",
      prop: "id",
      sortable: true,
      width: 150,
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
      minWidth: 120,
      dict: "dpp_etl_task_instance_command_type",
    },
    {
      label: "执行状态",
      prop: "status",
      width: 130,
      slot: "status",
    },
    {
      label: "执行时间",
      prop: "startTime",
      width: 320,
      sortable: true,
      slot: "executeTime",
    },
    {
      label: "运行时长",
      prop: "duration",
      width: 140,
      slot: "duration",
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
  events: {
    formatParams({ time, ...params }) {
      if (props.fixedProcessType) {
        params.processType = props.fixedProcessType;
      }
      if (time?.length) {
        params.startTime = `${time[0]} 00:00:00`;
        params.endTime = `${time[1]} 23:59:59`;
      }
      return params;
    },
  },
  params: {
    catCode: null,
    taskType: "3",
    processType: props.fixedProcessType,
  },
});

function handleTimeClear() {
  tableStore.params.startTime = null;
  tableStore.params.endTime = null;
}

async function loadStatistics() {
  statsLoading.value = true;
  try {
    const response = await getEtlTaskInstanceStatistics({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      taskType: "3",
      processType: tableStore.params.processType || undefined,
      catCode: tableStore.params.catCode || undefined,
    });
    if (Number(response?.code) === 200) {
      const data = response.data || {};
      statsCards.value[0].value = data.runningCount || 0;
      statsCards.value[1].value = data.todayErrorCount || 0;
      statsCards.value[2].value = data.todayExecuteCount || 0;
      statsCards.value[3].value = data.todaySuccessRate || 0;
      statsTime.value =
        data.statisticsTime ||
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
      label: "任务类型",
      prop: "processType",
      type: "select",
      component: {
        is: "select",
        placeholder: "请选择任务类型",
        options: [
          { label: "实时任务", value: "STREAM" },
          { label: "离线任务", value: "BATCH" },
        ],
      },
    },
    {
      label: "执行状态",
      prop: "status",
      type: "select",
      component: {
        is: "select",
        options: [
          { label: "等待", value: "waiting" },
          { label: "运行中", value: "running" },
          { label: "成功", value: "success" },
          { label: "失败", value: "failed" },
          { label: "停止", value: "stopped" },
        ],
      },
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
  ].filter((item) => !props.fixedProcessType || item.prop !== "processType"),
});

function logDetailCatList(row) {
  logDialogRef.value?.open(row.id);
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

const DeptTreeRef = ref(null); /** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  handleTimeClear();
  tableStore.params.catCode = null;
  tableStore.params.time = [];
  tableStore.params.processType = props.fixedProcessType;
  tableStore.params.status = null;
  selectedStatsIndex.value = -1;
  handleQuery();
}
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
  loadStatistics();
}
function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}

// 监听projectCode数据变化
watch(
  () => userStore.projectCode,
  (projectCode) => {
    if (projectCode) {
      tableStore.params.projectCode = projectCode;
      tableStore.params.projectId = userStore.projectId;
      tableStore.params.taskType = "3";
      handleQuery();
      getDeptTree();
    }
  },
  { immediate: true }
);
</script>
<style scoped lang="scss">
::v-deep {
  .selectlist .el-tag.el-tag--info {
    background: #f3f8ff !important;
    border: 0px solid #6ba7ff !important;
    color: var(--qt-primary) !important;
  }
}

.app-container {
  // margin: 13px 15px;
}

.pagecont-bottom {
  min-height: auto;
}

.el-main {
  padding: 0px 0px;
  // box-shadow: 1px 1px 3px rgba(0, 0, 0, .2);
}

.ellipsis-container {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.clickable-status {
  cursor: pointer;
}

.stats-scope {
  margin-bottom: 6px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.execute-time {
  white-space: nowrap;
}
</style>
