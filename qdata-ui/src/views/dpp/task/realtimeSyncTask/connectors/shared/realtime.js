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

import { td } from '@/utils/i18n'
import { CAPTURE_EVENT_OPTIONS, canConfigureDdlSync } from '../../../realtimeIntegration/model.js'
import { normalizeMysqlServerId } from '../../../realtimeIntegration/connectors/shared/cdcAdapter.js'
import { getRealtimeReadCapability, validateCaptureEvents } from '../../model.js'
import { buildJdbcReplicaSinkConfig, validateRealtimeWrite } from './jdbcAdapter.js'

const CAPTURE_EVENTS = CAPTURE_EVENT_OPTIONS.map(item => item.value)
const DDL_EVENTS = [
  { value: 'add.column', label: 'addColumn' },
  { value: 'drop.column', label: 'dropColumn' },
  { value: 'change.column', label: 'renameColumn' },
  { value: 'modify.column', label: 'modifyColumn' },
]
const CONNECTION_DEFAULTS = {
  'connect.timeout.ms': '30000',
  'connect.max-retries': '3',
  'connection.pool.size': '20',
}

export function getDdlEvents(sourceId, sinkId) {
  if (!canConfigureDdlSync({}, getRealtimeReadCapability(sourceId), sinkId)) return []
  return sourceId === 'postgresql' ? DDL_EVENTS.slice(0, 1) : DDL_EVENTS
}

function validateConnectionOptions(rows) {
  const names = new Set()
  for (const row of rows || []) {
    const name = String(row.name ?? '').trim()
    if (!Object.hasOwn(CONNECTION_DEFAULTS, name)) {
      throw new Error(td('dpp.mysqlSync.supportedOptions', '扩展参数仅支持 {names}', {
        names: Object.keys(CONNECTION_DEFAULTS).join(', '),
      }))
    }
    if (names.has(name)) throw new Error(td('dpp.mysqlSync.duplicateOption', '扩展参数重复：{name}', { name }))
    names.add(name)
    const value = String(row.value ?? '').trim()
    if (value && !/^[1-9]\d{0,8}$/.test(value)) {
      throw new Error(td('dpp.mysqlSync.invalidOption', '{name} 须填写 1 至 999999999 之间的整数', { name }))
    }
  }
}

export function cdcSourceDefaults(config = {}) {
  // 和服务端一致，未配置或留空的连接参数使用默认值，描述只保留在业务快照中。
  const saved = new Map((config.advancedConfig || []).map(row => [String(row.name).trim(), row]))
  return {
    ...config,
    captureEvents: config.captureEvents ?? [...CAPTURE_EVENTS],
    syncDDL: config.syncDDL ?? false,
    ddlEvents: config.ddlEvents ?? [DDL_EVENTS[0].value],
    advancedConfig: Object.entries(CONNECTION_DEFAULTS).map(([name, fallback]) => {
      const row = saved.get(name)
      const value = String(row?.value ?? '').trim() || fallback
      return { name, value, description: row?.description || '' }
    }),
  }
}

export function validateCdcSource(config, parallelism, sourceId, sinkId) {
  validateCaptureEvents(config)
  if (config.syncDDL) {
    const allowed = getDdlEvents(sourceId, sinkId).map(item => item.value)
    if (!CAPTURE_EVENTS.every(event => config.captureEvents.includes(event)) ||
        !config.ddlEvents?.length || !config.ddlEvents.every(event => allowed.includes(event))) {
      throw new Error('同步表结构变更时须选择全部行事件和至少一种 DDL 变更')
    }
  }
  validateConnectionOptions(config.advancedConfig)
  if (!getRealtimeReadCapability(sourceId)?.requiresServerId) return
  const id = normalizeMysqlServerId(config.serverId)
  const [start, end = start] = id.split('-').map(Number)
  if (end - start + 1 < parallelism) throw new Error('采集标识数量不能少于读取并行度')
  return start === end ? String(start) : id
}

// 仅增量仍沿用已保存的限速和增量并行度，不携带快照读取参数。
export function cdcSourceSnapshot(config) {
  validateConnectionOptions(config.advancedConfig)
  const source = cdcSourceDefaults(config)
  const { dbName, schemaName } = source.database_scope || {}
  if (dbName) source.database = schemaName ? `${dbName}.${schemaName}` : dbName
  delete source.database_scope
  source.selectedTables = source.syncScope === 'all' ? [] : [...new Set(source.selectedTables || [])]
  if (source.readRate === '') source.readRate = null
  if (source.readMode === 'initial') {
    delete source.startPoint
  } else {
    delete source.enableConcurrentRead
    delete source.splitSize
    delete source.fetchSize
    delete source.tableOverrides
  }
  if (source.startPoint !== 'timestamp') delete source.startTime
  if (!source.syncDDL) delete source.ddlEvents
  delete source.parallelRead
  delete source.autoDiscover
  const selected = source.syncScope === 'selected' ? new Set(source.selectedTables) : null
  const filters = Object.entries(source.tableFilters || {})
    .filter(([name, condition]) => (!selected || selected.has(name)) && condition?.trim())
    .map(([name, condition]) => [name, condition.trim()])
  if (filters.length) source.tableFilters = Object.fromEntries(filters)
  else delete source.tableFilters
  return source
}

function startTimestamp(time) {
  const text = String(time || '').trim().replace(' ', 'T')
  const value = Date.parse(/(Z|[+-]\d\d:\d\d)$/.test(text) ? text : text + '+08:00')
  if (!Number.isFinite(value) || value < 0 || value > Date.now()) throw new Error('请选择有效的增量起始时间')
  return value
}

// 库名、模式及插件均取自项目内实际连接的预检结果。
function buildCdcSource({ connectorId, config: input }, plan) {
  const { sourceDatabase, sourceSchema, capabilities, tables } = plan
  const connectorType = capabilities.source
  const initial = input.readMode === 'initial'
  const config = {
    'startup.mode': initial ? 'initial' : input.startPoint,
    'incremental.parallelism': input.incrementalParallelism,
  }
  if (capabilities.requiresServerId) config['server-id'] = input.serverId
  if (connectorId === 'oceanbase') config.debezium = { 'database.sessionVariables': '_show_ddl_in_compat_mode=ON' }
  if (connectorType === 'Oracle-CDC') config['schema-names'] = [sourceSchema]
  if (connectorType === 'Postgres-CDC') config.debezium = { 'publication.autocreate.mode': 'filtered' }
  if (initial) {
    config.enable_concurrent_read = input.enableConcurrentRead
    config['snapshot.split.size'] = input.splitSize
    config['snapshot.fetch.size'] = input.fetchSize
  } else if (input.startPoint === 'timestamp') {
    config['startup.timestamp'] = startTimestamp(input.startTime)
  }
  if (getRealtimeReadCapability(connectorId)?.ddl) config['schema-changes.enabled'] = input.syncDDL
  if (input.syncDDL) config['schema-changes.include'] = input.ddlEvents
  for (const { name, value } of input.advancedConfig) config[name] = Number(value)

  const names = []
  config['table-names-config'] = tables.map(({ sourceTable, primaryKeys }) => {
    if (!primaryKeys?.length) throw new Error('来源主键信息缺失，请重新预检')
    const path = sourceSchema ? `${sourceSchema}.${sourceTable}` : sourceTable
    names.push(path)
    const item = { table: `${sourceDatabase}.${path}`, primaryKeys }
    if (initial && Object.hasOwn(input.tableOverrides || {}, sourceTable) && input.tableOverrides[sourceTable]) {
      item.snapshotSplitColumn = input.tableOverrides[sourceTable]
    }
    return item
  })
  return {
    connectorType, datasourceId: input.datasourceId, config,
    dataSourceOption: { databases: [sourceDatabase], tables: names },
  }
}

// 仅对通过预检的表生成执行参数，保留被排除的勾选项供下次编辑。
export async function buildStreaming(snapshot, preview) {
  const { source, sink, runConfig: run } = snapshot
  const input = source.config
  const output = sink.config
  const serverId = validateCdcSource(input, run.sourceParallelism, source.connectorId, sink.connectorId)
  if (serverId) input.serverId = serverId
  else delete input.serverId
  validateRealtimeWrite(output, input)
  const { code, data, msg } = await preview(snapshot)
  if (Number(code) !== 200 || !data?.capabilities?.multiTableRead) throw new Error(msg || '整库实时预检失败')
  if (!data.tables?.length) throw new Error('没有可同步的主键表，请调整同步范围')
  snapshot.excludedTables = data.excludedTables || []
  const reader = buildCdcSource(source, data)
  const sinkConfig = buildJdbcReplicaSinkConfig(output, sink.connectorId, data)
  // 按预检顺序保留有效表的分片和过滤，过滤路径与 CDC 完全一致。
  const rules = []
  const filters = Object.create(null)
  const overrides = Object.create(null)
  snapshot.sourceTables = data.tables.map(({ sourceTable, targetTable, primaryKeys, createTable }, index) => {
    const { table, snapshotSplitColumn } = reader.config['table-names-config'][index]
    if (snapshotSplitColumn) overrides[sourceTable] = snapshotSplitColumn
    if (input.tableFilters && Object.hasOwn(input.tableFilters, sourceTable)) {
      const condition = input.tableFilters[sourceTable]
      filters[sourceTable] = condition
      rules.push({ table_path: table, query: 'SELECT * FROM DUAL WHERE ' + condition })
    }
    return { tableName: sourceTable, targetTable, primaryKeys, createTable }
  })
  if (input.tableOverrides) input.tableOverrides = overrides
  if (rules.length) input.tableFilters = filters
  else delete input.tableFilters

  const transforms = []
  if (!CAPTURE_EVENTS.every(event => input.captureEvents.includes(event))) {
    const kinds = input.captureEvents.filter(event => event !== 'UPDATE')
    if (input.captureEvents.includes('UPDATE')) kinds.push('UPDATE_BEFORE', 'UPDATE_AFTER')
    transforms.push({ connectorType: 'FilterRowKind', config: { include_kinds: kinds } })
  }
  if (rules.length) {
    transforms.push({
      connectorType: 'Sql',
      config: { query: 'SELECT * FROM DUAL', table_match_regex: '(?!)', table_transform: rules },
    })
  }
  // 前后缀已在 JDBC 表名模板中，不能在转换中重复添加。
  if (output.caseMode && output.caseMode !== 'KEEP') {
    transforms.push({ connectorType: 'TableRename', config: { convert_case: output.caseMode } })
  }
  const env = { parallelism: run.parallelism, 'job.name': snapshot.name, 'job.retry.times': run.autoRestore ? run.maxRestoreTimes : 0 }
  if (run.checkpointEnabled) {
    env['checkpoint.interval'] = run.checkpointInterval * 1000
    env['checkpoint.timeout'] = run.checkpointTimeout * 1000
  }
  if (run.autoRestore) env['job.retry.interval.seconds'] = run.restoreDelay
  if (input.readRate > 0) env['read_limit.rows_per_second'] = input.readRate
  return {
    executionMode: 'STREAMING',
    env,
    source: reader,
    transforms,
    sink: { connectorType: 'Jdbc', datasourceId: output.datasourceId, config: sinkConfig },
  }
}
