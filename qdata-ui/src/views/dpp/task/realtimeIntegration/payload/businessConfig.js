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

// 业务快照用于草稿和详情回显，保存时移除连接凭证。
import { createEmptyTask, createEndpoint, DEFAULT_RUN_CONFIG } from '../model.js'

const BASIC_FIELDS = [
  'id',
  'code',
  'projectId',
  'projectCode',
  'executionType',
  'remark',
  'nodeId',
  'nodeCode',
  'nodeVersion',
  'catCode',
  'name',
  'description',
  'personCharge',
  'contactNumber',
  'releaseState',
  'executionMode',
]

/**
 * 而责任人树按数字 userId 严格匹配, 不转换会导致下拉回显空白。
 * @param {*} value 责任人 id
 * @returns {*} 数字 id 或原值
 */
function toUserId(value) {
  if (value === null || value === undefined || value === '') return value
  const num = Number(value)
  return Number.isNaN(num) ? value : num
}

/**
 * 详情里的端点归一为业务结构
 * @param {Object} raw 接口返回的端点数据
 * @param {String} draftType 详情 draftJson 的 originType/targetType, 数据源下拉接口按它精确筛选
 * @returns {Object} { connectorId, config, fields }
 */
function normalizeEndpoint(raw, draftType) {
  if (!raw?.connectorId) return createEndpoint()
  return {
    connectorId: raw.connectorId,
    // draftJson 的类型为权威值, 回写 config.datasourceType 供端点表单按单值筛选;
    // 老任务没有该摘要时保留快照里的原值
    config: { ...(raw.config || {}), ...(draftType ? { datasourceType: draftType } : {}) },
    fields: [...(raw.fields || [])],
  }
}

/**
 * 接口详情转任务业务结构; 回填数据来自保存的业务配置, 不从生成的执行配置反向解析
 * @param {Object} data 接口返回的任务详情
 * @returns {Object} 任务业务结构
 */
export function parseTaskDetail(data = {}) {
  const task = createEmptyTask()
  const isDraft = String(data.status) === '-1'
  const definitions = typeof data.taskDefinitionList === 'string' ? JSON.parse(data.taskDefinitionList) : data.taskDefinitionList
  const node = definitions?.find(item => item.componentType === 'REAL_TIME_DB_SYNC') || definitions?.find(item => item.taskType === 'SEATUNNEL')
  const params = typeof node?.taskParams === 'string' ? JSON.parse(node.taskParams) : node?.taskParams
  let snapshot = typeof params?.businessConfig === 'string' ? JSON.parse(params.businessConfig) : params?.businessConfig
  // draftJson 的 originType/targetType 是数据链路两侧的平台数据源类型, 数据源连接下拉接口按它传参
  // 历史摘要损坏不应阻断详情解析, 类型取不到时端点表单按空范围不发起下拉请求
  let draft = null
  try {
    draft = data.draftJson
      ? (typeof data.draftJson === 'string' ? JSON.parse(data.draftJson) : data.draftJson)
      : null
  } catch (e) {
    console.error('实时任务 draftJson 解析失败', e)
  }
  if (!snapshot && isDraft) {
    snapshot = draft?.businessConfig
  }
  data = {
    ...snapshot,
    ...data,
    personCharge: isDraft ? snapshot?.personCharge ?? data.personCharge : data.personCharge ?? snapshot?.personCharge,
    contactNumber: isDraft ? snapshot?.contactNumber ?? data.contactNumber : data.contactNumber ?? snapshot?.contactNumber,
    releaseState: isDraft ? snapshot?.releaseState ?? '0' : data.status ?? data.releaseState ?? snapshot?.releaseState,
    executionMode: data.runMode == null ? data.executionMode ?? snapshot?.executionMode : data.runMode === '1' ? 'CRON' : 'MANUAL',
    schedule: {
      ...snapshot?.schedule,
      ...data.schedule,
      cronExpression: data.crontab ?? data.schedule?.cronExpression ?? snapshot?.schedule?.cronExpression ?? '',
    },
    nodeId: node?.id ?? data.nodeId ?? snapshot?.nodeId,
    nodeCode: node?.code ?? data.nodeCode ?? snapshot?.nodeCode,
    nodeVersion: node?.version ?? data.nodeVersion ?? snapshot?.nodeVersion,
  }
  data.personCharge = toUserId(data.personCharge)
  const picked = BASIC_FIELDS.reduce((acc, field) => {
    acc[field] = data[field] ?? task[field]
    return acc
  }, {})

  return {
    ...task,
    ...picked,
    originType: draft?.originType || '',
    targetType: draft?.targetType || '',
    schedule: { ...task.schedule, ...(data.schedule || {}) },
    globalParams: (data.globalParams || []).map((item) => ({ ...item })),
    runConfig: { ...DEFAULT_RUN_CONFIG, ...(data.runConfig || {}) },
    source: normalizeEndpoint(data.source, draft?.originType),
    sink: normalizeEndpoint(data.sink, draft?.targetType),
    mappings: (data.mappings || []).map((item) => ({ ...item })),
    fieldRules: (data.fieldRules || []).map(cloneFieldRule),
  }
}

/**
 * 深拷贝一条字段处理规则: 规则参数是按类型自由组合的对象, 不能与接口数据共用引用
 * @param {Object} rule 规则
 * @returns {Object} 独立的规则对象
 */
function cloneFieldRule(rule) {
  return JSON.parse(JSON.stringify(rule))
}

/**
 * 组装用于向导回显的业务配置
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置, 草稿态传任务里已保存的原始配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目上下文 { projectId, projectCode }
 * @returns {Object} 业务配置
 */
function assemble(task, sourceConfig, sinkConfig, context = {}) {
  return {
    ...BASIC_FIELDS.reduce((acc, field) => {
      acc[field] = task[field]
      return acc
    }, {}),
    schedule: { ...task.schedule },
    globalParams: task.globalParams.map((item) => ({ ...item })),
    runConfig: { ...task.runConfig },
    source: {
      connectorId: task.source.connectorId,
      config: { ...sourceConfig },
      fields: task.source.fields.map((item) => ({ ...item })),
    },
    sink: {
      connectorId: task.sink.connectorId,
      config: { ...sinkConfig },
      fields: task.sink.fields.map((item) => ({ ...item })),
    },
    mappings: task.mappings.map((item) => ({ ...item })),
    fieldRules: task.fieldRules.map(cloneFieldRule),
    projectId: context.projectId,
    projectCode: context.projectCode,
  }
}

/**
 * 构建可回显的业务快照，移除数据源连接凭证。
 */
export function buildBusinessSnapshot(task, sourceConfig, sinkConfig, context) {
  const draft = assemble(task, sourceConfig, sinkConfig, context)
  delete draft.source.config.datasourceConfig
  delete draft.sink.config.datasourceConfig
  return draft
}
