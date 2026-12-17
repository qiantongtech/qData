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
  <div class="app-container metric-derived-detail" v-loading="loading">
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
          <el-tab-pane label="基础信息" name="basic">
            <qt-descriptions :data="detail" :items="basicItems" :column="2">
              <template #grains="{ data }">
                <qt-tag-group :items="data.grains || data.statisticsEntityNames || []" />
              </template>
            </qt-descriptions>
          </el-tab-pane>
          <el-tab-pane label="上游依赖" name="upstream" lazy>
            <upstream-dependencies v-if="activeName === 'upstream'" :key="detail.id" :derived-id="detail.id" />
          </el-tab-pane>
          <el-tab-pane label="版本与变更" name="version" lazy>
            <version-change v-if="activeName === 'version'" :key="detail.id" :derived-id="detail.id" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
    <el-empty v-else-if="!loading" :description="loadFailed ? '详情加载失败' : '暂无派生指标详情'">
      <el-button type="primary" plain @click="handleBack">返回</el-button>
    </el-empty>
  </div>
</template>

<script setup name="DmMetricDerivedDetail">
import { computed, getCurrentInstance, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import QtDetailHeader from '@/components/QtDetailHeader/index.vue';
import QtDescriptions from '@/components/QtDescriptions/index.vue';
import VersionChange from './versionChange.vue';
import UpstreamDependencies from '../components/upstreamDependencies.vue';
import { getDerived } from '@/api/dm/metric/derived';
import { deptUserTree } from '@/api/system/system/user';
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();
const { dm_model_data_timeliness, dm_metric_derived_statistic_period } = proxy.useDict(
  'dm_model_data_timeliness', 'dm_metric_derived_statistic_period',
);
const detail = ref(null);
const loading = ref(false);
const loadFailed = ref(false);
const showSearch = ref(true);
const users = ref([]);
const activeName = ref(String(route.query.tab || 'basic'));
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
  { label: '派生指标英文名', key: 'engName' },
  { label: '归属信息', key: 'belongInfo', slot: 'belongInfo' },
  {
    label: '汇总表',
    formatter: () => {
      const d = detail.value || {};
      if (d.summaryTableName) {
        return d.summaryTableComment ? `${d.summaryTableName}（${d.summaryTableComment}）` : d.summaryTableName;
      }
      return '-';
    },
  },
  { label: '描述', key: 'description', span: 24, className: 'mt2 mb2' },
  {
    label: '负责人',
    formatter: () => {
      const name = detail.value?.ownerUserName || findUser(detail.value?.ownerUserId)?.nickName || '-';
      const phone = detail.value?.ownerUserContactNumber;
      return phone ? `${name} / ${phone}` : name;
    },
  },
  {
    label: '创建人',
    formatter: () => {
      const user = findUser(detail.value?.creatorId);
      const name = detail.value?.createBy || user?.nickName || '-';
      const phone = detail.value?.createUserContactNumber || user?.phonenumber || user?.phoneNumber;
      return phone ? `${name} / ${phone}` : name;
    },
  },
  { label: '创建时间', key: 'createTime', type: 'time' },
]);

/** 将数组项（字符串或对象）统一提取为展示名称 */
function toNames(arr) {
  if (!Array.isArray(arr) || !arr.length) return '';
  return arr
    .map((item) => {
      if (item == null) return '';
      if (typeof item === 'string' || typeof item === 'number') return String(item);
      return item.label || item.name || item.DATASOURCE_NAME || '';
    })
    .filter(Boolean)
    .join('、');
}

const basicItems = computed(() => [
  {
    label: '统计粒度',
    slot: 'grains',
  },
  {
    label: '原子指标',
    formatter: () => {
      const d = detail.value || {};
      if (d.atomicName && d.atomicEngName) return `${d.atomicName} / ${d.atomicEngName}`;
      return d.atomicName || d.atomicEngName || '-';
    },
  },
  {
    label: '统计周期',
    key: 'statisticPeriod',
    dictOptions: dm_metric_derived_statistic_period.value,
  },
  {
    label: '业务限定',
    formatter: () => toNames(detail.value?.conditions) || '-',
  },
  {
    label: '数据时效',
    key: 'dataTimeliness',
    dictOptions: dm_model_data_timeliness.value,
  },
  { label: '数据类型', key: 'dataType' },
  { label: '度量单位', key: 'unitName' },
  {
    label: '标签',
    formatter: () => toNames(detail.value?.tags) || '-',
  },
  { label: '指标口径', key: 'caliber', span: 2 },
]);

/** 返回派生指标列表 */
function handleBack() {
  const path = String(route.query.listPath || '');
  router.push(path.startsWith('/dm/') && !path.includes('/detail') ? path : '/dm/metric/derived');
}

async function loadDetail(id) {
  const version = ++requestVersion;
  detail.value = null;
  loadFailed.value = false;
  users.value = [];
  if (id == null || id === '') { loading.value = false; return; }
  loading.value = true;
  try {
    const response = await getDerived(id);
    if (version !== requestVersion) return;
    detail.value = response.data || null;
    activeName.value = String(route.query.tab || 'basic');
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
.metric-derived-detail {
  .pagecont-bottom { margin-top: 15px; background: var(--qt-surface-background); padding: 15px; min-height: calc(100vh - 340px); }
}
.flex-center {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}
</style>
