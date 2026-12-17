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

    <el-table
      :data="pageRows"
      stripe
      class="config-table__table"
      @sort-change="handleSortChange"
    >
      <el-table-column label="编号" prop="_no" width="90" sortable="custom">
        <template #default="{ row }">
          {{ rows.indexOf(row) + 1 }}
        </template>
      </el-table-column>
      <el-table-column
        v-for="column in columns"
        :key="column.prop"
        :label="column.label"
        :min-width="column.minWidth || 160"
        align="left"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <qt-dict-tag
            v-if="column.dictOptions"
            :options="column.dictOptions"
            :value="row[column.prop]"
          />
          <span v-else>{{ cellText(row[column.prop]) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110" align="left">
        <template #default="{ row, $index }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="openDetail(row, $index)"
          >
            详情
          </el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>{{ emptyText }}</p>
        </div>
      </template>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="PAGE_SIZES"
        :total="rows.length"
        layout="total, sizes, prev, pager, next, jumper"
      />
    </div>

    <el-dialog v-model="detailVisible" :title="`${title}详情`" width="560px">
      <QtDescriptionsInfo
        :data="detailRow"
        :items="detailItems"
        :column="1"
        :border="true"
      />
    </el-dialog>
  </div>
</template>

<script setup name="OfflineSyncConfigTable">
import { computed, ref, watch } from "vue";

/**
 * 详情页只读参数表格: 客户端分页 + 行详情弹窗, 全局参数与扩展参数共用
 * @props title 块标题
 * @props tip 块标题右侧的说明文案
 * @props columns 列定义, 每项 { label, prop, minWidth, dictOptions }
 * @props rows 全量展示行, 值已由展示描述算好
 * @props emptyText 空表文案
 */
const props = defineProps({
  title: { type: String, required: true },
  tip: { type: String, default: "" },
  columns: { type: Array, default: () => [] },
  rows: { type: Array, default: () => [] },
  emptyText: { type: String, default: "暂无数据" },
});

const PAGE_SIZES = [10, 20, 50, 100];

const currentPage = ref(1);
const pageSize = ref(10);
const detailVisible = ref(false);
const detailRow = ref({});
const detailNo = ref(0);
const sortState = ref({ prop: null, order: null });

function handleSortChange({ prop, order }) {
  sortState.value = { prop, order };
  currentPage.value = 1;
}

const sortedRows = computed(() => {
  let data = [...props.rows];
  if (sortState.value.order === "descending") {
    data.reverse();
  }
  return data;
});

const pageRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return sortedRows.value.slice(start, start + pageSize.value);
});

// 详情弹窗按列定义回显, 字典列取标签, 编号取整表序号便于与表格对齐
const detailItems = computed(() => [
  { label: "编号", value: detailNo.value },
  ...props.columns.map((column) => ({
    label: column.label,
    value: cellValue(column, detailRow.value),
  })),
]);

// 换数据或改每页条数后当前页可能越界, 统一收回第一页
watch(
  () => [props.rows, pageSize.value],
  () => {
    const lastPage = Math.max(Math.ceil(props.rows.length / pageSize.value), 1);
    if (currentPage.value > lastPage) currentPage.value = 1;
  }
);

function cellText(value) {
  return value === null || value === undefined || value === "" ? "-" : value;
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
 * @param {Object} row 当前页行数据
 * @param {Number} index 当前页下标
 */
function openDetail(row, index) {
  detailNo.value = props.rows.indexOf(row) + 1;
  detailRow.value = row;
  detailVisible.value = true;
}
</script>
