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
 * @file mockTask.js
 * @description 联调临时假数据（MySQL / Oracle / PostgreSQL / SQL Server / DB2 / TiDB / openGauss
 *              各一条整库实时同步任务），后端新增接口不可用时用于进入列表与配置向导。
 *              联调结束后整体删除即可。
 */

export const MOCK_TASK_ID = "mock-mysql-to-mysql";

export const MOCK_PG_TASK_ID = "mock-pg-to-pg";

export const MOCK_ORACLE_TASK_ID = "mock-oracle-to-oracle";

export const MOCK_SQLSERVER_TASK_ID = "mock-sqlserver-to-sqlserver";

export const MOCK_DB2_TASK_ID = "mock-db2-to-db2";

export const MOCK_TIDB_TASK_ID = "mock-tidb-to-tidb";

export const MOCK_OPENGAUSS_TASK_ID = "mock-opengauss-to-opengauss";

// 公共字段: 草稿态(-1)才会展示「配置任务」入口
function createMockRow({
  id,
  label,
  datasourceType,
  sourceDb,
  targetDb,
  createTime,
}) {
  return {
    id,
    name: `${label}到${label}实时同步(假数据)`,
    type: "5",
    processType: "1",
    catName: "数据清洗_ODS到DIM",
    originType: datasourceType,
    originDb: sourceDb,
    targetType: datasourceType,
    targetDb,
    runMode: "2",
    executionMode: "MANUAL",
    status: "-1",
    schedulerState: "0",
    personCharge: "",
    personChargeName: "彭星浪",
    contactNumber: "18944002920",
    createTime,
    lastExecuteTime: "",
    lastExecuteStatus: null,
    taskInstanceId: null,
  };
}

// MySQL 列表行数据
export const MOCK_TASK_ROW = createMockRow({
  id: MOCK_TASK_ID,
  label: "MySQL",
  datasourceType: "MySql",
  sourceDb: "mysql_source",
  targetDb: "mysql_target",
  createTime: "2026-12-28 18:00:00",
});

// PostgreSQL 列表行数据
export const MOCK_PG_TASK_ROW = createMockRow({
  id: MOCK_PG_TASK_ID,
  label: "PostgreSQL",
  datasourceType: "PostgreSQL",
  sourceDb: "pg_source",
  targetDb: "pg_target",
  createTime: "2026-12-28 18:30:00",
});

// Oracle 列表行数据
export const MOCK_ORACLE_TASK_ROW = createMockRow({
  id: MOCK_ORACLE_TASK_ID,
  label: "Oracle",
  datasourceType: "Oracle",
  sourceDb: "oracle_source",
  targetDb: "oracle_target",
  createTime: "2026-12-28 18:40:00",
});

// SQL Server 列表行数据
export const MOCK_SQLSERVER_TASK_ROW = createMockRow({
  id: MOCK_SQLSERVER_TASK_ID,
  label: "SQL Server",
  datasourceType: "SQL_Server",
  sourceDb: "sqlserver_source",
  targetDb: "sqlserver_target",
  createTime: "2026-12-28 18:50:00",
});

// DB2 列表行数据
export const MOCK_DB2_TASK_ROW = createMockRow({
  id: MOCK_DB2_TASK_ID,
  label: "DB2",
  datasourceType: "DB2",
  sourceDb: "db2_source",
  targetDb: "db2_target",
  createTime: "2026-12-28 19:00:00",
});

// TiDB 列表行数据
export const MOCK_TIDB_TASK_ROW = createMockRow({
  id: MOCK_TIDB_TASK_ID,
  label: "TiDB",
  datasourceType: "TIDB",
  sourceDb: "tidb_source",
  targetDb: "tidb_target",
  createTime: "2026-12-28 19:10:00",
});

// openGauss 列表行数据
export const MOCK_OPENGAUSS_TASK_ROW = createMockRow({
  id: MOCK_OPENGAUSS_TASK_ID,
  label: "openGauss",
  datasourceType: "openGauss",
  sourceDb: "opengauss_source",
  targetDb: "opengauss_target",
  createTime: "2026-12-28 19:20:00",
});

// 列表中注入的全部假数据行: 按数据源类型顺序 MySQL / Oracle / PostgreSQL / SQL Server / DB2 / TiDB / openGauss
export const MOCK_TASK_ROWS = [
  MOCK_TASK_ROW,
  MOCK_ORACLE_TASK_ROW,
  MOCK_PG_TASK_ROW,
  MOCK_SQLSERVER_TASK_ROW,
  MOCK_DB2_TASK_ROW,
  MOCK_TIDB_TASK_ROW,
  MOCK_OPENGAUSS_TASK_ROW,
];

// 编辑向导初始草稿: 两端均锁定 MySQL
export function buildMockTaskDraft(context = {}) {
  return {
    id: MOCK_TASK_ID,
    name: MOCK_TASK_ROW.name,
    description: "联调临时假数据：MySQL -> MySQL 整库实时同步",
    catCode: "",
    personCharge: "",
    contactNumber: MOCK_TASK_ROW.contactNumber,
    projectId: context.projectId,
    projectCode: context.projectCode,
    processType: "1",
    executionMode: "MANUAL",
    source: {
      connectorId: "mysql",
      config: { datasourceType: "MySql", datasourceName: "mysql_source" },
      fields: [],
    },
    sink: {
      connectorId: "mysql",
      config: { datasourceType: "MySql", datasourceName: "mysql_target" },
      fields: [],
    },
  };
}

// 编辑向导初始草稿: 两端均锁定 PostgreSQL
export function buildMockPgTaskDraft(context = {}) {
  return {
    id: MOCK_PG_TASK_ID,
    name: MOCK_PG_TASK_ROW.name,
    description: "联调临时假数据：PostgreSQL -> PostgreSQL 整库实时同步",
    catCode: "",
    personCharge: "",
    contactNumber: MOCK_PG_TASK_ROW.contactNumber,
    projectId: context.projectId,
    projectCode: context.projectCode,
    processType: "1",
    executionMode: "MANUAL",
    source: {
      connectorId: "postgresql",
      config: {
        datasourceType: "PostgreSQL",
        datasourceName: "pg_source",
        database: "public",
        database_scope: { dbName: "shop", schemaName: "public" },
        syncScope: "selected",
        selectedTables: ["orders", "order_item"],
        readMode: "initial",
        startPoint: "latest",
        startTime: "",
        readRate: "",
        fetchSize: 1024,
        parallelRead: true,
        tableOverrides: { order_item: "order_id" },
        tableFilters: {},
      },
      fields: [],
    },
    sink: {
      connectorId: "postgresql",
      config: {
        datasourceType: "PostgreSQL",
        datasourceName: "pg_target",
        targetDatabase: "public",
        targetSchema: "public",
        namingRule: "same",
        tableStructure: "auto",
        writeMode: "append",
      },
      fields: [],
    },
  };
}

// 其余 JDBC 数据源草稿: 按行数据与连接器生成最小可进入向导的草稿
function buildJdbcDraft(row, connectorId, context = {}) {
  return {
    id: row.id,
    name: row.name,
    description: `联调临时假数据：${row.originType} -> ${row.targetType} 整库实时同步`,
    catCode: "",
    personCharge: "",
    contactNumber: row.contactNumber,
    projectId: context.projectId,
    projectCode: context.projectCode,
    processType: "1",
    executionMode: "MANUAL",
    source: {
      connectorId,
      config: {
        datasourceType: row.originType,
        datasourceName: row.originDb,
      },
      fields: [],
    },
    sink: {
      connectorId,
      config: {
        datasourceType: row.targetType,
        datasourceName: row.targetDb,
      },
      fields: [],
    },
  };
}

export function buildMockOracleTaskDraft(context = {}) {
  return buildJdbcDraft(MOCK_ORACLE_TASK_ROW, "oracle", context);
}

export function buildMockSqlServerTaskDraft(context = {}) {
  return buildJdbcDraft(MOCK_SQLSERVER_TASK_ROW, "sqlserver", context);
}

export function buildMockDb2TaskDraft(context = {}) {
  return buildJdbcDraft(MOCK_DB2_TASK_ROW, "db2", context);
}

export function buildMockTidbTaskDraft(context = {}) {
  return buildJdbcDraft(MOCK_TIDB_TASK_ROW, "tidb", context);
}

export function buildMockOpenGaussTaskDraft(context = {}) {
  return buildJdbcDraft(MOCK_OPENGAUSS_TASK_ROW, "opengauss", context);
}

// 假数据 ID -> 草稿构造器, 编辑页按 id 取用
export const MOCK_TASK_BUILDERS = {
  [MOCK_TASK_ID]: buildMockTaskDraft,
  [MOCK_PG_TASK_ID]: buildMockPgTaskDraft,
  [MOCK_ORACLE_TASK_ID]: buildMockOracleTaskDraft,
  [MOCK_SQLSERVER_TASK_ID]: buildMockSqlServerTaskDraft,
  [MOCK_DB2_TASK_ID]: buildMockDb2TaskDraft,
  [MOCK_TIDB_TASK_ID]: buildMockTidbTaskDraft,
  [MOCK_OPENGAUSS_TASK_ID]: buildMockOpenGaussTaskDraft,
};
