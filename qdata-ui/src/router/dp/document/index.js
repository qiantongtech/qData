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

// Standard
export default [
    {
        path: '/dm/document/national/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dp/document/detail/index.vue'),
                name: 'national',
                meta: { title: 'National Standard Details', activeMenu: '/dm/document/national', lang: 'public.nationalStandardDetail' }
            },
        ]
    },
    {
        path: '/dm/document/industry/detail',
        component: Layout,
        children: [

            {
                path: '',
                component: () => import('@/views/dp/document/detail/index.vue'),
                name: 'industrylocal',
                meta: { title: 'Industry Standard Details', activeMenu: '/dm/document/industry', lang: 'public.industryStandardDetail' }
            },

        ]
    },
    {
        path: '/dm/document/provincial/detail',
        component: Layout,
        children: [


            {
                path: '',
                component: () => import('@/views/dp/document/detail/index.vue'),
                name: 'provincial',
                meta: { title: 'Local Standard Details', activeMenu: '/dm/document/provincial', lang: 'public.localStandardDetail' }
            },

        ]
    },
    {
        path: '/dm/document/group/detail',
        component: Layout,
        children: [
            {
                path: '',
                component: () => import('@/views/dp/document/detail/index.vue'),
                name: 'groupDetail',
                meta: { title: 'Group Standard Details', activeMenu: '/dm/document/group', lang: 'public.groupStandardDetail' }
            },

        ]
    },
    {
        path: '/dm/document/search/detail',
        component: Layout,
        children: [
            {
                path: '',
                component: () => import('@/views/dp/document/detail/index.vue'),
                name: 'search',
                meta: { title: 'Standard Search Details', activeMenu: '/dm/document/search', lang: 'public.standardSearchDetail' }
            },
        ]
    },
]
//     }
// ];
