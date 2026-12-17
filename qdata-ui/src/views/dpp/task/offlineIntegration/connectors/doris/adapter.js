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

// adapter.js · liuhaoyu · 创建于 2026-11-04
// 将 Doris 离线表单转换为 SeaTunnel 端点配置，并管理默认值和高级参数白名单。

import { buildDorisCreateTemplate, DORIS_CREATE_DEFAULTS } from '@/utils/dpp/task/dorisCreateTemplate.js'
import { buildTableOptions, convertValue, createEndpointParams, hasValue } from '../../payload/adapterUtils.js'
import { getWarehouseWriteMode, validateWarehouseWriteMode } from '../shared/warehouseWriteMode.js'

export const DORIS_INT_MAX = 2147483647
export const KIB_PER_MIB = 1024
const BYTES_PER_KIB = 1024
export const DORIS_BUFFER_MAX_MB = DORIS_INT_MAX / BYTES_PER_KIB / KIB_PER_MIB

export const WRITE_MODES = [
  { label: '追加写入', value: 'APPEND_DATA' },
  { label: '清理后写入', value: 'DROP_DATA' },
  { label: '有数据时报错', value: 'ERROR_WHEN_DATA_EXISTS' },
]

export const DORIS_DEFAULTS = {
  source: { batch_size: 1024, tablet_size: null, scan_mem_limit: 2048, filter_query: '', tables: [] },
  sink: { batch_size: 1024, retry_times: 3, target_table_mode: 'existing', doris_write_mode: 'APPEND_DATA', enable_2pc: false, buffer_size: 256, buffer_count: 3, ...DORIS_CREATE_DEFAULTS },
}

const ADVANCED_PARAMETERS = {
  source: {
    'doris.request.retries': { description: '请求重试次数', min: 0 },
    'doris.request.connect.timeout.ms': { description: '连接超时时间（毫秒）' },
    'doris.request.read.timeout.ms': { description: '读取超时时间（毫秒）' },
    'doris.request.query.timeout.s': { description: '查询超时时间（秒）' },
    'doris.deserialize.arrow.async': { description: 'Arrow 异步反序列化', boolean: true },
  },
  sink: {
    'sink.check-interval': { description: '导入异常检查间隔（毫秒）' },
    case_sensitive: { description: '保持表名和列名大小写', boolean: true },
    needs_unsupported_type_casting: { description: '非常规类型转换，可能损失精度', boolean: true },
    'doris.config.strict_mode': { description: 'Stream Load 严格模式', boolean: true, streamLoad: 'strict_mode' },
  },
}

/**
 * 获取当前方向可编辑的高级参数。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object[]} 参数名、说明和值类型。
 */
export function getAdvancedOptions(side) {
  return Object.entries(ADVANCED_PARAMETERS[side]).map(([name, definition]) => ({ name, ...definition }))
}

/**
 * 生成高级参数行，新预置项留空，已初始化的配置保留删除结果。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object[]} [savedRows] 已保存的参数行。
 * @param {boolean} [initialized] 是否已经初始化。
 * @returns {Object[]} 表格使用的参数行。
 */
export function buildAdvancedRows(side, savedRows, initialized) {
  const saved = (savedRows || []).map((row) => ({ ...row, value: row.value ?? '' }))
  if (initialized) return saved
  const names = new Set(saved.map((row) => row.name))
  return [
    ...saved.filter((row) => Object.hasOwn(ADVANCED_PARAMETERS[side], row.name) || hasConfiguredValue(row.value)),
    ...getAdvancedOptions(side).filter(({ name }) => !names.has(name))
      .map(({ name, description }) => ({ name, description, value: '' })),
  ]
}

/**
 * 补齐 Doris 表单字段并兼容旧草稿，需要用户复核的写入方式保持未选。
 * @param {Object} config 已保存的表单配置。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object} 去除连接凭据后的表单配置。
 */
export function normalizeDorisConfig(config, side) {
  const normalized = { ...config }
  delete normalized.datasourceConfig
  if (side === 'source') {
    normalized.batch_size = config.batch_size ?? config.fetch_size ?? DORIS_DEFAULTS.source.batch_size
    // 旧草稿把扫描内存上限存在高级参数里（Byte），迁移为表单字段（MB）
    const legacyMem = Array.isArray(config.advancedConfig)
      ? config.advancedConfig.find((row) => row?.name === 'doris.exec.mem.limit')
      : null
    const legacyBytes = Number(legacyMem?.value)
    if (normalized.scan_mem_limit == null && hasConfiguredValue(legacyMem?.value) &&
        Number.isSafeInteger(legacyBytes) && legacyBytes > 0) {
      normalized.scan_mem_limit = Math.max(1, Math.round(legacyBytes / 1024 / 1024))
    }
    normalized.advancedConfig = Array.isArray(config.advancedConfig)
      ? config.advancedConfig.filter((row) => row?.name !== 'doris.exec.mem.limit')
      : config.advancedConfig
  } else if (!Object.hasOwn(config, 'doris_write_mode')) {
    const priorMode = config.write_mode || config.data_save_mode
    const safeModes = ['insert', 'append', 'APPEND_DATA']
    const needsReview = config.enable_upsert === true || config.sql_mode === 'custom' ||
      (config.data_save_mode && config.data_save_mode !== 'APPEND_DATA') ||
      (priorMode && !safeModes.includes(priorMode))
    normalized.doris_write_mode = needsReview ? '' : 'APPEND_DATA'
  }
  if (side === 'sink' && config.target_table_mode === 'new' && !config.create_table_model) {
    normalized.create_table_model = DORIS_DEFAULTS.sink.create_table_model
  }
  return normalized
}

/**
 * 判断是否填写了参数，保留显式输入的 0 和 false。
 * @param {*} value 表单参数值。
 * @returns {boolean} 是否有值。
 */
function hasConfiguredValue(value) {
  return hasValue(value) && (typeof value !== 'string' || value.trim() !== '')
}

/**
 * 将表单值转换为指定范围的整数。
 * @param {*} value 待转换的值。
 * @param {string} label 校验提示中的字段名。
 * @param {number} [min] 最小值。
 * @param {number} [max] 最大值。
 * @returns {number} 转换后的整数。
 * @throws {Error} 输入为空、不是整数或超出范围。
 */
function parseInteger(value, label, min = 1, max = DORIS_INT_MAX) {
  const number = Number(value)
  if (!hasConfiguredValue(value) || typeof value === 'boolean' || !Number.isSafeInteger(number) || number < min || number > max) {
    throw new Error(`${label}必须是 ${min} 至 ${max} 之间的整数`)
  }
  return number
}

/**
 * 提取条件表达式，拦截完整查询和 SQL 注释。
 * @param {string} [value] 表单过滤条件。
 * @returns {string} 去除首尾空白的条件。
 * @throws {Error} 输入包含查询语句或注释。
 */
function parseSourceFilter(value) {
  const filter = String(value ?? '').trim()
  // 引号内的内容属于字符串或标识符，条件词检查只针对表达式本身。
  const expression = filter.replace(/'(?:''|\\.|[^'\\])*'|"(?:["]{2}|\\.|[^"\\])*"|`(?:``|[^`])*`/g, '')
  if (/^\s*WHERE\b|\bSELECT\b|;|--|\/\*/i.test(expression)) {
    throw new Error('数据过滤只接受条件表达式，例如 status = 1')
  }
  return filter
}

/**
 * 按白名单转换已填写的高级参数。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object[]} [rows] 高级参数行。
 * @returns {{config: Object, streamLoad: Object}} 端点参数和 Stream Load 扩展项。
 * @throws {Error} 参数未获支持、名称重复或值无效。
 */
export function buildAdvancedConfig(side, rows = []) {
  const config = {}
  const streamLoad = {}
  const seen = new Set()
  for (const row of rows) {
    const name = String(row.name ?? '').trim()
    if (!Object.hasOwn(ADVANCED_PARAMETERS[side], name)) throw new Error(`不支持的高级参数：${name || '未选择'}`)
    if (seen.has(name)) throw new Error(`高级参数重复：${name}`)
    seen.add(name)
    if (!hasConfiguredValue(row.value)) continue
    const definition = ADVANCED_PARAMETERS[side][name]
    const value = definition.boolean
      ? convertValue(row.value, 'boolean', name)
      : parseInteger(row.value, name, definition.min ?? 1, definition.long ? Number.MAX_SAFE_INTEGER : undefined)
    if (definition.streamLoad) streamLoad[definition.streamLoad] = String(value)
    else config[name] = value
  }
  return { config, streamLoad }
}


/**
 * 组装 Doris 单表离线端点。
 * @param {Object} raw 表单配置。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object} context 字段映射后用于自动建表的目标字段。
 * @returns {Object} SeaTunnel 端点配置。
 * @throws {Error} 库表未选或端点参数不合法。
 */
function buildEndpoint(raw, side, context) {
  const form = { ...DORIS_DEFAULTS[side], ...normalizeDorisConfig(raw, side) }
  const tables = buildTableOptions(form, side)
  if (form.datasourceId == null || tables.databases.length !== 1 || tables.tables.length !== 1 ||
      [...tables.databases, ...tables.tables].some((name) => !String(name).trim() || String(name).includes('${'))) {
    throw new Error('请选择 Doris 数据源、数据库和一张固定的数据表')
  }
  const { config, streamLoad } = buildAdvancedConfig(side, form.advancedConfig)
  config['doris.batch.size'] = parseInteger(form.batch_size, side === 'source' ? '读取批次大小' : '写入批次大小')
  if (side === 'source') {
    if (form.read_mode === 'sql' || hasConfiguredValue(form.query_sql) || hasConfiguredValue(form.where_condition)) {
      throw new Error('请重新选择 Doris 来源表并检查数据过滤')
    }
    if (hasConfiguredValue(form.tablet_size)) {
      config['doris.request.tablet.size'] = parseInteger(form.tablet_size, '分片大小')
    }
    // 表单按 MB 录入，转换为 Doris 需要的 Byte
    config['doris.exec.mem.limit'] = parseInteger(form.scan_mem_limit, '扫描内存上限') * 1024 * 1024
    const filter = parseSourceFilter(form.filter_query)
    if (filter) config['doris.filter.query'] = filter
  } else {
    const isAutoCreate = form.target_table_mode === 'new'
    const selectedMode = getWarehouseWriteMode(form)
    if (isAutoCreate) validateWarehouseWriteMode(form)
    // Stream Load 按目标表唯一键执行整行 UPSERT，保留写入前已有的数据。
    let writeMode = form.doris_write_mode
    if (selectedMode === 'overwrite') writeMode = 'DROP_DATA'
    if (selectedMode === 'insert' || selectedMode === 'upsert') writeMode = 'APPEND_DATA'
    if (!WRITE_MODES.some(({ value }) => value === writeMode)) throw new Error('请选择 Doris 写入方式')
    config['sink.max-retries'] = parseInteger(form.retry_times, '写入重试次数', 0)
    config.schema_save_mode = isAutoCreate ? 'CREATE_SCHEMA_WHEN_NOT_EXIST' : 'ERROR_WHEN_SCHEMA_NOT_EXIST'
    config.data_save_mode = writeMode
    if (isAutoCreate) {
      config.save_mode_create_template = buildDorisCreateTemplate(form, context?.fields || [])
    }
    config['sink.enable-2pc'] = form.enable_2pc === true
    // 保留历史快照的 KiB 单位，允许 MB 表单换算出小数，提交时取整到字节。
    const bufferBytes = Number(form.buffer_size) * BYTES_PER_KIB
    if (typeof form.buffer_size === 'boolean' || !Number.isFinite(bufferBytes) ||
        bufferBytes < BYTES_PER_KIB || bufferBytes > DORIS_INT_MAX) {
      throw new Error('写入缓存大小换算后须在 1,024 至 2,147,483,647 字节之间')
    }
    config['sink.buffer-size'] = Math.round(bufferBytes)
    config['sink.buffer-count'] = parseInteger(form.buffer_count, '缓存数量')
    config['doris.config'] = { format: 'json', read_json_by_line: 'true', ...streamLoad }
  }
  return { ...createEndpointParams('Doris', form, config), dataSourceOption: tables }
}

export default {
  source: (form) => buildEndpoint(form, 'source'),
  sink: (form, context) => buildEndpoint(form, 'sink', context),
}
