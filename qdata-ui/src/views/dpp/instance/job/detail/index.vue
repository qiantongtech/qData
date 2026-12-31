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
  <div class="app-container" v-loading="loading">
    <template v-if="detail">
      <QtDetailInfo
        :show="true"
        mode="free"
        :data="info"
        :header="{ idKey: 'index', nameKey: 'name' }"
        :items="items"
      >
        <template v-for="slot in ['header-status', 'status']" :key="slot" #[slot]>
          <StatusTag v-if="isKnownStatus(info)" :status="info.currentStatus" />
          <qt-dict-tag v-else type="info">{{ statusLabel(info) }}</qt-dict-tag>
        </template>
        <template #command>
          <qt-dict-tag
            v-if="info.commandType != null"
            :options="dpp_etl_task_instance_command_type"
            :value="String(info.commandType).trim()"
          />
          <span v-else>-</span>
        </template>
      </QtDetailInfo>
      <div class="pagecont-bottom">
        <el-tabs v-model="tab">
          <el-tab-pane name="graph" :label="label('workflow')">
            <GraphPane
              v-if="dag.taskDefinitionList.length"
              instance
              :graphData="dag"
              @node-click="openLog"
              @refresh="loadDetail()"
            />
            <el-empty v-else :description="label('empty')" :image-size="80" />
          </el-tab-pane>
          <el-tab-pane lazy name="nodes" :label="label('nodes')">
            <qt-wrap
              :columns="columns"
              :tableRef="wrapTableRef"
              :config="{ fullContent: false, actions: { table: { search: false } } }"
            >
              <template #actions-data>
                <QtGuideTipPanel type="plain" :title="label('tip')" />
              </template>
              <qt-table ref="tableRef" :columns="columns" :config="tableConfig" :func="loadNodes">
                <template #nodeIcon="{ row }">
                  <el-tooltip v-if="row.icon" :content="nodeTypeLabel(row)" effect="light" placement="top">
                    <img class="info-icon" :src="row.icon" alt="" />
                  </el-tooltip>
                </template>
                <template #nodeSummary="{ row }">
                  <DatasourceLink
                    v-if="['1', '2', '5'].includes(row.taskType)"
                    :source-type="row.sourceType"
                    :source-label="row.sourceLabel"
                    :target-type="row.sinkType"
                    :target-label="row.sinkLabel"
                  />
                  <div v-else class="desc-text" :title="row.description">{{ row.description || "-" }}</div>
                </template>
                <template #release="{ row }">
                  <qt-dict-tag v-if="row.releaseState" dict="dpp_etl_task_status" :value="row.releaseState" size="small" />
                  <span v-else>-</span>
                </template>
                <template #runTime="{ row }">
                  <div class="flex-column flex-column-gap">
                    <span class="text-ellipsis">{{ formatTime(row.startTime) }}</span>
                    <span class="text-ellipsis">{{ formatTime(row.endTime) }}</span>
                  </div>
                </template>
                <template #result="{ row }">
                  <LastRunInfo
                    v-if="isKnownStatus(row)"
                    :row="row"
                    :status="row.currentStatus"
                    :duration-text="nodeDuration(row)"
                    :clickable="row.logAvailable"
                    @click="openLog(row)"
                  />
                  <qt-dict-tag
                    v-else
                    type="info"
                    size="small"
                    :class="{ 'cursor-pointer': row.logAvailable }"
                    @click="openLog(row)"
                  >
                    {{ statusLabel(row) }}
                  </qt-dict-tag>
                </template>
                <template #action="{ row }">
                  <el-button type="primary" link icon="Document" :disabled="!row.logAvailable" @click="openLog(row)">
                    {{ t("dpp.jobList.openLog") }}
                  </el-button>
                </template>
              </qt-table>
            </qt-wrap>
          </el-tab-pane>
        </el-tabs>
      </div>
      <!-- 全屏时弹窗需挂在画布内，普通模式沿用原位置。 -->
      <Teleport :to="logTarget || 'body'" :disabled="!logTarget">
        <TaskLogDialog ref="dialog" v-bind="logOptions" />
      </Teleport>
    </template>
    <el-empty v-else-if="!loading" :description="label('failedLoad')">
      <el-button type="primary" @click="loadDetail()">{{ label("refresh") }}</el-button>
    </el-empty>
  </div>
</template>

<script setup name="jobInstanceDetail">
import { ref, shallowRef, computed, getCurrentInstance, watch, onBeforeUnmount, onActivated, onDeactivated, nextTick } from "vue";
import { useRoute } from "vue-router";
import { useI18n } from "vue-i18n";
import { getJobInstanceDetail, getJobLogByTaskInstanceId } from "@/api/dpp/instance/job";
import { logDetailCat } from "@/api/dpp/instance/integratio";
import { formatDuration } from "@/utils";
import { syncRunStatus } from "@/utils/dpp/model";
import { PollTimer } from "@/utils/poll";
import useUserStore from "@/store/system/user";
import GraphPane from "@/views/dpp/job/detail/graphPane.vue";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import LastRunInfo from "@/views/dpp/task/components/lastRunInfo.vue";
import DatasourceLink from "@/components/QtDatasource/DatasourceLink.vue";
import { getScriptTypeIcon } from "@/views/dpp/task/developTask/taskIcon";
import integrationIcon from "@/assets/modules/da/icons/asset/lineage/DataIntegrationTask.svg";
import databaseIcon from "@/assets/modules/da/icons/asset/lineage/all-db-sync-icon.svg";

const { proxy } = getCurrentInstance();
const { t } = useI18n();
const label = (key) => t("dpp.jobDag." + key);
const { dpp_etl_task_instance_command_type, dpp_task_current_status, dpp_script_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type",
  "dpp_task_current_status",
  "dpp_script_type"
);
const route = useRoute();
const user = useUserStore();
const detail = ref(null);
const loading = ref(false);
const tab = ref("graph");
const tableRef = ref(null);
const tableConfig = { autoPagination: true, table: { stripe: true, rowKey: "nodeCode" } };
// 翻页读取当前实例快照，工具栏刷新才请求详情。
const wrapTableRef = { getList: () => loadDetail() };
const dialog = ref(null);
const logTarget = shallowRef(null);
const logOptions = ref({});
const info = computed(() => ({
  ...detail.value?.basicInfo,
  index: route.query.index ?? detail.value?.basicInfo?.id,
}));
const rows = computed(() => (detail.value?.taskNodeList || []).map((row) => ({
  ...row,
  icon: nodeIcon(row),
  releaseState: releaseState(row),
})));
const loadNodes = async () => ({ data: rows.value });
watch(rows, () => tableRef.value?.getList());

function formatTime(time) {
  return time && time !== "-" ? proxy.parseTime(time, "{y}-{m}-{d} {h}:{i}:{s}") || "-" : "-";
}
const items = computed(() => [
  { label: t("dpp.jobList.cat"), formatter: (_, data) => data.catPath || data.catName || "-" },
  { label: t("dpp.jobList.command"), slot: "command" },
  { label: t("dpp.jobList.status"), slot: "status" },
  { label: t("dpp.jobList.creator"), key: "createBy" },
  { label: label("start"), key: "startTime", formatter: formatTime },
  { label: label("duration"), key: "duration" },
]);
const columns = computed(() => [
  {
    label: t("dpp.integration.nodeName"),
    prop: "nodeName",
    minWidth: 300,
    align: "left",
    info: { iconSlot: "nodeIcon", title: "nodeName" },
    slot: "nodeSummary",
    showOverflowTooltip: false,
  },
  { label: label("release"), prop: "releaseState", slot: "release", width: 100, align: "left" },
  { label: t("dpp.jobList.cat"), prop: "catName", width: 120, align: "left" },
  { label: label("runTime"), prop: "startTime", slot: "runTime", width: 180, align: "left" },
  { label: label("result"), prop: "currentStatus", slot: "result", width: 180, align: "left" },
  {
    label: label("owner"),
    width: 130,
    align: "left",
    list: [{ prop: "personChargeName", class: "person-charge-ellipsis" }, { prop: "contactNumber" }],
  },
  {
    label: t("dpp.jobList.creator"),
    width: 130,
    align: "left",
    list: [{ prop: "createBy", class: "person-charge-ellipsis" }, { prop: "createUserContactNumber" }],
  },
  { label: t("dpp.jobList.created"), prop: "createTime", date: true, width: 150, align: "left" },
  { label: t("dpp.jobList.actions"), slot: "action", fixed: "right", width: 110, align: "center" },
]);

function isKnownStatus(row) {
  return dpp_task_current_status.value.some((item) => item.value === row.currentStatus);
}

function statusLabel(row) {
  const key = { notExecuted: "idle", disabled: "disabled", unknown: "unknown", waiting: "waiting" }[row.currentStatus];
  return key ? label(key) : row.currentStatusName || row.currentStatus || "-";
}

function nodeDuration(row) {
  const duration = row.duration || formatDuration(row.durationSeconds);
  return duration === "-" ? "" : duration;
}

// 旧版脚本节点用 -3 / -2 表示已上线 / 未上线。执行状态 status 不能替代上线状态。
function releaseState(row) {
  const value = String(row.releaseState ?? "").trim();
  if (!value && typeof row.enabled === "boolean") return row.enabled ? "1" : "0";
  return { "-3": "1", "-2": "0", true: "1", false: "0" }[value] ?? value;
}

function nodeTypeLabel(row) {
  const type = row.taskParams?.type || row.taskType;
  if (type === "3" && row.scriptType) {
    return dpp_script_type.value.find((item) => String(item.value) === row.scriptType)?.label || row.taskTypeName;
  }
  const key = {
    1: "batchSync", 2: "liveSync", 3: "development", 4: "jobType", 5: "database",
  }[type];
  return key ? label(key) : row.taskTypeName || type || label("node");
}

function nodeIcon(row) {
  const type = String(row.taskType);
  if (type === "1" || type === "2") return integrationIcon;
  if (type === "5") return databaseIcon;
  if (type === "3") return getScriptTypeIcon(row.scriptType);
  if (type === "SHELL") return getScriptTypeIcon("6");
  return "";
}

const dag = computed(() => ({
  ...detail.value?.dag,
  taskDefinitionList: (detail.value?.dag?.taskDefinitionList || []).map((task) => ({
    ...task,
    instance: true,
    releaseState: releaseState(task),
    typeLabel: nodeTypeLabel(task),
    runStatus: isKnownStatus(task) ? task.currentStatus : "idle",
  })),
}));

// 原生节点和子任务使用不同的日志接口，两个实例表的主键可能相同。
async function nodeLog(id) {
  const res = await logDetailCat(id);
  const node = rows.value.find((row) => row.nodeInstanceId === id);
  return { data: { ...node, taskName: node?.nodeName, log: res.data ?? res.msg } };
}

async function openLog(node) {
  const id = node.subTaskInstanceId || node.nodeInstanceId;
  if (!id) return;
  logTarget.value = document.fullscreenElement;
  const title = node.currentStatus === "running" ? label("log") : t("dpp.jobList.openLog");
  if (node.subTaskInstanceId) {
    const context = { jobInstanceId: info.value.id, nodeInstanceId: node.nodeInstanceId };
    logOptions.value = {
      title,
      logApi: (taskInstanceId) => getJobLogByTaskInstanceId({ ...context, taskInstanceId }),
      downloadUrl: `/dpp/etlTaskInstance/downloadJobLog?${new URLSearchParams(context)}`,
    };
  } else {
    logOptions.value = {
      title,
      logApi: nodeLog,
      downloadUrl: "/dpp/etlNodeInstance/downloadLog",
      downloadParam: "nodeInstanceId",
    };
  }
  await nextTick();
  dialog.value?.open(id, {
    mode: "task",
    data: {
      id,
      name: node.name || node.nodeName,
      startTime: node.startTime,
      duration: node.duration,
      currentStatus: node.currentStatus,
      statusName: node.currentStatusName,
    },
  });
}

const timer = new PollTimer(() => loadDetail(true));
let revision = 0;
let pending = false;
async function loadDetail(silent = false) {
  const id = route.query.id;
  if (pending || !/^\d+$/.test(id)) return;
  const current = revision;
  pending = true;
  loading.value = !silent;
  try {
    const { data } = await getJobInstanceDetail(id, silent);
    if (current !== revision) return;
    detail.value = data || null;
    timer.toggle([info.value], (row) => ["starting", "running"].includes(syncRunStatus(row)));
  } catch (error) {
    if (current !== revision) return;
    // 临时网络异常保留上次快照和轮询。登录失效、无权限或实例不存在时停止。
    if (!silent || typeof error === "string" || [401, 403, 404].includes(error?.response?.status)) {
      timer.stop();
      detail.value = null;
    }
  } finally {
    if (current === revision) {
      pending = false;
      loading.value = false;
    }
  }
}

function clearDetail() {
  revision++;
  timer.stop();
  detail.value = null;
  logTarget.value = null;
  pending = false;
  loading.value = false;
  tab.value = "graph";
}

watch(
  () => route.path === "/dpp/instance/job/detail" && route.query.id,
  (id) => {
    clearDetail();
    if (id) loadDetail();
  },
  { immediate: true }
);
watch(() => user.projectCode, (code, previous) => {
  if (previous && code !== previous && route.path === "/dpp/instance/job/detail") {
    clearDetail();
    proxy.$router.replace("/dpp/instance/job");
  }
});
onActivated(() => {
  if (route.path === "/dpp/instance/job/detail" && !detail.value && !pending) loadDetail();
});
onDeactivated(clearDetail);
onBeforeUnmount(clearDetail);
</script>
