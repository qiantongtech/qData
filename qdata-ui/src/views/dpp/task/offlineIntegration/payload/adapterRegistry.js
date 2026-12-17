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
 * @file adapterRegistry.js
 * @description 纯参数适配注册表，不依赖 Vue 表单或网络。
 */
import mysql from '../connectors/mysql/meta.js'
import oracle from '../connectors/oracle/meta.js'
import doris from '../connectors/doris/adapter.js'
import starrocks from '../connectors/starrocks/adapter.js'
import kafka from '../connectors/kafka/adapter.js'
import hdfs from '../connectors/hdfs/adapter.js'
import postgresql from '../connectors/postgresql/meta.js'
import sqlserver from '../connectors/sqlserver/meta.js'
import dm8 from '../connectors/dm8/meta.js'
import kingbase8 from '../connectors/kingbase8/meta.js'
import oceanbase from '../connectors/oceanbase/meta.js'
import oceanbaseOracle from '../connectors/oceanbase_oracle/meta.js'
import tidb from '../connectors/tidb/meta.js'
import opengauss from '../connectors/opengauss/meta.js'
import highgo from '../connectors/highgo/meta.js'
import db2 from '../connectors/db2/meta.js'
import presto from '../connectors/presto/meta.js'
import phoenix from '../connectors/phoenix/meta.js'
import saphana from '../connectors/saphana/meta.js'
import gbase8a from '../connectors/gbase8a/meta.js'
import { buildJdbcSource, buildJdbcSink } from '../connectors/shared/jdbcAdapter.js'
import { buildSapHanaSinkTableConfig, isFlatSchemaJdbc, qualifyTableSelection } from './adapterUtils.js'

const ADAPTERS = { doris, starrocks, kafka, hdfs }
const BARE_TABLE_CONNECTORS = new Set(['mysql', 'tidb', 'oceanbase', 'doris', 'starrocks', 'gbase8a'])
const JDBC_SCHEMA_TABLE = new Set(['oracle', 'oceanbase_oracle', 'postgresql', 'sqlserver', 'dm8', 'kingbase8', 'opengauss', 'highgo', 'db2'])
export const CONNECTOR_TYPE_NAMES = { doris: 'Doris', starrocks: 'StarRocks', kafka: 'Kafka', hdfs: 'HDFS' }
export const CONNECTOR_CATEGORIES = { doris: '2', starrocks: '2', kafka: '4', hdfs: '5' }

// 仅引用各目录 meta，不再维护独立的数据源定义或为每种数据库复制适配器。
const jdbcMetadata = [mysql, oracle, postgresql, sqlserver, dm8, kingbase8, oceanbase, oceanbaseOracle, tidb, opengauss, highgo, db2, presto, phoenix, saphana, gbase8a]
for (const meta of jdbcMetadata) {
  ADAPTERS[meta.id] = {
    ...(meta.source !== false ? { source: buildJdbcSource } : {}),
    ...(meta.sink !== false ? { sink: buildJdbcSink } : {}),
  }
  CONNECTOR_TYPE_NAMES[meta.id] = meta.datasourceTypes[0]
  CONNECTOR_CATEGORIES[meta.id] = meta.category === 'warehouse' ? '2' : '1'
}

export function getConnectorTypeName(connectorId, datasourceType) {
  const meta = jdbcMetadata.find((item) => item.id === connectorId)
  const types = meta?.datasourceTypes || []
  return types.find((type) => type.toLowerCase() === String(datasourceType).toLowerCase()) || CONNECTOR_TYPE_NAMES[connectorId]
}

/**
 * 按类型与方向获取适配器。
 * @param {string} connectorId 类型
 * @param {string} direction 方向
 * @returns {Function} 适配方法
 * @throws {Error} 未支持的类型或方向
 */
export function getEndpointAdapter(connectorId, direction) {
  if (!['source', 'sink'].includes(direction)) throw new Error(`无效端点方向：${direction}`)
  const adapter = ADAPTERS[connectorId]?.[direction]
  if (!adapter) throw new Error(`尚未实现参数封装：${connectorId}/${direction}`)
  return (form, context) => {
    const endpoint = adapter(form, context)
    if (endpoint.dataSourceOption) {
      if (connectorId === 'saphana' && direction === 'sink') {
        Object.assign(endpoint.config, buildSapHanaSinkTableConfig(endpoint.dataSourceOption, form))
        delete endpoint.dataSourceOption
        return endpoint
      }
      const withSchema = JDBC_SCHEMA_TABLE.has(connectorId)
      endpoint.dataSourceOption = qualifyTableSelection(endpoint.dataSourceOption, form, {
        withSchema,
        flatSchema: isFlatSchemaJdbc(connectorId),
        includeDatabase: !withSchema,
        bareTable: BARE_TABLE_CONNECTORS.has(connectorId),
      })
    }
    return endpoint
  }
}
