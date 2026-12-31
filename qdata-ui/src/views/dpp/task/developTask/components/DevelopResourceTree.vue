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
      width: `${innerLeftWidth}px`,
      height: qtWrapheight,
      marginLeft: innerLeftWidth == 0 ? '-15px' : '0px',
      '--qt-wrap-height': qtWrapheight,
    }"
    class="left-pane develop-resource-tree"
    :class="{
      'is-category-collapsed': isCategoryPanelCollapsed,
      'is-panel-floating': panelFloating,
    }"
  >
    <div class="left-tree">
      <div class="resource-layout">
        <div class="category-toolbar">
          <div class="toolbar-group">
            <el-tooltip
              content="全部类目"
              placement="right"
              popper-class="category-toolbar-tooltip"
            >
              <button
                class="toolbar-button"
                :class="{ active: activeCategoryMode === CATEGORY_MODES.ALL }"
                type="button"
                @click="handleAllCategoryClick"
              >
                <img :src="toolbarAllIcon" alt="" />
              </button>
            </el-tooltip>
            <el-tooltip
              content="数据开发"
              placement="right"
              popper-class="category-toolbar-tooltip"
            >
              <button
                class="toolbar-button"
                :class="{ active: activeCategoryMode === CATEGORY_MODES.DEV }"
                type="button"
                @click="setCategoryMode(CATEGORY_MODES.DEV)"
              >
                <img :src="toolbarDevIcon" alt="" />
              </button>
            </el-tooltip>
            <el-tooltip
              content="数据查询"
              placement="right"
              popper-class="category-toolbar-tooltip"
            >
              <button
                class="toolbar-button"
                :class="{ active: activeCategoryMode === CATEGORY_MODES.QUERY }"
                type="button"
                @click="setCategoryMode(CATEGORY_MODES.QUERY)"
              >
                <img :src="toolbarQueryIcon" alt="" />
              </button>
            </el-tooltip>
            <el-tooltip
              content="最近查看"
              placement="right"
              popper-class="category-toolbar-tooltip"
            >
              <button
                class="toolbar-button"
                :class="{ active: showRecentPanel }"
                type="button"
                @click="toggleRecentPanel"
              >
                <img :src="toolbarRecentIcon" alt="" />
              </button>
            </el-tooltip>
          </div>
          <div v-if="showBottomToolbar" class="toolbar-group toolbar-bottom">
            <slot name="bottom-toolbar">
              <el-tooltip
                content="日志控制台"
                placement="right"
                popper-class="category-toolbar-tooltip"
              >
                <button
                  class="toolbar-button is-placeholder active"
                  type="button"
                >
                  <img :src="toolbarConsoleIcon" alt="" />
                </button>
              </el-tooltip>
              <el-tooltip
                content="查询结果"
                placement="right"
                popper-class="category-toolbar-tooltip"
              >
                <button class="toolbar-button is-placeholder" type="button">
                  <img :src="toolbarResultIcon" alt="" />
                </button>
              </el-tooltip>
              <el-tooltip
                content="执行历史记录"
                placement="right"
                popper-class="category-toolbar-tooltip"
              >
                <button class="toolbar-button is-placeholder" type="button">
                  <img :src="toolbarRecordIcon" alt="" />
                </button>
              </el-tooltip>
            </slot>
          </div>
        </div>
        <div
          class="category-panel"
          :class="{ 'is-floating': panelFloating }"
          :style="panelFloating ? panelStyle : undefined"
        >
          <div v-if="$slots['header-toolbar']" class="resource-titlebar">
            <slot name="header-toolbar"></slot>
          </div>
          <div class="head-container">
            <el-input
              class="filter-tree"
              v-model="filterText"
              :placeholder="placeholder || '请输入类目/任务/数据表名称'"
              clearable
              prefix-icon="Search"
            />
          </div>
          <div class="tree-sections" ref="treeSectionsRef" v-loading="loading">
            <div
              v-if="!recentOnlyMode"
              class="tree-wrapper main-tree-wrapper"
              :style="mainTreeStyle"
            >
              <el-tree
                ref="treeRef"
                class="dept-tree"
                :data="mainTreeData"
                :props="defaultProps"
                :indent="14"
                node-key="nodeKey"
                :current-node-key="currentNodeKey"
                highlight-current
                lazy
                :load="loadMainNode"
                :default-expanded-keys="mainDefaultExpandedKeys"
                :filter-node-method="filterNode"
                @node-click="handleNodeClick"
                @node-expand="handleNodeExpand"
                @node-collapse="handleNodeCollapse"
              >
                <template #default="{ node, data }">
                  <span
                    class="custom-tree-node"
                    :class="getTreeNodeClass(data)"
                    @contextmenu.prevent.stop="openNodeMenu($event, data)"
                  >
                    <img
                      v-if="getNodeIcon(data, node)"
                      :src="getNodeIcon(data, node)"
                      class="node-icon"
                      alt=""
                    />
                    <span class="treelabel" :title="node.label">{{
                      node.label
                    }}</span>
                    <span
                      v-if="data.nodeType === NODE_TYPES.DEV_TASK"
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(data) }"
                      :title="nodeStatusTitle(data)"
                    ></span>
                    <span v-if="showCount(data)" class="node-count">
                      ({{ data.dppEtlTaskCount || data.tableCount }})
                    </span>
                    <button
                      v-if="hasNodeMenu(data)"
                      class="node-more"
                      type="button"
                      @click.stop="openNodeMenu($event, data, true)"
                    >
                      <span></span>
                    </button>
                  </span>
                </template>
              </el-tree>
            </div>
            <div
              v-if="showRecentPanel && !recentOnlyMode"
              class="recent-resize-bar"
              @mousedown="startRecentResize"
            ></div>
            <div
              v-if="showRecentPanel"
              class="tree-wrapper recent-tree-wrapper"
              :style="recentTreeStyle"
            >
              <el-tree
                ref="recentTreeRef"
                class="dept-tree recent-tree"
                :data="recentTreeData"
                :props="defaultProps"
                :indent="14"
                node-key="nodeKey"
                highlight-current
                :default-expanded-keys="[ROOT_KEYS.RECENT]"
                :filter-node-method="filterNode"
                @node-click="handleNodeClick"
                @node-expand="handleNodeExpand"
                @node-collapse="handleNodeCollapse"
              >
                <template #default="{ node, data }">
                  <span
                    class="custom-tree-node"
                    :class="getTreeNodeClass(data)"
                    @contextmenu.prevent.stop="openNodeMenu($event, data)"
                  >
                    <img
                      v-if="getNodeIcon(data, node)"
                      :src="getNodeIcon(data, node)"
                      class="node-icon"
                      alt=""
                    />
                    <span class="treelabel" :title="node.label">{{
                      node.label
                    }}</span>
                    <span
                      v-if="data.nodeType === NODE_TYPES.DEV_TASK"
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(data) }"
                      :title="nodeStatusTitle(data)"
                    ></span>
                    <button
                      v-if="hasNodeMenu(data)"
                      class="node-more"
                      type="button"
                      @click.stop="openNodeMenu($event, data, true)"
                    >
                      <span></span>
                    </button>
                  </span>
                </template>
              </el-tree>
            </div>
          </div>
        </div>
      </div>
    </div>
  </el-aside>

  <div v-if="showResizeBar" class="resize-bar" @mousedown="startResize">
    <div class="resize-handle-sx">
      <span class="zjsx"></span>
    </div>
  </div>
  <Teleport to="body">
    <div
      ref="nodeMenuRef"
      v-if="nodeMenuVisible"
      class="node-action-menu"
      :class="{
        'is-task-menu': isTaskNodeMenu,
        'is-develop-task-menu': isDevelopTaskMenu,
      }"
      :style="{
        ...nodeMenuStyle,
        width: `${nodeMenuWidth}px`,
      }"
      @click.stop
      @contextmenu.prevent
    >
      <button
        v-for="item in nodeMenuItems"
        :key="item.command"
        class="node-action-menu-item"
        :class="{ disabled: item.disabled, danger: item.danger }"
        type="button"
        :disabled="item.disabled"
        @click="handleNodeMenuCommand(item)"
      >
        <el-icon v-if="item.iconComponent" class="node-action-menu-icon">
          <component :is="item.iconComponent" />
        </el-icon>
        <img v-if="item.icon" :src="item.icon" alt="" />
        <span>{{ item.label }}</span>
      </button>
    </div>
  </Teleport>
  <CatEditDialog
    ref="catEditDialogRef"
    :append-to="dialogAppendTarget"
    @submit="handleCatSubmit"
  />
</template>

<script setup>
import {
  computed,
  ref,
  watch,
  nextTick,
  onMounted,
  onUnmounted,
  getCurrentInstance,
} from "vue";
import {
  CopyDocument,
  Delete,
  Edit,
  Operation,
  Plus,
  VideoPlay,
} from "@element-plus/icons-vue";
import {
  getDppEtlTaskListTree,
  getColumnByAssetId,
} from "@/api/dpp/task/index.js";
import { tableList } from "@/api/dp/model/model";
import {
  getDatasourceData,
  getAvailableDatasource,
} from "@/components/QtDatasource/utils.js";
import { getDatasourceIcon } from "@/utils/datasource";
import categoryTreeLevelIcon from "@/assets/modules/dpp/icons/developTask/category-tree-level.svg";
import { getScriptTypeFromDraft, getTaskInfoIcon, isPythonScript } from "../taskIcon.js";
import queryDatabaseIcon from "@/assets/modules/dpp/icons/developTask/query-database.svg";
import dataQueryTableIcon from "@/assets/common/images/img-sr.png";
import dataQueryColumnIcon from "@/assets/common/images/img-zt.png";
import { useThemeAsset } from "@/utils/theme";
import toolbarAllIcon from "@/assets/modules/dpp/icons/developTask/toolbar-all.svg";
import toolbarDevIcon from "@/assets/modules/dpp/icons/developTask/toolbar-dev.svg";
import toolbarQueryIcon from "@/assets/modules/dpp/icons/developTask/toolbar-query.svg";
import toolbarRecentIcon from "@/assets/modules/dpp/icons/developTask/toolbar-recent.svg";
import toolbarConsoleIcon from "@/assets/modules/dpp/icons/developTask/toolbar-console.svg";
import toolbarResultIcon from "@/assets/modules/dpp/icons/developTask/toolbar-result.svg";
import toolbarRecordIcon from "@/assets/modules/dpp/icons/developTask/toolbar-record.svg";
import menuCreateTaskIcon from "@/assets/modules/dpp/icons/developTask/create-task.svg";
import menuDebugIcon from "@/assets/modules/dpp/icons/developTask/debug.svg";
import menuRenameIcon from "@/assets/modules/dpp/icons/developTask/task-rename.svg";
import splitRightIcon from "@/assets/modules/dpp/icons/developTask/split-right.svg";
import splitDownIcon from "@/assets/modules/dpp/icons/developTask/split-down.svg";
import closeTabIcon from "@/assets/modules/dpp/icons/developTask/close-tab.svg";
import closeOtherTabsIcon from "@/assets/modules/dpp/icons/developTask/close-other-tabs.svg";
import queryTableStructureIcon from "@/assets/modules/dpp/icons/developTask/query-table-structure.svg";
import queryCopyTableIcon from "@/assets/modules/dpp/icons/developTask/query-copy-table.svg";
import querySelect100Icon from "@/assets/modules/dpp/icons/developTask/query-select-100.svg";
import queryGenerateSelectIcon from "@/assets/modules/dpp/icons/developTask/query-generate-select.svg";
import queryGenerateInsertIcon from "@/assets/modules/dpp/icons/developTask/query-generate-insert.svg";
import queryGenerateUpdateIcon from "@/assets/modules/dpp/icons/developTask/query-generate-update.svg";
import queryGenerateDeleteIcon from "@/assets/modules/dpp/icons/developTask/query-generate-delete.svg";
import CatEditDialog from "@/views/att/cat/components/catEditDialog.vue";

const themeAsset = useThemeAsset();
const { proxy } = getCurrentInstance();

const NODE_TYPES = {
  ROOT: "ROOT",
  DEV_CAT: "DEV_CAT",
  DEV_TASK: "DEV_TASK",
  DATASOURCE: "DATASOURCE",
  TABLE: "TABLE",
  COLUMN: "COLUMN",
  RECENT_PLACEHOLDER: "RECENT_PLACEHOLDER",
};

const ROOT_KEYS = {
  DEV: "ROOT_DEV_TASK",
  QUERY: "ROOT_DATA_QUERY",
  RECENT: "ROOT_RECENT",
};

const COLLAPSED_LEFT_WIDTH = 54;
const MIN_LEFT_WIDTH = 240;

const CATEGORY_MODES = {
  ALL: "all",
  DEV: "dev",
  QUERY: "query",
};

const props = defineProps({
  allowDebug: { type: Boolean, default: false },
  allowSqlInsert: { type: Boolean, default: true },
  leftWidth: {
    type: Number,
    default: 280,
  },
  projectId: {
    type: [String, Number],
    default: undefined,
  },
  projectCode: {
    type: [String, Number],
    default: undefined,
  },
  // 处理类型：BATCH=离线 / STREAM=实时，空值不按处理类型过滤（仅对数据开发任务生效）
  processType: {
    type: String,
    default: "",
  },
  extraParams: {
    type: Object,
    default: () => ({}),
  },
  api: {
    type: Object,
    default: () => ({}),
  },
  editable: {
    type: Boolean,
    default: false,
  },
  placeholder: {
    type: String,
    default: "",
  },
  title: {
    type: String,
    default: "",
  },
  fitToQtWrap: {
    type: Boolean,
    default: true,
  },
  height: {
    type: String,
    default: "100%",
  },
  showBottomToolbar: {
    type: Boolean,
    default: true,
  },
  showResizeBar: {
    type: Boolean,
    default: true,
  },
  panelFloating: {
    type: Boolean,
    default: false,
  },
  panelStyle: {
    type: Object,
    default: () => ({}),
  },
  recentTabs: {
    type: Array,
    default: () => [],
  },
});

const emit = defineEmits([
  "node-click",
  "update:leftWidth",
  "update:left-width",
  "node-menu-command",
  "category-change",
  "clear-bottom-toolbar",
]);

const treeRef = ref(null);
const recentTreeRef = ref(null);
const treeSectionsRef = ref(null);
const treeData = ref([]);
const mainTreeData = ref([]);
const recentTreeData = ref([]);
const filterText = ref("");
const loading = ref(false);
const defaultExpandedKeys = ref([
  ROOT_KEYS.DEV,
  ROOT_KEYS.QUERY,
  ROOT_KEYS.RECENT,
]);
const mainDefaultExpandedKeys = ref([ROOT_KEYS.DEV, ROOT_KEYS.QUERY]);
const expandedKeys = ref([...defaultExpandedKeys.value]);
const innerLeftWidth = ref(props.leftWidth);
const expandedLeftWidth = ref(Math.max(props.leftWidth, MIN_LEFT_WIDTH));
const qtWrapheight = ref(props.fitToQtWrap ? "86vh" : props.height);
const recentTreeRatio = ref(33.333);
const activeCategoryMode = ref(CATEGORY_MODES.ALL);
const isCategoryPanelCollapsed = ref(false);
const showRecentPanel = ref(true);
const recentOnlyMode = ref(false);
const currentNodeKey = ref("");
let resizeObserver = null;
let mutationObserver = null;
const nodeMenuVisible = ref(false);
const nodeMenuStyle = ref({});
const nodeMenuNode = ref(null);
const catEditDialogRef = ref(null);
const dialogAppendTarget = ref(null);
const taskNodeMenuItems = [
  { command: "create", label: "新增任务", iconComponent: Plus },
  { command: "run", label: "执行一次", iconComponent: VideoPlay },
  { command: "debug", label: proxy.$t("dpp.python.debugOnce"), icon: menuDebugIcon },
  { command: "config", label: "配置", iconComponent: Edit },
  { command: "schedule", label: "调度周期", iconComponent: Operation },
  { command: "rename", label: "重命名", icon: menuRenameIcon },
  { command: "delete", label: "删除", iconComponent: Delete, danger: true },
];
const recentTaskMenuItems = [
  { command: "run", label: "执行一次", iconComponent: VideoPlay },
  { command: "debug", label: proxy.$t("dpp.python.debugOnce"), icon: menuDebugIcon },
  { command: "config", label: "配置", iconComponent: Edit },
  { command: "schedule", label: "调度周期", iconComponent: Operation },
  { command: "rename", label: "重命名", icon: menuRenameIcon },
  { command: "split-right", label: "向右拆分", icon: splitRightIcon },
  { command: "split-down", label: "向下拆分", icon: splitDownIcon },
  { command: "close", label: "关闭标签页", icon: closeTabIcon },
  {
    command: "close-others",
    label: "关闭其他标签页",
    icon: closeOtherTabsIcon,
  },
];
const rootCategoryMenuItems = [
  { command: "add-child", label: "新增子级", icon: menuCreateTaskIcon },
];
const categoryMenuItems = [
  { command: "add-child", label: "新增子级", icon: menuCreateTaskIcon },
  { command: "add-sibling", label: "新增同级", iconComponent: CopyDocument },
  { command: "create-task", label: "新增任务", iconComponent: Plus },
  { command: "edit-category", label: "修改", iconComponent: Edit },
];
const queryTableMenuItems = [
  {
    command: "query-show-ddl",
    label: "查看表结构",
    icon: queryTableStructureIcon,
  },
  { command: "query-copy-table", label: "复制表名", icon: queryCopyTableIcon },
  {
    command: "query-select-100",
    label: "查看前100条数据",
    icon: querySelect100Icon,
  },
  {
    command: "query-generate-select",
    label: "生成查询SQL",
    icon: queryGenerateSelectIcon,
  },
  {
    command: "query-generate-insert",
    label: "生成插入SQL",
    icon: queryGenerateInsertIcon,
  },
  {
    command: "query-generate-update",
    label: "生成更新SQL",
    icon: queryGenerateUpdateIcon,
  },
  {
    command: "query-generate-delete",
    label: "生成删除SQL",
    icon: queryGenerateDeleteIcon,
  },
];
function taskMenuItems(items) {
  const node = nodeMenuNode.value || {};
  const online = isTaskOnline(node);
  const python = isPythonScript(node.typaCode || getScriptTypeFromDraft(node.draftJson || node.raw?.draftJson));
  return items.map((item) => {
    if (item.command === "debug") return { ...item, disabled: !python || online || !props.allowDebug };
    return item.command === "config" && online ? { ...item, disabled: true } : item;
  });
}
const nodeMenuItems = computed(() => {
  if (nodeMenuNode.value?.isRecentTask) {
    return taskMenuItems(recentTaskMenuItems);
  }
  if (nodeMenuNode.value?.nodeType === NODE_TYPES.ROOT) {
    return rootCategoryMenuItems;
  }
  if (nodeMenuNode.value?.nodeType === NODE_TYPES.DEV_CAT) {
    return categoryMenuItems;
  }
  if (nodeMenuNode.value?.nodeType === NODE_TYPES.TABLE) {
    return props.allowSqlInsert
      ? queryTableMenuItems
      : queryTableMenuItems.filter((item) => item.command === "query-copy-table");
  }
  return taskMenuItems(taskNodeMenuItems);
});
const isTaskNodeMenu = computed(
  () =>
    nodeMenuNode.value?.isRecentTask ||
    nodeMenuNode.value?.nodeType === NODE_TYPES.DEV_TASK
);
const isDevelopTaskMenu = computed(
  () =>
    !nodeMenuNode.value?.isRecentTask &&
    nodeMenuNode.value?.nodeType === NODE_TYPES.DEV_TASK
);
const isDevelopCategoryMenu = computed(() =>
  [rootCategoryMenuItems, categoryMenuItems].includes(nodeMenuItems.value)
);
const nodeMenuWidth = computed(() =>
  isDevelopCategoryMenu.value ? 102 : isDevelopTaskMenu.value ? 112 : 148
);

const defaultProps = {
  children: "children",
  label: "label",
  isLeaf: "leaf",
};

const mainTreeStyle = computed(() => {
  if (recentOnlyMode.value) {
    return {
      display: "none",
    };
  }
  if (!showRecentPanel.value) {
    return {
      flex: "1 1 auto",
    };
  }
  return {
    flex: `0 0 calc(${100 - recentTreeRatio.value}% - 8px)`,
  };
});

const recentTreeStyle = computed(() => {
  if (recentOnlyMode.value) {
    return {
      flex: "1 1 auto",
    };
  }
  return {
    flex: `0 0 ${recentTreeRatio.value}%`,
  };
});

function getNodeIcon(data, node) {
  if (data.nodeType === NODE_TYPES.ROOT) {
    if (
      data.nodeKey === ROOT_KEYS.DEV ||
      data.nodeKey === ROOT_KEYS.QUERY ||
      data.nodeKey === ROOT_KEYS.RECENT
    ) {
      return node?.expanded
        ? themeAsset("common/icons/tree/folder-open.svg")
        : themeAsset("common/icons/tree/folder-close.svg");
    }
    return categoryTreeLevelIcon;
  }
  if (data.nodeType === NODE_TYPES.DEV_CAT) {
    return Array.isArray(data.children) && data.children.length
      ? node?.expanded
        ? themeAsset("common/icons/tree/folder-open.svg")
        : themeAsset("common/icons/tree/folder-close.svg")
      : themeAsset("common/icons/tree/file.svg");
  }
  if (data.nodeType === NODE_TYPES.DEV_TASK) {
    return props.api?.loadDevTree ? data.raw?.displayIcon : getTaskInfoIcon(data);
  }
  if (data.nodeType === NODE_TYPES.DATASOURCE) {
    return (
      getDatasourceIcon(data.datasourceType || data.raw?.datasourceType) ||
      queryDatabaseIcon
    );
  }
  if (data.nodeType === NODE_TYPES.TABLE) {
    return dataQueryTableIcon;
  }
  if (data.nodeType === NODE_TYPES.COLUMN) {
    return dataQueryColumnIcon;
  }
  if (data.nodeType === NODE_TYPES.RECENT_PLACEHOLDER) {
    return categoryTreeLevelIcon;
  }
  return categoryTreeLevelIcon;
}

function showCount(data) {
  return (
    data.nodeType === NODE_TYPES.DATASOURCE &&
    (data.dppEtlTaskCount || data.tableCount)
  );
}

function nodeStatusTitle(data) {
  if (props.api?.loadDevTree) return data.raw?.statusTitle;
  return isTaskOnline(data) ? "已上线" : "未上线";
}

function isTaskOnline(data = {}) {
  const status =
    data.status ??
    data.raw?.status ??
    data.raw?._tab?.status ??
    data.raw?._tab?.nodeData?.status ??
    data.raw?._tab?.form?.status ??
    data.raw?._tab?.formStatus;
  return String(status) === "1";
}

function hasNodeMenu(data) {
  if (props.api?.loadDevTree) return false;
  return (
    data?.isRecentTask ||
    data?.nodeKey === ROOT_KEYS.DEV ||
    data?.nodeType === NODE_TYPES.DEV_CAT ||
    data?.nodeType === NODE_TYPES.DEV_TASK ||
    data?.nodeType === NODE_TYPES.TABLE
  );
}

function isDevelopTreeNode(data = {}) {
  return (
    data?.isRecentTask ||
    data?.nodeKey === ROOT_KEYS.DEV ||
    data?.nodeType === NODE_TYPES.DEV_CAT ||
    data?.nodeType === NODE_TYPES.DEV_TASK
  );
}

function isQueryTreeNode(data = {}) {
  return (
    data?.nodeKey === ROOT_KEYS.QUERY ||
    data?.nodeType === NODE_TYPES.DATASOURCE ||
    data?.nodeType === NODE_TYPES.TABLE ||
    data?.nodeType === NODE_TYPES.COLUMN
  );
}

function getTreeNodeClass(data = {}) {
  return {
    "is-disabled": data.disabled,
    "is-root-node": data.nodeType === NODE_TYPES.ROOT,
    "is-develop-node": isDevelopTreeNode(data),
    "is-query-node": isQueryTreeNode(data),
    "is-task-node": data.nodeType === NODE_TYPES.DEV_TASK,
    "has-node-menu": hasNodeMenu(data),
    "has-node-count": !!showCount(data),
  };
}

function isCategoryCommand(command) {
  return ["add-child", "add-sibling", "edit-category"].includes(command);
}

function getCategoryId(data) {
  if (!data) return 0;
  if (data.nodeKey === ROOT_KEYS.DEV) return 0;
  return data.raw?.id ?? data.id ?? 0;
}

function getCategoryParentId(data) {
  if (!data || data.nodeKey === ROOT_KEYS.DEV) return 0;
  return data.raw?.parentId ?? data.parentId ?? 0;
}

function toCategoryTreeOption(node) {
  const raw = node.raw || node;
  return {
    ...raw,
    id: raw.id ?? node.id,
    name: raw.name || raw.label || node.label,
    code: raw.code || node.code || "",
    children: (node.children || [])
      .filter((child) => child.nodeType === NODE_TYPES.DEV_CAT)
      .map(toCategoryTreeOption),
  };
}

const categoryTreeOptions = computed(() => {
  const devRoot = treeData.value.find((node) => node.nodeKey === ROOT_KEYS.DEV);
  return [
    {
      id: 0,
      name: "任务类目",
      code: "",
      children: (devRoot?.children || [])
        .filter((node) => node.nodeType === NODE_TYPES.DEV_CAT)
        .map(toCategoryTreeOption),
    },
  ];
});

const nodeMenuRef = ref(null);

function closeNodeMenu() {
  nodeMenuVisible.value = false;
}

function handleDocumentClick(e) {
  if (!nodeMenuVisible.value) return;
  if (nodeMenuRef.value && e.target && nodeMenuRef.value.contains(e.target)) {
    return;
  }
  closeNodeMenu();
}

function openNodeMenu(event, data, fromButton = false) {
  if (!hasNodeMenu(data) || data.disabled) return;
  nodeMenuNode.value = data;
  const menuWidth = nodeMenuWidth.value;
  const menuHeight = Math.max(42, nodeMenuItems.value.length * 36 + 10);
  let left = event.clientX;
  let top = event.clientY;
  if (fromButton) {
    const rect = event.currentTarget.getBoundingClientRect();
    left = rect.right - menuWidth;
    top = rect.bottom + 4;
  }
  nodeMenuStyle.value = {
    left: `${Math.max(8, Math.min(left, window.innerWidth - menuWidth - 8))}px`,
    top: `${Math.max(8, Math.min(top, window.innerHeight - menuHeight - 8))}px`,
  };
  nodeMenuVisible.value = true;
}

function handleNodeMenuCommand(item) {
  if (!nodeMenuNode.value) return;
  if (item?.disabled) return;
  const command = typeof item === "string" ? item : item?.command;
  if (!command) return;
  if (command === "create-task") {
    emit("node-menu-command", {
      command,
      node: nodeMenuNode.value,
    });
    closeNodeMenu();
    return;
  }
  if (isCategoryCommand(command)) {
    handleCategoryCommand(command, nodeMenuNode.value);
    closeNodeMenu();
    return;
  }
  emit("node-menu-command", {
    command,
    node: nodeMenuNode.value,
  });
  closeNodeMenu();
}

function openCategoryAddDialog(data, parentId, titleSuffix = "") {
  if (!props.api.add) {
    emit("node-menu-command", {
      command:
        titleSuffix === "同级" ? "add-category-sibling" : "add-category-child",
      node: data,
    });
    return;
  }
  catEditDialogRef.value?.open({
    title: `新增任务类目${titleSuffix}`,
    nameLabel: "任务类目名称",
    treeOptions: categoryTreeOptions.value,
    form: {
      parentId,
      validFlag: true,
      ...props.extraParams,
    },
  });
}

function handleCategoryCommand(command, data) {
  if (command === "add-child") {
    openCategoryAddDialog(data, getCategoryId(data));
    return;
  }
  if (command === "add-sibling") {
    openCategoryAddDialog(data, getCategoryParentId(data), "同级");
    return;
  }
  if (command === "edit-category") {
    if (!props.api.get) {
      emit("node-menu-command", { command, node: data });
      return;
    }
    props.api.get(getCategoryId(data)).then((response) => {
      catEditDialogRef.value?.open({
        title: "编辑任务类目",
        nameLabel: "任务类目名称",
        treeOptions: categoryTreeOptions.value,
        form: response.data,
      });
    });
    return;
  }
}

function handleCatSubmit(formData) {
  const request = formData.id ? props.api.update : props.api.add;
  if (!request) return;
  request(formData)
    .then(() => {
      proxy.$modal.msgSuccess(formData.id ? "修改成功" : "新增成功");
      catEditDialogRef.value?.close();
      refreshTree();
      emit("category-change");
    })
    .finally(() => {
      catEditDialogRef.value?.stopLoading();
    });
}

function createRootNode(nodeKey, label, children = []) {
  return {
    nodeKey,
    id: nodeKey,
    label,
    nodeType: NODE_TYPES.ROOT,
    children,
    leaf: false,
  };
}

function createRecentPlaceholder() {
  return {
    nodeKey: "RECENT_PLACEHOLDER",
    id: "RECENT_PLACEHOLDER",
    label: "暂无最近查看",
    nodeType: NODE_TYPES.RECENT_PLACEHOLDER,
    disabled: true,
    leaf: true,
  };
}

function normalizeRecentTabs(tabs = []) {
  if (!tabs.length) return [createRecentPlaceholder()];
  return tabs.map((tab) => ({
    id: tab.id,
    treeId: tab.id,
    tabId: tab.id,
    label: tab.name || "数据开发任务",
    name: tab.name || "数据开发任务",
    typaCode: tab.typaCode || tab.nodeData?.typaCode || "",
    datasourceType: tab.typaCode || tab.nodeData?.typaCode || "",
    draftJson: tab.nodeData?.draftJson || tab.form?.draftJson || "",
    nodeKey: `RECENT_TASK_${tab.id}`,
    nodeType: NODE_TYPES.DEV_TASK,
    isRecentTask: true,
    children: [],
    leaf: true,
    raw: {
      ...(tab.nodeData || tab.form?.taskConfig || {}),
      id: tab.id,
      name: tab.name,
      type: "3",
      _tab: tab,
      _isRecentTask: true,
    },
  }));
}

function normalizeDevTree(nodes = []) {
  return nodes.map((item) => {
    const isTask = item.type === "3";
    const children = normalizeDevTree(item.children || []);
    return {
      ...item,
      label: item.label || item.name,
      nodeKey: isTask
        ? `DEV_TASK_${item.id || item.treeId || item.code}`
        : `DEV_CAT_${item.id || item.treeId || item.code}`,
      nodeType: isTask ? NODE_TYPES.DEV_TASK : NODE_TYPES.DEV_CAT,
      children,
      leaf: isTask || children.length === 0,
      raw: item,
    };
  });
}

function parseDatasourceConfig(config) {
  if (!config || !String(config).trim()) return {};
  try {
    return JSON.parse(config);
  } catch (e) {
    return {};
  }
}

function normalizeDatasourceTree(datasources = []) {
  return datasources.map((ds) => {
    const datasourceConfig = parseDatasourceConfig(ds.datasourceConfig);
    return {
      ...ds,
      id: ds.id,
      datasourceId: ds.id,
      label: ds.datasourceName,
      name: ds.datasourceName,
      nodeKey: `QUERY_DATASOURCE_${ds.id}`,
      nodeType: NODE_TYPES.DATASOURCE,
      datasourceType: ds.datasourceType,
      dbname: datasourceConfig.dbname,
      sid: datasourceConfig.sid,
      disabled: ds.disabled,
      children: [],
      leaf: false,
      raw: ds,
    };
  });
}

function normalizeTableTree(tables = [], datasource) {
  return tables.map((table) => ({
    ...table,
    id: table.tableName,
    datasourceId: datasource.datasourceId || datasource.id,
    datasourceType: datasource.datasourceType,
    label: table.tableName,
    name: table.tableName,
    tableName: table.tableName,
    nodeKey: `QUERY_TABLE_${datasource.datasourceId || datasource.id}_${
      table.tableName
    }`,
    nodeType: NODE_TYPES.TABLE,
    children: [],
    leaf: false,
    raw: table,
  }));
}

function normalizeColumnTree(columns = [], table) {
  return columns.map((column) => ({
    ...column,
    id: column.columnName,
    label: column.columnName,
    name: column.columnName,
    columnName: column.columnName,
    tableName: table.tableName || table.id,
    datasourceId: table.datasourceId,
    nodeKey: `QUERY_COLUMN_${table.datasourceId}_${
      table.tableName || table.id
    }_${column.columnName}`,
    nodeType: NODE_TYPES.COLUMN,
    children: [],
    leaf: true,
    raw: column,
  }));
}

/**
 * 取数据开发目录的子节点列表：
 * 旧接口返回带"数据开发"包装节点，取其 children；
 * 新接口（buildTaskCatTree）最外层直接是真实类目，整个列表即树内容
 * @param {Array} list 接口返回的 data 数组
 * @returns {Array} 数据开发树的一级节点列表
 */
function getDevTreeChildren(list = []) {
  const wrapper = list.find(
    (item) => item.label === "数据开发" || item.name === "数据开发"
  );
  return (wrapper ? wrapper.children : list) || [];
}

function getMainRootNodes() {
  const nodes = treeData.value.filter(
    (node) => node.nodeKey !== ROOT_KEYS.RECENT
  );
  if (activeCategoryMode.value === CATEGORY_MODES.DEV) {
    return nodes.filter((node) => node.nodeKey === ROOT_KEYS.DEV);
  }
  if (activeCategoryMode.value === CATEGORY_MODES.QUERY) {
    return nodes.filter((node) => node.nodeKey === ROOT_KEYS.QUERY);
  }
  return nodes;
}

function getVisibleRootKeys() {
  return getMainRootNodes().map((node) => node.nodeKey);
}

function expandVisibleRoots() {
  nextTick(() => {
    const nodeMap = treeRef.value?.store?.nodesMap || {};
    getVisibleRootKeys().forEach((key) => {
      if (nodeMap[key]) {
        nodeMap[key].expand?.();
      }
    });
  });
}

function syncMainTreeData() {
  mainTreeData.value = getMainRootNodes();
  mainDefaultExpandedKeys.value = Array.from(
    new Set([...getVisibleRootKeys(), ...expandedKeys.value])
  );
  expandVisibleRoots();
}

function syncRecentTreeData() {
  const recentRoot = treeData.value.find(
    (node) => node.nodeKey === ROOT_KEYS.RECENT
  );
  if (recentRoot) {
    recentRoot.children = normalizeRecentTabs(props.recentTabs);
    recentTreeData.value = [recentRoot];
    return;
  }
  recentTreeData.value = [
    createRootNode(
      ROOT_KEYS.RECENT,
      "最近查看",
      normalizeRecentTabs(props.recentTabs)
    ),
  ];
}

function updateLeftWidth(width) {
  innerLeftWidth.value = width;
  emit("update:leftWidth", width);
  emit("update:left-width", width);
}

function collapseCategoryPanel() {
  recentOnlyMode.value = false;
  if (props.panelFloating) {
    isCategoryPanelCollapsed.value = true;
    closeNodeMenu();
    return;
  }
  if (innerLeftWidth.value > COLLAPSED_LEFT_WIDTH) {
    expandedLeftWidth.value = innerLeftWidth.value;
  }
  isCategoryPanelCollapsed.value = true;
  updateLeftWidth(COLLAPSED_LEFT_WIDTH);
  closeNodeMenu();
}

function expandCategoryPanel() {
  if (!isCategoryPanelCollapsed.value) return;
  if (props.panelFloating) {
    isCategoryPanelCollapsed.value = false;
    return;
  }
  isCategoryPanelCollapsed.value = false;
  updateLeftWidth(Math.max(expandedLeftWidth.value, MIN_LEFT_WIDTH));
}

function handleAllCategoryClick() {
  const shouldCollapsePanel =
    activeCategoryMode.value === CATEGORY_MODES.ALL &&
    !isCategoryPanelCollapsed.value;
  showRecentPanel.value = !shouldCollapsePanel;
  recentOnlyMode.value = false;
  activeCategoryMode.value = CATEGORY_MODES.ALL;
  emit("clear-bottom-toolbar");
  if (shouldCollapsePanel) {
    collapseCategoryPanel();
    return;
  }
  expandCategoryPanel();
  syncMainTreeData();
}

function setCategoryMode(mode) {
  const isSameExpandedMode =
    activeCategoryMode.value === mode &&
    !isCategoryPanelCollapsed.value &&
    !recentOnlyMode.value;
  if (isSameExpandedMode) {
    if (showRecentPanel.value) {
      activeCategoryMode.value = "";
      recentOnlyMode.value = true;
      showRecentPanel.value = true;
      expandCategoryPanel();
      return;
    }
    collapseCategoryPanel();
    return;
  }
  recentOnlyMode.value = false;
  showRecentPanel.value = true;
  activeCategoryMode.value = mode;
  expandCategoryPanel();
  syncMainTreeData();
}

function toggleRecentPanel() {
  if (isCategoryPanelCollapsed.value) {
    activeCategoryMode.value = "";
    recentOnlyMode.value = true;
    showRecentPanel.value = true;
    expandCategoryPanel();
    return;
  }
  if (recentOnlyMode.value) {
    showRecentPanel.value = false;
    recentOnlyMode.value = false;
    collapseCategoryPanel();
    return;
  }
  expandCategoryPanel();
  showRecentPanel.value = !showRecentPanel.value;
}

async function refreshTree() {
  loading.value = true;
  try {
    const [devRes, datasourceRows] = await Promise.all([
      props.api?.loadDevTree ? props.api.loadDevTree() : getDppEtlTaskListTree({
        projectId: props.projectId || props.extraParams.projectId,
        projectCode: props.projectCode || props.extraParams.projectCode,
        types: "3",
        processType: props.processType || undefined,
      }).catch(() => ({ data: [] })),
      getDatasourceData(props.api?.loadDevTree
        ? { projectId: props.extraParams.projectId, projectCode: props.extraParams.projectCode, pageNum: 1, pageSize: -1 }
        : undefined).catch(() => []),
    ]);

    const devChildren = props.api?.loadDevTree ? devRes : getDevTreeChildren(devRes?.data || []);
    treeData.value = [
      createRootNode(
        ROOT_KEYS.DEV,
        "数据开发",
        normalizeDevTree(devChildren)
      ),
      createRootNode(
        ROOT_KEYS.QUERY,
        "数据连接目录",
        normalizeDatasourceTree(
          getAvailableDatasource(datasourceRows, "daDataQuery")
        )
      ),
      createRootNode(
        ROOT_KEYS.RECENT,
        "最近查看",
        normalizeRecentTabs(props.recentTabs)
      ),
    ];
    syncRecentTreeData();

    defaultExpandedKeys.value = expandedKeys.value.length
      ? expandedKeys.value
      : [ROOT_KEYS.DEV, ROOT_KEYS.QUERY, ROOT_KEYS.RECENT];
    syncMainTreeData();
  } finally {
    loading.value = false;
  }
}

function loadMainNode(node, resolve, reject) {
  loadNode(node, resolve, reject, mainTreeData.value);
}

function loadRecentNode(node, resolve, reject) {
  loadNode(node, resolve, reject, recentTreeData.value);
}

async function loadNode(node, resolve, reject, rootData = treeData.value) {
  const data = node.data;
  if (node.level === 0) {
    resolve(rootData);
    return;
  }
  if (!data) {
    resolve([]);
    return;
  }
  if (Array.isArray(data.children) && data.children.length > 0) {
    resolve(data.children);
    return;
  }
  if (data.nodeType === NODE_TYPES.DATASOURCE) {
    try {
      const res = await tableList(data.datasourceId || data.id, -1);
      data.children = normalizeTableTree(res?.data || [], data);
      data.childrenLoaded = true;
      resolve(data.children);
    } catch (e) {
      reject?.();
    }
    return;
  }
  if (data.nodeType === NODE_TYPES.TABLE) {
    try {
      const res = await getColumnByAssetId({
        id: data.datasourceId,
        tableName: data.tableName || data.id,
      });
      data.children = normalizeColumnTree(res?.data || [], data);
      data.childrenLoaded = true;
      resolve(data.children);
    } catch (e) {
      reject?.();
    }
    return;
  }
  resolve([]);
}

function handleNodeClick(data, node) {
  if (data.disabled) return;
  emit("node-click", data, node);
}

function handleNodeExpand(data) {
  if (!expandedKeys.value.includes(data.nodeKey)) {
    expandedKeys.value.push(data.nodeKey);
  }
}

function handleNodeCollapse(data) {
  const index = expandedKeys.value.indexOf(data.nodeKey);
  if (index > -1) {
    expandedKeys.value.splice(index, 1);
  }
}

function filterNode(value, data) {
  if (!value) return true;
  const keyword = String(value).toLowerCase();
  return [
    data.label,
    data.name,
    data.tableName,
    data.tableComment,
    data.columnName,
    data.columnComment,
  ]
    .filter(Boolean)
    .some((text) => String(text).toLowerCase().includes(keyword));
}

function loadTreeNodeChildren(node) {
  if (!node || node.loaded || node.isLeaf) return Promise.resolve();
  const wasExpanded = node.expanded;
  return new Promise((resolve) => {
    node.expand?.(() => {
      if (!wasExpanded) node.collapse?.();
      resolve();
    });
  });
}

async function ensureDevTreeLoaded(nodes = []) {
  for (const data of nodes) {
    if (!data || data.nodeType === NODE_TYPES.DEV_TASK) continue;
    const node = await waitForTreeNode(data.nodeKey, 16);
    if (!node) continue;
    await loadTreeNodeChildren(node);
    await ensureDevTreeLoaded(data.children || []);
  }
}

let devTreeLoadPromise = null;
function prepareDevTreeForFilter() {
  if (devTreeLoadPromise) return devTreeLoadPromise;
  const devRoot = mainTreeData.value.find(
    (node) => node.nodeKey === ROOT_KEYS.DEV
  );
  if (!devRoot) return Promise.resolve();
  devTreeLoadPromise = ensureDevTreeLoaded([devRoot]).finally(() => {
    devTreeLoadPromise = null;
  });
  return devTreeLoadPromise;
}

async function ensureQueryTreeLoaded(queryRoot) {
  const rootNode = await waitForTreeNode(queryRoot.nodeKey, 16);
  if (!rootNode) return;
  await loadTreeNodeChildren(rootNode);
}

let queryTreeLoadPromise = null;
function prepareQueryTreeForFilter() {
  if (queryTreeLoadPromise) return queryTreeLoadPromise;
  const queryRoot = mainTreeData.value.find(
    (node) => node.nodeKey === ROOT_KEYS.QUERY
  );
  if (!queryRoot) return Promise.resolve();
  queryTreeLoadPromise = ensureQueryTreeLoaded(queryRoot).finally(() => {
    queryTreeLoadPromise = null;
  });
  return queryTreeLoadPromise;
}

let filterSequence = 0;
watch(filterText, async (val) => {
  const currentSequence = ++filterSequence;
  if (String(val || "").trim()) {
    await Promise.all([prepareDevTreeForFilter(), prepareQueryTreeForFilter()]);
  }
  if (currentSequence !== filterSequence) return;
  treeRef.value?.filter(val);
  recentTreeRef.value?.filter(val);
});

watch(
  () => props.leftWidth,
  (val) => {
    innerLeftWidth.value = val;
    if (props.panelFloating) {
      isCategoryPanelCollapsed.value = false;
      return;
    }
    if (val <= COLLAPSED_LEFT_WIDTH) {
      isCategoryPanelCollapsed.value = true;
      return;
    }
    isCategoryPanelCollapsed.value = false;
    expandedLeftWidth.value = val;
  }
);

watch(
  () => props.panelFloating,
  (floating) => {
    if (floating) {
      isCategoryPanelCollapsed.value = false;
      return;
    }
    if (innerLeftWidth.value > COLLAPSED_LEFT_WIDTH) {
      isCategoryPanelCollapsed.value = false;
    }
  }
);

watch(
  () => props.recentTabs,
  () => {
    syncRecentTreeData();
  },
  { deep: true }
);

watch(
  [
    () => props.projectId,
    () => props.projectCode,
    () => props.extraParams.projectId,
    () => props.extraParams.projectCode,
    () => props.processType,
  ],
  () => {
    refreshTree();
  },
  { immediate: true }
);

const isResizing = ref(false);
let startX = 0;
function startResize(event) {
  event.preventDefault();
  isResizing.value = true;
  startX = event.clientX;
  document.body.style.cursor = "col-resize";
  document.body.style.userSelect = "none";
  document.addEventListener("mousemove", updateResize);
  document.addEventListener("mouseup", stopResize);
}

function stopResize() {
  isResizing.value = false;
  document.body.style.cursor = "";
  document.body.style.userSelect = "";
  document.removeEventListener("mousemove", updateResize);
  document.removeEventListener("mouseup", stopResize);
}

function updateResize(event) {
  if (!isResizing.value) return;
  const delta = event.clientX - startX;
  innerLeftWidth.value = Math.min(
    560,
    Math.max(MIN_LEFT_WIDTH, innerLeftWidth.value + delta)
  );
  expandedLeftWidth.value = innerLeftWidth.value;
  isCategoryPanelCollapsed.value = false;
  startX = event.clientX;
  emit("update:leftWidth", innerLeftWidth.value);
  emit("update:left-width", innerLeftWidth.value);
}

function clampRecentRatio(value) {
  return Math.min(66.666, Math.max(33.333, value));
}

function startRecentResize(event) {
  event.preventDefault();
  document.addEventListener("mousemove", updateRecentResize);
  document.addEventListener("mouseup", stopRecentResize);
}

function updateRecentResize(event) {
  const container = treeSectionsRef.value;
  if (!container) return;
  const rect = container.getBoundingClientRect();
  if (!rect.height) return;
  const nextHeight = rect.bottom - event.clientY;
  recentTreeRatio.value = clampRecentRatio((nextHeight / rect.height) * 100);
}

function stopRecentResize() {
  document.removeEventListener("mousemove", updateRecentResize);
  document.removeEventListener("mouseup", stopRecentResize);
}

function getQtWrapHeight() {
  if (!props.fitToQtWrap) {
    qtWrapheight.value = props.height;
    return;
  }
  const element = document.querySelector(".qt-wrap");
  if (!element) {
    qtWrapheight.value = "86vh";
    return;
  }
  const rect = element.getBoundingClientRect();
  const nextHeight = Math.max(360, window.innerHeight - rect.top - 15);
  const height = `${nextHeight}px`;
  qtWrapheight.value = height;
  document
    .querySelector(".develop-task-page")
    ?.style.setProperty("--develop-content-height", height);
}

function resetTree() {
  currentNodeKey.value = "";
  treeRef.value?.setCurrentKey(null);
  filterText.value = "";
}

function getTaskNodeId(data = {}) {
  const raw = data.raw || {};
  return (
    raw.id ||
    data.id ||
    data.treeId ||
    raw.treeId ||
    raw.code ||
    data.code ||
    ""
  );
}

function isTargetTaskNode(node = {}, taskId = "", taskName = "") {
  if (node.nodeType !== NODE_TYPES.DEV_TASK) return false;
  if (taskId && String(getTaskNodeId(node)) === String(taskId)) return true;
  const nodeName = node.label || node.name || node.raw?.name || "";
  return !!taskName && String(nodeName) === String(taskName);
}

function findTaskNodePath(nodes = [], taskId = "", taskName = "", path = []) {
  for (const node of nodes) {
    const nextPath = [...path, node];
    if (isTargetTaskNode(node, taskId, taskName)) {
      return nextPath;
    }
    const childPath = findTaskNodePath(
      node.children || [],
      taskId,
      taskName,
      nextPath
    );
    if (childPath.length) return childPath;
  }
  return [];
}

function waitTreeRender() {
  return new Promise((resolve) => {
    nextTick(() => requestAnimationFrame(resolve));
  });
}

function scrollCurrentTreeNodeToCenter() {
  const currentNode = treeRef.value?.$el?.querySelector?.(
    ".el-tree-node.is-current"
  );
  const scrollContainer = treeRef.value?.$el?.closest?.(".tree-wrapper");
  if (!currentNode || !scrollContainer) return;
  const nodeRect = currentNode.getBoundingClientRect();
  const containerRect = scrollContainer.getBoundingClientRect();
  scrollContainer.scrollTop +=
    nodeRect.top -
    containerRect.top -
    containerRect.height / 2 +
    nodeRect.height / 2;
}

async function waitForTreeNode(key, retries = 32) {
  for (let index = 0; index < retries; index += 1) {
    const node = treeRef.value?.store?.nodesMap?.[key];
    if (node) return node;
    await waitTreeRender();
  }
  return null;
}

async function expandTreeNodeAndWait(node, childKey = "", retries = 40) {
  if (!node) return false;
  node.expand?.();
  for (let index = 0; index < retries; index += 1) {
    await waitTreeRender();
    if (childKey && treeRef.value?.store?.nodesMap?.[childKey]) {
      return true;
    }
    if (!childKey && node.expanded && !node.loading) {
      return true;
    }
  }
  return childKey
    ? !!treeRef.value?.store?.nodesMap?.[childKey]
    : !!node.expanded;
}

async function selectTreeNodeByKey(key, retries = 16) {
  for (let index = 0; index < retries; index += 1) {
    const targetNode = await waitForTreeNode(key, 2);
    if (!targetNode) {
      await waitTreeRender();
      continue;
    }
    currentNodeKey.value = "";
    treeRef.value?.setCurrentKey(null);
    await waitTreeRender();
    currentNodeKey.value = key;
    treeRef.value?.setCurrentKey(key, true);
    treeRef.value?.setCurrentNode?.(targetNode.data, true);
    await waitTreeRender();
    const currentKey =
      treeRef.value?.getCurrentKey?.() ||
      treeRef.value?.store?.currentNode?.key ||
      treeRef.value?.store?.currentNode?.data?.nodeKey;
    if (String(currentKey || "") === String(key)) {
      scrollCurrentTreeNodeToCenter();
      return true;
    }
  }
  return false;
}

async function expandTaskPathAndSelect(path = []) {
  const target = path[path.length - 1];
  const targetKey = target?.nodeKey;
  if (!targetKey) return false;
  const expandKeys = path
    .filter((node) => node.nodeType !== NODE_TYPES.DEV_TASK)
    .map((node) => node.nodeKey);
  expandedKeys.value = Array.from(
    new Set([...expandedKeys.value, ...expandKeys])
  );
  await waitTreeRender();
  for (let index = 0; index < expandKeys.length; index += 1) {
    const key = expandKeys[index];
    const childKey = path[index + 1]?.nodeKey || targetKey;
    const node = await waitForTreeNode(key, 16);
    const expanded = await expandTreeNodeAndWait(node, childKey);
    if (!expanded) return false;
  }
  const targetNode = await waitForTreeNode(targetKey, 40);
  if (!targetNode) return false;
  return selectTreeNodeByKey(targetKey);
}

async function locateTaskNode(task = {}) {
  const taskId = task.id || task.taskId || task.treeId || "";
  const taskName = task.name || task.label || "";
  recentOnlyMode.value = false;
  showRecentPanel.value = true;
  activeCategoryMode.value = CATEGORY_MODES.ALL;
  expandCategoryPanel();
  await waitTreeRender();
  await waitTreeRender();
  if (filterText.value) {
    filterText.value = "";
    await waitTreeRender();
  }
  syncMainTreeData();
  await waitTreeRender();
  await waitTreeRender();
  const taskPath = findTaskNodePath(mainTreeData.value, taskId, taskName);
  const selected = await expandTaskPathAndSelect(taskPath);
  if (selected) return true;
  if (taskName) {
    filterText.value = taskName;
    await waitTreeRender();
    const fallbackPath = findTaskNodePath(mainTreeData.value, "", taskName);
    return expandTaskPathAndSelect(fallbackPath);
  }
  return false;
}

onMounted(() => {
  dialogAppendTarget.value = document.querySelector(".app-container");
  getQtWrapHeight();
  requestAnimationFrame(getQtWrapHeight);

  const targetElement = document.querySelector(".qt-wrap");
  if (props.fitToQtWrap && targetElement) {
    resizeObserver = new ResizeObserver(getQtWrapHeight);
    resizeObserver.observe(targetElement);
  }
  const appContainer = document.querySelector(".app-container");
  if (props.fitToQtWrap && appContainer) {
    mutationObserver = new MutationObserver(() => {
      requestAnimationFrame(getQtWrapHeight);
    });
    mutationObserver.observe(appContainer, {
      childList: true,
      subtree: true,
    });
  }
  window.addEventListener("resize", getQtWrapHeight);
  document.addEventListener("mousedown", handleDocumentClick, true);
  document.addEventListener("contextmenu", handleDocumentClick, true);
  window.addEventListener("blur", closeNodeMenu);
});

onUnmounted(() => {
  if (resizeObserver) {
    const targetElement = document.querySelector(".qt-wrap");
    if (targetElement) {
      resizeObserver.unobserve(targetElement);
    }
    resizeObserver.disconnect();
  }
  if (mutationObserver) {
    mutationObserver.disconnect();
  }
  document
    .querySelector(".develop-task-page")
    ?.style.removeProperty("--develop-content-height");
  window.removeEventListener("resize", getQtWrapHeight);
  document.removeEventListener("mousedown", handleDocumentClick, true);
  document.removeEventListener("contextmenu", handleDocumentClick, true);
  window.removeEventListener("blur", closeNodeMenu);
  stopResize();
  stopRecentResize();
});

defineExpose({
  resetTree,
  refreshTree,
  collapseCategoryPanel,
  expandCategoryPanel,
  locateTaskNode,
});
</script>

<style scoped lang="scss">
.left-pane {
  padding-top: 0;
  box-sizing: border-box;
  background-color: var(--qt-page-background);
  overflow: hidden;
  position: relative;
  --develop-divider-color: #e6eaf2;
  --develop-left-toolbar-divider: 54px;
  --resource-tree-row-height: 24px;
  --resource-tree-indent: 14px;
  --resource-tree-icon-size: 15px;
  --resource-tree-font-size: 13px;
  --resource-tree-text-color: rgba(0, 0, 0, 0.847);
  --resource-tree-root-color: #303642;
  --resource-tree-placeholder-color: rgba(0, 0, 0, 0.45);
}

.left-pane::before {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  left: var(--develop-left-toolbar-divider);
  border-right: 1px solid var(--develop-divider-color);
  pointer-events: none;
  z-index: 4;
}

.left-tree {
  position: relative;
  background-color: var(--qt-surface-background);
  padding: 0;
  height: var(--qt-wrap-height);
  max-height: var(--qt-wrap-height);
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  scrollbar-width: thin;
  -ms-overflow-style: none;
}

.resource-titlebar {
  flex: 0 0 33px;
  height: 33px;
  border-bottom: 1px solid var(--develop-divider-color);
  background: var(--qt-surface-background);
  box-sizing: border-box;
  z-index: 3;
}

.left-pane.is-category-collapsed {
  .left-tree {
    padding-right: 0;
  }

  .category-panel {
    display: none;
  }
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

.resource-layout {
  min-height: 0;
  flex: 1;
  display: flex;
  overflow: hidden;
}

.category-toolbar {
  width: var(--develop-left-toolbar-divider);
  flex: 0 0 var(--develop-left-toolbar-divider);
  padding-right: 0;
  position: relative;
  z-index: 2;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.toolbar-group {
  display: flex;
  flex-direction: column;
  gap: var(--qt-space-3);
}

.category-toolbar > .toolbar-group:first-child {
  margin-top: 10px;
}

.toolbar-bottom {
  margin-top: auto;
  margin-bottom: 42px;
}

.toolbar-button {
  width: 28px;
  height: 28px;
  padding: 0;
  border: 1px solid var(--qt-primary);
  border-radius: var(--qt-radius-small);
  background: rgba(var(--qt-primary-rgb), 0.1);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.16s ease, border-color 0.16s ease;

  img {
    width: 16px;
    height: 16px;
    object-fit: contain;
  }

  &:hover,
  &.active {
    background: var(--qt-primary);
    border-color: var(--qt-primary);

    img {
      filter: brightness(0) invert(1);
    }
  }

  &.is-placeholder {
    cursor: default;
  }
}

.category-panel {
  position: relative;
  z-index: 2;
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-left: 0;
  overflow: hidden;

  &.is-floating {
    position: fixed;
    z-index: 10000;
    padding-left: 0;
    border: 1px solid #dce4f2;
    background: var(--qt-surface-background);
    box-shadow: 0 10px 28px rgba(20, 45, 90, 0.18);
  }
}

.head-container {
  margin: var(--qt-space-3) 18px;
}

:deep(.filter-tree .el-input__wrapper) {
  min-height: 28px;
  height: 28px;
  border-radius: var(--qt-radius-small);
  box-shadow: 0 0 0 1px var(--qt-border-color) inset;
  transition: box-shadow 0.16s ease;
}

:deep(.filter-tree .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
}

:deep(.filter-tree.is-focus .el-input__wrapper),
:deep(.filter-tree:focus-within .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--qt-primary) inset;
}

:deep(.filter-tree .el-input__inner) {
  height: 28px;
  line-height: 28px;
  font-size: var(--qt-font-size-base) !important;
  color: var(--resource-tree-text-color);
}

:deep(.filter-tree .el-input__inner::placeholder) {
  font-size: 11px !important;
  color: var(--resource-tree-placeholder-color);
}

:deep(.filter-tree .el-input__prefix),
:deep(.filter-tree .el-input__prefix-inner) {
  font-size: var(--qt-font-size-base) !important;
  line-height: 14px;
}

:deep(.filter-tree .el-input__prefix .el-icon) {
  color: var(--qt-primary);
  width: 14px;
  height: 14px;
  font-size: var(--qt-font-size-base) !important;
  line-height: 14px;
  flex-shrink: 0;
}

:deep(.filter-tree .el-input__prefix .el-icon svg) {
  display: block;
  width: 14px;
  height: 14px;
}

.tree-sections {
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.tree-wrapper {
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 0 18px;
  box-sizing: border-box;
}

.main-tree-wrapper {
  flex: 1 1 auto;
}

.recent-tree-wrapper {
  flex: 0 0 33.333%;
  padding-top: 2px;
  background: var(--qt-surface-background);
}

.recent-resize-bar {
  height: 8px;
  flex: 0 0 8px;
  cursor: row-resize;
  position: relative;

  &::before {
    content: "";
    position: absolute;
    left: 12px;
    right: 12px;
    bottom: 0;
    border-top: 1px solid var(--develop-divider-color);
  }

  &:hover::before {
    border-top-color: var(--develop-divider-color);
  }
}

.resize-bar {
  width: 0;
  flex: 0 0 0;
  height: 100%;
  align-self: stretch;
  cursor: col-resize;
  background-color: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: visible;
  z-index: 3;
}

.resize-bar::before {
  display: none;
}

.resize-handle-sx {
  position: absolute;
  top: 0;
  left: -4px;
  width: 8px;
  height: 100%;
  cursor: col-resize;
}

.zjsx {
  display: none;
  width: 5px;
  height: 50px;
  border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}

.custom-tree-node {
  flex: 1 1 0;
  width: 0;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 6px;
  padding-right: 3px;
  position: relative;
  box-sizing: border-box;
  color: var(--resource-tree-text-color);
  overflow: hidden;

  &.is-disabled {
    color: #999;
    cursor: default;
  }

  &.is-root-node {
    color: var(--resource-tree-root-color);

    .treelabel {
      color: var(--resource-tree-root-color);
      font-weight: 600;
    }
  }

  &:hover,
  &:focus-within {
    .node-more {
      opacity: 1;
      pointer-events: auto;
    }
  }
}

.custom-tree-node.has-node-menu:hover,
.custom-tree-node.has-node-menu:focus-within {
  padding-right: 25px;
}

.node-more {
  width: 18px;
  height: 18px;
  padding: 0;
  border: 0;
  border-radius: var(--qt-radius-small);
  background: transparent;
  color: #687385;
  position: absolute;
  top: 50%;
  right: 2px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 2px;
  flex-shrink: 0;
  transform: translateY(-50%);
  cursor: pointer;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.16s ease, background-color 0.16s ease;

  &:hover {
    background: rgba(var(--qt-primary-rgb), 0.08);
  }

  span,
  &::before,
  &::after {
    width: 3px;
    height: 3px;
    border-radius: 50%;
    background: currentColor;
    display: block;
    content: "";
  }

  span {
    margin: 0;
  }
}

.node-action-menu {
  position: fixed;
  z-index: 2600;
  width: 148px;
  padding: var(--qt-space-1) 0;
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-medium);
  background: var(--qt-surface-background);
  box-shadow: 0 6px 18px rgba(31, 35, 41, 0.14);
  box-sizing: border-box;
}

.node-action-menu-item {
  width: 100%;
  height: 34px;
  padding: 0 var(--qt-space-3);
  border: 0;
  background: var(--qt-surface-background);
  color: #1f2329;
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  text-align: left;
  font-size: 13px;
  line-height: 18px;
  cursor: pointer;

  img {
    width: 16px;
    height: 16px;
    object-fit: contain;
    flex-shrink: 0;
    transform: translateY(-1px);
  }

  .node-action-menu-icon {
    width: 16px;
    height: 16px;
    font-size: 16px;
    color: currentColor;
    flex-shrink: 0;
    transform: translateY(-1px);
  }

  span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &:hover {
    background: rgba(var(--qt-primary-rgb), 0.08);
    color: var(--qt-primary);
  }

  &.disabled,
  &:disabled {
    color: #c0c4cc;
    cursor: not-allowed;

    img {
      filter: grayscale(1);
      opacity: 0.35;
    }

    .node-action-menu-icon {
      color: #c0c4cc;
      opacity: 0.55;
    }

    &:hover {
      background: var(--qt-surface-background);
      color: #c0c4cc;
    }
  }
}

.node-action-menu.is-task-menu {
  .node-action-menu-item:not(.disabled):not(:disabled) {
    color: #303642;

    img {
      filter: brightness(0) saturate(100%) !important;
      opacity: 1 !important;
    }

    .node-action-menu-icon {
      color: #000000;
      opacity: 1;
    }

    &:hover {
      background: rgba(var(--qt-primary-rgb), 0.08);
      color: #303642;
    }
  }
}

.node-action-menu .node-action-menu-item.danger:not(.disabled):not(:disabled) {
  color: var(--qt-status-danger);

  .node-action-menu-icon {
    color: currentColor;
  }

  &:hover {
    background: rgba(245, 108, 108, 0.08);
    color: var(--qt-status-danger);
  }
}

.node-action-menu.is-develop-task-menu {
  width: 112px;
}

.node-icon {
  width: var(--resource-tree-icon-size);
  height: var(--resource-tree-icon-size);
  flex-shrink: 0;
  object-fit: contain;
  transform: translateY(-1px);
}

.treelabel {
  flex: 0 1 auto;
  min-width: 0;
  max-width: 100%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: var(--resource-tree-font-size);
  line-height: var(--resource-tree-row-height);
  font-weight: var(--qt-font-weight-regular);
  color: inherit;
}

.task-status-dot {
  width: 7px;
  height: 7px;
  flex: 0 0 7px;
  border-radius: 50%;
  background: #b8bec8;

  &.is-online {
    background: var(--qt-status-success);
  }
}

.node-count {
  flex-shrink: 0;
  color: var(--qt-text-secondary);
  font-size: 12px;
}

:deep(.dept-tree) {
  --el-tree-node-content-height: var(--resource-tree-row-height);
  --resource-tree-hover-bg: var(--qt-primary-light);
  --el-tree-node-hover-bg-color: var(--resource-tree-hover-bg);
  font-size: var(--resource-tree-font-size);
  color: var(--resource-tree-text-color);

  &.el-tree--highlight-current
    .el-tree-node.is-current
    > .el-tree-node__content {
    background-color: var(--resource-tree-hover-bg) !important;
    color: var(--resource-tree-text-color) !important;

    .custom-tree-node {
      color: inherit;
    }

    .custom-tree-node.is-root-node {
      color: var(--resource-tree-root-color);

      .treelabel {
        color: var(--resource-tree-root-color);
        font-weight: 600;
      }
    }
  }

  .el-tree-node__content {
    height: var(--resource-tree-row-height) !important;
    min-height: var(--resource-tree-row-height) !important;
    line-height: var(--resource-tree-row-height) !important;
    padding-top: 0 !important;
    padding-bottom: 0 !important;
    border-radius: var(--qt-radius-small);
    color: var(--resource-tree-text-color);
  }

  .el-tree-node__content:hover {
    background-color: var(--resource-tree-hover-bg) !important;
  }

  .el-tree-node__expand-icon {
    width: 14px;
    height: var(--resource-tree-row-height) !important;
    line-height: var(--resource-tree-row-height) !important;
    padding: 0 var(--qt-space-1) 0 0;
    color: transparent;
    transform: none !important;
    position: relative;
    flex-shrink: 0;

    svg {
      display: none;
    }

    &::before {
      content: "";
      position: absolute;
      top: 50%;
      left: 50%;
      width: 4px;
      height: 4px;
      border-right: 1.3px solid var(--qt-text-primary);
      border-bottom: 1.3px solid var(--qt-text-primary);
      transform: translate(-60%, -50%) rotate(-45deg);
      transition: transform 0.16s ease;
    }

    &.expanded::before {
      transform: translate(-50%, -65%) rotate(45deg);
    }

    &.is-leaf::before {
      display: none;
    }
  }

  .el-tree-node__children {
    --el-tree-node-content-height: var(--resource-tree-row-height);
  }

  .el-tree-node {
    margin: 0;
  }

  .el-tree-node__content {
    padding-top: 0;
    padding-bottom: 0;
  }
}
</style>

<style lang="scss">
.category-toolbar-tooltip.el-popper {
  color: #1f2329;
  background: var(--qt-surface-background);
  border: 1px solid var(--qt-border-color);
  box-shadow: 0 2px 8px rgba(31, 35, 41, 0.12);

  .el-popper__arrow::before {
    background: var(--qt-surface-background);
    border-color: var(--qt-border-color);
  }
}
</style>
