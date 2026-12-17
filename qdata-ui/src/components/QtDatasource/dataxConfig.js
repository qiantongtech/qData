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

// DataX 只开放固定 rdbmsreader/rdbmswriter 已打包驱动并完成写入方言适配的关系型数据库。
// 仅开放后端 DataX 固定 RDBMS reader/writer 已实际支持的数据源类型。
export const DATAX_DATASOURCE_TYPES = [
  "MySql",
  "Oracle11",
  "Oracle",
  "DM8",
  "GBase",
  "PostgreSQL",
  "SQL_Server2008",
  "SQL_Server",
  "TIDB",
  "Kingbase8",
  "DB2",
  "OSCAR",
  "OCEANBASE",
  "OCEANBASE_ORACLE",
  "HighGo",
  "Doris",
  "StarRocks"
];

export const DATAX_SELECTABLE_DATASOURCE_TYPES = [
  "MySql",
  "Oracle11",
  "Oracle",
  "DM8",
  "GBase",
  "PostgreSQL",
  "SQL_Server2008",
  "SQL_Server",
  "TIDB",
  "Kingbase8",
  "DB2",
  "OSCAR",
  "OCEANBASE",
  "OCEANBASE_ORACLE",
  "HighGo",
  "Doris",
  "StarRocks"
];

export const DEFAULT_TABLE_DATASOURCE_TYPES =
  "DM8,Oracle11,MySql,Oracle,Kingbase8,Doris,GBase,SQL_Server,SQL_Server2008,PostgreSQL,HighGo,DB2,OSCAR,ClickHouse,StarRocks,SAP-HANA,OCEANBASE,OCEANBASE_ORACLE,TIDB";
