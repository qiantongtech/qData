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
  <qt-wrap :columns="tableStore.columns" :tableRef="tableRef" :config="{ fullContent: false }">
    <template #search>
      <qt-search-bar
        v-bind="searchStore"
        :params="tableStore.params"
        @query="handleQuery"
        @reset="resetQuery"
      />
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #status="{ row }">
        <el-switch
          v-model="row.status"
          active-color="#13ce66"
          inactive-color="#ff4949"
          active-value="1"
          inactive-value="0"
          disabled
        />
      </template>
      <template #createTime="{ row }">
        <span>{{
          parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}")
        }}</span>
      </template>
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="view"
          @click="handleDetail(row)"
        >详情</el-button>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="DataLayerModelList">
import { ref, reactive, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { listDpModel } from "@/api/dp/model/model";
import { formatHierarchyDisplayName, formatModelName } from "@/utils/dm/utils";

const props = defineProps({
  layerId: {
    type: [String, Number],
    required: true
  }
});

const router = useRouter();

const tableRef = ref(null);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "模型信息",
      width: 450,
      align: "left",
      info: {
        title: (row) =>
          row.modelComment +
          (row.modelName ? ` (${formatModelName(row)})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "归属层级",
      align: "left",
      width: 300,
      showOverflowTooltip: { effect: "light" },
      formatter: (row) => formatHierarchyDisplayName(row, row.tableType),
    },
    {
      label: "表类型",
      align: "center",
      width: 130,
      prop: "tableType",
      dict: "table_type",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
    },
    {
      label: "创建人",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "createUserPhoneNumber" },
      ],
    },
    {
      label: "创建时间",
      prop: "createTime",
      width: 150,
      sortable: true,
      date: true,
    },
    {
      label: "操作",
      width: 100,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listDpModel,
  params: {
    modelName: null,
    modelComment: null,
    dataLayerId: props.layerId,
  },
});

const searchStore = reactive({
  items: [
    { label: "中文名称", prop: "modelComment", component: { is: "input" } },
    { label: "英文名称", prop: "modelName", component: { is: "input" } },
  ],
});

function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

function resetQuery() {
  tableStore.params.modelName = null;
  tableStore.params.modelComment = null;
  handleQuery();
}

function handleDetail(row) {
  const pathMap = {
    DWD: "/dm/model/fact/detail",
    1: "/dm/model/fact/detail",
    DIM: "/dm/model/dimensionModel/detail",
    3: "/dm/model/dimensionModel/detail",
    DWS: "/dm/model/summaryLogicTable/detail",
    2: "/dm/model/summaryLogicTable/detail",
  };
  const path = pathMap[row.tableType] || "/dm/model/detail";
  router.push({
    path: path,
    query: { id: row.id },
  });
}

watch(
  () => props.layerId,
  (newVal) => {
    tableStore.params.dataLayerId = newVal;
    handleQuery();
  }
);

onMounted(() => {
  handleQuery();
});
</script>

<style scoped>
</style>