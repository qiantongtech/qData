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
  <el-dialog
    v-model="visible"
    class="qt-table-picker-dialog"
    title="选择表"
    width="80%"
    top="10vh"
    draggable
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">选择表</span>
    </template>

    <div class="qt-tp-search-bar">
      <span class="qt-tp-selected-count qt-hint"
        >已选 {{ checkedNames.length }} 张</span
      >
      <el-input
        v-model="keyword"
        placeholder="搜索表名称或说明"
        clearable
        :prefix-icon="Search"
        class="content-search-input"
      />
    </div>

    <el-container class="qt-tp-picker">
      <el-main class="qt-tp-main qt-tp-table-main">
        <div class="qt-tp-table-content">
          <el-table
            ref="tableRef"
            :data="pagedTables"
            stripe
            row-key="tableName"
            height="100%"
            row-class-name="cursor-pointer"
            @row-click="handleRowClick"
            @select="handleSelect"
            @select-all="handleSelectAll"
          >
            <!-- 已选集合由组件自己维护(checkedSet), 表格只承载当前页的勾选状态,
                 避免上万张已选表全部塞进 el-table 选中数组导致卡死 -->
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column
              prop="tableName"
              label="表名称"
              class-name="db-sync-table-column"
              :formatter="formatCellValue"
            />
            <el-table-column
              prop="tableComment"
              label="表描述"
              :formatter="formatCellValue"
            />
            <el-table-column label="字段数" width="90" align="center">
              <template #default="{ row }">
                {{ row.fields?.length || row.columnCount || "-" }}
              </template>
            </el-table-column>
            <template #empty>
              <div class="emptyBg">
                <img
                  src="@/assets/common/images/empty-state/empty-nodata.png"
                  alt=""
                />
                <p>暂无数据</p>
              </div>
            </template>
          </el-table>

          <div class="qt-tp-pager">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="PAGE_SIZES"
              :total="filteredTables.length"
              layout="total, sizes, prev, pager, next"
              background
            />
          </div>
        </div>
      </el-main>
    </el-container>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button
        type="primary"
        :disabled="!checkedNames.length"
        @click="confirm"
      >
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup name="RealtimeTablePicker">
/**
 * @file realtimeTablePicker.vue
 * @description 实时同步任务选表弹窗：扁平列出当前数据源的全部表，
 *              勾选后确定，一次性替换已选表集合。
 *              样式复用 src/styles/common/table-picker.scss 公共类。
 */
import { computed, nextTick, ref, watch } from "vue";
import { Search } from "@element-plus/icons-vue";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  // 数据源下的全部表（含表名、表描述、字段结构）
  tables: { type: Array, default: () => [] },
  // 当前已勾选的表名集合，用于打开弹窗时回显
  selectedTables: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "confirm"]);

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

const keyword = ref("");
// 已选表名: 数组保留勾选顺序(确定时按此顺序回传), Set 用于 O(1) 判断是否已选
const checkedNames = ref([]);
let checkedSet = new Set();
const tableRef = ref();
// 前端分页：表清单一次性由父组件传入，仅在弹窗内做切片展示
const PAGE_SIZES = [10, 20, 50, 100];
const currentPage = ref(1);
const pageSize = ref(10);

const filteredTables = computed(() => {
  const kw = keyword.value.trim().toLowerCase();
  if (!kw) return props.tables || [];
  return (props.tables || []).filter((t) =>
    `${t.tableName} ${t.tableComment || ""}`.toLowerCase().includes(kw)
  );
});

// 当前页数据；勾选跨页保留由 checkedSet 负责, 换页后 syncSelection 回填当前页勾选
const pagedTables = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredTables.value.slice(start, start + pageSize.value);
});

// 弹窗打开：清空搜索，按已选表名回显勾选
watch(
  () => props.modelValue,
  (value) => {
    if (!value) {
      keyword.value = "";
      setCheckedNames([]);
      currentPage.value = 1;
      return;
    }
    currentPage.value = 1;
    // 回显: 按表清单顺序取出已选表(不在清单里的已失效表名不回显)
    const selected = new Set(props.selectedTables);
    setCheckedNames(
      (props.tables || [])
        .filter((t) => selected.has(t.tableName))
        .map((t) => t.tableName)
    );
    nextTick(() => syncSelection());
  }
);

// 翻页、搜索、改每页条数后表格换了一批行, 按已选集合重新勾选当前页
watch(pagedTables, () => {
  if (props.modelValue) nextTick(() => syncSelection());
});

// 关键字搜索后回到第一页
watch(keyword, () => {
  currentPage.value = 1;
});

// 数据量或每页条数变化后当前页可能越界，统一收回第一页
watch(
  () => [filteredTables.value.length, pageSize.value],
  () => {
    const lastPage = Math.max(
      Math.ceil(filteredTables.value.length / pageSize.value),
      1
    );
    if (currentPage.value > lastPage) currentPage.value = 1;
  }
);

/**
 * 整体替换已选集合
 * @param {string[]} names 已选表名(有序)
 */
function setCheckedNames(names) {
  checkedNames.value = names;
  checkedSet = new Set(names);
}

/**
 * 勾选/取消单张表: 勾选追加到末尾, 取消从原位置移除(与 el-table 选中数组的顺序口径一致)
 * @param {string} name 表名
 * @param {boolean} checked 是否勾选
 */
function setChecked(name, checked) {
  if (checked === checkedSet.has(name)) return;
  if (checked) {
    checkedSet.add(name);
    checkedNames.value.push(name);
  } else {
    checkedSet.delete(name);
    checkedNames.value = checkedNames.value.filter((item) => item !== name);
  }
}

// 将已选集合打到当前页的勾选框上(只处理当前页, 最多 100 行)；
// 弹窗内容异步渲染，tableRef 未挂载时顺着 nextTick 重试。
// 表格公开的 clearSelection/toggleRowSelection 不触发 select/select-all, 不会反写已选集合
function syncSelection(retries = 5) {
  const table = tableRef.value;
  if (!table) {
    if (retries > 0) nextTick(() => syncSelection(retries - 1));
    return;
  }
  table.clearSelection();
  pagedTables.value.forEach((row) => {
    if (checkedSet.has(row.tableName)) table.toggleRowSelection(row, true);
  });
}

/**
 * 勾选框单行切换
 * @param {Object[]} selection 当前页选中行
 * @param {Object} row 被切换的行
 */
function handleSelect(selection, row) {
  setChecked(
    row.tableName,
    selection.some((item) => item.tableName === row.tableName)
  );
}

/**
 * 表头全选/取消全选: 只作用于当前页, 按当前页行顺序增删
 * @param {Object[]} selection 当前页选中行
 */
function handleSelectAll(selection) {
  const pageSelected = new Set(selection.map((item) => item.tableName));
  pagedTables.value.forEach((row) => {
    setChecked(row.tableName, pageSelected.has(row.tableName));
  });
}

/**
 * 点击整行切换该行选中状态
 * @param {Object} row 行数据
 * @param {Object} column 所在列配置
 */
function handleRowClick(row, column) {
  // 勾选框列由复选框自身处理，避免一次点击被切换两次
  if (column?.type === "selection") return;
  const checked = !checkedSet.has(row.tableName);
  setChecked(row.tableName, checked);
  tableRef.value?.toggleRowSelection(row, checked);
}

// 表格数据为空时使用统一占位符，避免空白单元格难以辨认。
function formatCellValue(_row, _column, cellValue) {
  return cellValue === null || cellValue === undefined || cellValue === ""
    ? "-"
    : cellValue;
}

function confirm() {
  emit("confirm", [...checkedNames.value]);
  visible.value = false;
}
</script>
