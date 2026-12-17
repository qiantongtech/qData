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
 * @description MySQL、Oracle 的 CDC 参数映射；具体协议以 docs/params 中 JSON 和说明为准。
 * @author lhy
 * @created 2026-11-04
 */
import { buildTableOptions, collectUnmapped, createEndpointParams, mapConfig, mergeAdvanced } from '../../payload/adapterUtils.js'
import { buildSapHanaSinkTableConfig, qualifyTableSelection } from '../../../offlineIntegration/payload/adapterUtils.js'

const SOURCE_TYPES = {
  'server-id': 'string', 'read_limit_rows_per_second': 'number', snapshot_fetch_size: 'number',
  incremental_snapshot_chunk_size: 'number', incremental_snapshot_snapshot_column: 'string',
  start_time: 'string', where_condition: 'string', query: 'string',
}
const SINK_TYPES = {
  batch_size: 'number', batch_interval_ms: 'number', max_retries: 'number', retry_interval_seconds: 'number',
  primary_keys: 'array', enable_upsert: 'boolean', enable_delete: 'boolean', is_exactly_once: 'boolean',
  field_ide: 'string', schema_save_mode: 'string', data_save_mode: 'string',
}

// 增量起点到 CDC 启动模式的取值映射
const SCAN_START_MODES = { LATEST: 'latest', EARLIEST: 'earliest', TIMESTAMP: 'timestamp' }

/**
 * 组装 JDBC 输入。
 * @param {Object} form 有效表单
 * @param {Object} context 字段及诊断上下文
 * @returns {Object} source
 */
export function buildJdbcSource(form, context) {
  const config = mapConfig(form, {
    server_id: ['server-id', 'string'],
    read_limit: ['read_limit_rows_per_second', 'number'],
    snapshot_split_column: ['incremental_snapshot_snapshot_column', 'string'],
    snapshot_split_size: ['incremental_snapshot_chunk_size', 'number'],
    snapshot_fetch_size: ['snapshot_fetch_size', 'number'],
    scan_start_time: ['start_time', 'string'],
  })
  config.scan_startup_mode = SCAN_START_MODES[form.scan_start] || 'latest'
  // 仅增量不读快照, 全量阶段是否执行由读取方式决定
  config.incremental_snapshot_enabled = form.read_mode !== 'INCREMENT_ONLY'
  const endpoint = createEndpointParams('Jdbc', form, mergeAdvanced(config, form.advancedConfig, SOURCE_TYPES, context))
  endpoint.dataSourceOption = qualifyTableSelection(buildTableOptions(form, 'source'), form)
  endpoint.selectTableFields = { all: form.field_mode !== 'custom', tableFields: context.sourceFieldNames }
  collectUnmapped(form, ['database', 'database_scope', 'tables', 'field_mode', 'selected_fields', 'read_mode', 'scan_start', 'scan_start_time', 'read_limit', 'server_id', 'snapshot_split_column', 'snapshot_split_size', 'snapshot_fetch_size', 'capture_events', 'ddl_sync_enabled', 'ddl_sync_scope'], context)
  return endpoint
}

export function buildRelationalJdbcSink(form, context, { withSchema = false, flatSchema = false, sapHana = false } = {}) {
  const selection = buildTableOptions(form, 'sink')
  const tableConfig = sapHana && buildSapHanaSinkTableConfig(selection, form)
  const options = !sapHana && qualifyTableSelection(selection, form, { withSchema, flatSchema, includeDatabase: false, bareTable: !withSchema })
  if (options && (!options.databases.length || !options.tables.length)) throw new Error('请选择目标数据库并配置目标表')
  const fields = new Set(context.fields.map((field) => field.name))
  if (form.write_mode === 'upsert' && (!form.update_keys?.length || form.update_keys.some((key) => !fields.has(key)))) {
    throw new Error('更新匹配键必须包含在目标字段映射中')
  }
  const advancedConfig = (form.advancedConfig || []).filter(({ name }) =>
    !['stream_load_buffer_size', 'sink.label_prefix', 'sink.max_retries'].includes(name) &&
    (!withSchema || name !== 'rewriteBatchedStatements')
  )
  const endpoint = buildJdbcSink({ ...form, advancedConfig }, context)
  if (sapHana) Object.assign(endpoint.config, { ...tableConfig, generate_sink_sql: true })
  else endpoint.dataSourceOption = options
  return endpoint
}

/**
 * 组装 JDBC 输出。
 * @param {Object} form 有效表单
 * @param {Object} context 诊断上下文
 * @returns {Object} sink
 */
export function buildJdbcSink(form, context) {
  const config = mapConfig(form, {
    batch_size: ['batch_size', 'number'],
    batch_interval: ['batch_interval_ms', 'number'],
    retry_times: ['max_retries', 'number'],
  })
  // 更新写入使用所选匹配键，追加写入关闭 upsert。
  config.enable_upsert = form.write_mode === 'upsert'
  if (config.enable_upsert) config.primary_keys = [...(form.update_keys || [])]
  config.data_save_mode = 'APPEND_DATA'
  // 本地参数说明定义：不存在时创建，已存在则跳过；两种页面选表方式使用同一枚举。
  config.schema_save_mode = 'CREATE_SCHEMA_WHEN_NOT_EXIST'
  const endpoint = createEndpointParams('Jdbc', form, mergeAdvanced(config, form.advancedConfig, SINK_TYPES, context))
  collectUnmapped(form, ['database', 'database_scope', 'targetDatabase', 'targetSchema', 'target_table_mode', 'target_table', 'target_table_name', 'write_mode', 'update_keys', 'batch_size', 'batch_interval', 'retry_times'], context)
  return endpoint
}
