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
  <div class="container">
    <qt-wrap
      class="qt-wrap-table"
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #nullableFlag="{ row }">
          {{ flagText(row.nullableFlag) }}
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup name="ColumnListFinalVersion">
import { reactive, ref } from "vue";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const label = (key) => td("meta.unreleased.structured.table.detail." + key);
const flagText = (value) => value == null ? "-" : label(String(value) === "1" ? "flagYes" : "flagNo");
const props = defineProps({
  detail: {
    type: Object,
    required: true,
  },
});

const tableRef = ref();

const tableStore = reactive({
  config: {
    notPagination: true,
    table: {
      stripe: true,
    },
  },
  columns: [
    {
      label: label("columnName"),
      prop: "columnName",
      align: "left",
    },
    {
      label: label("columnComment"),
      prop: "columnComment",
      align: "left",
    },
    {
      label: label("columnType"),
      prop: "columnType",
    },
    {
      label: label("nullableFlag"),
      prop: "nullableFlag",
      slot: "nullableFlag",
    },
    {
      label: label("defaultValue"),
      prop: "defaultValue",
    },
  ],
  func: async () => ({ data: props.detail.columnLogList }),
});
</script>

<style lang="scss" scoped>
.container {
  width: 100%;
}
</style>
