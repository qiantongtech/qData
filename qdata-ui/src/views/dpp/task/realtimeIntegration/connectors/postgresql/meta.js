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

export default {
  id: 'postgresql',
  label: 'PostgreSQL',
  category: 'database',
  source: {
    // 保留已保存的 PostgreSQL 实时输入标识。
    id: 'postgres',
    connectorType: 'Postgres-CDC',
    datasourceTypes: ['PostgreSQL'],
    cdc: {
      withSchema: true, scopedMetadata: true, defaultSchema: 'public',
      startModes: ['latest', 'earliest'],
      advancedTypes: { 'slot.name': 'string', 'decoding.plugin.name': 'string', 'require-replica-identity-full': 'boolean' },
    },
  },
  sink: { connectorType: 'Jdbc', datasourceTypes: ['PostgreSQL'], withSchema: true },
}
