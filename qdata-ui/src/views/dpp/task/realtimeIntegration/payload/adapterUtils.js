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
 * @file adapterUtils.js
 * @description 参数适配公共工具：类型转换、白名单、高级参数及未转换项收集。
 */

import {
  DORIS_BUFFER_SIZE_MAX,
  DORIS_BUFFER_SIZE_MIN,
  DORIS_BUFFER_SIZE_STEP,
  DORIS_TABLE_MODEL_OPTIONS,
  getWarehouseAdvancedOptions,
  getWarehouseAdvancedRows,
  getWarehouseDefaults,
  hasUpdateOrDelete,
  validateRealtimeWarehouseWriteMode,
} from '../model.js'
import { buildRealtimeDorisCreateTemplate, getDorisCreateKeys } from '../connectors/doris/ddl.js'
import { toStarRocksCreateOptions } from '../connectors/starrocks/ddl.js'
import { buildStarRocksCreateTemplate, validateStarRocksCreateOptions } from '@/utils/dpp/task/starrocksCreateTemplate.js'
import { qualifyTableSelection } from '../../offlineIntegration/payload/adapterUtils.js'

/**
 * 判断是否具有有效值，保留 0 和 false。
 * @param {*} value 值
 * @returns {boolean} 是否有值
 */
export function hasValue(value) {
  return value !== undefined && value !== null && value !== ''
}

/**
 * 转换明确声明的参数类型。
 * @param {*} value 值
 * @param {string} type 类型
 * @param {string} key 参数名
 * @returns {*} 转换结果
 * @throws {Error} 参数类型不合法
 */
export function convertValue(value, type, key) {
  if (type === 'number') {
    if (typeof value === 'boolean' || !String(value).trim() || !Number.isFinite(Number(value))) throw new Error(`${key} 必须是数字`)
    return Number(value)
  }
  if (type === 'boolean') {
    if (value === true || value === 'true') return true
    if (value === false || value === 'false') return false
    throw new Error(`${key} 必须是 true 或 false`)
  }
  if (type === 'object' || type === 'array') {
    let parsed
    try { parsed = typeof value === 'string' ? JSON.parse(value) : value } catch { throw new Error(`${key} 必须是有效 JSON`) }
    if (!parsed || (type === 'array' ? !Array.isArray(parsed) : typeof parsed !== 'object' || Array.isArray(parsed))) throw new Error(`${key} 必须是 ${type}`)
    return JSON.parse(JSON.stringify(parsed))
  }
  return String(value)
}

/**
 * 按映射表取插件参数。
 * @param {Object} form 表单
 * @param {Object} mappings 字段映射
 * @returns {Object} 插件配置
 */
export function mapConfig(form, mappings) {
  return Object.fromEntries(Object.entries(mappings).filter(([key]) => hasValue(form[key])).map(([key, [target, type]]) => [target, convertValue(form[key], type, target)]))
}

/**
 * 高级参数保留原键名，统一写入 properties；已声明参数转换类型，其余保留原值。
 * @param {Object} base 基础参数
 * @param {Array} rows 高级参数
 * @param {Object} types 类型声明
 * @returns {Object} 新配置
 * @throws {Error} 参数重名或类型错误
 */
export function mergeAdvanced(base, rows = [], types = {}) {
  const properties = Object.create(null)
  const seen = new Set()
  rows.forEach((row) => {
    const name = String(row.name || '').trim()
    if (!name && !hasValue(row.value)) return
    if (!name) throw new Error('高级参数名称不能为空')
    if (seen.has(name)) throw new Error(`高级参数重复：${name}`)
    seen.add(name)
    if (!hasValue(row.value)) return
    properties[name] = Object.hasOwn(types, name) ? convertValue(row.value, types[name], name) : row.value
  })
  return { ...base, properties: { ...properties } }
}

/**
 * 记录未参与转换的非空表单字段。
 * @param {Object} form 表单
 * @param {Array} consumed 已处理字段
 * @param {Object} context 收集器
 */
export function collectUnmapped(form, consumed, context) {
  const common = ['datasourceId', 'datasourceName', 'datasourceType', 'datasourceConfig', 'advancedConfig']
  const accepted = new Set([...common, ...consumed])
  Object.entries(form).forEach(([key, value]) => {
    if (accepted.has(key) || !hasValue(value) || (Array.isArray(value) && !value.length)) return
    context.pending(key, value, '当前参数合同尚未建立映射，保留供后续调整')
  })
}

/**
 * 构建端点公共结构，连接凭证由平台数据源 ID 解析。
 * @param {string} connectorType 插件名
 * @param {Object} form 表单
 * @param {Object} config 插件配置
 * @returns {Object} 端点
 */
export function createEndpointParams(connectorType, form, config) {
  return { connectorType, datasourceId: form.datasourceId ?? null, datasourceConfig: {}, config }
}

/**
 * 构建库表选项。
 * @param {Object} form 表单
 * @param {string} direction 方向
 * @returns {Object} 库表数组
 */
export function buildTableOptions(form, direction) {
  const tables = direction === 'source' ? form.tables || [] : [form.target_table_mode === 'new' ? form.target_table_name : form.target_table]
  // database 可能是「库.模式」组合值, 取库名统一回到 database_scope.dbName
  const database = form.database_scope?.dbName || form.database
  return { databases: hasValue(database) ? [database] : [], tables: tables.filter(hasValue) }
}

const WAREHOUSE_INT_MAX = 2147483647

/**
 * 校验普通和高级区的整数值。
 * @param {*} value 参数值。
 * @param {string} label 字段名。
 * @param {number} min 最小值。
 * @param {number} max 最大值。
 * @returns {number} 整数参数。
 * @throws {Error} 值不合法。
 */
export function parseWarehouseInteger(value, label, min = 1, max = WAREHOUSE_INT_MAX) {
  const number = convertValue(value, 'number', label)
  if (!Number.isSafeInteger(number) || number < min || number > max) {
    throw new Error(`${label}必须是 ${min} 至 ${max} 之间的整数`)
  }
  return number
}

/**
 * 写入缓存大小按 MB 配置, 提交时换算成 Byte。
 * @param {*} value 缓存大小(MB)。
 * @returns {number} 缓存大小(Byte)。
 * @throws {Error} 值不合法。
 */
export function parseWarehouseBufferMB(value) {
  const number = convertValue(value, 'number', '写入缓存大小')
  const min = DORIS_BUFFER_SIZE_MIN
  const max = DORIS_BUFFER_SIZE_MAX
  const step = DORIS_BUFFER_SIZE_STEP
  if (!Number.isFinite(number) || number < min || number > max || !Number.isInteger(number / step)) {
    throw new Error(`写入缓存大小必须在 ${min} 至 ${max} MB 之间，且以 ${step} MB 为步长`)
  }
  return Math.round(number * 1024 * 1024)
}

/**
 * 将原生高级参数写入 Sink 配置。
 * @param {string} type 连接器类型。
 * @param {Object} form 表单配置。
 * @param {Object} config SeaTunnel 配置。
 * @param {Object} streamLoad Stream Load 属性。
 * @throws {Error} 高级参数不合法。
 */
function applyAdvancedOptions(type, form, config, streamLoad) {
  const options = getWarehouseAdvancedOptions(type)
  const seen = new Set()
  for (const row of getWarehouseAdvancedRows(type, form)) {
    if (!row.name) throw new Error('请选择高级参数名称')
    if (seen.has(row.name)) throw new Error(`高级参数重复：${row.name}`)
    seen.add(row.name)
    if (!hasValue(row.value) || String(row.value).trim() === '') continue

    const option = options.find(({ name }) => name === row.name)
    const value = option?.boolean
      ? convertValue(row.value, 'boolean', row.name)
      : parseWarehouseInteger(row.value, row.name)
    if (option.extension) streamLoad[option.extension] = String(value)
    else config[row.name] = value
  }
}

/**
 * 生成实时数仓目标端参数。
 * @param {string} type 连接器类型。
 * @param {Object} raw 输出配置。
 * @param {Object} context 最终提交的任务上下文。
 * @returns {Object} SeaTunnel 端点。
 * @throws {Error} 输出配置或执行前置条件不满足。
 */
export function buildWarehouseSink(type, raw, context = {}) {
  const form = { ...getWarehouseDefaults(type), ...raw }
  if (!['existing', 'new'].includes(form.target_table_mode)) throw new Error('请选择目标表配置')
  const autoCreate = form.target_table_mode === 'new'
  const database = String(form.database_scope?.dbName || form.database || '').trim()
  const table = String(autoCreate ? form.target_table_name ?? '' : form.target_table ?? '').trim()
  if (!form.datasourceId || !database || !table || [database, table].some((name) => name.includes('${'))) {
    throw new Error(`请选择 ${type} 目标数据源、数据库和固定目标表`)
  }
  if (autoCreate && !/^[\p{L}\p{N}_]{1,64}$/u.test(table)) throw new Error('目标表名仅支持 1 至 64 个字母、数字或下划线')

  const isDoris = type === 'Doris'
  validateRealtimeWarehouseWriteMode(type, form, {
    captureEvents: context.captureEvents,
    mappedFieldNames: context.fields?.map(({ name }) => name),
  })

  const isUpsert = form.write_mode === 'upsert'
  const isOverwrite = form.write_mode === 'overwrite'
  const upsertDelete = isUpsert || (isOverwrite && hasUpdateOrDelete(context.captureEvents))
  const starRocksCreate = autoCreate && !isDoris ? toStarRocksCreateOptions({ ...form, target_table_name: table }) : null
  if (autoCreate && isDoris) {
    if (!DORIS_TABLE_MODEL_OPTIONS.some(({ value }) => value === form.target_table_model)) throw new Error('请选择 Doris 表模型')
    if (!getDorisCreateKeys(form)?.length) throw new Error(form.target_table_model === 'duplicate' ? '请选择排序键字段' : '请选择键字段')
    parseWarehouseInteger(form.bucket_num, '分桶数量', 1, 1024)
    parseWarehouseInteger(form.replica_num, '副本数量', 1, 10)
  }
  if (starRocksCreate) {
    if (starRocksCreate.create_table_model === 'AGGREGATE') throw new Error('StarRocks 自动建表不再提供聚合模型，请重新选择表模型')
    validateStarRocksCreateOptions(starRocksCreate)
    if (upsertDelete && starRocksCreate.create_table_model !== 'PRIMARY') throw new Error('StarRocks 同步更新或删除需要主键模型')
  }
  const owner = String(context.taskId ?? '')
  const label = owner ? `qdata_rt_${owner}` : ''
  const streamLoad = isDoris
    ? { format: 'json', read_json_by_line: 'true' }
    : { format: 'JSON', strip_outer_array: 'true' }
  const config = {
    schema_save_mode: autoCreate ? 'CREATE_SCHEMA_WHEN_NOT_EXIST' : 'ERROR_WHEN_SCHEMA_NOT_EXIST',
    data_save_mode: isOverwrite ? 'DROP_DATA' : 'APPEND_DATA',
    [isDoris ? 'doris.batch.size' : 'batch_max_rows']: parseWarehouseInteger(form.batch_size, '写入批次大小'),
  }

  if (hasValue(form.retry_times)) {
    config[isDoris ? 'sink.max-retries' : 'max_retries'] = parseWarehouseInteger(form.retry_times, '写入重试次数', 0)
  }
  if (isDoris) {
    if (autoCreate && Array.isArray(context.fields)) {
      config.save_mode_create_template = buildRealtimeDorisCreateTemplate(form, context.fields)
    }
    // 删除事件同步由来源事件推导; 两阶段提交与定时刷新已按原型去掉, 不再下发
    config['sink.enable-delete'] = upsertDelete && context.captureEvents?.includes('DELETE') === true
    if (hasValue(form.buffer_size)) config['sink.buffer-size'] = parseWarehouseBufferMB(form.buffer_size)
    if (hasValue(form.buffer_count)) config['sink.buffer-count'] = parseWarehouseInteger(form.buffer_count, '缓存数量', 1, 128)
    config['doris.config'] = streamLoad
    if (label) config['sink.label-prefix'] = label
  } else {
    if (starRocksCreate && Array.isArray(context.fields)) {
      config.save_mode_create_template = buildStarRocksCreateTemplate(starRocksCreate, context.fields)
    }
    // 写入缓存大小按 MiB 配置, 提交换算 Byte; 兼容旧草稿直接存的 batch_max_bytes
    config.batch_max_bytes = hasValue(form.buffer_size)
      ? parseWarehouseInteger(form.buffer_size, '写入缓存大小', 1, 2047) * 1024 * 1024
      : parseWarehouseInteger(form.batch_max_bytes, '写入批次字节数', 1, Number.MAX_SAFE_INTEGER)
    config.http_socket_timeout_ms = parseWarehouseInteger(form.http_socket_timeout, '导入请求超时', 1, 3600) * 1000
    config.enable_upsert_delete = upsertDelete
    config['starrocks.config'] = streamLoad
    if (label) config.labelPrefix = label
  }
  applyAdvancedOptions(type, form, config, streamLoad)
  // Doris 和 StarRocks 分别接收 database 和 table，提交时去掉旧配置中的库名前缀。
  const selection = { databases: [database], tables: [table] }
  return {
    ...createEndpointParams(type, form, config),
    dataSourceOption: qualifyTableSelection(selection, {}, { bareTable: true }),
  }
}
