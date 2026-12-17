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
  <div class="app-containers" ref="app-container">
    <div class="flex-container">
      <!-- Main content on the right -->
      <div class="right-pane" v-loading="loading">
        <!-- <el-empty description=" 暂无任务流程" v-if="!nodeData?.locations || nodeData.locations.length === 0">
        </el-empty> -->
        <div
          id="graphContainer"
          class="graph-container"
          ref="graphContainer"
        ></div>
        <TeleportContainer />
        <!-- Toolbar -->
        <div class="toolbar" v-if="nodeData?.locations">
          <template v-for="item in toolbar" :key="item.id">
            <el-tooltip
              class="box-item"
              effect="light"
              :content="item.tip"
              placement="bottom"
              v-if="item.tip !== '重置' && item.tip !== '导出'"
            >
              <div class="qt-graph-toolbar-item" @click="toolbarClick(item)">
                <img :src="getAssetsFile(item.icon)" alt="" />
              </div>
            </el-tooltip>
          </template>
        </div>
      </div>
    </div>
    <!-- dynamic form -->
    <component
      :is="currentFormComponent"
      :visible="drawer"
      :key="currentNode?.id || Date.now()"
      :title="title"
      @update="closeDialog"
      :currentNode="currentNode"
      :info="route.query.info"
      :graph="graph"
    />
    <!-- Field preview pop-up window -->
    <FieldPreviewDialog ref="fieldPreviewDialog" />
  </div>
</template>
<script setup>
import { Graph } from "@antv/x6";
import { Dnd } from "@antv/x6-plugin-dnd";
import { ref, shallowRef, computed, onMounted, defineAsyncComponent } from "vue";
import { useThemeAsset } from "@/utils/theme";
import { useRoute, useRouter } from "vue-router";
import FieldPreviewDialog from "@/views/dpp/task/integratioTask/components/fieldPreview.vue";
import { getTreeData } from "@/views/dpp/task/integratioTask/data.js";
import { getLogByTaskInstanceId, getTaskInfo } from "@/api/dpp/task/etlTask";
// import taskConfigDialog from "@/views/dpp/etl/components//task.vue";
import useUserStore from "@/store/system/user";
import { Export } from "@antv/x6-plugin-export";
const userStore = useUserStore();
import { getTeleport } from "@antv/x6-vue-shape";
const TeleportContainer = defineComponent(getTeleport());
import { Selection } from "@antv/x6-plugin-selection";
import {
  usePlugins,
  fetchNodeUniqueKey,
  exportGraphAsPNG,
  useVueNode,
  renderGraphs,
} from "@/utils/dpp/opBase";
import { toolbar } from "@/utils/dpp/graph";
const { proxy } = getCurrentInstance();
const themeAsset = useThemeAsset();
const route = useRoute();
let hasUnsavedChanges = ref(false);
let nodeData = ref();
let graph = null;
let dnd = null;
const drawer = ref(false);
const taskConfigDialogVisible = ref(false);
const currentNode = shallowRef({});
const sourceNode = shallowRef({});
const formModules = import.meta.glob(
  "/src/views/dpp/task/integratioTask/components/**/*.vue"
);
const treeData = ref([]);
const currentFormComponent = computed(() => {
  if (!drawer.value || !currentNode.value) return null;
  const componentType = String(currentNode.value?.data?.componentType || "");
  let form = null;
  for (const group of treeData.value) {
    if (group.children && Array.isArray(group.children)) {
      const found = group.children.find(
        (c) => String(c.componentType || "") === componentType
      );
      if (found && found.form) {
        form = found.form;
        break;
      }
    }
  }
  if (!form) return null;
  const modulePath = Object.keys(formModules).find((p) => p.endsWith(form));
  if (!modulePath) return null;
  return defineAsyncComponent(formModules[modulePath]);
});
const props = defineProps({
  dppEtlTaskDetail: {
    type: Object,
    default: () => ({}),
  },
});
const undoDisabled = ref(null);
let loading = ref(false);
async function updateFlow(data) {
  initializeGraph();
  bindGraphEvents();
  if (data) {
    nodeData.value = data;
    renderGraphs(graph, nodeData.value);
    nextTick(() => {
      centerGraph();
    });
    const json =
      nodeData.value?.draftJson || nodeData.value?.taskConfig?.draftJson;
    treeData.value = [...getTreeData(getTaskType(json))];
  } else {
    const res = await getTaskInfo(route.query.id);
    initializeGraph();
    bindGraphEvents();
    nodeData.value = res.data;
    renderGraphs(graph, nodeData.value);
    centerGraph(); // 在初始化后直接调用，确保所有节点都被考虑在内进行居中处理。
    const json =
      nodeData.value?.draftJson || nodeData.value?.taskConfig?.draftJson;
    treeData.value = [...getTreeData(getTaskType(json))];
  }
}
useVueNode(graph);
const fieldPreviewDialog = ref();
// const updateGraphNode = (list) => {
//   updateGraphNodes(graph, list);
// };
const updateGraphNode = (nodeInstanceList) => {
  if (!graph || !Array.isArray(nodeInstanceList)) return;
  const codeNodeMap = {};
  graph.getNodes().forEach((node) => {
    const code = node.getData()?.code;
    console.log("🚀 ~ updateGraphNode ~ code:", code);
    if (code) codeNodeMap[String(code)] = node;
  });
  nodeInstanceList.forEach((inst) => {
    const node = codeNodeMap[String(inst.nodeCode)];
    if (node) {
      const oldData = node.getData() || {};
      node.setData({ ...oldData, status: inst.status });
    }
  });
};
/**
 * Right click on component to delete
 * @param {*}
 */
let selectedEdge = ref();

const title = ref("");

function initializeGraph() {
  graph = new Graph({
    container: proxy.$refs.graphContainer,
    width: "100%",
    height: "100%",
    grid: false,
    background: { color: "#ff0000" },
    autoResize: true,
    panning: false,
    interactive: {
      nodeMovable: () => false,
      edgeMovable: () => false,
      arrowMovable: () => false,
    },
    interacting: false,
    mousewheel: {
      enabled: true,
      zoomAtMousePosition: true,
      minScale: 0.5,
      maxScale: 3,
    },
  });
  // Disable Dnd
  dnd = new Dnd({
    target: graph,
    scaled: false,
    validateNode: () => false,
  });
  // Selection plugin
  graph.use(
    new Selection({
      enabled: true,
      multiple: true,
      rubberband: true,
      movable: false,
      showNodeSelectionBox: true,
    })
  );
  graph.use(new Export());
  usePlugins(graph);
}

function centerGraph() {
  const nodes = graph.getNodes(); // 获取所有节点
  if (nodes.length === 0) return; // 如果没有节点，则不执行任何操作

  let minX = Infinity,
    maxX = -Infinity,
    minY = Infinity,
    maxY = -Infinity;

  // 遍历所有节点以找到边界
  nodes.forEach((node) => {
    const bbox = node.getBBox(); // 获取节点的边界框
    minX = Math.min(minX, bbox.x);
    maxX = Math.max(maxX, bbox.x + bbox.width);
    minY = Math.min(minY, bbox.y);
    maxY = Math.max(maxY, bbox.y + bbox.height);
  });
  // 计算所有节点的中心点
  const centerX = (minX + maxX) / 2;
  const centerY = (minY + maxY) / 2;
  graph.centerContent([centerX, centerY], { padding: 20 }); // 设置中心点和内边距，使内容不完全贴边
}

// Save without code
const closeDialog = () => {
  drawer.value = false;
};
// Binding events
function bindGraphEvents() {
  graph.on("node:added", handleNodeAdded);

  graph.on("node:dblclick", handleNodeDblClick);
  if (route.query.info) {
    graph.getPlugin("keyboard")?.disable();
  }
}

// / Handle node addition event
async function handleNodeAdded({ node }) {
  if (!node.data.code) {
    node.data.code = await fetchNodeUniqueKey();
  }
  if (!loading.value) {
    hasUnsavedChanges.value = true;
    currentNode.value = {};
    sourceNode.value = {};
    const nodeData = graph.getNodes();
    const nodeType = node.data.taskParams.type;
    if (nodeType == "1" || nodeType == "2") {
      const existingNode = nodeData.find(
        (item) => item.data.taskParams.type === nodeType && item.id !== node.id
      );
    }
    if (nodeType !== "1") {
      handleNonInputNode(node);
    }
  }
}

// Handle non-input nodes
function handleNonInputNode(node) {
  const edges = graph.getEdges();
  edges.forEach((edge) => {
    if (edge.getTargetNode() == node) {
      sourceNode.value = edge.getSourceNode();
    }
  });
  // drawer.value = true; // 控制抽屉显示
}
function handleNodeDblClick({ node }, type = "edit") {
  graph.cleanSelection();
  hasUnsavedChanges.value = true;
  currentNode.value = node;
  drawer.value = true;
}
// Reset operation logic
const handleCancel = () => {
  proxy.$modal
    .confirm(`点击重置将清除所有未保存的更改，您确定要继续吗？`)
    .then(() => {
      // Refresh the current tab
      proxy.$tab.refreshPage(route);
    });
};
const toolbarClick = (item) => {
  switch (item.id) {
    // case "full-screen": {
    //   toggle();
    //   isfull.value = !isfull.value;
    //   break;
    // }
    case "zoom-in":
      graph.zoom(0.2);
      break;
    case "zoom-out":
      graph.zoom(-0.2);
      break;
    case "redo":
      if (graph.canRedo()) {
        graph.redo();
      }
      break;
    case "undo":
      if (graph.canUndo()) {
        graph.undo();
      }
      break;
    case "auto-fit":
      graph.centerContent();
      graph.zoomTo(1);
      break;
    case "export": {
      exportGraphAsPNG(graph);
      break;
    }
    case "reset": {
      handleCancel();
      break;
    }
  }
};

onMounted(() => {
  initializeGraph();
  bindGraphEvents();
  const json =
    nodeData.value?.draftJson || nodeData.value?.taskConfig?.draftJson;
  treeData.value = [...getTreeData(getTaskType(json))];
});

const getAssetsFile = (url) => {
  if (!url) return "";
  return themeAsset(`common/icons/task-toolbar/${url}`);
};
defineExpose({ updateFlow, updateGraphNode });
const getTaskType = (json) => {
  if (!json) return "SPARK";
  try {
    const type = json && JSON.parse(json).taskType;
    return type || "SPARK";
  } catch {
    return "SPARK";
  }
};
</script>

<style scoped lang="less">
.app-containers {
  height: 100%;
  overflow: hidden;
}

.flex-container {
  display: flex;
  min-height: calc(100vh - 455px) !important;
  overflow: hidden;
}

.right-pane {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;

  .graph-container {
    flex: 1;
    box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
  }

  .toolbar {
    position: absolute;
    top: 0px;
    left: 0px;
    display: flex;
    align-items: center;
    z-index: 100;
  }
}

/* X6 chart canvas style */
:deep(.x6-widget-selection-box) {
  fill: rgba(0, 123, 255, 0.3);
  stroke: #007bff;
  opacity: 1;
  pointer-events: none !important;
}

:deep(.x6-graph-background) {
  background-color: var(--qt-surface-background) !important;
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
}

:deep(.x6-graph-grid) {
  display: none;
}
</style>
