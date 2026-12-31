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
 * @file batchEnable.js
 * @description 统一的批量启用 / 批量禁用：过滤已是目标状态的行 -> 二次确认 -> 逐条调状态接口 -> 结果提示。
 *
 * 状态接口是单条的（/dm/model/updateStatus/{id}/{status}），这里按顺序逐条调用，
 * 单条失败（如禁用时被其他模型依赖）由请求拦截器弹出具体原因，不中断其余行。
 *
 * @example
 * import { batchEnable, batchDisable } from "@/utils/batchEnable";
 * await batchEnable({
 *   rows: selectedRows.value,
 *   update: (row) => updateDmModelStatus(row.id, "1"),
 *   entityName: "维度逻辑表",
 *   loading: batchUpdating,
 *   loadingIds: statusLoadingIds,
 *   onDone: () => handleQuery(),
 * });
 */

import { ElMessage, ElMessageBox } from "element-plus";

/** 兼容 boolean 与 "1"/"0" 两种状态值 */
export function isStatusEnabled(row) {
  return row?.status === true || String(row?.status) === "1";
}

function updateIds(idsRef, ids, add) {
  if (!idsRef) return;
  const next = new Set(idsRef.value);
  ids.forEach((id) => (add ? next.add(id) : next.delete(id)));
  idsRef.value = next;
}

/**
 * 批量修改启用状态
 * @param {boolean} enable true 启用 / false 禁用
 * @param {Object} options
 * @param {Array} options.rows 勾选的行数据
 * @param {Function} options.update 单条状态接口，入参为行数据
 * @param {Function} [options.isEnabled] 判断行是否已启用，默认 isStatusEnabled
 * @param {string} [options.entityName] 提示文案中的对象名称，如“维度逻辑表”
 * @param {Object} [options.loading] ref<boolean>，执行期间置 true
 * @param {string} [options.unit] 数量单位，默认“张”，指标类可传“个”
 * @param {string} [options.action] 操作名称覆盖，如“启用调度”，默认“启用”/“禁用”
 * @param {string} [options.doneState] 目标状态名称覆盖，如“开启调度”，用于“已xx的将跳过”，默认同 action
 * @param {Function} [options.blocked] 返回 true 表示该行当前不可切换（如运行中、调度中），跳过不处理
 * @param {string} [options.blockedReason] 不可切换的原因，用于提示文案，如“调度中”
 * @param {Function} [options.getId] 写入 loadingIds 的行标识，默认 row.id
 * @param {Object} [options.loadingIds] ref<Set>，执行期间包含正在处理的行 id
 * @param {boolean} [options.showResultCounts] 始终显示成功、失败数量
 * @param {Function} [options.onDone] 有记录成功时回调（通常用于刷新列表）
 * @returns {Promise<{status: string, successCount: number, failCount: number}>}
 *          status: empty 无可处理 | cancel 取消 | success | partial | fail
 */
async function batchSetStatus(enable, options = {}) {
  const {
    rows = [],
    update,
    isEnabled = isStatusEnabled,
    entityName = "记录",
    unit = "张",
    action: actionOverride,
    doneState: doneStateOverride,
    blocked,
    blockedReason = "当前状态不允许",
    getId = (row) => row.id,
    loading,
    loadingIds,
    showResultCounts = false,
    onDone,
  } = options;

  if (typeof update !== "function") {
    throw new Error("batchSetStatus: 未提供 update 状态接口");
  }

  const action = actionOverride || (enable ? "启用" : "禁用");
  const doneState = doneStateOverride || action;
  const list = (rows || []).filter(Boolean);
  const candidates = list.filter((row) => isEnabled(row) !== enable);
  const targets =
    typeof blocked === "function"
      ? candidates.filter((row) => !blocked(row))
      : candidates;
  const skipped = list.length - candidates.length;
  const blockedCount = candidates.length - targets.length;
  if (!targets.length) {
    ElMessage.warning(
      blockedCount
        ? `所选${entityName}中没有可${action}的记录（${blockedCount} ${unit}${blockedReason}，不可${action}）`
        : `所选${entityName}均已${doneState}`
    );
    return { status: "empty", successCount: 0, failCount: 0 };
  }

  const confirmed = await ElMessageBox.confirm(
    (actionOverride
      ? `确认为所选的 ${targets.length} ${unit}${entityName}${action}吗？`
      : `确认${action}所选的 ${targets.length} ${unit}${enable ? "未启用" : "已启用"}${entityName}吗？`) +
      (skipped ? `已${doneState}的 ${skipped} ${unit}将自动跳过。` : "") +
      (blockedCount
        ? `${blockedReason}的 ${blockedCount} ${unit}不可${action}，将自动跳过。`
        : ""),
    `批量${action}`,
    { type: "warning", confirmButtonText: action, cancelButtonText: "取消" }
  ).then(
    () => true,
    () => false
  );
  if (!confirmed) return { status: "cancel", successCount: 0, failCount: 0 };

  const targetIds = targets.map(getId);
  if (loading) loading.value = true;
  updateIds(loadingIds, targetIds, true);
  let successCount = 0;
  try {
    for (const row of targets) {
      try {
        await update(row);
        successCount++;
      } catch {
        // 请求拦截器已提示具体错误，继续处理其余选中的行。
      } finally {
        updateIds(loadingIds, [getId(row)], false);
      }
    }
  } finally {
    updateIds(loadingIds, targetIds, false);
    if (loading) loading.value = false;
  }

  const failCount = targets.length - successCount;
  if (successCount && typeof onDone === "function") await onDone();
  const counts = `成功${action} ${successCount} ${unit}，失败 ${failCount} ${unit}`;
  if (!failCount) {
    ElMessage.success(showResultCounts ? counts : `已${action} ${successCount} ${unit}${entityName}`);
    return { status: "success", successCount, failCount };
  }
  if (successCount) {
    ElMessage.warning(showResultCounts ? counts : `${action}成功 ${successCount} ${unit}，失败 ${failCount} ${unit}`);
    return { status: "partial", successCount, failCount };
  }
  ElMessage.warning(showResultCounts ? counts : `批量${action}失败，所选${entityName}均未${action}`);
  return { status: "fail", successCount, failCount };
}

/** 批量启用，参数见 batchSetStatus */
export const batchEnable = (options) => batchSetStatus(true, options);

/** 批量禁用，参数见 batchSetStatus */
export const batchDisable = (options) => batchSetStatus(false, options);
