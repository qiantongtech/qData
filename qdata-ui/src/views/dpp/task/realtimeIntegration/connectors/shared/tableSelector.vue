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
  <qt-form-item :label="label" :prop="propPath" :rules="rules" :tip="tip">
    <!-- 虚拟列表: 数据源可能有上万张表, 普通 el-select 会一次性渲染全部选项导致页面卡死 -->
    <el-select-v2
      :model-value="selected"
      :options="options"
      :props="optionProps"
      filterable
      :placeholder="placeholder"
      :loading="loading"
      :disabled="disabled || !datasourceId"
      class="form-item-fill"
      @update:model-value="handleUpdate"
    >
      <template v-if="selected" #prefix>
        <span class="prefix-icon table-icon" aria-hidden="true"></span>
      </template>
      <template #default="{ item }">
        <span class="option-content">
          <span class="option-icon table-icon" aria-hidden="true"></span>
          <span class="option-text">{{ item.label }}</span>
        </span>
      </template>
    </el-select-v2>
  </qt-form-item>
</template>

<script setup>
import { computed, ref, watch } from "vue";

import { getTablesByDataSourceId } from "@/api/dpp/task/index.js";

/**
 * 数据表选择: 一个任务只同步一张表, 选择结果仍以数组回传以对齐配置口径
 * @props modelValue 已选表名数组, 只取第一项
 * @props datasourceId 数据源 ID
 * @props label 表单项标签
 * @props propPath 表单校验路径
 * @props placeholder 占位文案
 * @props tip 表单项下方的说明文案
 * @props disabled 是否禁用
 * @emits update:modelValue 已选表数组变化
 */
const props = defineProps({
  modelValue: {
    type: Array,
    default: () => [],
  },
  datasourceId: {
    type: [Number, String],
    default: null,
  },
  dbName: {
    type: String,
    default: "",
  },
  schemaName: {
    type: String,
    default: "",
  },
  label: {
    type: String,
    default: "数据表",
  },
  propPath: {
    type: String,
    default: "",
  },
  placeholder: {
    type: String,
    default: "请选择数据表",
  },
  tip: {
    type: String,
    default: undefined,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue"]);

const options = ref([]);
const loading = ref(false);
// el-select-v2 选项字段映射: 展示 label(表名/注释), 取值 tableName
const optionProps = { label: "label", value: "tableName" };

// 换数据源会重发表列表请求, 用序号拦掉过期结果
let requestId = 0;

const rules = computed(() => [
  {
    required: true,
    message: `请选择${props.label}`,
    trigger: "change",
  },
]);

/**
 * 按数据源 + 库/模式拉取表列表, 参数由「数据库」选择回传
 * @param {Number|String} datasourceId 数据源 ID
 */
async function loadTableList(datasourceId) {
  const currentId = ++requestId;
  options.value = [];

  if (!datasourceId || props.disabled || (!props.dbName && !props.schemaName)) {
    loading.value = false;
    return;
  }
  loading.value = true;
  try {
    const res = await getTablesByDataSourceId(
      {
        datasourceId,
        dbName: props.dbName || undefined,
        schemaName: props.schemaName || undefined,
      },
      -1
    );
    if (currentId !== requestId) return;
    options.value = (res.data || []).map((item) => ({
      ...item,
      label: item.tableComment
        ? `${item.tableName} / ${item.tableComment}`
        : item.tableName,
    }));
  } finally {
    if (currentId === requestId) loading.value = false;
  }
}

const selected = computed(() => props.modelValue[0] || "");

/**
 * 单选结果包成数组回传, 清空回传空数组
 * @param {String} value 表名
 */
function handleUpdate(value) {
  emit("update:modelValue", value ? [value] : []);
}

// 换数据源或换库/模式都会重发表列表请求, 用序号拦掉过期结果
watch(
  () => [props.datasourceId, props.dbName, props.schemaName, props.disabled],
  ([datasourceId]) => {
    loadTableList(datasourceId);
  },
  { immediate: true }
);
</script>

<style scoped>
.table-icon {
  width: 18px;
  height: 18px;
  background-color: var(--qt-primary);
  mask: url('@/assets/modules/dpp/icons/developTask/query-table.svg') center / contain no-repeat;
}
</style>
