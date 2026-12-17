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
  <el-dialog
    :key="dialogKey"
    v-model="visible"
    :title="title"
    :draggable="true"
    class="medium-dialog"
    width="1200px"
    @close="handleClose"
  >
    <div class="log-dialog-container">
      <QtDetailInfo :data="taskInfo" :items="displayDetailItems" mode="free">
        <template #statusSlot="{ data }">
          <StatusTag :status="data.currentStatus" />
        </template>
      </QtDetailInfo>
      <div
        v-if="logMode === 'job' && taskInfo.errorReason"
        class="job-error-summary"
      >
        <div class="job-error-header">
          <div class="job-error-meta">
            <span v-if="taskInfo.failedStage">
              失败阶段：{{ taskInfo.failedStage }}
            </span>
            <span v-if="taskInfo.failedNodeName">
              失败节点：{{ taskInfo.failedNodeName }}
              <template v-if="taskInfo.failedNodeInstanceId">
                （{{ taskInfo.failedNodeInstanceId }}）
              </template>
            </span>
          </div>
          <div class="job-error-actions">
            <el-button link type="danger" @click="locateFirstError">
              定位错误日志
            </el-button>
            <el-button
              v-if="taskInfo.errorDetail"
              link
              type="danger"
              @click="showErrorDetail = !showErrorDetail"
            >
              {{ showErrorDetail ? "收起完整异常" : "查看完整异常" }}
            </el-button>
          </div>
        </div>
        <div class="job-error-reason">{{ taskInfo.errorReason }}</div>
        <pre v-if="showErrorDetail" class="job-error-detail">{{
          taskInfo.errorDetail
        }}</pre>
      </div>
      <LogViewer
        ref="logViewerRef"
        :log-list="rawLogList"
        :log="rawLogContent"
        :time-placeholder="logMode === 'job' ? '-' : ''"
        :loading="loading"
        :empty-text="logLoadError || '暂无日志记录'"
        actions-left
        @download="handleDownload"
        @refresh="handleRefresh"
        @scroll="handleLogScroll"
      />
    </div>
    <template #footer>
      <div class="log-footer">
        <el-button @click="handleClose">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
/**
 * 任务日志查看组件 (TaskLogDialog)
 * 用于展示 ETL 任务实例的运行日志，支持实时刷新、搜索过滤和日志下载功能。
 * 通过 `open` 方法接收 `taskInstanceId` 来展示对应任务的日志。
 */
import {
  ref,
  onBeforeUnmount,
  onActivated,
  onDeactivated,
  nextTick,
  computed,
  getCurrentInstance,
} from "vue";
import StatusTag from "./statusTag.vue";
import LogViewer from "./logViewer.vue";
import { getLogByTaskInstanceId } from "@/api/dpp/task/etlTask";
import { getJobLogByTaskInstanceId } from "@/api/dpp/instance/job";

const { proxy } = getCurrentInstance();

const props = defineProps({
  title: { type: String, default: "查看日志" },
  // 自定义日志接口, 不传时按任务/作业日志接口取数
  logApi: { type: Function, default: null },
  // 下载日志的地址与实例 id 参数名
  downloadUrl: { type: String, default: "" },
  downloadParam: { type: String, default: "taskInstanceId" },
  // 自定义头部展示项, 不传时用任务日志默认项
  headerItems: { type: Array, default: null },
});

/** 弹窗可见性 */
const visible = ref(false);
/** 弹窗重建 key，用于清理拖拽后的历史位置 */
const dialogKey = ref(0);
/** 加载状态 */
const loading = ref(false);
const logLoadError = ref("");
/** 日志查看区组件引用 */
const logViewerRef = ref(null);
/** 自动刷新开关 */
const autoRefresh = ref(false);
/** 原始日志内容 */
const rawLogContent = ref("");
/** 原始日志列表 */
const rawLogList = ref([]);
/** 任务信息 */
const taskInfo = ref({});
/** 任务实例ID */
const taskInstanceId = ref(null);
/** 任务是否正在运行 */
const isRunning = ref(false);
/** 轮询控制标志 */
const polling = ref(false);
/** 自动刷新时是否跟随日志滚动到底部 */
const shouldAutoScroll = ref(true);
/** 日志模式：task 普通任务，job 作业平铺汇总。 */
const logMode = ref("task");
/** 作业完整异常展开状态 */
const showErrorDetail = ref(false);

/**
 * 更新任务状态
 * @param {string} status - 任务状态
 */
const updateTaskStatus = (status) => {
  if (!taskInfo.value.taskInstance) {
    taskInfo.value.taskInstance = {};
  }
  taskInfo.value.taskInstance.status = status;
};

/** 详情展示项 */
const detailItems = computed(() => [
  { label: logMode.value === "job" ? "作业名称" : "任务名称", key: "name" },
  { label: "编号", key: "id" },
  { label: "执行状态", key: "status", slot: "statusSlot" },
  {
    label: "开始时间",
    key: "startTime",
    formatter: (value) => formatTime(value),
    className: "mt2 mb2",
  },

  { label: "已运行", key: "runDuration", className: "mt2 mb2" },
  ...(taskInfo.value.errorReason && logMode.value !== "job"
    ? [{ label: "错误原因", key: "errorReason", className: "log-error-reason" }]
    : []),
]);

// 调用方定制头部项优先, 否则用任务日志默认项
const displayDetailItems = computed(() =>
  props.headerItems?.length ? props.headerItems : detailItems.value
);

const requestLogDetail = (taskId) => {
  if (props.logApi) return props.logApi(taskId);
  const api =
    logMode.value === "job"
      ? getJobLogByTaskInstanceId
      : getLogByTaskInstanceId;
  return api({ taskInstanceId: taskId });
};

/**
 * 格式化时间显示
 * @param {number|string} time - 时间戳或时间字符串
 * @returns {string} 格式化后的时间字符串
 */
const formatTime = (time) => {
  if (!time) return "-";
  return new Date(time).toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
};

/** 定位作业日志中的第一条错误记录 */
const locateFirstError = () => {
  logViewerRef.value?.locateFirstError();
};

/** 滚动到日志底部 */
const scrollToBottom = () => {
  logViewerRef.value?.scrollToBottom();
  shouldAutoScroll.value = true;
};

/** 判断日志滚动条是否接近底部 */
const isLogNearBottom = () => logViewerRef.value?.isNearBottom() ?? true;

/** 记录用户滚动位置，离开底部后自动刷新不再强制回到底部 */
const handleLogScroll = () => {
  shouldAutoScroll.value = isLogNearBottom();
};

/**
 * 自动刷新开关变化处理
 * @param {boolean} val - 开关状态
 */
const handleAutoRefreshChange = (val) => {
  polling.value = val;
  if (val && taskInstanceId.value) {
    fetchLog(taskInstanceId.value);
  }
};

/**
 * 超长运行日志只返回最近部分, 行数不再增长但首行会后移, 此时也需要刷新。
 * 首行相同的较短快照仍按原逻辑忽略, 避免日志回退。
 */
const isLogWindowShifted = (next, prev) =>
  next.length > 0 &&
  prev.length > 0 &&
  JSON.stringify(next[0]) !== JSON.stringify(prev[0]);

/**
 * 轮询获取日志
 * @param {string} taskId - 任务实例ID
 * @param {boolean} manual - 手动刷新：不受轮询开关限制, 也不续接轮询
 */
const fetchLog = async (taskId, manual = false) => {
  if (taskId !== taskInstanceId.value || (!manual && !polling.value)) return;
  const key = dialogKey.value;
  try {
    const needScrollToBottom = shouldAutoScroll.value || isLogNearBottom();
    const res = await requestLogDetail(taskId);
    if (key !== dialogKey.value || !visible.value) return;
    logLoadError.value = "";
    const {
      status,
      currentStatus,
      log,
      logList,
      taskName,
      startTime,
      duration,
      statusName,
    } = res.data;

    rawLogContent.value = log || "";
    taskInfo.value = {
      ...res.data,
      name: taskName,
      id: taskId,
      startTime: startTime,
      runDuration: duration,
      status: status,
      currentStatus: currentStatus,
      statusName: statusName,
    };
    updateTaskStatus(status);
    const taskStatus = Number(status);

    isRunning.value = [0, 1, 12].includes(taskStatus);

    if (isRunning.value) {
      if (logMode.value === "job") {
        rawLogList.value = logList || [];
      } else if (
        logList &&
        (logList.length > rawLogList.value.length ||
          isLogWindowShifted(logList, rawLogList.value))
      ) {
        rawLogList.value = logList;
      }
    } else {
      rawLogList.value = logList || [];
    }

    if (needScrollToBottom) {
      scrollToBottom();
    }

    if ([5, 6, 7, 9].includes(taskStatus)) {
      polling.value = false;
      autoRefresh.value = false;
      isRunning.value = false;
      return;
    }
  } catch (error) {
    if (key !== dialogKey.value || !visible.value) return;
    logLoadError.value = error?.message || error?.msg || "日志读取失败，可点击刷新重试";
    console.error("获取日志失败", error);
  } finally {
    if (manual && key === dialogKey.value) loading.value = false;
  }

  if (!manual && polling.value) {
    setTimeout(() => fetchLog(taskId), 3000);
  }
};

/** 手动刷新一次日志, 不改变自动刷新开关状态 */
const handleRefresh = () => {
  if (loading.value || !taskInstanceId.value) return;
  loading.value = true;
  fetchLog(taskInstanceId.value, true);
};

/**
 * 打开日志弹窗
 * @param {string} taskId - 任务实例ID
 */
const open = async (taskId, options = {}) => {
  const key = ++dialogKey.value;
  polling.value = false;
  logLoadError.value = "";
  taskInfo.value = { ...options.data, id: taskId };
  loading.value = true;
  taskInstanceId.value = taskId;
  logMode.value = options.mode === "job" ? "job" : "task";
  showErrorDetail.value = false;
  visible.value = true;
  autoRefresh.value = false;
  shouldAutoScroll.value = true;
  rawLogContent.value = "";
  rawLogList.value = [];
  isRunning.value = false;

  await nextTick();
  logViewerRef.value?.resetSearch();

  // 列表行已有的头部信息优先, 接口返回仅作补充
  const seed = options.data || {};
  let res;
  try {
    res = await requestLogDetail(taskId);
  } catch (error) {
    if (key === dialogKey.value && visible.value) {
      logLoadError.value = error?.message || error?.msg || "日志读取失败，可点击刷新重试";
      loading.value = false;
    }
    return;
  }
  if (key !== dialogKey.value || !visible.value) return;
  const {
    status,
    log,
    logList,
    taskName,
    startTime,
    duration,
    statusName,
    currentStatus,
    errorReason,
  } = res.data || {};

  taskInfo.value = {
    ...res.data,
    ...seed,
    name: seed.name || taskName,
    id: seed.id || taskId,
    startTime: seed.startTime || startTime,
    runDuration: seed.runDuration || seed.duration || duration,
    status: seed.status ?? status,
    currentStatus: seed.currentStatus || currentStatus,
    statusName: seed.statusName || statusName,
    errorReason: seed.errorReason || errorReason,
  };
  updateTaskStatus(taskInfo.value.status);
  const taskStatus = Number(taskInfo.value.status);

  rawLogContent.value = log || "";
  // 接口返回结构化日志优先, 纯文本交给日志查看区按行解析
  rawLogList.value = Array.isArray(logList) ? logList : [];
  isRunning.value = [0, 1, 12].includes(taskStatus);
  loading.value = false;
  scrollToBottom();

  if (isRunning.value) {
    autoRefresh.value = true;
    polling.value = true;
    setTimeout(() => fetchLog(taskId), 3000);
  }
};

/** 关闭弹窗，清理状态 */
const handleClose = () => {
  visible.value = false;
  polling.value = false;
  autoRefresh.value = false;
  shouldAutoScroll.value = true;
  rawLogContent.value = "";
  taskInfo.value = {};
  showErrorDetail.value = false;
};

/** 下载日志文件 */
const handleDownload = () => {
  const url =
    props.downloadUrl ||
    (logMode.value === "job"
      ? "/dpp/etlTaskInstance/downloadJobLog"
      : "/dpp/etlTaskInstance/downloadLog");
  proxy.download(
    url,
    { [props.downloadParam]: taskInstanceId.value },
    `${taskInfo.value.name || "task"}.log`
  );
};

/** 组件卸载前停止轮询 */
onBeforeUnmount(() => {
  polling.value = false;
});

/** 页面切出时停止轮询 */
onDeactivated(() => {
  polling.value = false;
});

/** 页面切回时，如果弹窗可见且开启了自动刷新，则恢复轮询 */
onActivated(() => {
  if (visible.value && autoRefresh.value && taskInstanceId.value) {
    polling.value = true;
    fetchLog(taskInstanceId.value);
  }
});

/** 暴露 open 方法供父组件调用 */
defineExpose({ open });
</script>

<style scoped>
.log-dialog-container {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.log-header {
  display: flex;
  align-items: center;
  gap: 32px;
  padding: var(--qt-space-3) var(--qt-space-4);
  background-color: #f5f7fa;
  border-radius: var(--qt-radius-medium);
  margin-bottom: var(--qt-space-3);
}

.header-item {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
}

.header-label {
  font-size: 13px;
  color: var(--qt-text-secondary);
}

.header-value {
  font-size: 13px;
  color: var(--qt-text-regular);
  font-weight: var(--qt-font-weight-medium);
}

.job-error-summary {
  margin-bottom: var(--qt-space-3);
  padding: var(--qt-space-3) var(--qt-space-4);
  border: 1px solid var(--el-color-danger-light-5);
  border-radius: var(--qt-radius-medium);
  background: var(--el-color-danger-light-9);
  color: var(--el-color-danger);
}

.job-error-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--qt-space-4);
}

.job-error-meta,
.job-error-actions {
  display: flex;
  align-items: center;
  gap: var(--qt-space-4);
}

.job-error-reason {
  margin-top: var(--qt-space-2);
  font-weight: 600;
  word-break: break-all;
}

.job-error-detail {
  max-height: 220px;
  margin: 10px 0 0;
  padding: 10px var(--qt-space-3);
  overflow: auto;
  border-radius: var(--qt-radius-medium);
  background: var(--qt-surface-background);
  color: #303133;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}

.log-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}
</style>
