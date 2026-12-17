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
    <template #actions-data>
      <qt-guide-tip-panel
        type="plain"
        title="展示当前数据元或代码表关联的数据资产信息，便于追踪标准在数据资产中的应用情况。"
      />
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #assetName="{ row }">
        <el-button link type="primary" @click="handleDetail(row)">
          {{ row.assetName }}
        </el-button>
      </template>
      <template #action="{ row }">
        <el-button link type="primary" icon="view" @click="handleDetail(row)">
          详情
        </el-button>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="ComponentOne">
import { listDpDataElemAssetRel } from "@/api/dp/dataElem/dataElem";
import { getActiveMenuPath } from "@/utils/menuContext";
const route = useRoute();
const router = useRouter();
const props = defineProps({
  dataElemType: { type: String, default: "1" },
});
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    initResquest: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "资产名称",
      prop: "assetName",
      slot: "assetName",
      align: "left",
      width: 300,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 380,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "数据表", prop: "tableName", width: 290 },
    { label: "关联字段", prop: "columnName", width: 300 },
    {
      label: "创建人",
      prop: "createBy",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 160,
    },
    { label: "更新时间", prop: "updateTime", width: 300, date: true },
    { label: "操作", width: 100, fixed: "right", slot: "action" },
  ],
  func: listDpDataElemAssetRel,
  params: {
    dataElemId: route.query.id,
    dataElemType: props.dataElemType,
  },
});

function handleDetail(row) {
  router.push({
    path: "/da/asset/detail",
    query: { id: row.assetId, menuPath: getActiveMenuPath(route) },
  });
}
</script>
