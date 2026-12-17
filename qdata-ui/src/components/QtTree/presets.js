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

/*
 * presets.js — QtTree 配置预设与工具
 *
 * 负责：
 *   1) ICONS：静态资源 ES module 导入（避免 Vite runtime 字符串 404）
 *   2) DEFAULT_CONFIG：所有 props/开关/配置收敛成纯数据对象
 *   3) PRESETS：预设 partial 对象，配合 mergeConfig 快速切换配置
 *   4) mergeConfig：lodash-es.merge 深合并 3 层覆盖（DEFAULT → PRESET → user config）
 */

import { merge } from "lodash-es";

import folderIcon from "@/assets/modules/da/icons/asset/icon-file-folder.svg";
import fileIcon from "@/assets/modules/da/icons/asset/icon-file.svg";
import questionLineIcon from "@/assets/common/icons/svg/question-line.svg";
import datasourceTableIcon from "@/assets/common/images/img-sr.png";
import datasourceColumnIcon from "@/assets/common/images/img-zt.png";
import arrowExpandIcon from "@/assets/modules/da/icons/asset/icon-arrow.svg";
import menuAddIcon from "@/assets/modules/dpp/icons/developTask/create-task.svg";

export const ICONS = {
  folderIcon,
  fileIcon,
  questionLineIcon,
  datasourceTableIcon,
  datasourceColumnIcon,
  arrowExpandIcon,
  menuAddIcon,
};

export const DEFAULT_CONFIG = {
  data: undefined,
  api: {
    list: null,
    get: null,
    add: null,
    update: null,
    del: null,
  },
  autoLoadFromStore: "",
  treeProps: {
    label: "name",
    children: "children",
  },
  nodeKey: "id",
  rootNodeValue: "0",
  defaultExpandedKeys: null,
  defaultExpand: false,
  refreshKey: 0,
  extraParams: {},
  disableAutoRefresh: false,

  showSearch: true,
  editable: false,
  showEngName: false,
  placeholder: "请输入部门名称",
  title: "类目",
  type: "",
  contextMenu: false,
  showLevel1Tooltip: false,
  useBuiltinCatEditDialog: true,
  headerOffset: 0,
  wrapHeight: undefined,

  leftWidth: 280,
  deptName: "",
  actionLoading: false,
  resizable: true, // 是否展示拖拽条并允许拖拽调整 leftWidth（preset=simple 下默认关闭，嵌入式场景不需要）
  collapsible: true, // 是否展示折叠/展开按钮（preset=simple 下默认关闭，嵌入式场景不需要）

  menuConfig: {
    visible: {
      add: true,
      addSibling: true,
      edit: true,
      delete: true,
    },
    labels: {
      add: "新增子级",
      addSibling: "新增同级",
      edit: "修改",
      delete: "删除",
    },
    icons: {
      add: ICONS.menuAddIcon,
      addSibling: "CopyDocument",
      edit: "Edit",
      delete: "Delete",
    },
    class: {
      add: "",
      addSibling: "",
      edit: "",
      delete: "delete-item",
    },
    deleteConfirmText: (data) => `是否确认删除"${data?.name ?? ""}"？`,
  },
};

Object.freeze(DEFAULT_CONFIG);

export const PRESETS = {
  default: {
    editable: false,
    useBuiltinCatEditDialog: true,
    showSearch: true,
    title: "类目",
    contextMenu: false,
    showLevel1Tooltip: false,
  },
  simple: {
    editable: false,
    useBuiltinCatEditDialog: false,
    showSearch: false,
    contextMenu: false,
    showLevel1Tooltip: false,
    resizable: false,
    collapsible: false,
  },
  piniaAsset: {
    editable: false,
    useBuiltinCatEditDialog: false,
    autoLoadFromStore: "asset",
    showLevel1Tooltip: true,
    title: "资产类目",
    defaultExpand: false,
    placeholder: "搜索类目",
  },
  piniaModel: {
    editable: false,
    useBuiltinCatEditDialog: false,
    autoLoadFromStore: "model",
    showLevel1Tooltip: true,
    title: "模型类目",
    defaultExpand: false,
    placeholder: "搜索类目",
  },
};

export const helpers = {};

export function mergeConfig({ preset = "default", config = {} } = {}) {
  return merge({}, DEFAULT_CONFIG, PRESETS[preset] || {}, config);
}
