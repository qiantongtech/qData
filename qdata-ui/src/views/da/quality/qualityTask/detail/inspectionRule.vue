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
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <qt-table
      v-bind="tableStore"
      ref="tableRef"
      @selection-change="handleSelectionChange"
    >
      <template #status="{ row }">
        <el-switch
          v-model="row.status"
          active-color="#13ce66"
          inactive-color="#ff4949"
          active-value="1"
          inactive-value="0"
          @change="(e) => handleStatusChange(row.id, row, e)"
        />
      </template>

      <template #action="scope">
        <el-button
          link
          type="primary"
          icon="view"
          @click="openRuleDialog(scope.row, scope.$index + 1, true)"
          >查看
        </el-button>
      </template>
    </qt-table>
  </qt-wrap>
  <RuleSelectorDialog
    ref="ruleSelectorDialog"
    @confirm="RuleSelectorconfirm"
    :dppQualityTaskObjSaveReqVO="form1.dppQualityTaskObjSaveReqVO"
  />
</template>
<script setup name="DpModel">
import { listDpModel } from "@/api/dp/model/model";
import { ref, reactive, toRefs, getCurrentInstance } from "vue";
import { useRoute } from "vue-router";
import RuleSelectorDialog from "../components/ruleBase.vue";
const props = defineProps({
  form1: { type: Object, default: () => ({}) },
});
const route = useRoute();
const { proxy } = getCurrentInstance();
const { dp_model_status, dp_model_create_type } = proxy.useDict(
  "dp_model_status",
  "dp_model_create_type"
);
let ruleSelectorDialog = ref();
const openRuleDialog = (row, index, falg) => {
  ruleSelectorDialog.value.openDialog(row, index, falg);
};
function getList() {
  if (!queryParams.value.documentId) {
    queryParams.value.documentId = route.query.id;
  }
  tableRef.value && tableRef.value.getList();
}

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      rowKey: "id",
      initResquest: false,
    },
  },
  columns: [
    {
      label: "序号",
      prop: "id",
      sortable: true,
      width: 60,
    },
    {
      label: "评测名称",
      prop: "name",
      align: "left",

      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "评测字段",
      prop: "evaColumn",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "稽查规则",
      prop: "ruleName",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "规则描述",
      prop: "ruleDescription",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "质量维度",
      prop: "dimensionType",
      showOverflowTooltip: { effect: "light" },
      dict: "att_rule_audit_q_dimension",
    },
    {
      label: "操作",
      align: "center",
      fixed: "right",
      width: "240",
      slot: "action",
    },
  ],
  func: () => {
    return Promise.resolve({
      data: props.form1.dppQualityTaskEvaluateSaveReqVO, // 直接返回数组
    });
  },

  params: {},
});
watch(
  () => props.form1.dppQualityTaskObjSaveReqVO,
  (newVal) => {
    if (Array.isArray(newVal) && tableRef.value) {
      tableRef.value.getList(); // 手动触发加载
    }
  },
  { immediate: false } // 不立即执行，避免进页面就渲染空数据
);
</script>

