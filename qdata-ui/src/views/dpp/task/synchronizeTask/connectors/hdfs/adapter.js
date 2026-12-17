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
 * @description HDFS 已明确字段适配，其他原型字段保留在诊断列表。
 * @author lhy
 * @created 2026-11-04
 */
import { collectUnmapped, createEndpointParams, mapConfig, mergeAdvanced } from '../../payload/adapterUtils.js'

/**
 * 构建 HDFS 端点。
 * @param {Object} form 表单
 * @param {Object} context 上下文
 * @param {string} direction 方向
 * @returns {Object} 端点
 */
function buildEndpoint(form, context, direction) {
  const mappings = { path: ['path', 'string'], file_format_type: ['file_format_type', 'string'], field_delimiter: ['field_delimiter', 'string'] }
  if (direction === 'sink') mappings.batch_size = ['batch_size', 'number']
  const config = mapConfig(form, mappings)
  if (config.file_format_type) config.file_format_type = config.file_format_type.toUpperCase()
  config.schema = { columns: context.fields.map(({ name, type, nullable }) => ({ name, type, nullable: nullable ?? true })) }
  const consumed = [...Object.keys(mappings), 'schema']
  if (direction === 'sink' && form.write_pattern === 'append') {
    config.data_save_mode = 'APPEND_DATA'
    consumed.push('write_pattern')
  }
  const types = { path: 'string', file_format_type: 'string', field_delimiter: 'string', schema: 'object', ...(direction === 'source' ? { skip_header_row_number: 'number', enable_file_split: 'boolean' } : { batch_size: 'number', enable_header_write: 'boolean', schema_save_mode: 'string', data_save_mode: 'string' }) }
  collectUnmapped(form, consumed, context)
  return createEndpointParams('HdfsFile', form, mergeAdvanced(config, form.advancedConfig, types, context))
}

export default {
  source: (form, context) => buildEndpoint(form, context, 'source'),
  sink: (form, context) => buildEndpoint(form, context, 'sink'),
}
