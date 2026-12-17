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
 * antv x6的所有配置项整合
 */
export const baseConfig = {
  // 设置节点移动的范围在画布内
  translating: {
    restrict: true
  },
  grid: false,
  background: {
    color: '#ffffff'
  },
  mousewheel: { enabled: true, pointerEvents: true, showNodeSelectionBox: true, pointerEvents: "auto", zoomAtMousePosition: true, modifiers: 'ctrl', minScale: 0.5, maxScale: 3 },
  scaling: {
    min: 0.5,
    max: 2
  },
  panning: {
    enabled: true,
    modifiers: 'alt'
  },
  connecting: {
    router: 'normal',
    connector: { name: 'normal' },
    magnet: 'body',
    anchor: 'center',
    connectionPoint: 'boundary', // 连接到节点边界
    snap: true,
    allowBlank: false,
    allowMulti: false,
    allowLoop: false,
    allowNode: true,  // 允许连接到节点
    allowEdge: false,
    allowPort: false, // 不允许连接到连接桩
    highlight: true,
    validateConnection({ sourceView, targetView, sourceMagnet, targetMagnet }) {
      if (sourceView === targetView) {
        return false;
      }
      return true;
    },
    createEdge() {
      return new Shape.Edge({
        zIndex: -1, // 设置连接线层级在节点下方
        attrs: {
          line: {
            stroke: '#D3D8EA',
            strokeWidth: 1,
            targetMarker: {
              name: 'block',
              width: 12,
              height: 8,
              offset: -30
            }
          }
        }
      });
    },
  },
  highlighting: {
    magnetAdsorbed: {
      name: 'stroke',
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
  // 快捷键绑定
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

// 公用的连接桩（仅用于视觉显示）
export const cuPort = {
  groups: {
    group1: {
      position: [20, 20],
    },
  },
  items: [
    {
      group: "group1",
      id: "port1",
      attrs: {
        circle: {
          r: 6,
          magnet: true,
          stroke: "#ffffff",
          strokeWidth: 2,
          fill: "#5F95FF",
          visibility: 'hidden' // 默认隐藏连接桩
        },
      },
    },
  ],
}
// 节点的类型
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
  {
    id: "reset",
    icon: "refresh.svg",
    tip: "重置",
  },

]);