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
  <div class="app-container" ref="app-container" v-loading="loading">
    <div class="head-container">
      <div class="head-title">
        {{
          nodeData.taskConfig.name != null
            ? nodeData.taskConfig.name
            : "作业任务"
        }}
      </div>
      <div class="head-btns">
        <el-button
          type="primary"
          size="small"
          @click="handleExportData"
          v-if="!route.query.info"
        >
          <img
            src="@/assets/modules/dpp/icons/etl/title-act (1).svg"
            alt=""
          />任务保存
        </el-button>

        <el-button
          type="primary"
          plain
          size="small"
          @click="openTaskConfigDialog"
          v-if="!route.query.info"
        >
          <img
            class="currImg"
            :src="themeAsset('common/icons/task-toolbar/settings.svg')"
            alt=""
          />
          <img
            class="act"
            src="@/assets/modules/dpp/icons/etl/title-act (4).svg"
            alt=""
          />任务配置
        </el-button>
        <el-button
          type="primary"
          plain
          size="small"
          @click="openTaskConfigDialog"
          v-else
        >
          <img
            class="currImg"
            :src="themeAsset('common/icons/task-toolbar/settings.svg')"
            alt=""
          />
          <img
            class="act"
            src="@/assets/modules/dpp/icons/etl/title-act (4).svg"
            alt=""
          />任务详情
        </el-button>
        <el-button
          type="primary"
          plain
          v-if="!route.query.info"
          size="small"
          @click="selectTab('checkMessage')"
        >
          <img
            class="currImg"
            :src="themeAsset('common/icons/task-toolbar/check.svg')"
            alt=""
          />
          <img
            class="act"
            src="@/assets/modules/dpp/icons/etl/title-act (2).svg"
            alt=""
          />任务检查
        </el-button>
        <el-button type="primary" plain size="small" @click="router.back()">
          <img
            class="currImg"
            :src="themeAsset('common/icons/task-toolbar/back.svg')"
            alt=""
          />
          <img
            class="act"
            src="@/assets/modules/dpp/icons/etl/title-act (3).svg"
            alt=""
          />返回列表
        </el-button>
      </div>
    </div>
    <div class="flex-container">
      <div v-if="!route.query.info" class="left-pane">
        <QtTree
          preset="simple"
          :default-expanded-keys="treeExpandedKeys"
          show-search
          :data="treeData"
          :tree-props="taskTreeProps"
          node-key="treeId"
          :root-node-value="rootTreeId"
          :left-width="300"
          wrap-height="100%"
          placeholder="请输入类目/任务名称检索"
          @node-mousedown="startDrag"
        >
          <template #icon="{ node, data }">
            <span class="node-icon-wrapper">
              <img
                v-if="!data.type"
                :src="node.expanded ? folderOpenIcon : folderCloseIcon"
                alt=""
              />
              <img
                v-else-if="data.level != 1 && getTaskTypeIcon(data.type)"
                :src="getTaskTypeIcon(data.type)"
                alt=""
              />
            </span>
          </template>
          <template #label="{ data }">
            <el-tooltip :content="data.label" placement="top">
              <span class="treelabel">{{ data.label }}</span>
            </el-tooltip>
          </template>
        </QtTree>
      </div>
      <!-- 右侧部分 -->
      <div class="right-pane">
        <div
          id="graphContainer"
          class="graph-container"
          ref="graphContainer"
        ></div>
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
        <!-- 节点图例 -->
        <div class="legend-container" :class="{ collapsed: !legendExpanded }">
          <div class="legend-header" @click="toggleLegend">
            <span class="legend-title">节点图例</span>
            <span
              class="legend-toggle-btn"
              :class="{ rotate: legendExpanded }"
            ></span>
          </div>
          <div class="legend-content">
            <div
              v-for="(item, key) in legendData"
              :key="key"
              class="legend-item"
            >
              <img :src="item.icon" alt="" class="legend-icon" />
              <span class="legend-text">{{ item.text }}</span>
            </div>
          </div>
        </div>
        <div class="tabs-container" v-bind:style="tabAreaStyle">
          <!-- 图标放置在最右侧 -->
          <el-icon class="icon-right" @click="minimizeAction">
            <Minus />
          </el-icon>
          <el-tabs v-model="activeTab" class="custom-tabs">
            <el-tab-pane
              v-for="(tab, index) in tabs"
              :key="index"
              :name="tab.name"
            >
              <template #label>
                <span>{{ tab.label }}</span>
              </template>
              <div class="tab-content" v-html="tab.content"></div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>
    <taskConfigDialog
      :visible="taskConfigDialogVisible"
      :title="!route.query.info ? '修改任务配置' : '任务详情'"
      @update:visible="taskConfigDialogVisible = $event"
      @save="handletaskConfig"
      @confirm="handletaskConfig"
      :data="nodeData"
      :userList="userList"
      :info="true"
    />
  </div>
</template>
<script setup>
import { Graph, Shape } from "@antv/x6";
import { Dnd } from "@antv/x6-plugin-dnd";
import { Keyboard } from "@antv/x6-plugin-keyboard";
import {
  baseConfig,
  cuPort,
  validateEdgeConnected,
  validateGraphGlobal,
} from "@/utils/graph";

// 为本页面单独维护的连接桩配置
const localCuPort = {
  ...cuPort,
  groups: {
    top: {
      position: "top",
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: "#C4D4E7",
          strokeWidth: 2,
          fill: "#fff",
          style: {
            visibility: "hidden",
          },
        },
      },
    },
    bottom: {
      position: "bottom",
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: "#C4D4E7",
          strokeWidth: 2,
          fill: "#fff",
          style: {
            visibility: "hidden",
          },
        },
      },
    },
  },
};
import { ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import taskConfigDialog from "../add/index.vue";
import useUserStore from "@/store/system/user";
import { deptUserTree } from "@/api/system/system/user.js";

const userStore = useUserStore();
import {
  createProcessDefinition,
  etlTask,
  updateProcessDefinition,
  getDppEtlTaskListTree,
  delDppEtlTask,
  updateReleaseJobTask,
  getNodeUniqueKey,
  createEtlTaskFrontPostposition,
} from "@/api/dpp/task/index.js";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { Selection } from "@antv/x6-plugin-selection";
import {
  usePlugins,
  renderGraph,
  updateNodeImage,
  exportGraphAsPNG,
} from "@/utils/opBase";
import { getDatasourceIcon } from "@/utils/datasource";
import JobNode from "./components/JobNode.vue";
import lineageDataIntegrationIcon from "@/assets/modules/da/icons/asset/lineage/DataIntegrationTask.svg";
import lineageDataDevelopmentIcon from "@/assets/modules/da/icons/asset/lineage/DataDevelopmentTask.svg";
import lineageAllDbSyncIcon from "@/assets/modules/da/icons/asset/lineage/all-db-sync-icon.svg";
import { register, getTeleport } from "@antv/x6-vue-shape";
import { useThemeAsset } from "@/utils/theme";

const TeleportContainer = getTeleport();
const themeAsset = useThemeAsset();
const folderOpenIcon = computed(() =>
  themeAsset("common/icons/tree/folder-open.svg")
);
const folderCloseIcon = computed(() =>
  themeAsset("common/icons/tree/folder-close.svg")
);

register({
  shape: "cu-data-node",
  width: 320,
  height: 122,
  component: JobNode,
});

const getEngineIconFromDraft = (json) => {
  try {
    const type = json && JSON.parse(json).taskType;
    return getDatasourceIcon(type);
  } catch (e) {
    return "";
  }
};
const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("job");
const route = useRoute();
const router = useRouter();
let id = route.query.id || 1;
// 监听 id 变化
watch(
  () => route.query.id,
  (newId) => {
    id = newId || 1;
    if (id) {
      getList();
    }
  }
);
let hasUnsavedChanges = ref(false);
let nodeData = ref({ taskConfig: {} });
// 全局的Graph
let graph = null;
// 全局的dnd
let dnd = null;
// 任务配置
const taskConfigDialogVisible = ref(false);

// 撤销按钮
// 导出的数据
const exportData2 = ref("");
let loading = ref(false);

function getList() {
  loading.value = true;
  etlTask(route.query.id)
    .then((response) => {
      nodeData.value = response.data;
      renderGraph(graph, nodeData.value, 320);
      setTimeout(() => {
        if (graph) {
          const nodeCount = graph.getNodes().length;
          const targetScale = nodeCount > 8 ? 0.6 : 0.8;
          graph.zoomTo(targetScale);
          graph.centerContent();
        }
      }, 100);
      loading.value = false;
      // 部门
    })
    .finally(() => {
      loading.value = false;
    });
}

let userList = ref([]);
const treeData = ref();
const rootTreeId = 0;
const taskTreeProps = { label: "label" };

// 默认展开两级目录：根「任务类目」+ 一级类目
const TREE_DEFAULT_EXPAND_LEVEL = 1;
const treeExpandedKeys = computed(() => {
  const keys = [];
  const walk = (nodes, level) => {
    (nodes || []).forEach((node) => {
      if (level >= TREE_DEFAULT_EXPAND_LEVEL || !node.children?.length) return;
      keys.push(node.treeId);
      walk(node.children, level + 1);
    });
  };
  walk(treeData.value, 0);
  return keys;
});

function getDeptTree() {
  Promise.all([
    getDppEtlTaskListTree({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      processType: "BATCH",
    }).catch((err) => {
      console.error("获取任务树数据失败", err);
      return { data: [] };
    }),
    deptUserTree({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    }).catch((err) => {
      console.error("获取用户数据失败", err);
      return { data: [] };
    }),
  ]).then(([taskTreeRes, userRes]) => {
    // 处理任务树数据
    treeData.value = [
      {
        label: "任务类目",
        value: "",
        id: 0,
        treeId: rootTreeId,
        children: taskTreeRes.data || [],
      },
    ];
    // 处理用户数据
    userList.value = userRes.data;
  });
}

if (route.query.id) {
  getList();
}

// 运行实例保存
const handletaskConfig = (form) => {
  hasUnsavedChanges.value = true;
  nodeData.value.taskConfig = { ...form };
};

const transNodeData = (graph) => {
  let allNodes = graph.getNodes();
  let allEdges = graph.getEdges();

  const locations = [];
  const tasksMap = {};
  const taskDefinitionList = [];
  const tailNodes = {};

  // 记录所有有入边的节点
  allEdges.forEach((edge) => {
    const targetId = edge.getTargetCellId();
    tailNodes[targetId] = true;
  });

  // 1. 处理节点数据
  allNodes.forEach((node) => {
    if (node.shape == "cu-data-node") {
      const data = node.getData() || {};
      const code = data.code;

      // 构建 locations
      locations.push({
        taskCode: code,
        x: node.getPosition().x,
        y: node.getPosition().y,
      });

      // 构建映射用于边处理
      tasksMap[node.id] = data;

      // 构建 taskDefinitionList，保留所有原始字段
      taskDefinitionList.push({
        ...data,
        code: code,
      });
    }
  });

  const taskRelationJson = [];

  // 2. 处理头节点（没有入边的节点，preTaskCode 为 0）
  allNodes.forEach((node) => {
    if (node.shape == "cu-data-node" && !tailNodes[node.id]) {
      const task = tasksMap[node.id];
      taskRelationJson.push({
        name: "",
        preTaskCode: 0,
        preTaskVersion: 0,
        postTaskCode: task?.code || 0,
        postTaskVersion: task?.version || 0,
        conditionType: "NONE",
        conditionParams: {},
      });
    }
  });

  // 3. 处理边数据（建立节点间的依赖关系）
  allEdges.forEach((edge) => {
    const sourceId = edge.getSourceCellId();
    const targetId = edge.getTargetCellId();
    const prevTask = tasksMap[sourceId];
    const task = tasksMap[targetId];

    if (prevTask && task) {
      taskRelationJson.push({
        name: "",
        preTaskCode: prevTask.code || 0,
        preTaskVersion: prevTask.version || 0,
        postTaskCode: task.code || 0,
        postTaskVersion: task.version || 0,
        conditionType: "NONE",
        conditionParams: {},
      });
    }
  });

  return {
    locations,
    taskRelationJson,
    taskDefinitionList,
  };
};
let deletedNodeIds = ref([]);

// 大保存
const handleExportData = async (isRouteLeave = false) => {
  if (typeof isRouteLeave !== "boolean") isRouteLeave = false;
  loading.value = true;

  try {
    if (!hasTaskConfig(nodeData.value)) {
      taskConfigDialogVisible.value = true;
      return false;
    }

    // 检查所有节点是否有code，没有则补全
    const nodes = graph.getNodes();
    for (const node of nodes) {
      if (node.shape == "cu-data-node") {
        const data = node.getData();
        if (!data.code) {
          const res = await getNodeUniqueKey({
            projectCode: userStore.projectCode,
            projectId: userStore.projectId,
          });
          if (res.code == 200) {
            node.setData({ ...data, code: res.data });
          }
        }
      }
    }

    const { isValid } = validateGraph();
    if (!isValid) {
      return false;
    }
    // 转换节点数据
    exportData2.value = await transNodeData(graph);
    if (!userStore.projectCode) {
      proxy.$modal.msgWarning("项目信息缺失，请刷新页面或重新选择项目");
      return false;
    }

    exportData2.value = {
      ...exportData2.value,
      locations: exportData2.value.locations,
      taskRelationJson: JSON.stringify(exportData2.value.taskRelationJson),
      taskDefinitionList: JSON.stringify(exportData2.value.taskDefinitionList),
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
      ...nodeData.value?.taskConfig,
      type: 4,
    };
    let res;
    if (nodeData.value?.dsId > 0) {
      res = nodeData.value?.id
        ? await updateProcessDefinition({
            ...exportData2.value,
            id: nodeData.value.id,
          })
        : await createProcessDefinition(exportData2.value);
    } else {
      res = await createEtlTaskFrontPostposition({
        ...exportData2.value,
        id: nodeData.value.id,
        code: nodeData.value?.code,
      });
    }

    // 成功后处理
    if (res.code == "200") {
      setRefreshNeeded();
      handleDelete(deletedNodeIds.value);
      handleSuccess(isRouteLeave);
      return true;
    } else {
      proxy.$modal.msgWarning("操作失败，请检查必填项");
      return false;
    }
  } catch (error) {
    handleError(error);
    return false;
  } finally {
    loading.value = false;
  }
};

const hasTaskConfig = (nodeData) => {
  return nodeData?.taskConfig && Object.keys(nodeData.taskConfig).length > 0;
};

const handleSuccess = (isRouteLeave = false) => {
  taskConfigDialogVisible.value = false;
  hasUnsavedChanges.value = false;
  const message = nodeData.value.id ? "修改成功" : "新增成功";
  proxy.$modal.msgSuccess(message);
  if (!isRouteLeave) {
    router.back();
  }
};

const handleError = (error) => {
  console.error("操作失败:", error);
  if (!error.message) {
    proxy.$modal.msgWarning("操作失败，请检查必填项");
  }
};

const openTaskConfigDialog = () => {
  taskConfigDialogVisible.value = true;
};

// useHtmlNode();
const startDrag = (e, data) => {
  if (route.query?.info)
    return proxy.$modal.msgWarning("不可编辑，详情页面只能查看");
  if (data.disabled) return proxy.$modal.msgWarning("正在开发中，敬请期待");
  // 获取图形中的所有节点
  if (!data.type) return;
  let iconPath = "";
  if ((data.type == "3" || data.type == "54") && data?.status == "-2") {
    iconPath = data.icon;
  } else if (data.type == "3") {
    iconPath = getDatasourceIcon(data.datasourceType);
  } else if (data.type == "1") {
    iconPath = getEngineIconFromDraft(data.draftJson);
  }
  const node = graph.createNode({
    shape: "cu-data-node",
    width: 320,
    height: 122,
    label: data?.label,
    data: {
      id: "",
      code: "", // 组件的 code
      taskType: "SUB_PROCESS",
      name: data?.label, // 名字
      version: "", // 版本号
      type: data?.type,
      componentType: "71",
      releaseState: data.status || "",
      status: data.status || "",
      description: data.description || "",
      priority: "MEDIUM", // 任务优先级默认为中等的
      isDragged: true, // Mark this node as newly dragged

      taskParams: {
        type: data?.type,
        subTaskId: data.id || "", //子任务的id
        processDefinitionCode: data.extCode ? data.extCode : data.code,
        taskType: data.taskType,
        typaCode: data.typaCode,
        releaseState: data.status || "",
        status: data.status || "",
        icon: iconPath, // 动态获取路径
        falg: true,
        description: data.description || "",
      },
    },
    ports: {
      ...localCuPort, // 使用本地单独维护的连接桩配置
      items: [
        { group: "top", id: "port-top" },
        { group: "bottom", id: "port-bottom" },
      ],
    },
    options: {
      maxConnections: Infinity, // 最大连接数
    },
  });

  dnd.start(node, e); // 启动拖拽操作
};

// 删除创建的实例
async function handleDelete(id) {
  if (id && id.length > 0) {
    await delDppEtlTask(id);
  }
}

let divMenuContainer = null;
/**
 * 组件右键删除
 * @param {*}
 */
const createMenuDom = ({ x, y, node, edge, type }) => {
  if (route?.query?.info) return;
  // 清理现有的菜单容器
  const containerEl = document.getElementById("graphContainer");
  if (divMenuContainer && divMenuContainer.parentNode) {
    divMenuContainer.parentNode.removeChild(divMenuContainer);
  }
  // 创建新的菜单容器
  divMenuContainer = document.createElement("div");
  divMenuContainer.setAttribute("class", "div-menu-container");
  divMenuContainer.style.left = `${x + 30}px`;
  divMenuContainer.style.top = `${y}px`;

  // 创建菜单项（删除按钮）
  const divDeleteItem = document.createElement("div");
  divDeleteItem.setAttribute("class", "div-menu-item");
  divDeleteItem.innerText = type == 0 ? "删除组件" : "删除连接线";
  divDeleteItem.addEventListener("click", () => {
    hasUnsavedChanges.value = true;
    if (type == 0) {
      const nd = node.getData ? node.getData() : node.data || {};
      if (nd.type == "3" && nd.releaseState == -2) {
        deletedNodeIds.value.push(nd?.taskParams?.subTaskId);
      }
      if (nd?.taskParams?.type == "3" && nd?.releaseState == "-3") {
        return proxy.$modal.msgWarning("删除失败，上线任务不能操作请先下线");
      }
      graph.removeNode(node);
    } else {
      graph.removeEdge(edge); // 删除连接线
    }
    hideMenu();
  });

  // 创建分割线
  const elDivider = document.createElement("hr");
  elDivider.setAttribute("class", "el-divider");
  elDivider.style.margin = "0px 0"; // 为分隔线添加上下间距

  // 创建“上下线”按钮
  const divToggleStatusItem = document.createElement("div");
  divToggleStatusItem.setAttribute("class", "div-menu-item");

  if (type == 0) {
    // 判断当前状态：上线还是下线
    const nd2 = node.getData ? node.getData() : node.data || {};
    const isOffline = nd2?.releaseState == "-2" || nd2?.releaseState == "0";
    // 设置新的状态为 1 或 0
    let newStatus = isOffline ? "1" : "0";
    divToggleStatusItem.innerText = isOffline ? "上线" : "下线";
    divToggleStatusItem.addEventListener("click", () => {
      loading.value = true;
      updateReleaseJobTask({
        id: nd2?.taskParams?.subTaskId,
        releaseState: newStatus, // 传递 0 或 1
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then((response) => {
          let Status;
          if (nd2.releaseState == -2) {
            Status = -3;
          } else if (nd2.releaseState == 0) {
            Status = 1;
          } else if (nd2.releaseState == 1) {
            Status = 0;
          } else if (nd2.releaseState == -3) {
            Status = -2;
          }
          node.setData({ ...nd2, releaseState: Status });
          // 调用 updateNodeImage 方法来更新节点的图像
          updateNodeImage(node, Status);
        })
        .finally(() => {
          loading.value = false;
        });

      hideMenu();
    });
  }

  // 添加菜单项到容器
  divMenuContainer.appendChild(divDeleteItem);
  if (type == 0) {
    divMenuContainer.appendChild(elDivider); // 添加分隔线
    divMenuContainer.appendChild(divToggleStatusItem); // 仅对组件提供上下线功能
  }

  if (containerEl) {
    containerEl.appendChild(divMenuContainer);
  }

  // 点击其他地方隐藏菜单
  const hideMenu = () => {
    if (divMenuContainer) {
      divMenuContainer.style.display = "none";
      document.body.removeEventListener("click", hideMenu);
    }
  };
  document.body.addEventListener("click", hideMenu, { once: true });

  // 移除菜单监听器
  divDeleteItem.addEventListener("click", () =>
    document.body.removeEventListener("click", hideMenu)
  );
  if (type == 0) {
    divToggleStatusItem.addEventListener("click", () =>
      document.body.removeEventListener("click", hideMenu)
    );
  }
};

const minimizeAction = () => {
  tabAreaStyle.value.bottom = "-9999px";
};
let selectedEdge = ref(); // 外部变量，用于记录当前选中的边
let selectedEdgePrevColor = ref("#C4D4E7");
// 定义方法来清空当前选中边的颜色
function clearSelectedEdge() {
  if (selectedEdge.value) {
    selectedEdge.value.prop(
      "attrs/line/stroke",
      selectedEdgePrevColor.value || "#C4D4E7"
    ); // 恢复之前颜色
    selectedEdge.value.prop(
      "attrs/line/targetMarker/fill",
      selectedEdgePrevColor.value || "#C4D4E7"
    );
    selectedEdge.value.prop(
      "attrs/line/targetMarker/stroke",
      selectedEdgePrevColor.value || "#C4D4E7"
    );
    selectedEdge.value.prop("attrs/line/strokeWidth", 1);
    selectedEdge.value = null; // 清空选中的边
  }
}

// 初始化图表
function initializeGraph() {
  graph = new Graph({
    container: proxy.$refs.graphContainer,
    width: "100%",
    height: "60%",
    grid: false, //网格
    background: { color: "#ff0000" },
    autoResize: true, //画布自适应
    panning: true, //画布拖动
    interacting: !route.query.info,
    ...baseConfig,
    connecting: {
      ...(baseConfig.connecting || {}),
      allowBlank: false,
      allowMulti: false,
      allowLoop: false,
      allowNode: false,
      allowEdge: false,
      allowPort: true,
      validateConnection({
        edge,
        sourceCell,
        targetCell,
        sourceMagnet,
        targetMagnet,
      }) {
        if (!sourceCell || !targetCell) return true;

        // 我们在 validateConnection 里全部放行 (return true)，
        // 让它能够吸附并触发 edge:connected 事件，
        // 这样就可以在 edge:connected 里统一拦截并使用 proxy.$modal.msgWarning 弹出提示。
        return true;
      },
      createEdge() {
        return new Shape.Edge({
          router: {
            name: "normal",
          },
          connector: {
            name: "normal",
          },
          attrs: {
            line: {
              stroke: "#C4D4E7",
              strokeWidth: 1,
              targetMarker: {
                name: "classic",
                size: 6,
                fill: "#C4D4E7",
                stroke: "#C4D4E7",
              },
            },
          },
        });
      },
    },
    //画布缩放
    mousewheel: {
      enabled: true,
      zoomAtMousePosition: true,
      minScale: 0.5,
      maxScale: 3,
    },
    selecting: {
      enabled: true,
      className: "my-selecting", // 自定义选中样式类名
    },
  });

  dnd = new Dnd({
    target: graph,
    scaled: false,
  });
  graph.use(
    new Selection({
      enabled: true,
      multiple: true,
      rubberband: true,
      movable: !route.query.info,
      showNodeSelectionBox: true,
      pointerEvents: "none",
    })
  );
  // 插件
  if (!route.query.info) {
    graph.use(new Keyboard());
    graph.bindKey(["delete", "backspace"], () => {
      let deletedSomething = false;

      // 1. 删除选中的节点/边（来自Selection插件）
      const cells = graph.getSelectedCells();
      if (cells.length > 0) {
        cells.forEach((cell) => {
          if (cell.isNode()) {
            const nd = cell.getData ? cell.getData() : cell.data || {};
            if (nd?.taskParams?.type == "3" && nd?.releaseState == "-3") {
              proxy.$modal.msgWarning("删除失败，上线任务不能操作请先下线");
              return;
            }
            if (nd.type == "3" && nd.releaseState == -2) {
              deletedNodeIds.value.push(nd?.taskParams?.subTaskId);
            }
            graph.removeNode(cell);
            deletedSomething = true;
          } else if (cell.isEdge()) {
            graph.removeEdge(cell);
            deletedSomething = true;
          }
        });
      }

      // 2. 删除点击选中的边
      if (selectedEdge.value) {
        graph.removeEdge(selectedEdge.value);
        selectedEdge.value = null;
        deletedSomething = true;
      }

      if (deletedSomething) {
        hasUnsavedChanges.value = true;
      }
      return false;
    });
  }
  usePlugins(graph);
}

// 绑定事件
function bindGraphEvents() {
  // 监听边的点击事件
  graph.on("edge:click", handleEdgeClick);

  graph.on("blank:click", clearSelectedEdge);

  graph.on("node:added", handleNodeAdded);

  graph.on("node:mouseenter", ({ node }) => {
    const ports = node.getPorts() || [];
    ports.forEach((port) => {
      node.setPortProp(port.id, "attrs/circle/style/visibility", "visible");
      // 设置悬停时连接桩颜色
      node.setPortProp(port.id, "attrs/circle/stroke", "#C4D4E7");
    });
  });
  // 节点鼠标离开事件
  graph.on("node:mouseleave", ({ node }) => {
    const ports = node.getPorts() || [];
    ports.forEach((port) => {
      node.setPortProp(port.id, "attrs/circle/style/visibility", "hidden");
      node.setPortProp(port.id, "attrs/circle/stroke", "#C4D4E7");
    });
  });

  // 监听连线创建时的事件（即正在连接桩上拖拽线时）
  graph.on("edge:connected", ({ isNew, edge }) => {
    if (isNew) {
      hasUnsavedChanges.value = true;

      // 调用封装好的校验逻辑
      if (!validateEdgeConnected(edge, graph, proxy.$modal.msgWarning)) {
        graph.removeEdge(edge.id);
        return;
      }

      edge.attr({
        line: {
          stroke: "#C4D4E7",
          strokeWidth: 1,
          targetMarker: {
            name: "classic",
            size: 6,
            fill: "#C4D4E7",
            stroke: "#C4D4E7",
          },
        },
      });
    }
  });

  graph.on("node:contextmenu", handleNodeContextMenu);

  graph.on("edge:contextmenu", handleEdgeContextMenu);
}

// 处理边的点击事件
function handleEdgeClick({ cell }) {
  const currentColor = cell.prop("attrs/line/stroke");
  clearSelectedEdge();
  selectedEdgePrevColor.value = currentColor;
  cell.prop("attrs/line/stroke", "#2666FB"); // 选中高亮
  cell.prop("attrs/line/targetMarker/fill", "#2666FB");
  cell.prop("attrs/line/targetMarker/stroke", "#2666FB");
  cell.prop("attrs/line/strokeWidth", 1); // 保持连线粗细为 1
  selectedEdge.value = cell;
}

// 处理节点添加事件
function handleNodeAdded() {
  if (!loading.value) {
    hasUnsavedChanges.value = true;
  }
}

// 切换端口的显示状态
function togglePortsVisibility(visible) {
  // 不再使用这种方式，已改为在鼠标移入移出事件中直接使用 X6 API 控制
}

// 处理节点右键菜单事件
function handleNodeContextMenu({ e, node }) {
  const pos = graph.clientToGraph(e.clientX, e.clientY);
  createMenuDom({ x: pos.x, y: pos.y, node, type: 0 });
}

// 处理边右键菜单事件
function handleEdgeContextMenu({ e, edge }) {
  e.preventDefault();
  const pos = graph.clientToGraph(e.clientX, e.clientY);
  createMenuDom({ x: pos.x, y: pos.y, edge, type: 1 });
}

// 初始化函数
onMounted(() => {
  initializeGraph();
  bindGraphEvents();
  getDeptTree();
});
// 离开页面时提示
onBeforeRouteLeave((to, from, next) => {
  // 检查是否有未保存的更改
  if (hasUnsavedChanges.value) {
    ElMessageBox.confirm("您已经编辑部分任务内容，是否保存后再离开？", "提示", {
      confirmButtonText: "保存",
      cancelButtonText: "放弃",
      type: "warning",
    })
      .then(async () => {
        // 用户点击保存，等待保存完成后再跳转
        try {
          const saved = await handleExportData(true);
          if (!saved) {
            next(false);
            return;
          }
          hasUnsavedChanges.value = false;
          next();
        } catch {
          // 保存失败，阻止跳转并提示用户
          proxy.$modal.msgWarning("保存失败，请检查后重试");
          next(false);
        }
      })
      .catch(() => {
        // 用户点击放弃，直接跳转
        hasUnsavedChanges.value = false;
        next();
      });
  } else {
    next();
  }
});

// 节点图例: 作业画布中的任务类型
const legendExpanded = ref(true);
const legendData = {
  INTEGRATION_TASK: {
    text: "数据集成",
    icon: lineageDataIntegrationIcon,
  },
  DEVELOPMENT_TASK: {
    text: "数据开发",
    icon: lineageDataDevelopmentIcon,
  },
  ALL_DB_SYNC_TASK: {
    text: "整库同步",
    icon: lineageAllDbSyncIcon,
  },
};

// 树节点图标: 按后端 DPP_ETL_TASK.TYPE 映射到图例图标
// 1/2-数据集成(离线/实时) 3-数据开发 5-整库同步
const TASK_TYPE_ICON_MAP = {
  1: lineageDataIntegrationIcon,
  2: lineageDataIntegrationIcon,
  3: lineageDataDevelopmentIcon,
  5: lineageAllDbSyncIcon,
};
const getTaskTypeIcon = (type) => TASK_TYPE_ICON_MAP[String(type)] || "";
const toggleLegend = () => {
  legendExpanded.value = !legendExpanded.value;
};

// 工具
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
  // {
  //   id: "full-screen",
  //   icon: "toolbar (7).png",
  //   isFull: false,
  //   tip: "全屏",
  // },
  // {
  //   id: "undo",
  //   icon: "toolbar (6).png",
  //   tip: "撤销",
  // },
  // {
  //   id: "redo",
  //   icon: "toolbar (5).png",
  //   tip: "重做",
  // },
  {
    id: "auto-fit",
    icon: "location.svg",
    tip: "重置视角",
  },
  {
    id: "export",
    icon: "upload.svg",
    tip: "导出",
  },

  // {
  //   id: "reset",
  //   icon: "toolbar (3).png",
  //   tip: "重置",
  // },
]);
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
    case "auto-fit": {
      const nodeCount = graph.getNodes().length;
      const targetScale = nodeCount > 8 ? 0.6 : 0.8;
      graph.zoomTo(targetScale);
      graph.centerContent();
      break;
    }
    case "export": {
      // graph.exportPNG("流程图", {
      //   width: 1920,
      //   height: 1080,
      //   padding: 20,
      //   quality: 0.9,
      // });
      exportGraphAsPNG(graph);
      break;
    }
    case "reset": {
      break;
    }
  }
};
const getAssetsFile = (url) => {
  if (!url) return "";
  return themeAsset(`common/icons/task-toolbar/${url}`);
};
// 用于控制当前选中的标签
const activeTab = ref("checkMessage");
const tabs = ref([
  { name: "checkMessage", label: "检查消息", content: "检查消息内容" },
  // { name: "log", label: "日志", content: "日志内容" },
]);
// 用于设置标签区域的样式
const tabAreaStyle = ref({
  position: "absolute",
  height: "300px",
  width: "100%",
  transition: "bottom 0.3s",
  bottom: "-9999px",
  /* left: 0px; */
  "background-color": "rgb(255, 255, 255)",
  "margin-left": "15px",
});
// 切换到任务检查标签
const selectTab = (tabName) => {
  activeTab.value = tabName;

  if (activeTab.value == "checkMessage") {
    isValidClick();
  }
  tabAreaStyle.value.bottom = "0px";
};
const validateGraph = (flag) => {
  const nodes = graph.getNodes();
  const edges = graph.getEdges();

  // 调用封装好的全局检查逻辑
  let { isValid, errorMessages } = validateGraphGlobal(nodes, edges);

  // 额外校验每个节点的必填项 (这个业务逻辑特定于当前页面)
  nodes.forEach((node) => {
    const data = node.getData ? node.getData() : node.data || {};
    if (!data.priority) {
      isValid = false;
      errorMessages.push(`节点 "${data.name}" 信息未填写完整`);
    }
  });

  // 如果校验未通过且 flag 为 false，则显示错误信息
  if (errorMessages.length > 0 && !flag) {
    const msg = "检查未通过:<br>" + errorMessages.join("<br>");
    tabs.value[0].content = msg;
    activeTab.value = "checkMessage";
    tabAreaStyle.value.bottom = "0px";
    ElMessage.warning("校验未通过，请查看下方检查消息");
  }

  return { isValid: errorMessages.length == 0, errorMessages };
};

const isValidClick = (tab) => {
  const { isValid, errorMessages } = validateGraph(true);
  let message = "";
  if (!isValid && errorMessages.length != 0) {
    message += "检查未通过:<br>" + errorMessages.join("<br>");
  } else {
    message += "检查通过";
  }
  if (
    !nodeData.value?.taskConfig ||
    Object.keys(nodeData.value.taskConfig).length == 0
  ) {
    message += "<br>任务配置未填写";
  }

  tabs.value[0].content = message;
};
</script>
<style scoped lang="scss">
.left-pane {
  width: 300px;
  background-color: var(--qt-surface-background);
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  margin-right: 15px;
  height: auto;
}

.node-icon-wrapper {
  width: 18px;
  height: 18px;
  flex: none;
  margin-right: 6px;

  img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
}

.treelabel {
  min-width: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: "PingFang SC", sans-serif;
  font-size: var(--qt-font-size-base);
  line-height: 18px;
  color: var(--qt-text-primary);
}
</style>

<style scoped lang="less">
.app-container {
  height: calc(87vh - 7px);
  overflow: hidden;

  .tabs-container {
    position: relative;
  }

  .icon-right {
    position: absolute;
    top: 10px;
    right: 30px;
    cursor: pointer;
    font-size: 20px;
    color: #666;
    z-index: 1000000;
  }

  .head-container {
    height: 50px !important;
    background: var(--qt-surface-background);
    box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
    padding: 0px 15px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .head-title {
      font-family: PingFang SC;
      font-size: 16px;
      color: #000000;
      display: flex;
      align-items: center;

      &::before {
        content: "";
        display: inline-block;
        background: var(--qt-title-marker-color);
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        border-radius: var(--qt-title-marker-radius);
        margin-right: var(--qt-title-marker-gap);
      }
    }

    .head-btns {
      img {
        margin-right: 6px;
      }

      .currImg {
        display: inline-block;
      }

      .act {
        display: none;
      }

      .el-button {
        height: 28px;

        &:hover {
          .act {
            display: inline-block;
          }

          .currImg {
            display: none;
          }
        }
      }
    }
  }
}

.flex-container {
  display: flex;
  height: calc(87vh - 60px);
  overflow: hidden;
}

.right-pane {
  height: 100%;
  min-height: 0;
  width: 20vw;
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;

  .toolbar {
    position: absolute;
    top: 16px;
    right: unset;
    bottom: unset;
    left: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    // opacity: 0.65;
    z-index: 100;

    .search {
      :deep(.el-input__wrapper) {
        background: transparent;

        .el-input__inner {
          color: var(--qt-text-inverse);
        }
      }
    }
  }

  .graph-container {
    flex: 1;
    min-height: 70vh;
    box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
  }

  .legend-container {
    position: absolute;
    bottom: 25px;
    left: 20px;
    z-index: 100;
    width: 147px;
    height: 130px;
    background: var(--qt-surface-background);
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.16);
    border-radius: var(--qt-radius-medium);
    overflow: hidden;
    transition: height var(--qt-motion-duration) ease;

    &.collapsed {
      height: 30px;
    }

    .legend-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      width: 147px;
      height: 30px;
      padding: 0 var(--qt-space-3);
      box-sizing: border-box;
      background: var(--qt-surface-background);
      cursor: pointer;

      .legend-title {
        font-size: var(--qt-font-size-base);
        font-weight: var(--qt-font-weight-medium);
        color: var(--qt-text-primary);
      }

      .legend-toggle-btn {
        width: 8px;
        height: 5px;
        background: var(--qt-text-secondary);
        clip-path: polygon(0 0, 100% 0, 50% 100%);
        transition: transform var(--qt-motion-duration) ease;

        &.rotate {
          transform: rotate(180deg);
        }
      }
    }

    .legend-content {
      padding: 2px 0 8px;

      .legend-item {
        display: flex;
        align-items: center;
        padding: 6px var(--qt-space-3);

        &:hover {
          background: rgba(var(--qt-primary-rgb), 0.08);
        }

        .legend-icon {
          width: 17px;
          height: 18px;
          margin-right: var(--qt-space-2);
        }

        .legend-text {
          font-size: 13px;
          color: var(--qt-text-regular);
        }
      }
    }
  }

  .tabs-container {
    position: relative;

    .icon-right {
      position: absolute;
      top: 10px;
      right: 30px;
      font-size: 20px;
      color: #666;
      z-index: 10000;
      cursor: pointer;
    }
  }
}

.highlight {
  stroke: red;
  stroke-width: 2px;
}

.custom-tabs {
  font-size: var(--qt-font-size-base);
  padding-left: var(--qt-space-5);
}

.graph-container {
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
  min-height: 70vh !important;
}

:deep(.x6-widget-selection-box) {
  fill: rgba(0, 123, 255, 0.3);
  /* 设置选中框的填充颜色 */
  stroke: #007bff;
  /* 设置选中框的边框颜色 */
  opacity: 1;
  /* 设置选中框的透明度 */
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
