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
    <el-aside :style="{ width: `${leftWidth}px`, marginLeft: leftWidth == 0 ? '-15px' : '0px', }" class="left-pane">
        <div class="left-tree">
            <div class="head-container">
                <el-tree
                  class="dept-tree"
                  :data="deptOptions"
                  :props="{ label: 'name', children: 'children' }"
                  :filter-node-method="filterNode"
                  ref="deptTreeRef"
                  node-key="id"
                  highlight-current
                  :default-expanded-keys="expandedKeys"
                  @node-click="handleNodeClick"
                  :default-expand-all="defaultExpand"
                >
                    <template #default="{ node }">
                        <span class="custom-tree-node">
                            <!-- 系统图标：有子节点用文件夹，叶子节点用文件图标 -->
                            <img
                              class="node-icon"
                              :src="getNodeIcon(node)"
                              alt=""
                            />
                            <span class="treelable" @click="getNode(node)">
                                {{ node.label }}
                            </span>
                        </span>
                    </template>
                </el-tree>
            </div>
        </div>
    </el-aside>
</template>

<script setup>
import { ref, defineProps, defineEmits, watch, getCurrentInstance } from "vue";

import folderOpenIcon from "@/assets/common/icons/tree/folder-open.svg";
import folderCloseIcon from "@/assets/common/icons/tree/folder-close.svg";
import fileIcon from "@/assets/common/icons/tree/file.svg";

// 节点图标：有子节点用系统文件夹图标（展开/收起），叶子节点用系统文件图标
function getNodeIcon(node) {
    if (!node) return fileIcon;
    const hasChildren = (node.childNodes?.length || 0) > 0;
    if (hasChildren || node.level === 1) {
        return node.expanded ? folderOpenIcon : folderCloseIcon;
    }
    return fileIcon;
}

const { proxy } = getCurrentInstance();

const props = defineProps({
    deptOptions: { type: Array, default: undefined },
    leftWidth: {
        type: Number,
        default: 300,
    },
    placeholder: {
        type: String,
        default: '',
      },
    defaultExpand: {
        type: Boolean,
        default: false,
    },
});

const emit = defineEmits(["nodeClick", "update:deptName", "update:leftWidth"]);

const deptName = ref("");
const deptTreeRef = ref(null);
const leftWidth = ref(props.leftWidth);
const expandedKeys = ref([]);

// After deptOptions is loaded, set the first-level node expansion
watch(
    () => props.deptOptions,
    (val) => {
        if (Array.isArray(val) && val.length > 0) {
            expandedKeys.value = val.map((item) => item.id); // Expand the first layer
        }
    },
    { immediate: true }
);

// Filter nodes
const filterNode = (value, data) => {
    if (!value) return true;
    return data.name.indexOf(value) !== -1;
};

watch(deptName, (val) => {
    if (deptTreeRef.value) {
        deptTreeRef.value.filter(val);
    }
});

watch(
    () => props.leftWidth,
    (val) => {
        leftWidth.value = val;
    }
);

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
        requestAnimationFrame(() => { });
    }
};

// Collapse and expand
const toggleCollapse = () => {
    if (leftWidth.value === 0) {
        leftWidth.value = 300;
    } else {
        leftWidth.value = 0;
    }
    emit("update:leftWidth", leftWidth.value);
};

function handleNodeClick(data) {
    emit("nodeClick", data);
}

const getNode = (node) => {
    console.log(node);
};

const resetTree = () => {
    if (deptTreeRef.value) {
        proxy.$refs.deptTreeRef.setCurrentKey(null);
    }
};

defineExpose({ resetTree });
</script>

<style scoped lang="scss">
@import '@/styles/common/tree-expand-icon.scss';

.left-pane {
    background-color: var(--qt-surface-background);
    overflow: hidden;
    height: 660px;
    display: flex;
    flex-direction: column;
}

.left-tree {
    padding: 15px;
    flex: 1;
    overflow-y: auto;
    /* Exceeding display scroll bar */
    scrollbar-width: thin;
}

.left-tree::-webkit-scrollbar {
    width: 6px;
}

.left-tree::-webkit-scrollbar-thumb {
    background-color: rgba(0, 0, 0, 0.2);
    border-radius: 3px;
}

.left-tree::-webkit-scrollbar-track {
    background: transparent;
}

.custom-tree-node {
    width: 100%;
    display: flex;
    align-items: center;
    padding: 0 var(--qt-space-3) 0 0;

    .node-icon {
        width: 18px;
        height: 18px;
        flex: none;
        object-fit: contain;
    }

    .treelable {
        margin-left: 10px;
        flex: 1;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        font-family: PingFang SC;
        font-weight: var(--qt-font-weight-regular);
        font-size: var(--qt-font-size-base);
        color: rgba(0, 0, 0, 0.85);
    }
}

.resize-bar {
    height: 660px;
    cursor: ew-resize;
    display: flex;
    align-items: center;
    justify-content: center;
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

:deep(.dept-tree) {
    // 展开箭头沿用系统统一样式（行内小折角，位于图标左侧）
    @include dept-tree-expand-icon;

    &.el-tree--highlight-current .el-tree-node.is-current>.el-tree-node__content {
        background: rgba(51, 103, 252, 0.06) !important;
        border: none;

        .custom-tree-node .treelable {
            color: var(--qt-primary);
        }
    }
}
</style>
