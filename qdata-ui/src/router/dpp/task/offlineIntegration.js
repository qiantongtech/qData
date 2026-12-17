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

// 离线同步路由
export default [
    {
        path: '/dpp/offlineIntegration',
        component: Layout,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/offlineIntegration/index.vue'),
                name: 'offlineIntegrationList',
                meta: { title: '离线同步', activeMenu: '/dpp/integratioTask/offlineIntegration' }
            }
        ]
    },
    {
        path: '/dpp/offlineIntegration/edit',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/offlineIntegration/editor/index.vue'),
                name: 'offlineIntegrationEdit',
                meta: { title: '离线同步修改', activeMenu: '/dpp/integratioTask/offlineIntegration' }
            }
        ]
    },
    {
        path: '/dpp/offlineIntegration/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/offlineIntegration/detail/index.vue'),
                name: 'offlineIntegrationDetail',
                meta: { title: '离线同步详情', activeMenu: '/dpp/integratioTask/offlineIntegration' }
            }
        ]
    }
];
