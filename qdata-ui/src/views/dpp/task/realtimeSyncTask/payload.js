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
 * @file payload.js
 * @description 任务业务结构、业务配置快照与执行请求之间的转换入口。
 *
 * 详细版.md 14.2 / 二十章第 6 条：回填只读取保存下来的业务配置, 不反向解析 SeaTunnel 执行配置。
 */
import { createEmptyTask, createEndpoint, DEFAULT_RUN_CONFIG } from './model.js'
import { buildSubmissionPreview } from './payload/taskRequest.js'
import { BASIC_FIELDS, buildBusinessSnapshot, cloneFieldRule } from './payload/businessConfig.js'

export { buildSubmissionPreview, printSubmissionPreview } from './payload/taskRequest.js'
export { buildBusinessSnapshot, readBusinessDetail } from './payload/businessConfig.js'

/**
 * 详情里的端点归一为业务结构
 * @param {Object} raw 接口返回的端点数据
 * @returns {Object} { connectorId, config, fields }
 */
function normalizeEndpoint(raw) {
  if (!raw?.connectorId) return createEndpoint()
  return {
    connectorId: raw.connectorId,
    config: { ...(raw.config || {}) },
    fields: [...(raw.fields || [])],
  }
}

/**
 * 接口详情转任务业务结构: 只做归一化灌回, 数据来自保存的业务配置快照
 * @param {Object} data 业务结构（readBusinessDetail 的返回值或本地草稿）
 * @returns {Object} 任务业务结构
 */
export function parseTaskDetail(data = {}) {
  const task = createEmptyTask()
  const picked = BASIC_FIELDS.reduce((acc, field) => {
    acc[field] = data[field] ?? task[field]
    return acc
  }, {})

  return {
    ...task,
    ...picked,
    schedule: { ...task.schedule, ...(data.schedule || {}) },
    globalParams: (data.globalParams || []).map((item) => ({ ...item })),
    runConfig: { ...DEFAULT_RUN_CONFIG, ...(data.runConfig || {}) },
    source: normalizeEndpoint(data.source),
    sink: normalizeEndpoint(data.sink),
    mappings: (data.mappings || []).map((item) => ({ ...item })),
    fieldRules: (data.fieldRules || []).map(cloneFieldRule),
  }
}

/**
 * 草稿业务预览: 允许只完成前几步，尚无草稿 API 合同，不作为请求体。
 * @param {Object} task 任务业务结构
 * @param {Object} context 项目上下文
 * @returns {Object} 本地草稿业务模型（移除连接凭证）
 */
export function buildDraftPayload(task, context) {
  return buildBusinessSnapshot(task, task.source.config, task.sink.config, context)
}

/**
 * 正式提交请求体: 交给 taskRequest 组装平台任务请求, 内部会一并写入业务配置快照
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目上下文
 * @returns {Object} 后端请求体
 */
export function buildSubmitPayload(task, sourceConfig, sinkConfig, context) {
  return buildSubmissionPreview(task, sourceConfig, sinkConfig, context).request
}
