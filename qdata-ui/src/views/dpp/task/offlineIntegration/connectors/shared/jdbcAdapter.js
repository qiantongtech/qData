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
import { buildTableOptions, collectUnmapped, createEndpointParams, hasValue, mapConfig, convertValue } from '../../payload/adapterUtils.js'
import { sourceTypes, sinkTypes } from './jdbcOptions.js'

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
  if (form.read_mode !== 'sql') {
    if (merged.table_list || merged.use_regex === true) throw new Error('表读取仅支持单表，请移除扩展参数中的多表或正则匹配参数')
    merged.use_regex = false
    endpoint.dataSourceOption = buildTableOptions(form, 'source')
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
  if (automatic) endpoint.dataSourceOption = buildTableOptions(form, 'sink')
  collectUnmapped(form, ['jdbcAdvancedInitialized', 'database', 'database_scope', 'target_table_mode', 'target_table', 'target_table_name', 'write_mode', 'update_keys', 'batch_size', 'batch_interval', 'retry_times', 'field_ide', 'sql_mode', 'query_sql', 'data_save_mode', 'schema_save_mode', 'enable_upsert', 'custom_sql', 'is_exactly_once', 'xa_data_source_class_name'], context)
  return endpoint
}
