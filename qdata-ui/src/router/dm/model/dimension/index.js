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
import Layout from '@/layout/index.vue'

export default [
  {
    path: '/dm/model',
    component: Layout,
    children: [
      {
        path: 'dimensionModel',
        name: 'DimensionList',
        component: () => import('@/views/dm/model/dimension/index.vue'),
        meta: { title: '维度逻辑表', activeMenu: '/dm/model/dimensionModel' },
      },
      {
        path: 'dimensionModel/add',
        name: 'DimensionAdd',
        component: () => import('@/views/dm/model/dimension/edit.vue').then(m => ({ ...m.default, name: 'DimensionAdd' })),
        hidden: true,
        meta: {
          title: '维度逻辑表新增',
          activeMenu: '/dm/model/dimensionModel',
        },
      },
      {
        path: 'dimensionModel/addFromConceptual',
        name: 'DimensionAddFromConceptual',
        component: () => import('@/views/dm/model/dimension/edit.vue').then(m => ({ ...m.default, name: 'DimensionAddFromConceptual' })),
        hidden: true,
        meta: {
          title: '维度逻辑表新增',
          activeMenu: '/dm/business/conceptualModel',
        },
      },
      {
        path: 'dimensionModel/addFromRelation',
        name: 'DimensionAddFromRelation',
        component: () => import('@/views/dm/model/dimension/edit.vue').then(m => ({ ...m.default, name: 'DimensionAddFromRelation' })),
        hidden: true,
        meta: {
          title: '维度逻辑表新增',
          activeMenu: '/dm/model/dimensionModel',
        },
      },
      {
        path: 'dimensionModel/edit',
        name: 'DimensionEdit',
        component: () => import('@/views/dm/model/dimension/edit.vue').then(m => ({ ...m.default, name: 'DimensionEdit' })),
        hidden: true,
        meta: {
          title: '维度逻辑表修改',
          activeMenu: '/dm/model/dimensionModel',
        },
      },
      {
        path: 'dimensionModel/detail',
        name: 'DimensionDetail',
        component: () => import('@/views/dm/model/dimension/detail.vue'),
        hidden: true,
        meta: {
          title: '维度逻辑表详情',
          activeMenu: '/dm/model/dimensionModel',
        },
      },
    ],
  },
]
