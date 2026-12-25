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
  <section class="schedule-params-panel">
    <div v-if="!runMode && title" class="h2-title mt10 mb8">{{ title }}</div>
    <qt-wrap :config="wrapConfig" :columns="columns" :table-ref="tableRef">
      <template #actions-data>
        <el-button size="small" type="primary" :disabled="readOnly" @click="addParam()">
          新增参数
        </el-button>
        <el-button size="small" icon="Download" :disabled="readOnly" @click="extractParams">
          从代码获取
        </el-button>
      </template>
      <qt-table ref="tableRef" :columns="columns" :config="tableConfig" :func="loadRows">
        <template #name="{ row }">
          <span v-if="runMode">{{ row.name }}</span>
          <el-input v-else v-model="row.prop" placeholder="参数名称" :disabled="readOnly" />
        </template>
        <template #value="{ row }">
          <el-input
            v-model="row.value"
            :placeholder="runMode ? '请输入本次调度参数值' : '请输入参数值'"
            :disabled="readOnly"
          />
        </template>
        <template #action="{ $index }">
          <div class="row-actions">
            <el-button link type="primary" icon="Top" size="small" :disabled="readOnly || !$index"
              @click="moveParam($index, -1)">上移</el-button>
            <el-button link type="primary" icon="Bottom" size="small"
              :disabled="readOnly || $index === rows.length - 1" @click="moveParam($index, 1)">下移</el-button>
            <el-button link type="danger" icon="Delete" size="small" :disabled="readOnly"
              @click="rows.splice($index, 1)">删除</el-button>
          </div>
        </template>
      </qt-table>
    </qt-wrap>
  </section>
</template>

<script setup name="ScheduleParamsPanel">
import { ref, watch } from "vue";

const props = defineProps({
  title: { type: String, default: "参数配置" },
  code: { type: String, default: "" },
  readOnly: Boolean,
  runMode: Boolean,
});
const rows = defineModel({ type: Array, required: true });
const tableRef = ref(null);
const wrapConfig = {
  fullContent: false,
  actions: { show: !props.runMode, table: { show: false } },
};
const tableConfig = {
  notPagination: true,
  table: { size: "small", maxHeight: props.runMode ? 380 : undefined },
};
const columns = [
  { label: "参数名称", slot: "name", minWidth: 140, align: "left" },
  { label: props.runMode ? "参数值" : "参数值", slot: "value", minWidth: 180, align: "left" },
];
if (!props.runMode) {
  columns.push({ label: "操作", slot: "action", width: 180, align: "center" });
}

const loadRows = async () => ({ data: rows.value });
watch(rows, () => tableRef.value?.getList());

function addParam(prop = "") {
  rows.value.push({ prop, type: "VARCHAR", value: "", direct: "IN" });
}

function extractParams() {
  const names = new Set(rows.value.map(item => item.prop));
  for (const [, name] of (props.code || "").matchAll(/\$\{([A-Za-z_][A-Za-z0-9_]*)\}/g)) {
    if (names.has(name)) continue;
    names.add(name);
    addParam(name);
  }
}

function moveParam(index, delta) {
  const list = rows.value;
  list.splice(index + delta, 0, list.splice(index, 1)[0]);
}
</script>

<style scoped lang="scss">
.schedule-params-panel {
  min-width: 0;
  margin-bottom: var(--qt-space-3);

  :deep(.qt-wrap--content) {
    background: transparent;
  }

  :deep(.qt-wrap--actions) {
    margin-bottom: var(--qt-space-2);
  }

  :deep(.qt-table) {
    border-radius: var(--qt-radius-medium);
    overflow: hidden;
  }
}

.row-actions {
  display: flex;
  justify-content: center;
  gap: var(--qt-space-2);

  .el-button {
    margin: 0;
    padding: 0;
    font-size: 12px;
  }
}
</style>
