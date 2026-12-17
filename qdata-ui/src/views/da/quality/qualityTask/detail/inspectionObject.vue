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
      <template #datasourceId="{ row }">
        <img :src="getDatasourceIcon(row.datasourceType)" class="iconimg" />
        {{ row.datasourceType }}
      </template>
      <template #datasourceConfig="scope">
        {{ JSON.parse(scope.row?.datasourceConfig).dbname || "-" }}
      </template>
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

      <template #action="{ row }">
        <el-button link type="primary" icon="view" @click="handleDetail(row)"
          >详情</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>
  <InspectionTargetDialog ref="inspectionTargetDialog" />
</template>
<script setup name="DpModel">
import InspectionTargetDialog from "../components/inspectionTarget.vue";
import { getDatasourceIcon } from "@/utils/datasource";
import { ref, reactive, toRefs, getCurrentInstance } from "vue";
import { useRoute } from "vue-router";
const props = defineProps({
  form1: { type: Object, default: () => ({}) },
});
const route = useRoute();
const { proxy } = getCurrentInstance();
const inspectionTargetDialog = ref();
function handleDetail(row) {
  inspectionTargetDialog.value.openDialog(row, undefined, true);
}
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
      label: "稽查对象名称",
      prop: "name",
      align: "left",

      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "数据连接名称",
      prop: "datasourceId",
      showOverflowTooltip: { effect: "light" },
      slot: "datasourceId",
    },
    {
      label: "模式名称",
      prop: "datasourceConfig",
      showOverflowTooltip: { effect: "light" },
      slot: "datasourceConfig",
    },
    {
      label: "表名称",
      prop: "tableName",
      showOverflowTooltip: { effect: "light" },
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
      data: props.form1.dppQualityTaskObjSaveReqVO, // 直接返回数组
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
<style lang="scss" scoped>
.iconimg {
  width: 15px;
  height: 15px;
  font-size: 15px;
  vertical-align: middle;
}
</style>>

