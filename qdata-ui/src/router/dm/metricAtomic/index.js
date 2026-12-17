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
// 原子指标详情路由。
import Layout from '@/layout/index.vue';

export default [{
  path: '/dm/metricAtomic/detail',
  component: Layout,
  hidden: true,
  children: [{
    path: '',
    component: () => import('@/views/dm/metric/atomic/detail/index.vue'),
    name: 'DmMetricAtomicDetail',
    meta: { title: '原子指标详情', activeMenu: '/dm/metric/DmMetricAtomic' },
  }],
}, {
  path: '/dm/metricAtomic/compare',
  alias: '/dm/metric/atomic/compare',
  component: Layout,
  hidden: true,
  children: [{
    path: '',
    component: () => import('@/views/dm/metric/atomic/compare/index.vue'),
    name: 'DmMetricAtomicVersionCompare',
    meta: { title: '原子指标版本比对', activeMenu: '/dm/metric/DmMetricAtomic' },
  }],
}];
