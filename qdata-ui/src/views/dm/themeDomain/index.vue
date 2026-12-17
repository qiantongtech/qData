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
  <div class="app-container theme-domain-page" ref="app-container">
    <qt-guide-tip tip-id="dm/themeDomain.list" />
    <el-container v-loading="boardLoading" class="theme-domain-layout">
      <qt-tree :show-count="true" ref="deptTreeRef" :dept-options="dataSections"
        placeholder="请输入数据板块名称" title="数据板块" node-key="id"
        :tree-props="treeProps" :editable="false" :show-search="true"
        wrapHeightClass=".main-content" @node-click="handleDataSectionClick"
      />
      <el-main class="main-content">
        <div v-if="loadError" class="page-state">
          <el-text type="danger">{{ loadError }}</el-text>
          <el-button type="primary" plain @click="loadDataBoards">重新加载</el-button>
        </div>
        <el-empty v-else-if="!boardLoading && !currentDataSection" description="暂无可用数据板块" />
        <theme-domain-manager
          v-if="currentDataSection"
          :key="currentDataSectionViewKey"
          :data-section-id="currentDataSectionId"
          :data-section-name="currentDataSection.name || ''"
          @statisticsChanged="refreshCounts"
          @detail="handleDetail"
          @resetSection="handleResetSection"
        />
      </el-main>
    </el-container>
  </div>
</template>

<script setup name="ThemeDomain">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { listDataSections } from "@/api/dm/themeDomain/themeDomain.js";
import QtTree from "@/components/QtTree";
import ThemeDomainManager from "./components/themeDomainManager.vue";

const ALL_SECTION_ID = "all";
const route = useRoute();
const router = useRouter();
const deptTreeRef = ref(null);
const dataSections = ref([]);
const currentDataSection = ref(null);
const currentDataSectionId = computed(() => {
  const id = currentDataSection.value?.id;
  return id == null || id === ALL_SECTION_ID ? "" : String(id);
});
const currentDataSectionViewKey = computed(() => `section-${currentDataSectionId.value || ALL_SECTION_ID}`);
const treeProps = { label: "name", children: "children" };
const boardLoading = ref(false);
const loadError = ref("");
let boardRequestVersion = 0;

async function loadDataBoards() {
  const version = ++boardRequestVersion;
  boardLoading.value = true;
  loadError.value = "";
  try {
    const response = await listDataSections({ withTotal: true });
    if (version !== boardRequestVersion) return;
    dataSections.value = [{
      id: ALL_SECTION_ID,
      name: "主题域类目",
      count: response.data.total,
      children: Array.isArray(response?.data?.nodes)
        ? [...response.data.nodes].sort((a, b) => String(b.createTime ?? "").localeCompare(String(a.createTime ?? "")))
        : [],
    }];
    const routeSection = getRouteDataSection();
    currentDataSection.value = routeSection || dataSections.value[0] || null;
    await nextTick();
    if (routeSection) deptTreeRef.value?.setCurrentKey(routeSection.id);
  } catch (error) {
    if (version !== boardRequestVersion) return;
    dataSections.value = [];
    currentDataSection.value = null;
    loadError.value = `数据板块加载失败：${error?.message || "请稍后重试"}`;
  } finally {
    if (version === boardRequestVersion) boardLoading.value = false;
  }
}

async function refreshCounts() {
  try {
    const response = await listDataSections({ withTotal: true });
    if (dataSections.value[0]) dataSections.value[0].count = response.data.total;
    const counts = new Map((response.data.nodes || []).map(section => [String(section.id), section.themeDomainCount]));
    for (const section of dataSections.value[0]?.children || []) {
      section.themeDomainCount = counts.get(String(section.id)) ?? 0;
    }
  } catch { /* 请求失败保留当前类目数量，下次刷新重试。 */ }
}

function handleDataSectionClick(dataSection) {
  if (dataSection?.id == null) return;
  currentDataSection.value = dataSection;
}

async function handleResetSection() {
  const root = dataSections.value[0] || null;
  currentDataSection.value = root;
  await nextTick();
  deptTreeRef.value?.setCurrentKey(null);
}

function getRouteDataSection() {
  const routeId = route.query.dataSectionId ?? route.query.dataBoardId;
  if (routeId === undefined || routeId === null || routeId === "") return null;
  return findDataSectionById(dataSections.value, routeId);
}

function findDataSectionById(nodes, id) {
  for (const node of nodes) {
    if (String(node.id) === String(id)) return node;
    const match = findDataSectionById(node.children || [], id);
    if (match) return match;
  }
  return null;
}

function handleDetail(row) {
  router.push({ path: "/dm/themeDomain/detail", query: { id: row.id } });
}

watch(() => [route.query.dataSectionId, route.query.dataBoardId], async () => {
  const board = getRouteDataSection();
  if (!board) return;
  currentDataSection.value = board;
  await nextTick();
  deptTreeRef.value?.setCurrentKey(board.id);
});
onMounted(loadDataBoards);
onBeforeUnmount(() => { boardRequestVersion += 1; });
</script>
<style scoped>
.theme-domain-page, .theme-domain-layout { min-width: 0; }
.page-state { display: flex; align-items: center; gap: var(--qt-space-3); min-height: 120px; justify-content: center; }
</style>
