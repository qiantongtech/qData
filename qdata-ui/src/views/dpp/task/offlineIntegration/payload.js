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
import { BASIC_FIELDS, cloneFieldRule } from './payload/businessConfig.js'
import { readBusinessDetail } from './payload/businessConfig.js'
import { CONNECTOR_TYPE_NAMES, getConnectorTypeName } from './payload/adapterRegistry.js'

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
 * 暂存请求：允许只完成前几步，不转换或校验引擎执行参数。
 * @param {Object} task 任务业务结构
 * @param {Object} context 项目上下文
 * @returns {Object} 本地草稿业务模型（移除连接凭证）
 */
export function buildDraftPayload(task, context) {
  return buildSubmissionPreview(task, task.source.config, task.sink.config, context, true).request
}

/** 后端主表字段与调度信息优先，节点业务快照恢复步骤配置。 */
export function normalizeBackendDetail(data) {
  const business = readBusinessDetail(data)
  let draft = {}
  try { draft = typeof data.draftJson === 'string' ? JSON.parse(data.draftJson) : data.draftJson || {} } catch { /* 历史摘要损坏不影响基础信息 */ }
  // 反查连接器标识: 草稿里存的是平台数据源类型(如 Oracle11), 需匹配连接器声明的全部类型,
  // 而不是只比对每个连接器的首个类型, 否则多类型连接器(Oracle/SQL Server)会反查失败
  const endpoint = (type) => ({
    connectorId: Object.keys(CONNECTOR_TYPE_NAMES).find((id) => getConnectorTypeName(id, type).toLowerCase() === String(type).toLowerCase()) || '',
    config: { datasourceType: type }, fields: [],
  })
  const result = { ...(business || { source: endpoint(draft.originType), sink: endpoint(draft.targetType) }) }
  // draftJson 的 originType/targetType 是链路两侧的平台数据源类型, 数据源连接下拉接口按它传参;
  // 有业务快照时也以它为准, 避免快照里的类型与摘要不一致导致下拉筛错
  const applyDraftType = (side, type) =>
    side && type ? { ...side, config: { ...(side.config || {}), datasourceType: type } } : side
  result.source = applyDraftType(result.source, draft.originType)
  result.sink = applyDraftType(result.sink, draft.targetType)
  const definitions = typeof data.taskDefinitionList === 'string' ? JSON.parse(data.taskDefinitionList || '[]') : data.taskDefinitionList
  const nodes = Array.isArray(definitions) ? definitions : []
  const node = nodes.find((item) => item.componentType === 'OFFLINE_DB_SYNC') || nodes.find((item) => item.taskType === 'SEATUNNEL') || nodes[0]
  if (node) Object.assign(result, { nodeId: node.id, nodeCode: node.code, nodeVersion: node.version })
  for (const key of ['id', 'code', 'projectId', 'projectCode', 'catCode', 'name', 'description', 'personCharge', 'contactNumber', 'executionType', 'remark']) {
    if (data[key] != null) result[key] = data[key]
  }
  if (result.personCharge !== '' && result.personCharge != null) result.personCharge = Number(result.personCharge)
  if (data.runMode != null) result.executionMode = String(data.runMode) === '1' ? 'CRON' : 'MANUAL'
  result.releaseState = String(data.schedulerState ?? business?.releaseState ?? '0')
  result.schedule = { ...business?.schedule, ...(data.crontab != null ? { cronExpression: data.crontab } : {}) }
  return { task: parseTaskDetail(result), hasSnapshot: !!business }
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
