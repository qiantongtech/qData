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
      :data="nodeData"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: dpp_etl_task_status,
      }"
      :items="detailItems"
    />
    <div class="pagecont-bottom" v-loading="loading">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane label="作业详情" name="graph" key="graph">
          <GraphPane :graphData="graphData" :sqlContent="form?.sql || ''" />
        </el-tab-pane>
        <el-tab-pane label="详细信息" name="info" key="info">
          <info :dppEtlTaskDetail="nodeData" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { etlTask } from "@/api/dpp/task/index.js";
import GraphPane from "./graphPane.vue";
import { useRoute } from "vue-router";
import info from "./info.vue";
import {
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";

const { proxy } = getCurrentInstance();
const { dpp_etl_task_status, dpp_etl_task_execution_type } = proxy.useDict(
  "dpp_etl_task_status",
  "dpp_etl_task_execution_type"
);
const showSearch = ref(true);
const route = useRoute();
let loading = ref(false);
const activeName = ref("graph");
let form = ref(null);
// 执行策略：沿用字典文案，统一以标签形式展示（字典默认 listClass 为 default，会退化成纯文本）
const executionTypeOptions = computed(() =>
  (dpp_etl_task_execution_type.value || []).map((item) => ({
    ...item,
    elTagType: "primary",
    elTagClass: "",
  }))
);
// 调度状态：开启/关闭，用标签区分
const schedulerStateOptions = [
  { label: "关闭", value: "0", elTagType: "info" },
  { label: "开启", value: "1", elTagType: "success" },
];
const detailItems = computed(() => [
  { label: "任务类目", key: "catName" },
  {
    label: "执行策略",
    key: "executionType",
    dictOptions: executionTypeOptions.value,
  },
  {
    label: "调度状态",
    key: "schedulerState",
    dictOptions: schedulerStateOptions,
  },
]);
let nodeData = ref({});
let graphData = ref({});
function getDppEtlTaskDetailById() {
  loading.value = true;
  etlTask(route.query.id)
    .then((response) => {
      nodeData.value = {
        ...response.data,
        ...response.data.taskConfig,
        draftJson: response.data.draftJson,
        status: response.data.status,
        typaCode: response.data.draftJson
          ? JSON.parse(response.data.draftJson).typaCode
          : "",
        ...(response.data.taskDefinitionList &&
        response.data.taskDefinitionList[0] &&
        response.data.taskDefinitionList[0].taskParams
          ? response.data.taskDefinitionList[0].taskParams
          : {}),
      };
      form.value = {
        ...response.data,
      };
      if (response.data.taskDefinitionList.length == 0) {
        let sql = JSON.parse(response.data.draftJson);
        form.value.sql = sql.sqlData.content;
      } else {
        form.value.sql = response.data.taskDefinitionList[0].taskParams.sql;
      }
      graphData.value = response.data;
    })
    .finally(() => {
      loading.value = false;
    });
}

watch(
  () => route.query.id,
  (newId) => {
    getDppEtlTaskDetailById(newId);
  },
  { immediate: true }
);
</script>

<style lang="less" scoped>
.pagecont-bottom {
  min-height: calc(100vh - 340px) !important;
}
</style>
