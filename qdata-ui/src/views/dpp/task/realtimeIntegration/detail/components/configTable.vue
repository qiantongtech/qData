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
  <div class="config-table">
    <div class="h2-titles row-full mb15">
      {{ title }}
      <span v-if="tip" class="form-item-description">{{ tip }}</span>
    </div>

    <qt-wrap
      :columns="qtColumns"
      :table-ref="tableRef"
      :config="{
        fullContent: false,
        actions: {
          table: { search: false, refresh: true, columns: true },
        },
      }"
    >
      <template #actions-data>
        <QtGuideTipPanel type="plain" :title="guideText" />
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #rowNo="{ row }">{{ rowNo(row) }}</template>
        <template #cell="{ row, column_data }">
          <qt-dict-tag
            v-if="column_data.dictOptions"
            :options="column_data.dictOptions"
            :value="row[column_data.dataProp]"
          />
          <span v-else>{{ cellText(row[column_data.dataProp]) }}</span>
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="View" @click="openDetail(row)">
            详情
          </el-button>
        </template>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>{{ emptyText }}</p>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog v-model="detailVisible" :title="`${title}详情`" width="560px">
      <QtDescriptionsInfo
        :data="detailRow"
        :items="detailItems"
        :column="1"
        :border="true"
      />
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="RealtimeSyncConfigTable">
import { computed, reactive, ref, toRaw, watch } from "vue";


/**
 * 详情页只读参数表格: QtWrap + QtTable 客户端分页 + 行详情弹窗, 字段列表与扩展参数共用
 * 工具栏左侧 QtGuideTipPanel 一句话说明, 右侧刷新与显隐列图标, 列定义由调用方传入
 * @props title 块标题
 * @props tip 块标题右侧的说明文案, 缺省时工具栏左侧用兜底描述
 * @props columns 列定义, 每项 { label, prop, minWidth, dictOptions }
 * @props rows 全量展示行, 值已由展示描述算好
 * @props emptyText 空表文案
 */
const props = defineProps({
  title: { type: String, required: true },
  tip: { type: String, default: "" },
  columns: { type: Array, default: () => [] },
  rows: { type: Array, default: () => [] },
  emptyText: { type: String, default: "暂无记录" },
});

const PAGE_SIZES = [10, 20, 50, 100];

const tableRef = ref(null);
const detailVisible = ref(false);
const detailRow = ref({});
const detailNo = ref(0);

// 工具栏左侧的一句话描述: 有 tip 用 tip, 没有按标题生成兜底文案
const guideText = computed(
  () => props.tip || `${props.title}为只读明细，按行展示各项配置。`
);

/**
 * 构建列定义: 调用方列映射为插槽列, prop 挂到 dataProp 供插槽取值
 * @returns {Array<Object>} QtTable 列配置
 */
function buildColumns() {
  const cols = [
    // 编号按原始行序展示, width 需配 minWidth 才能固定 90px
    {
      label: "编号",
      slot: "rowNo",
      width: 90,
      minWidth: 90,
      sortable: "custom",
      align: "center",
    },
  ];
  props.columns.forEach((column) => {
    cols.push({
      label: column.label,
      slot: "cell",
      dataProp: column.prop,
      dictOptions: column.dictOptions,
      minWidth: column.minWidth || 160,
      align: "left",
    });
  });
  // cols.push({
  //   label: "操作",
  //   slot: "action",
  //   width: 110,
  //   minWidth: 110,
  //   align: "left",
  // });
  return cols;
}

// 显隐列靠改写列对象的 hide 生效, 必须用 reactive 数组承载
const qtColumns = reactive([]);

watch(
  () => props.columns,
  () => qtColumns.splice(0, qtColumns.length, ...buildColumns()),
  { immediate: true }
);

const tableStore = reactive({
  config: {
    autoPagination: true,
    table: { size: "small", stripe: true },
    pagination: { pageSizes: PAGE_SIZES, notAutoScroll: true },
  },
  func: () => Promise.resolve({ data: props.rows }),
  columns: qtColumns,
  events: {
    // 行对象保持原引用, 编号与详情弹窗都靠它在 rows 里定位; 降序即整表倒序展示
    formatData: (data, params) =>
      params.isAsc === "descending" ? [...data].reverse() : data,
  },
});

// 端点配置或任务数据重算后刷新表格
watch(
  () => props.rows,
  () => tableRef.value?.getList()
);

// 详情弹窗按列定义回显, 字典列取标签, 编号取整表序号便于与表格对齐
const detailItems = computed(() => [
  { label: "编号", value: detailNo.value },
  ...props.columns.map((column) => ({
    label: column.label,
    value: cellValue(column, detailRow.value),
  })),
]);

function cellText(value) {
  return value === null || value === undefined || value === "" ? "-" : value;
}

/**
 * 行编号: QtTable 插槽回传的行是 reactive 代理, 需 toRaw 还原后才能与 rows 原始对象比对定位
 * @param {Object} row 当前行数据
 * @returns {number} 原始行序编号, 定位失败时兜底 0
 */
function rowNo(row) {
  return props.rows.indexOf(toRaw(row)) + 1;
}

/**
 * 取列的展示值, 字典列换成标签文本
 * @param {Object} column 列定义
 * @param {Object} row 行数据
 * @returns {*} 展示值
 */
function cellValue(column, row) {
  const value = row[column.prop];
  if (!column.dictOptions) return value;
  return (
    column.dictOptions.find((item) => item.value === value)?.label ?? value
  );
}

/**
 * 打开行详情
 * @param {Object} row 当前行数据
 */
function openDetail(row) {
  detailNo.value = rowNo(row);
  detailRow.value = row;
  detailVisible.value = true;
}
</script>
