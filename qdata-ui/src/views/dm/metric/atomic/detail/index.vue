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
  <div class="app-container metric-atomic-detail" v-loading="loading">
    <template v-if="detail">
      <qt-detail-header
        :show="showSearch"
        :data="detail"
        :header="{
          className: 'clearfixs',
          idKey: 'id',
          nameKey: 'name',
          statusKey: 'validFlag',
          statusOptions,
        }"
        :items="headerItems"
        mode="free"
      >
        <template #belongInfo="{ data }">
          <div class="flex-center text-ellipsis">
            <img :src="getDataSectionIconUrl(data.dataSectionIcon)" alt="" width="16" class="mr5">
            <span class="mr5">{{ data.dataSectionName || '-' }}</span>
            <span class="mr5"> / </span>
            <span>{{ data.themeDomainName || '-' }}</span>
          </div>
        </template>
      </qt-detail-header>
      <div class="pagecont-bottom">
        <el-tabs v-model="activeName" class="demo-tabs">
          <el-tab-pane label="派生指标" name="derived">
            <dm-metric-derived v-if="detail?.id" :atomic-id="detail.id" />
          </el-tab-pane>
          <el-tab-pane label="版本与变更" name="versions" lazy>
            <version-change v-if="activeName === 'versions'" :detail="detail" />
          </el-tab-pane>
          <el-tab-pane label="基础信息" name="basic">
            <qt-descriptions :data="detail" :items="basicItems" :column="2" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
    <el-empty v-else-if="!loading" :description="loadFailed ? '详情加载失败' : '暂无原子指标详情'">
      <el-button type="primary" plain @click="handleBack">返回</el-button>
    </el-empty>
  </div>
</template>

<script setup name="DmMetricAtomicDetail">
import { computed, getCurrentInstance, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import QtDetailHeader from '@/components/QtDetailHeader/index.vue';
import QtDescriptions from '@/components/QtDescriptions/index.vue';
import { getDmMetricAtomic } from '@/api/dm/metricAtomic/metricAtomic';
import { deptUserTree } from '@/api/system/system/user';
import VersionChange from './versionChange.vue';
import DmMetricDerived from '@/views/dm/metric/derived/index.vue';
import Developing from '@/views/sys/developing/index.vue';
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();
const { dm_model_data_timeliness, dm_metric_atomic_aggregate_fun } = proxy.useDict('dm_model_data_timeliness', 'dm_metric_atomic_aggregate_fun');
const detail = ref(null);
const loading = ref(false);
const loadFailed = ref(false);
const showSearch = ref(true);
const users = ref([]);
const activeName = ref(String(route.query.tab || 'derived'));
let requestVersion = 0;

const statusOptions = ref([
  { value: true, label: '启用', elTagType: 'success' },
  { value: false, label: '禁用', elTagType: 'danger' },
]);

/** 根据用户 ID 查询姓名及联系方式 */
function findUser(id) {
  const find = (nodes) => {
    for (const node of nodes || []) {
      if (node.userId != null && String(node.userId) === String(id)) return node;
      const found = find(node.children);
      if (found) return found;
    }
    return null;
  };
  return id == null ? null : find(users.value);
}

const headerItems = computed(() => [
  { label: '原子指标英文名', key: 'engName', },
  { label: '归属信息', key: 'belongInfo', slot: 'belongInfo' },
  { label: '来源主表', formatter: () => detail.value?.tableNameNotation || detail.value?.modelName || '-' },
  { label: '描述', key: 'description', span: 24, className: 'mt2 mb2' },
  { label: '负责人', formatter: () => {
    const name = findUser(detail.value?.ownerUserId)?.nickName || '-';
    const phone = detail.value?.ownerUserContactNumber;
    return phone ? `${name} / ${phone}` : name;
  } },
  { label: '创建人', formatter: () => {
    const user = findUser(detail.value?.creatorId);
    const name = detail.value?.createBy || user?.nickName || '-';
    const phone = user?.phonenumber || user?.phoneNumber;
    return phone ? `${name} / ${phone}` : name;
  } },
  { label: '创建时间', key: 'createTime', type: 'time' },
]);

const basicItems = computed(() => [
  { label: '数据时效', key: 'dataTimeliness', dictOptions: dm_model_data_timeliness.value },
  { label: '来源逻辑表', formatter: () => detail.value?.tableNameNotation || detail.value?.modelName || '-' },
  { label: '聚合函数', key: 'aggregateFun', dictOptions: dm_metric_atomic_aggregate_fun.value },
  { label: '计算字段', key: 'calculateColumn' },
  { label: '指标表达式', key: 'exoression', span: 2 },
  { label: '统计时间字段', key: 'timeColumn' },
  { label: '数据类型', key: 'dataType' },
  { label: '度量单位', key: 'unitName' },
  { label: '业务实体', key: 'entityName' },
  { label: '指标口径', key: 'caliber', span: 2 },
]);

/** 返回指标列表 */
function handleBack() {
  const path = String(route.query.listPath || '');
  router.push(path.startsWith('/dm/') && !path.includes('/detail') ? path : '/dm/metricAtomic');
}

async function loadDetail(id) {
  const version = ++requestVersion;
  detail.value = null;
  loadFailed.value = false;
  users.value = [];
  if (id == null || id === '') { loading.value = false; return; }
  loading.value = true;
  try {
    const response = await getDmMetricAtomic(id);
    if (version !== requestVersion) return;
    detail.value = response.data || null;
    activeName.value = String(route.query.tab || 'derived');
    if (detail.value) {
      try { const managers = await deptUserTree(); if (version === requestVersion) users.value = managers.data || []; }
      catch { /* 用户信息加载失败时保留指标详情。 */ }
    }
  } catch { if (version === requestVersion) loadFailed.value = true; }
  finally { if (version === requestVersion) loading.value = false; }
}

// 切换指标后，旧详情请求不再更新当前页面。
watch(() => route.query.id, async (id) => {
  await loadDetail(id);
}, { immediate: true });
function getDataSectionIconUrl(icon) {
  const path = icon ? `${import.meta.env.VITE_APP_BASE_API}${icon}` : dataSectionDefaultIcon;
  return new URL(path, window.location.origin).href;
}
</script>

<style scoped lang="scss">
.metric-atomic-detail {
  .pagecont-bottom { margin-top: 15px; background: var(--qt-surface-background); padding: 15px; min-height: calc(100vh - 340px); }
}
</style>
