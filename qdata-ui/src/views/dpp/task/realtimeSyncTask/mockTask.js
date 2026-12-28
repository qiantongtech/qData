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
 * @description 联调临时假数据（MySQL -> MySQL、PostgreSQL -> PostgreSQL 整库同步任务），
 *              后端新增接口不可用时用于进入列表与配置向导。联调结束后整体删除即可。
 */

export const MOCK_TASK_ID = "mock-mysql-to-mysql";

export const MOCK_PG_TASK_ID = "mock-pg-to-pg";

// 列表行数据: 草稿态(-1)才会展示「配置任务」入口
export const MOCK_TASK_ROW = {
  id: MOCK_TASK_ID,
  name: "MySQL到MySQL实时同步(假数据)",
  type: "5",
  processType: "1",
  catName: "数据清洗_ODS到DIM",
  originType: "MySql",
  originDb: "mysql_source",
  targetType: "MySql",
  targetDb: "mysql_target",
  runMode: "2",
  executionMode: "MANUAL",
  status: "-1",
  schedulerState: "0",
  personCharge: "",
  personChargeName: "彭星浪",
  contactNumber: "18944002920",
  createTime: "2026-12-28 18:00:00",
  lastExecuteTime: "",
  lastExecuteStatus: null,
  taskInstanceId: null,
};

// PostgreSQL 列表行数据: 草稿态(-1)才会展示「配置任务」入口
export const MOCK_PG_TASK_ROW = {
  id: MOCK_PG_TASK_ID,
  name: "PostgreSQL到PostgreSQL实时同步(假数据)",
  type: "5",
  processType: "1",
  catName: "数据清洗_ODS到DIM",
  originType: "PostgreSQL",
  originDb: "pg_source",
  targetType: "PostgreSQL",
  targetDb: "pg_target",
  runMode: "2",
  executionMode: "MANUAL",
  status: "-1",
  schedulerState: "0",
  personCharge: "",
  personChargeName: "彭星浪",
  contactNumber: "18944002920",
  createTime: "2026-12-28 18:30:00",
  lastExecuteTime: "",
  lastExecuteStatus: null,
  taskInstanceId: null,
};

// 列表中注入的全部假数据行
export const MOCK_TASK_ROWS = [MOCK_TASK_ROW, MOCK_PG_TASK_ROW];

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

// 假数据 ID -> 草稿构造器, 编辑页按 id 取用
export const MOCK_TASK_BUILDERS = {
  [MOCK_TASK_ID]: buildMockTaskDraft,
  [MOCK_PG_TASK_ID]: buildMockPgTaskDraft,
};
