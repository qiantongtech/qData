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
        ref="DeptTreeRef"
        :api="catApi"
        :extraParams="catTreeExtraParams"
        :leftWidth="leftWidth"
        placeholder="请输入任务类目名称"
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
          <!-- 搜索区: 只放搜索条; 同步方式页签走 #tabs, 与表格同属内容区 -->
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

            <!-- 执行状态: 与任务列表「最近执行信息」同一口径, 标签右侧展示运行时长, 运行中追加第二行速率, 点击打开该实例的查看日志弹窗 -->
            <template #status="{ row }">
              <LastRunInfo
                :row="row"
                :status="row.currentStatus"
                :duration-text="durationOf(row) !== '-' ? durationOf(row) : ''"
                :running="syncRunStatus(row) === 'running'"
                clickable
                @click="handleLog(row)"
              />
            </template>

            <!-- 执行方式: 仅离线页签, 由调度或补数触发 -->
            <template #execution="{ row }">
              <qt-dict-tag
                v-if="row.commandType != null"
                :options="dpp_etl_task_instance_command_type"
                :value="row.commandType"
              />
              <span v-else>-</span>
            </template>

            <!-- 读取速率: 仅实时页签, 与运行指标里的读取行速率同源; 非运行中实例没有实时速率, 展示 - -->
            <template #readRate="{ row }">
              <span class="text-ellipsis" :title="readRateText(row)">
                {{ readRateText(row) }}
              </span>
            </template>

            <!-- 处理数据量: 读取与写入两行 -->
            <template #dataVolume="{ row }">
              <div class="flex-column flex-column-gap">
                <span class="text-ellipsis"
                  >读
                  {{ withUnit(row.receivedCount ?? row.readCount, "行") }}</span
                >
                <span class="text-ellipsis"
                  >写 {{ withUnit(row.writeCount, "行") }}</span
                >
              </div>
            </template>

            <!-- 来源 / 目标表数: 点进去打开运行指标 -->
            <template #tableCount="{ row }">
              <div
                v-if="hasTableMetric(row)"
                type="primary"
                :underline="false"
                @click="handleMetrics(row)"
              >
                {{ tableCountText(row) }}
              </div>
              <span v-else>{{ tableCountText(row) }}</span>
            </template>

            <!-- 操作列: 离线与实时的快捷动作不同, 互斥动作只渲染当前可用的那个 -->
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
              <!-- 运行中/已暂停: 终止运行, 与实时同步列表的强制停止同一口径 -->
              <el-button
                v-else-if="row.id && isStoppableStatus(syncRunStatus(row))"
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
                link
                type="danger"
                icon="CircleClose"
                @click="handleRunControl(row, 'forceStop')"
              >
                终止运行
              </el-button>
              <el-button
                v-else-if="
                  row.taskId &&
                  canStartSyncInstance(row) &&
                  (isOffline(rowProcessType(row)) ||
                    syncRunStatus(row) !== 'stopped')
                "
                v-hasPermi="['dppSynchronizeTask:instance:actions']"
                link
                type="primary"
                icon="VideoPlay"
                @click="handleRunControl(row, 'retry')"
              >
                重新执行
              </el-button>

              <!-- 隐藏详情时，离线和实时实例都在操作列直接展示下载日志 -->
              <el-button
                v-if="hideDetail"
                v-hasPermi="['dppSynchronizeTask:instance:downloadLog']"
                link
                type="warning"
                icon="Download"
                @click="handleDownloadLog(row)"
              >
                下载日志
              </el-button>

              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="synchronize-instance-action-popover"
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
                    v-if="!hideDetail && isOffline(rowProcessType(row))"
                    v-hasPermi="['dppSynchronizeTask:instance:downloadLog']"
                    link
                    type="warning"
                    icon="Download"
                    @click="handleDownloadLog(row)"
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

    <TaskLogDialog ref="logDialogRef" :title="logDialogTitle" />
  </div>
</template>

<script setup name="SynchronizeInstanceList">
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useI18n } from "vue-i18n";
import { ElMessageBox } from "element-plus";
import { canStartSyncInstance, syncRunStatus } from "@/utils/dpp/model.js";
import useUserStore from "@/store/system/user";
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
  listSynchronizeInstance,
} from "@/api/dpp/instance/synchronize.js";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { startDppEtlTask, stopDBSyncTask } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
import {
  CONFIRM_TEXT,
  SYNC_MODE_TABS,
  formatDuration,
  formatRowRate,
  isOffline,
  isStoppableStatus,
  tableCounts,
  withUnit,
} from "@/utils/dpp/instance/model.js";

// 实时速率只对运行中实例有意义, 已终止/已暂停/失败等状态展示 -
function readRateText(row) {
  return syncRunStatus(row) === "running"
    ? formatRowRate(row.syncRateRecords)
    : "-";
}

const { t } = useI18n();
const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type, dpp_task_current_status } =
  proxy.useDict(
    "dpp_etl_task_instance_command_type",
    "dpp_task_current_status"
  );

// 嵌入模式: 任务详情页直接引用本列表, 隐藏左树/搜索/同步方式页签, 按 taskId + processType 过滤
const props = defineProps({
  taskId: { type: [String, Number], default: "" },
  embedded: { type: Boolean, default: false },
  tip: { type: String, default: "" },
  processType: { type: [String, Number], default: "" },
  status: { type: String, default: "" },
  // 隐藏操作列「详情」按钮: 任务详情页嵌入时使用, 同时把「下载日志」从更多弹层移出直接展示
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
const listPolling = useSyncListPolling(
  listSynchronizeInstance,
  (row) => ["starting", "running"].includes(syncRunStatus(row)),
  () => tableRef.value?.getList()
);

const metricsVisible = ref(false);
// 指标由 RunMetrics 组件按实例自取, 这里只传实例 id / 状态 / 同步方式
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

// 左树: 与整库同步任务列表同一份任务类目, 点节点按 catCode 过滤实例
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

// 两个页签各自持有一份列对象: 显隐列勾选会给列写 hide, 不能跨页签共用同一个对象
function commonColumns() {
  return [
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
      width: 120,
      align: "left",
    },
    {
      label: "执行状态",
      width: 180,
      minWidth: 180,
      align: "left",
      slot: "status",
    },
  ];
}

const OFFLINE_COLUMNS = [
  {
    label: "执行方式",
    width: 120,
    minWidth: 120,
    align: "left",
    slot: "execution",
  },
];

const REALTIME_COLUMNS = [
  {
    label: "读取速率",
    width: 140,
    minWidth: 140,
    align: "left",
    slot: "readRate",
    showHeaderTooltip: true,
  },
];

// 页签之后的公共列
function tailColumns() {
  return [
    {
      label: "处理数据量",
      width: 180,
      minWidth: 180,
      align: "left",
      slot: "dataVolume",
    },
    {
      label: "来源 / 目标表数",
      width: 140,
      minWidth: 140,
      align: "left",
      slot: "tableCount",
    },
    {
      label: "运行时间",
      width: 240,
      minWidth: 240,
      align: "left",
      list: [{ prop: "startTime" }, { prop: "endTime" }],
    },
    {
      label: "操作",
      slot: "action",
      width: 280,
      minWidth: 280,
      align: "center",
      fixed: "right",
    },
  ];
}

// 按同步方式组装列: 离线/实时各带一列专属列
function columnsOf(processType) {
  return [
    { type: "selection", width: 55 },
    ...commonColumns(),
    ...(isOffline(processType) ? OFFLINE_COLUMNS : REALTIME_COLUMNS),
    ...tailColumns(),
  ];
}

// 嵌入时取 prop 的 processType, 独立页取页签默认值
const initialProcessType =
  props.embedded && props.processType
    ? String(props.processType)
    : SYNC_MODE_TABS[0].value;

const tableStore = reactive({
  config: {
    initResquest: true,
    notPagination: false,
    table: { rowKey: "id", stripe: true, onSelectionChange: handleSelectionChange },
  },
  params: {
    processType: initialProcessType,
    name: route.query.name || "",
    // 任务列表点「运行实例」带过来 taskId, 只看该任务的实例; 嵌入详情页用 prop
    taskId: props.embedded ? props.taskId : route.query.taskId || "",
    status: props.status || "",
    catCode: "",
    time: [],
    startTime: null,
    endTime: null,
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
    // 每次加载完按最新数据决定是否需要轮询
    onDataLoaded: listPolling.onDataLoaded,
    // 执行时间区间按后端口径拆成 startTime / endTime 两个边界
    formatParams(params) {
      const { time, ...other } = { ...params };
      if (isOffline(other.processType)) {
        other.isAsc =
          { ascending: "asc", descending: "desc" }[other.isAsc] || other.isAsc;
      }
      if (!time || !time.length) return other;
      other.startTime = `${time[0]} 00:00:00`;
      other.endTime = `${time[1]} 23:59:59`;
      return other;
    },
  },
  columns: columnsOf(initialProcessType),
});

const activeSyncMode = computed({
  get: () => tableStore.params.processType,
  set: (value) => {
    tableStore.params.processType = value;
    // 离线与实时的状态取值不通用, 切页签要清掉上一页签选中的状态
    tableStore.params.status = "";
    tableStore.columns = columnsOf(value);
    handleQuery();
  },
});

// 搜索栏配置: 状态选项跟随页签, 否则实时页签能选到「运行成功」
const searchStore = computed(() => ({
  items: [
    {
      label: "任务名称",
      prop: "name",
      component: {
        is: "input",
        placeholder: "输入任务名称或实例 ID",
      },
    },
    {
      label: "执行状态",
      prop: "status",
      component: {
        is: "select",
        options: dpp_task_current_status,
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
}));

function handleQuery() {
  tableRef.value?.getList();
}

// 嵌入模式下 taskId / processType 变化时按当前任务重新拉取实例并切换列
watch(
  () => [props.taskId, props.processType],
  ([taskId, processType]) => {
    if (!props.embedded) return;
    tableStore.params.taskId = taskId || "";
    if (processType) {
      tableStore.params.processType = String(processType);
      tableStore.columns = columnsOf(processType);
    }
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

// 重置只清搜索条字段: 同步方式属于页签, 不参与重置
function resetQuery() {
  DeptTreeRef.value?.resetTree?.();
  tableStore.params.name = "";
  tableStore.params.taskId = "";
  tableStore.params.status = "";
  tableStore.params.catCode = "";
  tableStore.params.time = [];
  tableStore.params.startTime = null;
  tableStore.params.endTime = null;
  handleQuery();
}

function rowProcessType(row) {
  return String(row.processType || activeSyncMode.value);
}

// 详情: 带实例 id 与列表行号, 详情页头部展示行号而非原始 id
function handleDetail(row, index) {
  router.push({
    path: "/dpp/instance/synchronize/detail",
    query: {
      id: row.id,
      index: rowIndex(index ?? 0),
      processType: rowProcessType(row),
    },
  });
}

// 刚启动的实例还没有任何分表指标, 表数列不给可点入口
function hasTableMetric(row) {
  const { source, target } = tableCounts(row);
  return !!(source || target);
}

function tableCountText(row) {
  if (isOffline(rowProcessType(row))) {
    const { sourceTableTotal, targetTableTotal } = row;
    if (sourceTableTotal == null && targetTableTotal == null) return "-";
    const source = sourceTableTotal == null ? "-" : `${sourceTableTotal}张`;
    const target = targetTableTotal == null ? "-" : `${targetTableTotal}张`;
    return `${source}/${target}`;
  }
  const { source, target } = tableCounts(row);
  return source || target ? `${source}张/${target}张` : "-";
}

// 运行指标: 组件自己按实例取数并按同步方式选接口, 这里只定位实例
function handleMetrics(row) {
  metricsRow.value = {
    id: row.id,
    status: String(row.currentStatus || ""),
    processType: rowProcessType(row),
  };
  metricsVisible.value = true;
}

// 执行状态标签右侧的运行时长: 优先用接口算好的 duration, 缺失时按秒数格式化
function durationOf(row) {
  return row.duration || formatDuration(row.durationSeconds);
}

function handleLog(row) {
  logDialogTitle.value =
    syncRunStatus(row) === "running" ? "运行日志" : "查看日志";
  // 头部状态与列表状态列同一口径, 换算成 StatusTag 状态键
  const currentStatus = row.currentStatus;
  logDialogRef.value?.open(row.id, {
    data: {
      ...row,
      currentStatus,
      runDuration: row.duration || formatDuration(row.durationSeconds),
    },
  });
}

function handleDownloadLog(row) {
  proxy.download(
    LOG_DOWNLOAD_URL,
    { taskInstanceId: row.id },
    `${row.name || "instance"}.log`
  );
}

// 一个 key 对应一组确认文案 + 一个后端动作
const RUN_ACTIONS = {
  retry: (row) => startDppEtlTask(row.taskId),
  forceStop: (row) => stopDBSyncTask(row.id),
};

// 运行控制共用流程: 确认 -> 调接口 -> 刷新
function handleRunControl(row, key) {
  const conf = CONFIRM_TEXT[key];
  const message = key === "retry" && !isOffline(rowProcessType(row))
    ? t("dpp.realtimeWrite.retry", { name: row.name })
    : conf.ask(row);
  ElMessageBox.confirm(
    h("p", { class: "synchronize-instance-confirm" }, message),
    conf.title,
    {
      confirmButtonText: conf.confirmText,
      cancelButtonText: "取消",
      type: "warning",
      customClass: "qt-confirm-message-box",
    }
  )
    .then(() => RUN_ACTIONS[key](row))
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
  Boolean(row.taskId) &&
  canStartSyncInstance(row) &&
  (isOffline(rowProcessType(row)) || syncRunStatus(row) !== "stopped") &&
  !busyTaskIds.value.has(String(row.taskId));
const canBatchStop = computed(() => selectedRows.value.some(canStopRow));
const canBatchRerun = computed(() => selectedRows.value.some(canRerunRow));

function handleBatchStop() {
  return batchAction({
    rows: selectedRows.value,
    action: "停止",
    canRun: canStopRow,
    skipReason: "非运行中或已暂停",
    warning: "强制停止将立即终止运行，已写入的数据不会自动回滚，实时同步不保存当前同步进度。",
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
    warning: "重跑将按当前任务配置新建运行实例（不覆盖历史记录），请确认同步范围以免重复写入。",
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

<style lang="scss" scoped>
:global(.synchronize-instance-confirm) {
  margin: 0;
  white-space: pre-wrap;
}

:global(.synchronize-instance-action-popover .task-action-list) {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  width: 100%;
}

:global(.synchronize-instance-action-popover .task-action-list .el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
  text-align: center;
}
</style>
