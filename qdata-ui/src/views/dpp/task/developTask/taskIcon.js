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
 * @file 数据开发任务图标工具
 * @description 数据开发任务统一使用"数据开发"图标（与作业编辑页 dpp/job/edit 一致）
 */

import dataDevelopmentTaskIcon from "@/assets/modules/da/icons/asset/lineage/DataDevelopmentTask.svg";
import rdsIcon from "@/assets/modules/dpp/icons/developTask/SQL-Generic.svg";
import sparkIcon from "@/assets/common/icons/spark.svg";
import flinkIcon from "@/assets/common/icons/flink.svg";
import shellIcon from "@/assets/common/images/datasource/db/type/img-shell.png";
import pythonIcon from "@/assets/modules/dpp/icons/developTask/python.svg";
import { getDatasourceIcon } from "@/utils/datasource";

// 脚本类型字典值（字典 dpp_script_type）
const SCRIPT_TYPE_SPARK = "4";
const SCRIPT_TYPE_FLINK = "5";
const SCRIPT_TYPE_SHELL = "6";
const SCRIPT_TYPE_PYTHON = "7";

export function isPythonScript(value) {
  return String(value) === SCRIPT_TYPE_PYTHON;
}

// 脚本类型选择器使用 dpp_script_type 字典值，和具体的数据源类型分开。
const scriptTypeIcons = {
  1: rdsIcon,
  2: getDatasourceIcon("Doris"),
  3: getDatasourceIcon("Hive"),
  [SCRIPT_TYPE_SPARK]: sparkIcon,
  [SCRIPT_TYPE_FLINK]: flinkIcon,
  [SCRIPT_TYPE_SHELL]: shellIcon,
  [SCRIPT_TYPE_PYTHON]: pythonIcon,
};

export function getScriptTypeIcon(value) {
  return scriptTypeIcons[value] || getDatasourceIcon(value) || dataDevelopmentTaskIcon;
}

/**
 * 解析任务草稿中的脚本类型
 * @param {string} draftJson 任务草稿 JSON 字符串
 * @returns {string} 脚本类型值（字典 dpp_script_type）
 */
export function getScriptTypeFromDraft(draftJson) {
  if (!draftJson) return "";
  try {
    return String(JSON.parse(draftJson)?.datasourceType || "");
  } catch {
    return "";
  }
}

/**
 * 获取数据开发任务图标
 * @returns {string} 数据开发任务图标 URL
 */
export function getDevelopTaskIcon(task) {
  if (isPythonScript(task?.typaCode)) return pythonIcon;
  return dataDevelopmentTaskIcon;
}

/**
 * 获取任务信息列图标
 * Spark、Flink、Shell 和 Python 展示各自的图标，其余任务按数据源类型展示。
 * @param {Object} [row] 任务行数据
 * @returns {string} 图标 URL
 */
export function getTaskInfoIcon(row = {}) {
  const scriptType = getScriptTypeFromDraft(row.draftJson);
  switch (scriptType) {
    case SCRIPT_TYPE_SPARK:
    case SCRIPT_TYPE_FLINK:
    case SCRIPT_TYPE_SHELL:
    case SCRIPT_TYPE_PYTHON:
      return getScriptTypeIcon(scriptType);
  }
  return getDatasourceIcon(row.datasourceType) || getDevelopTaskIcon();
}
