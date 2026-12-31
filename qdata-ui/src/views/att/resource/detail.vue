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
  <div class="app-container">
    <ResourceDetail v-if="resource" :key="route.fullPath" :resource="resource" :initial-tab="initialTab"
                    :loading="loading" @back="backToList" @refresh="loadDetail"
    />
    <div v-else v-loading="loading" class="pagecont-bottom emptyBg">
      <template v-if="!loading">
        <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
        <p>{{ projectScope && !projectId ? t('att.resource.projectRequired') : t('att.resource.detailLoadFailed') }}</p>
        <el-button type="primary" plain @click="backToList">{{ t('att.resource.back') }}</el-button>
      </template>
    </div>
  </div>
</template>

<script setup name="AttResourceDetail">
import { useI18n } from 'vue-i18n';
import { computed, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { getAttResource } from '@/api/att/resource/resource';
import tab from '@/plugins/tab';
import useUserStore from '@/store/system/user';
import { getNavigationMenuPath } from '@/utils/menuContext';
import ResourceDetail from './ResourceDetail.vue';

const { t } = useI18n();

const route = useRoute();
const user = useUserStore();
const resourceId = computed(() => route.query.id);
const projectScope = computed(() => route.query.scope === 'PROJECT');
const projectId = computed(() => projectScope.value ? user.projectId : undefined);
const initialTab = computed(() => route.query.tab === 'realtime' ? 'realtime' : 'offline');
const resource = ref(null);
const loading = ref(false);
let requestId = 0;

watch([resourceId, projectId], ([, project], previous) => {
  resource.value = null;
  if (projectScope.value && previous?.[1] && project !== previous[1]) {
    backToList();
    return;
  }
  loadDetail();
}, { immediate: true });

async function loadDetail() {
  const request = ++requestId;
  const id = resourceId.value;
  if (typeof id !== 'string' || !/^\d+$/.test(id) || (projectScope.value && !projectId.value)) {
    loading.value = false;
    return;
  }
  loading.value = true;
  try {
    const { data } = await getAttResource(id);
    if (request === requestId) resource.value = data;
  } catch {
    // 请求错误由拦截器提示。
  } finally {
    if (request === requestId) loading.value = false;
  }
}

function backToList() {
  requestId++;
  const source = getNavigationMenuPath(route);
  const fallback = projectScope.value ? '/dpp/developTask/developResources' : route.meta.activeMenu;
  return tab.closeOpenPage({
    path: source === route.path ? fallback : source,
    query: { scope: route.query.scope },
  });
}
</script>
