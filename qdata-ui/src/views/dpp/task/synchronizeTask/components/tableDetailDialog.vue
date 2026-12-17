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
  <el-dialog v-model="visible" title="表详情" destroy-on-close class="dialog">
    <QtDescriptionsInfo
      :title="''"
      :column="2"
      :data="tableInfo"
      :items="tableItems"
      :border="true"
      class="mb15"
    />
    <el-tabs v-model="detailTab">
      <el-tab-pane label="字段结构" name="fields">
        <qt-wrap
          :columns="fieldTableStore.columns"
          :tableRef="fieldTableRef"
          :config="dialogTableWrapConfig"
        >
          <template #actions-data>
            <QtGuideTipPanel
              type="plain"
              title="字段结构展示来源表的全部列及类型、主键与唯一键标识，用于核对同步字段。"
            />
          </template>
          <qt-table v-bind="fieldTableStore" ref="fieldTableRef">
            <template #unique="{ row }">
              {{
                row.uniqueFlag === "1"
                  ? "是"
                  : row.pkFlag === "1"
                  ? "主键唯一"
                  : "-"
              }}
            </template>
          </qt-table>
        </qt-wrap>
      </el-tab-pane>
      <el-tab-pane label="数据预览" name="preview">
        <qt-wrap
          :columns="previewTableStore.columns"
          :tableRef="previewTableRef"
          :config="dialogTableWrapConfig"
        >
          <template #actions-data>
            <QtGuideTipPanel
              type="plain"
              title="源表样例最多展示 20 行示例数据，用于核对字段与数据格式。"
            />
          </template>
          <qt-table v-bind="previewTableStore" ref="previewTableRef" />
        </qt-wrap>
      </el-tab-pane>
    </el-tabs>
    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="TableDetailDialog">
/**
 * @file tableDetailDialog.vue
 * @description 离线整库同步「表详情」弹窗（新增页与详情页共用）：
 *              顶部来源表信息 QtDescriptionsInfo + 「字段结构」「源表样例 · 最多 20 行」两个页签。
 *              弹窗 destroy-on-close, 字段结构与源表样例仅在打开弹窗（或切到对应页签）时按需请求,
 *              组件挂载与关闭均不发起任何后端请求。
 * @props modelValue 弹窗显隐（v-model）; row 表行信息（tableName/tableComment/fields/columnCount）;
 *              datasourceId 来源数据源 id; dbName 来源库名（表信息展示与样例查询）;
 *              schemaName 来源模式名（样例查询, 无模式库传空）
 * @emits update:modelValue 弹窗显隐变更
 */
import { computed, reactive, ref, watch } from "vue";

import { columnsList } from "@/api/da/dataSource/dataSource.js";
import { executeQueryPreview } from "@/api/dpp/task/index.js";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  // 当前查看的表行
  row: { type: Object, default: null },
  datasourceId: { type: [String, Number], default: "" },
  dbName: { type: String, default: "" },
  schemaName: { type: String, default: "" },
});

const emit = defineEmits(["update:modelValue"]);

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit("update:modelValue", val),
});

// 每次打开回到「字段结构」页签
const detailTab = ref("fields");
watch(
  () => props.modelValue,
  (val) => {
    if (val) detailTab.value = "fields";
  }
);

// 表详情弹窗顶部来源表信息（QtDescriptionsInfo 数据源）
const tableInfo = computed(() => {
  const count = props.row?.fields?.length || props.row?.columnCount || null;
  const keys = (props.row?.primaryKeys || []).filter(Boolean);
  return {
    tableName: props.row?.tableName || "",
    sourceDatabase: props.dbName || "-",
    tableComment: props.row?.tableComment || "",
    fieldCount: count ? `${count} 个` : "-",
    primaryKeys: keys.length ? keys.join("、") : "-",
    splitField: props.row?.splitField || "自动识别",
    // 估算数据量与最近更新时间暂无接口口径, 按原型占位
    dataRows: "-",
    updateTime: "-",
    tableFilter: props.row?.tableFilter || "-",
  };
});

// 信息项对齐原型: 表名称/来源数据库/表说明/字段数/主键字段/建议分片字段/估算数据量/最近更新时间/默认过滤条件
const tableItems = [
  { key: "tableName", label: "表名称" },
  { key: "tableComment", label: "表描述" },
  { key: "sourceDatabase", label: "来源数据库" },
  { key: "fieldCount", label: "字段数" },
  // { key: "primaryKeys", label: "主键字段" },
];

// 弹窗场景统一配置：无外层阴影框，表格右侧仅保留显隐列按钮
const dialogTableWrapConfig = {
  fullContent: false,
  searchShadow: false,
  searchPadding: false,
  actions: { table: { search: false, refresh: true } },
};

const fieldTableRef = ref(null);
const fieldTableStore = reactive({
  config: {
    // 字段接口一次返回全部列, 分页在前端切片
    autoPagination: true,
    table: { rowKey: "columnName", maxHeight: 400 },
    pagination: { pageSizes: [10, 20, 50, 100], notAutoScroll: true },
  },
  columns: [
    { label: "字段名", prop: "columnName", minWidth: 140, align: "left" },
    { label: "类型", prop: "columnType", minWidth: 120, align: "left" },
    {
      label: "主键",
      prop: "pkFlag",
      dict: "sys_is_or_not",
      width: 90,
      align: "left",
    },
    { label: "唯一键", slot: "unique", width: 100, align: "left" },
    {
      label: "说明",
      prop: "columnComment",
      minWidth: 160,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
  ],
  // 弹窗 destroy-on-close，每次打开重新挂载即按当前数据源与表名拉取字段结构
  func: () => {
    if (!props.datasourceId || !props.row?.tableName) {
      return Promise.resolve({ data: [] });
    }
    // 字段接口按库/模式实时查: 带 dbname 与 sid(模式名), 否则后端按连接默认库取元数据
    return columnsList({
      id: props.datasourceId,
      dbname: props.dbName || undefined,
      sid: props.schemaName || undefined,
      tableName: props.row.tableName,
    }).then((response) => ({
      data: (response.data || []).map((column) => ({
        ...column,
        columnName: column.engName,
        columnComment: column.cnName,
      })),
    }));
  },
});

const previewTableRef = ref(null);
const previewTableColumns = ref([]);
const previewTableStore = reactive({
  config: { table: { maxHeight: 400 } },
  columns: previewTableColumns,
  // 服务端分页：QtTable 传入 pageNum/pageSize，接口返回 PageResult{total,data}
  func: (params) => {
    if (!props.datasourceId || !props.row?.tableName) {
      return Promise.resolve({ data: { rows: [], total: 0 } });
    }
    return executeQueryPreview({
      id: props.datasourceId,
      dbName: props.dbName || "",
      schemaName: props.schemaName || "",
      tableName: props.row.tableName,
      pageNum: params.pageNum,
      pageSize: params.pageSize,
    }).then((res) => ({
      data: { rows: res?.data?.data || [], total: res?.data?.total || 0 },
    }));
  },
  events: {
    // 预览列按返回行的 key 动态生成
    onDataLoaded: (rows) => {
      previewTableColumns.value = Object.keys(rows?.[0] || {}).map((name) => ({
        label: name,
        prop: name,
        minWidth: 140,
        align: "left",
        showOverflowTooltip: { effect: "light" },
      }));
    },
  },
});
</script>
