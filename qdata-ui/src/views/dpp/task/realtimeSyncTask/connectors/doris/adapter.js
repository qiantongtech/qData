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
 * @description Doris 参数适配，未对齐的 JDBC 表单项单独报告。
 * @author lhy
 * @created 2026-11-04
 */
import { buildTableOptions, collectUnmapped, createEndpointParams, mapConfig, mergeAdvanced } from '../../payload/adapterUtils.js'

/**
 * 构建 Doris 端点。
 * @param {Object} form 表单
 * @param {Object} context 上下文
 * @param {string} direction 方向
 * @returns {Object} 端点
 */
function buildEndpoint(form, context, direction) {
  const mappings = direction === 'source' ? { fetch_size: ['doris.batch.size', 'number'] } : { retry_times: ['sink.max-retries', 'number'] }
  const types = direction === 'source'
    ? { 'doris.batch.size': 'number', 'doris.request.query.timeout.s': 'number', 'doris.request.read.timeout.ms': 'number', 'doris.request.connect.timeout.ms': 'number' }
    : { 'sink.label-prefix': 'string', 'sink.enable-2pc': 'boolean', 'sink.max-retries': 'number', 'sink.buffer-size': 'number', 'sink.buffer-count': 'number', needs_unsupported_type_casting: 'boolean', schema_save_mode: 'string', data_save_mode: 'string', 'doris.config': 'object' }
  const config = mapConfig(form, mappings)
  const consumed = ['database', ...Object.keys(mappings)]
  if (direction === 'sink') {
    if (form.write_mode === 'insert' || form.write_mode === 'append') {
      config.data_save_mode = 'APPEND_DATA'
      consumed.push('write_mode')
    }
    if (form.target_table_mode === 'new') {
      config.schema_save_mode = 'CREATE_SCHEMA_WHEN_NOT_EXIST'
      consumed.push('target_table_mode')
    }
    consumed.push('target_table', 'target_table_name')
  } else if (form.read_mode === 'table') consumed.push('tables', 'read_mode')
  const endpoint = createEndpointParams('Doris', form, mergeAdvanced(config, form.advancedConfig, types, context))
  if (direction === 'sink' || form.read_mode === 'table') endpoint.dataSourceOption = buildTableOptions(form, direction)
  collectUnmapped(form, consumed, context)
  return endpoint
}

export default {
  source: (form, context) => buildEndpoint(form, context, 'source'),
  sink: (form, context) => buildEndpoint(form, context, 'sink'),
}
