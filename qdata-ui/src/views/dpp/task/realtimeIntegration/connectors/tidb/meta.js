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
  id: 'tidb',
  label: 'TiDB',
  category: 'database',
  source: {
    connectorType: 'TiDB-CDC',
    datasourceTypes: ['TIDB'],
    cdc: {
      pdConnection: true, scopedMetadata: true, startModes: ['latest', 'earliest'],
      advancedTypes: {
        'tikv.batch_get_concurrency': 'number',
        'tikv.batch_scan_concurrency': 'number',
        'tikv.grpc.timeout_in_ms': 'number',
        'tikv.grpc.scan_timeout_in_ms': 'number',
      },
    },
  },
  sink: { connectorType: 'Jdbc', datasourceTypes: ['TIDB'] },
}
