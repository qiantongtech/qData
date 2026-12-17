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
  <div class="metric-version-history">
    <qt-wrap
      :columns="columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <template #actions-data>
        <qt-guide-tip-panel
          type="plain"
          title="展示原子指标的历史版本及变更记录，支持查看版本信息和对比不同版本的差异。"
        />
      </template>
      <qt-table
        :key="`atomic:${metricId}`"
        ref="tableRef"
        :columns="columns"
        :func="getRecords"
        :params="tableParams"
        :config="{
          sort: true,
          table: {
            rowKey: 'id',
            defaultSort: { prop: 'createTime', order: 'descending' },
          },
        }"
      >
        <template #version="{ row }">{{
          formatMetricVersion(row.version)
        }}</template>
        <template #updateType="{ row }"
          ><qt-dict-tag :options="dm_update_type" :value="row.updateType"
        /></template>
        <template #operator="{ row }">
          <div class="operator-info">
            <span>{{ row.operatorName || row.createBy || "-" }}</span
            ><span class="operator-phone">{{ row.operatorPhone || "-" }}</span>
          </div>
        </template>
        <template #handle="{ row }">
          <el-button type="primary" link icon="Connection" @click="compare(row)"
            >版本比对</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>
  </div>
</template>
<script setup name="MetricAtomicVersionChange">
import { computed, getCurrentInstance, ref, reactive } from "vue";
import { useRoute, useRouter } from "vue-router";
import { listMetricVersions } from "@/api/dm/metric/version";

const props = defineProps({ detail: { type: Object, default: () => ({}) } });
const route = useRoute();
const router = useRouter();
const metricId = computed(() => props.detail.id || route.query.id);

const { proxy } = getCurrentInstance();
const { dm_update_type } = proxy.useDict("dm_update_type");
const tableRef = ref(null);

const tableParams = reactive({
  orderByColumn: "createTime",
  isAsc: "desc",
});

const columns = computed(() => [
  { label: "编号", prop: "id", sortable: true, width: 60 },
  { label: "版本号", slot: "version", width: 110 },
  { label: "变更类型", slot: "updateType", width: 120 },
  { label: "操作人", slot: "operator", minWidth: 150, align: "left" },
  { label: "版本生成时间", prop: "createTime", sortable: true, width: 180 },
  { label: "操作", slot: "handle", fixed: "right", width: 110 },
]);

function formatMetricVersion(value) {
  const version = Number(value);
  return Number.isInteger(version) && version > 0 ? `V1.0.${version - 1}` : "-";
}

function getRecords(params) {
  return listMetricVersions("atomic", metricId.value, params);
}

// 跳转到版本比对页：左侧基准版本由比对页默认取最新版本，
// 这里把被点击的历史版本作为 comparisonId 传给右侧对比版本
function compare(row) {
  router.push({
    path: "/dm/metricAtomic/compare",
    query: { id: metricId.value, comparisonId: row.id },
  });
}
</script>
<style scoped lang="scss">
.operator-info {
  display: flex;
  flex-direction: column;
  line-height: 1.6;
}
.operator-phone {
  color: var(--qt-text-secondary);
  font-size: calc(var(--qt-font-size-base) - 2px);
}
</style>
