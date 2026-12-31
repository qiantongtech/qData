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
  <div :class="embedded ? '' : 'app-container'" ref="app-container">
    <el-container>
      <QtTree
        v-if="!embedded"
        :api="catApi"
        :extraParams="catTreeExtraParams"
        :leftWidth="leftWidth"
        placeholder="请输入任务类目名称"
        ref="DeptTreeRef"
        title="任务类目"
        wrapHeightClass=".main-content"
        @node-click="handleNodeClick"
      />
      <el-main class="main-content">
        <qt-wrap
          :columns="tableStore.columns"
          :tableRef="tableRef"
          :config="wrapConfig"
        >
          <!-- 搜索栏插槽: 嵌入到任务详情页时不展示 -->
          <template #search v-if="!embedded">
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              :tableRef="tableRef"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>

          <!-- 表格左上角提示: 由外部(任务详情页)传入 tip 时展示 -->
          <template #actions-data v-if="tip || !embedded">
            <QtGuideTipPanel v-if="tip" type="plain" :title="tip" />
            <template v-if="!embedded">
              <el-button
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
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
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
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
          </template>

          <!-- 表格组件 -->
          <qt-table v-bind="tableStore" ref="tableRef">
            <!-- 编号: 跨页累积的行号 -->
            <template #rowIndex="{ $index }">{{ rowIndex($index) }}</template>

            <!-- 任务实例名称下方: 源库 -> 目标库流向, 与离线集成任务列表同一组件口径 -->
            <template #dataLink="{ row }">
              <DatasourceLink
                :source-type="row.sourceType || ''"
                :source-label="row.sourceLabel || '-'"
                :target-type="row.sinkType || ''"
                :target-label="row.sinkLabel || '-'"
              />
            </template>

            <!-- 执行状态: 与任务列表「最近执行信息」同一口径, 标签右侧展示运行时长, 运行中追加第二行速率 -->
            <template #status="{ row }">
              <LastRunInfo
                :row="row"
                :status="row.currentStatus"
                :duration-text="row.duration"
                :running="syncRunStatus(row) === 'running'"
                clickable
                @click="handleLog(row)"
              />
            </template>

            <!-- 处理数据量: 读取与写入两行 -->
            <template #dataVolume="{ row }">
              <div class="flex-column flex-column-gap">
                <span class="text-ellipsis"
                  >读取：{{ formatCount(row.receivedCount) }}</span
                >
                <span class="text-ellipsis"
                  >写入：{{ formatCount(row.writeCount) }}</span
                >
              </div>
            </template>

            <!-- 实时速率: 仅运行中实例展示, 其余状态没有实时速率, 统一展示 - -->
            <template #realtimeRate="{ row }">
              <span class="text-ellipsis" :title="realtimeRateText(row)">
                {{ realtimeRateText(row) }}
              </span>
            </template>

            <!-- 操作列 -->
            <template #action="{ row, $index }">
              <el-button
                v-if="!hideDetail"
                link
                type="primary"
                icon="View"
                @click="handleDetail(row, $index)"
                v-hasPermi="['dppSynchronizeTask:instance:query']"
              >
                详情
              </el-button>
              <el-button
                v-if="syncRunStatus(row) === 'starting'"
                link
                type="primary"
                loading
                disabled
              >
                启动中…
              </el-button>
              <el-button
                v-else-if="row.id && syncRunStatus(row) === 'running'"
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
                :disabled="!row.taskId"
                link
                type="warning"
                icon="VideoPause"
                @click="handleRunControl(row, 'pause')"
              >
                暂停任务
              </el-button>
              <el-button
                v-else-if="row.id && syncRunStatus(row) === 'pause'"
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
                :disabled="!row.taskId"
                link
                type="primary"
                icon="RefreshRight"
                @click="handleRunControl(row, 'resume')"
              >
                恢复任务
              </el-button>
              <el-button
                v-else-if="row.taskId && canStartSyncInstance(row)"
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
                link
                type="primary"
                icon="VideoPlay"
                @click="handleRunControl(row, 'start')"
              >
                重新执行
              </el-button>
              <!-- 隐藏详情时下载日志直接平铺在操作列, 不再收进更多弹层 -->
              <el-button
                v-if="hideDetail"
                v-hasPermi="['dppSynchronizeTask:instance:downloadLog']"
                link
                type="warning"
                icon="Download"
                @click="handleDownload(row)"
                @mousedown="(e) => e.preventDefault()"
              >
                下载日志
              </el-button>
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="realtime-instance-action-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div class="butgdlist task-action-list">
                  <el-button
                    v-hasPermi="['dppSynchronizeTask:instance:query']"
                    link
                    type="primary"
                    icon="DataLine"
                    @click="handleMetrics(row)"
                  >
                    运行指标
                  </el-button>
                  <el-button
                    v-if="row.id && isStoppableStatus(syncRunStatus(row))"
                    v-hasPermi="['dppSynchronizeTask:instance:actions']"
                    link
                    type="danger"
                    icon="CircleClose"
                    @click="handleRunControl(row, 'forceStop')"
                  >
                    强制停止
                  </el-button>
                  <el-button
                    v-hasPermi="['dppSynchronizeTask:instance:query']"
                    link
                    type="primary"
                    icon="Document"
                    @click="handleLog(row)"
                  >
                    {{
                      syncRunStatus(row) === "running" ? "运行日志" : "查看日志"
                    }}
                  </el-button>
                  <el-button
                    v-if="!hideDetail"
                    v-hasPermi="['dppSynchronizeTask:instance:downloadLog']"
                    link
                    type="warning"
                    icon="Download"
                    @click="handleDownload(row)"
                    @mousedown="(e) => e.preventDefault()"
                  >
                    下载日志
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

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
        ref="metricsRef"
        :instance-id="metricsRow.id"
        :status="metricsRow.status"
        :process-type="metricsRow.processType"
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

    <TaskLogDialog
      ref="logDialogRef"
      :title="logDialogTitle"
      :header-items="REALTIME_LOG_HEADER_ITEMS"
      :log-api="getSynchronizeInstanceLog"
      :download-url="LOG_DOWNLOAD_URL"
    />
  </div>
</template>

<script setup name="RealtimeSyncInstanceList">
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useI18n } from "vue-i18n";
import { ElMessageBox } from "element-plus";
import useUserStore from "@/store/system/user";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import DatasourceLink from "@/components/QtDatasource/DatasourceLink.vue";
import LastRunInfo from "@/views/dpp/task/components/lastRunInfo.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import RunMetrics from "./components/runMetrics.vue";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat.js";
import {
  LOG_DOWNLOAD_URL,
  getSynchronizeInstanceLog,
  listSynchronizeInstance,
} from "@/api/dpp/instance/synchronize.js";
import {
  pauseRealtimeSyncTask,
  resumeRealtimeSyncTask,
} from "@/api/dpp/task/realtimeIntegration.js";
import { startDppEtlTask, stopDBSyncTask } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
import { REALTIME_LOG_HEADER_ITEMS, formatRate } from "./model.js";
import {
  canStartSyncInstance,
  formatCount,
  isStoppableStatus,
  syncRunStatus,
} from "@/utils/dpp/model.js";

// 实时速率只对运行中实例有意义, 已终止/已暂停/失败等状态展示 -
function realtimeRateText(row) {
  if (syncRunStatus(row) !== "running") return "-";
  return formatRate(
    Number(row.writeQps) ? row.writeQps : row.receivedQps ?? row.writeQps,
    "条/秒"
  );
}

const { t } = useI18n();
const router = useRouter();
const userStore = useUserStore();
const { proxy } = getCurrentInstance();

// 嵌入模式: 任务详情页直接引用本列表, 隐藏左树与搜索栏, 按 taskId 过滤当前任务实例
const props = defineProps({
  taskId: { type: [String, Number], default: "" },
  embedded: { type: Boolean, default: false },
  tip: { type: String, default: "" },
  status: { type: String, default: "" },
  // 隐藏操作列「详情」按钮: 任务详情页嵌入时使用
  hideDetail: { type: Boolean, default: false },
});

const wrapConfig = computed(() =>
  props.embedded
    ? { fullContent: false, actions: { table: { search: false } } }
    : {}
);

const tableRef = ref(null);
// 镜像 QtTable 内部分页状态, 编号列按 (页码-1)*每页条数+行内序号 跨页累积
const pagination = reactive({ pageNum: 1, pageSize: 10 });
const rowIndex = ($index) =>
  (pagination.pageNum - 1) * pagination.pageSize + $index + 1;

// 与任务列表页口径一致: 存在启动中/运行中的实例时每 3 秒刷新当前页
// 整库实时实例: 固定 taskType=5、processType=1, 走专用实例接口 /dpp/allDbSyncTaskInstance/list
const listPolling = useSyncListPolling(
  listSynchronizeInstance,
  (row) => ["starting", "running"].includes(syncRunStatus(row)),
  () => tableRef.value?.getList()
);

const metricsVisible = ref(false);
const metricsRow = ref({});
const metricsRef = ref(null);
const metricsRefreshing = ref(false);
const logDialogRef = ref(null);
// 日志弹窗标题: 运行中为「运行日志」, 其他状态为「查看日志」
const logDialogTitle = ref("查看日志");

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

// 左树: 与实时同步任务列表同一份任务类目, 点节点按 catCode 过滤实例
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

// 表格配置
const tableStore = reactive({
  config: {
    initResquest: true,
    notPagination: false,
    // 排序参数由表格内部维护, 页面 params 不要再写 orderByColumn/isAsc, 否则会覆盖点击后的排序值
    sort: true,
    table: {
      rowKey: "id",
      onSelectionChange: handleSelectionChange,
      stripe: true,
    },
  },
  params: {
    taskType: "5",
    processType: "1",
    name: "",
    status: props.status || "",
    catCode: "",
    time: [],
    startTime: null,
    endTime: null,
    taskId: props.taskId || undefined,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
  },
  func: listPolling.loadList,
  events: {
    // 分页参数由 QtTable 内部维护, 这里镜像一份供编号列跨页累积使用
    onPageCurrentChange(params) {
      pagination.pageNum = params.pageNum;
    },
    onPageSizeChange(params) {
      pagination.pageNum = params.pageNum;
      pagination.pageSize = params.pageSize;
    },
    // 每次加载完按最新数据决定是否需要轮询: 有运行中的行才开 3 秒定时器
    onDataLoaded: listPolling.onDataLoaded,
    // 执行时间区间按后端口径拆成 startTime / endTime 两个边界
    formatParams(params) {
      const { time, ...other } = { ...params };
      other.isAsc =
        { ascending: "asc", descending: "desc" }[other.isAsc] || other.isAsc;
      if (!time || !time.length) return other;
      other.startTime = `${time[0]} 00:00:00`;
      other.endTime = `${time[1]} 23:59:59`;
      return other;
    },
  },
  columns: [
    { type: "selection", width: 55 },
    // 编号按行号展示, 不暴露实例 id; type:index 会被 Element Plus 强制禁用排序且分页不累积,
    // 故用插槽列自行计算跨页行号, 排序交给后端按 id 处理
    {
      label: "编号",
      width: 80,
      slot: "rowIndex",
      sortable: "custom",
      sortableKey: "id",
    },
    {
      label: "任务实例名称",
      prop: "name",
      minWidth: 300,
      align: "left",
      info: {
        title: "name",
        // 嵌入场景(hide-detail): 名称不可点击跳详情, 展示为普通文本
        click: props.hideDetail
          ? undefined
          : (row, index) => handleDetail(row, index),
      },
      // 源库 -> 目标库流向: slot 内容渲染在 info 块下方, 与离线集成任务列表同一组件口径
      slot: "dataLink",
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 150,
      align: "left",
    },
    {
      label: "执行状态",
      width: 180,
      align: "left",
      slot: "status",
    },
    { label: "处理数据量", width: 140, align: "left", slot: "dataVolume" },
    {
      label: "实时速率",
      width: 120,
      align: "left",
      slot: "realtimeRate",
    },
    {
      label: "创建人",
      width: 130,
      align: "left",
      list: [{ prop: "createBy" }, { prop: "createPhone" }],
    },
    {
      label: "启动时间",
      prop: "startTime",
      date: true,
      width: 160,
      align: "left",
      sortable: true,
    },
    {
      label: "操作",
      slot: "action",
      width: 280,
      align: "center",
      fixed: "right",
    },
  ],
});

// 搜索栏配置
const searchStore = reactive({
  items: [
    {
      label: "任务名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入任务名称" },
    },
    {
      label: "执行状态",
      prop: "status",
      component: {
        is: "select",
        options: proxy.useDict("dpp_task_current_status")
          .dpp_task_current_status,
        placeholder: "请选择执行状态",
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
  ],
});

function handleQuery() {
  tableRef.value?.getList();
}

// 嵌入模式下 taskId 变化时按当前任务重新拉取实例
watch(
  () => props.taskId,
  (taskId) => {
    if (!props.embedded) return;
    tableStore.params.taskId = taskId || undefined;
    handleQuery();
  }
);

// 嵌入模式下按外部状态页签过滤实例, 空值表示全部
watch(
  () => props.status,
  (status) => {
    if (!props.embedded) return;
    tableStore.params.status = status || "";
    handleQuery();
  }
);

function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = "";
  tableStore.params.time = [];
  tableStore.params.startTime = null;
  tableStore.params.endTime = null;
  handleQuery();
}

// 详情: 带实例 id 与列表行号, 详情页头部展示行号而非原始 id
function handleDetail(row, index) {
  router.push({
    path: "/dpp/instance/realtimeSyncTask/detail",
    query: { id: row.id, index: rowIndex(index ?? 0) },
  });
}

function handleMetrics(row) {
  metricsRow.value = {
    id: row.id,
    status: String(row.currentStatus || ""),
    processType: "1",
  };
  metricsVisible.value = true;
}

function handleLog(row) {
  logDialogTitle.value =
    syncRunStatus(row) === "running" ? "运行日志" : "查看日志";
  logDialogRef.value?.open(row.id, {
    data: { ...row, runDuration: row.duration },
  });
}

// 下载日志: 与日志弹窗内的下载同一地址口径
function handleDownload(row) {
  proxy.download(
    LOG_DOWNLOAD_URL,
    { taskInstanceId: row.id },
    `${row.name || "instance"}.log`
  );
}

// 二次确认: 标题为操作名+确认, 正文将影响说明与问句合并为一句, 取消按钮为取消, 确认按钮按原型口径
const RUN_CONTROL_CONFIRMS = {
  start: {
    title: "启动任务确认",
    confirmText: "确认启动",
    ask: (name) => t("dpp.realtimeWrite.retry", { name }),
    run: (row) => startDppEtlTask(row.taskId),
  },
  pause: {
    title: "暂停任务确认",
    confirmText: "确认暂停",
    ask: (name) =>
      `暂停后系统将保存当前同步进度且不再实时同步新数据，确定要暂停任务「${name}」吗？`,
    run: (row) => pauseRealtimeSyncTask(row.id),
  },
  resume: {
    title: "恢复任务确认",
    confirmText: "确认恢复",
    ask: (name) =>
      `恢复后系统将从上次保存的同步进度继续同步新增数据，确定要恢复任务「${name}」吗？`,
    run: (row) => resumeRealtimeSyncTask(row.id),
  },
  forceStop: {
    title: "强制停止确认",
    confirmText: "强制停止",
    ask: (name) =>
      `强制停止将立即终止运行且不保存当前同步进度，可能导致部分数据丢失，确定要强制停止任务「${name}」吗？`,
    run: (row) => stopDBSyncTask(row.id),
  },
};

// 启动/暂停/恢复按任务操作, 实例行必须带 taskId
function requireTaskId(row) {
  if (row.taskId) return true;
  proxy.$modal.msgWarning("当前实例缺少任务编号，请刷新后重试");
  return false;
}

// 运行控制共用流程: 确认 -> 调接口 -> 刷新
function handleRunControl(row, key) {
  const options = RUN_CONTROL_CONFIRMS[key];
  if (key !== "forceStop" && !requireTaskId(row)) return;
  const message = options.ask(row.name);
  ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, message),
    options.title,
    {
      confirmButtonText: options.confirmText,
      cancelButtonText: "取消",
      type: "warning",
      customClass: "qt-confirm-message-box",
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

// ---------------- 批量停止 / 批量重跑 ----------------
// 可操作条件与行内「停止」「重新执行」按钮一致; 重跑按任务启动, 同一任务只重跑一次, 且该任务有实例在运行时跳过
const selectedRows = ref([]);
const batchRunning = ref(false);
function handleSelectionChange(rows) {
  selectedRows.value = rows;
}
const canStopRow = (row) => Boolean(row.id && isStoppableStatus(syncRunStatus(row)));
const busyTaskIds = computed(
  () =>
    new Set(
      selectedRows.value
        .filter((row) => ["starting", "running", "pause"].includes(syncRunStatus(row)))
        .map((row) => String(row.taskId))
    )
);
const canRerunRow = (row) =>
  Boolean(row.taskId) && canStartSyncInstance(row) &&
  !busyTaskIds.value.has(String(row.taskId));
const canBatchStop = computed(() => selectedRows.value.some(canStopRow));
const canBatchRerun = computed(() => selectedRows.value.some(canRerunRow));

function handleBatchStop() {
  return batchAction({
    rows: selectedRows.value,
    action: "停止",
    canRun: canStopRow,
    skipReason: "非运行中或已暂停",
    warning: "强制停止将立即终止运行且不保存当前同步进度，可能导致部分数据丢失。",
    run: (row) => stopDBSyncTask(row.id),
    loading: batchRunning,
    onDone: () => handleQuery(),
  });
}

function handleBatchRerun() {
  return batchAction({
    rows: selectedRows.value,
    action: "重跑",
    canRun: canRerunRow,
    skipReason: "运行中、启动中或不支持重跑",
    dedupeBy: (row) => row.taskId,
    dedupeTip: "属于同一任务的",
    warning: t("dpp.realtimeWrite.batchRetry"),
    run: (row) => startDppEtlTask(row.taskId),
    loading: batchRunning,
    onDone: () => handleQuery(),
  });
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
:global(.realtime-instance-action-popover .task-action-list) {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  width: 100%;
}

:global(.realtime-instance-action-popover .task-action-list .el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
  text-align: center;
}
</style>
