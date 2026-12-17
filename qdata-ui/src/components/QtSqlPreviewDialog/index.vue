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
    :model-value="modelValue"
    :title="title"
    width="900px"
    destroy-on-close
    @update:model-value="emit('update:modelValue', $event)"
  >
    <qt-wrap
      :config="{
        fullContent: false,
        searchShadow: false,
        searchPadding: false,
        actions: { table: { show: false } },
      }"
    >
      <qt-table
        ref="tableRef"
        v-bind="tableStore"
        :params="tableStore.params"
      />
    </qt-wrap>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
/**
 * @file SqlPreviewDialog/index.vue
 * @description 通用 SQL 数据预览弹窗: 基于 QtTable 分页展示 executeSqlQuery 查询结果。
 * @props modelValue 弹窗显隐
 * @props datasourceId 数据源 ID
 * @props sqlText 预览 SQL（明文, 组件内加密后发起请求）
 * @props columns 列字段名数组, 传空时按首行数据自动推断
 * @props title 弹窗标题
 * @emits update:modelValue 弹窗显隐变化
 */
import { reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import { executeSqlQuery } from "@/api/da/dataSource/dataSource.js";
import { encrypt } from "@/utils/aesEncrypt";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  datasourceId: { type: [Number, String], default: null },
  sqlText: { type: String, default: "" },
  columns: { type: Array, default: () => [] },
  title: { type: String, default: "数据预览" },
});

const emit = defineEmits(["update:modelValue"]);

const tableRef = ref(null);

const tableStore = reactive({
  config: {
    initResquest: true,
    table: { size: "small", height: 360 },
    pagination: {
      params: { pageNum: 1, pageSize: 20 },
      notAutoScroll: true,
    },
  },
  params: {},
  columns: [],
  func: fetchPreview,
  events: {
    // 外部未指定列时按首行键名推断, 保证无字段结构时也能出表头
    formatData: (data) => {
      if (!props.columns.length) {
        tableStore.columns = buildColumns(Object.keys(data[0] || {}));
      }
      return data;
    },
  },
});

// 每次打开按当前传入列重置表头, 避免沿用上一次预览的推断结果
watch(
  () => props.modelValue,
  (visible) => {
    if (visible) tableStore.columns = buildColumns(props.columns);
  }
);

/**
 * 列名数组转 QtTable 列配置
 * @param {Array<String>} names 列字段名
 * @returns {Array<Object>} 列配置
 */
function buildColumns(names) {
  return names.map((name) => ({
    label: name,
    prop: name,
    minWidth: 140,
    align: "left",
    showOverflowTooltip: { effect: "light" },
  }));
}

/**
 * 分页拉取预览数据: sqlText 后端按密文解, 明文会解密失败
 * @param {Object} params QtTable 合并后的查询参数（含 pageNum/pageSize）
 * @returns {Promise<Object>} 符合 QtTable 约定的 { data: { rows, total } }
 */
function fetchPreview(params) {
  return executeSqlQuery({
    ...params,
    id: props.datasourceId,
    sqlText: encrypt(props.sqlText),
  })
    .then((res) => {
      if (Number(res?.code) !== 200) {
        ElMessage.warning(res?.msg || "数据预览失败");
        return { data: { rows: [], total: 0 } };
      }
      return {
        data: {
          rows: res?.data?.data || [],
          total: Number(res?.data?.total) || 0,
        },
      };
    })
    .catch((error) => {
      ElMessage.warning(error?.message || "数据预览失败");
      return { data: { rows: [], total: 0 } };
    });
}

defineExpose({ tableRef });
</script>
