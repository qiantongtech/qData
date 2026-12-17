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
    v-model="visibleDialog"
    :title="`表结构：${tableName}`"
    class="medium-dialog"
    draggable
    destroy-on-close
  >
    <div class="structure-bar">
      <span class="structure-meta">
        共 {{ columns.length }} 个字段<template v-if="pkNames.length">，主键：{{ pkNames.join("、") }}</template>
      </span>
      <el-input v-model="keyword" clearable prefix-icon="Search" placeholder="搜索字段名 / 注释" class="structure-search" />
    </div>
    <el-table :data="filteredColumns" border stripe height="460" v-loading="loading">
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="字段名" prop="columnName" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">
          <span>{{ row.columnName }}</span>
          <el-tag v-if="isYes(row.pkFlag)" size="small" class="ml5">主键</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="类型" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ formatColumnType(row) || "-" }}</template>
      </el-table-column>
      <el-table-column label="可为空" width="80" align="center">
        <template #default="{ row }">{{ flagText(row.nullableFlag) }}</template>
      </el-table-column>
      <el-table-column label="默认值" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ emptyText(row.defaultValue) }}</template>
      </el-table-column>
      <el-table-column label="注释" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ emptyText(row.columnComment) }}</template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button icon="DocumentCopy" @click="emit('command', 'ddl')">生成建表语句</el-button>
      <el-button @click="visibleDialog = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from "vue";
import { formatColumnType } from "../utils/sqlGenerator";

const props = defineProps({
  visible: { type: Boolean, default: false },
  tableName: { type: String, default: "" },
  columns: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
});
const emit = defineEmits(["update:visible", "command"]);

const visibleDialog = computed({
  get: () => props.visible,
  set: (val) => emit("update:visible", val),
});

const keyword = ref("");
watch(
  () => props.visible,
  (val) => {
    if (val) keyword.value = "";
  }
);

const isYes = (flag) => flag === true || String(flag) === "1" || String(flag).toUpperCase() === "Y";
const pkNames = computed(() => props.columns.filter((c) => isYes(c.pkFlag)).map((c) => c.columnName));
const filteredColumns = computed(() => {
  const kw = keyword.value.trim().toLowerCase();
  if (!kw) return props.columns;
  return props.columns.filter((c) =>
    [c.columnName, c.columnComment].some((v) => String(v || "").toLowerCase().includes(kw))
  );
});

function flagText(flag) {
  if (flag === undefined || flag === null || flag === "") return "-";
  return isYes(flag) ? "是" : "否";
}
function emptyText(val) {
  return val === undefined || val === null || val === "" ? "-" : val;
}
</script>

<style scoped lang="scss">
.structure-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--qt-space-3);
}

.structure-meta {
  color: var(--qt-text-regular);
  font-size: var(--qt-font-size-base);
}

.structure-search {
  width: 240px;
}
</style>
