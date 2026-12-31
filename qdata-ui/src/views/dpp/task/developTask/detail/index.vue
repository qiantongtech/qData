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
    <DetailInfo
      :show="showSearch"
      :data="nodeData"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: dpp_etl_task_status,
      }"
      :items="detailItems"
    >
      <template #datasourceType="{ row }">
        <el-tag v-if="isPython" size="small">Python</el-tag>
        <el-tag
          v-else
          :type="
            getDatasourceTagType(
              nodeData?.taskDefinitionList?.[0]?.taskParams?.typaCode
            )
          "
          size="small"
        >
          {{ nodeData?.taskDefinitionList?.[0]?.taskParams?.typaCode }}
        </el-tag>
      </template>
    </DetailInfo>
    <div class="pagecont-bottom" v-loading="loading">
      <ShellDetails v-if="String(nodeData.typaCode) === '6'" :task="nodeData" readonly />
      <el-tabs v-else v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="开发详情" name="1" key="1">
          <instanceLog ref="compReftwo" :language="isPython ? 'python' : 'javalog'" />
        </el-tab-pane>
        <el-tab-pane label="详细信息" name="2" key="2">
          <info :dppEtlTaskDetail="nodeData" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import {
  onDeactivated,
  reactive,
  ref,
  computed,
  toRefs,
  watch,
  getCurrentInstance,
} from "vue";
import { useI18n } from "vue-i18n";
import { isPythonScript } from "../taskIcon.js";
import { useRoute } from "vue-router";
import { getDatasourceTagType } from "@/utils/datasource";
import { treeData } from "@/views/dpp/task/developTask/data";
import { etlTask } from "@/api/dpp/task/index.js";
import instanceLog from "./instanceLog.vue";
import ShellDetails from "../components/ShellDetails.vue";
import info from "./info.vue";
import DetailInfo from "@/components/QtDetailInfo/index.vue";
const { proxy } = getCurrentInstance();
const { t } = useI18n();
const isPython = computed(() => isPythonScript(nodeData.value.typaCode));
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");
let compReftwo = ref(null);
const activeName = ref("1");
const showSearch = ref(true);
const route = useRoute();
let loading = ref(false);
const data = reactive({
  dppEtlTaskDetail: {},
  form: {},
});
let form = ref(null);
let compRef = ref(null);
const { dppEtlTaskDetail } = toRefs(data);
const detailItems = computed(() => [
  { label: "任务类目", key: "catName" },
  {
    label: isPython.value ? t("dpp.python.scriptType") : "数据连接类型",
    key: "datasourceType",
    dict: "dpp_etl_task_datasource_type",
    slot: "datasourceType",
  },
  {
    label: "调度状态",
    key: "schedulerState",
    formatter: (val) => (String(val) === "0" ? "关闭" : "开启"),
  },
]);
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
let nodeData = ref({});
function getDppEtlTaskDetailById() {
  loading.value = true;
  etlTask(route.query.id)
    .then((response) => {
      if (!response?.data) return;
      nodeData.value = {
        ...response.data,
        ...response.data.taskConfig,
        draftJson: response.data.draftJson,
        status: response.data.status,
        typaCode: response.data.draftJson
          ? (() => {
              try {
                const draft = JSON.parse(response.data.draftJson) || {};
                // 草稿参数结构：{ datasourceType, processType, sqlData }
                return draft.datasourceType || "";
              } catch {
                return "";
              }
            })()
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
        compReftwo.value?.updateLog(form.value.sql);
      } else {
        form.value.sql = response.data.taskDefinitionList[0].taskParams.sql;
        compReftwo.value?.updateLog(form.value.sql);
      }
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
