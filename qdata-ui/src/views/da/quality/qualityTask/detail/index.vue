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
      :data="state.form"
      :header="{
        className: 'clearfixs',
        nameKey: 'taskName',
        statusKey: 'status',
        statusOptions: da_discovery_task_status,
      }"
      :items="detailItems"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane
          v-for="pane in tabPanes"
          :key="pane.name"
          :label="pane.label"
          :name="pane.name"
        >
          <component
            v-if="activeName === pane.name"
            :is="pane.component"
            :form1="state"
            :activeName="activeName"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DpDocument">
import { useRoute } from "vue-router";
import { getDppQualityTask } from "@/api/da/quality/qualityTask";
import BasicInfo from "./info.vue";
import inspectionObject from "./inspectionObject.vue";
import inspectionRule from "./inspectionRule.vue";
const { proxy } = getCurrentInstance();
const { dpp_etl_task_execution_type, da_discovery_task_status } = proxy.useDict(
  "dpp_etl_task_execution_type",
  "da_discovery_task_status"
);
const activeName = ref("0");
let tabPanes = ref([
  { label: "稽查对象", name: "0", component: inspectionObject },
  {
    label: "稽查规则",
    name: "1",
    component: inspectionRule,
  },
  { label: "详细信息", name: "4", component: BasicInfo },
]);

const showSearch = ref(true);
const route = useRoute();
watch(
  () => route.query.id,
  (newId) => {
    getDpDocumentDetailById(newId);
  },
  { immediate: true }
);
const data = reactive({
  dpDocumentDetail: {},
  form: {},
});

const { dpDocumentDetail } = toRefs(data);
const detailItems = computed(() => [
  { label: "数据质量类目", key: "catName" },
  {
    label: "执行策略",
    key: "strategy",
    dictOptions: dpp_etl_task_execution_type.value,
  },
  {
    label: "调度状态",
    key: "status",
    dictOptions: da_discovery_task_status.value,
  },
]);

const state = reactive({
  dppQualityTaskObjSaveReqVO: [],
  dppQualityTaskEvaluateSaveReqVO: [],
  originList: [],
  form: {
    contactId: 0,
  },
});
function code(obj) {
  state.dppQualityTaskObjSaveReqVO = [...obj];
}
/** 复杂详情页面上方表单查询 */
async function getDpDocumentDetailById(newId) {
  const response = await getDppQualityTask(newId);
  const {
    dppQualityTaskObjSaveReqVO, //对象
    dppQualityTaskEvaluateRespVOS, // 规则
    ...obj
  } = response.data;
  state.originList = dppQualityTaskEvaluateRespVOS;
  state.dppQualityTaskEvaluateSaveReqVO = dppQualityTaskEvaluateRespVOS;
  code(dppQualityTaskObjSaveReqVO);
  Object.assign(state.form, obj);
  state.form.contactId = Number(state.form.contactId);
}
</script>
