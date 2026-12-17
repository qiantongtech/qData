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
<!--  系统预设字段 列表-->

<template>
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <QtGuideTipPanel
        type="plain"
        title="展示当前实体模型内置的系统级字段，包括主数据ID、数据来源、有效标志及审计字段等。"
      />
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #description="{ row }">
        {{ row.description || "系统内置，不可修改/删除" }}
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="PresetFields">
import { ref, reactive, watch, getCurrentInstance } from "vue";
import { listByModelIdAndPresetFlag } from "@/api/mdm/model/column.js";

const { proxy } = getCurrentInstance();
const { sys_is_or_not, mdm_model_column_code_gen_type } = proxy.useDict(
  "sys_is_or_not",
  "mdm_model_column_code_gen_type"
);

const props = defineProps({
  row: { type: Object, default: () => ({}) },
  modelId: { type: [String, Number], default: null },
});

const tableRef = ref(null);

const tableStore = reactive({
  config: {
    notPagination: true,
    table: {
      stripe: true,
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "中文名",
      prop: "cnName",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "英文名",
      prop: "engName",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "类型",
      prop: "columnType",
      align: "center",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "长度",
      prop: "columnLength",
      align: "center",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "必填",
      prop: "nullableFlag",
      align: "center",
      dict: "sys_is_or_not",
    },
    {
      label: "是否主键",
      prop: "pkFlag",
      align: "center",
      dict: "sys_is_or_not",
    },
  ],
  func: listByModelIdAndPresetFlag,
  params: {
    modelId: null,
    presetFlag: "1",
  },
});

function getList() {
  tableRef.value?.getList();
}

defineExpose({
  getList,
});

watch(
  () => props.modelId,
  (newVal) => {
    tableStore.params.modelId = newVal;
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.preset-columns-container {
  padding: 10px 0;
}
</style>
