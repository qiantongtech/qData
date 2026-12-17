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

/* Layout */
import Layout from '@/layout/index.vue'

// Data quality module activates public routing
export default [
    {
        path: '/dg/quality/qualityTask/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/quality/qualityTask/add/add.vue'),
                name: 'qualityTaskAdd',
                meta: { title: 'Add Data Quality', activeMenu: '/dg/quality/qualityTask', lang: 'public.dataQualityAdd' }
            }
        ]
    },
    {
        path: '/dg/quality/qualityTask/edit',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/quality/qualityTask/add/add.vue'),
                name: 'qualityTaskEdit',
                meta: { title: 'Data Quality Configuration', activeMenu: '/dg/quality/qualityTask', lang: 'public.dataQualityConfig' }
            },
        ]
    },
    {
        path: '/dg/quality/qualityTask/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/quality/qualityTask/detail/index.vue'),
                name: 'qualityTaskDetail',
                meta: { title: 'Data Quality Details', activeMenu: '/dg/quality/qualityTask', lang: 'public.dataQualityDetail' }
            }
        ]
    },

    {
        path: '/dg/quality/qualityTaskLog/detail',
        component: Layout,
        redirect: 'detail',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/quality/qualityTaskLog/detail/index.vue'),
                name: 'qualityTaskLogDetail',
                meta: { title: 'Quality Task Log Details', activeMenu: '/dg/quality/qualityTaskLog', lang: 'public.qualityTaskLogDetail' }
            }
        ]
    }

]
