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
 * @file adapter.js
 * @description 校验 StarRocks 离线表单并组装 SeaTunnel 端点。
 * @author Codex
 * @created 2026-11-13
 */
import { buildTableOptions, createEndpointParams, hasValue } from '../../payload/adapterUtils.js'
import meta from './meta.js'
import { buildStarRocksCreateTemplate, STARROCKS_CREATE_DEFAULTS, validateStarRocksCreateOptions } from '@/utils/dpp/task/starrocksCreateTemplate.js'

export const INT_MAX = 2147483647

export const DEFAULTS = {
  source: {
    tables: [],
    read_columns: [],
    scan_batch_rows: 2000,
    request_tablet_size: null,
    scan_mem_limit: 1024,
    scan_filter: '',
  },
  sink: {
    target_table_mode: 'existing',
    ...STARROCKS_CREATE_DEFAULTS,
    data_save_mode: 'APPEND_DATA',
    batch_max_rows: 3000,
    write_buffer_mib: 5,
    http_timeout_sec: 180,
    max_retries: 3,
  },
}

const ADVANCED_OPTIONS = {
  source: [
    { name: 'scan_connect_timeout_ms', description: '连接 StarRocks BE 发起扫描请求的超时时间（毫秒）' },
    { name: 'scan_query_timeout_sec', description: '单次扫描查询的超时阈值（秒，-1 表示不限制）', allowUnlimited: true },
    { name: 'scan_keep_alive_min', description: '扫描查询保持连接的时间（分钟，建议不少于 5）' },
    { name: 'max_retries', description: '扫描请求失败时向 StarRocks 重试的次数', min: 0 },
  ],
  sink: [
    { name: 'retry_backoff_multiplier_ms', description: '导入失败重试时使用的退避时间乘数（毫秒）' },
    { name: 'max_retry_backoff_ms', description: '重试前的最大等待时长（毫秒）' },
    { name: 'label_state_timeout_ms', description: '查询未终态导入标签的最长等待时间（毫秒）' },
  ],
}

const SOURCE_TYPES = {
  BOOLEAN: 'BOOLEAN', BOOL: 'BOOLEAN', TINYINT: 'TINYINT', SMALLINT: 'SMALLINT',
  INT: 'INT', INTEGER: 'INT', BIGINT: 'BIGINT', LARGEINT: 'STRING',
  FLOAT: 'FLOAT', DOUBLE: 'DOUBLE', CHAR: 'STRING', VARCHAR: 'STRING',
  STRING: 'STRING', TEXT: 'STRING', DATE: 'DATE', DATETIME: 'TIMESTAMP', TIMESTAMP: 'TIMESTAMP',
}

/**
 * 获取当前端点可配置的扩展参数。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object[]} 参数定义。
 */
export function getAdvancedOptions(side) {
  return ADVANCED_OPTIONS[side]
}

/**
 * 初始化空值预置行，保留已保存的删除结果。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object[]} rows 已保存的扩展参数。
 * @param {boolean} initialized 是否已初始化。
 * @returns {Object[]} 扩展参数行。
 */
export function buildAdvancedRows(side, rows = [], initialized = false) {
  if (initialized) return rows
  const existing = new Set(rows.map(({ name }) => name))
  const presets = getAdvancedOptions(side).filter(({ name, preset }) => preset !== false && !existing.has(name))
  return [...rows, ...presets.map(({ name, description }) => ({ name, description, value: '' }))]
}

/**
 * 判断是否填写了参数，保留显式输入的 0 和 false。
 * @param {*} value 表单值。
 * @returns {boolean} 是否有值。
 */
function isConfigured(value) {
  return hasValue(value) && (typeof value !== 'string' || value.trim() !== '')
}

/**
 * 将表单值转换为指定范围的整数。
 * @param {*} value 表单值。
 * @param {string} label 校验提示中的字段名。
 * @param {number} [min] 最小值。
 * @param {number} [max] 最大值。
 * @param {boolean} [allowUnlimited] 是否允许 -1。
 * @returns {number} 整数值。
 * @throws {Error} 参数为空、非整数或超出范围。
 */
function parseInteger(value, label, min = 1, max = INT_MAX, allowUnlimited = false) {
  const number = Number(value)
  if (allowUnlimited && number === -1) return number
  if (!isConfigured(value) || typeof value === 'boolean' || !Number.isSafeInteger(number) || number < min || number > max) {
    throw new Error(`${label}必须是 ${min} 至 ${max} 之间的整数${allowUnlimited ? '或 -1' : ''}`)
  }
  return number
}

/**
 * 补齐 StarRocks 表单字段并兼容旧草稿: 扫描内存、导入超时由扩展参数迁入普通表单项。
 * @param {Object} config 已保存的表单配置。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object} 字段完整的表单配置。
 */
export function normalizeStarrocksConfig(config = {}, side) {
  const normalized = { ...config }
  delete normalized.datasourceConfig
  const rows = Array.isArray(config.advancedConfig) ? config.advancedConfig : []
  if (side === 'source') {
    const legacyMemory = rows.find((row) => row?.name === 'scan_mem_limit')
    const legacyBytes = Number(legacyMemory?.value)
    if (!isConfigured(normalized.scan_mem_limit) && Number.isSafeInteger(legacyBytes) && legacyBytes > 0) {
      normalized.scan_mem_limit = Math.max(1, Math.round(legacyBytes / 1048576))
    }
    if (legacyMemory) {
      normalized.advancedConfig = rows.filter((row) => row?.name !== 'scan_mem_limit')
      normalized.starrocksAdvancedInitialized = true
    }
    return normalized
  }
  if (!isConfigured(normalized.write_buffer_mib) && Number(normalized.batch_max_bytes) > 0) {
    normalized.write_buffer_mib = Math.min(2047, Math.max(1, Math.round(Number(normalized.batch_max_bytes) / 1048576)))
  }
  const legacyTimeout = rows.find((row) => row?.name === 'http_socket_timeout_ms')
  if (!isConfigured(normalized.http_timeout_sec) && Number(legacyTimeout?.value) > 0) {
    normalized.http_timeout_sec = Math.max(1, Math.round(Number(legacyTimeout.value) / 1000))
  }
  if (legacyTimeout) {
    normalized.advancedConfig = rows.filter((row) => row?.name !== 'http_socket_timeout_ms')
    normalized.starrocksAdvancedInitialized = true
  }
  return normalized
}

/**
 * 应用已填写的白名单扩展参数。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object[]} rows 扩展参数行。
 * @param {Object} config 插件配置。
 * @throws {Error} 参数名称重复、超出白名单或值不合法。
 */
function applyAdvancedConfig(side, rows = [], config) {
  const seen = new Set()
  for (const row of rows) {
    const name = String(row.name ?? '').trim()
    if (!name && !isConfigured(row.value)) continue
    const option = getAdvancedOptions(side).find((item) => item.name === name)
    if (!option) throw new Error(`不支持的扩展参数：${name || '未选择'}`)
    if (seen.has(name)) throw new Error(`扩展参数重复：${name}`)
    seen.add(name)
    if (!isConfigured(row.value)) continue
    config[name] = parseInteger(row.value, name, option.min ?? 1, option.max ?? INT_MAX, option.allowUnlimited)
  }
}

/**
 * 将来源列类型转换为 SeaTunnel 类型。
 * @param {Object} field 来源字段元数据。
 * @returns {string} SeaTunnel 类型。
 * @throws {Error} 字段类型缺失或未支持。
 */
function getSourceFieldType(field) {
  const type = String(field.type ?? '').trim().toUpperCase()
  const decimal = type.match(/^DECIMAL(?:V2|V3|32|64|128|256)?\s*\(\s*(\d+)\s*,\s*(\d+)\s*\)$/)
  if (decimal) return `DECIMAL(${decimal[1]}, ${decimal[2]})`
  if (/^(?:DECIMAL(?:V2|V3|32|64|128|256)?|NUMERIC)$/.test(type) &&
      Number.isInteger(field.precision) && Number.isInteger(field.scale) &&
      field.precision > 0 && field.scale >= 0 && field.scale <= field.precision) {
    return `DECIMAL(${field.precision}, ${field.scale})`
  }
  const baseType = type.replace(/\s*\(\s*\d+\s*\)$/, '')
  if (Object.hasOwn(SOURCE_TYPES, baseType)) return SOURCE_TYPES[baseType]
  throw new Error(`来源字段 ${field.name} 的类型 ${type || '未知'} 暂不支持`)
}

/**
 * 使用真实来源字段生成读取 Schema，保留完整的上游主键。
 * @param {Object[]} fields 来源字段。
 * @param {string[]} selectedNames 映射及字段处理依赖的来源列名。
 * @returns {Object} SeaTunnel Schema。
 * @throws {Error} 来源字段缺失或类型无法转换。
 */
export function buildSourceSchema(fields, selectedNames) {
  const selected = new Set(selectedNames)
  const selectedFields = fields.filter(({ name }) => !selected.size || selected.has(name))
  if (!selectedFields.length || (selected.size && selectedFields.length !== selected.size)) {
    throw new Error('StarRocks 来源字段元数据已失效，请刷新字段映射')
  }

  const schema = {
    fields: Object.fromEntries(selectedFields.map((field) => [field.name, getSourceFieldType(field)])),
  }
  const primaryKeys = fields.filter(({ primaryKey }) => primaryKey).map(({ name }) => name)
  if (primaryKeys.length && primaryKeys.every((name) => Object.hasOwn(schema.fields, name))) {
    schema.primaryKey = { name: 'PRIMARY', columnNames: primaryKeys }
  }
  return schema
}

/**
 * 校验数据过滤: 只接受条件表达式, 不允许完整语句、注释和结尾分号。
 * @param {string} value 表单过滤条件。
 * @returns {string} 去除首尾空白的条件。
 * @throws {Error} 输入超长或包含查询语句。
 */
function parseSourceFilter(value) {
  const filter = String(value ?? '').trim()
  if (filter.length > 1000) throw new Error('数据过滤不能超过 1000 个字符')
  const expression = filter.replace(/'(?:''|\\.|[^'\\])*'|"(?:""|\\.|[^"\\])*"|`(?:``|[^`])*`/g, '')
  if (/^\s*WHERE\b|\b(?:SELECT|INSERT|UPDATE|DELETE|CREATE|ALTER|DROP|TRUNCATE)\b|;|--|\/\*|#/i.test(expression)) {
    throw new Error('数据过滤仅接受条件表达式，例如 status = 1')
  }
  return filter
}

/**
 * 校验自动建表的表名、键字段、分桶与副本数量。
 * @param {Object} form 表单配置。
 * @param {string} tableName 目标表名。
 * @throws {Error} 建表参数不合法。
 */
function validateCreateTable(form, tableName) {
  if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(String(tableName ?? ''))) {
    throw new Error('目标表名称仅允许字母、数字、下划线，不能以数字开头')
  }
  validateStarRocksCreateOptions(form)
}

/**
 * 解析目标端写入方式, 兼容仅保存了 data_save_mode 的旧草稿。
 * @param {Object} form 表单配置。
 * @param {boolean} autoCreate 是否自动建表。
 * @returns {{dataSaveMode: string, upsert: boolean}} 写入模式。
 * @throws {Error} 写入方式未选或缺少主键模型条件。
 */
function resolveSinkWriteMode(form, autoCreate) {
  const legacy = form.data_save_mode
  const mode = form.write_mode || (legacy === 'DROP_DATA' ? 'overwrite' : legacy === 'APPEND_DATA' ? 'insert' : '')
  if (mode === 'insert') return { dataSaveMode: 'APPEND_DATA', upsert: false }
  if (mode === 'overwrite') return { dataSaveMode: 'DROP_DATA', upsert: false }
  if (mode === 'upsert') {
    // 更新写入依赖主键匹配, 自动建表时必须是主键模型
    if (autoCreate && form.create_table_model !== 'PRIMARY') {
      throw new Error('更新写入仅支持主键模型（Primary Key）目标表')
    }
    return { dataSaveMode: 'APPEND_DATA', upsert: true }
  }
  throw new Error('请选择写入方式')
}

/**
 * 构建单表端点。表单步骤校验时可以省略提交阶段的字段上下文。
 * @param {Object} raw 端点业务配置。
 * @param {'source' | 'sink'} side 端点方向。
 * @param {Object} [context] 字段映射及元数据上下文。
 * @returns {Object} SeaTunnel 端点。
 * @throws {Error} 端点参数不合法。
 */
function buildEndpoint(raw, side, context) {
  const form = { ...DEFAULTS[side], ...normalizeStarrocksConfig(raw, side) }
  const dataSourceOption = buildTableOptions(form, side)
  const { databases, tables } = dataSourceOption
  if (!form.datasourceId || databases.length !== 1 || tables.length !== 1 ||
      [...databases, ...tables].some((name) => !String(name).trim() || String(name).includes('${'))) {
    throw new Error('请选择 StarRocks 数据源、数据库和一张固定的数据表')
  }

  const config = {}
  if (side === 'source') {
    const filter = parseSourceFilter(form.scan_filter)
    if (filter) config.scan_filter = filter
    config.scan_batch_rows = parseInteger(form.scan_batch_rows, '读取批次大小')
    if (isConfigured(form.request_tablet_size)) {
      config.request_tablet_size = parseInteger(form.request_tablet_size, '每组数据分片数')
    }
    // 表单按 MB 录入, 转换为插件需要的 Byte
    config.scan_mem_limit = parseInteger(form.scan_mem_limit, '扫描内存上限', 1, 1048576) * 1048576
    if (context) config.schema = buildSourceSchema(context.fields, context.sourceFieldNames)
  } else {
    const autoCreate = form.target_table_mode === 'new'
    if (!autoCreate && form.target_table_mode !== 'existing') throw new Error('请选择目标表配置')
    if (autoCreate) validateCreateTable(form, tables[0])
    const writeMode = resolveSinkWriteMode(form, autoCreate)

    config.schema_save_mode = autoCreate ? 'CREATE_SCHEMA_WHEN_NOT_EXIST' : 'ERROR_WHEN_SCHEMA_NOT_EXIST'
    if (autoCreate && context) {
      config.save_mode_create_template = buildStarRocksCreateTemplate(form, context.fields || [])
    }
    config.data_save_mode = writeMode.dataSaveMode
    config.enable_upsert_delete = writeMode.upsert
    config.batch_max_rows = parseInteger(form.batch_max_rows, '写入批次大小')
    // 表单按 MiB 录入, 转换为插件需要的 Byte
    config.batch_max_bytes = parseInteger(form.write_buffer_mib, '写入缓存上限', 1, 2047) * 1048576
    config.max_retries = parseInteger(form.max_retries, '写入重试次数', 0, 100)
    // 表单按秒录入, 转换为插件需要的毫秒
    config.http_socket_timeout_ms = parseInteger(form.http_timeout_sec, '导入请求超时', 1, 3600) * 1000
    config['starrocks.config'] = { format: 'JSON', strip_outer_array: 'true' }
  }

  applyAdvancedConfig(side, form.advancedConfig, config)
  return { ...createEndpointParams(meta.connectorType, form, config), dataSourceOption }
}

export default {
  source: (form, context) => buildEndpoint(form, 'source', context),
  sink: (form, context) => buildEndpoint(form, 'sink', context),
}
