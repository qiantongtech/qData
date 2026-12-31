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
        :placeholder="label('categoryInput')"
        :title="label('category')"
        ref="DeptTreeRef"
        @node-click="handleNodeClick"
        wrapHeightClass=".main-content"
      />

      <el-main class="main-content" ref="mainContentRef">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>

          <template v-if="canOperate" #actions-data>
            <el-button
              type="danger"
              plain
              icon="CircleClose"
              :loading="batchRunning"
              :disabled="!canBatchStop || batchRunning || pendingRows.size > 0"
              @click="handleBatch('STOP')"
            >
              {{ label('batchStop') }}
            </el-button>
            <el-button
              type="primary"
              plain
              icon="RefreshRight"
              :loading="batchRunning"
              :disabled="!canBatchRerun || batchRunning || pendingRows.size > 0"
              @click="handleBatch('REPEAT_RUNNING')"
            >
              {{ label('batchRerun') }}
            </el-button>
          </template>

          <qt-table v-if="userStore.projectCode" :key="userStore.projectCode" v-bind="tableStore" ref="tableRef">
            <template #rowIndex="{ $index }">{{ pageOffset + $index + 1 }}</template>
            <template #execution="{ row }">
              <qt-dict-tag
                v-if="row.commandType != null"
                :options="dpp_etl_task_instance_command_type"
                :value="String(row.commandType).trim()"
              />
              <span v-else>-</span>
            </template>
            <template #status="{ row }">
              <el-button link :aria-label="label('openLog')" @click="openJobLog(row)">
                <StatusTag v-if="isKnownStatus(row)" :status="getStatusKey(row)" size="small" />
                <el-tag v-else size="small" type="info">
                  {{ row.currentStatus === "waiting" ? t("dpp.jobDag.waiting") : row.currentStatusName || row.currentStatus || "-" }}
                </el-tag>
              </el-button>
            </template>

            <template #action="{ row, $index }">
              <el-button
                link
                type="primary"
                icon="View"
                :aria-label="label('detail')"
                :title="compact ? label('detail') : undefined"
                @click="handleDetail(row, $index)"
              >
                <span v-if="!compact">{{ label("detail") }}</span>
              </el-button>
              <template v-if="canOperate">
                <el-button
                  v-if="getStatusKey(row) === 'starting'"
                  link
                  type="primary"
                  loading
                  disabled
                  :aria-label="t('dpp.jobDag.starting')"
                >
                  <span v-if="!compact">{{ t("dpp.jobDag.starting") }}</span>
                </el-button>
                <el-button
                  v-else-if="getStatusKey(row) === 'running' && canStopRow(row)"
                  link
                  type="danger"
                  icon="CircleClose"
                  :aria-label="label('stop')"
                  :title="compact ? label('stop') : undefined"
                  :loading="pendingRows.has(row.id)"
                  :disabled="batchRunning"
                  @click="handleExecute(row, 'STOP')"
                >
                  <span v-if="!compact">{{ label("stop") }}</span>
                </el-button>
                <el-button
                  v-else-if="canRetry(row)"
                  link
                  type="primary"
                  icon="VideoPlay"
                  :aria-label="label('rerun')"
                  :title="compact ? label('rerun') : undefined"
                  :loading="pendingRows.has(row.id)"
                  :disabled="batchRunning"
                  @click="handleExecute(row, 'REPEAT_RUNNING')"
                >
                  <span v-if="!compact">{{ label("rerun") }}</span>
                </el-button>
              </template>
              <el-popover placement="bottom" trigger="click" :width="locale === 'zh-CN' ? 150 : 180">
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown" :aria-label="label('more')">
                    <span v-if="!compact">{{ label("more") }}</span>
                  </el-button>
                </template>
                <div class="butgdlist task-action-list">
                  <el-button link type="primary" icon="Document" @click="openJobLog(row)">
                    {{ getStatusKey(row) === "running" ? t("dpp.jobDag.log") : label("openLog") }}
                  </el-button>
                  <el-button link type="warning" icon="Download" @click="downloadLog(row)" @mousedown.prevent>
                    {{ t("dpp.jobDag.download") }}
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <TaskLogDialog :key="userStore.projectCode" ref="taskLogDialogRef" :title="logTitle" />
  </div>
</template>

<script setup name="Job">
import { listDppEtlTaskInstance } from "@/api/dpp/instance/job";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";
import { useElementSize } from "@vueuse/core";
import { ElMessageBox } from "element-plus";
import { execute, startDppEtlTask, stopDBSyncTask } from "@/api/dpp/task/index.js";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import useUserStore from "@/store/system/user";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import {
  computed,
  reactive,
  ref,
  getCurrentInstance,
  nextTick,
  watch,
} from "vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { canStartSyncInstance, syncRunStatus } from "@/utils/dpp/model.js";
import { checkPermi } from "@/utils/permission";
import { batchAction } from "@/utils/batchAction";
const { t, locale } = useI18n();
const label = (key, params) => t("dpp.jobList." + key, params);
const canOperate = computed(() => checkPermi(["dpp:jobInstance:list"]) && checkPermi(["dpp:job:once"]));
const router = useRouter();
const pageOffset = ref(0);
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type, dpp_task_current_status } = proxy.useDict(
  "dpp_etl_task_instance_command_type",
  "dpp_task_current_status"
);

const userStore = useUserStore();
const deptOptions = ref([]);
const leftWidth = ref(280);
const tableRef = ref(null);
const mainContentRef = ref(null);
const { width: contentWidth } = useElementSize(mainContentRef);
// 窄屏固定操作列仅显示图标，给实例名称留出可点击区域。
const compact = computed(() => contentWidth.value > 0 && contentWidth.value < 720);
const taskLogDialogRef = ref(null);
const logTitle = ref("");
const listPolling = useSyncListPolling(
  listDppEtlTaskInstance,
  (row) => ["starting", "running"].includes(getStatusKey(row)),
  () => tableRef.value?.getList()
);

const tableStore = reactive({
  config: {
    initResquest: false,
    sort: true,
    table: {
      stripe: true,
      onSelectionChange: (rows) => {
        selectedRows.value = rows;
      },
      rowKey: "id",
    },
  },
  columns: computed(() => [
    ...(canOperate.value ? [{ type: "selection", width: 55 }] : []),
    { label: label("id"), width: 80, slot: "rowIndex", sortable: "custom", sortableKey: "id" },
    {
      label: label("info"),
      prop: "name",
      minWidth: 240,
      align: "left",
      info: { title: "name", desc: "description", click: handleDetail },
    },
    { label: label("cat"), prop: "catName", width: 130, align: "left" },
    { label: label("command"), prop: "commandType", slot: "execution", width: 120, align: "left" },
    { label: label("status"), prop: "currentStatus", slot: "status", width: 120, align: "left" },
    { label: t("dpp.jobDag.runTime"), prop: "duration", width: 110, align: "left" },
    { label: label("creator"), prop: "createBy", width: 120, align: "left" },
    {
      label: label("created"),
      prop: "createTime",
      sortable: "custom",
      sortableKey: "create_time",
      date: "{y}-{m}-{d} {h}:{i}:{s}",
      width: 165,
      align: "left",
    },
    {
      label: label("actions"),
      width: compact.value ? 132 : locale.value === "zh-CN" ? 280 : 316,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ]),
  func: listPolling.loadList,
  events: {
    onDataLoaded: listPolling.onDataLoaded,
    formatParams(params) {
      pageOffset.value = (params.pageNum - 1) * params.pageSize;
      const { time, ...other } = params;
      other.isAsc = { ascending: "asc", descending: "desc" }[other.isAsc] || other.isAsc;
      if (!time?.length) return other;
      other.startTime = `${time[0]} 00:00:00`;
      other.endTime = `${time[1]} 23:59:59`;
      return other;
    },
  },
  params: {
    taskType: "4",
    name: "",
    status: "",
    time: [],
    catCode: "",
  },
});

const searchStore = reactive({
  items: computed(() => [
    {
      label: label("name"),
      prop: "name",
      align: "left",
      component: {
        is: "input",
        placeholder: label("nameInput"),
      },
    },
    {
      label: label("status"),
      prop: "status",
      type: "select",
      component: {
        is: "select",
        placeholder: t("dpp.integratioTask.selectExecuteStatus"),
        options: ["running", "success", "failed"].map((value) => ({
          label: t("dpp.integratioTask." + value),
          value,
        })),
      },
    },
    {
      label: label("time"),
      prop: "time",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: label("from"),
        endPlaceholder: label("to"),
      },
    },
  ]),
});

/** 下拉树结构 */
function getDeptTree(project) {
  listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: project,
    validFlag: true,
  }).then((response) => {
    if (userStore.projectCode !== project) return;
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: label("category"),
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

const selectedRows = ref([]);
const batchRunning = ref(false);
const pendingRows = reactive(new Set());
const canStopRow = (row) => row.id != null && ["0", "1", "2", "3", "12", "14"].includes(String(row.status));
const canRerunRow = (row) => row.id != null && ["3", "5", "6", "7"].includes(String(row.status));
const canBatchStop = computed(() => selectedRows.value.some(canStopRow));
const canBatchRerun = computed(() => selectedRows.value.some(canRerunRow));

function handleBatch(action) {
  if (!canOperate.value || batchRunning.value || pendingRows.size) return;
  const project = userStore.projectCode;
  return batchAction({
    rows: selectedRows.value,
    action: t("dpp.jobDag." + action),
    entityName: t("dpp.jobDag.job"),
    canRun: action === "STOP" ? canStopRow : canRerunRow,
    skipReason: action === "STOP" ? label("ended") : label("notEnded"),
    warning: t("dpp.jobDag.warn" + action),
    translate: label,
    run: (row) => {
      if (userStore.projectCode !== project) throw new Error(label("skip"));
      return execute(row.id, action);
    },
    loading: batchRunning,
    onDone: () => tableRef.value?.getList(),
  });
}

function handleQuery() {
  tableRef.value?.resetQuery();
}

const DeptTreeRef = ref(null);

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.name = "";
  tableStore.params.time = [];
  tableStore.params.catCode = "";
  tableStore.params.startTime = "";
  tableStore.params.endTime = "";
  tableStore.params.status = null;
  handleQuery();
}

// 社区版列表将部分调度过渡态归入 idle，不能在运行中显示重新执行。
function getStatusKey(row) {
  if (["2", "4", "14", "15", "17"].includes(String(row.status))) return "running";
  if (String(row.status) === "16") return "pause";
  return syncRunStatus(row);
}

function isKnownStatus(row) {
  return row.currentStatus !== "waiting" && dpp_task_current_status.value.some(
    (item) => item.value === getStatusKey(row)
  );
}

function canRetry(row) {
  return row.taskId && canStartSyncInstance({ id: row.id, currentStatus: getStatusKey(row) });
}

function handleDetail(row, index = 0) {
  router.push({
    path: "/dpp/instance/job/detail",
    query: { id: row.id, index: pageOffset.value + index + 1 },
  });
}

async function handleExecute(row, action) {
  if (!canOperate.value || batchRunning.value || pendingRows.has(row.id)) return;
  const project = userStore.projectCode;
  const { id, taskId } = row;
  pendingRows.add(id);
  try {
    const stop = action === "STOP";
    const confirmed = await ElMessageBox.confirm(
      label(stop ? "stopRun" : "newRun", { id, name: row.name }),
      label(stop ? "stopTitle" : "retryTitle"),
      {
        confirmButtonText: label(stop ? "confirmStop" : "confirmRetry"),
        cancelButtonText: t("common.button.cancel"),
        type: "warning",
        customClass: "qt-confirm-message-box",
      }
    ).then(() => true, () => false);
    if (!confirmed || project !== userStore.projectCode || !canOperate.value) return;

    // 单行重新执行按当前配置新建实例，批量重跑沿用原实例。
    if (stop) {
      if (getStatusKey(row) !== "running" || !canStopRow(row)) return;
      await stopDBSyncTask(id);
    } else {
      if (!canRetry(row)) return;
      await startDppEtlTask(taskId);
    }
    if (project !== userStore.projectCode) return;
    proxy.$modal.msgSuccess(t("common.message.operationSuccess"));
    tableRef.value?.getList();
  } finally {
    pendingRows.delete(id);
  }
}

function openJobLog(row) {
  logTitle.value = getStatusKey(row) === "running" ? t("dpp.jobDag.log") : label("openLog");
  taskLogDialogRef.value?.open(row.id, { mode: "job", data: row });
}

/** 下载按钮操作 */
function downloadLog(row) {
  proxy.download(
    "/dpp/etlTaskInstance/downloadJobLog",
    {
      taskInstanceId: row.id,
    },
    `${row.name || "job"}.log`
  );
}

watch(
  () => userStore.projectCode,
  (newCode) => {
    selectedRows.value = [];
    deptOptions.value = [];
    if (newCode) {
      tableStore.params.projectCode = newCode;
      tableStore.params.projectId = userStore.projectId;
      nextTick(resetQuery);
      getDeptTree(newCode);
    }
  },
  { immediate: true }
);
</script>
