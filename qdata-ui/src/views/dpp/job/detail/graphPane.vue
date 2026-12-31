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
  <div class="right-pane" ref="pane" v-loading="loading">
    <div id="graphContainer" class="graph-container" ref="graphContainer"></div>
    <TeleportContainer />
    <div class="toolbar">
      <template v-for="item in toolbar" :key="item.id">
        <el-tooltip
          class="box-item"
          effect="light"
          :content="item.tip"
          :teleported="!isFullscreen"
          placement="bottom"
          v-if="!(route.query.info && item.id === 'reset')"
        >
          <div class="qt-graph-toolbar-item" :aria-label="item.tip" @click="toolbarClick(item)">
            <img v-if="item.icon" :src="getAssetsFile(item.icon)" alt="" />
            <i
              v-else-if="item.id === 'fullscreen'"
              class="iconfont"
              :class="isFullscreen ? 'icon-fullscreen-exit-line' : 'icon-a-quanpingxianxing'"
            />
            <el-icon v-else><component :is="item.component" /></el-icon>
          </div>
        </el-tooltip>
      </template>
    </div>
  </div>
</template>
<script setup>
import { Graph } from "@antv/x6";
import { baseConfig } from "@/utils/graph";
import {
  usePlugins,
  renderGraph,
  exportGraphAsPNG,
} from "@/utils/opBase";
import { computed, ref, watch, onMounted, onUnmounted, getCurrentInstance } from "vue";
import { useI18n } from "vue-i18n";
import { Download } from "@element-plus/icons-vue";
import { useFullscreen, useResizeObserver } from "@vueuse/core";
import { useThemeAsset } from "@/utils/theme";
import { useRoute } from "vue-router";
import JobNode from "../edit/components/JobNode.vue";
import { register, getTeleport } from "@antv/x6-vue-shape";

const TeleportContainer = getTeleport();

register({
  shape: "cu-data-node",
  width: 320,
  height: 122,
  component: JobNode,
});
const props = defineProps({
  instance: Boolean,
  graphData: {
    type: Object,
    default: () => ({}),
  },
  sqlContent: {
    type: String,
    default: "",
  },
});
const { proxy } = getCurrentInstance();
const route = useRoute();
const themeAsset = useThemeAsset();
let loading = ref(false);
let graph = null;

const { t } = useI18n();
const emit = defineEmits(["nodeClick", "refresh"]);
const pane = ref(null);
const graphContainer = ref(null);
const { isFullscreen, toggle, isSupported } = useFullscreen(pane);
const toolbar = computed(() => [
  {
    id: "zoom-out",
    icon: "zoom-out.svg",
    tip: t("dpp.jobDag.zoomOut"),
  },
  {
    id: "zoom-in",
    icon: "zoom-in.svg",
    tip: t("dpp.jobDag.zoomIn"),
  },
  {
    id: "auto-fit",
    icon: "location.svg",
    tip: t("dpp.jobDag.fit"),
  },
  ...(props.instance
    ? [
        {
          id: "fullscreen",
          tip: t(isFullscreen.value ? "dpp.jobDag.exitFullscreen" : "dpp.jobDag.fullscreen"),
        },
        { id: "export", component: Download, tip: t("dpp.jobDag.export") },
        { id: "refresh", icon: "refresh.svg", tip: t("dpp.jobDag.refresh") },
      ]
    : [{ id: "reset", icon: "refresh.svg", tip: t("dpp.jobDag.reset") }]),
].filter((item) => item.id !== "fullscreen" || isSupported.value));
const toolbarClick = (item) => {
  switch (item.id) {
    case "zoom-in":
      graph.zoom(0.2);
      break;
    case "zoom-out":
      graph.zoom(-0.2);
      break;
    case "auto-fit":
      fitGraph();
      break;
    case "fullscreen":
      toggle().catch(() => proxy.$modal.msgWarning(t("dpp.jobDag.fullscreenFailed")));
      break;
    case "refresh":
      draw(props.graphData, true);
      emit("refresh");
      break;
    case "export": {
      // X6 序列化 foreignObject 时会丢失纵向布局及外部图标，补齐节点文字布局。
      exportGraphAsPNG(graph, {
        fileName: t("dpp.jobDag.workflow"),
        stylesheet: `
          .task-node-container * { box-sizing: border-box; }
          .task-node-container .flex-col { display: flex; flex-direction: column !important; }
          .task-node-container .flex-row { display: flex; align-items: center; }
          .task-right-content { min-width: 0; flex: 1; }
          .task-info-card { justify-content: space-around; }
          .instance-type { writing-mode: vertical-rl !important; }
          .node-icon, .node-mini-icon, .status-icon { display: none !important; }
        `,
      });
      break;
    }
    case "reset": {
      proxy.$tab.refreshPage(route);
      break;
    }
  }
};
const getAssetsFile = (url) => {
  if (!url) return "";
  return themeAsset(`common/icons/task-toolbar/${url}`);
};

function initializeGraph() {
  const minScale = props.instance ? 0.2 : baseConfig.scaling.min;
  graph = new Graph({
    container: graphContainer.value,
    width: "100%",
    height: "100%",
    grid: false,
    autoResize: !props.instance,
    panning: true,
    interactive: {
      nodeMovable: false,
      edgeMovable: false,
      arrowheadMovable: false,
    },
    ...baseConfig,
    scaling: { ...baseConfig.scaling, min: minScale },
    mousewheel: {
      enabled: true,
      zoomAtMousePosition: true,
      minScale,
      maxScale: 3,
    },
    selecting: {
      enabled: true,
      className: "my-selecting",
    },
  });
  usePlugins(graph);
  if (props.instance) {
    graph.on("node:click", ({ node }) => emit("nodeClick", node.getData()));
  }
}

function fitGraph() {
  if (!graph) return;
  if (props.instance) {
    // X6 会把尺寸写回画布元素，必须读取外层的可用空间。
    const { clientWidth, clientHeight } = pane.value;
    if (!clientWidth || !clientHeight) return;
    graph.resize(clientWidth, clientHeight);
  }
  graph.zoomToFit({ padding: props.instance ? 20 : 24, maxScale: props.instance ? 0.9 : 1 });
}

// 全屏、窗口缩放和切回流程页签时按可见尺寸适配。
if (props.instance) useResizeObserver(pane, fitGraph);

// 只在编排、节点展示或日志关联发生变化时重绘，避免轮询反复重置视角。
let lastFingerprint = "";
function draw(data, force = false) {
  if (!graph || !data?.locations) return;
  if (props.instance) {
    const nodes = data.taskDefinitionList.map((node) => [
      node.code, node.name, node.typeLabel, node.runStatus, node.releaseState,
      node.executeCount, node.nodeInstanceId, node.subTaskInstanceId,
    ]);
    const fingerprint = JSON.stringify([data.locations, data.taskRelationJson, nodes]);
    if (!force && fingerprint === lastFingerprint) return;
    lastFingerprint = fingerprint;
  }
  renderGraph(graph, data, 320);
  fitGraph();
}

onMounted(() => {
  initializeGraph();
  draw(props.graphData);
});
watch(() => props.graphData, (data) => draw(data), { deep: true });
onUnmounted(() => graph?.dispose());
</script>
<style scoped lang="less">
.right-pane {
  width: 100%;
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}
.right-pane:fullscreen {
  background: var(--el-bg-color);
}
.toolbar {
  position: absolute;
  top: 0px;
  left: 0px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.graph-container {
  flex: 1;
  min-height: calc(100vh - 340px) !important;
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
}
.tabs-container {
  position: relative;
}
.icon-right {
  position: absolute;
  top: 10px;
  right: 30px;
  font-size: 20px;
  color: #666;
  z-index: 10000;
  cursor: pointer;
}
.custom-tabs {
  font-size: var(--qt-font-size-base);
  padding-left: var(--qt-space-5);
}
.medium-dialog :deep(.el-dialog__body) {
  overflow: auto;
}
.form-readonly {
  width: 100%;
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
  padding: 0 var(--qt-space-3);
  background: var(--qt-control-disabled-background);
  border: 1px solid #ebeef5;
  border-radius: var(--qt-radius-medium);
  color: var(--qt-text-regular);
}
.form-readonly.textarea {
  min-height: 80px;
  line-height: 24px;
  padding: var(--qt-space-2) var(--qt-space-3);
}
</style>
