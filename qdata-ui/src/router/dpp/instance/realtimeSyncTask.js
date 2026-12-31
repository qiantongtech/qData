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

// 整库实时同步运行实例路由
export default [
    {
        path: '/dpp/instance/realtimeSyncTask',
        component: Layout,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/instance/realtimeSyncTask/index.vue'),
                name: 'realtimeSyncTaskInstanceList',
                meta: { title: '整库实时实例', activeMenu: '/dpp/instance/realtimeSyncTask' }
            }
        ]
    },
    {
        path: '/dpp/instance/realtimeSyncTask/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/instance/realtimeSyncTask/detail/index.vue'),
                name: 'realtimeSyncTaskInstanceDetail',
                meta: { title: '整库实时实例详情', activeMenu: '/dpp/instance/realtimeSyncTask' }
            }
        ]
    }
];
