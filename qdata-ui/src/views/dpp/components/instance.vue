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
    v-model="visibleDialog"
    draggable
    class="medium-dialog"
    :title="title"
    destroy-on-close
    width="1200px"
  >
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #taskInstanceName="scope">
        {{ scope.row.name || "-" }}
      </template>
      <template #commandType="scope">
        <qt-dict-tag
          :options="dpp_etl_task_instance_command_type"
          :value="scope.row.commandType.trim()"
        />
      </template>
      <template #status="scope">
        <qt-dict-tag
          :options="dpp_etl_node_instance"
          :value="scope.row.status.trim()"
        />
      </template>
      <template #startTime="scope">
        <span>{{
          parseTime(scope.row.startTime, "{y}-{m}-{d} {h}:{i}") || "-"
        }}</span>
      </template>
      <template #endTime="scope">
        <span>{{
          parseTime(scope.row.endTime, "{y}-{m}-{d} {h}:{i}") || "-"
        }}</span>
      </template>
      <template #extractionCount> - </template>
      <template #writeCount> - </template>
      <template #personChargeName="scope">
        {{ scope.row.personChargeName || "-" }}
      </template>
      <template #handle="{ row }">
        <el-button
          link
          type="primary"
          icon="View"
          :loading="logLoading[row.id]"
          @click="logDetailCatList(row)"
          >查看日志</el-button
        >
        <el-button
          link
          type="warning"
          :loading="downloadLoading[row.id]"
          @click="handleExport(row)"
          icon="Download"
          @mousedown="(e) => e.preventDefault()"
        >
          下载日志
        </el-button>
      </template>
    </qt-table>
    <template #footer>
      <div style="text-align: right">
        <el-button @click="visibleDialog = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
  <!-- Scheduling log details -->
  <el-dialog
    title="查看日志"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <div v-html="formattedText"></div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="open = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
  <TaskLogDialog ref="logDialogRef" />
</template>

<script setup>
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  reactive,
  getCurrentInstance,
} from "vue";
import { listDppEtlTaskInstance } from "@/api/dpp/instance/job";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import {
  getRunTaskInstance,
  getLogByTaskInstanceId,
} from "@/api/dpp/task/index.js";
import request from "@/utils/request";

const { proxy } = getCurrentInstance();
const { dpp_etl_node_instance } = proxy.useDict("dpp_etl_node_instance");

const logLoading = reactive({});
const downloadLoading = reactive({});
const { dpp_etl_node_type, dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_node_type",
  "dpp_etl_task_instance_command_type"
);
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  taskType: { type: Number, default: 1 },
  data: { type: Object, default: () => ({}) },
});

const open = ref(false);
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      rowKey: "id",
      height: "580px",
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 150, sortable: true },
    {
      label: "任务名称",
      prop: "name",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "执行类型",
      prop: "commandType",
      width: 100,
      slot: "commandType",
    },
    { label: "执行状态", prop: "status", width: 100, slot: "status" },
    {
      label: "开始时间",
      prop: "startTime",
      width: 160,
      sortable: true,
      date: true,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "结束时间",
      prop: "endTime",
      width: 160,
      sortable: true,
      date: true,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "抽取量",
      prop: "extractionCount",
      width: 80,
    },
    { label: "写入量", prop: "writeCount", width: 80 },
    {
      label: "责任人",
      prop: "personChargeName",
      width: 120,
    },
    { label: "操作", width: 200, fixed: "right", slot: "handle" },
  ],
  func: listDppEtlTaskInstance,
  params: {
    nodeId: undefined,
    taskId: undefined,
  },
});

const formattedText = computed(() => {
  return msg.value ? msg.value.replace(/\n/g, "<br>") : ""; // Replace newlines with <br> tags
});

/** Export button action */
async function handleExport(row) {
  downloadLoading[row.id] = true;
  try {
    proxy.download(
      "/dpp/etlTaskInstance/downloadLog",
      {
        taskInstanceId: row.id,
      },
      `${row.name}.log`
    );
  } finally {
    setTimeout(() => {
      downloadLoading[row.id] = false;
    }, 1000);
  }
}

let msg = ref();
async function logDetailCatList(row) {
  logLoading[row.id] = true;
  try {
    msg.value = {};
    const response = await getLogByTaskInstanceId({ taskInstanceId: row.id });
    msg.value = response.data.log;
    open.value = true;
  } finally {
    logLoading[row.id] = false;
  }
}

const emit = defineEmits(["update:visible", "confirm"]);

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      tableStore.params.taskId = props.data.id;
      tableStore.params.taskType = props.taskType;
      // Wait for table to be mounted or refreshed
      setTimeout(() => {
        tableRef.value?.getList();
      }, 0);
    }
  }
);

// Computed property handling v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});
</script>
