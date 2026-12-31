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

// 数据源自动发现: 按目录扫描 meta.js 与两端表单, 新增数据源只需增加自己的目录
import { isDatasourceOfType } from './shared/datasource.js'
import { jdbcSourceGroups, jdbcSinkGroups } from './shared/detailGroups.js'

const metadata = import.meta.glob('./*/meta.js', { eager: true, import: 'default' })

const sourceForms = import.meta.glob('./*/sourceForm.vue')

const sinkForms = import.meta.glob('./*/sinkForm.vue')

// 详情页只读展示分组是纯数据, 随注册表一起同步装载, 详情页不必等表单异步加载
const details = import.meta.glob('./*/detail.js', { eager: true, import: 'default' })

const registry = new Map()

for (const [path, meta] of Object.entries(metadata)) {
  const directory = path.substring(0, path.lastIndexOf('/'))
  const folderName = directory.split('/').pop()

  if (!meta?.id || !meta?.label || !meta?.category) {
    throw new Error(`数据源信息不完整：${path}`)
  }
  if (!meta?.datasourceTypes?.length) {
    throw new Error(`数据源未声明承接的平台数据源类型：${path}`)
  }
  if (meta.id !== folderName) {
    throw new Error(`数据源 ID 与目录名不一致：${path}`)
  }
  if (registry.has(meta.id)) {
    throw new Error(`数据源 ID 重复：${meta.id}`)
  }

  // 声明 Jdbc 的类型只需 meta.js；现有 MySQL/Oracle 等目录入口保持兼容。
  const jdbc = meta.connectorType === 'Jdbc'
  const sourceLoader = meta.source === false ? undefined : (
    sourceForms[`${directory}/sourceForm.vue`] || (jdbc ? () => import('./shared/jdbcSourceForm.vue') : undefined)
  )
  const sinkLoader = meta.sink === false ? undefined : (
    sinkForms[`${directory}/sinkForm.vue`] || (jdbc ? () => import('./shared/jdbcSinkForm.vue') : undefined)
  )

  if (!sourceLoader && !sinkLoader) {
    throw new Error(`数据源未提供任何表单：${meta.id}`)
  }

  const detail = details[`${directory}/detail.js`] || (jdbc ? {
    ...(sourceLoader ? { source: jdbcSourceGroups() } : {}),
    ...(sinkLoader ? { sink: jdbcSinkGroups() } : {}),
  } : undefined)
  if (!detail) {
    throw new Error(`数据源未声明详情展示分组：${meta.id}`)
  }

  registry.set(meta.id, { ...meta, directory, sourceLoader, sinkLoader, detail })
}

// 数据源分类的展示名, meta.js 里的 category 取这四值之一
export const CONNECTOR_CATEGORY_LABELS = {
  database: '数据库',
  warehouse: '数据仓库',
  file: '文件',
  message: '消息队列',
}

// 方向写错时三元会静默落到 sink 分支, 所以入口先把它钉死成两个值
function assertDirection(direction) {
  if (direction !== 'source' && direction !== 'sink') {
    throw new Error(`未知方向：${direction}`)
  }
}

/**
 * 列出某方向有前端表单的数据源, 后端支持范围由数据源表单里的连接下拉再收敛
 * @param {String} direction source | sink
 * @returns {Array<Object>} 每项 { id, label, category }
 */
export function listConnectors(direction) {
  assertDirection(direction)
  return [...registry.values()]
    .filter((item) => (direction === 'source' ? item.sourceLoader : item.sinkLoader))
    .map(({ id, label, category }) => ({ id, label, category }))
}

/**
 * 按数据源分类分组, 供第二步的类型下拉分组展示
 * @param {String} direction source | sink
 * @returns {Array<Object>} 每项 { category, label, options }
 */
export function listConnectorGroups(direction) {
  return listConnectors(direction).reduce((groups, item) => {
    const group = groups.find((entry) => entry.category === item.category)
    if (group) group.options.push(item)
    else groups.push({ category: item.category, label: CONNECTOR_CATEGORY_LABELS[item.category], options: [item] })
    return groups
  }, [])
}

/**
 * 取某端表单的异步加载函数
 * @param {String} connectorId 数据源标识
 * @param {String} direction source | sink
 * @returns {Function} 返回 Vue 模块的加载函数
 */
export function getFormLoader(connectorId, direction) {
  assertDirection(direction)
  const item = registry.get(connectorId)
  if (!item) throw new Error(`未知数据源：${connectorId}`)

  const loader = direction === 'source' ? item.sourceLoader : item.sinkLoader
  if (!loader) throw new Error(`数据源不支持该方向：${connectorId}/${direction}`)

  return loader
}

/**
 * 取某端详情页的只读展示分组
 * @param {String} connectorId 数据源标识
 * @param {String} direction source | sink
 * @returns {Array<Object>} 分组数组, 每项是描述块或表格块
 */
export function getDetailGroups(connectorId, direction) {
  assertDirection(direction)
  const item = registry.get(connectorId)
  if (!item) throw new Error(`未知数据源：${connectorId}`)

  const groups = item.detail?.[direction]
  if (!groups) throw new Error(`数据源未声明该方向的详情展示分组：${connectorId}/${direction}`)

  return groups
}

/**
 * 取数据源的基础信息
 * @param {String} connectorId 数据源标识
 * @returns {Object|undefined} { id, label, category, datasourceTypes }
 */
export function getConnector(connectorId) {
  const item = registry.get(connectorId)
  return (
    item && {
      id: item.id,
      label: item.label,
      category: item.category,
      datasourceTypes: item.datasourceTypes,
      connectorType: item.connectorType,
    }
  )
}

/**
 * 按平台数据源类型反查连接器: 各表单的连接下拉与新增弹窗共用这份声明
 * @param {String} datasourceType 平台数据源类型标识
 * @param {String} [direction] source | sink, 传入时只认该方向有表单的连接器
 * @returns {String} 连接器标识, 未登记返回空串
 */
export function matchConnectorId(datasourceType, direction) {
  if (direction) assertDirection(direction)
  const item = [...registry.values()].find(
    (entry) =>
      (!direction || (direction === 'source' ? entry.sourceLoader : entry.sinkLoader)) &&
      isDatasourceOfType(datasourceType, entry.datasourceTypes)
  )
  return item?.id || ''
}
