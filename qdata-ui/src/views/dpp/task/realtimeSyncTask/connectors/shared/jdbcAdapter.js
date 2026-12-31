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
 * @file jdbcAdapter.js
 * @description JDBC 参数映射，保留平台端点框架，插件参数遵循原生键和类型。
 * @author lhy
 * @created 2026-11-04
 */
import { td } from '@/utils/i18n'
import { buildTableOptions, collectUnmapped, createEndpointParams, hasValue, mapConfig, convertValue } from '../../payload/adapterUtils.js'
import { sourceTypes, sinkTypes } from './jdbcOptions.js'
import { getWarehouseTargetName } from '../../model.js'
import { usesOfflineDatabaseSchema } from './offlineDatabaseScope.js'

const SOURCE_TYPES = {
  'split.size': 'number', fetch_size: 'number', partition_column: 'string', partition_num: 'number',
  use_select_count: 'boolean', enable_concurrent_read: 'boolean', where_condition: 'string', query: 'string',
  ...sourceTypes,
}
const SINK_TYPES = {
  batch_size: 'number', batch_interval_ms: 'number', primary_keys: 'array', enable_upsert: 'boolean',
  field_ide: 'string', schema_save_mode: 'string', data_save_mode: 'string', max_retries: 'number',
  ...sinkTypes,
}

// 仅修正 JDBC 的原生参数归属，不改变其他连接器的提交行为。
export function mergeJdbcAdvanced(base, rows = [], types = {}) {
  const result = { ...base }
  const seen = new Set()
  for (const row of rows) {
    const name = String(row.name || '').trim()
    if (!hasValue(row.value)) continue
    if (!name) throw new Error('高级参数名称不能为空')
    if (seen.has(name) || Object.hasOwn(base, name)) throw new Error(`JDBC 参数重复：${name}`)
    if (['url', 'driver', 'username', 'password', 'datasourceId', 'connectorType'].includes(name)) throw new Error(`${name} 请在数据源管理配置`)
    seen.add(name)
    const type = types[name] || 'string'
    const value = convertValue(row.value, type === 'integer' ? 'number' : type, name)
    if (type === 'integer' && !Number.isSafeInteger(value)) throw new Error(`${name} 必须是整数`)
    if (type === 'integer' && value < (name === 'transaction_timeout_sec' ? -1 : 0)) throw new Error(`${name} 数值超出范围`)
    result[name] = value
  }
  return result
}

function positiveIntegers(config, keys) {
  for (const key of keys) if (hasValue(config[key]) && (!Number.isSafeInteger(config[key]) || config[key] < (['fetch_size', 'batch_interval_ms', 'max_retries'].includes(key) ? 0 : 1))) throw new Error(`${key} 数值无效`)
}

/**
 * 组装 JDBC 输入。
 * @param {Object} form 有效表单
 * @param {Object} context 字段及诊断上下文
 * @returns {Object} source
 */
export function buildJdbcSource(form, context) {
  const config = mapConfig(form, { fetch_size: ['fetch_size', 'number'], use_select_count: ['use_select_count', 'boolean'], enable_concurrent_read: ['enable_concurrent_read', 'boolean'] })
  if (form.read_mode === 'sql') {
    config.query = form.query_sql || ''
    if (form.partition_mode === 'on') {
      if (!form.partition_field) throw new Error('开启 SQL 分区读取时请选择分区字段')
      Object.assign(config, mapConfig(form, { partition_field: ['partition_column', 'string'], partition_num: ['partition_num', 'number'], partition_lower_bound: ['partition_lower_bound', 'string'], partition_upper_bound: ['partition_upper_bound', 'string'] }))
    }
  } else if (form.split_mode === 'manual') {
    Object.assign(config, mapConfig(form, { split_field: ['partition_column', 'string'], split_size: ['split.size', 'number'] }))
  }
  if (hasValue(form.where_condition)) {
    const condition = form.where_condition.trim()
    if (condition) config.where_condition = /^where\b/i.test(condition) ? condition : `where ${condition}`
  }
  const merged = mergeJdbcAdvanced(config, form.advancedConfig, SOURCE_TYPES)
  positiveIntegers(merged, ['fetch_size', 'split.size', 'partition_num'])
  const endpoint = createEndpointParams('Jdbc', form, merged)
  if (form.read_mode !== 'sql' && form.object_mode === 'regex') {
    if (!form.table_pattern?.trim()) throw new Error('请输入完整表路径正则')
    merged.table_path = form.table_pattern.trim()
    merged.use_regex = true
  } else if (form.read_mode !== 'sql' && form.object_mode === 'multi') {
    merged.table_list = convertValue(form.table_list, 'array', 'table_list')
    if (!merged.table_list.length || merged.table_list.some((item) => !item || typeof item !== 'object' || (!item.table_path && !item.query))) throw new Error('多表配置每项须包含 table_path 或 query')
  } else if (form.read_mode !== 'sql') {
      endpoint.dataSourceOption = buildTableOptions(form, 'source')
      // 表名限定符用模式名; 无模式库退回库名（database 本身可能是「库.模式」组合值）
      const schema = form.database_scope?.schemaName || form.database
      if (schema && endpoint.dataSourceOption.tables.length > 0) {
        endpoint.dataSourceOption.tables = endpoint.dataSourceOption.tables.map((t) => (t.includes('.') ? t : `${schema}.${t}`))
      }
      endpoint.selectTableFields = { all: context.sourceFieldNames.length === 0, tableFields: context.sourceFieldNames }
    }
  collectUnmapped(form, ['jdbcAdvancedInitialized', 'database', 'database_scope', 'tables', 'read_mode', 'query_sql', 'fetch_size', 'split_mode', 'split_field', 'split_size', 'partition_mode', 'partition_field', 'partition_num', 'partition_lower_bound', 'partition_upper_bound', 'where_condition', 'use_select_count', 'enable_concurrent_read', 'object_mode', 'table_pattern', 'table_list'], context)
  return endpoint
}

/**
 * 组装 JDBC 输出。
 * @param {Object} form 有效表单
 * @param {Object} context 诊断上下文
 * @returns {Object} sink
 * @throws {Error} 写入模式无效
 */
export function buildJdbcSink(form, context) {
  const modes = { insert: 'APPEND_DATA', append: 'APPEND_DATA', upsert: 'APPEND_DATA', overwrite: 'DROP_DATA' }
  if (form.write_mode && !modes[form.write_mode]) throw new Error(`不支持的 JDBC 写入方式：${form.write_mode}`)
  const config = mapConfig(form, { batch_size: ['batch_size', 'number'], batch_interval: ['batch_interval_ms', 'number'], retry_times: ['max_retries', 'number'], field_ide: ['field_ide', 'string'] })
  const automatic = form.sql_mode !== 'custom'
  config.generate_sink_sql = automatic
  config.is_exactly_once = form.is_exactly_once === true
  if (config.is_exactly_once) {
    if (!form.xa_data_source_class_name) throw new Error('精确一次需要填写 XA 数据源类名')
    if (hasValue(config.max_retries) && config.max_retries !== 0) throw new Error('精确一次要求写入重试次数为 0')
    config.max_retries = 0
    config.batch_interval_ms = 0
    config.xa_data_source_class_name = form.xa_data_source_class_name
  }
  if (automatic) {
    config.data_save_mode = form.data_save_mode || modes[form.write_mode] || 'APPEND_DATA'
    config.enable_upsert = typeof form.enable_upsert === 'boolean' ? form.enable_upsert : form.write_mode === 'upsert'
    if (config.enable_upsert) config.primary_keys = [...(form.update_keys || [])]
    config.schema_save_mode = form.schema_save_mode || (form.target_table_mode === 'new' ? 'CREATE_SCHEMA_WHEN_NOT_EXIST' : 'ERROR_WHEN_SCHEMA_NOT_EXIST')
    if (config.data_save_mode === 'CUSTOM_PROCESSING') {
      if (!form.custom_sql?.trim()) throw new Error('自定义数据处理需要填写 SQL')
      config.custom_sql = form.custom_sql
    }
  } else {
    if (!form.query_sql?.trim()) throw new Error('请填写参数化写入 SQL')
    config.query = form.query_sql
  }
  const merged = mergeJdbcAdvanced(config, form.advancedConfig, SINK_TYPES)
  if (!automatic && ['data_save_mode', 'schema_save_mode', 'custom_sql', 'primary_keys', 'enable_upsert'].some((key) => Object.hasOwn(merged, key))) throw new Error('自定义写入 SQL 不支持保存模式或 Upsert 参数，请清理对应扩展参数')
  positiveIntegers(merged, ['batch_size', 'batch_interval_ms', 'max_retries'])
  if (automatic && merged.enable_upsert && !merged.primary_keys?.length) throw new Error('启用 Upsert 时请选择匹配主键')
  if (automatic && merged.primary_keys?.some((key) => !context.fields.some((field) => field.name === key))) throw new Error('匹配主键必须包含在字段映射的输出字段中')
  const endpoint = createEndpointParams('Jdbc', form, merged)
  if (automatic) {
    endpoint.dataSourceOption = buildTableOptions(form, 'sink')
    // 表名限定符用模式名; 无模式库退回库名（database 本身可能是「库.模式」组合值）
    const schema = form.database_scope?.schemaName || form.database
    if (schema && endpoint.dataSourceOption.tables.length > 0) {
      endpoint.dataSourceOption.tables = endpoint.dataSourceOption.tables.map((t) => (t.includes('.') ? t : `${schema}.${t}`))
    }
  }
  collectUnmapped(form, ['jdbcAdvancedInitialized', 'database', 'database_scope', 'target_table_mode', 'target_table', 'target_table_name', 'write_mode', 'update_keys', 'batch_size', 'batch_interval', 'retry_times', 'field_ide', 'sql_mode', 'query_sql', 'data_save_mode', 'schema_save_mode', 'enable_upsert', 'custom_sql', 'is_exactly_once', 'xa_data_source_class_name'], context)
  return endpoint
}

// 路径用于识别来源表，过滤 SQL 的限定名按数据库方言生成。
const DATABASE_TABLE = { path: 'database', quote: '`', autoDiscover: true }
const DATABASE_SCHEMA_TABLE = { path: 'databaseSchema', quote: '"', autoDiscover: true }
const SCHEMA_TABLE = { path: 'schema', quote: '"', autoDiscover: true }
const REPLICA_JDBC_DIALECTS = {
  mysql: DATABASE_TABLE,
  tidb: DATABASE_TABLE,
  oceanbase: DATABASE_TABLE,
  // GBase 8a 兼容 MySQL 库表路径；SeaTunnel 无对应 Catalog，不支持正则自动发现表。
  gbase8a: { ...DATABASE_TABLE, autoDiscover: false },
  // HANA Catalog 将模式名作为 database，表路径为 schema.table，SQL 使用双引号。
  saphana: { ...DATABASE_TABLE, quote: '"' },
  postgresql: DATABASE_SCHEMA_TABLE,
  sqlserver: { ...DATABASE_SCHEMA_TABLE, quote: '[', queryWithDatabase: true },
  oracle: SCHEMA_TABLE,
  oceanbase_oracle: SCHEMA_TABLE,
  db2: { ...DATABASE_SCHEMA_TABLE, autoDiscover: false },
  dm8: { ...SCHEMA_TABLE, autoDiscover: false },
  kingbase8: { ...DATABASE_SCHEMA_TABLE, autoDiscover: false },
  opengauss: { ...DATABASE_SCHEMA_TABLE, autoDiscover: false },
  highgo: { ...DATABASE_SCHEMA_TABLE, autoDiscover: false },
}

export function isJdbcReplicaConnector(id) {
  return Object.hasOwn(REPLICA_JDBC_DIALECTS, id)
}

export function supportsJdbcReplicaAutoDiscover(id) {
  return isJdbcReplicaConnector(id) && REPLICA_JDBC_DIALECTS[id].autoDiscover
}

const SCHEMA_SAVE_MODES = {
  auto: 'CREATE_SCHEMA_WHEN_NOT_EXIST',
  existing: 'ERROR_WHEN_SCHEMA_NOT_EXIST',
  recreate: 'RECREATE_SCHEMA',
}

function integer(value, label, minimum = 0) {
  const number = Number(value)
  if (typeof value === 'boolean' || value == null || !String(value).trim() || !Number.isSafeInteger(number) || number < minimum) {
    throw new Error(`${label}必须是大于等于 ${minimum} 的整数`)
  }
  return number
}

export function buildJdbcReplicaSourceConfig(form, sourceTables = [], connectorId = 'mysql') {
  const dialect = REPLICA_JDBC_DIALECTS[connectorId]
  const database = form.database_scope?.dbName || form.database
  const schema = form.database_scope?.schemaName
  if (!form.datasourceId || !database) throw new Error('请选择来源数据源和数据库')
  if (dialect.path !== 'database' && !schema && connectorId !== 'dm8') {
    throw new Error('请选择来源表所在的模式')
  }
  const pathParts = dialect.path === 'schema' ? [schema || database]
    : dialect.path === 'databaseSchema' ? [database, schema] : [database]
  const queryParts = dialect.path === 'database' || dialect.queryWithDatabase ? pathParts : [schema].filter(Boolean)
  const closeQuote = dialect.quote === '[' ? ']' : dialect.quote

  const allTables = form.syncScope === 'all'
  const names = allTables ? sourceTables.map(({ tableName }) => tableName) : form.selectedTables || []
  const tableList = [...new Set(names.filter(Boolean))].map((name) => {
    const table = { table_path: [...pathParts, name].join('.') }
    const partitionColumn = Object.hasOwn(form.tableOverrides || {}, name) ? form.tableOverrides[name] : ''
    const filter = Object.hasOwn(form.tableFilters || {}, name) ? form.tableFilters[name]?.trim() : ''
    if (partitionColumn) table.partition_column = partitionColumn
    if (filter) {
      const where = /^where\b/i.test(filter) ? filter : `WHERE ${filter}`
      const identifier = [...queryParts, name]
        .map((part) => dialect.quote + part.replaceAll(closeQuote, closeQuote + closeQuote) + closeQuote)
        .join('.')
      table.query = `SELECT * FROM ${identifier} ${where}`
    }
    return table
  })

  if (allTables && form.autoDiscover && dialect.autoDiscover) {
    if (tableList.some((table) => table.partition_column || table.query)) {
      throw new Error('自动发现表与逐表过滤或分片配置不能同时提交，请调整输入配置')
    }
    const scope = pathParts.map((part) => part.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')).join('.')
    tableList.splice(0, tableList.length, { table_path: `${scope}.*`, use_regex: true })
  }
  if (!tableList.length) throw new Error('请至少选择一张同步表')

  return {
    table_list: tableList,
    fetch_size: integer(form.fetchSize, '读取批次大小'),
    // 实时 CDC 用「快照并行读取」开关, 其它来源沿用表单的并发读取
    enable_concurrent_read:
      form.enableConcurrentRead ?? (form.parallelRead === true || form.parallelRead === 'true'),
  }
}

export function getJdbcReplicaConnectionDatabase(connectorId, connection = {}) {
  if (connectorId === 'oracle') {
    // 平台 Oracle / Oracle11 的 JDBC URL 用 sid 字段生成服务名。
    return connection?.sid || connection?.serviceName || connection?.dbname || connection?.database || ''
  }
  return connection?.dbname || connection?.database || ''
}

export function jdbcReplicaSinkUsesSchema(connectorId, sourceConfig = {}) {
  return connectorId === 'dm8' ? Boolean(sourceConfig.database_scope?.schemaName)
    : REPLICA_JDBC_DIALECTS[connectorId].path !== 'database'
}

export function validateRealtimeWrite(form, { readMode, captureEvents: events }) {
  if (!Object.hasOwn(SCHEMA_SAVE_MODES, form.tableStructure) || !['append', 'upsert', 'overwrite'].includes(form.writeMode)) {
    throw new Error(td('dpp.realtimeWrite.invalid', '请选择有效的目标表结构和写入方式。'))
  }
  if (readMode !== 'initial' && (form.tableStructure === 'recreate' || form.writeMode === 'overwrite')) {
    throw new Error(td('dpp.realtimeWrite.initialOnly', '删除并重建目标表和覆盖写入仅支持首次全量+增量。'))
  }
  if (form.writeMode === 'append' && (!Array.isArray(events) || events.length !== 1 || events[0] !== 'INSERT')) {
    throw new Error(td('dpp.realtimeWrite.insertOnly', '追加写入时，请在输入配置的变更事件中仅勾选新增。'))
  }
}

export function buildJdbcReplicaSinkConfig(form, connectorId, scope = form) {
  const { targetDatabase: database, targetSchema: schema } = scope
  if (!isJdbcReplicaConnector(connectorId) || !form.datasourceId || !database) throw new Error('请选择目标数据源和数据库')

  const table = getWarehouseTargetName(form, '${table_name}')
  if (usesOfflineDatabaseSchema(connectorId) && !schema) throw new Error('请选择目标数据库/模式')
  const timeout = form.advancedConfig?.find(row => row.name === 'connection_check_timeout_sec')?.value
  // 整库同步由 JDBC 根据各目标表解析主键，不下发 primary_keys 占位符。
  const enableUpsert = form.writeMode !== 'append'
  return {
    database,
    table: schema ? `${schema}.${table}` : table,
    generate_sink_sql: true,
    enable_upsert: enableUpsert,
    schema_save_mode: SCHEMA_SAVE_MODES[form.tableStructure],
    ...(connectorId === 'oceanbase' && form.tableStructure !== 'existing'
      ? { table_options: { charset: 'utf8mb4', collate: 'utf8mb4_general_ci' } } : {}),
    data_save_mode: form.writeMode === 'overwrite' ? 'DROP_DATA' : 'APPEND_DATA',
    batch_size: integer(form.batchSize, '写入批次大小', 1),
    batch_interval_ms: integer(form.batchInterval, '批次间隔'),
    max_retries: integer(form.retryTimes, '批次失败重试次数'),
    ...(timeout ? { connection_check_timeout_sec: integer(timeout, 'connection_check_timeout_sec', 1) } : {}),
  }
}
