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
    <div class="pagecont-top" v-show="showSearch" style="padding-bottom:15px">
      <div class="infotop">
        <div class="infotop-title mb15">
          <div class="task-item">
            <!-- square number -->
            <div class="task-id" style=" aspect-ratio: auto !important">
              {{ dppEtlTaskDetail.id || '-' }}
            </div>
            <!-- Name -->
            <div class="task-name">
              {{ dppEtlTaskDetail.names || '' }}
            </div>
          </div>
        </div>
        <el-row :gutter="2">
          <!-- <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ t('common.texts.number') }}</div>
              <div class="infotop-row-value">
                {{ dppEtlTaskDetail?.id || '-' }}
              </div>
            </div>
          </el-col> -->
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.taskInstanceName', 'Task Instance Name') }}</div>
              <div class="infotop-row-value">
                {{ dppEtlTaskDetail?.name || '-' }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('common.texts.createdTime', 'Created Time') }}</div>
              <div class="infotop-row-value">
                {{ parseTime(dppEtlTaskDetail.createTime, '{y}-{m}-{d} {h}:{i}') }}

              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.executionStatus', 'Execution Status') }}</div>
              <div class="infotop-row-value">
                <dict-tag :options="dpp_etl_node_instance" :value="dppEtlTaskDetail.status" />
              </div>
            </div>
          </el-col>
          <el-col :span="8" style="margin: 2px 0;">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('common.texts.createdBy', 'Created By') }}</div>
              <div class="infotop-row-value">
                {{ dppEtlTaskDetail?.createBy || '-' }}
              </div>
            </div>
          </el-col>
          <el-col :span="8" style="margin: 2px 0;">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.responsiblePerson', 'Responsible Person') }}</div>
              <div class="infotop-row-value">
                {{ dppEtlTaskDetail?.personChargeName || '-' }}
              </div>
            </div>
          </el-col>

          <el-col :span="8" style="margin: 2px 0;">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.executionType', 'Execution Type') }}</div>
              <div class="infotop-row-value">

                <dict-tag :options="dpp_etl_task_instance_command_type" :value="dppEtlTaskDetail.commandType" />

              </div>
            </div>
          </el-col>

          <el-col :span="8" style="margin: 2px 0;">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.startTime', 'Start Time') }}</div>
              <div class="infotop-row-value">
                {{
                  parseTime(
                    dppEtlTaskDetail.startTime,
                    "{y}-{m}-{d} {h}:{i}"
                  ) || "-"
                }}
              </div>
            </div>
          </el-col>

          <el-col :span="8" style="margin: 2px 0;">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">{{ td('dpp.instance.endTime', 'End Time') }}</div>
              <div class="infotop-row-value">
                {{
                  parseTime(
                    dppEtlTaskDetail.endTime,
                    "{y}-{m}-{d} {h}:{i}"
                  ) || "-"
                }}
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <div class="pagecont-bottom" v-loading="loading">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane :label="td('dpp.instance.taskFlow', 'Task Flow')" name="1" key="1">
          <processNode ref="compRef" />
        </el-tab-pane>
        <el-tab-pane :label="td('dpp.instance.taskLog', 'Task Log')" name="2" key="2">
          <instanceLog ref="compReftwo" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { useRoute } from "vue-router";
import processNode from "./processNode.vue";
import instanceLog from "./instanceLog.vue";
import { reactive, ref, toRefs, watch, getCurrentInstance } from "vue";
import { getLogByTaskInstanceId, getTaskInfo } from "@/api/dpp/task/etlTask";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dpp_etl_node_type, dpp_etl_task_instance_command_type, dpp_etl_node_instance } = proxy.useDict(
  "dpp_etl_node_type",
  "dpp_etl_task_instance_command_type",
  "dpp_etl_node_instance"
);
const activeName = ref("1");
const showSearch = ref(true);
const route = useRoute();
let loading = ref(false);
let compReftwo = ref(null);
const data = reactive({
  dppEtlTaskDetail: {},
  form: {}
});
const { dppEtlTaskDetail } = toRefs(data);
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
  if (!taskId) return
  const res = await getTaskInfo(taskId);
  dppEtlTaskDetail.value = { ...res.data.taskInstance, names: res.data.name };
  compRef.value?.updateFlow(res.data);

  return res.data;
};

let timer = null;

const fetchLog = async (taskId) => {
  if (!taskId || !polling.value) return;

  const res = await getLogByTaskInstanceId({ taskInstanceId: taskId });
  const { status, log, nodeInstanceList } = res.data;
  logContent.value = log;
  compRef.value?.updateGraphNode(nodeInstanceList);
  compReftwo.value?.updateLog(log);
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
.pagecont-bottom {
  min-height: calc(100vh - 350px) !important;
}
</style>
