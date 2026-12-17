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
      width: `${localLeftWidth}px`,
      marginLeft: localLeftWidth == 0 ? '-15px' : '0px',
      '--qt-wrap-height': qtWrapheight,
    }"
      class="left-pane"
  >
    <div class="search-wrapper">
      <el-input
          class="filter-tree"
          v-model="deptName"
          :placeholder="placeholder"
          clearable
          prefix-icon="Search"
      />
    </div>

    <div class="left-tree">
      <!-- 树 -->
      <div class="tree-container" v-loading="loading">
        <el-tree
            class="dept-tree"
            ref="deptTreeRef"
            :data="deptOptions"
            node-key="id"
            highlight-current
            :props="{ label: 'name', children: 'children', isLeaf: 'isLeaf' }"
            :lazy="true"
            :load="handleNodeLoad"
            :default-expand-all="defaultExpand"
            :filter-node-method="filterNode"
            @node-contextmenu="onNodeContextMenu"
        >
          <template #default="{ node, data }">
            <span
                class="custom-tree-node"
                @dblclick.stop="handleNodeClick(data, node, 'node')"
            >
              <!-- 数据源/层级图标 -->
              <img
                  v-if="node.level == 1"
                  :src="getDatasourceIcon(data.datasourceType)"
                  class="node-icon"
              />
              <img
                  v-if="node.level == 2"
                  src="@/assets/common/images/sr.png"
                  class="node-icon"
              />
              <img
                  v-if="node.level == 3"
                  src="@/assets/common/images/zt.png"
                  class="node-icon"
              />
              <!-- label -->
              <span class="treelabel">{{ node.label }}</span>

              <!-- 状态图标 -->
              <el-icon
                  v-if="data.loadSuccess"
                  style="color: #22c55e; margin-left: 6px"
                  class="iconimg"
                  title="加载成功"
              >
                <CircleCheckFilled />
              </el-icon>
              <el-icon
                  v-if="data.loadError"
                  style="color: #facc15; margin-left: 6px; cursor: pointer"
                  class="iconimg"
                  @click.stop="retryLoad(node)"
                  title="加载失败，点击重试"
              >
                <WarnTriangleFilled />
              </el-icon>
            </span>
          </template>
        </el-tree>
      </div>

      <!-- 右键菜单 -->
      <div
          v-if="contextMenuVisible"
          :style="{ top: `${contextMenuY}px`, left: `${contextMenuX}px` }"
          class="context-menu"
          @click.stop
      >
        <ul>
          <li @click="generateSQL('SELECT')">SELECT</li>
        </ul>
      </div>
    </div>
  </el-aside>

  <!-- 拖拽栏 -->
  <div class="resize-bar" @mousedown="startResize">
    <div class="resize-handle-sx">
      <span class="zjsx"></span>
      <el-icon
          v-if="localLeftWidth == 0"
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
import {
  ref,
  watch,
  onMounted,
  onBeforeUnmount,
  getCurrentInstance,
} from "vue";
import { debounce } from "lodash-es";
import {
  ArrowLeft,
  ArrowRight,
  CircleCheckFilled,
  WarnTriangleFilled,
} from "@element-plus/icons-vue";
import { getDatasourceIcon } from "@/utils/datasource";
import { useTreePanel } from "@/components/QtTree/composables/useTreePanel.js";
const { proxy } = getCurrentInstance();

const props = defineProps({
  deptOptions: { type: Array, default: () => [] },
  leftWidth: { type: Number, default: 280 },
  placeholder: { type: String, default: "请输入部门名称" },
  defaultExpand: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
  headerOffset: { type: Number, default: undefined },
  /**
   * 父组件显式指定容器高度（优先级高于 useTreePanel 的 DOM 自动测量）
   * 支持：数字（自动加 px）、CSS 字符串（如 'calc(100vh - 250px)'、'500px'、'80vh'）
   * 未传或传空时，退回 DOM 自动测量 + headerOffset
   */
  wrapHeight: { type: [String, Number], default: undefined },
  /** 为 false 时不显示内置右键菜单，改为抛出 node-contextmenu 事件由调用方自定义 */
  builtinContextMenu: { type: Boolean, default: true },
});
const emit = defineEmits([
  "node-click",
  "update:deptName",
  "update:leftWidth",
  "nodeload-click",
  "node-contextmenu",
]);

const deptName = ref("");
const deptTreeRef = ref(null);

// 容器面板层：宽度拖拽 / 折叠 / 动态高度（与 DeptTree/index.vue 同源）
const {
  localLeftWidth,
  qtWrapheight,
  startResize,
  toggleCollapse,
} = useTreePanel({ props, emit });

const contextMenuVisible = ref(false);
const contextMenuX = ref(0);
const contextMenuY = ref(0);
const contextMenuNode = ref(null);

// 右键菜单
const onNodeContextMenu = (event, data, node) => {
  event.preventDefault();
  if (!props.builtinContextMenu) {
    contextMenuVisible.value = false;
    emit("node-contextmenu", event, data, node);
    return;
  }
  if (node.level !== 2) {
    contextMenuVisible.value = false;
    return;
  }
  contextMenuVisible.value = true;
  contextMenuX.value = event.clientX;
  contextMenuY.value = event.clientY;
  contextMenuNode.value = { data, node };
};

const generateSQL = (type) => {
  if (!contextMenuNode.value) return;
  const { data, node } = contextMenuNode.value;
  const parentData = node.parent ? node.parent.data : null;
  const dbname = parentData?.dbname;
  const catalogName = parentData?.catalogName;
  const datasourceType = parentData?.datasourceType;
  const sid = parentData?.sid; // schema
  const tableName = data.name || null;

  const fields =
      (node.childNodes || [])
          .map((childNode) => childNode.data?.name)
          .filter(Boolean)
          .join(", ") || "*";

  let fromPart = tableName;
  console.log("🚀 ~ generateSQL ~ datasourceType:", datasourceType);
  if (
      datasourceType == "Kingbase8" ||
      datasourceType == "SQL_Server" ||
      datasourceType == "SQL_Server2008" ||
      datasourceType == "PostgreSQL" ||
      datasourceType == "DB2"
  ) {
    fromPart = dbname ? `${dbname}.${sid}.${tableName}` : tableName;
  } else if (datasourceType == "OSCAR") {
    fromPart = dbname ? `${sid}.${tableName}` : tableName;
  } else if (datasourceType == "StarRocks") {
    fromPart = catalogName
        ? `${catalogName}.${dbname}.${tableName}`
        : dbname
            ? `${dbname}.${tableName}`
            : tableName;
  } else {
    fromPart = dbname ? `${dbname}.${tableName}` : tableName;
  }
  const sql = `SELECT ${fields} FROM ${fromPart};`;
  contextMenuVisible.value = false;
  handleNodeClick(sql, node, "sql");
};

// 点击空白关闭右键菜单
const onClickOutside = () => {
  contextMenuVisible.value = false;
};

const findExpandedLevelOneId = (node) => {
  if (!node) return null;

  if (node.level == 1) {
    if (node.expanded && node.data.loadError !== true) {
      return node.data.id;
    }
    return null;
  }
  return findExpandedLevelOneId(node.parent);
};

const handleNodeClick = (payload, node, type = "node") => {
  contextMenuVisible.value = false;
  if (payload?.level == 1) return;

  const parent = node?.parent?.data || null;
  const children = node?.childNodes?.map((n) => n.data) || [];

  const expandedRootId = findExpandedLevelOneId(node);
  console.log("🚀 ~ handleNodeClick ~ expandedRootId:", expandedRootId);
  emit("node-click", { type, payload, parent, children, expandedRootId }, node);
};

// 懒加载
const handleNodeLoad = (node, resolve) => {
  node.data.loadError = false;
  node.data.loadSuccess = false;
  emit(
      "nodeload-click",
      node,
      (children) => {
        node.data.loadSuccess = true;
        resolve(children);
      },
      () => {
        node.data.loadError = true;
        resolve([]);
      }
  );
};

const retryLoad = (node) => {
  if (!node) return;
  node.data.loadError = false;
  node.data.loadSuccess = false;
  node.loaded = false;
  node.expand();
};

// 树过滤
const filterNode = (value, data) => {
  if (!value) return true;
  return data.name.includes(value);
};
const filterTree = debounce((val) => {
  if (deptTreeRef.value) deptTreeRef.value.filter(val);
}, 300);

watch(deptName, (val) => {
  emit("update:deptName", val);
  filterTree(val);
});

onMounted(() => {
  window.addEventListener("click", onClickOutside);
});
onBeforeUnmount(() => {
  window.removeEventListener("click", onClickOutside);
});
</script>

<style scoped lang="scss">
@import '@/components/QtTree/tree-common.scss';

/* 图标左右间距与数据开发资源树保持一致：箭头与图标留 2px，图标与名称留 6px */
.custom-tree-node {
  gap: 6px;
}

.node-icon {
  width: 16px;
  height: 16px;
  margin-left: 2px;
  flex-shrink: 0;
}
</style>
