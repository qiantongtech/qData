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

// 实时任务草稿、详情回显和正式提交的统一入口。
import { buildBusinessSnapshot } from './payload/businessConfig.js'
import { buildTaskRequest } from './payload/taskRequest.js'

export { parseTaskDetail } from './payload/businessConfig.js'
export { printSubmissionPreview } from './payload/taskRequest.js'

export function buildDraftPayload(task, context) {
  return buildBusinessSnapshot(task, task.source.config, task.sink.config, context)
}

export function buildDraftSavePayload(task, context) {
  const snapshot = buildDraftPayload(task, context)
  return buildTaskRequest(task, snapshot.source.config, snapshot.sink.config, context, snapshot, true).request
}

export function buildSubmissionPreview(task, sourceConfig, sinkConfig, context = {}) {
  const businessConfig = buildBusinessSnapshot(task, sourceConfig, sinkConfig, context)
  return buildTaskRequest(task, sourceConfig, sinkConfig, context, businessConfig)
}

/**
 * 正式提交请求体: 端点配置取各自 getData() 裁剪后的有效值
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目上下文
 * @returns {Object} 后端请求体
 */
export function buildSubmitPayload(task, sourceConfig, sinkConfig, context) {
  return buildSubmissionPreview(task, sourceConfig, sinkConfig, context).request
}
