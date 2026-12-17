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
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: dpp_etl_task_status,
      }"
      :items="detailItems"
    />

    <div class="pagecont-bottom" v-loading="loading">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="任务流程" name="1" key="1">
          <process ref="compRef" :dppEtlTaskDetail="dppEtlTaskDetail" />
        </el-tab-pane>
        <el-tab-pane label="详细信息" name="2" key="2">
          <info :dppEtlTaskDetail="dppEtlTaskDetail" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { etlTask } from "@/api/dpp/task/index.js";
import { useRoute } from "vue-router";
import process from "@/views/dpp/task/integratioTask/detail/process.vue";
import info from "@/views/dpp/task/integratioTask/detail/info.vue";
import {
  onDeactivated,
  reactive,
  ref,
  computed,
  toRefs,
  watch,
  getCurrentInstance,
} from "vue";

const { proxy } = getCurrentInstance();
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");
const activeName = ref("1");
const showSearch = ref(true);
const route = useRoute();
let loading = ref(false);
const data = reactive({
  dppEtlTaskDetail: {},
  form: {},
});
let compRef = ref(null);
const { dppEtlTaskDetail } = toRefs(data);
const detailItems = computed(() => [
  { label: "任务类目", key: "catName" },
  {
    label: "调度状态",
    key: "schedulerState",
    formatter: (val) => (String(val) === "0" ? "关闭" : "开启"),
  },
  { label: "责任人", key: "personChargeName" },
]);
function getDppEtlTaskDetailById(id) {
  if (!id) return;
  loading.value = true;
  etlTask(id).then((response) => {
    dppEtlTaskDetail.value = {
      ...response.data,
      ...JSON.parse(response.data.draftJson || "{}"),
      catName: response.data.catName,
    };
    compRef.value?.updateFlow(dppEtlTaskDetail.value);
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
onDeactivated(() => {
  activeName.value = "1";
  dppEtlTaskDetail.value = { taskConfig: {}, name: null };
});
const handleClick = (tab, event) => {
  console.log(tab, event);
};
</script>

<style lang="less" scoped>
.pagecont-bottom {
  min-height: calc(100vh - 340px) !important;
}
</style>
