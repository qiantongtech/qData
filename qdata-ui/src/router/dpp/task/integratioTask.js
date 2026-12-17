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
        path: '/dpp/integratioTask/fileImport/add',
        component: Layout,
        hidden: true,
        children: [{ path: '', component: () => import('@/views/dpp/task/integratioTask/fileImport/add/index.vue'), name: 'integratioTaskFileImportAdd', meta: { title: '新增批量文件入库任务', activeMenu: '/dpp/integratioTask/fileImport' } }]
    },
    {
        path: '/dpp/integratioTask/fileImport/edit',
        component: Layout,
        hidden: true,
        children: [{ path: '', component: () => import('@/views/dpp/task/integratioTask/fileImport/add/index.vue'), name: 'integratioTaskFileImportEdit', meta: { title: '配置批量文件入库任务', activeMenu: '/dpp/integratioTask/fileImport' } }]
    },
    {
        path: '/dpp/integratioTask/fileImport/detail',
        component: Layout,
        hidden: true,
        children: [{ path: '', component: () => import('@/views/dpp/task/integratioTask/fileImport/detail/index.vue'), name: 'integratioTaskFileImportDetail', meta: { title: '批量文件入库任务详情', activeMenu: '/dpp/integratioTask/fileImport' } }]
    },
    {
        path: '/dpp/integratioTask/fileImport/instances',
        component: Layout,
        hidden: true,
        children: [{ path: '', component: () => import('@/views/dpp/task/integratioTask/fileImport/instances/index.vue'), name: 'integratioTaskFileImportInstances', meta: { title: '批量文件入库任务实例', activeMenu: '/dpp/integratioTask/fileImport' } }]
    },
    {
        path: '/dpp/integratioTask/fileImport/instanceDetail',
        component: Layout,
        hidden: true,
        children: [{ path: '', component: () => import('@/views/dpp/task/integratioTask/fileImport/instanceDetail/index.vue'), name: 'integratioTaskFileImportInstanceDetail', meta: { title: '批量文件入库任务实例详情', activeMenu: '/dpp/integratioTask/fileImport' } }]
    },
    {
        path: '/dpp/integratioTask/batch/edit',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/integratioTask/edit/index.vue'),
                name: 'integratioTaskBatchEdit',
                meta: { title: '离线集成任务配置', activeMenu: '/dpp/integratioTask/batchETL' }
            },
        ]
    },
    {
        path: '/dpp/integratioTask/batch/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/integratioTask/detail/index.vue'),
                name: 'integratioTaskBatchDetail',
                meta: { title: '离线集成任务详情', activeMenu: '/dpp/integratioTask/batchETL' }
            }
        ]
    },
    {
        path: '/dpp/integratioTask/stream/edit',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/integratioTask/edit/index.vue'),
                name: 'integratioTaskStreamEdit',
                meta: { title: '实时集成任务配置', activeMenu: '/dpp/integratioTask/streamETL' }
            },
        ]
    },
    {
        path: '/dpp/integratioTask/stream/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dpp/task/integratioTask/detail/index.vue'),
                name: 'integratioTaskStreamDetail',
                meta: { title: '实时集成任务详情', activeMenu: '/dpp/integratioTask/streamETL' }
            }
        ]
    },

];
