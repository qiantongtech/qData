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
  <qt-wrap :columns="columns" :table-ref="tableRef" :config="wrapConfig">
    <template #actions-data>
      <el-button
        icon="Refresh"
        :loading="queryStatus === 'loading'"
        :disabled="!canRefresh"
        @click="$emit('refresh')"
      >
        刷新
      </el-button>
      <span class="qt-hint">
        共 {{ rows.length }} 张表<span v-if="queryStatus === 'ready'">，{{ missingCount }} 张缺失</span>
      </span>
      <span v-if="autoDiscover" class="qt-hint">仅显示当前发现的来源表</span>
      <span v-if="queryStatus === 'error'" class="text-danger" role="status">
        目标表查询失败，请检查目标连接后刷新
      </span>
      <span v-else-if="rows.length && !canRefresh" class="qt-hint">
        请确认目标数据源及写入库或模式
      </span>
      <div class="flex items-center gap-2 top-right-btn">
        <el-select v-model="filterStatus" class="status-filter" aria-label="目标表状态">
          <el-option label="全部表" value="all" />
          <el-option label="仅看缺表" value="missing" />
        </el-select>
        <el-input
          v-model="tableSearch"
          placeholder="搜索来源表、目标表"
          clearable
          prefix-icon="Search"
          class="qt-search"
        />
      </div>
    </template>
    <qt-table ref="tableRef" v-bind="tableOptions">
      <template #targetTable="{ row }">
        <span class="qt-mono">{{ row.targetTable }}</span>
      </template>
      <template #status="{ row }">
        <el-tag size="small" :type="statuses[row.status].type">
          {{ statuses[row.status].label }}
        </el-tag>
      </template>
      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
          <p>{{ emptyText }}</p>
        </div>
      </template>
    </qt-table>
  </qt-wrap>
</template>

<script setup name="JdbcTargetTableList">
import { computed, reactive, ref, watch } from "vue";

const props = defineProps({
  rows: { type: Array, default: () => [] },
  queryStatus: { type: String, default: "" },
  canRefresh: { type: Boolean, default: false },
  autoDiscover: { type: Boolean, default: false },
});

defineEmits(["refresh"]);

const statuses = {
  exists: { label: "已存在", type: "success" },
  missing: { label: "不存在", type: "danger" },
  loading: { label: "查询中", type: "info" },
  unknown: { label: "未能确认", type: "warning" },
};
const tableRef = ref(null);
const filterStatus = ref("all");
const tableSearch = ref("");
const missingCount = computed(() => props.rows.filter(({ status }) => status === "missing").length);
const filteredRows = computed(() => {
  const keyword = tableSearch.value.trim().toLowerCase();
  return props.rows.filter(({ sourceTable, targetTable, status }) =>
    (filterStatus.value === "all" || status === "missing") &&
    (!keyword || [sourceTable, targetTable].some((name) => name.toLowerCase().includes(keyword)))
  );
});
const emptyText = computed(() => {
  if (!props.rows.length) return "请先在输入配置中选择同步表";
  if (filterStatus.value === "missing") {
    if (props.queryStatus === "loading") return "正在查询目标表";
    if (props.queryStatus !== "ready") return "暂无法确认缺表";
    if (!missingCount.value) return "没有缺失的目标表";
  }
  return "没有匹配的目标表";
});

const columns = reactive([
  { label: "来源表", prop: "sourceTable", className: "db-sync-table-column", minWidth: 150, align: "left" },
  { label: "目标表", prop: "targetTable", className: "db-sync-table-column", slot: "targetTable", minWidth: 170, align: "left" },
  { label: "状态", prop: "status", slot: "status", width: 180, align: "center" },
]);
const wrapConfig = { fullContent: false, actions: { table: { show: false } } };
const tableOptions = {
  columns,
  config: {
    autoPagination: true,
    table: { size: "small", height: 280, rowKey: "sourceTable" },
    pagination: { pageSizes: [10, 20, 50, 100], notAutoScroll: true },
  },
  func: () => Promise.resolve({ data: filteredRows.value }),
};

watch([tableSearch, filterStatus], () => tableRef.value?.resetQuery());
watch(() => props.rows, () => tableRef.value?.getList());
</script>

<style scoped>
.status-filter {
  width: 110px;
}
</style>
