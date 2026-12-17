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

export const DORIS_CREATE_DEFAULTS = {
  create_table_model: 'UNIQUE',
  create_table_buckets: 8,
  create_table_replicas: 1,
}

/** 生成页面预览与 SeaTunnel 提交共用的自动建表模板。 */
export function buildDorisCreateTemplate(form, fields, { preview = false } = {}) {
  const {
    create_table_model: selectedModel = DORIS_CREATE_DEFAULTS.create_table_model,
    create_table_key_columns: keys,
    create_table_buckets: bucketCount = DORIS_CREATE_DEFAULTS.create_table_buckets,
    create_table_replicas: replicaCount = DORIS_CREATE_DEFAULTS.create_table_replicas,
  } = form
  const validModel = selectedModel === 'UNIQUE' || selectedModel === 'DUPLICATE'
  if (!preview && !validModel) throw new Error('请选择 Doris 表模型')
  const model = validModel ? selectedModel : DORIS_CREATE_DEFAULTS.create_table_model
  const hasKeys = Array.isArray(keys) && keys.length > 0
  if (!preview && !hasKeys) {
    throw new Error(model === 'UNIQUE' ? '请选择唯一键字段' : '请选择排序键字段')
  }

  const fieldNames = new Set(fields.map((field) => field.name).filter(Boolean))
  const validKeys = hasKeys && new Set(keys).size === keys.length && keys.every((key) => fieldNames.has(key))
  if (!preview && !validKeys) {
    throw new Error('建表 Key 必须出现在字段映射的目标字段中，且不能重复')
  }
  const buckets = Number(bucketCount)
  const replicas = Number(replicaCount)
  const validBuckets = Number.isSafeInteger(buckets) && buckets >= 1 && buckets <= 1024
  const validReplicas = Number.isSafeInteger(replicas) && replicas >= 1 && replicas <= 10
  if (!preview && !validBuckets) throw new Error('分桶数量必须是 1 至 1024 之间的整数')
  if (!preview && !validReplicas) throw new Error('副本数量必须是 1 至 10 之间的整数')

  const keyColumns = validKeys ? keys.map((key) => '`' + key.replaceAll('`', '``') + '`') : ['${key_columns}']
  // SeaTunnel 补齐显式 Key 的列定义，剩余字段由 rowtype_fields 展开。
  const columns = [...keyColumns]
  if (!validKeys || fieldNames.size > keyColumns.length) columns.push('${rowtype_fields}')
  const keyList = keyColumns.join(', ')
  return [
    'CREATE TABLE IF NOT EXISTS `${database}`.`${table}` (',
    columns.map((column) => `  ${column}`).join(',\n'),
    ') ENGINE=OLAP',
    `${model} KEY (${keyList})`,
    `DISTRIBUTED BY HASH (${keyList}) BUCKETS ${validBuckets ? buckets : DORIS_CREATE_DEFAULTS.create_table_buckets}`,
    `PROPERTIES ("replication_num" = "${validReplicas ? replicas : DORIS_CREATE_DEFAULTS.create_table_replicas}")`,
  ].join('\n')
}
