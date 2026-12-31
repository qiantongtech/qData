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
 * @file batchAction.js
 * @description 统一的批量运行控制（批量停止 / 批量重跑等）：按条件过滤 -> 可选去重 -> 二次确认 -> 逐条调接口 -> 结果提示。
 *
 * 运行控制接口都是单条的，这里按顺序逐条调用，单条失败不中断其余行。
 * 接口返回 { code } 且 code 不为 200 视为失败（与行内操作同一口径），失败原因汇总后提示。
 *
 * @example
 * import { batchAction } from "@/utils/batchAction";
 * await batchAction({
 *   rows: selectedRows.value,
 *   action: "停止",
 *   canRun: (row) => isStoppableStatus(syncRunStatus(row)),
 *   skipReason: "非运行中",
 *   run: (row) => stopDBSyncTask(row.id),
 *   loading: batchRunning,
 *   onDone: () => handleQuery(),
 * });
 */

import { h } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

/**
 * @param {Object} options
 * @param {Array} options.rows 勾选的行数据
 * @param {string} options.action 操作名称，如“停止”“重跑”
 * @param {Function} options.run 单条接口，入参为行数据
 * @param {Function} [options.canRun] 返回 true 表示该行可操作，其余跳过
 * @param {string} [options.skipReason] 跳过原因，用于提示文案
 * @param {Function} [options.dedupeBy] 去重键，同键只处理第一条（如重跑按 taskId 去重，避免同一任务重复启动）
 * @param {string} [options.dedupeTip] 去重说明，追加在确认文案中
 * @param {string} [options.warning] 操作影响说明，追加在确认文案末尾
 * @param {string} [options.entityName] 对象名称，默认“实例”
 * @param {Function} [options.translate] 业务页批量操作文案翻译函数
 * @param {Object} [options.loading] ref<boolean>，执行期间置 true
 * @param {Function} [options.onDone] 有记录成功时回调（通常用于刷新列表）
 * @returns {Promise<{status: string, successCount: number, failCount: number}>}
 */
export async function batchAction(options = {}) {
  const {
    rows = [],
    action,
    run,
    canRun,
    skipReason = "当前状态不支持",
    dedupeBy,
    dedupeTip = "",
    warning = "",
    entityName = "实例",
    translate,
    loading,
    onDone,
  } = options;

  if (typeof run !== "function") {
    throw new Error("batchAction: 未提供 run 接口");
  }

  const list = (rows || []).filter(Boolean);
  let targets =
    typeof canRun === "function" ? list.filter((row) => canRun(row)) : list;
  const skipped = list.length - targets.length;
  let duplicated = 0;
  if (typeof dedupeBy === "function") {
    const seen = new Set();
    targets = targets.filter((row) => {
      const key = String(dedupeBy(row));
      if (seen.has(key)) return false;
      seen.add(key);
      return true;
    });
    duplicated = list.length - skipped - targets.length;
  }

  const text = (key, fallback, params) =>
    translate ? translate(key, { action, entity: entityName, ...params }) : fallback;
  if (!targets.length) {
    ElMessage.warning(text("empty", `所选${entityName}中没有可${action}的记录（${skipReason}）`, { reason: skipReason }));
    return { status: "empty", successCount: 0, failCount: 0 };
  }

  const lines = [text("ask", `确认${action}所选的 ${targets.length} 个${entityName}吗？`, { count: targets.length })];
  if (skipped) lines.push(text("skipped", `${skipReason}的 ${skipped} 个将自动跳过。`, { count: skipped, reason: skipReason }));
  if (duplicated) lines.push(`${dedupeTip || "重复的"} ${duplicated} 个已合并。`);
  if (warning) lines.push(warning);
  const confirmed = await ElMessageBox.confirm(
    h("p", { style: "white-space: pre-wrap; margin: 0;" }, lines.join("\n")),
    text("title", `批量${action}`),
    {
      type: "warning",
      confirmButtonText: text("confirm", `确认${action}`),
      cancelButtonText: text("cancel", "取消"),
      customClass: "qt-confirm-message-box",
    }
  ).then(
    () => true,
    () => false
  );
  if (!confirmed) return { status: "cancel", successCount: 0, failCount: 0 };

  if (loading) loading.value = true;
  let successCount = 0;
  const failMessages = [];
  try {
    for (const row of targets) {
      try {
        const res = await run(row);
        if (res && res.code !== undefined && Number(res.code) !== 200) {
          if (res.msg) failMessages.push(res.msg);
        } else {
          successCount++;
        }
      } catch {
        // 请求拦截器已提示具体错误，继续处理其余行。
      }
    }
  } finally {
    if (loading) loading.value = false;
  }

  const failCount = targets.length - successCount;
  if (successCount && typeof onDone === "function") await onDone();
  const reason = failMessages.length ? `（${[...new Set(failMessages)].join("；")}）` : "";
  if (!failCount) {
    ElMessage.success(text("done", `已${action} ${successCount} 个${entityName}`, { count: successCount }));
    return { status: "success", successCount, failCount };
  }
  if (successCount) {
    ElMessage.warning(text("partial", `${action}成功 ${successCount} 个，失败 ${failCount} 个${reason}`, { count: successCount, failed: failCount, reason }));
    return { status: "partial", successCount, failCount };
  }
  ElMessage.warning(text("failed", `批量${action}失败，所选${entityName}均未${action}${reason}`, { reason }));
  return { status: "fail", successCount, failCount };
}
