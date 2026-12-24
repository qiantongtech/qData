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
  <qt-table v-bind="tableStore" ref="tableRef">
    <template #no="{ row }">{{ row.no }}</template>
    <template #source="{ row, column_data }">
      <qt-dict-tag
        :type="column_data.tagType || 'primary'"
        :datasource-type="sourceType"
      >
        {{ cellText(row.source) }}
      </qt-dict-tag>
    </template>
    <template #sink="{ row, column_data }">
      <qt-dict-tag
        :type="column_data.tagType || 'primary'"
        :datasource-type="sinkType"
      >
        {{ cellText(row.sink) }}
      </qt-dict-tag>
    </template>
  </qt-table>
</template>

<script setup name="OfflineSyncLinkTable">
import { computed, reactive, ref, watch } from "vue";

import { getConnector } from "@/views/dpp/task/realtimeSyncTask/connectors/index.js";
import {
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
} from "@/views/dpp/task/realtimeSyncTask/connectors/shared/datasource.js";

/**
 * 数据链路表: 两端数据源的类型、数据源与库表只读展示,
 * 来源/目标列按标签展示并带数据源图标, 编号列支持排序
 * @props source 来源端点业务结构
 * @props sink 目标端点业务结构
 */
const props = defineProps({
  source: { type: Object, default: () => ({ config: {} }) },
  sink: { type: Object, default: () => ({ config: {} }) },
});

const tableRef = ref(null);

/**
 * 端点的平台数据源类型: 取端点配置, 缺失时退回连接器声明的第一种
 * @param {Object} endpoint 端点业务结构
 * @returns {String} 数据源类型
 */
function datasourceTypeOf(endpoint) {
  return (
    endpoint.config?.datasourceType ||
    getConnector(endpoint.connectorId)?.datasourceTypes?.[0] ||
    ""
  );
}

const sourceType = computed(() => datasourceTypeOf(props.source));
const sinkType = computed(() => datasourceTypeOf(props.sink));

// 两端类型按平台数据源口径反查, 数据源名与库名取端点配置
const rows = computed(() => [
  {
    no: 1,
    item: "类型",
    source: getDatasourceCategoryLabel(sourceType.value),
    sink: getDatasourceCategoryLabel(sinkType.value),
  },
  {
    no: 2,
    item: "数据库类型",
    source: getDatasourceTypeLabel(sourceType.value),
    sink: getDatasourceTypeLabel(sinkType.value),
  },
  {
    no: 3,
    item: "数据源",
    source: props.source.config?.datasourceName,
    sink: props.sink.config?.datasourceName,
  },
  {
    no: 4,
    item: "数据库/Schema",
    source: props.source.config?.database,
    sink: props.sink.config?.targetDatabase,
  },
]);

const qtColumns = [
  // 编号按原始行序展示, width 需配 minWidth 才能固定 90px
  {
    label: "编号",
    slot: "no",
    width: 90,
    minWidth: 90,
    sortable: "custom",
  },
  { label: "配置项", prop: "item", minWidth: 160, align: "left" },
  // 来源/目标标签配色: 来源中性, 目标主色, 区分两端
  {
    label: "来源",
    slot: "source",
    minWidth: 260,
    align: "left",
    tagType: "info",
  },
  {
    label: "目标",
    slot: "sink",
    minWidth: 260,
    align: "left",
    tagType: "primary",
  },
];

const tableStore = reactive({
  config: {
    notPagination: true,
    table: { size: "small", rowKey: "no" },
  },
  columns: qtColumns,
  func: () => Promise.resolve({ data: rows.value }),
  events: {
    // 编号降序即整表倒序展示
    formatData: (data, params) =>
      params.isAsc === "descending" ? [...data].reverse() : data,
  },
});

// 业务配置异步回填后重新取数, 否则表格停留在首屏的空行
watch(rows, () => tableRef.value?.getList());

/**
 * 单元格文本, 空值显示占位符
 * @param {*} value 单元格取值
 * @returns {*} 展示文本
 */
function cellText(value) {
  return value === null || value === undefined || value === "" ? "-" : value;
}
</script>
