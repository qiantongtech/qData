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
import { WAREHOUSE_SINK_IDS, DEFAULT_RUN_CONFIG, isDdlSyncEnabled } from '../model.js'
import { getConnectorMetadata, getEndpointAdapter } from './adapterRegistry.js'
import { parseWarehouseInteger, hasValue } from './adapterUtils.js'
import { normalizeMysqlServerId } from '../connectors/shared/cdcAdapter.js'

// 运行配置里的开关项, 其余项按整数校验
const SWITCH_KEYS = ['checkpointEnabled', 'autoRecovery']
const RUN_MINIMUMS = {
  parallelism: 1,
  checkpointTimeout: 1, checkpointInterval: 1,
  maxRestoreTimes: 0, restoreInterval: 1,
}
// 读取/写入并行度留空表示继承全局并行度
const INHERIT_KEYS = ['sourceParallelism', 'sinkParallelism']

/**
 * 按最小值校验并转成整数。
 * @param {String} key 配置键
 * @param {*} value 配置值
 * @param {Number} min 最小值
 * @returns {Number} 整数值
 * @throws {Error} 数值无效
 */
function toInteger(key, value, min) {
  if (!hasValue(value) || typeof value === 'boolean' || !Number.isSafeInteger(Number(value)) || Number(value) < min) throw new Error(`运行配置 ${key} 必须是大于等于 ${min} 的整数`)
  return Number(value)
}

/**
 * 校验运行参数。
 * @param {Object} config 运行配置
 * @returns {Object} 归一化副本
 * @throws {Error} 数值无效
 */
export function validateRunConfig(config = {}) {
  const result = { ...DEFAULT_RUN_CONFIG, ...config }
  SWITCH_KEYS.forEach((key) => {
    result[key] = result[key] === true || result[key] === 'true'
  })
  Object.entries(RUN_MINIMUMS).forEach(([key, min]) => {
    result[key] = toInteger(key, result[key], min)
  })
  // 全局并行度先归一, 未填的端并行度取它的值下发
  INHERIT_KEYS.forEach((key) => {
    result[key] = hasValue(result[key]) ? toInteger(key, result[key], 1) : result.parallelism
  })
  return result
}

/** 返回 MySQL CDC 采集标识数量不足时应提示的并行度字段。 */
export function getServerIdCapacityError(source, config) {
  if (getConnectorMetadata(source.connectorId, 'source')?.connectorType !== 'MySQL-CDC') return null

  const { parallelism = DEFAULT_RUN_CONFIG.parallelism, sourceParallelism } = config
  const field = hasValue(sourceParallelism) ? 'sourceParallelism' : 'parallelism'
  let required
  let idCount
  try {
    required = toInteger(field, field === 'sourceParallelism' ? sourceParallelism : parallelism, 1)
    const [start, end = start] = normalizeMysqlServerId(source.config?.server_id).split('-').map(Number)
    idCount = end - start + 1
  } catch {
    // 采集标识格式和并行度数值由各自的现有校验提示。
    return null
  }

  if (idCount >= required) return null
  return {
    field,
    message: `当并发度为 ${required} 时，server-id（采集标识） 需提供至少 ${required} 个不冲突的 ID（如 136-143），当前可用数量不足。`,
  }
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
 * 页面自定义检查点以秒录入，SeaTunnel 以毫秒接收。
 * @param {Object} runConfig 归一化运行配置
 * @returns {Object} env 追加项
 */
function buildCheckpointEnv(runConfig) {
  if (!runConfig.checkpointEnabled) return {}
  return {
    'checkpoint.interval': runConfig.checkpointInterval * 1000,
    'checkpoint.timeout': runConfig.checkpointTimeout * 1000,
  }
}

// TiDB CDC 使用 TiKV 变更流，事件筛选由转换步骤完成。
function buildTiDbCaptureTransforms(form) {
  if (!form.capture_events?.length) return []
  const rowKinds = { INSERT: ['INSERT'], UPDATE: ['UPDATE_BEFORE', 'UPDATE_AFTER'], DELETE: ['DELETE'] }
  const exclude = Object.keys(rowKinds)
    .filter((event) => !form.capture_events.includes(event))
    .flatMap((event) => rowKinds[event])
  return exclude.length ? [{ connectorType: 'FilterRowKind', config: { exclude_kinds: exclude } }] : []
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
  const sinkConnectorId = task.sink.connectorId
  const ddlSync = isDdlSyncEnabled(sourceForm, getConnectorMetadata(task.source.connectorId, 'source')?.cdc, sinkConnectorId)
  if (ddlSync) {
    const sourceFields = task.source.fields || []
    const sinkFields = task.sink.fields || []
    if (!sourceFields.length || sourceFields.length !== sinkFields.length ||
      sourceFields.some(({ name }, index) => mapper[name] !== name || sinkFields[index].name !== name) ||
      task.fieldRules?.length) {
      throw new Error('同步表结构变更要求两端字段名称和顺序一致、全部一一映射，且没有字段处理规则')
    }
  }
  const buildEndpoint = (direction, form) => {
    const endpoint = task[direction]
    const context = {
      taskId: task.id,
      sinkConnectorId,
      captureEvents: sourceForm.capture_events,
      fields: (endpoint.fields || []).filter((field) => direction === 'source' || Object.values(mapper).includes(field.name)), sourceFieldNames,
      pending: (key, value, reason) => pending.push({ path: `${direction}.${key}`, value, reason }),
    }
    if (!form.datasourceId) throw new Error(direction === 'source' ? '请选择输入数据源' : '请选择输出数据源')
    const result = getEndpointAdapter(endpoint.connectorId, direction)(form, context)
    const parallelism = runConfig[`${direction}Parallelism`]
    if (parallelism !== runConfig.parallelism) result.config.parallelism = parallelism
    return result
  }
  const source = buildEndpoint('source', sourceForm)
  const isCdc = source.connectorType.endsWith('-CDC')
  const env = {
    parallelism: runConfig.parallelism,
    'job.name': task.name,
    ...buildCheckpointEnv(runConfig),
    'job.retry.times': runConfig.autoRecovery ? runConfig.maxRestoreTimes : 0,
  }
  if (runConfig.autoRecovery) env['job.retry.interval.seconds'] = runConfig.restoreInterval
  if (WAREHOUSE_SINK_IDS.includes(task.sink.connectorId) && hasValue(sinkForm.flush_interval)) {
    env['sink.flush.interval'] = parseWarehouseInteger(sinkForm.flush_interval, '定时刷新间隔')
  }
  if (isCdc && hasValue(sourceForm.read_limit)) {
    env['read_limit.rows_per_second'] = toInteger('读取限速', sourceForm.read_limit, 0)
  }
  const taskParams = {
    executionMode: 'STREAMING',
    env,
    source,
    transforms: [
      ...(source.connectorType === 'TiDB-CDC' ? buildTiDbCaptureTransforms(sourceForm) : []),
      ...(!ddlSync && Object.keys(mapper).length ? [{ connectorType: 'FieldMapper', config: { field_mapper: mapper } }] : []),
      ...buildFieldRuleTransforms(task, mapper),
    ],
    sink: buildEndpoint('sink', sinkForm),
    localParams: buildLocalParams(task.globalParams || [], pending),
  }
  return { taskParams, runConfig, pending }
}

