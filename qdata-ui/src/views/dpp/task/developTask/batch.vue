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
    <GuideTip tip-id="dpp/tasker/dpptaskerddv.list" />
    <el-container>
      <DeptTree
        :api="api"
        :extraParams="{
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        }"
        :editable="true"
        :leftWidth="leftWidth"
        :placeholder="'请输入任务类目名称'"
        ref="DeptTreeRef"
        @node-click="handleNodeClick"
        title="任务类目"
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
            <el-button type="primary" plain @click="handleAdd">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="success"
              plain
              icon="CircleCheck"
              :loading="batchUpdating"
              :disabled="!canBatchEnable || batchDisabled"
              @click="handleBatchEnable"
            >
              批量启用
            </el-button>
            <el-button
              type="warning"
              plain
              icon="CircleClose"
              :loading="batchUpdating"
              :disabled="!canBatchDisable || batchDisabled"
              @click="handleBatchDisable"
            >
              批量禁用
            </el-button>
            <el-button
              type="primary"
              plain
              icon="VideoPlay"
              :loading="batchUpdating"
              :disabled="!canBatchStartSchedule || batchDisabled"
              @click="handleBatchStartSchedule"
            >
              批量启用调度
            </el-button>
            <el-button
              type="warning"
              plain
              icon="VideoPause"
              :loading="batchUpdating"
              :disabled="!canBatchStopSchedule || batchDisabled"
              @click="handleBatchStopSchedule"
            >
              批量暂停调度
            </el-button>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :loading="batchDeleteLoading"
              :disabled="!selectedRows.length || batchDisabled"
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
                    :loading="isStatusLoading(row)"
                    :before-change="() => handleStatusChange(row)"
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
                    :disabled="cannotToggleSchedule(row)"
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
                <div v-if="isManualPython(row)" class="mt7">{{ t("dpp.python.manual") }}</div>
                <div v-else class="flex-center mt7">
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
            <template #executionType="{ row }">
              <qt-dict-tag
                size="small"
                :options="dpp_etl_task_execution_type"
                :value="row.executionType"
              />
            </template>
            <template #lastExecute="{ row }">
              <LastRunInfo
                :row="row"
                :status="isStarting(row) ? 'starting' : row.currentStatus"
                :starting="isStarting(row)"
                :running="isRunning(row)"
                :clickable="canViewLog(row)"
                @click="openTaskLogDialog(row)"
              />
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="isStatusLoading(row)"
                @click="routeTo('/dpp/developTask/batch/edit', row)"
                >配置任务</el-button
              >
              <el-button
                link
                type="primary"
                icon="view"
                :disabled="isStatusLoading(row)"
                @click="
                  routeTo('/dpp/developTask/batch/detail', {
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
                    :disabled="isScheduleOn(row) || isManualPython(row)"
                    v-if="row.processType !== 'STREAM'"
                    >调度周期</el-button
                  >
                  <el-button
                    link
                    type="primary"
                    icon="CircleClose"
                    :loading="loading"
                    @click="handleExecuteStop(row)"
                    v-if="row.taskInstanceId && row.lastExecuteStatus == 1"
                    >停止任务</el-button
                  >
                  <el-button
                    v-else
                    link
                    type="primary"
                    icon="VideoPlay"
                    :disabled="row.status != 1 || isStatusLoading(row)"
                    :loading="executeLoading[row.id]"
                    @click="handleExecuteOnce(row)"
                    >执行一次</el-button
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
                    type="danger"
                    icon="Delete"
                    :disabled="row.status == 1 || isStatusLoading(row)"
                    :loading="deleteLoading[row.id]"
                    @click="handleDelete(row)"
                    >删除任务</el-button
                  >
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <instance
      :visible="DataView"
      :taskType="3"
      :python="isPythonTask(form)"
      @update:visible="DataView = $event"
      @confirm="submitForm"
      :data="form"
      title="运行实例"
    />
    <PythonRunDialog ref="pythonRunDialog" />
    <TaskLogDialog ref="taskLogDialogRef" :title="taskLogTitle" />
    <el-dialog
      title="调度周期"
      v-model="openCron"
      class="schedule-cron-dialog"
      :append-to="$refs['app-container']"
      destroy-on-close
    >
      <ScheduleConfig dialog
        ref="crontabRef"
        @hide="openCron = false"
        @fill="crontabFill"
        :expression="expression"
        :btn="false"
      >
      </ScheduleConfig>
      <!--      <crontab-->
      <!--        ref="crontabRef"-->
      <!--        @hide="openCron = false"-->
      <!--        @fill="crontabFill"-->
      <!--        :expression="expression"-->
      <!--        :Crontab="false"-->
      <!--      >-->
      <!--      </crontab>-->
      <template #footer>
        <div class="schedule-cron-footer">
          <el-button type="warning" plain @click="resetCrontab">重置</el-button>
          <el-button @click="openCron = false">取消</el-button>
          <el-button type="primary" @click="confirmCrontab">确定</el-button>
        </div>
      </template>
    </el-dialog>
    <add
      :visible="taskConfigDialogVisible"
      title="新增任务"
      @update:visible="taskConfigDialogVisible = $event"
      @save="handleSave"
      @confirm="handleConfirm"
      :data="taskForm"
      :deptOptions="deptOptions"
      :userList="userList"
      :info="route.query.info"
      process-type="BATCH"
    />
  </div>
</template>

<script setup name="DppDevelopTask">
import { treeData } from "@/views/dpp/task/developTask/data";
import {
  listDppEtlTask,
  delDppEtlTask,
  addDppEtlTask,
  updateDppEtlTask,
  updateReleaseSchedule,
  updateReleaseJobTask,
  releaseTaskCrontab,
  startDppEtlTask,
  createEtlTaskFront,
  getEtlTaskStatistics,
  batchDeleteCheck,
} from "@/api/dpp/task/index.js";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { execute } from "@/api/dpp/task";
import { useSyncListPolling } from "@/utils/dpp/useSyncListPolling";
import { cronToZh } from "@/utils/cronUtils";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import instance from "@/views/dpp/components/logs/instance.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatsCardContainer from "@/views/dpp/components/logs/statsCardContainer.vue";
import PythonRunDialog from "./components/PythonRunDialog.vue";
import LastRunInfo from "../components/lastRunInfo.vue";
import useUserStore from "@/store/system/user";

const userStore = useUserStore();
import { useRoute, useRouter } from "vue-router";
import DeptTree from "@/components/QtTree/index.vue";
import add from "./add/add.vue";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  ref,
  reactive,
  getCurrentInstance,
  h,
  watch,
  onMounted,
  nextTick,
  computed,
} from "vue";
import { ElMessageBox } from "element-plus";
import runningTaskIcon from "@/assets/modules/dpp/icons/etl/instance/running-task.svg";
import todayErrorTaskIcon from "@/assets/modules/dpp/icons/etl/instance/today-error-task.svg";
import todayExecutionIcon from "@/assets/modules/dpp/icons/etl/instance/today-execution.svg";
import todaySuccessRateIcon from "@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg";
import { getTaskInfoIcon, getScriptTypeFromDraft, isPythonScript } from "./taskIcon.js";
import { useI18n } from "vue-i18n";
const { t } = useI18n();
const isPythonTask = (row) => isPythonScript(getScriptTypeFromDraft(row.draftJson));
const { proxy } = getCurrentInstance();

const api = {
  list: listAttTaskCat,
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};
const {
  dpp_etl_task_status,
  dpp_etl_task_execution_type,
  datasource_type,
  dpp_etl_task_process_type,
} = proxy.useDict(
  "dpp_etl_task_status",
  "dpp_etl_task_execution_type",
  "datasource_type",
  "dpp_etl_task_process_type"
);
const typaOptions = treeData.map((item) => {
  return {
    ...item,
    label: item.label,
    value: item.value,
  };
});
const getExecutionType = (executionType) => {
  if (!executionType) return null;
  const item = typaOptions.find(
    (i) => String(i.value).toLowerCase() === String(executionType).toLowerCase()
  );
  if (!item) return null;
  return {
    ...item,
    elTagType: item.elTagType, // 默认 info
  };
};

const getStatus = (status) => {
  if (status == "-1") {
    return "-1";
  } else {
    return "0";
  }
};
// 配置
const taskConfigDialogVisible = ref(false);
const deptOptions = ref([]);
let userList = ref([]);
let taskForm = ref({});
const handleAdd = () => {
  taskConfigDialogVisible.value = true;
};

// 批处理新增弹窗：脚本类型全部由字典 dpp_script_type 提供，这里不再写死白名单

// 保存并关闭
const handleSave = (form) => {
  const parms = {
    ...form,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    type: "3", //数据开发新增标识
  };
  createEtlTaskFront(parms).then((res) => {
    if (res?.code == 200) {
      handleQuery();
    }
  });
};
// 保存并完善
const handleConfirm = (form) => {
  const parms = {
    ...form,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    type: "3", //数据开发新增标识
  };
  createEtlTaskFront(parms).then((res) => {
    if (res?.code == 200 && res.data?.id) {
      handleQuery();
      routeTo("/dpp/developTask/batch/edit", {
        ...res.data,
      });
    }
  });
};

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
/** 下拉树结构 */
function getDeptTree() {
  if (!hasProjectContext()) return;

  api
    .list({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      validFlag: true,
    })
    .then((response) => {
      if (!response?.data) return;
      deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    });
  deptUserTree().then((res) => {
    if (res?.data) userList.value = res.data;
  });
}
function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}
const route = useRoute();
let openCron = ref(false);
const crontabRef = ref(null);
let row = ref();
let expression = ref("");
function resetCrontab() {
  crontabRef.value?.clearCron();
}
function confirmCrontab() {
  crontabRef.value?.submitFill();
}
/** 运行实例按钮操作 */
function handleJobLog(data) {
  row.value = "";
  row.value = data || "";
  openCron.value = true;
  expression.value = data.cronExpression || "";
  console.log("🚀 ~ handleJobLog ~ expression.value:", expression.value);
}
function handleschedulerState(id, row, e) {
  const text = row.schedulerState == "1" ? "上线" : "下线";

  // 弹出确认框
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"数据开发调度状态吗？')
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
          handleQuery();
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

// 上下线完成前保留原状态，避免编辑器提前读取旧的任务详情。
const statusLoadingIds = ref(new Set());
const isStatusLoading = (row) => statusLoadingIds.value.has(row.id);
async function handleStatusChange(row) {
  if (isStatusLoading(row) || isDraft(row)) return false;
  const releaseState = isTaskOnline(row) ? "0" : "1";
  const text = releaseState === "1" ? "上线" : "下线";
  statusLoadingIds.value.add(row.id);
  try {
    await proxy.$modal.confirm(
      '确认要"' + text + '","' + row.name + '"数据开发任务吗？'
    );
    const response = await updateReleaseJobTask({
      id: row.id,
      releaseState,
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    if (response?.code !== 200) return false;
    proxy.$modal.msgSuccess("操作成功");
    handleQuery();
    return true;
  } catch {
    // 取消或请求失败时开关保持原值，接口错误由拦截器提示。
    return false;
  } finally {
    statusLoadingIds.value.delete(row.id);
  }
}
/** 确定后回传值 */
async function crontabFill(value) {
  try {
    await releaseTaskCrontab({
      crontab: value,
      ...(isPythonTask(row.value) ? { version: row.value.version, expectedCrontab: expression.value } : {}),
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
      id: row.value.id,
    });
  } catch {
    // 拦截器已提示失败，保留原值。
    return;
  }
  proxy.$modal.msgSuccess("操作成功");
  handleQuery();
}
// 二次确认文案: 操作影响与问句合并为一句, 与实时集成页同一格式
const CONFIRM_TEXT = {
  runOnce: (name) => ({
    title: "执行任务",
    message: `确定要按当前任务配置执行一次数据开发任务「${name}」吗？`,
    confirmButtonText: "确认执行",
  }),
  stop: (name) => ({
    title: "停止任务确认",
    message: `停止后当前执行将立即中断，确定要停止任务「${name}」吗？`,
    confirmButtonText: "确认停止",
  }),
  remove: (name) => ({
    title: "删除任务",
    message: `删除后任务配置将无法恢复，确定要删除任务「${name}」吗？`,
    confirmButtonText: "确认删除",
  }),
};

// 二次确认: 正文用原生 VNode 渲染, 支持 \n 换行, 返回是否继续执行
function confirmAction(conf) {
  return ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, conf.message),
    conf.title,
    {
      confirmButtonText: conf.confirmButtonText,
      cancelButtonText: "取消",
      type: "warning",
    }
  )
    .then(() => true)
    .catch(() => false);
}

const pythonRunDialog = ref();
const handleExecuteOnce = async (row) => {
  if (!row?.id) {
    proxy.$modal.msgWarning("无效的任务id，请刷新后重试");
    return;
  }
  if (executeLoading[row.id]) return;
  if (isPythonTask(row) && pythonRunDialog.value.open(row, (params) => executeOnce(row, params))) return;
  if (!(await confirmAction(CONFIRM_TEXT.runOnce(row.name || row.id)))) return;
  await executeOnce(row, isPythonTask(row) ? { version: row.version, overrides: {} } : undefined);
};

const executeOnce = async (row, params) => {
  if (executeLoading[row.id]) return false;
  executeLoading[row.id] = "starting";
  // 先恢复轮询, 等待调度端异步生成实例; 列表拿到启动中状态后继续自动刷新
  listPolling.resume();
  try {
    const res = await startDppEtlTask(row.id, params);
    if (!res) return false;
    if (Number(res.code) === 200) {
      proxy.$modal.msgSuccess(isPythonTask(row) ? t("dpp.python.submitted") : "执行成功");
      return true;
    }
    proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
    return false;
  } finally {
    setTimeout(() => {
      executeLoading[row.id] = false;
      // 刷新列表后由统一轮询接管运行中状态的更新
      handleQuery();
    }, 1000);
  }
};

const handleExecuteStop = async (row) => {
  if (!row?.taskInstanceId) {
    proxy.$modal.msgWarning("当前任务无法停止，请刷新后重试");
    return;
  }
  if (!(await confirmAction(CONFIRM_TEXT.stop(row.name || row.id)))) return;
  loading.value = true;
  try {
    const res = await execute(row.taskInstanceId, "STOP");
    if (!res) return;
    if (Number(res.code) === 200) {
      proxy.$modal.msgSuccess(isPythonTask(row) ? t("dpp.python.stopSubmitted") : "执行成功");
    } else {
      proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
    }
  } finally {
    setTimeout(() => {
      loading.value = false;
      handleQuery();
    }, 2000);
  }
};

let DataView = ref(false);
/** 运行实例接口 */
function handleDataView(row) {
  form.value = row;
  DataView.value = true;
}

const open = ref(false);
const loading = ref(false);
const executeLoading = reactive({});
const deleteLoading = reactive({});
const isStarting = (row) =>
  executeLoading[row.id] === "starting" ||
  ["starting", "waiting"].includes(row.currentStatus);
const isRunning = (row) => row.currentStatus === "running";
const canViewLog = (row) =>
  executeLoading[row.id] !== "starting" && Boolean(row.taskInstanceId);
const ids = ref([]);
const router = useRouter();

const form = ref({
  id: "",
  code: "",
  taskType: "",
  name: "name",
  version: "",
  componentType: "",
  type: "3",
  taskConfig: {
    name: "",
    catCode: "",
    personCharge: "",
    contactNumber: "",
    releaseState: "0",
    description: "",
  },
  taskParams: {
    sqlType: "1",
    type: "",
    sql: "",
    typaCode: "DM",
    localParams: [],
    datasources: {
      datasourceId: "",
      datasourceType: "",
      dbname: "",
    },
  },
});
const rules = ref({});

const tableRef = ref(null);
// 运行中任务轮询刷新: 与实时集成页同一口径, 启动中/运行中的行定时更新当前页
const listPolling = useSyncListPolling(
  listWrapper,
  (row) => isStarting(row) || isRunning(row),
  () => tableRef.value?.getList()
);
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
        icon: (row) => getTaskInfoIcon(row),
        title: "name",
        desc: "description",
        // 任务名称与“配置任务”使用同一编辑入口，确保顶部按钮和脚本编辑状态一致。
        click: (row) => routeTo("/dpp/developTask/batch/edit", row),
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
        "点击状态标签，任务运行中可查看实时日志，运行结束可查看最新日志。",
      showHeaderTooltip: true,
    },
    {
      label: "运行控制",
      prop: "status",
      width: 150,
      slot: "releaseState",
      align: "left",
    },
    {
      label: "策略与调度",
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
      slot: "createBy",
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
      align: "center",
      fixed: "right",
      slot: "action",
      width: 240,
    },
  ],
  func: listPolling.loadList,
  events: {
    // 列表加载后按行状态启停轮询
    onDataLoaded: listPolling.onDataLoaded,
  },
  params: {
    catCode: null,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    currentStatus: null,
    executeTime: [],
    processType: "BATCH",
  },
});

const searchStore = reactive({
  items: [
    {
      label: "任务名称",
      prop: "name",
      align: "left",
      component: { is: "input", placeholder: "请输入任务名称" },
    },
    {
      label: "任务状态",
      prop: "status",
      component: {
        is: "select",
        placeholder: "请选择任务状态",
        options: dpp_etl_task_status,
      },
    },
    {
      label: "执行状态",
      prop: "currentStatus",
      component: {
        is: "select",
        placeholder: "请选择执行状态",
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
      prop: "executeTime",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
    // {
    //   label: "数据连接类型",
    //   prop: "datasourceType",
    //   component: {
    //     is: "select",
    //     placeholder: "请选择数据连接类型",
    //     options: typaOptions,
    //   },
    // },
  ],
});

function listWrapper(params) {
  const p = { ...params };
  p.projectId = userStore.projectId;
  p.projectCode = userStore.projectCode;
  p.type = "3";
  p.processType = "BATCH";
  if (p.executeTime && p.executeTime.length === 2) {
    p.startTime = `${p.executeTime[0]} 00:00:00`;
    p.endTime = `${p.executeTime[1]} 23:59:59`;
  }
  delete p.executeTime;
  return listDppEtlTask(p);
}

const statsCards = ref([
  {
    name: "运行中任务",
    value: 0,
    unit: "次",
    iconSrc: runningTaskIcon,
    type: "running",
    tip: "当前正在运行的离线数据开发任务数，按任务去重",
  },
  {
    name: "今日异常",
    value: 0,
    unit: "次",
    iconSrc: todayErrorTaskIcon,
    type: "failed",
    tip: "今日执行失败的离线数据开发实例数",
  },
  {
    name: "今日执行",
    value: 0,
    unit: "次",
    iconSrc: todayExecutionIcon,
    type: "",
    tip: "今日产生的离线数据开发实例数",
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
const statsTime = ref("");
const statsLoading = ref(false);
const selectedStatsIndex = ref(-1);
const taskLogDialogRef = ref(null);
const taskLogTitle = ref("查看日志");

async function loadStatistics() {
  if (!hasProjectContext()) return;

  statsLoading.value = true;
  try {
    const response = await getEtlTaskStatistics({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      taskType: "3",
      processType: "BATCH",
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
  tableStore.params.currentStatus = statsCards.value[index]?.type || null;
  if (index === 0) {
    tableStore.params.executeTime = [];
  } else {
    const today = proxy.parseTime(new Date(), "{y}-{m}-{d}");
    tableStore.params.executeTime = [today, today];
  }
  getList();
}

function openTaskLogDialog(row) {
  if (!canViewLog(row)) {
    proxy.$modal.msgWarning("暂无最近执行日志");
    return;
  }
  taskLogTitle.value = isRunning(row) ? "运行日志" : "查看日志";
  taskLogDialogRef.value?.open(row.taskInstanceId, { data: { ...row } });
}

function hasProjectContext() {
  return !!userStore.projectId && !!userStore.projectCode;
}

// 项目上下文初始化完成后再加载，避免请求遗漏必填的 projectId。
watch(
  () => [userStore.projectId, userStore.projectCode],
  ([projectId, projectCode]) => {
    if (!projectId || !projectCode) return;
    handleQuery();
    getDeptTree();
  },
  { immediate: true } // `immediate` 为 true 表示页面加载时也会立即执行一次 watch
);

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

/** 搜索按钮操作 */
function handleQuery() {
  if (!hasProjectContext()) return;

  getList();
  loadStatistics();
}
const DeptTreeRef = ref(null);
/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = "";
  tableStore.params.currentStatus = null;
  tableStore.params.executeTime = [];
  selectedStatsIndex.value = -1;
  handleQuery();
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
const batchDisabled = computed(() =>
  batchUpdating.value || selectedRows.value.some(isStatusLoading)
);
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
    update: async (row) => {
      const response = await updateReleaseJobTask({
        id: row.id,
        releaseState,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      if (response?.code !== 200) throw new Error(t("common.message.msgOpFailed"));
      // 批量操作逐行解锁，先同步当前行的开关状态。
      row.status = releaseState;
    },
    entityName: "离线脚本任务",
    unit: "个",
    loading: batchUpdating,
    loadingIds: statusLoadingIds,
    onDone: () => handleQuery(),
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
const isManualPython = (row) => String(row.runMode) === "2" && isPythonTask(row);
const cannotToggleSchedule = (row) =>
  isStatusLoading(row) || !isTaskOnline(row) || (isManualPython(row) && !isScheduleOn(row));
const canBatchStartSchedule = computed(() =>
  selectedRows.value.some((row) => !isScheduleOn(row) && !cannotToggleSchedule(row))
);
const canBatchStopSchedule = computed(() =>
  selectedRows.value.some((row) => isScheduleOn(row) && !cannotToggleSchedule(row))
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
    entityName: "离线脚本任务",
    unit: "个",
    blocked: cannotToggleSchedule,
    blockedReason: schedulerState === "1" ? t("dpp.python.scheduleBlocked") : "未上线",
    loading: batchUpdating,
    onDone: () => handleQuery(),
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
    onSuccess: () => handleQuery(),
  });
}

/** 删除按钮操作 */
async function handleDelete(row) {
  const _ids = row.id || ids.value;
  if (!(await confirmAction(CONFIRM_TEXT.remove(row.name || _ids)))) return;
  deleteLoading[row.id] = true;
  try {
    await delDppEtlTask(_ids);
    getList();
    proxy.$modal.msgSuccess("删除成功");
  } catch {
    // 请求拦截器已统一提示错误
  } finally {
    deleteLoading[row.id] = false;
  }
}

function routeTo(link, row) {
  if (isStatusLoading(row)) return;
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

usePageRefresh("developTask", () => getList());
</script>
<style lang="scss" src="@/styles/common/table-style-optimized.scss"></style>
<style scoped lang="scss">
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

:deep(.schedule-cron-dialog .el-dialog__body) {
  height: auto;
  overflow: visible;
}

:global(body .el-dialog.schedule-cron-dialog .el-dialog__footer) {
  padding: 15px var(--qt-space-5) !important;
}

.schedule-cron-footer {
  display: flex;
  justify-content: flex-end;
  text-align: right;
}

.schedule-cron-footer :deep(.el-button) {
  --el-border-radius-base: 2px;
  border-top-left-radius: var(--qt-radius-small) !important;
  border-top-right-radius: var(--qt-radius-small) !important;
  border-bottom-right-radius: var(--qt-radius-small) !important;
  border-bottom-left-radius: var(--qt-radius-small) !important;
}
</style>
