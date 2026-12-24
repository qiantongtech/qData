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
import Layout from '@/layout/index.vue';

// 数据研发模块公共路由
export default [
    {
        path: '/dpp/realtimeSyncTask/detail',
        component: Layout,
        hidden: true,
        permissions: ['dpp:realTimeDbSync:detail'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/realtimeSyncTask/detail/index.vue'),
                name: 'realtimeSyncTaskDetail',
                meta: { title: '整库实时任务详情', activeMenu: '/dpp/integratioTask/wholeWarehouseRealTime' }
            }
        ]
    },
    {
        path: '/dpp/realtimeSyncTask/edit',
        component: Layout,
        hidden: true,
        permissions: ['dpp:realTimeDbSync:edit'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/realtimeSyncTask/editor/index.vue'),
                name: 'realtimeSyncTaskEdit',
                meta: { title: '编辑整库实时任务', activeMenu: '/dpp/integratioTask/wholeWarehouseRealTime' }
            }
        ]
    },
    {
        path: '/dpp/realtimeSyncTask/realtimeEdit',
        component: Layout,
        hidden: true,
        permissions: ['dpp:realTimeDbSync:edit'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/realtimeSyncTask/editor/realtime.vue'),
                name: 'realtimeSyncTaskRealtimeEdit',
                meta: { title: '编辑实时整库同步任务', activeMenu: '/dpp/integratioTask/wholeWarehouseRealTime' }
            }
        ]
    }
];
