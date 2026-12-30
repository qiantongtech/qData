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
        path: '/dpp/job/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/job/add/index.vue'),
                name: 'jobAdd',
                meta: { title: '作业管理新增', activeMenu: '/dpp/Job' }
            }
        ]
    },
    {
        path: '/dpp/job/edit',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/job/edit/index.vue'),
                name: 'jobEdit',
                meta: { title: '作业管理配置', activeMenu: '/dpp/Job' }
            },
        ]
    },
    {
        path: '/dpp/instance/job/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/instance/job/detail/index.vue'),
                name: 'jobInstanceDetail',
                meta: { title: '作业实例详情', activeMenu: '/dpp/instance/job', lang: 'dpp.jobDag.detail' }
            }
        ]
    },
    {
        path: '/dpp/job/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/job/detail/index.vue'),
                name: 'jobDetail',
                meta: { title: '作业管理详情', activeMenu: '/dpp/Job' }
            }
        ]
    },

];
