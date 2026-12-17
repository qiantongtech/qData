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
        :style="{ width: `${leftWidth}px`, marginLeft: leftWidth == 0 ? '-15px' : '0px' }"
        class="left-pane"
    >
        <div class="left-tree">
            <div class="head-container" v-if="props.showFilter">
                <el-input
                    class="filter-tree"
                    size="large"
                    v-model="deptName"
                    :placeholder="placeholder"
                    clearable
                    prefix-icon="Search"
                />
            </div>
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
                    <template #default="{ node, data }">
                        <span class="custom-tree-node">
                            <img
                                class="node-icon"
                                src="@/assets/modules/da/icons/asset/icon-file-folder.svg"
                                alt=""
                                v-if="node.expanded && node.childNodes.length"
                            />
                            <img
                                class="node-icon"
                                src="@/assets/modules/da/icons/asset/icon-file-folder.svg"
                                alt=""
                                v-if="!node.expanded && node.childNodes.length"
                            />
                            <!-- child -->
                            <img
                                class="child-icon"
                                src="@/assets/modules/da/icons/asset/icon-file.svg"
                                alt=""
                                v-show="!node.isCurrent && node.childNodes.length == 0"
                            />
                            <img
                                class="child-icon"
                                src="@/assets/modules/da/icons/asset/icon-file.svg"
                                alt=""
                                v-show="node.isCurrent && node.childNodes.length == 0"
                            />
                            <span class="treelable">
                                {{ node.label }}
                            </span>
                        </span>
                    </template>
                </el-tree>
            </div>
        </div>
    </el-aside>

    <!-- drag bar -->
    <div class="resize-bar" @mousedown="startResize">
        <div class="resize-handle-sx">
            <span class="zjsx"></span>
            <el-icon v-if="leftWidth == 0" @click.stop="toggleCollapse" class="collapse-icon">
                <ArrowRight />
            </el-icon>
            <el-icon v-else class="collapse-icon" @click.stop="toggleCollapse">
                <ArrowLeft />
            </el-icon>
        </div>
    </div>
</template>

<script setup>
    import { ref, defineProps, defineEmits, watch } from 'vue';
    const props = defineProps({
        deptOptions: Array,
        leftWidth: {
            type: Number,
            default: 300
        },
        placeholder: {
            type: String,
            default: '请输入部门名称'
        },
        defaultExpand: {
            type: Boolean,
            default: false
        },
        height: {
            type: String,
            default: '87vh'
        },
        showFilter: {
            type: Boolean,
            default: true
        }
    });

    const emit = defineEmits(['node-click', 'update:deptName', 'update:leftWidth']);

    const deptName = ref('');
    const deptTreeRef = ref(null);
    const leftWidth = ref(props.leftWidth);
    const expandedKeys = ref([]);

    // After deptOptions is loaded, set the first-level node expansion
    watch(
        () => props.deptOptions,
        (val) => {
            if (Array.isArray(val) && val.length > 0) {
                expandedKeys.value = val.map((item) => item.id); // Expand only the first layer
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
        document.addEventListener('mousemove', updateResize);
        document.addEventListener('mouseup', stopResize);
    };
    const stopResize = () => {
        isResizing.value = false;
        document.removeEventListener('mousemove', updateResize);
        document.removeEventListener('mouseup', stopResize);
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
        if (leftWidth.value === 0) {
            leftWidth.value = 300;
        } else {
            leftWidth.value = 0;
        }
        emit('update:leftWidth', leftWidth.value);
    };

    function handleNodeClick(data) {
        emit('node-click', data);
    }

    const resetTree = () => {
        if (deptTreeRef.value) {
            deptTreeRef.value.setCurrentKey(null);
        }
    };

    defineExpose({ resetTree });
</script>

<style scoped lang="scss">
    .left-wrapper {
        display: flex;
        height: 100%;
    }

    .left-pane {
        background-color: var(--qt-surface-background);
        overflow: hidden;
        display: flex;
        flex-direction: column;
        padding: 0;
        margin-bottom: 0;
    }

    .left-tree {
        height: 72vh;
        padding: 15px;
        scrollbar-width: none;
        -ms-overflow-style: none;
        box-shadow: none !important;
        background-color: var(--qt-surface-background);
        border-radius: 0;
        width: auto;
    }

    .el-aside {
        padding: 0;
        margin-bottom: 0;
        background-color: var(--qt-surface-background);
    }

    .custom-tree-node {
        width: 100%;
        display: flex;
        align-items: center;
        padding: 0 36px 0 var(--qt-space-3);

        .node-icon {
            width: 16px;
            height: 16px;
        }

        .child-icon {
            width: 16px;
            height: 16px;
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
            color: var(--qt-text-primary);
        }
    }

    .resize-bar {
        cursor: ew-resize;
        background-color: var(--qt-page-background);
        display: flex;
        align-items: center;
        justify-content: center;
        height: 72vh;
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

    :deep(.filter-tree) {
        margin-bottom: var(--qt-space-4);

        .el-input__wrapper {
            border: 1px solid var(--el-color-primary);
        }

        .el-input__prefix {
            color: var(--el-color-primary);
        }
    }

    :deep(.dept-tree) {
        &.el-tree--highlight-current .el-tree-node.is-current > .el-tree-node__content {
            background: var(--qt-primary-light) !important;
            border: none;

            .custom-tree-node {
                .treelable {
                    color: var(--el-color-primary);
                }
            }
        }

        .el-tree-node__content {
            position: relative;

            .el-tree-node__expand-icon {
                position: absolute;
                right: 10px;
                color: transparent;
                font-size: 11px;
                width: 11px;
                height: 11px;

                & > svg {
                    background: url('@/assets/modules/da/icons/asset/icon-arrow.svg') no-repeat;
                    background-size: 100% 100%;
                    transform: rotate(-90deg);
                }
            }
        }
    }
</style>
