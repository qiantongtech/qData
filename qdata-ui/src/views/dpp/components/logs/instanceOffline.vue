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

<!-- 集成任务运行实例弹窗: 结构与 instance.vue 一致, 列表与操作栏按原型调整, 实时任务按 taskType 切换操作项 -->
<template>
  <el-dialog
    v-model="visibleDialog"
    draggable
    class="medium-dialog"
    :title="title"
    destroy-on-close
  >
    <QtGuideTipPanel type="primary">
      <template #title-append>
        <span v-if="activeTab === 'all'">
          当前共有 运行中
          <span class="clickable" @click="openLatestRunningTaskLog">{{
            runningCount
          }}</span>
          个， 成功
          <span class="success">{{ successCount }}</span> 个， 失败
          <span class="failed">{{ failedCount }}</span> 个实例
        </span>
        <span v-else-if="activeTab === 'running'">
          当前共有
          <span class="clickable" @click="openLatestRunningTaskLog">{{
            totalCount
          }}</span>
          个实例运行中
        </span>
        <span v-else-if="activeTab === 'success'">
          当前共有
          <span class="success">{{ totalCount }}</span>
          个实例成功
        </span>
        <span v-else-if="activeTab === 'failed'">
          当前共有
          <span class="failed">{{ totalCount }}</span>
          个实例失败
        </span>
      </template>
      <template #append>
        <div class="refresh-info">
          <span class="refresh-time">最后刷新时间：{{ lastRefreshTime }}</span>
          <el-button
            :icon="Refresh"
            link
            type="primary"
            :loading="isLoading"
            @click="handleRefresh"
          ></el-button>
        </div>
      </template>
    </QtGuideTipPanel>
    <div class="tabs-header">
      <el-tabs
        v-model="activeTab"
        @tab-change="handleTabChange"
        class="instance-tabs"
      >
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="运行中" name="running" />
        <el-tab-pane label="成功" name="success" />
        <el-tab-pane label="失败" name="failed" />
      </el-tabs>
    </div>
    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="wrapConfig"
    >
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #taskInstanceName="scope">
          {{ scope.row.name || "-" }}3333
        </template>
        <template #commandType="scope">
          <qt-dict-tag
            :options="dpp_etl_task_instance_command_type"
            :value="scope.row.commandType.trim()"
          />
        </template>
        <template #status="scope">
          <div @click="logDetailCatList(scope.row)">
            <StatusTag :status="(scope.row.currentStatus || '').trim()" />
          </div>
        </template>
        <template #runTime="{ row }">
          <div class="two-line-cell">
            <span class="text-ellipsis">
              开始
              {{ parseTime(row.startTime, "{y}-{m}-{d} {h}:{i}:{s}") || "-" }}
            </span>
            <span class="text-ellipsis">
              结束
              {{ parseTime(row.endTime, "{y}-{m}-{d} {h}:{i}:{s}") || "-" }}
            </span>
          </div>
        </template>
        <template #syncRows="{ row }">
          <div class="two-line-cell">
            <span class="text-ellipsis"
              >写入 {{ formatCount(row.writeCount) }}</span
            >
            <span class="text-ellipsis"
              >读取 {{ formatCount(row.receivedCount) }}</span
            >
          </div>
        </template>
        <template #handle="{ row, $index }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="logDetailCatList(row)"
            >{{ isRunning(row) ? "运行日志" : "查看日志" }}</el-button
          >
          <el-button
            link
            type="primary"
            icon="DataLine"
            @click="handleRunMetrics(row)"
            >运行指标</el-button
          >
          <el-popover
            placement="bottom"
            :width="150"
            trigger="click"
            popper-class="table-action-popover"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div class="butgdlist task-action-list">
              <el-button
                v-hasPermi="['dpp:dbSyncInstance:query']"
                link
                type="primary"
                icon="View"
                @click="openDetail(row, $index)"
              >
                实例详情
              </el-button>
              <el-button
                v-if="syncRunStatus(row) === 'starting'"
                link
                loading
                disabled
                >启动中…</el-button
              >
              <template v-if="!isRealtime">
                <el-button
                  link
                  type="primary"
                  icon="RefreshRight"
                  v-if="canStartSyncInstance(row)"
                  v-hasPermi="['dpp:dbSyncInstance:retry']"
                  @click="handleRetry(row)"
                >
                  重新执行
                </el-button>
                <el-button
                  v-if="row.id && syncRunStatus(row) === 'running'"
                  :disabled="!row.taskId"
                  link
                  type="warning"
                  icon="VideoPause"
                  @click="confirmAndRun(row, CONFIRM_OPTIONS.pause)"
                >
                  暂停任务
                </el-button>
              </template>
              <template v-else>
                <el-button
                  v-if="row.id && isRunning(row)"
                  :disabled="!row.taskId"
                  link
                  type="warning"
                  icon="VideoPause"
                  @click="confirmAndRun(row, CONFIRM_OPTIONS.pause)"
                >
                  暂停任务
                </el-button>
                <el-button
                  v-else-if="row.id && syncRunStatus(row) === 'pause'"
                  :disabled="!row.taskId"
                  link
                  type="success"
                  icon="RefreshRight"
                  @click="confirmAndRun(row, CONFIRM_OPTIONS.resume)"
                >
                  恢复任务
                </el-button>
                <el-button
                  v-else-if="row.taskId && canStartSyncInstance(row)"
                  link
                  type="primary"
                  icon="VideoPlay"
                  @click="confirmAndRun(row, CONFIRM_OPTIONS.start)"
                >
                  重新执行
                </el-button>
              </template>
              <el-button
                v-if="
                  isRealtime && row.id && isStoppableStatus(syncRunStatus(row))
                "
                link
                type="danger"
                icon="CircleClose"
                @click="handleForceStop(row)"
              >
                强制停止
              </el-button>
              <el-button
                link
                type="warning"
                icon="Download"
                @click="handleExport(row)"
                @mousedown="(e) => e.preventDefault()"
              >
                下载日志
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>
    <template #footer>
      <div class="dialog-footer-right">
        <el-button @click="visibleDialog = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
  <TaskLogDialog ref="logDialogRef" />
  <el-dialog
    v-model="metricsVisible"
    title="运行指标"
    width="1200px"
    draggable
    destroy-on-close
  >
    <RunMetrics v-loading="metricsLoading" :data="metrics" />
    <template #footer>
      <div class="dialog-footer-right">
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
</template>

<script setup>
/**
 * InstanceOffline 组件
 * 离线集成任务列表「执行实例」弹窗, 原型要求:
 * 列表展示 实例编号/任务名称/执行方式/执行状态/执行时间/运行时长/同步行数,
 * 运行控制和下载日志放在操作列的「更多」菜单内。
 *
 * @props {
 *   visible: boolean; // 控制弹窗的显示与隐藏，通过 v-model 双向绑定
 *   title: string;    // 弹窗的标题
 *   taskType: number; // 任务类型
 *   data: Object;     // 任务相关数据，至少包含任务ID `id`
 * }
 *
 * @emits {
 *   (event: 'update:visible', value: boolean): void; // 更新弹窗可见状态
 * }
 */
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  reactive,
  getCurrentInstance,
} from "vue";
import { ElMessageBox } from "element-plus";
import {
  listDppEtlTaskInstance,
  getEtlTaskInstanceStatistics,
  getDppEtlTaskInstance,
} from "@/api/dpp/instance/job";
import { useRouter } from "vue-router";
import {
  canStartSyncInstance,
  isStoppableStatus,
  syncRunStatus,
} from "@/utils/dpp/model.js";
import { execute, startDppEtlTask } from "@/api/dpp/task/index.js";
import {
  REALTIME_TASK_TYPE,
  pauseRealtimeSyncTask,
  resumeRealtimeSyncTask,
} from "@/api/dpp/task/realtimeIntegration.js";
import TaskLogDialog from "./taskLog.vue";
import RunMetrics from "@/views/dpp/instance/offlineIntegration/components/runMetrics.vue";
import { formatCount } from "@/views/dpp/instance/offlineIntegration/model.js";
import { Refresh } from "@element-plus/icons-vue";
import { parseTime } from "@/utils/anivia";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";

const router = useRouter();
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type"
);
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  taskType: { type: Number, default: 1 },
  data: { type: Object, default: () => ({}) },
});

const tableRef = ref(null);
// 弹窗内工具栏: 搜索、刷新、显隐列按钮暂不展示
const wrapConfig = {
  fullContent: false,
  actions: { table: { search: false, refresh: false, columns: false } },
};
const logDialogRef = ref(null);
const activeTab = ref("all");
const totalCount = ref(0); // 当前页签的实例总数
const lastRefreshTime = ref(parseTime(new Date()));

// 统计数字由 statistics 接口直接给出
const runningCount = ref(0);
const successCount = ref(0);
const failedCount = ref(0);
const isLoading = ref(false);

// 运行指标弹窗状态
const metricsVisible = ref(false);
const metricsLoading = ref(false);
const metrics = ref({});
// 指标弹窗当前查看的实例行, 刷新按钮按该行重新取数
const metricsRow = ref({});

/**
 * 拉取实例统计: 刷新提示行的运行中/成功/失败数量与最后刷新时间
 */
async function fetchStatistics() {
  if (props.data.id) {
    // Ensure taskId is available
    const response = await getEtlTaskInstanceStatistics({
      taskId: props.data.id,
      taskType: props.taskType,
      projectId: props.data.projectId,
      projectCode: props.data.projectCode,
    });
    if (response.code === 200) {
      runningCount.value = response.data.runningCount;
      successCount.value = response.data.successCount;
      failedCount.value = response.data.failCount; // API returns failCount
      lastRefreshTime.value = response.data.refreshTime; // Update refresh time from API
      // When activeTab is 'all', totalCount should reflect allCount from statistics API
      if (activeTab.value === "all") {
        totalCount.value = response.data.allCount;
      }
    }
  }
}

const tableStore = reactive({
  config: {
    // 排序参数由表格内部维护, 页面 params 不要再写 orderByColumn/isAsc, 否则会覆盖点击后的排序值
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      height: "500px",
      defaultSort: { prop: "id", order: "descending" },
    },
  },
  columns: [
    {
      // index 列没有 prop, 本地排序取不到字段, 排序交给后端按 id 处理
      label: "实例编号",
      type: "index",
      width: 80,
      sortable: "custom",
      sortableKey: "id",
    },
    {
      label: "任务名称",
      prop: "name",
      align: "left",
      minWidth: 180,
      slot: "taskInstanceName",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行方式",
      prop: "commandType",
      width: 100,
      slot: "commandType",
    },
    { label: "执行状态", prop: "status", width: 100, slot: "status" },
    { label: "执行时间", width: 200, align: "left", slot: "runTime" },
    { label: "运行时长", prop: "duration", width: 100 },
    { label: "同步行数", width: 140, align: "left", slot: "syncRows" },
    { label: "操作", width: 280, fixed: "right", slot: "handle" },
  ],
  func: async (params) => {
    const queryParams = { ...params };
    if (!queryParams.taskId) {
      totalCount.value = 0; // Ensure totalCount is 0 if no taskId
      return { data: { rows: [], total: 0 } };
    }

    if (queryParams.status === "all") {
      queryParams.status = undefined;
    }

    const response = await listDppEtlTaskInstance(queryParams);
    const rows = Array.isArray(response.data)
      ? response.data
      : response.data?.rows || [];
    totalCount.value = response.data?.total || rows.length;
    return response;
  },
  params: {
    nodeId: undefined,
    taskId: undefined,
    status: undefined,
  },
});

/**
 * 实例是否运行中: 状态码 1 为运行中, 决定实时日志文案与暂停/重新执行置灰
 * @param {Object} row 实例行数据
 * @returns {Boolean} 是否运行中
 */
function isRunning(row) {
  return syncRunStatus(row) === "running";
}

async function openDetail(row, index) {
  const kind = isRealtime.value ? "realtimeIntegration" : "offlineIntegration";
  const failure = await router.push({
    path: `/dpp/instance/${kind}/detail`,
    query: { id: row.id, index: index + 1 },
  });
  if (!failure) visibleDialog.value = false;
}

const isRealtime = computed(
  () => Number(props.taskType) === Number(REALTIME_TASK_TYPE)
);

/**
 * 强制停止: 实时运行中实例立即终止, 文案与实时任务页运行控制同一口径
 * @param {Object} row 实例行数据
 */
function handleForceStop(row) {
  ElMessageBox.confirm(
    `强制停止将立即终止运行且不保存当前同步进度，可能导致部分数据丢失，确定要强制停止任务「${row.name}」当前运行的实例吗？`,
    "强制停止",
    {
      confirmButtonText: "确认停止",
      cancelButtonText: "取消",
      type: "warning",
    }
  )
    .then(() => execute(row.id, "STOP"))
    .then((res) => {
      if (Number(res?.code) === 200) {
        proxy.$modal.msgSuccess("操作成功");
        handleRefresh();
      } else {
        proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
      }
    })
    .catch(() => {});
}

/** 导出按钮操作 */
function handleExport(row) {
  proxy.download(
    "/dpp/etlTaskInstance/downloadLog",
    {
      taskInstanceId: row.id,
    },
    `${row.name}.log`
  );
}

/**
 * 打开实例日志弹窗
 * @param {Object} row 实例行数据
 */
function logDetailCatList(row) {
  if (logDialogRef.value) {
    logDialogRef.value.open(row.id);
  }
}

// 实例状态码 -> 运行指标弹窗的状态值, 与任务列表页 handleRunMetrics 同一口径
const INSTANCE_STATUS_BY_CODE = {
  0: "RUNNING",
  1: "RUNNING",
  6: "FAILED",
  7: "SUCCESS",
  12: "RUNNING",
  14: "RUNNING",
};

/**
 * 运行类型 commandType -> 执行方式: 6 调度执行, 5 补数执行, 其余按手动执行
 * @param {String|Number} commandType 实例执行类型码
 * @returns {String} SCHEDULE / BACKFILL / MANUAL
 */
function executionModeOf(commandType) {
  const code = String(commandType ?? "").trim();
  if (code === "6") return "SCHEDULE";
  if (code === "5") return "BACKFILL";
  return "MANUAL";
}

/**
 * 运行指标: 按实例 id 拉详情后组装指标数据, 嵌套弹窗展示
 * @param {Object} row 实例行数据
 */
async function handleRunMetrics(row) {
  metricsRow.value = row;
  metricsVisible.value = true;
  metricsLoading.value = true;
  metrics.value = {};
  try {
    const res = await getDppEtlTaskInstance(row.id);
    const data = res?.data || {};
    metrics.value = {
      taskName: data.name,
      status: INSTANCE_STATUS_BY_CODE[String(data.status).trim()] || "NOT_RUN",
      currentStatus: data.currentStatus,
      executionMode: executionModeOf(data.commandType),
      startTime: data.startTime,
      endTime: data.endTime,
      duration: data.duration || row.duration,
      rows: { read: data.receivedCount, write: data.writeCount },
      bytes: { read: data.receivedBytes, write: data.writeBytes },
      rate: { read: data.receivedQps, write: data.writeQps },
      flow: {
        read: data.receivedBytesPerSecond,
        write: data.writeBytesPerSecond,
      },
    };
  } finally {
    metricsLoading.value = false;
  }
}

// 弹窗底部刷新: 重新拉当前实例的指标
function refreshMetrics() {
  if (metricsRow.value.id) handleRunMetrics(metricsRow.value);
}

// 二次确认文案: 原型要求问句单独一行, 与后面的影响说明之间空一行
const CONFIRM_OPTIONS = {
  start: {
    title: "启动任务确认",
    confirmText: "确认启动",
    ask: (row) => `确定按当前配置启动「${row.name}」的实时同步吗？`,
    run: (row) => startDppEtlTask(row.taskId),
  },
  pause: {
    title: "暂停任务确认",
    confirmText: "确认暂停",
    ask: (row) => `确定要暂停「${row.name}」并保存当前同步进度吗？`,
    run: (row) => pauseRealtimeSyncTask(row.id),
  },
  resume: {
    title: "恢复任务确认",
    confirmText: "确认恢复",
    ask: (row) => `确定要从上次保存的进度恢复「${row.name}」吗？`,
    run: (row) => resumeRealtimeSyncTask(row.id),
  },
  retry: {
    title: "重新执行",
    confirmText: "确认运行",
    ask: (row) =>
      `重新执行将按当前任务配置新建运行实例（不覆盖 #${row.id} 历史记录），请确认同步范围及动态参数以免重复写入，确定要重新执行当前任务吗？`,
    run: (row) => startDppEtlTask(row.taskId),
  },
};

/**
 * 运行控制共用确认流程: 确认 -> 调接口 -> 刷新统计与列表
 * @param {Object} row 实例行数据
 * @param {Object} options 确认文案与执行函数
 */
async function confirmAndRun(row, options) {
  const confirmed = await new Promise((resolve) => {
    ElMessageBox.confirm(options.ask(row), options.title, {
      confirmButtonText: options.confirmText,
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => resolve(true))
      .catch(() => resolve(false));
  });
  if (!confirmed) return;

  const res = await options.run(row);
  if (Number(res?.code) === 200) {
    proxy.$modal.msgSuccess("操作成功");
    handleRefresh();
  } else {
    proxy.$modal.msgWarning(res?.msg || "操作失败，请联系管理员");
  }
}

/**
 * 重新执行: 已结束实例按当前配置新建运行实例
 * @param {Object} row 实例行数据
 */
function handleRetry(row) {
  confirmAndRun(row, CONFIRM_OPTIONS.retry);
}

/**
 * 打开最新一条运行中实例的日志
 */
async function openLatestRunningTaskLog() {
  try {
    const response = await listDppEtlTaskInstance({
      taskId: props.data.id,
      taskType: props.taskType,
      projectId: props.data.projectId,
      projectCode: props.data.projectCode,
      status: "running",
      pageNum: 1,
      pageSize: 1,
    });
    if (
      response.code === 200 &&
      response.data.rows &&
      response.data.rows.length > 0
    ) {
      logDetailCatList(response.data.rows[0]);
    } else {
      proxy.$modal.msgWarning("没有找到运行中的任务实例。");
    }
  } catch (error) {
    console.error("获取最新运行中任务失败:", error);
    proxy.$modal.msgError("获取最新运行中任务失败。");
  }
}

/**
 * 刷新: 同步更新统计数字与表格数据
 */
function handleRefresh() {
  isLoading.value = true;
  Promise.all([
    fetchStatistics(), // Fetch statistics
    tableRef.value?.getList(), // Refresh table data
  ]).finally(() => (isLoading.value = false));
}

/**
 * 页签切换: 全部不传 status, 其余按页签名过滤
 * @param {String} tabName 页签名
 */
function handleTabChange(tabName) {
  if (tabName === "all") {
    tableStore.params.status = undefined;
  } else {
    tableStore.params.status = tabName;
  }
  tableRef.value?.getList();
}

const emit = defineEmits(["update:visible", "confirm"]);

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      isLoading.value = true; // Set loading true when dialog opens
      activeTab.value = "all";
      totalCount.value = 0; // Reset before fetching
      tableStore.params.taskId = props.data.id;
      tableStore.params.taskType = props.taskType;
      tableStore.params.projectId = props.data.projectId;
      tableStore.params.projectCode = props.data.projectCode;
      tableStore.params.status = undefined;
      Promise.all([
        fetchStatistics(), // Call to fetch statistics
        tableRef.value?.getList(), // And refresh table data
      ]).finally(() => (isLoading.value = false));
    }
  }
);

// 计算属性处理 v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});
</script>

<style lang="scss" scoped>
.refresh-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}

.success {
  color: var(--qt-status-success);
}

.failed {
  color: var(--qt-status-danger);
}

.two-line-cell {
  display: flex;
  flex-direction: column;
  gap: var(--qt-space-1);
}

.dialog-footer-right {
  text-align: right;
}
</style>
