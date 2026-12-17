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
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #objName="{ row }">
        <div class="obj-name-wrapper" v-if="row.entityName || row.metricName">
          <span class="obj-icon-slot">
            <el-tooltip
              v-if="getObjInfo(row).icon"
              :content="getObjInfo(row).label"
              placement="top"
            >
              <img :src="getObjInfo(row).icon" class="obj-icon" />
            </el-tooltip>
          </span>
          <span class="obj-name-text">{{
            row.entityName || row.metricName
          }}</span>
        </div>
        <span v-else>-</span>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="SummaryModelColumn">
import { reactive, ref, onMounted } from "vue";
import { useRoute } from "vue-router";
import { listDmModelColumn } from "@/api/dm/modelColumn/modelColumn";
import { getEntityInfoByCat } from "@/views/dm/model/components/businessEntitySelector.vue";

const route = useRoute();
const tableRef = ref(null);

/**
 * 获取对象/指标信息
 * @param {Object} row 行数据
 * @returns {Object} { label, icon }
 */
const getObjInfo = (row) => {
  return getEntityInfoByCat(row.columnCat);
};

const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      defaultSort: { prop: "id", order: "ascending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", sortable: true, width: 60 },
    {
      label: "字段英文名",
      prop: "engName",
      width: 150,
      showOverflowTooltip: { effect: "light" },
      align: "left",
    },
    {
      label: "字段中文名",
      prop: "cnName",
      width: 150,
      showOverflowTooltip: { effect: "light" },
      align: "left",
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      minWidth: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "字段类型",
      prop: "columnCat",
      width: 120,
      dict: "dws_column_cat",
    },
    {
      label: "数据类型",
      prop: "columnType",
      width: 120,
      tag: true,
    },
    {
      label: "对应对象/指标",
      width: 150,
      showOverflowTooltip: { effect: "light" },
      align: "left",
      slot: "objName",
    },
    { label: "是否主键", prop: "pkFlag", width: 100, dict: "sys_is_or_not" },
  ],
  func: listDmModelColumn,
  params: {
    tableType: "DWS",
    modelId: route.query.id,
  },
});
</script>

<style scoped lang="scss">
.obj-name-wrapper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  max-width: 100%;
  vertical-align: middle;

  .obj-icon-slot {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 16px;
    width: 16px;
    height: 16px;
  }

  .obj-icon {
    display: block;
    width: 16px;
    height: 16px;
    object-fit: contain;
  }

  .obj-name-text {
    line-height: 20px;
  }
}
</style>
