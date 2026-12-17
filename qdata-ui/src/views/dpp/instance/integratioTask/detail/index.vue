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
    <QtDetailInfo
      :show="showSearch"
      :data="dppEtlTaskDetail"
      :header="{
        className: 'clearfixs no-square-id',
        idKey: 'id',
        nameKey: 'names',
        statusKey: 'status',
        statusOptions: dpp_etl_node_instance,
      }"
      :items="detailItems"
    />

    <div class="pagecont-bottom" v-loading="loading">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="任务流程" name="1" key="1">
          <processNode ref="compRef" />
        </el-tab-pane>
        <el-tab-pane label="任务日志" name="2" key="2">
          <instanceLog ref="compReftwo" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from "vue-router";
import processNode from "./processNode.vue";
import instanceLog from "./instanceLog.vue";
import {
  reactive,
  ref,
  toRefs,
  watch,
  getCurrentInstance,
  computed,
} from "vue";
import { getLogByTaskInstanceId, getTaskInfo } from "@/api/dpp/task/etlTask";

const { proxy } = getCurrentInstance();
const {
  dpp_etl_node_type,
  dpp_etl_task_instance_command_type,
  dpp_etl_node_instance,
} = proxy.useDict(
  "dpp_etl_node_type",
  "dpp_etl_task_instance_command_type",
  "dpp_etl_node_instance"
);
const router = useRouter();
const activeName = ref("1");
const showSearch = ref(true);
const route = useRoute();
let loading = ref(false);
let compReftwo = ref(null);
const data = reactive({
  dppEtlTaskDetail: {},
  form: {},
});
const { dppEtlTaskDetail } = toRefs(data);
const detailItems = computed(() => [
  { label: "任务实例名称", key: "name" },
  { label: "创建时间", key: "createTime", type: "time" },
  { label: "创建人", key: "createBy" },
  { label: "责任人", key: "personChargeName" },
  {
    label: "执行类型",
    key: "commandType",
    dictOptions: dpp_etl_task_instance_command_type,
  },
  { label: "开始时间", key: "startTime", type: "time" },
  { label: "结束时间", key: "endTime", type: "time" },
]);
// function getTask(id) {
//   if (!id) return;
//   loading.value = true;
//   dppEtlTask(id).then(response => {
//     dppEtlTaskDetail.value = {
//       ...response.data,
//       ...JSON.parse(response.data.draftJson || "{}"),
//       catName: response.data.catName
//     };
//     loading.value = false;

//   });
// }
let compRef = ref(null);
let logContent = ref("");
let polling = ref(false);
const getTask = async (taskId) => {
  if (!taskId) return;
  const res = await getTaskInfo(taskId);
  dppEtlTaskDetail.value = { ...res.data.taskInstance, names: res.data.name };
  compRef.value?.updateFlow(res.data);

  return res.data;
};

let timer = null;

const fetchLog = async (taskId) => {
  if (!taskId || !polling.value) return;

  const res = await getLogByTaskInstanceId({ taskInstanceId: taskId });
  const { status, log, nodeInstanceList, logList } = res.data;
  logContent.value = log;
  compRef.value?.updateGraphNode(nodeInstanceList);
  compReftwo.value?.updateLog(logList);
  const s = Number(status);
  if ([5, 6, 7].includes(s)) {
    polling.value = false;
    return;
  }
  if (polling.value) {
    timer = setTimeout(() => {
      if (!polling.value) return;
      fetchLog(taskId);
    }, 3000);
  }
};
watch(
  () => route.query.id,
  async (newId) => {
    const taskData = await getTask(newId);
    polling.value = true;
    fetchLog(newId);
  },
  { immediate: true }
);

// Cleanup function
const clearPolling = () => {
  polling.value = false;
  if (timer) {
    clearTimeout(timer);
    timer = null;
  }
};
onUnmounted(clearPolling);
onDeactivated(() => {
  clearPolling();
  dppEtlTaskDetail.value = { taskConfig: {}, name: null };
  logContent.value = "";
  activeName.value = "1";
});
const handleClick = (tab, event) => {
  console.log(tab, event);
};
</script>

<style lang="less" scoped>
</style>
