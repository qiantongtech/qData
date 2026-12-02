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

// System module public routing
export default [
    {
        path: '/redirect',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '/redirect/:path(.*)',
                component: () => import('@/views/sys/redirect/index.vue')
            }
        ]
    },
    {
        path: '/sso',
        component: () => import('@/views/sys/sso'),
        hidden: true
    },
    {
        path: '/login',
        component: () => import('@/views/sys/login.vue'),
        hidden: true
    },
    {
        path: '/register',
        component: () => import('@/views/sys/register.vue'),
        hidden: true
    },
    {
        path: '/:pathMatch(.*)*',
        component: () => import('@/views/sys/error/404.vue'),
        hidden: true
    },
    {
        path: '/401',
        component: () => import('@/views/sys/error/401.vue'),
        hidden: true
    },
    {
        path: '',
        component: Layout,
        redirect: '/index',
        children: [
            {
                path: '/index',
                component: () => import('@/views/sys/index.vue'),
                name: 'Index',
                meta: { title: 'Home', icon: 'dashboard', affix: true, lang: 'public.home' }
            }
        ]
    },
    {
        path: '/developing',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/sys/developing/index.vue'),
                name: 'Developing',
                meta: { title: 'Feature Under Development', lang: 'public.featureDeveloping' }
            }
        ]
    },
    {
        path: '/sys/system/bases/message',
        component: Layout,
        redirect: 'message',
        children: [
            {
                path: '',
                component: () => import('@/views/sys/system/message/index.vue'),
                name: 'Message',
                meta: { title: 'My Messages', icon: 'message', lang: 'public.myMessages' },
                hidden: true
            }
        ]
    },
    {
        path: '/user',
        component: Layout,
        hidden: true,
        redirect: 'noredirect',
        children: [
            {
                path: 'profile',
                component: () => import('@/views/sys/system/user/profile/index.vue'),
                name: 'Profile',
                meta: { title: 'Personal Center', icon: 'user', lang: 'public.personalCenter' }
            }
        ]
    },
    {
        path: '/system',
        component: Layout,
        hidden: true,
        redirect: 'noredirect',
        children: [
            {
                path: 'user',
                component: () => import('@/views/sys/system/user/index.vue'),
                name: 'User',
                meta: { title: 'User Management', icon: 'user', lang: 'public.userManagement' }
            }
        ]
    },
    {
        path: '/sys/system/notice/detail',
        component: Layout,
        redirect: 'notice',
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/sys/system/notice/detail.vue'),
                name: 'noticeDetail',
                meta: { title: 'Notice Details', activeMenu: '/system/notice', lang: 'public.noticeDetail' }
            }
        ]
    },
];
