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

export default [
    {
        path: '/dg/meta/management/add',
        component: Layout,
        hidden: true,
        permissions: ['meta:unreleased:structured:table:add'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/structured/table/handle/index.vue'),
                name: 'UnreleasedStructuredTableAdd',
                meta: { title: 'Add Table Metadata', activeMenu: '/dg/meta/management', lang: 'public.addTableMetadata' }
            }
        ]
    },
    {
        path: '/dg/meta/management/edit',
        component: Layout,
        hidden: true,
        permissions: ['meta:unreleased:structured:table:edit'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/structured/table/handle/index.vue'),
                name: 'UnreleasedStructuredTableEdit',
                meta: { title: 'Edit Table Metadata', activeMenu: '/dg/meta/management', lang: 'public.editTableMetadata' }
            }
        ]
    },

    {
        path: '/dg/meta/management/detail',
        component: Layout,
        hidden: true,
        permissions: ['meta:unreleased:structured:table:detail'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/structured/table/detail/index.vue'),
                name: 'UnreleasedStructuredTableDetail',
                meta: { title: 'Table Metadata Details', activeMenu: '/dg/meta/management', lang: 'public.tableMetadataDetail' }
            }
        ]
    },

    {
        path: '/dg/meta/management/compare',
        component: Layout,
        hidden: true,
        permissions: ['meta:unreleased:structured:table:detail'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/compare/index.vue'),
                name: 'UnreleasedStructuredTableCompare',
                meta: { title: 'Version Comparison', activeMenu: '/dg/meta/management', lang: 'meta.unreleased.structured.table.detail.compareVersion' }
            }
        ]
    },

    {
        path: '/dg/meta/comparison/detail',
        component: Layout,
        hidden: true,
        permissions: ['meta:released:structured:table:detail'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/structured/table/detail/index.vue'),
                name: 'ReleasedStructuredTableDetail',
                meta: { title: 'Table Metadata Details', activeMenu: '/dg/meta/comparison', lang: 'public.tableMetadataDetail' }
            }
        ]
    },

    {
        path: '/dg/meta/comparison/compare',
        component: Layout,
        hidden: true,
        permissions: ['meta:released:structured:table:detail'],
        children: [
            {
                path: '',
                component: () =>
                    import('@/views/meta/unreleased/compare/index.vue'),
                name: 'ReleasedStructuredTableCompare',
                meta: { title: 'Version Comparison', activeMenu: '/dg/meta/comparison', lang: 'meta.unreleased.structured.table.detail.compareVersion' }
            }
        ]
    },

];
