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
  <div class="right-pane" v-loading="loading">
    <div id="graphContainer" class="graph-container" ref="graphContainer"></div>
    <TeleportContainer />
    <div class="toolbar">
      <template v-for="item in toolbar" :key="item.id">
        <el-tooltip
          class="box-item"
          effect="light"
          :content="item.tip"
          placement="bottom"
          v-if="!(route.query.info && item.tip == '重置')"
        >
          <div class="qt-graph-toolbar-item" @click="toolbarClick(item)">
            <img :src="getAssetsFile(item.icon)" alt="" />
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
import { ref, watch, onMounted, getCurrentInstance } from "vue";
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

const toolbar = ref([
  {
    id: "zoom-out",
    icon: "zoom-out.svg",
    tip: "缩小",
  },
  {
    id: "zoom-in",
    icon: "zoom-in.svg",
    tip: "放大",
  },
  {
    id: "auto-fit",
    icon: "location.svg",
    tip: "重置视角",
  },
  // {
  //   id: "export",
  //   icon: "toolbar (2).png",
  //   tip: "导出",
  // },
  {
    id: "reset",
    icon: "refresh.svg",
    tip: "重置",
  },
]);
const toolbarClick = (item) => {
  switch (item.id) {
    case "zoom-in":
      graph.zoom(0.2);
      break;
    case "zoom-out":
      graph.zoom(-0.2);
      break;
    case "auto-fit":
      graph.zoomToFit({ padding: 24, maxScale: 1 });
      break;
    case "export": {
      exportGraphAsPNG(graph);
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
  graph = new Graph({
    container: proxy.$refs.graphContainer,
    width: "100%",
    height: "100%",
    grid: false,
    autoResize: true,
    panning: true,
    interactive: {
      nodeMovable: false,
      edgeMovable: false,
      arrowheadMovable: false,
    },
    ...baseConfig,
    mousewheel: {
      enabled: true,
      zoomAtMousePosition: true,
      minScale: 0.5,
      maxScale: 3,
    },
    selecting: {
      enabled: true,
      className: "my-selecting",
    },
  });
  usePlugins(graph);
}
onMounted(() => {
  initializeGraph();
  if (props.graphData && Object.keys(props.graphData).length) {
    renderGraph(graph, props.graphData, 320);
    graph.zoomToFit({ padding: 24, maxScale: 1 });
  }
});
watch(
  () => props.graphData,
  (val) => {
    if (graph && val) {
      renderGraph(graph, val, 320);
      graph.zoomToFit({ padding: 24, maxScale: 1 });
    }
  },
  { deep: true }
);
</script>
<style scoped lang="less">
.right-pane {
  width: 100%;
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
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
