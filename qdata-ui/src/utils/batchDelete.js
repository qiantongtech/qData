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
 * @file batchDelete.js
 * @description 统一的批量删除：前端状态校验 -> 后端校验接口 -> 二次确认 -> 调删除接口 -> 结果提示。
 *
 * 文案与提示颜色固定，业务页面不用再各写一套 confirm：
 *   二次确认：确认删除符合条件的 N 条记录吗？
 *            不可删除的 M 条记录将保留，不影响本次删除操作。
 *   全部成功：批量删除成功，已成功删除 X 条记录。（绿）
 *   部分成功：批量删除完成，成功删除 X 条，删除失败 Y 条。（绿）
 *   全部失败：批量删除失败，所选记录均未删除，请修改后重试。（黄）
 *            —— 接口有返回业务错误信息时不再弹这条，直接沿用接口返回的文案。
 *
 * @example
 * import { batchDelete } from "@/utils/batchDelete";
 * await batchDelete({
 *   rows: selectedRows.value,
 *   blocked: (row) => !canDeleteTask(row),      // 前端只校验状态，返回 true 表示不可删
 *   checkApi: (ids) => batchDeleteCheck(ids),   // 后端可删性校验，返回 { canDeleteIds } 或 id 数组
 *   remove: (ids) => delDppEtlTask(ids),        // 批量删除接口
 *   onSuccess: () => handleQuery(),
 * });
 *
 * 组件内也可直接 proxy.$batchDelete(...)（已在 plugins/index.js 全局挂载）。
 */

import { h } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

/** 统一文案，业务侧只在单条删除等特殊场景按需覆盖 */
export const BATCH_DELETE_TEXTS = {
  title: "批量删除",
  confirmButtonText: "确认删除",
  cancelButtonText: "取消",
  confirm: (canDeleteCount, cannotDeleteCount) =>
    `确认删除符合条件的 ${canDeleteCount} 条记录吗？\n` +
    `不可删除的 ${cannotDeleteCount} 条记录将保留，不影响本次删除操作。`,
  success: (count) => `批量删除成功，已成功删除 ${count} 条记录。`,
  partial: (successCount, failCount) =>
    `批量删除完成，成功删除 ${successCount} 条，删除失败 ${failCount} 条。`,
  fail: () => "批量删除失败，所选记录均未删除，请修改后重试。",
  empty: "请选择要删除的记录。",
};

const getId = (row) => row && row.id;
const toKeySet = (ids) => new Set((ids || []).map((id) => String(id)));

/**
 * 单条删除文案：与系统 proxy.$modal.confirm 的提示口径保持一致
 * （标题"系统提示"、内容"是否确认删除XXX编号为"ID"的数据项？"、按钮"确定/取消"）
 * @param {string} label 业务对象名称，如"实体模型"
 * @param {string|number} id 记录编号
 */
export function singleDeleteTexts(label, id) {
  return {
    title: "系统提示",
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    confirm: () => `是否确认删除${label}编号为"${id}"的数据项？`,
    success: () => "删除成功",
  };
}

/** 校验接口返回可删 id：支持 id 数组、{ canDeleteIds }、{ cannotDeleteIds }，其余按全部可删处理 */
function pickCanDeleteIds(data, allIds) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data && data.canDeleteIds)) return data.canDeleteIds;
  if (Array.isArray(data && data.cannotDeleteIds)) {
    const cannotSet = toKeySet(data.cannotDeleteIds);
    return allIds.filter((id) => !cannotSet.has(String(id)));
  }
  return allIds;
}

/**
 * 解析删除接口失败时的提示文案。
 * 请求拦截器（utils/request.js）对 500/601/网络异常等已经弹过提示，
 * 这里只判断是否还有业务文案，避免同一件事弹两条。
 * @returns {{ message: string, toasted: boolean }} toasted 表示拦截器已提示过
 */
function resolveFailMessage(error) {
  if (!error) return { message: "", toasted: false };
  if (typeof error === "string") {
    // 非 200 分支 reject('error')：业务文案已由 ElNotification 弹出
    return { message: error === "error" ? "" : error, toasted: true };
  }
  const message = error.msg || error.message || "";
  // 静默白名单接口：拦截器直接 reject(res.data)，没有弹提示，由这边补弹业务文案
  const silent = error.code !== undefined && !error.config;
  return { message: typeof message === "string" ? message : "", toasted: !silent };
}

function confirmDialog(texts, canDeleteCount, cannotDeleteCount, checkData) {
  const content = texts.confirm(canDeleteCount, cannotDeleteCount, checkData);
  return ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, content),
    texts.title,
    {
      confirmButtonText: texts.confirmButtonText,
      cancelButtonText: texts.cancelButtonText,
      type: "warning",
    }
  )
    .then(() => true)
    .catch(() => false);
}

/**
 * 批量删除
 * @param {Object} options
 * @param {Array} options.rows 勾选的行数据
 * @param {Function} [options.blocked] 前端状态校验，返回 true 表示该行不可删
 * @param {Function} [options.checkApi] 后端可删性校验接口，入参为 id 数组
 * @param {Function} options.remove 批量删除接口，入参为可删 id 数组，可返回 data.deletedCount 或 data.failIds
 * @param {Object} [options.texts] 文案覆盖。提供 nothing(checkData) 时，全部不可删直接提示原因
 * @param {Object} [options.loading] ref，执行期间置 true
 * @param {boolean} [options.warnWhenNothing=true] 确认后没有可删除记录时是否提示
 * @param {Function} [options.onSuccess] 有记录删除成功时回调
 * @returns {Promise<{status: string, successCount: number, failCount: number}>}
 *          status: empty 未勾选 | cancel 取消 | nothing 全部不可删 | success | partial | fail
 */
export async function batchDelete(options = {}) {
  const {
    rows = [],
    blocked,
    checkApi,
    remove,
    texts: textOverride,
    loading,
    warnWhenNothing = true,
    onSuccess,
  } = options;

  if (typeof remove !== "function") {
    throw new Error("batchDelete: 未提供 remove 删除接口");
  }

  const texts = { ...BATCH_DELETE_TEXTS, ...(textOverride || {}) };
  const list = (rows || []).filter(Boolean);
  if (!list.length) {
    ElMessage.warning(texts.empty);
    return { status: "empty", successCount: 0, failCount: 0 };
  }

  if (loading) loading.value = true;
  try {
    // 1. 前端只校验状态，不满足的直接算不可删
    let canRows =
      typeof blocked === "function"
        ? list.filter((row) => !blocked(row))
        : list;

    // 2. 后端校验接口再筛一遍
    let checkData;
    if (typeof checkApi === "function" && canRows.length) {
      const ids = canRows.map(getId);
      const res = await checkApi(ids);
      checkData = res?.data;
      const canSet = toKeySet(pickCanDeleteIds(checkData, ids));
      canRows = canRows.filter((row) => canSet.has(String(getId(row))));
    }

    const canDeleteIds = canRows.map(getId);
    const cannotDeleteCount = list.length - canDeleteIds.length;

    if (!canDeleteIds.length && typeof texts.nothing === "function") {
      ElMessage.warning(texts.nothing(checkData));
      return { status: "nothing", successCount: 0, failCount: 0 };
    }

    // 3. 二次确认
    if (!(await confirmDialog(texts, canDeleteIds.length, cannotDeleteCount, checkData))) {
      return { status: "cancel", successCount: 0, failCount: 0 };
    }

    // 4. 一条都不可删，不发请求
    if (!canDeleteIds.length) {
      if (warnWhenNothing) ElMessage.warning(texts.fail());
      return { status: "nothing", successCount: 0, failCount: 0 };
    }

    // 5. 调删除接口，按接口返回的实际结果提示
    try {
      const res = await remove(canDeleteIds);
      const { deletedCount, failIds } = res?.data || {};
      const successCount = deletedCount ?? (canDeleteIds.length - (Array.isArray(failIds) ? failIds.length : 0));
      const failCount = canDeleteIds.length - successCount;
      if (!successCount) {
        ElMessage.warning(texts.fail());
        return { status: "fail", successCount, failCount };
      }
      ElMessage.success(failCount ? texts.partial(successCount, failCount) : texts.success(successCount));
      if (typeof onSuccess === "function") onSuccess();
      return { status: failCount ? "partial" : "success", successCount, failCount };
    } catch (error) {
      // 接口有返回就用接口的文案（拦截器已弹），没返回才补统一的结果提示
      const { message, toasted } = resolveFailMessage(error);
      if (!toasted) ElMessage.warning(message || texts.fail());
      return {
        status: "fail",
        successCount: 0,
        failCount: canDeleteIds.length,
        message,
      };
    }
  } finally {
    if (loading) loading.value = false;
  }
}

export default batchDelete;
