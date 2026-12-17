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
                v-hasPermi="['dppOfflineDbSync:instance:actions']"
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
                v-hasPermi="['dppOfflineDbSync:instance:actions']"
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

            <!-- 执行方式: 命令类型字典标签 -->
            <template #execution="{ row }">
              <qt-dict-tag
                v-if="row.commandType != null"
                :options="dpp_etl_task_instance_command_type"
                :value="row.commandType"
              />
              <span v-else>-</span>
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

            <!-- 运行时间: 开始 - 结束 -->
            <template #runTime="{ row }">
              <div class="flex-column flex-column-gap">
                <span class="text-ellipsis">{{ row.startTime || "-" }}</span>
                <span class="text-ellipsis">{{ row.endTime || "-" }}</span>
              </div>
            </template>

            <!-- 操作列 -->
            <template #action="{ row, $index }">
              <el-button
                v-if="!hideDetail"
                link
                type="primary"
                icon="View"
                @click="handleDetail(row, $index)"
                v-hasPermi="['dppOfflineDbSync:instance:query']"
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
                v-hasPermi="['dppOfflineDbSync:instance:actions']"
                link
                type="danger"
                icon="CircleClose"
                @click="handleStop(row)"
              >
                终止运行
              </el-button>
              <el-button
                v-else-if="canStartSyncInstance(row)"
                v-hasPermi="['dppOfflineDbSync:instance:actions']"
                link
                type="primary"
                icon="VideoPlay"
                @click="handleRetry(row)"
              >
                重新执行
              </el-button>
              <!-- 隐藏详情时下载日志直接平铺在操作列, 不再收进更多弹层 -->
              <el-button
                v-if="hideDetail"
                v-hasPermi="['dppOfflineDbSync:instance:downloadLog']"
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
                popper-class="offline-instance-action-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div class="butgdlist task-action-list">
                  <el-button
                    v-hasPermi="['dppOfflineDbSync:instance:query']"
                    link
                    type="primary"
                    icon="DataLine"
                    @click="handleMetrics(row)"
                  >
                    运行指标
                  </el-button>
                  <el-button
                    v-hasPermi="['dppOfflineDbSync:instance:query']"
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
                    v-hasPermi="['dppOfflineDbSync:instance:downloadLog']"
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

    <TaskLogDialog
      ref="logDialogRef"
      :title="logDialogTitle"
      :log-api="getOfflineSyncInstanceLog"
      :download-url="LOG_DOWNLOAD_URL"
    />
  </div>
</template>

<script setup name="OfflineSyncInstanceList">
import { computed, getCurrentInstance, h, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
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
  getOfflineSyncInstanceLog,
  getOfflineSyncInstance,
  listOfflineSyncInstance,
} from "@/api/dpp/instance/offlineIntegration.js";
import { startDppEtlTask, stopDBSyncTask } from "@/api/dpp/task/index.js";
import { batchAction } from "@/utils/batchAction";
import {
  canStartSyncInstance,
  formatCount,
  syncRunStatus,
} from "@/utils/dpp/model.js";

const router = useRouter();
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type"
);

// 嵌入模式: 任务详情页直接引用本列表, 隐藏左树与搜索栏, 按 taskId 过滤当前任务实例
const props = defineProps({
  taskId: { type: [String, Number], default: "" },
  embedded: { type: Boolean, default: false },
  tip: { type: String, default: "" },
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
  listOfflineSyncInstance,
  (row) => ["starting", "running"].includes(syncRunStatus(row)),
  () => tableRef.value?.getList()
);

const metricsVisible = ref(false);
const metricsLoading = ref(false);
const metrics = ref({});
// 指标弹窗当前查看的实例行, 刷新按钮按该行重新取数
const metricsRow = ref({});
const logDialogRef = ref(null);
// 日志弹窗标题: 运行中为「运行日志」, 其他状态为「查看日志」
const logDialogTitle = ref("查看日志");

// 左树: 与离线同步任务列表同一份任务类目, 点节点按 catCode 过滤实例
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
      // 源库 -> 目标库流向: slot 内容渲染在 info 块下方, 与离线集成任务列表同一口径
      slot: "dataLink",
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 150,
      align: "left",
    },
    { label: "执行方式", slot: "execution", width: 120, align: "left" },
    {
      label: "执行状态",
      width: 180,
      align: "left",
      slot: "status",
    },
    { label: "处理数据量", width: 140, align: "left", slot: "dataVolume" },
    { label: "运行时间", width: 180, align: "left", slot: "runTime" },
    {
      label: "创建人",
      width: 130,
      align: "left",
      list: [{ prop: "createBy" }, { prop: "createPhone" }],
    },
    {
      label: "创建时间",
      prop: "createTime",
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
    path: "/dpp/instance/offlineIntegration/detail",
    query: { id: row.id, index: rowIndex(index ?? 0) },
  });
}

async function handleMetrics(row) {
  metricsRow.value = row;
  metricsVisible.value = true;
  metricsLoading.value = true;
  try {
    const res = await getOfflineSyncInstance(row.id);
    metrics.value = res?.data || {};
  } catch {
    // 请求层已显示错误。
  } finally {
    metricsLoading.value = false;
  }
}

// 弹窗底部刷新: 重新拉当前实例的指标
function refreshMetrics() {
  if (metricsRow.value.id) handleMetrics(metricsRow.value);
}

function handleLog(row) {
  logDialogTitle.value =
    syncRunStatus(row) === "running" ? "运行日志" : "查看日志";
  logDialogRef.value?.open(row.id, { data: row });
}

// 二次确认: 与实时运行实例页同一口径, 标题是操作名+确认, 正文将影响说明与问句合并为一句并用「任务名」点明对象, 按钮为确认X
const CONFIRM_OPTIONS = {
  retry: {
    title: "重新运行确认",
    confirmText: "确认运行",
    ask: (row) =>
      `重新运行将按当前任务配置新建运行实例（不覆盖 #${row.id} 历史记录），请确认同步范围及动态参数以免重复写入，确定要重新运行任务「${row.name}」吗？`,
    run: (row) => startDppEtlTask(row.taskId),
  },
  stop: {
    title: "终止运行确认",
    confirmText: "确认终止",
    ask: (row) =>
      `终止后本次同步将停止且已写入的数据不会自动回滚（不影响任务配置及后续调度），确定要终止任务「${row.name}」正在运行的实例 #${row.id} 吗？`,
    // 终止运行与任务列表操作栏同一接口: id 为实例 id, taskId 为任务 id
    run: (row) => stopDBSyncTask(row.id),
  },
};

// 重新运行与终止运行共用一套确认流程: 确认 -> 调接口 -> 刷新
async function confirmAndRun(row, options) {
  const confirmed = await new Promise((resolve) => {
    ElMessageBox.confirm(
      h("p", { style: "white-space: pre-wrap; margin: 0;" }, options.ask(row)),
      options.title,
      {
        confirmButtonText: options.confirmText,
        cancelButtonText: "取消",
        type: "warning",
        customClass: "qt-confirm-message-box",
      }
    )
      .then(() => resolve(true))
      .catch(() => resolve(false));
  });
  if (!confirmed) return;

  const res = await options.run(row);
  if (Number(res?.code) === 200) {
    proxy.$modal.msgSuccess("操作成功");
    handleQuery();
  } else {
    proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
  }
}

function handleRetry(row) {
  confirmAndRun(row, CONFIRM_OPTIONS.retry);
}

function handleStop(row) {
  confirmAndRun(row, CONFIRM_OPTIONS.stop);
}

function handleDownload(row) {
  proxy.download(
    LOG_DOWNLOAD_URL,
    { taskInstanceId: row.id },
    `${row.name}.log`
  );
}

// ---------------- 批量停止 / 批量重跑 ----------------
// 可操作条件与行内「停止」「重新执行」按钮一致; 重跑按任务启动, 同一任务只重跑一次, 且该任务有实例在运行时跳过
const selectedRows = ref([]);
const batchRunning = ref(false);
function handleSelectionChange(rows) {
  selectedRows.value = rows;
}
const canStopRow = (row) => Boolean(row.id && syncRunStatus(row) === "running");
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
    skipReason: "非运行中",
    warning: "终止后本次同步将停止，已写入的数据不会自动回滚（不影响任务配置及后续调度）。",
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
    warning: "重跑将按当前任务配置新建运行实例（不覆盖历史记录），请确认同步范围及动态参数以免重复写入。",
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
:global(.offline-instance-action-popover .task-action-list) {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  width: 100%;
}

:global(.offline-instance-action-popover .task-action-list .el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
  text-align: center;
}
</style>
