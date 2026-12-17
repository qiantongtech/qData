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
  <div
    class="data-asset-sidebar"
    :style="{
      '--qt-wrap-height': qtWrapheight,
    }"
  >
    <div class="search-box">
      <el-input
        v-model="searchText"
        placeholder="请输入要搜索的内容"
        clearable
        :prefix-icon="Search"
        class="search-input"
        @keyup.enter="handleSidebarSearch"
        @clear="handleSidebarSearch"
      />
    </div>
    <div class="divider"></div>
    <div class="filter-section">
      <h3 class="section-title">类型筛选</h3>
      <div
        v-for="dict in da_asset_mart_type"
        :key="dict.value"
        class="filter-item"
      >
        <el-checkbox
          v-model="checkedTypes[dict.value]"
          @change="handleTypeChange"
        >
          {{ dict.label }}
        </el-checkbox>
      </div>
    </div>
    <div class="divider"></div>
    <div class="permission-section">
      <h3 class="section-title">我的权限</h3>
      <div class="filter-item">
        <el-radio v-model="permissionFilter" label="all">全部可见</el-radio>
      </div>
      <div class="filter-item">
        <el-radio v-model="permissionFilter" label="authorized"
          >仅看已获授权</el-radio
        >
      </div>
    </div>
    <div class="divider"></div>
    <div class="topic-section">
      <h3 class="section-title">推荐专题</h3>
      <div
        v-for="(topic, index) in topicList"
        :key="topic.key"
        class="topic-item"
        :class="{ active: currentTopic === topic.key }"
        @click="selectTopic(topic.key)"
      >
        <span class="topic-title">{{ topic.title }}</span>
        <span class="topic-count">{{ topic.count }}</span>
      </div>
    </div>
    <div class="divider"></div>
    <div class="nav-section">
      <h3 class="section-title">数据集市导航</h3>
      <div class="nav-tree-container" v-loading="treeLoading">
        <qt-tree
          ref="navTreeRef"
          :deptOptions="treeData"
          :config="{ showSearch: false, resizable: false, collapsible: false }"
          :defaultExpandedKeys="expandedKeys"
          class="sidebar-dept-tree"
          @node-click="handleTreeNodeClick"
          @node-expand="handleTreeNodeExpand"
          @node-collapse="handleTreeNodeCollapse"
        >
        </qt-tree>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Search } from "@element-plus/icons-vue";
import {
  ref,
  getCurrentInstance,
  onMounted,
  onUnmounted,
  watch,
  nextTick,
} from "vue";
import { listAssetMartCat } from "@/api/da/assetMartCat/assetMartCat";
import QtTree from "@/components/QtTree/index.vue";

const props = defineProps({
  selectedTypes: {
    type: Array,
    default: () => [],
  },
});

const { proxy } = getCurrentInstance();
const { da_asset_mart_type } = proxy.useDict("da_asset_mart_type");
const searchText = ref("");
const checkedTypes = ref({});
const permissionFilter = ref("all");
const currentTopic = ref("featured");
const topicList = ref([
  { key: "featured", title: "重点推荐", count: 12 },
  { key: "highAccess", title: "高频接入", count: 16 },
  { key: "new", title: "新上线资产", count: 8 },
]);

watch(searchText, (val) => {
  if (navTreeRef.value && navTreeRef.value.deptTreeRef) {
    navTreeRef.value.deptTreeRef.filter(val);
  }
});
const treeData = ref([]);
const treeLoading = ref(false);
const navTreeRef = ref(null);
const expandedKeys = ref([]);
const currentTreeNodeKey = ref(null);

const qtWrapheight = ref("86vh");
let resizeObserver = null;

const getQtWrapHeight = () => {
  console.log("开始查找元素...");

  const qtWrap = document.querySelector(".qt-wrap");
  const elMain = document.querySelector(".el-main");
  const contentWrapper = document.querySelector(".content-wrapper");
  const mainContent = document.querySelector(".main-content");
  const pageContent = document.querySelector(".page-content");
  const dataHubPage = document.querySelector(".data-hub-page");

  console.log("查找结果:", {
    qtWrap: !!qtWrap,
    elMain: !!elMain,
    contentWrapper: !!contentWrapper,
    mainContent: !!mainContent,
    pageContent: !!pageContent,
    dataHubPage: !!dataHubPage,
  });

  const element =
    contentWrapper ||
    qtWrap ||
    elMain ||
    mainContent ||
    pageContent ||
    dataHubPage;

  if (element) {
    qtWrapheight.value = element.offsetHeight + "px";
    console.log(
      "获取到的高度:",
      qtWrapheight.value,
      "元素:",
      element.className || element.tagName
    );
  } else {
    qtWrapheight.value = "86vh";
    console.log("未找到元素，使用默认高度");
  }
};

const emit = defineEmits([
  "search",
  "type-change",
  "permission-change",
  "topic-change",
  "nav-click",
]);

const handleTypeChange = () => {
  const selectedTypes = [];
  Object.keys(checkedTypes.value).forEach((key) => {
    if (checkedTypes.value[key]) {
      selectedTypes.push(key);
    }
  });
  emit("type-change", selectedTypes);
};

const handleSidebarSearch = () => {
  if (navTreeRef.value && navTreeRef.value.deptTreeRef) {
    navTreeRef.value.deptTreeRef.filter(searchText.value);
  }
};

const initCheckedTypes = () => {
  if (
    da_asset_mart_type.value &&
    Array.isArray(da_asset_mart_type.value) &&
    da_asset_mart_type.value.length > 0
  ) {
    checkedTypes.value = {};
    da_asset_mart_type.value.forEach((dict) => {
      checkedTypes.value[dict.value] =
        props.selectedTypes && props.selectedTypes.includes(dict.value);
    });
  }
};

const handlePermissionChange = () => {
  const status = permissionFilter.value === "all" ? null : 3;
  emit("permission-change", status);
};

watch(
  () => props.selectedTypes,
  (newTypes) => {
    console.log("Sidebar 接收到的类型:", newTypes);
    if (
      da_asset_mart_type.value &&
      Array.isArray(da_asset_mart_type.value) &&
      da_asset_mart_type.value.length > 0
    ) {
      checkedTypes.value = {};
      da_asset_mart_type.value.forEach((dict) => {
        checkedTypes.value[dict.value] =
          newTypes && newTypes.includes(dict.value);
      });
    }
  },
  { immediate: true, deep: true }
);

watch(permissionFilter, () => {
  handlePermissionChange();
});

const selectTopic = (topic) => {
  currentTopic.value = topic;
  emit("topic-change", topic);
};

const getTreeData = () => {
  treeLoading.value = true;
  listAssetMartCat()
    .then((response) => {
      if (response && response.data) {
        const tree = proxy.handleTree(response.data, "id", "parentId");
        treeData.value = tree;
        if (expandedKeys.value.length === 0 && treeData.value) {
          expandedKeys.value = treeData.value.map((item) => item.id);
        }
      }
    })
    .catch((error) => {
      console.error("获取树数据失败:", error);
    })
    .finally(() => {
      treeLoading.value = false;
    });
};

watch(
  da_asset_mart_type,
  () => {
    initCheckedTypes();
  },
  { immediate: true }
);

const handleTreeNodeClick = (data) => {
  currentTreeNodeKey.value = data.id;
  emit("nav-click", data);
};

const handleTreeNodeExpand = (data) => {
  if (!expandedKeys.value.includes(data.id)) {
    expandedKeys.value.push(data.id);
  }
};

const handleTreeNodeCollapse = (data) => {
  const index = expandedKeys.value.indexOf(data.id);
  if (index > -1) {
    expandedKeys.value.splice(index, 1);
  }
};

onMounted(() => {
  getTreeData();

  nextTick(() => {
    setTimeout(() => {
      getQtWrapHeight();

      const qtWrap = document.querySelector(".qt-wrap");
      const elMain = document.querySelector(".el-main");
      const contentWrapper = document.querySelector(".content-wrapper");
      const mainContent = document.querySelector(".main-content");
      const pageContent = document.querySelector(".page-content");
      const dataHubPage = document.querySelector(".data-hub-page");

      const targetElement =
        contentWrapper ||
        qtWrap ||
        elMain ||
        mainContent ||
        pageContent ||
        dataHubPage;

      if (targetElement) {
        resizeObserver = new ResizeObserver(() => {
          getQtWrapHeight();
        });
        resizeObserver.observe(targetElement);
      }

      window.addEventListener("resize", getQtWrapHeight);
    }, 200);
  });
});

onUnmounted(() => {
  if (resizeObserver) {
    const qtWrap = document.querySelector(".qt-wrap");
    const elMain = document.querySelector(".el-main");
    const contentWrapper = document.querySelector(".content-wrapper");
    const mainContent = document.querySelector(".main-content");
    const pageContent = document.querySelector(".page-content");
    const dataHubPage = document.querySelector(".data-hub-page");
    const targetElement =
      contentWrapper ||
      qtWrap ||
      elMain ||
      mainContent ||
      pageContent ||
      dataHubPage;

    if (targetElement) {
      resizeObserver.unobserve(targetElement);
    }
    resizeObserver.disconnect();
  }
  window.removeEventListener("resize", getQtWrapHeight);
});
</script>

<style lang="scss" scoped>
.data-asset-sidebar {
  background-color: rgba(255, 255, 255, 1);
  border-radius: var(--qt-radius-small);
  width: 100%;
  max-width: 314px;
  min-width: 260px;
  max-height: var(--qt-wrap-height);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  scrollbar-width: thin;
  -ms-overflow-style: none;

  .search-box {
    width: calc(100% - 40px);
    margin: var(--qt-space-5);
    margin-bottom: 0;
  }

  .divider {
    background-color: rgba(0, 0, 0, 0.06);
    width: 100%;
    height: 1px;
    margin-top: var(--qt-space-5);
  }

  .filter-section,
  .permission-section,
  .topic-section,
  .nav-section {
    padding: 0 var(--qt-space-5);
  }

  .section-title {
    width: auto;
    height: 20px;
    overflow-wrap: break-word;
     color: var(--qt-text-primary) ;
    font-size: var(--qt-font-size-base);
    font-family: PingFangSC-Semibold;
    font-weight: 600;
    text-align: left;
    white-space: nowrap;
    line-height: 20px;
    margin: var(--qt-space-5) 0 0 0;
  }

  .filter-item {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: 10px;
    margin-top: 10px;
    cursor: pointer;

    &:hover {
      background-color: rgba(var(--qt-primary-rgb), 0.04);
    }
  }

  .topic-item {
    background-color: rgba(0, 0, 0, 0.02);
    border-radius: var(--qt-radius-small);
    width: 100%;
    height: 33px;
    border: 1px solid rgba(0, 0, 0, 0.1);
    margin-top: 10px;
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    padding: 0 var(--qt-space-5);
    cursor: pointer;
    box-sizing: border-box;

    &:first-of-type {
      margin-top: var(--qt-space-5);
    }

    &.active {
      background-color: var(--qt-primary-light);
      border-color: rgba(var(--qt-primary-rgb), 0.2);

      .topic-title,
      .topic-count {
        color: var(--qt-primary);
      }
    }

    .topic-title {
      height: 20px;
      overflow-wrap: break-word;
      color: rgba(0, 0, 0, 0.65);
      font-size: var(--qt-font-size-base);
      font-weight: var(--qt-font-weight-regular);
      text-align: left;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      line-height: 20px;
    }

    .topic-count {
      height: 20px;
      overflow-wrap: break-word;
      color: rgba(0, 0, 0, 0.65);
      font-size: var(--qt-font-size-base);
      font-weight: var(--qt-font-weight-regular);
      text-align: left;
      white-space: nowrap;
      line-height: 20px;
      flex-shrink: 0;
      margin-left: 10px;
    }
  }

  .sidebar-dept-tree {
    :deep(.left-pane) {
      width: 100% !important;
      margin-left: 0 !important;
    }
    :deep(.left-tree) {
      padding: 0;
      max-height: none;
      overflow: visible;
    }
    :deep(.resize-bar) {
      display: none;
    }
    :deep(.custom-tree-node) {
      padding: 0 var(--qt-space-3) 0 0px;
    }
    :deep(.treelabel) {
      margin-left: 6px;
    }
  }

  .nav-tree-container {
    margin-top: 10px;
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    overflow-x: hidden;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .nav-tree-container::-webkit-scrollbar {
    display: none;
    width: 0;
    height: 0;
  }




}

:deep(.search-input) {
  width: 274px;
  height: 40px;
}



@media screen and (max-width: 1200px) {
  .data-asset-sidebar {
    max-width: 100%;
    min-width: 100%;
    max-height: none;

    .search-box {
      width: calc(100% - 40px);
    }
  }

  :deep(.search-input) {
    width: 100%;
  }
}

@media screen and (max-width: 768px) {
  .data-asset-sidebar {
    .search-box,
    .filter-section,
    .permission-section,
    .topic-section,
    .nav-section {
      padding: 0 15px;
    }

    .search-box {
      width: calc(100% - 30px);
      margin: 15px;
      margin-bottom: 0;
    }

    .section-title {
      font-size: 13px;
      margin-top: 15px;
    }

    .divider {
      margin-top: 15px;
    }

    .topic-item {
      padding: 0 15px;
      height: 30px;

      .topic-title,
      .topic-count {
        font-size: 13px;
      }
    }

    .custom-tree-node {
      padding: 0 var(--qt-space-2);

      .tree-label {
        font-size: 13px;
      }
    }
  }
}
</style>
