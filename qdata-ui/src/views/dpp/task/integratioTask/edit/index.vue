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
  <div class="app-container" ref="app-container">
    <div class="head-container">
      <div class="head-title">
        <img
          v-if="nodeData?.draftJson"
          :src="getDatasourceIcon(nodeData.draftJson)"
          alt=""
          style="width: 100px; height: 24px"
        />
        <div class="head-title-text">
          {{ nodeData.name !== null ? nodeData.name : "集成任务" }}
        </div>
      </div>

      <div class="head-btns">
        <el-button
          type="primary"
          plain
          size="small"
          :disabled="loading"
          @click="handleExportData(true)"
        >
          <img
            class="currImg"
            :src="themeAsset('common/icons/task-toolbar/save-draft.svg')"
            alt=""
          />
          <img
            class="act"
            src="@/assets/modules/dpp/icons/etl/title-act (5).svg"
            alt=""
          />暂存
        </el-button>
        <el-button
          type="primary"
          size="small"
          :disabled="loading"
          @click="handleExportData()"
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
          :disabled="loading"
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
          :disabled="loading"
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
          :disabled="loading"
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
        <el-button
          type="primary"
          plain
          size="small"
          :disabled="loading"
          @click="router.back()"
        >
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
        <!-- <el-button type="primary" size="small" @click="selectTab('log')">执行一下</el-button> -->
      </div>
    </div>
    <div class="flex-container">
      <!-- tree on left -->
      <div class="left-pane" v-if="!route.query.info">
        <div class="left-tree">
          <el-tree
            class="dept-tree"
            :data="treeData"
            :empty-text="''"
            :props="{
              label: 'label',
              children: 'children',
              disabled: 'disabled',
            }"
            ref="deptTreeRef"
            default-expand-all
          >
            <template #default="{ node, data }">
              <el-tooltip
                v-if="data.disabled || !data.componentType"
                effect="light"
                content="功能开发中"
                placement="right"
              >
                <div
                  class="custom-tree-node"
                  @mousedown="startDrag($event, node, data)"
                >
                  <img
                    v-if="data.icon"
                    :src="getThemeComponentIcon(data.icon)"
                    alt="icon"
                    class="icon-img"
                  />
                  <span class="treelable"> {{ data.label }}</span>
                </div>
              </el-tooltip>
              <div
                v-else
                class="custom-tree-node"
                :class="{ 'is-component-disabled': data.disabled }"
                @mousedown="startDrag($event, node, data)"
              >
                <img
                  v-if="data.icon"
                  :src="getThemeComponentIcon(data.icon)"
                  alt="icon"
                  class="icon-img"
                />
                <span class="treelable"> {{ data.label }}</span>
              </div>
            </template>
          </el-tree>
        </div>
      </div>
      <!-- Main content on the right -->
      <div class="right-pane" v-loading="loading">
        <div
          id="graphContainer"
          class="graph-container"
          ref="graphContainerRef"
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
        <div class="tabs-container" :style="tabAreaStyle">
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
    <component
      :is="currentFormComponent"
      :visible="drawer"
      :key="currentNode?.id || Date.now()"
      :title="title"
      @update="closeDialog"
      @confirm="handleFormSubmit"
      :taskExecuteType="taskExecuteType"
      :taskType="getTaskType(nodeData.draftJson)"
      :currentNode="currentNode"
      :info="route.query.info"
      :graph="graph"
      :sourceFlag="taskType"
      :taskData="nodeData"
    />
    <add
      :visible="taskConfigDialogVisible"
      :title="!route.query.info ? '修改任务配置' : '任务详情'"
      @update:visible="taskConfigDialogVisible = $event"
      @save="handletaskConfig"
      :data="nodeData"
      :userList="userList"
      :deptOptions="deptOptions"
      :info="true"
      :mode="pageMode"
    />
    <FieldPreviewDialog ref="fieldPreviewDialog" />
  </div>
</template>
<script setup>
import { Graph } from "@antv/x6";
import { Dnd } from "@antv/x6-plugin-dnd";
import { ref, shallowRef, computed, watch, defineAsyncComponent } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getTeleport } from "@antv/x6-vue-shape";
import FieldPreviewDialog from "@/views/dpp/task/integratioTask/components/fieldPreview.vue";
import add from "../add//add.vue";
import useUserStore from "@/store/system/user";
import { deptUserTree } from "@/api/system/system/user.js";
import { Export } from "@antv/x6-plugin-export";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
const userStore = useUserStore();
import {
  createEtlTaskFrontPostposition,
  etlTask,
  updateProcessDefinitions,
} from "@/api/dpp/task/index.js";
import {
  getTreeData,
  validateConnection,
} from "@/views/dpp/task/integratioTask/data.js";
import { Selection } from "@antv/x6-plugin-selection";
import { Keyboard } from "@antv/x6-plugin-keyboard";
import { baseConfig, toolbar } from "@/utils/dpp/graph";
import {
  useVueNode,
  showPorts,
  usePlugins,
  transNodeData,
  renderGraph,
  validateGraph,
  getAllChildNodes,
  getDirectChildNodes,
  createDataNode,
  getParentNodes,
  getEffectiveOutputFields,
  fetchNodeUniqueKey,
  getDefaultTaskParams,
  createMenuDom,
  areFieldNamesEqual,
  shouldAbortByName,
  exportGraphAsPNG,
  renameRuleToRuleConfig,
} from "@/utils/dpp/opBase";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { showTaskVerifyError } from "@/api/dpp/componentVerify/componentVerify.js";
import { encrypt, isDecrypted } from "@/utils/aesEncrypt";
import { useThemeAsset } from "@/utils/theme";

const themeAsset = useThemeAsset();
const componentIconModules = import.meta.glob(
  [
    "/src/assets/modules/dpp/icons/input/*.svg",
    "/src/assets/modules/dpp/icons/output/*.svg",
    "/src/assets/modules/dpp/icons/script/*.svg",
    "/src/assets/modules/dpp/icons/transform/*.svg",
  ],
  { eager: true, import: "default" }
);
const componentThemePaths = new Map(
  Object.entries(componentIconModules).map(([sourcePath, assetUrl]) => [
    assetUrl,
    sourcePath.replace(
      "/src/assets/modules/dpp/icons/",
      "common/icons/task-node/"
    ),
  ])
);
const getThemeComponentIcon = (assetUrl) => {
  const themePath = componentThemePaths.get(assetUrl);
  return themePath ? themeAsset(themePath) : assetUrl;
};

// 节点类型常量
const NODE_TYPE = {
  INPUT: 1, // 输入节点
  OUTPUT: 2, // 输出节点
};

// 组件类型常量
const COMPONENT_TYPE = {
  INPUT: 1, // 输入组件
  TRANSFORM: 31, // 转换组件
};

const encryptIfNeeded = (value) =>
  typeof value === "string" && value.trim() && !isDecrypted(value)
    ? encrypt(value)
    : value;

// 加密输入组件 SQL、时间增量 SQL 表达式和所有节点已有的 where，不修改画布中的明文配置
const encryptTaskSqlParams = (taskDefinitionList = []) =>
  taskDefinitionList.map((taskDefinition) => {
    const taskParams = taskDefinition?.taskParams;
    const isInput = Number(taskParams?.type) === NODE_TYPE.INPUT;
    const querySql = isInput
      ? encryptIfNeeded(taskParams?.querySql)
      : taskParams?.querySql;
    const where = encryptIfNeeded(taskParams?.where);
    const incrementColumns = taskParams?.dateIncrementConfig?.column;
    const encryptedIncrementColumns =
      isInput && Array.isArray(incrementColumns)
        ? incrementColumns.map((column) =>
            String(column?.type) === "3"
              ? { ...column, data: encryptIfNeeded(column?.data) }
              : column
          )
        : incrementColumns;
    const incrementSqlChanged = encryptedIncrementColumns?.some(
      (column, index) => column !== incrementColumns[index]
    );
    if (
      querySql === taskParams?.querySql &&
      where === taskParams?.where &&
      !incrementSqlChanged
    ) {
      return taskDefinition;
    }
    return {
      ...taskDefinition,
      taskParams: {
        ...taskParams,
        querySql,
        where,
        dateIncrementConfig: incrementSqlChanged
          ? {
              ...taskParams.dateIncrementConfig,
              column: encryptedIncrementColumns,
            }
          : taskParams.dateIncrementConfig,
      },
    };
  });

// 任务类型常量
const TASK_TYPE = {
  SPARK: "SPARK",
  FLINK: "FLINK",
};

// 任务执行类型常量
const TASK_EXECUTE_TYPE = {
  BATCH: "BATCH",
  STREAM: "STREAM",
};
// icon
const getDatasourceIcon = (json) => {
  let type = json && JSON.parse(json).taskType;
  taskType.value = type;
  switch (type) {
    case "FLINK":
      return new URL("@/assets/common/icons/FL.svg", import.meta.url).href;
    case "SPARK":
      return new URL("@/assets/common/icons/SP.svg", import.meta.url).href;
    case "DATAX":
      return new URL(
        "@/assets/common/icons/icon-datax-text.svg",
        import.meta.url
      ).href;
    default:
      return null;
  }
};
// 获取指定节点的所有父节点输出字段
const getParentOutputFields = (node, graphInstance) => {
  const parentNodes = getParentNodes(node, graphInstance);
  let combinedFields = [];
  parentNodes.forEach((parentNode) => {
    combinedFields = combinedFields.concat(
      getEffectiveOutputFields(parentNode, node)
    );
  });
  return combinedFields;
};

// 更新节点的输入字段（用于节点连接、删除等场景）
const updateNodeInputFields = (node, graphInstance, inputFields) => {
  if (!node.data?.taskParams) return;

  if (node.data.taskParams.type === NODE_TYPE.OUTPUT) {
    // 输出组件只更新输入字段，不重置其他配置
    node.data.taskParams.inputFields = inputFields;
    node.data.taskParams.tableFields = [];
  } else if (node.data.componentType === "JAVA_SCRIPT") {
    const taskParams = node.data.taskParams;
    const outputFields =
      taskParams.hasSetOutputFields === true
        ? taskParams.outputFields || []
        : inputFields.map((field) => ({ ...field }));
    node.data.taskParams = {
      ...taskParams,
      inputFields,
      outputFields,
      tableFields: outputFields.map((field) => ({ ...field })),
    };
  } else {
    // 非输出组件需要清空配置并重置为默认参数
    const defaultParams = getDefaultTaskParams(node.data);
    node.data.taskParams = {
      ...node.data.taskParams,
      ...defaultParams,
      inputFields,
    };
  }
  node.setData({ ...node.data });
};

// 更新节点及其所有下游节点的输入字段
const updateNodeAndDescendantsInputFields = (node, graphInstance) => {
  // 更新当前节点的输入字段
  const inputFields = getParentOutputFields(node, graphInstance);
  updateNodeInputFields(node, graphInstance, inputFields);

  // 更新所有子节点
  const childNodes = getAllChildNodes(node, graphInstance);
  childNodes.forEach((childNode) => {
    if (!childNode.data?.taskParams) return;

    const childInputFields = getParentOutputFields(childNode, graphInstance);

    if (childNode.data.taskParams.type === NODE_TYPE.OUTPUT) {
      childNode.data.taskParams.inputFields = childInputFields;
    } else {
      const defaultParams = getDefaultTaskParams(childNode.data);
      childNode.data.taskParams = {
        ...childNode.data.taskParams,
        ...defaultParams,
        inputFields: childInputFields,
      };
    }
    childNode.setData({ ...childNode.data });
  });
};

const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("integratioTask");
const route = useRoute();
const router = useRouter();
const id = ref(route.query.id || 1);
// "edit"：编辑，"input"：只看输入字段，"output"：只看输出字段
// tooltip 显示内容
const taskType = ref("");

// 任务类型标签组数据
const taskTypeItem = computed(() => {
  if (!nodeData.value?.draftJson) return [];
  try {
    const type = JSON.parse(nodeData.value.draftJson).taskType;
    if (!type) return [];
    return [
      {
        name: type,
        type: type,
      },
    ];
  } catch {
    return [];
  }
});

const pageMode = computed(() => {
  if (route.path.includes("/stream/")) {
    return "stream";
  }
  return "batch";
});

const pageListPath = computed(() => {
  if (route.path.includes("/stream/")) {
    return "/dpp/integratioTask/stream";
  }
  return "/dpp/integratioTask/batch";
});

// 获取执行引擎
const getTaskType = (json) => {
  if (!json) {
    return TASK_TYPE.SPARK;
  }
  const type = json && JSON.parse(json).taskType;
  return type;
};

// 获取执行类型 STREAM：流处理  BATCH：批处理
const getTaskExecuteType = (json) => {
  if (!json) {
    return TASK_EXECUTE_TYPE.BATCH;
  }
  const type = json && JSON.parse(json).taskExecuteType;
  return type;
};

// Monitor id changes
watch(
  () => route.query.id,
  (newId) => {
    id.value = newId || 1;
    if (id.value) {
      getList();
    }
  }
);
// 跳转判断
const hasUnsavedChanges = ref(false);
const nodeData = ref({ taskConfig: {}, name: null });
// 全局的Graph
const graph = ref(null);
// 全局的dnd
const dnd = ref(null);
// drawer
const drawer = ref(false);
// Task configuration
const taskConfigDialogVisible = ref(false);
// Store information about the current component
const currentNode = shallowRef({});
// Information about the parent component of the current component
const sourceNode = shallowRef({});
const formModules = import.meta.glob(
  "/src/views/dpp/task/integratioTask/components/**/*.vue"
);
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
//Left component data
const treeData = ref([]);
// Undo button
const undoDisabled = ref(null);
// Exported data
const exportData2 = ref("");
const loading = ref(false);
const taskExecuteType = ref("BATCH");

function syncJavaScriptDefaultFields(graphInstance) {
  const javaScriptNodes = graphInstance
    .getNodes()
    .filter((node) => node?.data?.componentType === "JAVA_SCRIPT");

  javaScriptNodes.forEach((node) => {
    const taskParams = node.data?.taskParams || {};
    const effectiveOutputFields = getEffectiveOutputFields(node);
    if (
      (!Array.isArray(taskParams.outputFields) ||
        taskParams.outputFields.length === 0) &&
      effectiveOutputFields.length > 0
    ) {
      taskParams.outputFields = effectiveOutputFields.map((field) => ({
        ...field,
      }));
      taskParams.tableFields = effectiveOutputFields.map((field) => ({
        ...field,
      }));
      taskParams.hasSetOutputFields = false;
      node.setData({ ...node.data, taskParams });
    }

    getDirectChildNodes(node, graphInstance).forEach((childNode) => {
      if (!childNode.data?.taskParams) return;
      childNode.data.taskParams.inputFields = getParentOutputFields(
        childNode,
        graphInstance
      );
      childNode.setData({ ...childNode.data });
    });
  });
}

function getList() {
  loading.value = true;
  etlTask(route.query.id).then((response) => {
    nodeData.value = response.data;
    nodeData.value.taskConfig = {
      ...nodeData.value.taskConfig,
      draftJson: nodeData.value.draftJson,
    };
    nextTick(() => {
      renderGraph(graph.value, response.data);
      syncJavaScriptDefaultFields(graph.value);
      treeData.value = [...getTreeData(getTaskType(nodeData.value.draftJson))];
      taskExecuteType.value = getTaskExecuteType(nodeData.value.draftJson);
      taskType.value = getTaskType(nodeData.value.draftJson);
      loading.value = false;
    });
  });
}
watch(
  () => userStore.projectCode,
  () => {
    getDeptTree();
  }
);
const userList = ref([]);
const deptOptions = ref([]);
function getDeptTree() {
  listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  }).then((response) => {
    deptOptions.value = [];
    const children = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "任务类目",
        value: "",
        id: 0,
        children: children,
      },
    ];
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}
if (route.query.id) {
  getList();
}
// Save without code
const closeDialog = () => {
  drawer.value = false;
};
// Pop-up window to save
const handleFormSubmit = async (nodeData = {}) => {
  if (!currentNode?.value?.id) return;
  const node = graph.value.getCellById(currentNode.value.id);
  if (!node) return;

  const oldData = node.getProp("data") || {};
  const parents = getParentNodes(currentNode.value, graph.value);
  const childNodes = getAllChildNodes(node, graph.value) || [];

  // Determine whether the node name is repeated
  if (shouldAbortByName(graph.value, nodeData)) {
    drawer.value = true;
    proxy.$message.warning(`节点名称“${nodeData.name}”已存在，请修改后再保存`);
    return;
  }

  const oldName = oldData.name || "";
  const newName = nodeData.name || "";
  const nameChanged = oldName !== newName;

  const taskParams = nodeData.taskParams || {};
  const type = taskParams.type;
  const tableFields = taskParams.tableFields || [];

  let inputFields = [];
  let outputFields = [];

  if (type === NODE_TYPE.INPUT) {
    inputFields = tableFields.map((field) => ({
      ...field,
      source: nodeData.name || "",
    }));
    outputFields = inputFields;
  } else if (type === NODE_TYPE.OUTPUT) {
    // 输出节点：有输入和独立输出
    // type 2: with input and independent output
    if (parents.length > 0) {
      inputFields = [];
      parents.forEach((parentNode) => {
        inputFields = inputFields.concat(
          getEffectiveOutputFields(parentNode, node)
        );
      });

      outputFields = (taskParams.outputFields || []).map((field) => ({
        ...field,
        source: nodeData.name || "",
      }));
    }
  } else {
    // 其他类型，通用处理
    // 类型3的节点的输入字段是所有父节点的输出字段
    outputFields = taskParams.outputFields || [];
    if (parents.length > 0) {
      inputFields = [];
      parents.forEach((parentNode) => {
        inputFields = inputFields.concat(
          getEffectiveOutputFields(parentNode, node)
        );
      });
    }
  }
  if (nameChanged) {
    const replaceSourceName = (fields) =>
      fields.map((f) => {
        let newSource = f.source;
        if (newSource === oldName) {
          newSource = newName;
        } else if (newSource === `${oldName}(True组件字段)`) {
          newSource = `${newName}(True组件字段)`;
        } else if (newSource === `${oldName}(False组件字段)`) {
          newSource = `${newName}(False组件字段)`;
        }
        return {
          ...f,
          source: newSource,
        };
      });

    inputFields = replaceSourceName(inputFields);
    outputFields = replaceSourceName(outputFields);
  }
  const oldOutputs = oldData.taskParams?.outputFields || [];
  const outputsChanged = !areFieldNamesEqual(outputFields, oldOutputs);
  // Merge and update current node data
  const newData = {
    ...oldData,
    ...nodeData,
    taskParams: {
      ...oldData.taskParams,
      ...taskParams,
      inputFields,
      outputFields,
    },
  };

  const needConfirm =
    outputsChanged && oldOutputs.length > 0 && childNodes.length > 0;
  if (needConfirm && type === NODE_TYPE.INPUT) {
    try {
      await ElMessageBox.confirm(
        "修改字段将会同时清空所有子节点的字段配置，是否确认继续？",
        { type: "warning", distinguishCancelAndClose: true }
      );
    } catch {
      return (drawer.value = true);
    }
  }

  node.setProp("data", newData);

  // 如果当前节点是条件分发组件，更新其下游节点的输入字段
  if (newData?.componentType === "CONDITION_DISTRIBUTE") {
    updateConditionDistributeChildren(node, newData);
  }

  if (outputsChanged) {
    // Only when the output field actually changes will the child nodes be cleared.
    childNodes.forEach((n) => {
      const childData = n?.getProp?.("data") || {};
      if (!childData?.taskParams || typeof n.setProp !== "function") return;

      // 获取当前子节点的所有父节点
      const childParents = getParentNodes(n, graph.value);
      let newInputFields = [];

      // 收集所有父节点的输出字段
      childParents.forEach((parentNode) => {
        newInputFields = newInputFields.concat(
          getEffectiveOutputFields(parentNode, n)
        );
      });

      updateNodeInputFields(n, graph.value, newInputFields);
    });
  } else if (nameChanged) {
    // Only the name changes, the source of inputFields is updated, but the child node tableFields is not cleared.
    childNodes.forEach((n) => {
      if (!n?.getProp || !n.getProp) return;
      const childData = n.getProp("data") || {};
      if (!childData?.taskParams) return;

      // 获取当前子节点的所有父节点
      const childParents = getParentNodes(n, graph.value);
      let newInputFields = [];

      // 收集所有父节点的输出字段
      childParents.forEach((parentNode) => {
        newInputFields = newInputFields.concat(
          getEffectiveOutputFields(parentNode, n)
        );
      });

      const updatedTaskParams = {
        ...childData.taskParams,
        inputFields: newInputFields.map((f) => {
          let newSource = f.source;
          if (newSource === oldName) {
            newSource = newName;
          } else if (newSource === `${oldName}(True组件字段)`) {
            newSource = `${newName}(True组件字段)`;
          } else if (newSource === `${oldName}(False组件字段)`) {
            newSource = `${newName}(False组件字段)`;
          }
          return {
            ...f,
            source: newSource,
          };
        }),
      };

      n.setProp("data", {
        ...childData,
        taskParams: updatedTaskParams,
      });
    });
  }

  drawer.value = false;
};

// Run instance save
const handletaskConfig = (form) => {
  delete form.draftJson;
  nodeData.value.taskConfig = {
    ...form,
    draftJson: JSON.stringify(form),
  };
};
// Great save
const handleExportData = async (localSave) => {
  loading.value = true;
  try {
    // Check
    if (!localSave) {
      const { isValid } = validateGraph(graph.value, false, taskType.value);
      if (!isValid) {
        return false;
      }
    }
    // Check if there is a task configuration
    if (!hasTaskConfig(nodeData.value)) {
      taskConfigDialogVisible.value = true;
      return false;
    }
    // Convert node data
    exportData2.value = await transNodeData(graph.value);
    exportData2.value.taskDefinitionList = encryptTaskSqlParams(
      exportData2.value.taskDefinitionList
    );
    // Integrate task-related configuration into exportData2
    exportData2.value = {
      ...exportData2.value,
      taskRelationJson: JSON.stringify(exportData2.value.taskRelationJson),
      taskDefinitionList: JSON.stringify(exportData2.value.taskDefinitionList),
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
      ...nodeData.value?.taskConfig,
    };
    // Determine whether to update or create
    const res =
      localSave || nodeData.value?.dsId > 0
        ? await updateProcessDefinitions(
            {
              ...exportData2.value,
              id: nodeData.value.id,
            },
            { localSave }
          )
        : await createEtlTaskFrontPostposition({
            ...exportData2.value,
            id: nodeData.value.id,
          });
    // Processing after success
    if (res.code == "200") {
      setRefreshNeeded();
      handleSuccess();
      return true;
    } else {
      proxy.$modal.msgWarning("操作失败，请联系管理员");
      return false;
    }
  } catch (error) {
    if (Number(error?.code) === 10001) {
      await showTaskVerifyError(error.data);
    }
    return false;
  } finally {
    loading.value = false;
  }
};
// Determine whether there is a task configuration
const hasTaskConfig = (nodeData) => {
  return nodeData?.taskConfig && Object.keys(nodeData.taskConfig).length > 0;
};
// Page jump
const handleSuccess = () => {
  taskConfigDialogVisible.value = false;
  hasUnsavedChanges.value = false;
  const message = "操作成功";
  router.back();
  proxy.$modal.msgSuccess(message);
};

// Task configuration pop-up window
const openTaskConfigDialog = () => {
  taskConfigDialogVisible.value = true;
};
// 从树拖节点进来
const startDrag = (e, treeNode, data) => {
  if (treeNode.level === 2) {
    if (!data.componentType || data.disabled) return;
    const node = createDataNode(graph.value, data);
    if (shouldAbortByName(graph.value, node.data, "add")) {
      // 名称已修改，使用新名称创建节点
      const modifiedNode = createDataNode(graph.value, data);
      modifiedNode.data.name = node.data.name; // 使用修改后的名称
      dnd.value.start(modifiedNode, e);
    } else {
      dnd.value.start(node, e);
    }
  }
};
const fieldPreviewDialog = ref();
const openDialog = (node, data, title) => {
  fieldPreviewDialog.value.show(node, data, title);
};

const selectedEdge = ref(null);
// Define a method to clear the color of the currently selected edge
function clearSelectedEdge() {
  if (selectedEdge.value) {
    selectedEdge.value.prop("attrs/line/stroke", "#D3D8EA");
    selectedEdge.value = null;
  }
}
function bindShortcuts(graph) {
  graph.use(new Keyboard());
  graph.bindKey(["delete", "backspace"], () => {
    const cells = graph.getSelectedCells();
    if (cells.length > 0) {
      handleDeleteCells(graph, cells);
    }
    return false;
  });
}
// 初始化图表
function initializeGraph() {
  const graphInstance = new Graph({
    container: graphContainerRef.value,
    width: "100%",
    height: "60%",
    interactive: true,
    ...baseConfig,
    //Canvas zoom
    mousewheel: {
      enabled: true,
      zoomAtMousePosition: true,
      minScale: 0.5,
      maxScale: 3,
    },
    selecting: {
      enabled: true,
      className: "my-selecting", // Customize selected style class name
    },
  });

  const dndInstance = new Dnd({
    target: graphInstance,
    scaled: false,
  });
  graphInstance.use(
    new Selection({
      enabled: true,
      multiple: true,
      rubberband: true,
      movable: true,
      showNodeSelectionBox: true,
      pointerEvents: "none",
    })
  );
  graphInstance.use(new Export());

  useVueNode(graphInstance);
  // 插件
  bindShortcuts(graphInstance);
  usePlugins(graphInstance);
  undoDisabled.value = graphInstance.canUndo();

  graph.value = graphInstance;
  dnd.value = dndInstance;
}

// vue节点 传参
const TeleportContainer = getTeleport();

// Binding events
function bindGraphEvents() {
  // Listen for side click events
  graph.value.on("edge:click", handleEdgeClick);

  graph.value.on("blank:click", clearSelectedEdge);

  graph.value.on("node:added", handleNodeAdded);

  graph.value.on("node:mouseenter", () => togglePortsVisibility(true));

  // Node mouse leave event
  graph.value.on("node:mouseleave", () => togglePortsVisibility(false));
  if (!route.query.info) {
    graph.value.on("node:contextmenu", handleNodeContextMenu);
  }
  // Connect edge events
  graph.value.on("edge:connected", handleEdgeConnected);

  graph.value.on("edge:contextmenu", handleEdgeContextMenu);

  graph.value.on("node:dblclick", handleNodeDblClick);
}
// Handling edge click events
function handleEdgeClick({ cell }) {
  const currentColor = cell.prop("attrs/line/stroke");
  clearSelectedEdge();

  const newColor = currentColor === "#D3D8EA" ? "#2666FB" : "#D3D8EA";
  cell.prop("attrs/line/stroke", newColor);

  selectedEdge.value = cell;
}

// / Handle node addition event
async function handleNodeAdded({ node }) {
  if (!node.data.code) {
    node.data.code = await fetchNodeUniqueKey();
  }
  node.data.code = String(node.data.code);
  if (!loading.value) {
    hasUnsavedChanges.value = true;
    currentNode.value = {};
    sourceNode.value = {};

    // 获取任务类型
    const currentTaskType = getTaskType(nodeData.value.draftJson);
    const nodeType = node.data.taskParams?.type;

    // 如果是FLINK任务，则限制输入和输出节点数量
    if (currentTaskType === TASK_TYPE.FLINK) {
      // 检查是否已存在相同类型的节点（输入节点类型为1，输出节点类型为2）
      if (nodeType === NODE_TYPE.INPUT || nodeType === NODE_TYPE.OUTPUT) {
        const existingNodes = graph.value
          .getNodes()
          .filter(
            (n) => n.id !== node.id && n.data.taskParams?.type === nodeType
          );
        if (existingNodes.length > 0) {
          // 如果已存在相同类型的节点，则删除当前节点并提示
          graph.value.removeNode(node.id);
          if (nodeType === NODE_TYPE.INPUT) {
            proxy.$modal.msgWarning("FLINK任务只能有一个输入组件");
          } else if (nodeType === NODE_TYPE.OUTPUT) {
            proxy.$modal.msgWarning("FLINK任务只能有一个输出组件");
          }
          return;
        }
      }
    }

    handleNonInputNode(node);
  }
}
// Handle non-input nodes
function handleNonInputNode(node) {
  const edges = graph.value.getEdges();
  edges.forEach((edge) => {
    if (edge.getTargetNode() == node) {
      sourceNode.value = edge.getSourceNode(); // Get data from superior components
    }
  });
}

// 缓存图形容器引用
const graphContainerRef = ref(null);

// Switch the display status of a port
function togglePortsVisibility(visible) {
  const container =
    graphContainerRef.value || document.getElementById("graphContainer");
  if (!container) return;
  const ports = container.querySelectorAll(".x6-port-body");
  showPorts(ports, visible);
}

/**
 * Unify the logic of deleting nodes or connecting lines
 */
function handleDeleteCells(graph, cells, menuController) {
  if (!cells || cells.length === 0) {
    ElMessageBox.warning("操作失败，没有选中要删除的节点或连线");
    return;
  }
  const target = cells[0];
  const isEdge = target.isEdge?.();
  const isNode = target.isNode?.();

  let message = "删除该连线将同时清空其所有子节点的字段配置，是否确认继续？";
  let sourceNode = null;
  if (isNode) {
    sourceNode = target;

    const childNodes = getAllChildNodes(sourceNode, graph);
    const hasChildNodes = childNodes.length > 0;

    message = hasChildNodes
      ? "删除该节点将同时清空其所有子节点的字段配置，是否确认继续？"
      : "是否确认删除该节点？";
  }

  if (isEdge) {
    sourceNode = target.getSourceCell?.();
  }

  ElMessageBox.confirm(message, "确认删除", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      // 删除前收集受影响的下游节点，避免节点移除后无法再获取连接关系
      const deletedCellIds = new Set(cells.map((cell) => cell.id));
      const affectedTargetNodes = new Set();

      cells.forEach((cell) => {
        if (cell.isEdge?.()) {
          const targetNode = cell.getTargetCell();
          if (targetNode && !deletedCellIds.has(targetNode.id)) {
            affectedTargetNodes.add(targetNode);
          }
        } else if (cell.isNode?.()) {
          graph.getOutgoingEdges(cell)?.forEach((edge) => {
            const targetNode = edge.getTargetCell();
            if (targetNode?.isNode?.() && !deletedCellIds.has(targetNode.id)) {
              affectedTargetNodes.add(targetNode);
            }
          });
        }
      });

      // Perform delete operation
      cells.forEach((cell) => {
        if (cell.isNode?.()) {
          graph.removeNode(cell);
        } else if (cell.isEdge?.()) {
          graph.removeEdge(cell);
        }
      });

      // 只刷新仍存在且真正受本次删除影响的下游节点
      affectedTargetNodes.forEach((targetNode) => {
        if (graph.getCellById(targetNode.id)) {
          updateNodeAndDescendantsInputFields(targetNode, graph);
        }
      });

      menuController?.hide?.();
    })
    .catch(() => {
      menuController?.hide?.();
    });
}

// Handling node right-click menu events
function handleNodeContextMenu({ e, node, edge }) {
  e.preventDefault();

  const pos = graph.value.clientToGraph(e.clientX, e.clientY);
  const container = graphContainerRef.value;

  let menuController = null;

  const menuItems = [
    {
      label: "删除节点",
      action: () => {
        handleDeleteCells(graph.value, [node], menuController);
      },
    },
    {
      label: "编辑节点",
      action: () => {
        handleNodeDblClick({ node }, "edit");
        menuController?.hide();
      },
    },
  ];

  if (node.data.taskParams.type !== NODE_TYPE.INPUT) {
    menuItems.push({
      label: "显示输入字段",
      action: () => {
        const input = node.data.taskParams.inputFields;
        if (!Array.isArray(input) || input.length === 0) {
          ElMessage.warning("无法找到输入字段");
        } else {
          openDialog(input, node, "输入字段");
        }
        menuController?.hide();
      },
    });
  }

  menuItems.push({
    label: "显示输出字段",
    action: () => {
      const output = getEffectiveOutputFields(node);
      if (!Array.isArray(output) || output.length === 0) {
        ElMessage.warning("无法找到输出字段");
      } else {
        openDialog(output, node, "输出字段");
      }
      menuController?.hide();
    },
  });

  menuController = createMenuDom({
    x: pos.x,
    y: pos.y,
    menuItems,
    container,
  });
}

// Handle connection edge events
function handleEdgeConnected({ edge }) {
  if (!loading.value) {
    hasUnsavedChanges.value = true;
    const source = edge.getSourceCell();
    const target = edge.getTargetCell();

    // 调用配置化的连接校验函数，传入 graph 和 edge 参数以支持连接数校验
    const validationResult = validateConnection(
      source,
      target,
      graph.value,
      edge
    );
    if (!validationResult.valid) {
      graph.value.removeEdge(edge); // remove edge
      proxy.$modal.msgWarning(validationResult.message);
      return;
    }

    updateTargetNodeData(source, target, edge);
  }
}
// Update the data of the target node
function updateTargetNodeData(source, target, edge) {
  // 更新目标节点及其下游节点的输入字段
  updateNodeAndDescendantsInputFields(target, graph.value);

  // 检查源节点是否是条件分发组件
  if (source.data?.componentType === "CONDITION_DISTRIBUTE") {
    handleConditionDistributeConnection(source, target);
  }

  // 对于非输出组件的子节点，额外清空 tableFields
  const childNodes = getAllChildNodes(target, graph.value);
  childNodes.forEach((childNode) => {
    if (
      childNode.data?.taskParams &&
      childNode.data.taskParams.type !== NODE_TYPE.OUTPUT
    ) {
      childNode.data.taskParams.tableFields = [];
      childNode.data = { ...childNode.data };
    }
  });

  const needBindCleanRule =
    source.data.componentType === COMPONENT_TYPE.INPUT &&
    source.data.taskParams?.clmt !== NODE_TYPE.OUTPUT &&
    target.data.componentType === COMPONENT_TYPE.TRANSFORM &&
    edge;

  if (needBindCleanRule) {
    ElMessageBox.confirm(
      "是否要给转换组件添加输入组件绑定的清洗规则？",
      "提示",
      {
        confirmButtonText: "是",
        cancelButtonText: "否",
        type: "warning",
      }
    )
      .then(() => {
        // Call method to generate rule configuration
        const result = renameRuleToRuleConfig(
          target.data.taskParams.inputFields
        );
        proxy.$message.success(`添加清洗规则 ${result?.length || 0} 条`);
        // Assign a value to the target node
        if (target.data?.taskParams) {
          target.data.taskParams.tableFields = result;
          target.data = { ...target.data };
        }
      })
      .catch(() => {});
  }
}

// 处理条件分发组件的连接
function handleConditionDistributeConnection(sourceNode, targetNode) {
  const sourceData = sourceNode.data;
  const sourceTaskParams = sourceData?.taskParams || {};

  // 获取源节点的所有直接子节点
  const directChildNodes = getDirectChildNodes(sourceNode, graph.value);

  // 更新 trueTaskTaskCode 和 falseTaskTaskCode
  if (!sourceTaskParams.trueTaskTaskCode) {
    // 如果 trueTaskTaskCode 还没有值，优先分配给第一个连接的节点
    sourceTaskParams.trueTaskTaskCode = targetNode.data?.code || "";
  } else if (
    !sourceTaskParams.falseTaskTaskCode &&
    directChildNodes.length <= 2
  ) {
    // 如果 trueTaskTaskCode 已有值，且 falseTaskTaskCode 还没有值，分配给第二个节点
    sourceTaskParams.falseTaskTaskCode = targetNode.data?.code || "";
  }

  // 更新源节点数据
  sourceNode.setProp("data", { ...sourceData });

  // 由于分配了新的 True/False 节点，重新更新目标节点及其下游节点的输入字段
  updateNodeAndDescendantsInputFields(targetNode, graph.value);
}

// 更新条件分发组件的下游节点
function updateConditionDistributeChildren(conditionNode, conditionNodeData) {
  // 获取所有直接子节点
  const directChildNodes = getDirectChildNodes(conditionNode, graph.value);

  directChildNodes.forEach((childNode) => {
    // 获取当前子节点的所有父节点
    const childParents = getParentNodes(childNode, graph.value);
    let newInputFields = [];

    // 收集所有父节点的输出字段
    childParents.forEach((parentNode) => {
      newInputFields = newInputFields.concat(
        getEffectiveOutputFields(parentNode, childNode)
      );
    });

    updateNodeInputFields(childNode, graph.value, newInputFields);
  });
}

// Handling side right-click menu events
function handleEdgeContextMenu(event) {
  const edge = event.edge;
  const { x, y } = event;
  let menuController = null;
  const menuItems = [
    {
      label: "删除连接线",
      action: () => {
        handleDeleteCells(graph.value, [edge], menuController);
      },
    },
  ];
  const container = graphContainerRef.value;

  createMenuDom({
    x,
    y,
    menuItems,
    container,
  });
}
function handleNodeDblClick({ node }) {
  graph.value.cleanSelection();
  clearSelectedEdge();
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
    case "zoom-in":
      graph.value.zoom(0.2);
      break;
    case "zoom-out":
      graph.value.zoom(-0.2);
      break;
    case "redo":
      if (graph.value.canRedo()) {
        graph.value.redo();
      }
      break;
    case "undo":
      if (graph.value.canUndo()) {
        graph.value.undo();
      }
      break;
    case "auto-fit":
      graph.value.centerContent();
      graph.value.zoomTo(1);
      break;
    case "export": {
      exportGraphAsPNG(graph.value);
      break;
    }
    case "reset": {
      handleCancel();
      break;
    }
  }
};
// initialization function
onMounted(async () => {
  if (userStore.projectId) {
    getDeptTree();
  }

  await initializeGraph();
  bindGraphEvents();

  if (route.query.id) {
    getList();
  }
});
// Prompt when leaving the page
onBeforeRouteLeave((to, from, next) => {
  // Check for unsaved changes
  if (hasUnsavedChanges.value) {
    ElMessageBox.confirm("您已经编辑部分任务内容，是否保存后再离开？", "提示", {
      confirmButtonText: "保存",
      cancelButtonText: "放弃",
      type: "warning",
    })
      .then(async () => {
        // 用户点击保存，等待保存完成后再跳转
        try {
          const saved = await handleExportData();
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
// Used to control the currently selected tag
const activeTab = ref("checkMessage");
const tabs = ref([
  { name: "checkMessage", label: "检查消息", content: "检查消息内容" },
  // { name: "log", label: "日志", content: "日志内容" },
]);
// Used to style the label area
const tabAreaStyle = ref({
  position: "absolute",
  height: "300px",
  width: "100%",
  transition: "bottom 0.3s",
  bottom: "-9999px",
  "background-color": "rgb(255, 255, 255)",
  "margin-left": "15px",
});
// task check
const minimizeAction = () => {
  tabAreaStyle.value.bottom = "-9999px";
}; // Switch to task inspection tab
const selectTab = (tabName) => {
  activeTab.value = tabName;
  if (activeTab.value == "checkMessage") {
    isValidClick();
  }
  tabAreaStyle.value.bottom = "0px";
};
const isValidClick = () => {
  const { isValid, errorMessages } = validateGraph(
    graph.value,
    true,
    taskType.value
  );
  let message = "";
  if (!isValid && errorMessages.length !== 0) {
    message += "检查未通过:<br>" + errorMessages.join("<br>");
  } else {
    message += "检查通过";
  }
  if (
    !nodeData.value?.taskConfig ||
    Object.keys(nodeData.value.taskConfig).length === 0
  ) {
    message += "<br>任务配置未填写";
  }

  tabs.value[0].content = message;
};
const getAssetsFile = (url) => {
  if (!url) return "";
  return themeAsset(`common/icons/task-toolbar/${url}`);
};
</script>

<style scoped lang="less">
:deep(.tip-icon) {
  color: #888;
  font-size: var(--qt-font-size-base);
  margin-left: 5px;
}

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
    height: 50px;
    background: var(--qt-surface-background);
    box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
    padding: 0px 15px;
    padding-left: 13px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .head-title {
      display: flex;
      align-items: center;
      .head-title-text {
        font-family: PingFang SC;
        color: #000000;
        font-size: 16px;
        padding-left: 10px;
        font-weight: var(--qt-font-weight-bold);
        line-height: 24px;
      }
      .taskType {
        display: inline-block;
        margin-left: 6px;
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

.left-pane {
  width: 274px;
  background-color: var(--qt-surface-background);
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  margin-right: 15px;

  .left-tree {
    padding: 15px;
    flex: 1;
    overflow-y: auto;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .icon-img {
    width: 15px;
    height: 15px;
  }
}

.right-pane {
  //min-height: 764px;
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

.el-aside {
  padding: 2px 0;
  margin-bottom: 0;
  background-color: var(--qt-page-background);
}

.custom-tree-node {
  display: flex;
  align-items: center;
  width: 200px;
  user-select: none;

  &.is-component-disabled {
    color: var(--el-text-color-disabled);
    cursor: not-allowed;
    opacity: 0.55;

    .icon-img {
      filter: grayscale(1);
    }
  }
}

.treelable {
  margin-left: 5px;
}

.highlight {
  stroke: red;
  stroke-width: 2px;
}

.custom-tabs {
  font-size: var(--qt-font-size-base);
  padding-left: var(--qt-space-5);
}

:deep(.dept-tree) {
  .el-tree-node__expand-icon {
    width: 14px;
    height: 24px !important;
    line-height: 24px !important;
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
}

.graph-container {
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
  min-height: 70vh !important;
}

:deep(.x6-widget-selection-box) {
  fill: rgba(0, 123, 255, 0.3);
  stroke: #007bff;
  opacity: 1;
  pointer-events: none !important;
}

:deep(.x6-graph.x6-graph-pannable) {
  cursor: default;
}
</style>
