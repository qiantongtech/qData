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

// 数据资研发模块公共路由
export default [
    {
        path: '/dpp/synchronizeTask/add',
        component: Layout,
        hidden: true,
        permissions: ['dpp:synchronizeTask:add'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/synchronizeTask/add/index.vue'),
                name: 'synchronizeTaskAdd',
                meta: { title: '新增整库同步任务', activeMenu: '/dpp/integratioTask/synchronizeTask' }
            }
        ]
    },
    {
        path: '/dpp/synchronizeTask/detail',
        component: Layout,
        hidden: true,
        permissions: ['dpp:synchronizeTask:detail'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/synchronizeTask/detail/index.vue'),
                name: 'synchronizeTaskDetail',
                meta: { title: '整库同步任务详情', activeMenu: '/dpp/integratioTask/synchronizeTask' }
            }
        ]
    },
    {
        path: '/dpp/synchronizeTask/edit',
        component: Layout,
        hidden: true,
        permissions: ['dpp:synchronizeTask:edit'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/synchronizeTask/editor/index.vue'),
                name: 'synchronizeTaskEdit',
                meta: { title: '编辑整库同步任务', activeMenu: '/dpp/integratioTask/synchronizeTask' }
            }
        ]
    },
    {
        path: '/dpp/synchronizeTask/realtimeEdit',
        component: Layout,
        hidden: true,
        permissions: ['dpp:synchronizeTask:edit'],
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/synchronizeTask/editor/realtime.vue'),
                name: 'synchronizeTaskRealtimeEdit',
                meta: { title: '编辑实时整库同步任务', activeMenu: '/dpp/integratioTask/synchronizeTask' }
            }
        ]
    }
];
