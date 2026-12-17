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
            width: `${leftWidthModel}px`,
            marginLeft: leftWidthModel === 0 ? '-15px' : '0px',
            '--qt-wrap-height': qtWrapHeight
        }"
        class="left-pane"
    >
        <div class="search-wrapper">
            <el-input
                class="filter-tree"
                v-model="keyword"
                placeholder="请输入目录名称"
                clearable
                prefix-icon="Search"
            />
        </div>
        <div v-if="props.datasourceId" class="left-tree">
            <el-tree
                class="dept-tree"
                :key="treeKey"
                v-loading="treeLoading"
                :props="{ label: 'name', children: 'children', isLeaf: 'leaf' }"
                :filter-node-method="filterNode"
                ref="deptTreeRef"
                node-key="path"
                highlight-current
                lazy
                :load="loadNode"
                :default-expanded-keys="['/']"
                @node-click="handleNodeClick"
            >
                <template #default="{ node, data }">
                    <span class="custom-tree-node">
                        <span class="node-icon-wrapper" v-if="!node.isLeaf || node.level === 1">
                            <img
                                class="node-icon"
                                :src="node.expanded ? folderOpenIcon : folderCloseIcon"
                                alt=""
                            />
                        </span>
                        <span class="node-icon-wrapper" v-else>
                            <img class="node-icon" :src="fileIcon" alt="" />
                        </span>
                        <el-tooltip
                            class="box-item"
                            effect="dark"
                            :content="data.name"
                            placement="top-start"
                        >
                            <span class="treelabel">{{ data.name }}</span>
                        </el-tooltip>

                        <!-- 操作入口 -->
                        <el-dropdown
                            v-if="editable"
                            trigger="click"
                            class="dropdown-wrapper"
                            @command="(cmd) => handleCommand(cmd, data)"
                            @visible-change="(v) => handleDropdownVisibleChange(v, data.path)"
                        >
                            <span
                                class="node-more"
                                :class="{ 'is-active': activeDropdownNodeId === data.path }"
                                @click.stop
                            >
                                <el-icon class="action-icon"><MoreFilled /></el-icon>
                            </span>
                            <template #dropdown>
                                <el-dropdown-menu class="dept-tree-dropdown">
                                    <el-dropdown-item command="add">
                                        <img
                                            class="dept-tree-menu-icon"
                                            :src="menuCreateTaskIcon"
                                            alt=""
                                        />
                                        <span>新增子级</span>
                                    </el-dropdown-item>
                                    <template v-if="data.path !== '/'">
                                        <el-dropdown-item :icon="CopyDocument" command="addSibling"
                                            >新增同级</el-dropdown-item
                                        >
                                        <el-dropdown-item :icon="Edit" command="edit"
                                            >修改</el-dropdown-item
                                        >
                                        <el-dropdown-item
                                            :icon="Delete"
                                            command="delete"
                                            class="delete-item"
                                            >删除</el-dropdown-item
                                        >
                                    </template>
                                </el-dropdown-menu>
                            </template>
                        </el-dropdown>
                    </span>
                </template>
            </el-tree>
        </div>
        <div v-else class="tree-empty-state">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>请选择数据连接</p>
        </div>
    </el-aside>

    <!-- 拖拽栏 -->
    <div class="resize-bar" @mousedown="startResize">
        <div class="resize-handle-sx">
            <span class="zjsx"></span>
            <el-icon v-if="leftWidthModel === 0" @click.stop="toggleCollapse" class="collapse-icon">
                <ArrowRight />
            </el-icon>
            <el-icon v-else class="collapse-icon" @click.stop="toggleCollapse">
                <ArrowLeft />
            </el-icon>
        </div>
    </div>

    <el-dialog
        :title="createDialogTitle"
        v-model="createDialogVisible"
        width="500px"
        draggable
        destroy-on-close
        @closed="closeCreateDialog"
        v-loading="actionLoading"
    >
        <el-form
            ref="createFormRef"
            :model="createForm"
            :rules="createFormRules"
            label-width="80px"
            @submit.prevent
        >
            <el-form-item label="上级目录">
                <el-tree-select
                    v-model="selectedParentPath"
                    :props="{ label: 'name', value: 'path', isLeaf: 'leaf' }"
                    check-strictly
                    filterable
                    clearable
                    lazy
                    :load="loadNode"
                    :key="treeKey"
                    :cache-data="cacheData"
                    placeholder="请选择上级目录"
                    style="width: 100%"
                />
            </el-form-item>
            <el-form-item label="目录名" prop="folderName">
                <el-input
                    v-model="createForm.folderName"
                    placeholder="请输入目录名"
                    clearable
                    @keyup.enter="handleCreateSubmit"
                />
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button :disabled="actionLoading" @click="closeCreateDialog"> 取消 </el-button>
                <el-button type="primary" :loading="actionLoading" @click="handleCreateSubmit">
                    确定
                </el-button>
            </div>
        </template>
    </el-dialog>

    <el-dialog
        title="修改"
        v-model="renameDialogVisible"
        width="500px"
        draggable
        destroy-on-close
        @closed="closeRenameDialog"
        v-loading="actionLoading"
    >
        <el-form
            ref="renameFormRef"
            :model="renameForm"
            :rules="renameFormRules"
            label-width="80px"
            @submit.prevent
        >
            <el-form-item label="目录名" prop="name">
                <el-input
                    v-model="renameForm.name"
                    placeholder="请输入目录名"
                    clearable
                    @keyup.enter="handleRenameSubmit"
                />
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button :disabled="actionLoading" @click="closeRenameDialog"> 取消 </el-button>
                <el-button type="primary" :loading="actionLoading" @click="handleRenameSubmit">
                    确定
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="FileResourceTree">
    import {
        computed,
        getCurrentInstance,
        nextTick,
        reactive,
        ref,
        watch,
        onMounted,
        onUnmounted
    } from 'vue';
    import { ElMessage } from 'element-plus';
    import {
        ArrowRight,
        ArrowLeft,
        MoreFilled,
        CopyDocument,
        Edit,
        Delete
    } from '@element-plus/icons-vue';
    import menuCreateTaskIcon from '@/assets/modules/dpp/icons/developTask/create-task.svg';
    import { useThemeAsset } from '@/utils/theme';
    import {
        getFileResourceTree,
        createFileResourceFolder,
        renameFileResource,
        deleteFileResource
    } from '@/api/da/fileResource/fileResource';

    const themeAsset = useThemeAsset();
    const folderOpenIcon = computed(() => themeAsset('common/icons/tree/folder-open.svg'));
    const folderCloseIcon = computed(() => themeAsset('common/icons/tree/folder-close.svg'));
    const fileIcon = computed(() => themeAsset('common/icons/tree/file.svg'));
    const { proxy } = getCurrentInstance();

    const props = defineProps({
        datasourceId: {
            type: [String, Number],
            default: ''
        },
        currentPath: {
            type: String,
            default: '/'
        },
        leftWidth: {
            type: Number,
            default: 280
        }
    });

    const emit = defineEmits(['update:leftWidth', 'pathChange', 'mutationSuccess']);

    const deptTreeRef = ref(null);
    const treeLoading = ref(false);
    const actionLoading = ref(false);

    const treeKey = ref(0);
    const keyword = ref('');
    const selectedPath = ref(normalizePath(props.currentPath));
    const activeDropdownNodeId = ref(null);

    const qtWrapHeight = ref('86vh');

    // Dialog states
    const createDialogVisible = ref(false);
    const createDialogTitle = ref('新增子级');
    const createFormRef = ref(null);
    const createForm = reactive({
        folderName: ''
    });
    const selectedParentPath = ref('/');

    const renameDialogVisible = ref(false);
    const renameFormRef = ref(null);
    const renameForm = reactive({
        name: ''
    });
    let renameCurrentNode = null;

    const editable = computed(() => !!props.datasourceId);

    const leftWidthModel = computed({
        get: () => props.leftWidth,
        set: (value) => emit('update:leftWidth', value)
    });

    const cacheData = computed(() => {
        return [
            {
                path: selectedParentPath.value,
                name: getPathName(selectedParentPath.value)
            }
        ];
    });

    /**
     * 获取路径中的名称。
     * @param {string} path - 完整的路径。
     * @returns {string} 路径的名称。
     */
    function getPathName(path) {
        if (isRootPath(path)) return '/';
        const segments = normalizePath(path).split('/').filter(Boolean);
        return segments[segments.length - 1] || '/';
    }

    /**
     * 验证资源名称。
     * @param {object} rule - 验证规则。
     * @param {string} value - 待验证的名称。
     * @param {function} callback - 回调函数。
     */
    const nameValidator = (rule, value, callback) => {
        const error = validateResourceName(value);
        if (error) {
            callback(new Error(error));
            return;
        }
        callback();
    };

    const createFormRules = reactive({
        folderName: [
            { required: true, message: '目录名不能为空', trigger: 'blur' },
            { validator: nameValidator, trigger: 'blur' }
        ]
    });

    const renameFormRules = reactive({
        name: [
            { required: true, message: '目录名不能为空', trigger: 'blur' },
            { validator: nameValidator, trigger: 'blur' }
        ]
    });

    // Resizing
    const isResizing = ref(false);
    let startX = 0;
    let resizeObserver = null;

    /**
     * 开始调整侧边栏大小。
     * @param {MouseEvent} event - 鼠标事件对象。
     */
    const startResize = (event) => {
        isResizing.value = true;
        startX = event.clientX;
        document.addEventListener('mousemove', updateResize);
        document.addEventListener('mouseup', stopResize);
    };

    /**
     * 停止调整侧边栏大小。
     */
    const stopResize = () => {
        isResizing.value = false;
        document.removeEventListener('mousemove', updateResize);
        document.removeEventListener('mouseup', stopResize);
    };

    /**
     * 更新侧边栏大小。
     * @param {MouseEvent} event - 鼠标事件对象。
     */
    const updateResize = (event) => {
        if (isResizing.value) {
            const delta = event.clientX - startX;
            leftWidthModel.value += delta;
            startX = event.clientX;
        }
    };

    /**
     * 切换侧边栏的展开/折叠状态。
     */
    const toggleCollapse = () => {
        leftWidthModel.value = leftWidthModel.value === 0 ? 280 : 0;
    };

    /**
     * 获取 .qt-wrap 元素的高度并设置 qtWrapHeight。
     */
    const getQtWrapHeight = () => {
        const element = document.querySelector('.qt-wrap');
        if (element) {
            qtWrapHeight.value = element.offsetHeight + 'px';
        } else {
            qtWrapHeight.value = '86vh';
        }
    };

    onMounted(() => {
        getQtWrapHeight();
        setTimeout(getQtWrapHeight, 100);
        const targetElement = document.querySelector('.qt-wrap');
        if (targetElement) {
            resizeObserver = new ResizeObserver(() => {
                getQtWrapHeight();
            });
            resizeObserver.observe(targetElement);
        }
        window.addEventListener('resize', getQtWrapHeight);
    });

    onUnmounted(() => {
        if (resizeObserver) {
            const targetElement = document.querySelector('.qt-wrap');
            if (targetElement) {
                resizeObserver.unobserve(targetElement);
            }
            resizeObserver.disconnect();
        }
        window.removeEventListener('resize', getQtWrapHeight);
    });

    // Tree logic
    watch(
        () => props.datasourceId,
        async (value) => {
            selectedPath.value = '/';
            treeKey.value += 1;
            await nextTick();
            setCurrentTreeKey('/');
        },
        { immediate: true }
    );

    watch(
        () => props.currentPath,
        async (value) => {
            selectedPath.value = normalizePath(value);
            await nextTick();
            setCurrentTreeKey(selectedPath.value);
            const node = deptTreeRef.value?.getNode(selectedPath.value);
            if (node) {
                if (!node.isLeaf && (!node.expanded || !node.loaded)) {
                    node.expand();
                }
            }
        }
    );

    watch(keyword, (val) => {
        deptTreeRef.value?.filter(val);
    });

    const filterNode = (value, data) => {
        if (!value) return true;
        return data.name && data.name.includes(value);
    };

    /**
     * 创建根节点数据结构。
     * @returns {object} 根节点对象。
     */
    function createRootNode() {
        return {
            id: '/',
            name: '/',
            path: '/',
            directory: true,
            leaf: false
        };
    }

    /**
     * 规范化路径，确保以斜杠开头且不以斜杠结尾（根路径除外）。
     * @param {string} path - 原始路径。
     * @returns {string} 规范化后的路径。
     */
    function normalizePath(path) {
        let target = String(path || '/')
            .replace(/\\/g, '/')
            .replace(/\/+/g, '/');
        if (!target.startsWith('/')) target = `/${target}`;
        if (target.length > 1 && target.endsWith('/')) {
            target = target.slice(0, -1);
        }
        return target || '/';
    }

    /**
     * 判断是否为根路径。
     * @param {string} path - 路径。
     * @returns {boolean} 是否为根路径。
     */
    function isRootPath(path) {
        return normalizePath(path) === '/';
    }

    /**
     * 连接父路径和子名称，形成完整路径。
     * @param {string} parentPath - 父路径。
     * @param {string} name - 子名称。
     * @returns {string} 完整的子路径。
     */
    function joinPath(parentPath, name) {
        const parent = normalizePath(parentPath);
        const cleanName = String(name || '').replace(/^\/+|\/+$/g, '');
        return parent === '/' ? `/${cleanName}` : `${parent}/${cleanName}`;
    }

    /**
     * 获取给定路径的父路径。
     * @param {string} path - 路径。
     * @returns {string} 父路径。
     */
    function getParentPath(path) {
        if (isRootPath(path)) return '/';
        const segments = normalizePath(path).split('/').filter(Boolean);
        segments.pop();
        return segments.length ? `/${segments.join('/')}` : '/';
    }

    /**
     * 从API响应中获取行数据。
     * @param {object|Array} data - API响应数据。
     * @returns {Array} 提取出的行数据数组。
     */
    function getResponseRows(data) {
        if (Array.isArray(data)) return data;
        if (Array.isArray(data?.rows)) return data.rows;
        return [];
    }

    /**
     * 验证资源名称是否合法。
     * @param {string} value - 资源名称。
     * @returns {string} 如果名称不合法，返回错误信息；否则返回空字符串。
     */
    function validateResourceName(value) {
        const name = String(value || '').trim();
        if (!name) return '名称不能为空';
        if (name === '.' || name === '..') return '名称不能为 . 或 ..';
        if (/[\\/]/.test(name) || name.includes('..')) {
            return '名称不能包含路径分隔符或上级目录';
        }
        return '';
    }

    /**
     * 确保数据源ID存在。
     * @param {boolean} [showWarning=true] - 是否显示警告信息。
     * @returns {boolean} 数据源ID是否存在。
     */
    function ensureDatasource(showWarning = true) {
        if (props.datasourceId) return true;
        if (showWarning) {
            ElMessage.warning('请选择数据连接');
        }
        return false;
    }

    /**
     * 判断操作是否为取消或关闭。
     * @param {*} error - 错误对象。
     * @returns {boolean} 是否为取消或关闭操作。
     */
    function isCancelAction(error) {
        return error === 'cancel' || error === 'close';
    }

    /**
     * 判断一个路径是否与另一个路径相同或为其子路径。
     * @param {string} path - 目标路径。
     * @param {string} parentPath - 父路径。
     * @returns {boolean} 是否相同或为子路径。
     */
    function isSameOrChildPath(path, parentPath) {
        const target = normalizePath(path);
        const parent = normalizePath(parentPath);
        return target === parent || target.startsWith(`${parent}/`);
    }

    /**
     * 替换路径中的前缀。
     * @param {string} path - 原始路径。
     * @param {string} oldPrefix - 旧的前缀。
     * @param {string} newPrefix - 新的前缀。
     * @returns {string} 替换前缀后的路径。
     */
    function replacePathPrefix(path, oldPrefix, newPrefix) {
        const target = normalizePath(path);
        const oldPath = normalizePath(oldPrefix);
        const nextPrefix = normalizePath(newPrefix);
        if (target === oldPath) return nextPrefix;
        if (target.startsWith(`${oldPath}/`)) {
            return `${nextPrefix}${target.slice(oldPath.length)}`;
        }
        return target;
    }

    /**
     * 设置当前树的选中节点。
     * @param {string} path - 要选中的节点路径。
     */
    function setCurrentTreeKey(path) {
        deptTreeRef.value?.setCurrentKey(normalizePath(path));
    }

    /**
     * 异步加载树节点数据。
     * @param {object} node - 当前节点对象。
     * @param {function} resolve - 解析函数，用于返回子节点数据。
     */
    async function loadNode(node, resolve) {
        if (node.level === 0) {
            return resolve([createRootNode()]);
        }

        if (!props.datasourceId) {
            return resolve([]);
        }

        const targetPath = normalizePath(node.data.path);
        try {
            const response = await getFileResourceTree({
                datasourceId: props.datasourceId,
                path: targetPath
            });

            const children = getResponseRows(response.data)
                .filter((item) => item.directory !== false)
                .map((item) => {
                    const childPath = normalizePath(item.path || joinPath(targetPath, item.name));
                    return {
                        ...item,
                        id: childPath,
                        name: item.name || childPath,
                        path: childPath,
                        directory: true,
                        leaf: item.hasChildren === false
                    };
                });

            resolve(children);
        } catch (error) {
            resolve([]);
        }
    }

    /**
     * 刷新指定路径的节点。
     * @param {string} path - 要刷新的节点路径。
     */
    async function refreshNode(path) {
        const targetPath = normalizePath(path);
        try {
            const response = await getFileResourceTree({
                datasourceId: props.datasourceId,
                path: targetPath
            });
            const children = getResponseRows(response.data)
                .filter((item) => item.directory !== false)
                .map((item) => {
                    const childPath = normalizePath(item.path || joinPath(targetPath, item.name));
                    return {
                        ...item,
                        id: childPath,
                        name: item.name || childPath,
                        path: childPath,
                        directory: true,
                        leaf: item.hasChildren === false
                    };
                });

            deptTreeRef.value?.updateKeyChildren(targetPath, children);

            const node = deptTreeRef.value?.getNode(targetPath);
            if (node) {
                node.loaded = true;
                node.isLeaf = children.length === 0;
            }
        } catch (error) {
            console.error(error);
        }
    }

    /**
     * 刷新树。
     * @param {string} [path=selectedPath.value] - 要刷新的路径，默认为当前选中路径。
     */
    async function refresh(path = selectedPath.value) {
        await refreshNode(path);
    }

    /**
     * 处理下拉菜单可见性变化。
     * @param {boolean} visible - 下拉菜单是否可见。
     * @param {string} path - 当前节点的路径。
     */
    function handleDropdownVisibleChange(visible, path) {
        activeDropdownNodeId.value = visible ? path : null;
    }

    /**
     * 处理下拉菜单命令。
     * @param {string} cmd - 命令类型（add, addSibling, edit, delete）。
     * @param {object} data - 节点数据。
     */
    function handleCommand(cmd, data) {
        switch (cmd) {
            case 'add':
                handleNodeAdd(data);
                break;
            case 'addSibling':
                handleNodeAdd({ ...data, _isSibling: true });
                break;
            case 'edit':
                handleNodeEdit(data);
                break;
            case 'delete':
                handleNodeDelete(data);
                break;
        }
    }

    /**
     * 处理节点点击事件。
     * @param {object} data - 被点击的节点数据。
     */
    async function handleNodeClick(data) {
        console.log('handleNodeClick triggered', data.path);
        if (!data?.path) return;
        const targetPath = normalizePath(data.path);
        selectedPath.value = targetPath;
        emit('pathChange', targetPath);
    }

    /**
     * 处理新增节点操作。
     * @param {object} data - 当前节点数据，可能包含 `_isSibling` 属性表示新增同级。
     */
    function handleNodeAdd(data) {
        if (!ensureDatasource()) return;

        const parentPath = data._isSibling ? getParentPath(data.path) : data.path;
        createDialogTitle.value = data._isSibling ? '新增同级' : '新增子级';
        createForm.folderName = '';
        selectedParentPath.value = normalizePath(parentPath);
        createDialogVisible.value = true;
    }

    /**
     * 关闭创建目录对话框并重置表单。
     */
    function closeCreateDialog() {
        createDialogVisible.value = false;
        createForm.folderName = '';
        createFormRef.value?.resetFields();
        selectedParentPath.value = '/';
    }

    /**
     * 处理创建目录的提交操作。
     */
    async function handleCreateSubmit() {
        if (actionLoading.value) return;

        const valid = await createFormRef.value?.validate().catch(() => false);
        if (!valid) return;

        const parentPath = normalizePath(selectedParentPath.value);
        actionLoading.value = true;
        try {
            await createFileResourceFolder({
                datasourceId: props.datasourceId,
                path: parentPath,
                folderName: createForm.folderName.trim()
            });
            proxy.$modal.msgSuccess('新增成功');
            closeCreateDialog();
            treeLoading.value = true;
            await refreshNode(parentPath);
            emit('mutationSuccess', {
                operation: 'add',
                path: selectedPath.value,
                refreshTree: false
            });
        } catch (error) {
            if (!isCancelAction(error)) throw error;
        } finally {
            actionLoading.value = false;
            treeLoading.value = false;
        }
    }

    /**
     * 处理节点编辑操作（重命名）。
     * @param {object} data - 当前节点数据。
     */
    function handleNodeEdit(data) {
        if (!ensureDatasource()) return;
        if (isRootPath(data.path)) {
            ElMessage.warning('不允许修改根目录');
            return;
        }

        renameCurrentNode = data;
        renameForm.name = data.name;
        renameDialogVisible.value = true;
    }

    /**
     * 关闭重命名对话框并重置表单。
     */
    function closeRenameDialog() {
        renameDialogVisible.value = false;
        renameForm.name = '';
        renameFormRef.value?.resetFields();
        renameCurrentNode = null;
    }

    /**
     * 处理重命名提交操作。
     */
    async function handleRenameSubmit() {
        if (actionLoading.value) return;

        const valid = await renameFormRef.value?.validate().catch(() => false);
        if (!valid || !renameCurrentNode) return;

        const name = renameForm.name.trim();
        if (name === renameCurrentNode.name) {
            ElMessage.info('新名称与原名称相同');
            closeRenameDialog();
            return;
        }

        const oldPath = normalizePath(renameCurrentNode.path);
        const parentPath = getParentPath(oldPath);
        const newPath = joinPath(parentPath, name);
        actionLoading.value = true;
        try {
            await renameFileResource({
                datasourceId: props.datasourceId,
                oldPath,
                newName: name
            });
            proxy.$modal.msgSuccess('修改成功');
            closeRenameDialog();
            selectedPath.value = replacePathPrefix(selectedPath.value, oldPath, newPath);
            emit('pathChange', selectedPath.value);
            treeLoading.value = true;
            await refreshNode(parentPath);
            emit('mutationSuccess', {
                operation: 'edit',
                path: selectedPath.value,
                refreshTree: false
            });
        } catch (error) {
            if (!isCancelAction(error)) throw error;
        } finally {
            actionLoading.value = false;
            treeLoading.value = false;
        }
    }

    /**
     * 处理节点删除操作。
     * @param {object} data - 要删除的节点数据。
     */
    function handleNodeDelete(data) {
        if (!ensureDatasource() || !data?.path) return;
        if (isRootPath(data.path)) {
            ElMessage.warning('不允许删除根目录');
            return;
        }

        proxy.$modal
            .confirm(`是否确认删除"${data.name}"？`)
            .then(async () => {
                const deletedPath = normalizePath(data.path);
                const parentPath = getParentPath(deletedPath);
                actionLoading.value = true;
                treeLoading.value = true;
                try {
                    await deleteFileResource({
                        id: data.id,
                        datasourceId: props.datasourceId,
                        path: deletedPath,
                        directory: data.directory
                    });
                    proxy.$modal.msgSuccess('删除成功');
                    if (isSameOrChildPath(selectedPath.value, deletedPath)) {
                        selectedPath.value = parentPath;
                        emit('pathChange', selectedPath.value);
                    }
                    await refreshNode(parentPath);
                    emit('mutationSuccess', {
                        operation: 'delete',
                        path: selectedPath.value,
                        refreshTree: false
                    });
                } catch (error) {
                    if (!isCancelAction(error)) throw error;
                } finally {
                    actionLoading.value = false;
                    treeLoading.value = false;
                }
            })
            .catch(() => {
                actionLoading.value = false;
                treeLoading.value = false;
            });
    }

    defineExpose({
        refresh
    });
</script>

<style lang="scss" scoped>
    @import '@/components/QtTree/tree-common.scss';

    .tree-empty-state {
        flex: 1;
        min-height: 0;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: rgba(0, 0, 0, 0.45);
        font-size: var(--qt-font-size-base);

        img {
            width: 120px;
        }

        p {
            margin: var(--qt-space-2) 0 0;
        }
    }
</style>
