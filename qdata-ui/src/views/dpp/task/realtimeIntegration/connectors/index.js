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

// 根据连接器声明加载输入输出表单及详情分组。
import { getConnectorMetadata, listConnectorMetadata } from '../payload/adapterRegistry.js'
import { isDatasourceOfType } from './shared/datasource.js'
import { jdbcSinkGroups, jdbcSourceGroups } from './shared/detailGroups.js'

const forms = {
  source: import.meta.glob('./*/sourceForm.vue'),
  sink: import.meta.glob('./*/sinkForm.vue'),
}
const details = import.meta.glob('./*/detail.js', { eager: true, import: 'default' })

export const CONNECTOR_CATEGORY_LABELS = {
  database: '数据库',
  warehouse: '数据仓库',
  file: '文件',
  message: '消息队列',
}

export const getConnector = getConnectorMetadata

export function listConnectors(direction) {
  return listConnectorMetadata(direction).map(({ id, label, category }) => ({ id, label, category }))
}

export function listConnectorGroups(direction) {
  return listConnectors(direction).reduce((groups, item) => {
    const group = groups.find((entry) => entry.category === item.category)
    if (group) group.options.push(item)
    else groups.push({ category: item.category, label: CONNECTOR_CATEGORY_LABELS[item.category], options: [item] })
    return groups
  }, [])
}

export function getFormLoader(connectorId, direction) {
  const endpoint = getConnector(connectorId, direction)
  if (!endpoint) throw new Error(`数据源不支持该方向：${connectorId}/${direction}`)

  const loader = forms[direction][`./${endpoint.directory}/${direction}Form.vue`]
  if (loader) return loader
  if (endpoint.cdc) return () => import('./shared/jdbcSourceForm.vue')
  if (endpoint.connectorType === 'Jdbc' && direction === 'sink') return () => import('./shared/jdbcSinkForm.vue')
  throw new Error(`数据源未提供表单：${connectorId}/${direction}`)
}

export function getDetailGroups(connectorId, direction) {
  const endpoint = getConnector(connectorId, direction)
  if (!endpoint) throw new Error(`数据源不支持该方向：${connectorId}/${direction}`)

  const groups = details[`./${endpoint.directory}/detail.js`]?.[direction]
  if (groups) return groups
  if (endpoint.cdc) return jdbcSourceGroups(endpoint.cdc, endpoint.connectorType)
  if (endpoint.connectorType === 'Jdbc' && direction === 'sink') return jdbcSinkGroups()
  throw new Error(`数据源未声明详情展示分组：${connectorId}/${direction}`)
}

export function matchConnectorId(datasourceType, direction) {
  const candidates = direction
    ? listConnectorMetadata(direction)
    : [...listConnectorMetadata('source'), ...listConnectorMetadata('sink')]
  return candidates.find((endpoint) => isDatasourceOfType(datasourceType, endpoint.datasourceTypes))?.id || ''
}
