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
    :config="{ fullContent: false }"
  >
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #pkFlag="{ row }">
        <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="SummaryModelColumn">
import { reactive, ref, onMounted, getCurrentInstance } from "vue";

const { proxy } = getCurrentInstance();
const { sys_is_or_not } = proxy.useDict("sys_is_or_not");

const tableRef = ref(null);

// 模拟列表请求，返回空数据
function mockListFunc(params) {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        code: 200,
        rows: [],
        total: 0
      });
    }, 300);
  });
}

const tableStore = reactive({
  config: {
    sort: false,
    table: {
      stripe: true,
      defaultSort: { prop: "id", order: "ascending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60 },
    { label: "字段英文名", prop: "engName", width: 150, showOverflowTooltip: { effect: "light" } },
    { label: "字段中文名", prop: "cnName", width: 150, showOverflowTooltip: { effect: "light" } },
    { label: "描述", prop: "description", align: "left", minWidth: 200, showOverflowTooltip: { effect: "light" } },
    { label: "字段类型", prop: "fieldType", width: 120 },
    { label: "数据类型", prop: "columnType", width: 120 },
    { label: "对应对象/指标", prop: "targetObj", width: 150, showOverflowTooltip: { effect: "light" } },
    { label: "量纲单位", prop: "unit", width: 120 },
    { label: "是否主键", prop: "pkFlag", slot: "pkFlag", width: 100 },
  ],
  func: mockListFunc,
  params: {},
});

onMounted(() => {
  tableRef.value?.getList();
});
</script>

<style scoped lang="scss">
</style>
