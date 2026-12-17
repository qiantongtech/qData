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

const DATABASE_SCHEMA_CONNECTORS = new Set([
  'sqlserver', 'postgresql', 'db2', 'kingbase8', 'opengauss', 'highgo',
])

export function usesOfflineDatabaseSchema(connectorId) {
  return DATABASE_SCHEMA_CONNECTORS.has(connectorId)
}

export function getOfflineMetadataScope(connectorId, scope) {
  // Oracle 元数据接口用 dbName 筛选 owner，schemaName 会覆盖连接服务名。
  return connectorId === 'oracle' && scope.schemaName
    ? { dbName: scope.schemaName }
    : scope
}

export function getOfflineDatabaseScopes(connectorId, rows, connection) {
  const database = connection.dbname || connection.database
  // 这两种连接的接口目前在连接库上查询模式，其他库节点下的模式归属无法确认。
  const connectionDatabaseOnly = connectorId === 'opengauss' || connectorId === 'highgo'
  return rows.filter(({ dbName, schemaName }) =>
    dbName && schemaName && (!connectionDatabaseOnly || dbName === database)
  )
}

export function findDefaultOfflineDatabaseScope(connectorId, rows, connection, savedDatabase) {
  const database = connection.dbname || connection.database
  const schema = connection.sid
  if (!database || !schema) return undefined

  let catalog = database
  if (connectorId === 'db2' && !rows.some(({ dbName }) => dbName === database)) {
    // DB2 枚举的库名来自 CURRENT SERVER，可与连接库名大小写不同。
    const catalogs = new Set(rows.map(({ dbName }) => dbName)
      .filter((dbName) => dbName.toUpperCase() === database.toUpperCase()))
    if (catalogs.size === 1) [catalog] = catalogs
  }
  if (savedDatabase && savedDatabase !== database && savedDatabase !== catalog) return undefined
  return rows.find(({ dbName, schemaName }) => dbName === catalog && schemaName === schema)
}
