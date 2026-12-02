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
    :title="effectiveTitle"
    destroy-on-close
  >
    <el-table stripe height="580px" v-loading="loading" :data="jobLogList">
      <el-table-column
        width="150"
        :label="td('dpp.instance.integratioTask.id', 'No.')"
        align="left"
        prop="id"
      />
      <el-table-column
        :show-overflow-tooltip="{ effect: 'light' }"
        :label="td('dpp.instance.integratioTask.taskInstanceName', 'Task Instance Name')"
        align="left"
        width="300"
        prop="taskInstanceName"
      >
        <template #default="scope">
          {{ scope.row.name || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        width="100"
        :label="td('dpp.instance.integratioTask.executionType', 'Execution Type')"
        align="left"
        prop="commandType"
      >
        <template #default="scope">
          <dict-tag
            :options="dpp_etl_task_instance_command_type"
            :value="scope.row.commandType.trim()"
          />
        </template>
      </el-table-column>
      <el-table-column
        width="100"
        :label="td('dpp.instance.integratioTask.executionStatus', 'Execution Status')"
        align="left"
        prop="status"
      >
        <template #default="scope">
          <dict-tag
            :options="dpp_etl_node_instance"
            :value="scope.row.status.trim()"
          />
        </template>
      </el-table-column>
      <el-table-column
        width="160"
        :label="td('dpp.instance.integratioTask.startTime', 'Start Time')"
        align="left"
        prop="startTime"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          <span>{{
            parseTime(scope.row.startTime, "{y}-{m}-{d} {h}:{i}") || "-"
          }}</span>
        </template>
      </el-table-column>
      <el-table-column
        width="160"
        :label="td('dpp.instance.integratioTask.endTime', 'End Time')"
        align="left"
        prop="endTime"
        :show-overflow-tooltip="{ effect: 'light' }"
      >
        <template #default="scope">
          <span>{{
            parseTime(scope.row.endTime, "{y}-{m}-{d} {h}:{i}") || "-"
          }}</span>
        </template>
      </el-table-column>

      <el-table-column
        :label="td('dpp.instance.integratioTask.extractionCount', 'Extraction Count')"
        align="left"
        prop="extractionCount"
        width="80"
      >
        <template #default="scope">
          {{ "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('dpp.instance.integratioTask.writeCount', 'Write Count')"
        align="left"
        prop="writeCount"
        width="80"
      >
        <template #default="scope">
          {{ "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('dpp.instance.integratioTask.responsiblePerson', 'Responsible Person')"
        align="left"
        prop="personChargeName"
        width="80"
      >
        <template #default="scope">
          {{ scope.row.personChargeName || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('common.texts.operation', 'Operation')"
        align="center"
        class-name="small-padding fixed-width"
        fixed="right"
        width="200"
      >
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="View"
            @click="logDetailCatList(scope.row)"
            >{{
              td("dpp.instance.integratioTask.detail", "Detail")
            }}</el-button
          >
          <el-button
            link
            type="warning"
            @click="handleExport(scope.row)"
            icon="Download"
            @mousedown="(e) => e.preventDefault()"
          >
            {{ td("dpp.instance.integratioTask.downloadLog", "Download Log") }}
          </el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <p>{{ td("common.noData") }}</p>
        </div>
      </template>
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
    <template #footer>
      <div style="text-align: right">
        <el-button @click="visibleDialog = false">{{
          td("common.button.close", "Close")
        }}</el-button>
      </div>
    </template>
  </el-dialog>
  <!-- Scheduling log details -->
  <el-dialog
    :title="td('dpp.instance.integratioTask.detail', 'Detail')"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <div v-html="formattedText"></div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="open = false">{{
          td("common.button.close", "Close")
        }}</el-button>
      </div>
    </template>
  </el-dialog>
  <TaskLogDialog ref="logDialogRef" />
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, watch } from "vue";
import { listDppEtlTaskInstance } from "@/api/dpp/instance/job";
import TaskLogDialog from "@/views/dpp/components/taskLog.vue";
import {
  getRunTaskInstance,
  getLogByTaskInstanceId,
} from "@/api/dpp/task/index.js";
import request from "@/utils/request";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dpp_etl_node_instance } = proxy.useDict("dpp_etl_node_instance");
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
const effectiveTitle = computed(() => props.title || td('dpp.instance.formTitle'));
const open = ref(false);
let form = ref();
let queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  nodeId: undefined,
  taskId: undefined,
});
const formattedText = computed(() => {
  return msg.value ? msg.value.replace(/\n/g, "<br>") : ""; // Replace newlines with <br> tags
});
/** Export button action */
async function handleExport(row) {
  proxy.download(
    "/dpp/etlTaskInstance/downloadLog",
    {
      taskInstanceId: row.id,
    },
    `${row.name}.log`
  );
}
let msg = ref();
async function logDetailCatList(row) {
  msg.value = {};
  const response = await getLogByTaskInstanceId({ taskInstanceId: row.id });
  msg.value = response.data.log;
  open.value = true;
}
const logDialogRef = ref(null);

// Open the log pop-up window
// const logDetailCatList = (row) => {
//     logDialogRef.value.open(row.id);
// };
const total = ref(0);
const dateRange = ref([]);
let jobLogList = ref([]);
let loading = ref(false);
/** Query scheduling log list */
function getList() {
  loading.value = true;
  queryParams.value.taskId = props.data.id;
  queryParams.value.taskType = props.taskType;
  listDppEtlTaskInstance({
    ...queryParams.value,
  }).then((response) => {
    jobLogList.value = response.data.rows;
    console.log(
      "🚀 ~ listDppEtlTaskInstance ~ jobLogList.value:",
      jobLogList.value
    );
    total.value = response.data.total;
    loading.value = false;
  });
}
const emit = defineEmits(["update:visible", "confirm"]);

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      getList();
    } else {
      jobLogList.value = [];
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

// How to close a dialog box
const closeDialog = () => {
  emit("update:visible", false);
};

// How to save data
const saveData = () => {
  emit("confirm", localNode.value);
  emit("update:visible", false);
};
</script>
