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
  <div class="field-rules">
    <div class="h2-titles row-full mb15">字段处理规则</div>
    <QtGuideTipPanel
      v-if="locked"
      type="hint"
      allow-wrap
      class="mb15"
      title="已开启 DDL 结构变更同步，输入与输出表结构需保持完全一致，不支持配置字段处理规则。"
    />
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
        <template v-if="!readonly && !locked">
          <el-button
            type="primary"
            plain
            icon="Plus"
            :disabled="!sourceFields.length"
            @click="handleCreate"
          >
            新增规则
          </el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="!selection.length"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
        </template>
        <QtGuideTipPanel
          v-if="readonly"
          type="plain"
          title="对来源字段进行清洗、替换、格式转换等处理，支持配置多条规则，并按指定顺序执行。"
        />
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #rowNo="{ row }">{{ modelValue.indexOf(row) + 1 }}</template>
        <template #field="{ row }">{{ fieldName(row.field) }}</template>
        <template #ruleType="{ row }">{{ typeLabel(row.ruleCode) }}</template>
        <template #ruleDesc="{ row }">{{
          typeDescription(row.ruleCode)
        }}</template>
        <template #action="{ row }">
          <el-button
            v-if="readonly"
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            >详情</el-button
          >
          <template v-else>
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)"
              >修改</el-button
            >
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </template>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无字段处理规则</p>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <FieldRuleDialog
      ref="dialogRef"
      :source-fields="sourceFields"
      @confirm="handleConfirm"
    />
  </div>
</template>

<script setup name="FieldRules">
import { reactive, ref, watch } from "vue";

import FieldRuleDialog from "./fieldRuleDialog.vue";
import { getFieldRuleType } from "./fieldRuleTypes.js";

/**
 * 字段处理规则列表: 规则参数由弹窗维护, 这里只管行的增删改与展示
 * QtWrap + QtTable 本地数据前端分页, 操作栏含刷新与显隐列图标, 说明走 QtGuideTipPanel
 * @props modelValue 规则数组, 每项 { name, field, ruleCode, config }
 * @props sourceFields 来源字段, 每项 { id, name, type }
 * @props readonly 是否只读
 * @props locked 是否因输入端开启 DDL 结构变更同步而锁定: 一个规则都不允许存在, 隐藏全部配置入口
 * @emits update:modelValue 规则数组变化
 */
const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  sourceFields: { type: Array, default: () => [] },
  readonly: { type: Boolean, default: false },
  locked: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue"]);

const PAGE_SIZES = [10, 20, 50, 100];

const dialogRef = ref(null);
const tableRef = ref(null);
const selection = ref([]);

/**
 * 构建列定义: 只读或锁定时去掉多选与操作列
 * @returns {Array<Object>} QtTable 列配置
 */
function buildColumns() {
  const editable = !props.readonly && !props.locked;
  const cols = [];
  if (editable) cols.push({ type: "selection", width: 55 });
  cols.push(
    // 编号按原始行序展示, width 需配 minWidth 才能固定 80px
    {
      label: "编号",
      slot: "rowNo",
      width: 80,
      minWidth: 80,
      align: "center",
      sortable: "custom",
    },
    {
      label: "规则名称",
      prop: "name",
      minWidth: 160,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "来源字段",
      slot: "field",
      minWidth: 140,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "规则类型", slot: "ruleType", minWidth: 150, align: "left" },
    {
      label: "规则描述",
      slot: "ruleDesc",
      minWidth: 260,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    }
  );
  // 操作列: 编辑态给修改/删除, 详情页(只读)保留操作栏只给详情入口; 锁定时规则不允许存在, 不展示
  if (!props.locked)
    cols.push({
      label: "操作",
      slot: "action",
      width: editable ? 190 : 100,
      minWidth: editable ? 190 : 100,
      align: "center",
    });
  return cols;
}

// 显隐列靠改写列对象的 hide 生效, 必须用 reactive 数组承载
const qtColumns = reactive([]);

watch(
  () => [props.readonly, props.locked],
  () => qtColumns.splice(0, qtColumns.length, ...buildColumns()),
  { immediate: true }
);

const tableStore = reactive({
  config: {
    autoPagination: true,
    table: {
      size: "small",
      height: 250,
      onSelectionChange: handleSelectionChange,
    },
    pagination: { pageSizes: PAGE_SIZES, notAutoScroll: true },
  },
  func: () => Promise.resolve({ data: props.modelValue }),
  columns: qtColumns,
  events: {
    // 行对象保持原引用, 编号/多选/增删改都靠它在 modelValue 里定位; 降序即整表倒序展示
    formatData: (data, params) => {
      const rows = [...data];
      return params.isAsc === "descending" ? rows.reverse() : rows;
    },
  },
});

// 规则数组整体替换后刷新表格, 停留在当前页
watch(
  () => props.modelValue,
  () => tableRef.value?.getList()
);

function typeLabel(code) {
  return getFieldRuleType(code)?.label || code || "-";
}

function typeDescription(code) {
  return getFieldRuleType(code)?.description || "-";
}

function fieldName(id) {
  return props.sourceFields.find((item) => item.id === id)?.name || "-";
}

function handleCreate() {
  dialogRef.value.open();
}

/**
 * 修改规则: 前端分页后插槽没有全局下标, 按行对象回查原始下标
 * @param {Object} rule 当前行规则
 */
function handleEdit(rule) {
  dialogRef.value.open(rule, props.modelValue.indexOf(rule));
}

/**
 * 查看规则详情: 打开只读弹窗, 不允许编辑与提交
 * @param {Object} rule 当前行规则
 */
function handleDetail(rule) {
  dialogRef.value.open(rule, null, true);
}

/**
 * 弹窗提交: 传了下标即覆盖原行, 否则追加
 * @param {Object} rule 规则
 * @param {Number|null} index 待覆盖的行下标
 */
function handleConfirm(rule, index) {
  const next = [...props.modelValue];
  if (index === null) next.push(rule);
  else next.splice(index, 1, rule);
  emit("update:modelValue", next);
}

/**
 * 删除单行: 按行对象回查下标, 避免分页页内下标错位
 * @param {Object} rule 当前行规则
 */
function handleDelete(rule) {
  const index = props.modelValue.indexOf(rule);
  if (index === -1) return;
  emit(
    "update:modelValue",
    props.modelValue.filter((_, i) => i !== index)
  );
}

/**
 * 记录表格多选结果
 * @param {Array} rows 选中行
 */
function handleSelectionChange(rows) {
  selection.value = rows;
}

function handleBatchDelete() {
  const removed = new Set(selection.value);
  emit(
    "update:modelValue",
    props.modelValue.filter((row) => !removed.has(row))
  );
  selection.value = [];
}
</script>
