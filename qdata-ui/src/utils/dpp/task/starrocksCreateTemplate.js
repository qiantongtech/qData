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

// 自动建表可选的表模型, 与 StarRocks 建表语句的 KEY 类型一一对应
export const STARROCKS_CREATE_MODELS = [
  { label: '主键模型（Primary Key）', value: 'PRIMARY' },
  { label: '明细模型（Duplicate Key）', value: 'DUPLICATE' },
  { label: '更新模型（Unique Key）', value: 'UNIQUE' },
]

export const STARROCKS_CREATE_DEFAULTS = {
  create_table_model: 'PRIMARY',
  create_table_key_columns: [],
  create_table_buckets: 8,
  create_table_replicas: 1,
}

function validateInteger(value, label, min, max) {
  const number = Number(value)
  if (typeof value === 'boolean' || !Number.isSafeInteger(number) || number < min || number > max) {
    throw new Error(`${label}必须是 ${min} 至 ${max} 之间的整数`)
  }
}

export function validateStarRocksCreateOptions(form, bucketMax = 1024) {
  if (!STARROCKS_CREATE_MODELS.some(({ value }) => value === form.create_table_model)) {
    throw new Error('请选择表模型')
  }
  const keys = Array.isArray(form.create_table_key_columns) ? form.create_table_key_columns.filter(Boolean) : []
  if (!keys.length) throw new Error('请选择键字段')
  validateInteger(form.create_table_buckets, '分桶数量', 1, bucketMax)
  validateInteger(form.create_table_replicas, '副本数量', 1, 10)
}

function quoteIdentifier(name) {
  return '`' + String(name).replaceAll('`', '``') + '`'
}

function starRocksKeyType(field, model, {
  requireKnownPrimaryKeyScale = false,
  assumeBigIntForUnknownPrimaryKeyScale = false,
} = {}) {
  const type = String(field.type ?? '').trim().toUpperCase()
  if (/^(?:TINYINT|SMALLINT|INT|INTEGER|BIGINT|LARGEINT)(?:\(\d+\))?$/.test(type)) {
    return type.split('(')[0].replace('INTEGER', 'INT')
  }
  if (type === 'BOOL' || type === 'BOOLEAN') return 'BOOLEAN'
  if (type === 'DATE') return 'DATE'
  if (/^(?:DATETIME|TIMESTAMP)(?:\(\d+\))?(?: WITHOUT TIME ZONE)?$/.test(type)) return 'DATETIME'
  const stringType = /^(?:N?CHAR|N?VARCHAR2?)(?:\(\s*(\d+)\s*\))?$/.exec(type)
  if (stringType) {
    const length = Number(stringType[1] ?? field.length ?? field.precision)
    if (Number.isSafeInteger(length) && length > 0 && length <= 1048576) return `VARCHAR(${length})`
  }
  const decimal = /^(?:DECIMAL(?:V2|V3|32|64|128|256)?|NUMERIC|NUMBER)(?:\s*\(\s*(\d+)(?:\s*,\s*(\d+))?\s*\))?$/.exec(type)
  if (decimal) {
    const precision = Number(decimal[1] ?? field.precision ?? field.length)
    const scaleValue = decimal[2] ?? field.scale
    if (model === 'PRIMARY' && !decimal[1] && (scaleValue == null || String(scaleValue).trim() === '')) {
      if (assumeBigIntForUnknownPrimaryKeyScale) return 'BIGINT'
      if (requireKnownPrimaryKeyScale) return ''
    }
    const scale = Number(scaleValue ?? 0)
    if (Number.isInteger(precision) && Number.isInteger(scale) && precision > 0 && scale >= 0 && scale <= precision) {
      if (model !== 'PRIMARY') return `DECIMAL(${precision}, ${scale})`
      if (scale === 0 && precision <= 38) return precision <= 18 ? 'BIGINT' : 'LARGEINT'
    }
  }
  return ''
}

export function isStarRocksCreateKeyField(field, model) {
  return !getStarRocksCreateKeyIssue(field, model)
}

export function getStarRocksCreateKeyIssue(field, model, { allowNullableSourcePrimaryKey = false } = {}) {
  if (!field?.name) return '字段不存在'
  if (!starRocksKeyType(field, model)) return '字段类型不支持所选表模型'
  const allowsNullableSource = model === 'DUPLICATE' || (model === 'PRIMARY' && allowNullableSourcePrimaryKey)
  if (!allowsNullableSource && field.nullable !== false) return '键字段必须为非空字段'
  return ''
}

/** 主键和唯一键优先选来源主键，明细模型优先选时间或整数列。 */
export function recommendStarRocksCreateKey(model, fields) {
  const candidates = fields.filter((field) => isStarRocksCreateKeyField(field, model))
  const preferred = model === 'DUPLICATE'
    ? candidates.find(({ type }) => /^(DATE|DATETIME)/i.test(type)) ||
      candidates.find(({ type }) => /^(BIGINT|INT|SMALLINT|TINYINT)/i.test(type)) ||
      candidates.find(({ type }) => /^VARCHAR/i.test(type))
    : candidates.find(({ primaryKey }) => primaryKey)
  return preferred?.name || candidates[0]?.name || ''
}

/** 生成页面预览与任务提交共用的 StarRocks 建表模板。 */
export function buildStarRocksCreateTemplate(raw, fields, {
  preview = false,
  useClusterDefaults = false,
  bucketMax = 1024,
  allowNullableSourcePrimaryKey = false,
  requireKnownPrimaryKeyScale = false,
  assumeBigIntForUnknownPrimaryKeyScale = false,
} = {}) {
  const form = { ...STARROCKS_CREATE_DEFAULTS, ...raw }
  const useDefaultBuckets = useClusterDefaults && raw.create_table_buckets == null
  const useDefaultReplicas = useClusterDefaults && raw.create_table_replicas == null
  if (useDefaultBuckets) form.create_table_buckets = STARROCKS_CREATE_DEFAULTS.create_table_buckets
  if (useDefaultReplicas) form.create_table_replicas = STARROCKS_CREATE_DEFAULTS.create_table_replicas
  const { database, target_table_name: table, create_table_model: model } = form
  const keys = Array.isArray(form.create_table_key_columns) ? form.create_table_key_columns.filter(Boolean) : []
  const columns = new Map(fields.filter(({ name }) => name).map((field) => [field.name, field]))
  if (!preview) {
    validateStarRocksCreateOptions(form, bucketMax)
    if (new Set(keys).size !== keys.length || keys.some((key) => !columns.has(key))) {
      throw new Error('StarRocks 建表键字段必须出现在字段映射的目标字段中，且不能重复')
    }
  }

  const keyNames = keys.map(quoteIdentifier)
  const keyDefinitions = keys.map((key, index) => {
    const field = columns.get(key)
    const type = field && starRocksKeyType(field, model, {
      requireKnownPrimaryKeyScale,
      assumeBigIntForUnknownPrimaryKeyScale,
    })
    const issue = !preview && getStarRocksCreateKeyIssue(field, model, { allowNullableSourcePrimaryKey })
    if (issue) {
      throw new Error(`StarRocks 键字段 ${key}：${issue}`)
    }
    if (!preview && !type) {
      throw new Error(`StarRocks 键字段 ${key}：来源数字列的小数位未知，无法确认能无损转换为整数`)
    }
    const nullability = model === 'DUPLICATE' && field?.nullable !== false ? 'NULL' : 'NOT NULL'
    return `${keyNames[index]} ${type || '${key_type}'} ${nullability}`
  })
  const keyList = keyNames.join(', ') || '${key_columns}'
  if (!keys.length || columns.size > keys.length || keys.some((key) => !columns.has(key))) {
    keyDefinitions.push('${rowtype_fields}')
  }
  const buckets = Number(form.create_table_buckets ?? STARROCKS_CREATE_DEFAULTS.create_table_buckets)
  const replicas = Number(form.create_table_replicas ?? STARROCKS_CREATE_DEFAULTS.create_table_replicas)
  const tablePath = [
    quoteIdentifier(preview && database ? database : '${database}'),
    quoteIdentifier(preview && table ? table : '${table}'),
  ].join('.')
  return [
    `CREATE TABLE IF NOT EXISTS ${tablePath} (`,
    keyDefinitions.map((column) => `  ${column}`).join(',\n'),
    ') ENGINE=OLAP',
    `${model || STARROCKS_CREATE_DEFAULTS.create_table_model} KEY (${keyList})`,
    `DISTRIBUTED BY HASH (${keyList})${useDefaultBuckets ? '' : ` BUCKETS ${buckets}`}`,
    ...(useDefaultReplicas ? [] : [`PROPERTIES ("replication_num" = "${replicas}")`]),
  ].join('\n')
}
