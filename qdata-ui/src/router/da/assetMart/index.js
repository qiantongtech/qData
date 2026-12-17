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

// Data mart module hidden detail routes
export default [
    {
        path: '/da/assetMart/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/assetMart/detail/index.vue'),
                name: 'assetMartDetail',
                meta: { title: '数据集市详情', activeMenu: '/da/assetMart' }
            }
        ]
    },
    {
        path: '/da/assetMartApply/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/assetMart/detail/index.vue'),
                name: 'assetMartApplyDetail',
                meta: { title: '我的申请详情', activeMenu: '/da/assetMartApply' }
            }
        ]
    },
    {
        path: '/da/assetMartAudit/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/da/assetMart/detail/index.vue'),
                name: 'assetMartAuditetail',
                meta: { title: '审批工单详情', activeMenu: '/da/assetMartAudit' }
            }
        ]
    },
];
