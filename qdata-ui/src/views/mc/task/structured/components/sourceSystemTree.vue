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
  <el-aside
    :style="{
      width: `${leftWidth}px`,
      marginLeft: leftWidth == 0 ? '-15px' : '0px',
      '--qt-wrap-height': qtWrapheight,
    }"
    class="left-pane"
  >
    <div class="left-tree">
      <div class="head-container mb10">
        <el-input
          class="filter-tree"
          size="large"
          v-model="filterText"
          :placeholder="td('mc.task.structured.sourceSystemPlaceholder')"
          clearable
          prefix-icon="Search"
        />
      </div>
      <div class="tree-wrapper" v-loading="loading">
        <el-tree
          v-if="treeData.length > 0"
          ref="treeRef"
          :data="treeData"
          :props="defaultProps"
          node-key="nodeKey"
          highlight-current
          :default-expanded-keys="defaultExpandedKeys"
          :filter-node-method="filterNode"
          @node-click="handleNodeClick"
          class="dept-tree"
        >
          <template #default="{ node, data }">
            <span class="custom-tree-node">
              <!-- Level 1 nodes - folder icon -->
              <img
                v-if="node.level === 1"
                class="node-icon"
                :src="node.expanded ? folderOpenIcon : folderCloseIcon"
                alt=""
              />
              <!-- Level 2 nodes - use the icon corresponding to type -->
              <img
                v-else-if="node.level == 2"
                :src="getDatasourceIcon(data.datasourceType)"
                class="node-icon"
              />

              <!-- Level 3 and above nodes - use the leaf node icon -->
              <qt-svg-icon v-else icon-class="zbzc" class="node-icon colorwxz" />

              <span class="treelabel"> {{ node.label }} </span>
            </span>
          </template>
        </el-tree>
        <el-empty
          v-else-if="!loading"
          :description="td('common.noData')"
          :image-size="40"
        />
      </div>
    </div>
  </el-aside>

  <!-- drag bar -->
  <div class="resize-bar" @mousedown="startResize">
    <div class="resize-handle-sx">
      <span class="zjsx"></span>
      <el-icon
        v-if="leftWidth == 0"
        @click.stop="toggleCollapse"
        class="collapse-icon"
      >
        <ArrowRight />
      </el-icon>
      <el-icon v-else class="collapse-icon" @click.stop="toggleCollapse">
        <ArrowLeft />
      </el-icon>
    </div>
  </div>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
import { ref, watch, onMounted, onUnmounted, nextTick } from "vue";

import {
  ArrowRight,
  ArrowLeft,
  Search,
  FolderOpened,
  Folder,
} from "@element-plus/icons-vue";

import { sourceSystemTree } from "@/api/mc/task/task";
import { getDatasourceIcon } from "@/utils/datasource";
import folderOpenIcon from "@/assets/common/icons/tree/folder-open.svg";
import folderCloseIcon from "@/assets/common/icons/tree/folder-close.svg";

const props = defineProps({
  initialLeftWidth: {
    type: Number,
    default: 300,
  },
});

const emit = defineEmits(["nodeClick", "dataLoaded", "update:leftWidth"]);

const treeRef = ref(null);
const filterText = ref("");
const treeData = ref([]);
const flatData = ref([]);
const defaultExpandedKeys = ref([]);
const loading = ref(false);
const leftWidth = ref(props.initialLeftWidth);
const qtWrapheight = ref("86vh");
let resizeObserver = null;

const defaultProps = {
  children: "children",
  label: "name",
};

// Drag and drop logic
const isResizing = ref(false);
let startX = 0;
const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  document.addEventListener("mousemove", updateResize);
  document.addEventListener("mouseup", stopResize);
};
const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener("mousemove", updateResize);
  document.removeEventListener("mouseup", stopResize);
};
const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX;
    leftWidth.value += delta;
    startX = event.clientX;
  }
};

// Collapse and expand
const toggleCollapse = () => {
  leftWidth.value = leftWidth.value === 0 ? props.initialLeftWidth : 0;
  emit("update:leftWidth", leftWidth.value);
};

// High level of monitoring logic
const getQtWrapHeight = () => {
  const element = document.querySelector(".qt-wrap");
  if (element) {
    qtWrapheight.value = element.offsetHeight + "px";
  } else {
    qtWrapheight.value = "86vh";
  }
};

watch(filterText, (val) => {
  if (treeRef.value) {
    treeRef.value.filter(val);
  }
});

const filterNode = (value, data) => {
  if (!value) return true;
  return data.name.includes(value);
};

const handleNodeClick = (data) => {
  emit("nodeClick", data);
};

const getTreeData = () => {
  loading.value = true;
  sourceSystemTree()
    .then((res) => {
      loading.value = false;
      if (!res || !res.data) {
        treeData.value = [];
        flatData.value = [];
        return;
      }
      const formatData = (list) => {
        if (!Array.isArray(list)) return [];
        return list.map((item) => {
          const node = {
            ...item,
            nodeKey: `${item.type}_${item.id}`,
          };
          if (item.children && item.children.length > 0) {
            node.children = formatData(item.children);
          }
          return node;
        });
      };
      treeData.value = formatData(res.data);

      // Get the key of the first-level node for default expansion
      const getExpandedKeys = (list, level = 1) => {
        if (!Array.isArray(list)) return [];
        let keys = [];
        list.forEach((item) => {
          if (level === 1) {
            keys.push(item.nodeKey);
          }
          if (item.children && item.children.length > 0) {
            keys = keys.concat(getExpandedKeys(item.children, level + 1));
          }
        });
        return keys;
      };
      defaultExpandedKeys.value = getExpandedKeys(treeData.value);

      // Flatten data for lookups
      const flatten = (list) => {
        if (!Array.isArray(list)) return [];
        let result = [];
        list.forEach((item) => {
          result.push(item);
          if (item.children && item.children.length > 0) {
            result = result.concat(flatten(item.children));
          }
        });
        return result;
      };
      flatData.value = flatten(treeData.value);
      emit("dataLoaded", {
        treeData: treeData.value,
        flatData: flatData.value,
      });
    })
    .catch((err) => {
      loading.value = false;
      console.error("Failed to fetch source system tree:", err);
    });
};

onMounted(() => {
  getTreeData();
  getQtWrapHeight();

  const targetElement = document.querySelector(".qt-wrap");
  if (targetElement) {
    resizeObserver = new ResizeObserver(() => {
      getQtWrapHeight();
    });
    resizeObserver.observe(targetElement);
  }

  window.addEventListener("resize", getQtWrapHeight);
});

onUnmounted(() => {
  if (resizeObserver) {
    const targetElement = document.querySelector(".qt-wrap");
    if (targetElement) {
      resizeObserver.unobserve(targetElement);
    }
    resizeObserver.disconnect();
  }
  window.removeEventListener("resize", getQtWrapHeight);
});

const resetTree = () => {
  if (treeRef.value) {
    treeRef.value.setCurrentKey(null);
  }
};

defineExpose({
  getTreeData,
  resetTree,
  flatData,
  treeData,
});
</script>

<style lang="scss" scoped>
@import "@/styles/common/tree-expand-icon.scss";

.left-pane {
  background-color: var(--qt-surface-background);
  overflow: hidden;
  height: v-bind(qtWrapheight);
}

.left-tree {
  padding: 15px;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.tree-wrapper {
  flex: 1;
  overflow: auto;
  min-height: 200px;
}

// 展开箭头：与系统树共用同一折角样式
:deep(.dept-tree) {
  @include dept-tree-expand-icon;
}

.el-aside {
  padding: 2px 0px;
  margin-bottom: 0px;
  background-color: var(--qt-page-background);
}

.custom-tree-node {
  width: 100%;
  display: flex;
  align-items: center;
  padding: 0 var(--qt-space-3);
  overflow: hidden;
  min-width: 0;

  .node-icon {
    width: 18px;
    height: 18px;
    margin-right: 6px;
    flex-shrink: 0;
    font-size: 18px;
  }

  .treelabel {
    flex: 1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-regular);
    font-size: var(--qt-font-size-base);
    color: rgba(0, 0, 0, 0.85);
    min-width: 0;
  }
}

.colorxz {
  color: #358cf3;
}

.colorwxz {
  color: #afd1fa;
}

.resize-bar {
  height: v-bind(qtWrapheight);
  cursor: ew-resize;
  background-color: var(--qt-page-background);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 15px;
  flex-shrink: 0;
}

.resize-handle-sx {
  width: 15px;
  text-align: center;
  position: relative;
}

.zjsx {
  display: none;
  width: 5px;
  height: 50px;
  border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}

.collapse-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 28px;
  color: #aaa;
  cursor: pointer;
  z-index: 10;
  padding: 5px;
}
</style>
