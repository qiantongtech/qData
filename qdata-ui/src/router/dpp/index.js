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
import integratio from './integratio/integratio'
import job from './job/job'
import developTask from './task/developTask'
import integratioTask from './task/integratioTask'
import synchronizeTask from './task/synchronizeTask'
import realtimeSyncTask from './task/realtimeSyncTask'
import offlineIntegration from './task/offlineIntegration'
import realtimeIntegration from './task/realtimeIntegration'
import offlineSyncInstance from './instance/offlineIntegration'
import realtimeSyncInstance from './instance/realtimeIntegration'
import realtimeSyncTaskInstance from './instance/realtimeSyncTask'
import synchronizeInstance from './instance/synchronize'
import datasource from './datasource/datasource'

// Merge routes under all dpp modules
const dppRouter = [
    {
        path: '/dpp/scriptTemplate',
        component: Layout,
        hidden: true,
        children: [
            {
                path: 'edit',
                name: 'ScriptTemplateEdit',
                component: () => import('@/views/dpp/scriptTemplate/edit.vue'),
                meta: { title: '修改脚本模板', activeMenu: '/dpp/developTask/developScriptTemplates', noCache: true }
            },
            {
                path: 'detail',
                name: 'ScriptTemplateDetail',
                component: () => import('@/views/dpp/scriptTemplate/detail.vue'),
                meta: { title: '脚本模板详情', activeMenu: '/dpp/developTask/developScriptTemplates', noCache: true }
            }
        ]
    },
    ...integratio,
    ...job,
    ...developTask,
    ...integratioTask,
    ...synchronizeTask,
    ...realtimeSyncTask,
    ...offlineIntegration,
    ...realtimeIntegration,
    ...offlineSyncInstance,
    ...realtimeSyncInstance,
    ...realtimeSyncTaskInstance,
    ...synchronizeInstance,
    ...datasource
]

export default dppRouter
