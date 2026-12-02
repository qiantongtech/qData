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

import { i18n } from '@/plugins/vueI18n';

const td = (key, def) => {
    if (!i18n.global.te(key)) return def;
    return i18n.global.t(key);
};

export const treeData =
  [
    {
      id: 2,
      label: "DM",
      value: "DM",
      type: "DM",
      falg: true,
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
    {
      id: 3,
      label: "Oracle",
      value: "Oracle",
      type: "ORACLE",
      falg: true,
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-oracle-one.png', import.meta.url).href,
    },
    {
      id: 4,
      label: "MySQL",
      value: "MYSQL",
      type: "MYSQL",
      falg: true,
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
    {
      id: 5,
      label: "Kingbase",
      value: "Kingbase",
      type: "KINGBASE",
      falg: true,
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
    // Disabled nodes
    {
      id: 6,
      label: "Sqlerver",
      value: "Sqlerver",
      type: "SQLSERVER",
      children: [],
      disabled: true // Disable this node
    },
    {
      id: 7,
      label: "PostgreSql",
      value: "PostgreSql",
      type: "POSTGRESQL",
      children: [],
      disabled: true // Disable this node
    },
    {
      id: 8,
      label: "Hive",
      value: "Hive",
      type: "HIVE",
      children: [],
      disabled: false // Disable this node
    },
    {
      id: 9,
      label: "SparkSql",
      value: "SparkSql",
      type: "SPARKSQL",
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
    {
      id: 10,
      label: td('da.qualityTask.flinkBatch'),
      value: "FlinkBatch",
      type: "FLINKBATCH",
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
    {
      id: 11,
      label: td('da.qualityTask.flinkStream'),
      value: "FlinkStream",
      type: "FLINKSTREAM",
      children: [],
      icon: new URL('@/assets/images/common/dpp/img-sr.png', import.meta.url).href,
    },
  ];
