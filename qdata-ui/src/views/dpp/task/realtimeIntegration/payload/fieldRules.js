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
 * @file fieldRules.js
 * @description 将字段处理规则转换为映射后按顺序执行的 SQL 转换。
 */
/**
 * 转义 SQL 字符串字面量。
 * @param {*} value 原始值
 * @returns {string} 带单引号的 SQL 字面量
 */
const quote = (value) => `'${String(value).replaceAll("'", "''")}'`
/**
 * 转义映射后的 SQL 字段标识符。
 * @param {string} value 字段名称
 * @returns {string} 带反引号的字段名称
 */
const identifier = (value) => `\`${String(value).replaceAll('`', '``')}\``

/**
 * 校验并返回 SQL 数值字面量。
 * @param {*} value 页面数值
 * @returns {string} 数值文本
 * @throws {Error} 数值格式无效
 */
function numeric(value) {
  if (!/^-?\d+(\.\d+)?$/.test(String(value))) throw new Error('字段规则需要有效数值')
  return String(value)
}

/**
 * 构建逐行表达式。未知或无法等价转换的规则禁止生成请求。
 */
/**
 * 按规则配置构建逐行 SQL 表达式。
 * @param {Object} rule 页面规则及配置
 * @param {string} field 已转义的目标字段
 * @returns {string} SQL 表达式
 * @throws {Error} 规则未支持或参数无效
 */
function expression(rule, field) {
  const c = rule.config || {}
  switch (rule.ruleCode) {
    case '001': {
      if (!['1', '2', '3'].includes(c.handleType)) throw new Error('数值边界处理方式无效')
      const clauses = []
      if (c.handleType !== '3') clauses.push(`WHEN ${field} < ${numeric(c.min)} THEN ${numeric(c.min)}`)
      if (c.handleType !== '2') clauses.push(`WHEN ${field} > ${numeric(c.max)} THEN ${numeric(c.max)}`)
      if (c.handleType === '1' && Number(c.min) > Number(c.max)) throw new Error('最小值不能大于最大值')
      return `CASE ${clauses.join(' ')} ELSE ${field} END`
    }
    case '008': {
      const digits = Number(c.stringValue)
      if (c.stringValue === '' || !Number.isInteger(digits) || digits < 0 || digits > 30) throw new Error('小数位数必须为 0 到 30 的整数')
      return `ROUND(${field}, ${digits})`
    }
    case '010': {
      const value = quote(c.stringValue ?? '')
      const length = Array.from(String(c.stringValue ?? '')).length
      switch (c.handleType) {
        case '1': return `CONCAT(${value}, ${field})`
        case '2': return `CONCAT(${field}, ${value})`
        case '3': return `CASE WHEN SUBSTRING(${field}, 1, ${length}) = ${value} THEN SUBSTRING(${field}, ${length + 1}) ELSE ${field} END`
        case '4': return `CASE WHEN SUBSTRING(${field}, CHAR_LENGTH(${field}) - ${length} + 1) = ${value} THEN SUBSTRING(${field}, 1, CHAR_LENGTH(${field}) - ${length}) ELSE ${field} END`
        default: throw new Error('前缀/后缀处理方式无效')
      }
    }
    case '002': {
      if (!['1', '2'].includes(c.mode) || !Array.isArray(c.allowed) || !c.allowed.length) throw new Error('字段值替换模式或清洗值无效')
      const normalize = (v) => c.ignoreCase === '1' ? `LOWER(${c.caseSensitive === '1' ? `TRIM(${v})` : v})` : c.caseSensitive === '1' ? `TRIM(${v})` : v
      const match = `${normalize(field)} ${c.mode === '1' ? 'NOT IN' : 'IN'} (${c.allowed.map(v => normalize(quote(v))).join(', ')})`
      return `CASE ${c.ignoreNullValue === '2' ? `WHEN ${field} IS NULL THEN ${quote(c.defaultValue ?? '')} ` : ''}WHEN ${match} THEN ${quote(c.defaultValue ?? '')} ELSE ${field} END`
    }
    default: throw new Error(`字段规则 ${rule.ruleCode} 尚无已确认的执行转换协议，不能生成提交参数`)
  }
}

/**
 * @param {Object} task 页面任务
 * @param {Object} mapper 来源名到目标名映射
 * @returns {Array} 有序转换
 * @throws {Error} 规则无效或字段未映射
 */
export function buildFieldRuleTransforms(task, mapper) {
  return (task.fieldRules || []).map((rule) => {
    const source = task.source.fields.find(item => item.id === rule.field)
    const target = source && mapper[source.name]
    if (!target) throw new Error(`字段规则 ${rule.name || rule.ruleCode} 的来源字段未映射到目标字段`)
    const value = expression(rule, identifier(target))
    const columns = Object.values(mapper).map(name => `${name === target ? value : identifier(name)} AS ${identifier(name)}`)
    return { connectorType: 'Sql', config: { query: `SELECT ${columns.join(', ')} FROM source` } }
  })
}
