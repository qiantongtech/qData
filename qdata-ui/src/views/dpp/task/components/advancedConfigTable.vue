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
  <div class="advanced-config-table">
    <button
      v-if="collapsible"
      type="button"
      class="h2-titles advanced-params-toggle"
      :aria-expanded="expanded"
      @click="expanded = !expanded"
    >
      <span>扩展参数</span>
      <el-icon class="advanced-params-toggle__icon" aria-hidden="true">
        <ArrowUp v-if="expanded" />
        <ArrowDown v-else />
      </el-icon>
      <span class="form-item-description">
        {{ collapseDescription }}
      </span>
    </button>
    <qt-wrap
      v-show="tableVisible"
      :columns="qtColumns"
      :table-ref="tableRef"
      :config="wrapConfig"
    >
      <template #actions-data>
        <template v-if="!readonly">
          <el-button type="primary" plain icon="Plus" @click="handleAdd">
            新增参数
          </el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="!selectedRows.length"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
        </template>
        <QtGuideTipPanel v-else type="plain" :title="tip || READONLY_TIP" />
        <el-input
          v-if="!readonly"
          v-model="searchKeyword"
          class="advanced-config-table__search"
          placeholder="请输入参数名称、参数值"
          prefix-icon="Search"
          clearable
        />
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #rowNo="{ row }">{{ rows.indexOf(row) + 1 }}</template>
        <template #name="{ row }">
          <slot name="name" :row="row" :commit="emitRows">
            <el-input
              v-if="!readonly"
              v-model="row.name"
              placeholder="请输入参数名称"
              :class="{ 'is-error': showErrors && !isRowNameFilled(row) }"
              @change="emitRows"
            />
            <span v-else>{{ row.name || "-" }}</span>
          </slot>
        </template>
        <template #value="{ row }">
          <slot name="value" :row="row" :commit="emitRows">
            <el-input
              v-if="!readonly"
              v-model="row.value"
              placeholder="请输入参数值"
              :class="{ 'is-error': showErrors && isRowEmpty(row) }"
              @change="emitRows"
            />
            <span v-else>{{ row.value === "" ? "-" : row.value }}</span>
          </slot>
        </template>
        <template #description="{ row }">
          <el-input
            v-if="!readonly"
            v-model="row.description"
            placeholder="请输入描述"
            @change="emitRows"
          />
          <span v-else>{{ row.description || "-" }}</span>
        </template>
        <template #action="{ row }">
          <el-button link type="danger" @click="handleDelete(row)">
            <i class="iconfont-mini icon-a-shanchuxianxing mr5"></i>删除
          </el-button>
        </template>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
        <template #pagination-tip>
          <div
            v-if="showErrors && !tableValid"
            class="advanced-config-table__error"
          >
            扩展参数不能存在空参数行，请填写参数名称或删除该行
          </div>
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from "vue";

/**
 * 端点扩展参数参数表格: QtWrap + QtTable 本地数据前端分页, 行内输入框直接编辑
 * 工具栏左侧 编辑态放新增/批量删除按钮、只读态放 QtGuideTipPanel 说明; 搜索框保留原位置, 右侧新增刷新与显隐列图标
 * @props modelValue 参数行数组, 每行 { name, value, description }
 * @props presets 内置参数预设, 每项 { name, value, description }
 * @props readonly 只读: 隐藏新增/删除入口
 * @props tip 只读态工具栏左侧说明, 缺省用通用描述
 * @emits update:modelValue 参数行变化
 */
const props = defineProps({
  collapsible: Boolean,
  collapseDescription: {
    type: String,
    default: "可根据当前数据源的特点和同步需求补充配置，留空时使用默认值。",
  },
  modelValue: {
    type: Array,
    default: () => [],
  },
  presets: {
    type: Array,
    default: () => [],
  },
  readonly: {
    type: Boolean,
    default: false,
  },
  tip: {
    type: String,
    default: "",
  },
});

const emit = defineEmits(["update:modelValue"]);

// 只读态没有调用方说明时的兜底文案
const READONLY_TIP =
  "任务使用的高级参数配置一览，按行展示参数名称、参数值与描述。";

const PAGE_SIZES = [10, 20, 50, 100];

const expanded = ref(false);
const tableVisible = computed(() => !props.collapsible || expanded.value);
const tableRef = ref(null);
const selectedRows = ref([]);
// 搜索关键字: 匹配参数名称与参数值
const searchKeyword = ref("");

let rowSeed = 0;
const rows = ref([]);

// 过滤后的展示行; 编号与排序仍基于原始 rows, 保证序号稳定
const filteredRows = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase();
  if (!keyword) return rows.value;
  return rows.value.filter(
    (row) =>
      String(row.name ?? "")
        .toLowerCase()
        .includes(keyword) ||
      String(row.value ?? "")
        .toLowerCase()
        .includes(keyword)
  );
});

/**
 * 基于参数数据生成带唯一 key 的表格行
 * @param {Object} item 参数数据
 * @returns {Object} 表格行
 */
function createRow(item = {}) {
  rowSeed += 1;
  return {
    rowKey: rowSeed,
    name: item.name || "",
    value: item.value ?? "",
    description: item.description || "",
  };
}

rows.value = (props.modelValue || []).map(createRow);

watch(
  () => props.modelValue,
  (list = []) => {
    if (JSON.stringify(toPlainRows()) === JSON.stringify(list)) return;
    rows.value = list.map(createRow);
    tableRef.value?.getList();
  }
);

/**
 * 构建列定义: 只读时去掉多选与操作列
 * @returns {Array<Object>} QtTable 列配置
 */
function buildColumns() {
  const cols = [];
  if (!props.readonly)
    cols.push({ type: "selection", width: 45, align: "center" });
  cols.push(
    // 编号按原始行序展示, width 需配 minWidth 才能固定 90px
    {
      label: "编号",
      slot: "rowNo",
      width: 90,
      minWidth: 90,
      sortable: "custom",
      align: "center",
    },
    { label: "参数名称", slot: "name", minWidth: 240, align: "left" },
    { label: "参数值", slot: "value", minWidth: 220, align: "left" },
    { label: "描述", slot: "description", minWidth: 240, align: "left" }
  );
  if (!props.readonly)
    cols.push({
      label: "操作",
      slot: "action",
      width: 90,
      minWidth: 90,
      align: "center",
    });
  return cols;
}

// 显隐列靠改写列对象的 hide 生效, 必须用 reactive 数组承载
const qtColumns = reactive([]);

watch(
  () => props.readonly,
  () => qtColumns.splice(0, qtColumns.length, ...buildColumns()),
  { immediate: true }
);

// 工具栏右侧二选一: 编辑态优先搜索框(隐藏图标), 只读态优先刷新/显隐列图标(隐藏搜索框)
const wrapConfig = computed(() => ({
  fullContent: false,
  actions: {
    table: {
      search: false,
      refresh: props.readonly,
      columns: props.readonly,
    },
  },
}));

const tableStore = reactive({
  config: {
    autoPagination: true,
    table: {
      size: "small",
      rowKey: "rowKey",
      onSelectionChange: handleSelectionChange,
    },
    pagination: { pageSizes: PAGE_SIZES, notAutoScroll: true },
  },
  func: () => Promise.resolve({ data: filteredRows.value }),
  columns: qtColumns,
  events: {
    // 行对象保持原引用, 编号/多选/增删改都靠它在 rows 里定位; 降序即整表倒序展示
    formatData: (data, params) => {
      isDescending.value = params.isAsc === "descending";
      return isDescending.value ? [...data].reverse() : data;
    },
  },
});

// 当前编号列是否降序: 降序时表格数据是 rows 的倒序副本, 增删后需重新取数
const isDescending = ref(false);

// 搜索关键字变化后按新关键字重新取数
watch(searchKeyword, () => tableRef.value?.getList());

/**
 * 增删行后同步表格: 无搜索且未降序时 store.data 与 rows 同源, 行变化自动生效,
 * 不走 getList 避免闪出刷新 loading; 命中搜索或降序时数据是快照, 必须重新取数
 */
function syncTableAfterMutation() {
  if (searchKeyword.value.trim() || isDescending.value) {
    tableRef.value?.getList();
  }
}

/**
 * 去掉行内唯一 key, 还原为父组件使用的参数数据
 * @returns {Array} 参数数据
 */
function toPlainRows() {
  return rows.value.map((item) => ({
    name: item.name,
    value: item.value,
    description: item.description,
  }));
}

/**
 * 同步参数行到父组件
 */
function emitRows() {
  emit("update:modelValue", toPlainRows());
}

/**
 * 新增参数行
 */
function handleAdd() {
  // 新增的空行不匹配任何关键字, 需清空搜索保证新行可见; 清空触发的 watch 会按需重新取数
  searchKeyword.value = "";
  rows.value.push(createRow());
  emitRows();
  syncTableAfterMutation();
}

/**
 * 删除单行参数
 * @param {Object} row 表格行
 */
function handleDelete(row) {
  const index = rows.value.findIndex((item) => item.rowKey === row.rowKey);
  if (index === -1) return;
  // 原位删行保持表格数据与 rows 同源, 行变化无需重新取数即可生效
  rows.value.splice(index, 1);
  emitRows();
  syncTableAfterMutation();
}

/**
 * 批量删除选中参数
 */
function handleBatchDelete() {
  const selectedKeys = new Set(selectedRows.value.map((item) => item.rowKey));
  for (let i = rows.value.length - 1; i >= 0; i--) {
    if (selectedKeys.has(rows.value[i].rowKey)) rows.value.splice(i, 1);
  }
  selectedRows.value = [];
  emitRows();
  syncTableAfterMutation();
}

/**
 * 记录表格多选结果
 * @param {Array} selection 选中行
 */
function handleSelectionChange(selection) {
  selectedRows.value = selection;
}

// 校验错误展示开关: 由父表单调用 validate() 点亮, 数据恢复合法后自动熄灭
const showErrors = ref(false);

/**
 * 行参数名称是否已填写
 * @param {Object} row 表格行
 * @returns {Boolean} 是否非空
 */
function isRowNameFilled(row) {
  return String(row?.name ?? "").trim() !== "";
}

/**
 * 是否为整行空白(名称与值都未填写)
 * @param {Object} row 表格行
 * @returns {Boolean} 是否空白行
 */
function isRowEmpty(row) {
  return !isRowNameFilled(row) && String(row?.value ?? "").trim() === "";
}

// 表格整体是否合法: 允许整表为空(可留空), 但不允许存在空参数行或未填名称的行
const tableValid = computed(() => rows.value.every(isRowNameFilled));

// 用户补全后即时清除红色错误态, 与 el-form 校验交互一致
watch(tableValid, (valid) => {
  if (valid) showErrors.value = false;
});

/**
 * 表格校验: 非法时标红输入框并展示错误文案 (对外暴露)
 * @returns {Boolean} 是否通过
 */
function validate() {
  showErrors.value = !tableValid.value;
  return tableValid.value;
}

defineExpose({ validate });
</script>

<style lang="scss" scoped>
.advanced-params-toggle {
  width: 100%;
  padding: 0;
  border: 0;
  border-radius: var(--qt-radius-small);
  background: transparent;
  text-align: left;

  &[aria-expanded="true"] {
    margin-bottom: var(--column-form-row-gap, 15px);
  }

  &:focus-visible {
    outline: 2px solid var(--qt-primary);
    outline-offset: 3px;
  }

  &:hover .advanced-params-toggle__icon {
    color: var(--qt-primary);
  }
}

.advanced-params-toggle__icon {
  align-self: center;
  flex-shrink: 0;
  margin-left: 6px;
  color: var(--qt-text-secondary);
}

.advanced-config-table {
  // 与 el-form-item 报错态一致的红色描边
  :deep(.el-input.is-error .el-input__wrapper) {
    box-shadow: 0 0 0 1px var(--el-color-danger) inset;
  }
}

.advanced-config-table__search {
  width: 240px;
  margin-left: auto;
}

.advanced-config-table__error {
  margin-top: var(--qt-space-1);
  font-size: 12px;
  line-height: 1;
  color: var(--el-color-danger);
}
</style>
