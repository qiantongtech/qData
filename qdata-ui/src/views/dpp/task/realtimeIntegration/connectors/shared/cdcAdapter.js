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

// 将实时任务的 CDC 输入表单转换为 SeaTunnel 来源端点参数，包括库表、启动模式和插件配置。
import { buildTableOptions, convertValue, createEndpointParams, hasValue, mapConfig } from '../../payload/adapterUtils.js'
import { qualifyTableSelection } from '../../../offlineIntegration/payload/adapterUtils.js'
import { canConfigureDdlSync } from '../../model.js'

const START_MODES = { LATEST: 'latest', EARLIEST: 'earliest', TIMESTAMP: 'timestamp' }
const CAPTURE_OPERATIONS = { INSERT: 'c', UPDATE: 'u', DELETE: 'd' }
const DDL_EVENTS = {
  ADD_COLUMN: 'add.column',
  DROP_COLUMN: 'drop.column',
  RENAME_COLUMN: 'change.column',
  ALTER_COLUMN_TYPE: 'modify.column',
}
const COMMON_ADVANCED_TYPES = {
  'server-time-zone': 'string',
  'incremental.parallelism': 'number',
  'connect.timeout.ms': 'number',
  'connect.max-retries': 'number',
  'connection.pool.size': 'number',
  'enable_concurrent_read': 'boolean',
  debezium: 'object',
}

/** 校验并规范化页面必填的 MySQL CDC server-id。 */
export function normalizeMysqlServerId(value) {
  const serverId = String(value ?? '').trim()
  if (!serverId) throw new Error('请输入采集标识，例如 5400 或 5400-5500')
  if (!/^\d+(?:-\d+)?$/.test(serverId)) {
    throw new Error('采集标识请填写单个数字或数字区间，例如 5400 或 5400-5500，中间使用英文短横线且不含空格')
  }
  const ids = serverId.split('-').map(Number)
  if (ids.some((id) => !Number.isSafeInteger(id) || id < 1 || id > 4294967295)) {
    throw new Error('采集标识的每个数字须为 1 至 4294967295 之间的整数')
  }
  if (ids.length === 2 && ids[0] > ids[1]) {
    throw new Error('采集标识区间的起始值不能大于结束值，例如 1000-1001')
  }
  return ids.join('-')
}

export function buildCdcSource(connectorType, form, {
  withSchema = false, startModes, pdConnection = false, ddl = false, advancedTypes = {},
} = {}, sinkConnectorId) {
  const selection = buildTableOptions(form, 'source')
  // TiDB-CDC 的 database-name 和 table-name 分开传递。
  const dataSourceOption = qualifyTableSelection(selection, form, { withSchema, bareTable: connectorType === 'TiDB-CDC' })
  const [database] = dataSourceOption.databases
  if (!database || dataSourceOption.tables.length !== 1) throw new Error('实时输入需要选择一个数据库和一张表')
  const initial = form.read_mode !== 'INCREMENT_ONLY'
  const mode = initial ? 'initial' : START_MODES[form.scan_start]
  if (!initial && !startModes.includes(mode)) throw new Error('请选择该 CDC 数据源支持的增量起点')
  const config = { 'startup.mode': mode }
  if (mode === 'timestamp') {
    const timestamp = new Date(String(form.scan_start_time || '').replace(' ', 'T')).getTime()
    if (!Number.isFinite(timestamp)) throw new Error('请选择有效的增量起始时间')
    config['startup.timestamp'] = timestamp
  }
  if (connectorType === 'MySQL-CDC') {
    const serverId = normalizeMysqlServerId(form.server_id)
    if (serverId) config['server-id'] = serverId
  }
  if (initial && !pdConnection) {
    Object.assign(config, mapConfig(form, {
      snapshot_split_size: ['snapshot.split.size', 'number'],
      snapshot_fetch_size: ['snapshot.fetch.size', 'number'],
    }))
    if (form.snapshot_split_column) {
      const [qualifiedTable] = dataSourceOption.tables
      config['table-names-config'] = [{ table: qualifiedTable, snapshotSplitColumn: form.snapshot_split_column }]
    }
  }
  if (canConfigureDdlSync(form, { ddl }, sinkConnectorId) && form.ddl_sync_enabled != null) {
    config['schema-changes.enabled'] = form.ddl_sync_enabled === true || form.ddl_sync_enabled === 'true'
    if (config['schema-changes.enabled'] && form.ddl_sync_scope?.length) {
      config['schema-changes.include'] = form.ddl_sync_scope.map((event) => DDL_EVENTS[event])
    }
  }
  const supportedOptions = pdConnection ? advancedTypes : { ...COMMON_ADVANCED_TYPES, ...advancedTypes }
  const seen = new Set()
  for (const row of form.advancedConfig || []) {
    if (!hasValue(row.value)) continue
    const name = String(row.name || '').trim()
    // 兼容旧表单的预填行，快照参数统一由基础表单管理。
    if (!pdConnection && (name === 'snapshot.split.size' || name === 'snapshot.fetch.size')) continue
    const type = Object.hasOwn(supportedOptions, name) && supportedOptions[name]
    if (!type) throw new Error(`${connectorType} 不支持高级参数：${name || '（空）'}`)
    if (seen.has(name)) throw new Error(`高级参数重复：${name}`)
    seen.add(name)
    const value = convertValue(row.value, type, name)
    config[name] = name === 'debezium'
      ? Object.fromEntries(Object.entries(value).map(([key, entry]) => [key, String(entry)]))
      : value
  }
  if (!pdConnection && form.capture_events?.length) {
    const skippedOperations = Object.entries(CAPTURE_OPERATIONS)
      .filter(([event]) => !form.capture_events.includes(event))
      .map(([, operation]) => operation)
      .join(',')
    if (skippedOperations) {
      config.debezium = { ...config.debezium, 'skipped.operations': skippedOperations }
    }
  }
  if (connectorType === 'Postgres-CDC') {
    config.debezium = { ...config.debezium, 'publication.autocreate.mode': 'filtered' }
  }
  const endpoint = createEndpointParams(connectorType, form, config)
  if (pdConnection) {
    const addresses = form.pd_addresses?.split(',').map((address) => address.trim()).join(',')
    if (!addresses || addresses.split(',').some((address) => !address)) throw new Error('请输入 TiDB PD 地址')
    // 连接凭证仍用 PD 地址直连；datasourceId 保留用于数据源校验与链路追溯。
    endpoint.datasourceConfig['pd-addresses'] = addresses
  }
  return { ...endpoint, dataSourceOption }
}
