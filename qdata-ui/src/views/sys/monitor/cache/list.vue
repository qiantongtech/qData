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
    <el-row :gutter="10">
      <el-col :span="8">
        <el-card style="height: calc(100vh - 125px)">
          <template #header>
            <Collection style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cacheList.title') }}</span>
            <el-button
              link
              type="primary"
              icon="Refresh"
              @click="refreshCacheNames()"
              style="float: right; padding: 3px 0"
            ></el-button>
          </template>
          <qt-wrap
            :columns="tableColumns"
            :table-ref="sharedTableRef1"
            :config="{ fullContent: false, actions: { show: false } }"
          >
            <qt-table
              :columns="tableColumns"
              ref="sharedTableRef1"
              stripe
              :loading="loading"
              :data="cacheNames"
              :height="tableHeight"
              highlight-current-row
              @row-click="getCacheKeys"
              style="width: 100%"
              :refresh="() => (cacheNames)"
            >
              <template #actions="scope">
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleClearCacheName(scope.row)"
                ></el-button>
              </template>
            </qt-table>
          </qt-wrap>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card style="height: calc(100vh - 125px)">
          <template #header>
            <Key style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cacheList.keyList') }}</span>
            <el-button
              link
              type="primary"
              icon="Refresh"
              @click="refreshCacheKeys()"
              style="float: right; padding: 3px 0"
            ></el-button>
          </template>
          <qt-wrap
            :columns="tableColumns2"
            :table-ref="sharedTableRef2"
            :config="{ fullContent: false, actions: { show: false } }"
          >
            <qt-table
              :columns="tableColumns2"
              ref="sharedTableRef2"
              stripe
              :loading="subLoading"
              :data="cacheKeys"
              :height="tableHeight"
              highlight-current-row
              @row-click="handleCacheValue"
              style="width: 100%"
              :refresh="() => (cacheKeys)"
            >
              <template #actions="scope">
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleClearCacheKey(scope.row)"
                ></el-button>
              </template>
            </qt-table>
          </qt-wrap>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card :bordered="false" style="height: calc(100vh - 125px)">
          <template #header>
            <Document style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cacheList.cacheContent') }}</span>
            <el-button
              link
              type="primary"
              icon="Refresh"
              @click="handleClearCacheAll()"
              style="float: right; padding: 3px 0"
            >{{ td('sys.monitor.cacheList.clearAll') }}</el-button>
          </template>
          <el-form :model="cacheForm">
            <el-row :gutter="32">
              <el-col :offset="1" :span="22">
                <el-form-item :label="td('sys.monitor.cacheList.cacheName') + ':'" prop="cacheName">
                  <el-input v-model="cacheForm.cacheName" :readOnly="true" />
                </el-form-item>
              </el-col>
              <el-col :offset="1" :span="22">
                <el-form-item :label="td('sys.monitor.cacheList.cacheKeyName') + ':'" prop="cacheKey">
                  <el-input v-model="cacheForm.cacheKey" :readOnly="true" />
                </el-form-item>
              </el-col>
              <el-col :offset="1" :span="22">
                <el-form-item :label="td('sys.monitor.cacheList.cacheContent') + ':'" prop="cacheValue">
                  <el-input
                    v-model="cacheForm.cacheValue"
                    type="textarea"
                    :rows="8"
                    :readOnly="true"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="CacheList">
import useDefaultLang from "@/composables/useDefaultLang";
import { listCacheName, listCacheKey, getCacheValue, clearCacheName, clearCacheKey, clearCacheAll } from "@/api/system/monitor/cache.js";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const cacheNames = ref([]);
const cacheKeys = ref([]);
const cacheForm = ref({});
const loading = ref(true);
const subLoading = ref(false);
const nowCacheName = ref("");
const tableHeight = ref(window.innerHeight - 200);

/** Query cache name list */
function getCacheNames() {
  loading.value = true;
  listCacheName().then(response => {
    cacheNames.value = response.data;
    loading.value = false;
  });
}

/** Refresh the cached name list */
function refreshCacheNames() {
  getCacheNames();
  proxy.$modal.msgSuccess(td('sys.monitor.cacheList.refreshSuccess'));
}

/** Clear cache of specified name */
function handleClearCacheName(row) {
  clearCacheName(row.cacheName).then(response => {
    proxy.$modal.msgSuccess(td('sys.monitor.cacheList.clearNameSuccess', '', { name: row.cacheName }));
    getCacheKeys();
  });
}

/** Query the cache key list */
function getCacheKeys(row) {
  const cacheName = row !== undefined ? row.cacheName : nowCacheName.value;
  if (cacheName === "") {
    return;
  }
  subLoading.value = true;
  listCacheKey(cacheName).then(response => {
    cacheKeys.value = response.data;
    subLoading.value = false;
    nowCacheName.value = cacheName;
  });
}

/** Refresh the cache key list */
function refreshCacheKeys() {
  getCacheKeys();
  proxy.$modal.msgSuccess(td('sys.monitor.cacheList.refreshKeySuccess'));
}

/** Clear cache of specified key name */
function handleClearCacheKey(cacheKey) {
  clearCacheKey(cacheKey).then(response => {
    proxy.$modal.msgSuccess(td('sys.monitor.cacheList.clearKeySuccess', '', { key: cacheKey }));
    getCacheKeys();
  });
}

/** List prefix removal */
function nameFormatter(row) {
  return row.cacheName.replace(":", "");
}

/** Key name prefix removal */
function keyFormatter(cacheKey) {
  return cacheKey.replace(nowCacheName.value, "");
}

/** Query cache content details */
function handleCacheValue(cacheKey) {
  getCacheValue(nowCacheName.value, cacheKey).then(response => {
    cacheForm.value = response.data;
  });
}

/** Clear all cache */
function handleClearCacheAll() {
  clearCacheAll().then(response => {
    proxy.$modal.msgSuccess(td('sys.monitor.cacheList.clearAllSuccess'));
  });
}

getCacheNames();

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    type: "index",
    minWidth: 80,
  },
  {
    label: unref(td)('sys.monitor.cacheList.cacheName'),
    align: "center",
    prop: "cacheName",
    showOverflowTooltip: true,
    formatter: nameFormatter,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.operation'),
    width: 60,
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
    minWidth: 60,
  }
]));

const tableColumns2 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    type: "index",
    minWidth: 80,
  },
  {
    label: unref(td)('sys.monitor.cacheList.cacheKeyName'),
    align: "center",
    showOverflowTooltip: true,
    formatter: keyFormatter,
  },
  {
    label: unref(td)('common.texts.operation'),
    width: 60,
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
    minWidth: 60,
  }
]));
</script>
