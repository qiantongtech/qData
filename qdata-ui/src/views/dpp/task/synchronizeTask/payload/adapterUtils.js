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
 * @file adapterUtils.js
 * @description 参数适配公共工具：类型转换、白名单、高级参数及未转换项收集。
 */

/**
 * 判断是否具有有效值，保留 0 和 false。
 * @param {*} value 值
 * @returns {boolean} 是否有值
 */
export function hasValue(value) {
  return value !== undefined && value !== null && value !== ''
}

/**
 * 转换明确声明的参数类型。
 * @param {*} value 值
 * @param {string} type 类型
 * @param {string} key 参数名
 * @returns {*} 转换结果
 * @throws {Error} 参数类型不合法
 */
export function convertValue(value, type, key) {
  if (type === 'number') {
    if (typeof value === 'boolean' || !String(value).trim() || !Number.isFinite(Number(value))) throw new Error(`${key} 必须是数字`)
    return Number(value)
  }
  if (type === 'boolean') {
    if (value === true || value === 'true') return true
    if (value === false || value === 'false') return false
    throw new Error(`${key} 必须是 true 或 false`)
  }
  if (type === 'object' || type === 'array') {
    let parsed
    try { parsed = typeof value === 'string' ? JSON.parse(value) : value } catch { throw new Error(`${key} 必须是有效 JSON`) }
    if (!parsed || (type === 'array' ? !Array.isArray(parsed) : typeof parsed !== 'object' || Array.isArray(parsed))) throw new Error(`${key} 必须是 ${type}`)
    return JSON.parse(JSON.stringify(parsed))
  }
  return String(value)
}

/**
 * 按映射表取插件参数。
 * @param {Object} form 表单
 * @param {Object} mappings 字段映射
 * @returns {Object} 插件配置
 */
export function mapConfig(form, mappings) {
  return Object.fromEntries(Object.entries(mappings).filter(([key]) => hasValue(form[key])).map(([key, [target, type]]) => [target, convertValue(form[key], type, target)]))
}

/**
 * 高级参数保留原键名，统一写入 properties；已声明参数转换类型，其余保留原值。
 * @param {Object} base 基础参数
 * @param {Array} rows 高级参数
 * @param {Object} types 类型声明
 * @returns {Object} 新配置
 * @throws {Error} 参数重名或类型错误
 */
export function mergeAdvanced(base, rows = [], types = {}, context) {
  const properties = Object.create(null)
  const seen = new Set()
  rows.forEach((row) => {
    const name = String(row.name || '').trim()
    if (!name && !hasValue(row.value)) return
    if (!name) throw new Error('高级参数名称不能为空')
    if (seen.has(name)) throw new Error(`高级参数重复：${name}`)
    seen.add(name)
    if (!hasValue(row.value)) return
    properties[name] = Object.hasOwn(types, name) ? convertValue(row.value, types[name], name) : row.value
  })
  return { ...base, properties: { ...properties } }
}

/**
 * 记录未参与转换的非空表单字段。
 * @param {Object} form 表单
 * @param {Array} consumed 已处理字段
 * @param {Object} context 收集器
 */
export function collectUnmapped(form, consumed, context) {
  const common = ['datasourceId', 'datasourceName', 'datasourceType', 'datasourceConfig', 'advancedConfig']
  const accepted = new Set([...common, ...consumed])
  Object.entries(form).forEach(([key, value]) => {
    if (accepted.has(key) || !hasValue(value) || (Array.isArray(value) && !value.length)) return
    context.pending(key, value, '当前参数合同尚未建立映射，保留供后续调整')
  })
}

/**
 * 构建端点公共结构，连接凭证由平台数据源 ID 解析。
 * @param {string} connectorType 插件名
 * @param {Object} form 表单
 * @param {Object} config 插件配置
 * @returns {Object} 端点
 */
export function createEndpointParams(connectorType, form, config) {
  return { connectorType, datasourceId: form.datasourceId ?? null, datasourceConfig: {}, config }
}

/**
 * 构建库表选项。
 * @param {Object} form 表单
 * @param {string} direction 方向
 * @returns {Object} 库表数组
 */
export function buildTableOptions(form, direction) {
  const tables = direction === 'source' ? form.tables || [] : [form.target_table_mode === 'new' ? form.target_table_name : form.target_table]
  // database 可能是「库.模式」组合值, 取库名统一回到 database_scope.dbName
  const database = form.database_scope?.dbName || form.database
  return { databases: hasValue(database) ? [database] : [], tables: tables.filter(hasValue) }
}
