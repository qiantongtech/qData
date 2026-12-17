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

import { Shape } from '@antv/x6';
import { Keyboard } from '@antv/x6-plugin-keyboard'
/**
 * Integration of all configuration items of antv x6
 */
export const baseConfig = {
  // Set the range of node movement within the canvas
  translating: {
    restrict: true
  },
  grid: false,
  background: {
    color: '#ffffff'
  },
  mousewheel: { enabled: true, pointerEvents: true, showNodeSelectionBox: true, pointerEvents: "none", zoomAtMousePosition: true, modifiers: 'ctrl', minScale: 0.5, maxScale: 3 },
  scaling: {
    min: 0.5,
    max: 2
  },
  panning: {
    enabled: true,
    modifiers: 'alt'
  },
  connecting: {
    router: {
      name: 'normal'
    },
    connector: {
      name: 'normal'
    },
    snap: true,
    connectionPoint: 'anchor',
    allowBlank: false,  // Disable connections to white space
    allowEdge: false,   // Disallow an edge from connecting to another edge
    allowNode: false,   // Disallow edges from connecting to the center of a node
    allowPort: true,    // Only allowed to connect to connecting posts
    highlight: true,
    snap: {
      radius: 20
    },
    createEdge() {
      return new Shape.Edge({
        attrs: {
          line: {
            stroke: '#D3D8EA',
            strokeWidth: 1,
            targetMarker: {
              name: 'block',
              width: 12,
              height: 8
            }
          }
        },
      });
    },
  },
  highlighting: {
    magnetAdsorbed: {
      name: 'stroke',
      args: {
        attrs: {
          fill: '#028FA6',
          stroke: '#028FA6'
        }
      }
    }
  },
  edgeAvailable: {
    name: 'stroke',
    args: {
      padding: 4,
      color: '#ff0000',
      width: 3,
    },
  },
  interacting: function (cellView) {
    return true;
  },
  // Shortcut key bindings
  bindShortcuts(graph) {
    // graph.use(new Keyboard());
    graph.bindKey(['delete', 'backspace'], () => {
      const cells = graph.getSelectedCells();
      if (cells.length > 0) {
        graph.removeCells(cells);
      }
      return false;
    });

  }
};

/**
 * 图表连线验证通用逻辑
 * @param {Object} edge - 当前连接的连线对象
 * @param {Object} graph - X6 graph 实例
 * @param {Function} showWarning - 显示警告信息的函数 (例如 proxy.$modal.msgWarning)
 * @returns {boolean} - 是否验证通过
 */
export const validateEdgeConnected = (edge, graph, showWarning) => {
  const sourceId = edge.getSourceCellId();
  const targetId = edge.getTargetCellId();

  // 0. 防自环检验
  if (sourceId === targetId) {
    showWarning("节点不允许将连线直接连接到自身");
    return false;
  }

  // 1. 防重复连线
  const edges = graph.getEdges();
  const duplicates = edges.filter(e => e.id !== edge.id && e.getSourceCellId() == sourceId && e.getTargetCellId() == targetId);
  if (duplicates.length > 0) {
    showWarning("该连线已存在，请勿重复连接");
    return false;
  }

  // 2. 闭环连线拦截
  const isCyclic = () => {
    const adjList = {};
    graph.getNodes().forEach(node => adjList[node.id] = []);
    graph.getEdges().forEach(e => {
      const sId = e.getSourceCellId();
      const tId = e.getTargetCellId();
      if (sId && tId && adjList[sId]) {
        adjList[sId].push(tId);
      }
    });
    const visited = {};
    const recStack = {};
    const dfs = (nodeId) => {
      if (!visited[nodeId]) {
        visited[nodeId] = true;
        recStack[nodeId] = true;
        const neighbors = adjList[nodeId] || [];
        for (let i = 0; i < neighbors.length; i++) {
          const neighbor = neighbors[i];
          if (!visited[neighbor] && dfs(neighbor)) return true;
          else if (recStack[neighbor]) return true;
        }
      }
      recStack[nodeId] = false;
      return false;
    };
    for (const node of graph.getNodes()) {
      if (dfs(node.id)) return true;
    }
    return false;
  };

  if (isCyclic()) {
    showWarning("节点连线不能形成闭环");
    return false;
  }

  return true;
};

/**
 * 画布全局检查通用逻辑
 * @param {Array} nodes - 图上的所有节点
 * @param {Array} edges - 图上的所有边
 * @returns {Object} - { isValid: boolean, errorMessages: Array<string> }
 */
export const validateGraphGlobal = (nodes, edges) => {
  let isValid = true;
  let errorMessages = [];

  // 至少需要 2 个节点
  if (nodes.length < 2) {
    isValid = false;
    errorMessages.push("流程图至少需要 2 个节点");
  }

  // 至少有 1 条连线
  if (edges.length === 0) {
    isValid = false;
    errorMessages.push("流程图至少有 1 条连线");
  }

  // 检查是否有完全孤立的节点
  const unconnectedNodes = nodes.filter(
    (node) =>
      !edges.some(
        (edge) =>
          edge.getSourceCellId() == node.id || // 作为来源（出度）
          edge.getTargetCellId() == node.id // 作为目标（入度）
      )
  );

  if (unconnectedNodes.length > 0) {
    isValid = false;
    errorMessages.push("存在未连接的节点，请检查流程图");
  }

  // 防自环检验
  const selfLoopEdges = edges.filter(e => e.getSourceCellId() && e.getSourceCellId() == e.getTargetCellId());
  if (selfLoopEdges.length > 0) {
    isValid = false;
    errorMessages.push("节点不允许将连线直接连接到自身");
  }

  // 防重复连线校验
  const edgeSet = new Set();
  let hasDuplicate = false;
  edges.forEach(e => {
    const sId = e.getSourceCellId();
    const tId = e.getTargetCellId();
    if (sId && tId) {
      const key = `${sId}-${tId}`;
      if (edgeSet.has(key)) {
        hasDuplicate = true;
      }
      edgeSet.add(key);
    }
  });
  if (hasDuplicate) {
    isValid = false;
    errorMessages.push("该连线已存在，请勿重复连接");
  }

  // 闭环连线拦截
  const isCyclic = () => {
    const adjList = {};
    nodes.forEach(node => adjList[node.id] = []);
    edges.forEach(e => {
      const sId = e.getSourceCellId();
      const tId = e.getTargetCellId();
      if (sId && tId && adjList[sId]) {
        adjList[sId].push(tId);
      }
    });
    const visited = {};
    const recStack = {};
    const dfs = (nodeId) => {
      if (!visited[nodeId]) {
        visited[nodeId] = true;
        recStack[nodeId] = true;
        const neighbors = adjList[nodeId] || [];
        for (let i = 0; i < neighbors.length; i++) {
          const neighbor = neighbors[i];
          if (!visited[neighbor] && dfs(neighbor)) return true;
          else if (recStack[neighbor]) return true;
        }
      }
      recStack[nodeId] = false;
      return false;
    };
    for (let i = 0; i < nodes.length; i++) {
      if (dfs(nodes[i].id)) return true;
    }
    return false;
  };
  if (isCyclic()) {
    isValid = false;
    errorMessages.push("节点连线不能形成闭环");
  }

  return { isValid, errorMessages };
};

// 公用的连接桩
export const cuPort = {
  groups: {
    top: {
      position: 'top',
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: '#5F95FF',
          strokeWidth: 1,
          fill: '#fff',
          style: {
            visibility: 'hidden',
          }
        }
      }
    },
    right: {

      position: 'right',
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: '#5F95FF',
          strokeWidth: 1,
          fill: '#fff',
          style: {
            visibility: 'hidden',
          }
        }
      }
    },
    bottom: {
      position: 'bottom',
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: '#5F95FF',
          strokeWidth: 1,
          fill: '#fff',
          style: {
            visibility: 'hidden',
          }
        }
      }
    },
    left: {
      position: 'left',
      attrs: {
        circle: {
          r: 7,
          magnet: true,
          stroke: '#5F95FF',
          strokeWidth: 1,
          fill: '#fff',
          style: {
            visibility: 'hidden',
          }
        }
      }
    },
  },
  items: [{ group: 'top' }, { group: 'right' }, { group: 'bottom' }, { group: 'left' }]
};

// node type
export const typeList = [
  { value: 1, label: '输入组件' },
  { value: 2, label: '输出组件' },
  { value: 3, label: '转换组件' }
];
export const toolbar = ref([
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
  //   tip: "full screen",
  // },
  // {
  //   id: "undo",
  //   icon: "toolbar (6).png",
  //   tip: "Undo",
  // },
  // {
  //   id: "redo",
  //   icon: "toolbar (5).png",
  //   tip: "redo",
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
  {
    id: "reset",
    icon: "refresh.svg",
    tip: "重置",
  },
]);


