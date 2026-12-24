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
 * @description Kafka 已明确字段适配，起止时间策略待合同补齐。
 * @author lhy
 * @created 2026-11-04
 */
import { collectUnmapped, createEndpointParams, mapConfig, mergeAdvanced } from '../../payload/adapterUtils.js'

/**
 * 构建 Kafka 端点。
 * @param {Object} form 表单
 * @param {Object} context 上下文
 * @param {string} direction 方向
 * @returns {Object} 端点
 */
function buildEndpoint(form, context, direction) {
  const mappings = { topic: ['topic', 'string'] }
  if (direction === 'source') mappings.consumer_group = ['consumer.group', 'string']
  else Object.assign(mappings, { format: ['format', 'string'], key_columns: ['partition_key_fields', 'array'] })
  const config = mapConfig(form, mappings)
  if (config.format) config.format = config.format.toUpperCase()
  config.schema = { columns: context.fields.map(({ name, type, nullable }) => ({ name, type, nullable: nullable ?? true })) }
  const types = { topic: 'string', format: 'string', 'kafka.config': 'object', schema: 'object', ...(direction === 'source' ? { 'consumer.group': 'string', start_mode: 'string', commit_on_checkpoint: 'boolean' } : { semantics: 'string', partition_key_fields: 'array', transaction_prefix: 'string' }) }
  collectUnmapped(form, [...Object.keys(mappings), 'schema'], context)
  return createEndpointParams('Kafka', form, mergeAdvanced(config, form.advancedConfig, types, context))
}

export default {
  source: (form, context) => buildEndpoint(form, context, 'source'),
  sink: (form, context) => buildEndpoint(form, context, 'sink'),
}
