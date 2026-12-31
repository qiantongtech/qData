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
 * @file taskParams.js
 * @description 公共执行参数、字段映射及待确认项组装。
 */
import { buildFieldRuleTransforms } from './fieldRules.js'
import { DEFAULT_RUN_CONFIG } from '../model.js'
import { getEndpointAdapter } from './adapterRegistry.js'
import { hasValue } from './adapterUtils.js'

// 表级失败处理是字符串枚举, 检查点/自动恢复是布尔开关, 均不参与数值校验
const NON_NUMERIC_RUN_KEYS = ['tableFailStrategy', 'checkpointEnabled', 'autoRestore']

/**
 * 校验运行参数。
 * @param {Object} config 运行配置
 * @returns {Object} 数字化副本
 * @throws {Error} 数值无效
 */
export function validateRunConfig(config = {}) {
  const result = { ...DEFAULT_RUN_CONFIG, ...config }
  if (!['stop', 'continue'].includes(result.tableFailStrategy)) throw new Error('请选择有效的表级失败处理策略')
  Object.entries(result).forEach(([key, value]) => {
    if (NON_NUMERIC_RUN_KEYS.includes(key)) return
    const min = key.toLowerCase().includes('parallelism') ? 1 : ['cpuQuota', 'maxMemory', 'delayExecTime'].includes(key) ? -1 : 0
    if (!hasValue(value) || typeof value === 'boolean' || !String(value).trim() || !Number.isSafeInteger(Number(value)) || Number(value) < min) throw new Error(`运行配置 ${key} 必须是大于等于 ${min} 的整数`)
    result[key] = Number(value)
  })
  return result
}

/**
 * 解析 ID 映射，FieldMapper 不支持一源多目标或重复目标。
 * @param {Object} task 任务
 * @returns {Object} 名称映射与依赖字段
 * @throws {Error} 映射失效或冲突
 */
function buildFieldMapping(task) {
  const sourceFields = task.source.fields || []
  const sinkFields = task.sink.fields || []
  const mapper = Object.create(null)
  const targets = new Set()
  for (const mapping of task.mappings || []) {
    const source = sourceFields.find((field) => field.id === mapping.sourceFieldId)
    const sink = sinkFields.find((field) => field.id === mapping.sinkFieldId)
    if (!source?.name || !sink?.name) throw new Error('字段映射已失效，请重新配置')
    if (Object.hasOwn(mapper, source.name) || targets.has(sink.name)) throw new Error('FieldMapper 要求输入和输出字段一一对应，请移除重复映射')
    mapper[source.name] = sink.name
    targets.add(sink.name)
  }
  const dependencies = (task.fieldRules || []).map((rule) => sourceFields.find((field) => field.id === rule.field)?.name).filter(Boolean)
  return { mapper, sourceFieldNames: [...new Set([...Object.keys(mapper), ...dependencies])] }
}

/**
 * 构建启用的局部参数，增量策略单独报告。
 * @param {Array} params 页面参数
 * @param {Array} pending 待确认列表
 * @returns {Array} localParams
 * @throws {Error} 参数名缺失或重复
 */
function buildLocalParams(params, pending) {
  const names = new Set()
  return params.filter((item) => item.enabled !== false).map((item) => {
    const prop = String(item.name || '').trim()
    if (!prop || names.has(prop)) throw new Error('全局参数名称不能为空或重复')
    names.add(prop)
    if (item.type === 'id' || item.resetMethod || item.targetField) pending.push({ path: `globalParams.${prop}`, value: { type: item.type, resetMethod: item.resetMethod, targetField: item.targetField }, reason: '仅封装当前值，增量位点更新策略待后端定义' })
    return { prop, direct: 'IN', type: item.dataType || 'VARCHAR', value: item.value ?? '' }
  })
}

/**
 * 构建引擎参数及诊断。
 * @param {Object} task 任务
 * @param {Object} sourceForm 输入配置
 * @param {Object} sinkForm 输出配置
 * @returns {Object} taskParams、runConfig、pending
 */
export function buildTaskParams(task, sourceForm, sinkForm) {
  const pending = []
  const runConfig = validateRunConfig(task.runConfig)
  const { mapper, sourceFieldNames } = buildFieldMapping(task)
  const buildEndpoint = (direction, form) => {
    const endpoint = task[direction]
    const context = {
      fields: (endpoint.fields || []).filter((field) => direction === 'source' || Object.values(mapper).includes(field.name)), sourceFieldNames,
      pending: (key, value, reason) => pending.push({ path: `${direction}.${key}`, value, reason }),
    }
    return getEndpointAdapter(endpoint.connectorId, direction)(form, context)
  }
  const taskParams = {
    executionMode: 'BATCH',
    env: { parallelism: runConfig.parallelism, 'job.name': task.name },
    source: buildEndpoint('source', sourceForm),
    transforms: [...(Object.keys(mapper).length ? [{ connectorType: 'FieldMapper', config: { field_mapper: mapper } }] : []), ...buildFieldRuleTransforms(task, mapper)],
    sink: buildEndpoint('sink', sinkForm),
    localParams: buildLocalParams(task.globalParams || [], pending),
  }
  return { taskParams, runConfig, pending }
}

