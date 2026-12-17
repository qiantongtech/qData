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

import { getDatasourceIcon, getDatasourceTagType } from "@/utils/datasource";

export { getDatasourceIcon, getDatasourceTagType };

export const treeData = [
  {
    id: 2,
    label: "DM8",
    value: "DM",
    type: "DM",
    falg: true,
    children: [],
    icon: getDatasourceIcon("DM"),
    elTagType: getDatasourceTagType("DM"),
  },
  {
    id: 3,
    label: "Oracle",
    value: "Oracle",
    type: "ORACLE",
    falg: true,
    children: [],
    icon: getDatasourceIcon("ORACLE"),
    elTagType: getDatasourceTagType("ORACLE"),
  },
  {
    id: 4,
    label: "MySQL",
    value: "MySql",
    type: "MySql",
    falg: true,
    children: [],
    icon: getDatasourceIcon("MySql"),
    elTagType: getDatasourceTagType("MySql"),
  },
  {
    id: 5,
    label: "Kingbase",
    value: "Kingbase",
    type: "KINGBASE",
    falg: true,
    children: [],
    icon: getDatasourceIcon("KINGBASE"),
    elTagType: getDatasourceTagType("KINGBASE"), // 紫色
  },
  {
    id: 12,
    label: "DB2",
    value: "DB2",
    type: "DB2",
    children: [],
    icon: getDatasourceIcon("DB2"),
    elTagType: getDatasourceTagType("DB2"), // 紫色
  },
  {
    id: 13,
    label: "OSCAR",
    value: "OSCAR",
    type: "OSCAR",
    children: [],
    icon: getDatasourceIcon("OSCAR"),
    elTagType: getDatasourceTagType("OSCAR"), // 紫色
  },
  {
    id: 6,
    label: "Sqlerver",
    value: "SQL_Server",
    type: "SQLSERVER",
    children: [],
    disabled: true,
    icon: getDatasourceIcon("SQLSERVER"),
    elTagType: getDatasourceTagType("SQLSERVER"), // 黄色
  },
  {
    id: 7,
    label: "PostgreSql",
    value: "PostgreSql",
    type: "POSTGRESQL",
    children: [],
    disabled: true,
    icon: getDatasourceIcon("POSTGRESQL"),
    elTagType: getDatasourceTagType("POSTGRESQL"), // 紫色
  },
  {
    id: 8,
    label: "Hive",
    value: "Hive",
    type: "HIVE",
    children: [],
    disabled: false,
    icon: getDatasourceIcon("HIVE"),
    elTagType: getDatasourceTagType("HIVE"), // 黄色
  },
  {
    id: 9,
    label: "SparkSql",
    value: "SparkSql",
    type: "SPARKSQL",
    children: [],
    icon: getDatasourceIcon("SPARKSQL"),
    elTagType: getDatasourceTagType("SPARKSQL"),
  },
  {
    id: 14,
    label: "ODPS",
    value: "ODPS",
    type: "ODPS",
    children: [],
    icon: getDatasourceIcon("ODPS"),
    elTagType: getDatasourceTagType("ODPS"), // 绿色
  },
  {
    id: 15,
    label: "OceanBase（MySQL模式）",
    value: "OCEANBASE",
    type: "OCEANBASE",
    children: [],
    icon: getDatasourceIcon("OCEANBASE"),
    elTagType: getDatasourceTagType("OCEANBASE"), // 绿色
  },
  {
    id: 16,
    label: "OceanBase（Oracle模式）",
    value: "OCEANBASE_ORACLE",
    type: "OCEANBASE_ORACLE",
    children: [],
    icon: getDatasourceIcon("OCEANBASE_ORACLE"),
    elTagType: getDatasourceTagType("OCEANBASE_ORACLE"), // 绿色
  },
  {
    id: 17,
    label: "TIDB",
    value: "TIDB",
    type: "TIDB",
    children: [],
    icon: getDatasourceIcon("TIDB"),
    elTagType: getDatasourceTagType("TIDB"), // 绿色
  },
];
