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

// 由各数据库的 meta.js 注册输入和输出参数适配。
import { buildWarehouseSink } from './adapterUtils.js'
import doris from '../connectors/doris/adapter.js'
import kafka from '../connectors/kafka/adapter.js'
import { buildCdcSource } from '../connectors/shared/cdcAdapter.js'
import { buildRelationalJdbcSink } from '../connectors/shared/jdbcAdapter.js'
import { isFlatSchemaJdbc } from '../../offlineIntegration/payload/adapterUtils.js'

const definitions = import.meta.glob('../connectors/*/meta.js', { eager: true, import: 'default' })
const endpoints = { source: new Map(), sink: new Map() }
const specialAdapters = {
  doris,
  kafka,
  starrocks: { sink: (form, context) => buildWarehouseSink('StarRocks', form, context) },
}

for (const [path, definition] of Object.entries(definitions)) {
  const directory = path.split('/').at(-2)
  if (definition.id !== directory || !definition.label || !definition.category) {
    throw new Error(`连接器声明无效：${path}`)
  }

  for (const [direction, registry] of Object.entries(endpoints)) {
    const endpoint = definition[direction]
    if (!endpoint) continue
    const id = endpoint.id || definition.id
    if (!endpoint.connectorType || !endpoint.datasourceTypes?.length || registry.has(id)) {
      throw new Error(`连接器方向声明无效或重复：${id}/${direction}`)
    }
    registry.set(id, { ...endpoint, id, directory, label: definition.label, category: definition.category })
  }
}

export function listConnectorMetadata(direction) {
  if (!Object.hasOwn(endpoints, direction)) throw new Error(`无效端点方向：${direction}`)
  return [...endpoints[direction].values()]
}

export function getConnectorMetadata(connectorId, direction) {
  if (direction === undefined) {
    return endpoints.source.get(connectorId) || endpoints.sink.get(connectorId)
  }
  if (!Object.hasOwn(endpoints, direction)) throw new Error(`无效端点方向：${direction}`)
  return endpoints[direction].get(connectorId)
}

export function getEndpointAdapter(connectorId, direction) {
  const endpoint = getConnectorMetadata(connectorId, direction)
  if (endpoint?.cdc) {
    return (form, context) => buildCdcSource(endpoint.connectorType, form, endpoint.cdc, context?.sinkConnectorId)
  }
  if (endpoint?.connectorType === 'Jdbc' && direction === 'sink') {
    return (form, context) => buildRelationalJdbcSink(form, context, {
      withSchema: endpoint.withSchema,
      flatSchema: isFlatSchemaJdbc(connectorId),
      sapHana: connectorId === 'saphana',
    })
  }
  const adapter = endpoint && specialAdapters[endpoint.directory]?.[direction]
  if (!adapter) throw new Error(`尚未实现参数封装：${connectorId}/${direction}`)
  return adapter
}
