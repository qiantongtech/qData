/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

/**
 * 存放一些节点操作的公共方法
 */
import { DataUri, Shape } from "@antv/x6";
import { History } from "@antv/x6-plugin-history";
import { Export } from "@antv/x6-plugin-export";
import { Selection } from "@antv/x6-plugin-selection";
import "@/styles/common/global.scss";
import { cuPort } from "@/utils/dpp/graph";
import useUserStore from "@/store/system/user";
const userStore = useUserStore();
import { getNodeUniqueKey } from "@/api/dpp/task/etlTask";
import { ElMessage } from "element-plus";
import { DagreLayout } from '@antv/layout';
import { register } from '@antv/x6-vue-shape';
import NodeView from "@/views/dpp/components/nodeView";
import { getComponentIcon, getComponentDefaultParams, getComponentValidator, getComponentConnectionRule } from "@/views/dpp/task/integratioTask/data.js";
/**
 * 插件使用
 */
export const usePlugins = (graph) => {
  graph
    .use(
      new History({
        enabled: true,
      })
    )
    .use(
      new Selection({
        enabled: true,
        rubberband: true,
        showNodeSelectionBox: true,
      })
    )
    .use(new Export());
};
/**
 * 画布缩放比例
 * @param {*} graph
 * @returns
 */
export const getCanvasScale = (graph) => {
  const scaleValue = graph.zoom();
  let result = parseFloat(scaleValue * 100).toFixed(0);
  return result;
};

// 自定义vue节点
export const useVueNode = () => {
  register({
    shape: "vue-node",
    component: NodeView,
    width: 36,
    height: 36,
    props: {
    },
  })
}
/**
 * 显示节点上的连接桩
 * @param {*} ports
 * @param {*} show
 */
export const showPorts = (ports, show) => {
  for (let i = 0, len = ports.length; i < len; i = i + 1) {
    ports[i].style.visibility = show ? "visible" : "hidden";
  }
};
export const renderGraphs = async (graph, savedData, styletype = 1) => {
  if (!graph) {
    console.warn("renderGraph: graph 不存在");
    return;
  }

  if (!savedData) {
    console.warn("renderGraph: savedData 不存在");
    graph.clearCells();
    return;
  }

  // 不清空 graph，避免重复渲染
  // graph.clearCells();

  const taskList = Array.isArray(savedData.taskDefinitionList) ? savedData.taskDefinitionList : [];
  const relations = Array.isArray(savedData.taskRelationJson) ? savedData.taskRelationJson : [];

  // 准备节点和边
  const layoutNodes = taskList.map((task) => ({
    id: task.code ? String(task.code) : (task.id || `node-${Math.random().toString(36).substr(2, 9)}`), // 避免生成 "null" 或 "undefined" 的 ID
    width: 36,
    height: 36,
    data: task,
  }));

  const layoutEdges = relations
    .filter(
      (rel) =>
        rel &&
        rel.preNodeCode != null &&
        rel.postNodeCode != null &&
        String(rel.preNodeCode) !== '0'
    )
    .map((rel) => ({
      source: String(rel.preNodeCode),
      target: String(rel.postNodeCode),
    }));

  // Dagre 布局
  const dagreLayout = new DagreLayout({
    type: 'dagre',
    rankdir: 'LR',
    nodesep: 50,
    ranksep: 50,
  });

  dagreLayout.layout({
    nodes: layoutNodes,
    edges: layoutEdges,
  });

  // 添加节点（去重）
  layoutNodes.forEach((n) => {
    if (!graph.getCellById(n.id)) {
      graph.addNode({
        id: n.id,
        shape: 'vue-node',
        component: NodeView,
        x: n.x || 0,
        y: n.y || 0,
        width: n.width,
        height: n.height,
        data: {
          ...n.data,
          taskParams: {
            ...(n.data?.taskParams || {}),
            icon: getComponentIcon(n.data?.componentType),
          },
          styletype,
        },
        attrs: {
          body: { stroke: '#D3D8EA', strokeWidth: 1 },
        },
        ports: {
          ...cuPort,

        },
      });
    }
  });

  // 添加边（去重）
  layoutEdges.forEach((e) => {
    const edgeId = `${e.source}-${e.target}`; // 用 source-target 做唯一 id
    if (!graph.getCellById(edgeId)) {
      const sourceNode = graph.getCellById(e.source);
      const targetNode = graph.getCellById(e.target);
      if (!sourceNode || !targetNode) return;

      graph.addEdge({
        id: edgeId,
        source: { cell: e.source, port: 'port-right' },
        target: { cell: e.target, port: 'port-left' },
        attrs: {
          line: {
            stroke: '#D3D8EA',
            strokeWidth: 1,
            targetMarker: { name: 'block', width: 12, height: 8, },
          },
        },
      });
    }
  });
};

// 更新节点状态
export const updateGraphNodes = (graph, nodeInstanceList) => {
  if (!graph || !Array.isArray(nodeInstanceList)) return;
  const codeNodeMap = {};
  graph.getNodes().forEach((node) => {
    const code = node.getData()?.code;
    if (code) codeNodeMap[String(code)] = node;
  });
  nodeInstanceList.forEach((inst) => {
    const node = codeNodeMap[String(inst.nodeCode)];
    if (node) {
      const oldData = node.getData() || {};
      node.setData({ ...oldData, status: inst.status });
      console.log("🚀 ~ updateGraphNodes ~ inst.status:", inst.status)
    }
  });
};
/**
 * 画布清空
 */
export const handleRmNodes = (graph) => {
  graph.clearCells();
};

//输出组件字段处理
export const handleType2TaskParams = (fromColumns, toColumns) => {
  fromColumns = Array.isArray(fromColumns) ? fromColumns : [];
  toColumns = Array.isArray(toColumns) ? toColumns : [];

  // 目标列和源列数组
  const target_columns = [];
  const columns = [];

  // 获取最短的数组长度，避免索引越界
  const minLength = Math.min(fromColumns.length, toColumns.length);

  // 遍历 fromColumns 和 toColumns
  for (let i = 0; i < minLength; i++) {
    const fromCol = fromColumns[i];
    const toCol = toColumns[i];

    // 仅当两者都被选中时，加入对应列
    if (fromCol.isChecked && toCol.isChecked) {
      target_columns.push(toCol.columnName); // 加入目标列
      columns.push(fromCol.columnName); // 加入源列
    }
  }

  // 返回结果对象
  return {
    target_columns,
    columns,
  };
};

// 主函数：根据不同的type来处理任务参数
export const transNodeData = async (graph) => {
  const allNodes = JSON.parse(JSON.stringify(graph.getNodes()));
  const allEdges = JSON.parse(JSON.stringify(graph.getEdges()));
  // 处理节点数据
  const tailNodes = allEdges.reduce((acc, edge) => {
    acc[edge.target.cell] = true;
    return acc;
  }, {});
  const isHeadNode = (code) => !tailNodes[code];

  const locations = [];
  const tasksMap = {};
  const taskDefinitionList = [];
  const sortedNodes = allNodes
    .filter((node) => node.shape === "vue-node")
    .sort((a, b) => {
      if (a.data?.taskParams?.type == 1 && b.data?.taskParams?.type != 1) return -1;
      if (a.data?.taskParams?.type != 1 && b.data?.taskParams?.type == 1) return 1;
      if (a.data?.taskParams?.type == 2) return 1;
      if (b.data?.taskParams?.type == 2) return -1;
      return 0;
    });
  // 处理节点
  // 构建 tasksMap
  for (const item of sortedNodes) {
    if (item.shape === "vue-node") {
      const code = item.id;
      tasksMap[code] = item.data;
    }
  }
  // 处理节点
  for (const item of sortedNodes) {
    if (item.shape === "vue-node") {
      const code = item.id;
      locations.push({
        taskCode: item.data.code,
        x: item.position.x,
        y: item.position.y,
      });
      taskDefinitionList.push({ ...item.data });
    }
  }

  // 处理任务关系
  const taskRelationJson = [];

  // 处理所有节点
  allNodes.forEach((node) => {
    if (isHeadNode(node.id)) {
      // 从 tasksMap 获取节点对应的任务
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
  // 处理所有边
  allEdges.forEach((item) => {
    if (item.shape === "edge") {
      const sourceId = item.source.cell;
      const prevTask = tasksMap[sourceId];
      const targetId = item.target.cell;
      const task = tasksMap[targetId] || "";
      taskRelationJson.push({
        name: "",
        preTaskCode: prevTask?.code || 0,
        preTaskVersion: prevTask?.version || 0,
        postTaskCode: task?.code || 0,
        postTaskVersion: task?.version || 0,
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
/**
 * 校验输入输出节点不能使用相同的数据源和表名
 * @param {*} inputNodes 输入节点数组
 * @param {*} outputNodes 输出节点数组
 * @returns 校验结果对象 { isValid, errorMessages }
 */
export const validateDataSourceAndTable = (inputNodes, outputNodes) => {
  let valid = true;
  let errorMessages = [];

  const addErrorMessage = (message) => {
    errorMessages.push(message);
  };

  // 校验表输入和表输出不能是同一数据源下的同一个表
  inputNodes.forEach(inputNode => {
    const inputTaskParams = inputNode.data?.taskParams;
    if (inputTaskParams) {
      // 获取输入节点数据源
      let inputDataSource;
      if (inputTaskParams.datasource_id) {
        inputDataSource = inputTaskParams.datasource_id;
      } else if (inputTaskParams.readerDatasource?.datasourceId) {
        inputDataSource = inputTaskParams.readerDatasource.datasourceId;
      } else if (inputTaskParams.taskType === '6' && inputTaskParams.datasourceId) {
        inputDataSource = inputTaskParams.datasourceId;
      }

      // 获取输入节点表名
      const inputTableName = inputTaskParams.table_name;

      if (inputDataSource && inputTableName) {
        outputNodes.forEach(outputNode => {
          const outputTaskParams = outputNode.data?.taskParams;
          if (outputTaskParams) {
            // 获取输出节点数据源
            let outputDataSource;
            if (outputTaskParams.target_datasource_id) {
              outputDataSource = outputTaskParams.target_datasource_id;
            } else if (outputTaskParams.writerDatasource?.datasourceId) {
              outputDataSource = outputTaskParams.writerDatasource.datasourceId;
            } else if (outputTaskParams.taskType === '6' && outputTaskParams.datasourceId) {
              outputDataSource = outputTaskParams.datasourceId;
            }

            // 获取输出节点表名
            const outputTableName = outputTaskParams.target_table_name;

            // 检查数据源和表名是否相同
            if (outputDataSource &&
              inputDataSource === outputDataSource &&
              inputTableName === outputTableName) {
              valid = false;
              addErrorMessage(`表输入节点"${inputNode.data.name}"和表输出节点"${outputNode.data.name}"不能使用同一数据源下的相同表`);
            }
          }
        });
      }
    }
  });

  return { isValid: valid, errorMessages };
};
export const validateGraph = (graph, flag) => {
  const nodes = graph.getNodes();
  const edges = graph.getEdges();
  let valid = true;
  let errorMessages = [];

  if (nodes.length === 0) {
    const msg = "当前任务缺少输入、转换、输出组件，请设置相关组件";
    if (!flag) ElMessage.warning(msg);
    return { isValid: false, errorMessages: [msg] };
  }

  let inputNodeExists = false;
  let outputNodeExists = false;
  let allStandaloneNodes = true;

  const addErrorMessage = (message) => {
    errorMessages.push(message);
  };

  const validateType2TaskParams = (taskParams, node) => {
    if (!taskParams.tableFields || taskParams.tableFields.length === 0) {
      valid = false;
      addErrorMessage(`${node.data.name} 表输出组件未进行字段映射，请设置字段映射`);
    } else {
      let { target_columns = [], columns = [] } = handleType2TaskParams(taskParams.tableFields, taskParams.toColumnsList);
      if (target_columns.length === 0 || columns.length === 0) {
        valid = false;
        addErrorMessage(`${node.data.name} 表输出组件未进行字段映射，请设置字段映射`);
      }
    }
  };

  const skipTableFieldsCheckTypes = ['95', '96', 'KAFKA_WRITER', 'ROCKETMQ_WRITER'];

  nodes.forEach((node) => {
    const { data } = node;
    const taskParams = data?.taskParams;
    const componentType = String(data?.componentType).trim();

    if (!taskParams) return;

    if (componentType === "JAVA_SCRIPT") {
      const outputFields = Array.isArray(taskParams.outputFields) && taskParams.outputFields.length > 0
        ? taskParams.outputFields
        : Array.isArray(taskParams.tableFields) && taskParams.tableFields.length > 0
          ? taskParams.tableFields
          : Array.isArray(taskParams.inputFields)
            ? taskParams.inputFields
            : [];
      if (outputFields.length > 0) {
        taskParams.outputFields = outputFields.map((field) => ({ ...field }));
        taskParams.tableFields = outputFields.map((field) => ({ ...field }));
      }
    }

    if (taskParams.type == "1" || taskParams.type == 1) inputNodeExists = data;
    if (taskParams.type == "2" || taskParams.type == 2) outputNodeExists = data;

    const validator = getComponentValidator(componentType);
    if (validator) {
      const error = validator(taskParams, { node, graph });
      if (error) {
        valid = false;
        if (typeof error === 'string') {
          addErrorMessage(error);
        } else if (componentType === "JAVA_SCRIPT") {
          const missingItems = [];
          if (!String(taskParams.code || "").trim()) missingItems.push("Java脚本");
          if (!Array.isArray(taskParams.outputFields) || taskParams.outputFields.length === 0) {
            missingItems.push("输出字段");
          }
          addErrorMessage(`${data.name} 节点信息不完善，请配置${missingItems.join("和")}`);
        } else {
          addErrorMessage(`${data.name} 节点信息不完善，请完善`);
        }
        return;
      }
    }

    if (!validator && !skipTableFieldsCheckTypes.includes(componentType) && (!Array.isArray(taskParams.tableFields) || taskParams.tableFields.length === 0)) {
      valid = false;
      addErrorMessage(`${data.name} 节点信息不完善，请完善`);
      return;
    }

    if (taskParams.type == "2" && !skipTableFieldsCheckTypes.includes(componentType)) {
      validateType2TaskParams(taskParams, node);
    }

    const connectionRule = getComponentConnectionRule(componentType);
    if (!connectionRule?.allowStandalone) {
      allStandaloneNodes = false;
    }
  });

  const inputNodes = nodes.filter(node => node.data?.taskParams?.type == "1" || node.data?.taskParams?.type == 1);
  const outputNodes = nodes.filter(node => node.data?.taskParams?.type == "2" || node.data?.taskParams?.type == 2);
  const dataSourceValidation = validateDataSourceAndTable(inputNodes, outputNodes);
  if (!dataSourceValidation.isValid) {
    valid = false;
    errorMessages = [...errorMessages, ...dataSourceValidation.errorMessages];
  }
  if (!allStandaloneNodes) {
    if (!inputNodeExists && !outputNodeExists) {
      valid = false;
      addErrorMessage("当前任务缺少输入、输出组件，请设置输入、输出节点");
    } else if (!inputNodeExists) {
      valid = false;
      addErrorMessage("当前任务缺少输入组件，请设置输入节点");
    } else if (!outputNodeExists) {
      valid = false;
      addErrorMessage("当前任务缺少输出组件，请设置输出节点");
    }
  }

  if (errorMessages.length > 0 && !flag) {
    ElMessage.warning(errorMessages[0]);
  }

  return { isValid: errorMessages.length === 0, errorMessages };
};

/**
 * 使用 graph.fromJSON 还原transNodeData处理过的数据流程图画布
 */
export const renderGraph = (graph, savedData,) => {
  if (!graph) {
    console.warn("renderGraph: graph 不存在");
    return;
  }

  if (!savedData) {
    console.warn("renderGraph: savedData 不存在");
    graph.clearCells();
    return;
  }

  graph.clearCells();

  const locations = Array.isArray(savedData.locations) ? savedData.locations : [];
  const taskList = Array.isArray(savedData.taskDefinitionList) ? savedData.taskDefinitionList : [];
  const relations = Array.isArray(savedData.taskRelationJson) ? savedData.taskRelationJson : [];

  // 添加节点
  locations.forEach((location) => {
    const nodeData = taskList.find((item) => item.code == location.taskCode);
    if (nodeData) {
      graph.addNode({
        id: String(location.taskCode), // 确保 ID 为字符串
        shape: 'vue-node',
        component: NodeView,
        width: 36,
        height: 36,
        x: location.x,
        y: location.y,
        data: {
          ...nodeData,
          taskParams: {
            ...(nodeData?.taskParams || {}),
            icon: getComponentIcon(nodeData?.componentType),
          },
          styletype: 2,
        },
        ports: {
          ...cuPort,

        },
      });
    }
  });

  // 添加边，添加前先检查节点是否存在
  relations.forEach((relation) => {
    const preId = String(relation?.preNodeCode);
    const postId = String(relation?.postNodeCode);

    if (!preId || !postId || preId === "0") return;

    const sourceNode = graph.getCellById(preId);
    const targetNode = graph.getCellById(postId);

    if (!sourceNode || !targetNode) {
      console.warn(`跳过无效边: source=${preId}, target=${postId}（节点不存在）`);
      return;
    }

    graph.addEdge({
      source: {
        cell: preId
      },
      target: {
        cell: postId
      },
      router: 'normal',
      connector: { name: 'normal' },
      zIndex: -1, // 设置连接线层级在节点下方
      data: {
        sourceId: preId,
        targetId: postId,
      },
      attrs: {
        line: {
          stroke: '#D3D8EA',
          strokeWidth: 1.5,
          targetMarker: {
            name: 'block',
            width: 12,
            height: 8,
            offset: -30
          },
        },
      },
    });
  });
};
// 获取code
export const fetchNodeUniqueKey = async () => {
  try {
    const response = await getNodeUniqueKey({
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    if (response.code == "200") {
      return response.data;
    }
    return null; // 如果没有数据，返回 null
  } catch (error) {
    return null; // 发生错误时返回 null
  }
};
// 获取上级节点 封装成下拉框
export const createNodeSelect = (graph, currentNodeId) => {
  return graph
    .getNodes()
    .filter((node) => node.id !== currentNodeId && node?.data?.taskParams?.type !== 2) // 过滤掉当前节点和 taskParams.type 为 2 的节点
    .map((node) => ({
      label: node.data.name || "未知节点",
      value: node.id,
    }));
};
// 当前节点的所有下级节点
export const getAllChildNodes = (node, graph) => {
  const outgoingEdges = graph.getOutgoingEdges(node);
  const childNodes = [];
  if (outgoingEdges) {
    outgoingEdges.forEach((edge) => {
      const childNode = edge.getTargetCell();
      if (childNode) {
        childNodes.push(childNode);
        const grandChildren = getAllChildNodes(childNode, graph);
        childNodes.push(...grandChildren);
      }
    });
  }
  return childNodes;
};

// 获取当前节点的直接子节点
export const getDirectChildNodes = (node, graph) => {
  const outgoingEdges = graph.getOutgoingEdges(node);
  const childNodes = [];
  if (outgoingEdges) {
    outgoingEdges.forEach((edge) => {
      const childNode = edge.getTargetCell();
      if (childNode?.isNode?.()) {
        childNodes.push(childNode);
      }
    });
  }
  return childNodes;
};
// 找到当前节点的父节点
export function getParentNode(currentNode, graph) {
  if (!currentNode || !graph) return null;

  const incomingEdges = graph.getIncomingEdges(currentNode) || [];
  if (incomingEdges.length === 0) return null;

  const parentEdge = incomingEdges[0]; // 默认只取第一个入边
  const parentNode = parentEdge?.getSourceCell?.();

  return parentNode?.isNode?.() ? parentNode : null;
}
export const createDataNode = (graph, data) => {
  const componentDefaultParams = getComponentDefaultParams(data.componentType);

  // 基础默认值
  const baseTaskParams = {
    inputFields: [],
    tableFields: [],
    outputFields: [],
    parentId: "",
    config: "",
    typeName: data?.label || data.name,
    icon: data.icon,
    taskType: data.taskType,
    type: data.type,
    batchSize: "1024",
    where: "",
    datasourceId: "",
  };

  return graph.createNode({
    shape: "vue-node",
    label: data?.label || data.name,
    data: {
      styletype: 2,
      id: "",
      code: "",
      taskType: data.taskType,
      name: data?.label || data.name,
      version: "0",
      componentType: data?.componentType || "",
      outputFields: [],
      inputFields: "",

      taskParams: {
        ...baseTaskParams,
        ...componentDefaultParams,
        ...(data.type == '1' ? {
          readerDatasource: { datasourceId: "", datasourceType: "", dbname: "" }
        } : {}),
        ...(data.type == '2' ? {
          writerDatasource: { datasourceId: "", datasourceType: "", dbname: "" },
        } : {}),
      },
    },
    attrs: {
      body: { stroke: '#D3D8EA', strokeWidth: 1 },
    },
    ports: {
      ...cuPort,
    },
  });
};
// 根据 componentType 返回默认 taskParams
export const getDefaultTaskParams = (data) => {
  console.log("🚀 ~ getDefaultTaskParams ~ data.taskParams?.type:", data.taskParams?.type);

  // 基础默认值
  const baseTaskParams = {
    inputFields: [],
    tableFields: [],
    outputFields: [],
    parentId: "",
    config: "",
    typeName: data?.label || data.name,
    icon: data.taskParams?.icon || data.icon,
    taskType: data.taskType,
    type: data.taskParams?.type || data.type,
    batchSize: "1024",
    where: "",
    datasourceId: "",
  };

  const componentDefaultParams = getComponentDefaultParams(data.componentType);

  return {
    ...baseTaskParams,
    ...componentDefaultParams,
    ...(data.type == '1' ? {
      readerDatasource: { datasourceId: "", datasourceType: "", dbname: "" }
    } : {}),
    ...(data.type == '2' ? {
      writerDatasource: { datasourceId: "", datasourceType: "", dbname: "" },
    } : {}),
  };
};

let divMenuContainer = null;

export function createMenuDom({
  x,
  y,
  menuItems = [],
  container, // 直接传 DOM 节点，不是 id
  onHide,
}) {
  if (!container) {
    console.warn("必须传入容器 DOM 元素 container");
    return;
  }

  // 清理已有菜单
  if (divMenuContainer) {
    if (container.contains(divMenuContainer)) {
      container.removeChild(divMenuContainer);
    }
    divMenuContainer = null;
    document.body.removeEventListener("click", onBodyClick);
  }

  // 创建菜单容器
  divMenuContainer = document.createElement("div");
  divMenuContainer.className = "div-menu-container";
  Object.assign(divMenuContainer.style, {
    position: "absolute",
    left: `${x}px`,
    top: `${y}px`,
    zIndex: 1000,
    background: "#fff",
    border: "1px solid #ccc",
    borderRadius: "4px",
    boxShadow: "0 2px 8px rgba(0,0,0,0.15)",
    minWidth: "140px",
    userSelect: "none",
  });

  // 添加菜单项
  menuItems.forEach(({ label, action }) => {
    const item = document.createElement("div");
    item.className = "div-menu-item";
    item.innerText = label;
    Object.assign(item.style, {
      padding: "8px 12px",
      cursor: "pointer",
      borderBottom: "1px solid #eee",
    });
    item.addEventListener("click", () => {
      action();
      hideMenu();
    });
    divMenuContainer.appendChild(item);
  });

  if (divMenuContainer.lastChild) {
    divMenuContainer.lastChild.style.borderBottom = "none";
  }

  container.appendChild(divMenuContainer);

  // 调整位置，避免菜单超出容器边界
  const menuRect = divMenuContainer.getBoundingClientRect();
  const contRect = container.getBoundingClientRect();
  const THRESHOLD = 500;

  let newLeft = x;
  let newTop = y;

  const distRight = contRect.right - x;
  if (distRight <= THRESHOLD) {
    newLeft = x - menuRect.width;
  }
  const distBottom = contRect.bottom - y;
  if (distBottom <= THRESHOLD) {
    newTop = y - menuRect.height;
  }
  divMenuContainer.style.left = `${newLeft}px`;
  divMenuContainer.style.top = `${newTop}px`;

  divMenuContainer.addEventListener("click", (e) => e.stopPropagation());

  function hideMenu() {
    if (divMenuContainer) {
      divMenuContainer.style.display = "none";
      document.body.removeEventListener("click", onBodyClick);
      if (container.contains(divMenuContainer)) {
        container.removeChild(divMenuContainer);
      }
      divMenuContainer = null;
      if (typeof onHide === "function") onHide();
    }
  }

  function onBodyClick() {
    hideMenu();
  }

  document.body.addEventListener("click", onBodyClick);

  return {
    hide: hideMenu,
  };
}
// 判断数组是否一样
export function areFieldNamesEqual(fieldsA = [], fieldsB = []) {
  // 如果长度不同，直接返回false
  if (fieldsA.length !== fieldsB.length) {
    return false;
  }

  const namesA = new Set(fieldsA.map((f) => f.columnName));
  const namesB = new Set(fieldsB.map((f) => f.columnName));

  // 检查两个集合的大小是否相等
  if (namesA.size !== namesB.size) {
    return false;
  }

  // 检查每个字段是否都在对方数组中存在
  return [...namesA].every((name) => namesB.has(name));
}

/**
 * 校验节点名称
 */
export function shouldAbortByName(graph, nodeData, type) {
  const newName = nodeData?.name?.trim();
  const currentcode = nodeData?.code;
  const currentComponentType = nodeData?.componentType;
  if (!newName) return false;

  const allNodes = graph?.getCells?.() || [];

  // 如果是新增节点（type 为 'add'）
  if (type === 'add') {
    const escapeRegExp = (value) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
    const nameRule = new RegExp(`^${escapeRegExp(newName)}(\\d+)?$`);
    let maxIndex = 0;

    allNodes.forEach(cell => {
      if (!cell?.getProp) return false;
      const data = cell.getProp("data") || {};
      if (!data.name || data.componentType !== currentComponentType) return false;

      const matched = String(data.name).trim().match(nameRule);
      if (!matched) return false;

      const index = matched[1] ? Number(matched[1]) : 1;
      maxIndex = Math.max(maxIndex, index);
    });

    // 如果有同名同类型节点，为当前节点生成递增序号名称
    if (maxIndex > 0) {
      nodeData.name = `${newName}${maxIndex + 1}`;
      return true;
    }
    return false;
  }

  // 如果是编辑节点，检查是否与其他节点重名（除了自己）
  return allNodes.some((cell) => {
    if (!cell?.getProp) return false;
    const data = cell.getProp("data") || {};
    return data.name == newName && cell.data.code != currentcode;
  });
}

export const exportGraphAsPNG = (
  graph,
  {
    fileName = "流程图",
    width = 1920,
    height = 1080,
    padding = 40,
    quality = 1,
  } = {}
) => {
  if (!graph) {
    console.warn("exportGraphAsPNG: graph 实例不存在");
    return;
  }
  graph.exportSVG(fileName, {
    width,
    height,
    padding,
    quality,
    copyStyles: true,
  });
};


// 表输入的规则
export function renameRuleToRuleConfig(data) {
  return data
    .filter(col => Array.isArray(col.cleanRuleList) && col.cleanRuleList.length > 0)
    .map(col => {
      return col.cleanRuleList.map(rule => {
        let parsedRule = {};
        try {
          parsedRule = JSON.parse(rule.rule); // 原来的 rule 解析成对象
        } catch (e) {
          console.warn(`rule JSON 解析失败: ${rule.rule}`, e);
        }
        const ruleConfig = {
          ...parsedRule,
          columns: [col.columnName]
        };
        const { rule: _, ...rest } = rule;
        return {
          ...rest,
          columns: [col.columnName],
          ruleConfig
        };
      });
    })
    .flat();
}


// 获取当前节点的所有父节点
export function getParentNodes(currentNode, graph) {
  if (!currentNode || !graph) return [];

  const incomingEdges = graph.getIncomingEdges(currentNode) || [];
  const parentNodes = [];

  incomingEdges.forEach((edge) => {
    const parentNode = edge?.getSourceCell?.();
    if (parentNode?.isNode?.()) {
      parentNodes.push(parentNode);
    }
  });

  return parentNodes;
}

export { autoMatchFields } from "./autoMatchFields.js";

// 获取节点对下游暴露的输出字段
export function getEffectiveOutputFields(node, targetNode = null) {
  const nodeData = node?.getProp?.("data") || node?.data || {};
  const taskParams = nodeData?.taskParams || {};

  if (nodeData.componentType === "CONDITION_DISTRIBUTE" && targetNode) {
    const targetCode = targetNode?.getProp?.("data")?.code || targetNode?.data?.code || targetNode?.id;
    let fields = [];
    let suffix = "";
    if (targetCode === taskParams.trueTaskTaskCode) {
      fields = (taskParams.trueOutputFields && taskParams.trueOutputFields.length > 0) ? taskParams.trueOutputFields : (taskParams.inputFields || []);
      suffix = "(True组件字段)";
    } else if (targetCode === taskParams.falseTaskTaskCode) {
      fields = (taskParams.falseOutputFields && taskParams.falseOutputFields.length > 0) ? taskParams.falseOutputFields : (taskParams.inputFields || []);
      suffix = "(False组件字段)";
    }
    
    if (fields.length > 0) {
      return fields.map(field => ({
        ...field,
        source: `${nodeData.name || ""}${suffix}`
      }));
    }
  } 

  const outputFields = Array.isArray(taskParams.outputFields)
    ? taskParams.outputFields
    : [];

  if (
    nodeData.componentType === "JAVA_SCRIPT" &&
    outputFields.length === 0
  ) {
    return Array.isArray(taskParams.inputFields) ? taskParams.inputFields : [];
  }

  return outputFields;
}

// 收集父节点的输出字段
export function collectParentOutputFields(parents, targetNode = null) {
  let inputFields = [];
  parents.forEach((parentNode) => {
    inputFields = inputFields.concat(getEffectiveOutputFields(parentNode, targetNode));
  });
  return inputFields;
}

// 计算节点的输入输出字段
export function calculateNodeFields(type, tableFields, taskParams, parents, nodeName, targetNode = null) {
  let inputFields = [];
  let outputFields = [];

  if (type === 1 || type === "1") {
    inputFields = tableFields.map((field) => ({
      ...field,
      source: nodeName || "",
    }));
    outputFields = inputFields;
  } else if (type === 2 || type === "2") {
    if (parents.length > 0) {
      inputFields = collectParentOutputFields(parents, targetNode);
      outputFields = (taskParams.outputFields || []).map((field) => ({
        ...field,
        source: nodeName || "",
      }));
    }
  } else {
    outputFields = taskParams.outputFields || [];
    if (parents.length > 0) {
      inputFields = collectParentOutputFields(parents, targetNode);
    }
  }

  return { inputFields, outputFields };
}

// 替换字段中的 source 名称
export function replaceSourceNameInFields(fields, oldName, newName) {
  return fields.map((f) => {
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
}

// 验证删除操作的有效性
export function validateDeleteCells(cells) {
  if (!cells || cells.length === 0) {
    return { valid: false, message: "操作失败，没有选中要删除的节点或连线" };
  }
  return { valid: true };
}

// 获取删除目标的信息
export function getDeleteTargetInfo(target, graph, getAllChildNodes) {
  const isEdge = target.isEdge?.();
  const isNode = target.isNode?.();
  let sourceNode = null;
  let message = "删除该连线将同时清空其所有子节点的字段配置，是否确认继续？";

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

  return { isEdge, isNode, sourceNode, message };
}

// 获取删除前需要保存的信息
export function getPreDeleteInfo(target, isEdge) {
  let targetNodeToUpdate = null;
  let conditionNodeToUpdate = null;

  if (isEdge && target.getTargetCell?.()) {
    targetNodeToUpdate = target.getTargetCell();
    const sourceCell = target.getSourceCell?.();
    if (sourceCell?.data?.componentType === "CONDITION_DISTRIBUTE") {
      conditionNodeToUpdate = sourceCell;
    }
  }

  return { targetNodeToUpdate, conditionNodeToUpdate };
}

// 执行删除操作
export function executeDeleteCells(graph, cells) {
  cells.forEach((cell) => {
    if (cell.isNode?.()) {
      graph.removeNode(cell);
    } else if (cell.isEdge?.()) {
      graph.removeEdge(cell);
    }
  });
}

// 更新条件分发组件的相关选项
export function updateConditionDistributeOnDelete(conditionNodeToUpdate, targetNodeToUpdate, isEdge) {
  if (!conditionNodeToUpdate || !isEdge) return;

  const conditionData = conditionNodeToUpdate.getProp("data") || {};
  const conditionTaskParams = conditionData.taskParams || {};
  const targetCode = targetNodeToUpdate?.data?.code;

  if (conditionTaskParams.trueTaskTaskCode === targetCode) {
    conditionTaskParams.trueTaskTaskCode = "";
  }
  if (conditionTaskParams.falseTaskTaskCode === targetCode) {
    conditionTaskParams.falseTaskTaskCode = "";
  }

  conditionNodeToUpdate.setProp("data", { ...conditionData });
}

// 获取受影响的目标节点
export function getAffectedTargetNodes(graph, isNode) {
  const affectedTargetNodes = new Set();

  if (isNode) {
    const allEdges = graph.getEdges();
    allEdges.forEach((edge) => {
      const targetNode = edge.getTargetCell();
      if (targetNode) {
        affectedTargetNodes.add(targetNode);
      }
    });
  }

  return affectedTargetNodes;
}

// 更新节点及其所有下游节点的输入字段
export function updateNodeAndDescendantsInputFields(node, graph, getParentOutputFields, getDefaultTaskParams) {
  const inputFields = getParentOutputFields(node, graph);

  if (node.data?.taskParams) {
    if (node.data.taskParams.type === 2 || node.data.taskParams.type === "2") {
      node.data.taskParams.inputFields = inputFields;
      node.data.taskParams.tableFields = [];
    } else if (node.data.componentType === "JAVA_SCRIPT") {
      const taskParams = node.data.taskParams;
      const outputFields = taskParams.hasSetOutputFields === true
        ? taskParams.outputFields || []
        : inputFields.map((field) => ({ ...field }));
      node.data.taskParams = {
        ...taskParams,
        inputFields,
        outputFields,
        tableFields: outputFields.map((field) => ({ ...field })),
      };
    } else {
      const defaultParams = getDefaultTaskParams(node.data);
      node.data.taskParams = {
        ...node.data.taskParams,
        ...defaultParams,
        inputFields,
      };
    }
    node.setData({ ...node.data });
  }

  const childNodes = getAllChildNodes(node, graph);
  childNodes.forEach((childNode) => {
    if (!childNode.data?.taskParams) return;

    const childInputFields = getParentOutputFields(childNode, graph);

    if (childNode.data.taskParams.type === 2 || childNode.data.taskParams.type === "2") {
      childNode.data.taskParams.inputFields = childInputFields;
    } else if (childNode.data.componentType === "JAVA_SCRIPT") {
      const taskParams = childNode.data.taskParams;
      const outputFields = taskParams.hasSetOutputFields === true
        ? taskParams.outputFields || []
        : childInputFields.map((field) => ({ ...field }));
      childNode.data.taskParams = {
        ...taskParams,
        inputFields: childInputFields,
        outputFields,
        tableFields: outputFields.map((field) => ({ ...field })),
      };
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
}

// 获取指定节点的所有父节点输出字段
export function getParentOutputFields(node, graph) {
  const parentNodes = getParentNodes(node, graph);
  let combinedFields = [];
  parentNodes.forEach((parentNode) => {
    combinedFields = combinedFields.concat(getEffectiveOutputFields(parentNode, node));
  });
  return combinedFields;
}

// 更新子节点（输出字段变化时）
export function updateChildNodesOnOutputChange(node, childNodes, graph, getParentOutputFields, getDefaultTaskParams) {
  childNodes.forEach((n) => {
    const childData = n?.getProp?.("data") || {};
    if (!childData?.taskParams || typeof n.setProp !== "function") return;

    const childParents = getParentNodes(n, graph);
    let newInputFields = collectParentOutputFields(childParents, n);

    const defaultParams = getDefaultTaskParams(childData);
    n.setProp("data", {
      ...childData,
      taskParams: {
        ...childData.taskParams,
        ...defaultParams,
        inputFields: newInputFields,
      },
    });
  });
}

// 更新子节点（仅名称变化时）
export function updateChildNodesOnNameChange(childNodes, oldName, newName, graph) {
  childNodes.forEach((n) => {
    if (!n?.getProp || !n.getProp) return;
    const childData = n.getProp("data") || {};
    if (!childData?.taskParams) return;

    const childParents = getParentNodes(n, graph);
    let newInputFields = collectParentOutputFields(childParents, n);

    const updatedTaskParams = {
      ...childData.taskParams,
      inputFields: replaceSourceNameInFields(newInputFields, oldName, newName),
    };

    n.setProp("data", {
      ...childData,
      taskParams: updatedTaskParams,
    });
  });
}

// 更新子节点
export function updateChildNodes(node, newData, childNodes, outputsChanged, nameChanged, oldName, newName, graph, getDefaultTaskParams, updateConditionDistributeChildren) {
  if (newData?.componentType === "CONDITION_DISTRIBUTE") {
    updateConditionDistributeChildren(node, newData);
  } else if (outputsChanged) {
    updateChildNodesOnOutputChange(node, childNodes, graph, getParentOutputFields, getDefaultTaskParams);
  } else if (nameChanged) {
    updateChildNodesOnNameChange(childNodes, oldName, newName, graph);
  }
}

// 获取删除操作后需要更新的节点（在删除之前调用）
export function getNodesToUpdateBeforeDelete(target, isNode, isEdge, graph, getParentNodes, getAllChildNodes) {
  const nodesToUpdate = new Set();

  if (isEdge) {
    // 删除连线时，更新目标节点及其下游
    const targetNode = target.getTargetCell?.();
    if (targetNode) {
      nodesToUpdate.add(targetNode);
    }
  } else if (isNode) {
    // 删除节点时，更新所有原来连接到该节点的目标节点（需要在删除前获取）
    const allEdges = graph.getEdges();
    allEdges.forEach((edge) => {
      // 查找所有源是这个节点的边，它们的目标节点需要更新
      if (edge.getSourceCell?.() === target) {
        const targetNode = edge.getTargetCell();
        if (targetNode) {
          nodesToUpdate.add(targetNode);
        }
      }
    });
  }

  return nodesToUpdate;
}

// 统一处理删除操作
export function handleDeleteOperation(graph, cells, menuController, ElMessageBox, getAllChildNodes, getParentNodes, getParentOutputFields, getDefaultTaskParams, updateNodeAndDescendantsInputFields) {
  // 验证删除操作
  const validation = validateDeleteCells(cells);
  if (!validation.valid) {
    ElMessageBox.warning(validation.message);
    return;
  }

  const target = cells[0];
  const { isEdge, isNode, message } = getDeleteTargetInfo(target, graph, getAllChildNodes);

  ElMessageBox.confirm(message, "确认删除", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      // 在删除前获取需要更新的节点信息
      const { targetNodeToUpdate, conditionNodeToUpdate } = getPreDeleteInfo(target, isEdge);
      const nodesToUpdate = getNodesToUpdateBeforeDelete(target, isNode, isEdge, graph, getParentNodes, getAllChildNodes);

      // 执行删除操作
      executeDeleteCells(graph, cells);

      // 更新条件分发组件
      updateConditionDistributeOnDelete(conditionNodeToUpdate, targetNodeToUpdate, isEdge);

      // 统一更新受影响的节点
      nodesToUpdate.forEach((nodeToUpdate) => {
        updateNodeAndDescendantsInputFields(nodeToUpdate, graph, getParentOutputFields, getDefaultTaskParams);
      });

      menuController?.hide?.();
    })
    .catch(() => {
      menuController?.hide?.();
    });
}

// 统一处理节点及其下游的更新
export function handleNodeAndDescendantsUpdate(
  targetNode,
  graph,
  getAllChildNodes,
  getParentNodes,
  getParentOutputFields,
  getDefaultTaskParams,
  updateNodeAndDescendantsInputFields,
  options = {}
) {
  const {
    clearChildTableFields = false,  // 是否清空子节点的 tableFields
    conditionSourceNode = null,    // 条件分发组件的源节点
    handleConditionDistribute = null  // 处理条件分发连接的函数
  } = options;

  // 更新目标节点及其下游节点的输入字段
  updateNodeAndDescendantsInputFields(targetNode, graph, getParentOutputFields, getDefaultTaskParams);

  // 处理条件分发组件连接
  if (conditionSourceNode && handleConditionDistribute) {
    handleConditionDistribute(conditionSourceNode, targetNode);
  }

  // 对于非输出组件的子节点，额外清空 tableFields
  if (clearChildTableFields) {
    const childNodes = getAllChildNodes(targetNode, graph);
    childNodes.forEach((childNode) => {
      if (
        childNode.data?.taskParams &&
        childNode.data.taskParams.type !== 2 &&
        childNode.data.taskParams.type !== "2"
      ) {
        childNode.data.taskParams.tableFields = [];
        childNode.setProp("data", { ...childNode.data });
      }
    });
  }
}
