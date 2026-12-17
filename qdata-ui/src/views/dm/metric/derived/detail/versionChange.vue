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
  <div class="derived-version-list">
    <qt-guide-tip-panel v-if="failed" title="版本记录加载失败，请重试" type="warning" class="mb15">
      <el-button link type="primary" @click="tableRef?.reload()">重新加载</el-button>
    </qt-guide-tip-panel>
    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef" :config="paneConfig">
      <template #actions-data>
        <qt-guide-tip-panel
          type="plain"
          title="展示派生指标的历史版本及变更记录，支持查看版本信息和对比不同版本的差异。"
        />
      </template>
      <qt-table ref="tableRef" v-bind="tableStore">
        <template #version="{ row }">{{ formatMetricVersion(row.version) }}</template>
        <template #operator="{ row }">
          <div>{{ row.createBy || '-' }}</div>
          <div class="operator-phone">{{ row.contactNumber || row.createUserContactNumber || row.phone || '-' }}</div>
        </template>
        <template #handle="{ row }">
          <el-button link type="primary" icon="Connection" @click="compare(row)">版本比对</el-button>
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup name="MetricDerivedVersionChange">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { listMetricVersions } from '@/api/dm/metric/version';
import { formatVersion } from '@/utils/anivia';

// 指标版本从 1 开始，展示从 V1.0.0 开始，与已有指标比对页一致。
function formatMetricVersion(value) {
  const version = Number(value);
  return Number.isInteger(version) && version > 0 ? formatVersion(version - 1) : '-';
}

const props = defineProps({ derivedId: { type: [String, Number], required: true } });
const router = useRouter();
const tableRef = ref(null);
const failed = ref(false);
const paneConfig = { fullContent: false, actions: { table: { search: false } } };
const tableStore = reactive({
  config: { sort: true, table: { defaultSort: { prop: 'createTime', order: 'descending' } } },
  params: { orderByColumn: 'createTime', isAsc: 'desc' },
  columns: [
    { label: '编号', prop: 'id', width: 80, sortable: true },
    { label: '版本号', prop: 'version', minWidth: 140, slot: 'version' },
    { label: '变更类型', prop: 'updateType', minWidth: 140, dict: 'dm_update_type' },
    { label: '操作人', slot: 'operator', minWidth: 180 },
    { label: '版本生成时间', prop: 'createTime', sortable: true, date: true, minWidth: 180 },
    { label: '操作', slot: 'handle', width: 150, fixed: 'right' },
  ],
  func: async params => {
    failed.value = false;
    try {
      return await listMetricVersions('derived', props.derivedId, params);
    } catch {
      failed.value = true;
      return { data: { rows: [], total: 0 } };
    }
  },
});
// 跳转到版本比对页：左侧基准版本由比对页默认取最新版本，
// 这里把被点击的历史版本作为 comparisonId 传给右侧对比版本
function compare(row) {
  router.push({
    path: '/dm/metric/derived/compare',
    query: { id: props.derivedId, comparisonId: row.id },
  });
}
</script>

<style scoped>
.operator-phone { color: var(--el-text-color-secondary); font-size: 12px; }
.el-alert { margin-bottom: var(--qt-space-3); }
</style>
