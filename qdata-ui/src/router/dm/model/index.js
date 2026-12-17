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
        path: '/dm/model/summaryLogicTable/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/summaryLogicTable/create.vue'),
                name: 'summaryLogicTableAdd',
                meta: { title: '新增汇总逻辑表', activeMenu: '/dm/model/summaryLogicTable' }
            }
        ]
    },
    {
        path: '/dm/model/summaryLogicTable/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/summaryLogicTable/detail/index.vue'),
                name: 'summaryLogicTableDetail',
                meta: { title: '汇总逻辑表详情', activeMenu: '/dm/model/summaryLogicTable' }
            }
        ]
    },
    {
        path: '/dm/metric/bizCondition/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/metric/bizCondition/add/index.vue'),
                name: 'metricModelingAdd',
                meta: { title: '新增业务限定', activeMenu: '/dm/metric/bizCondition' }
            }
        ]
    },
    {
        path: '/dm/metric/bizCondition/addFromFact',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/metric/bizCondition/add/index.vue'),
                name: 'metricModelingAddFromFact',
                meta: { title: '新增业务限定', activeMenu: '/dm/model/fact' }
            }
        ]
    },
    {
        path: '/dm/metric/bizCondition/addFromDimension',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/metric/bizCondition/add/index.vue'),
                name: 'metricModelingAddFromDimension',
                meta: { title: '新增业务限定', activeMenu: '/dm/model/dimensionModel' }
            }
        ]
    },
    {
        path: '/dm/metric/bizCondition/detail',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/metric/bizCondition/detail/index.vue'),
                name: 'bizConditionDetail',
                meta: { title: '业务限定详情', activeMenu: '/dm/metric/bizCondition' }
            }
        ]
    },
    {
        path: '/dm/metric/bizCondition/compare',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/metric/bizCondition/compare/index.vue'),
                name: 'BizConditionVersionCompare',
                meta: { title: '版本对比', activeMenu: '/dm/metric/bizCondition' }
            }
        ]
    },
    {
        path: '/dm/model/summaryLogicTable/compare',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/components/version/components/index.vue'),

                name: 'DmSummaryLogicTableVersionCompare',
                meta: { title: '汇总逻辑表版本对比', activeMenu: '/dm/model/summaryLogicTable' }
            }
        ]
    },
    {
        path: '/dm/model/fact/compare',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/components/version/components/index.vue'),

                name: 'DmFactVersionCompare',
                meta: { title: '事实逻辑表版本对比', activeMenu: '/dm/model/fact' }
            }
        ]
    },
    {
        path: '/dm/model/dimension/compare',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/dimension/compare/index.vue'),
                name: 'DmDimensionTableVersionCompare',
                meta: { title: '维度逻辑表版本对比', activeMenu: '/dm/model/dimensionModel' }
            }
        ]
    },
    {
        path: '/dm/model/logicTable/add',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/logicTable/add/index.vue'),
                name: '新增逻辑表',
                meta: { title: '新增逻辑表', activeMenu: '/dm/model/fact' }
            }
        ]
    },
    {
        path: '/dm/model/logicTable/addFromConceptual',
        component: Layout,
        hidden: true,
        children: [
            {
                path: '',
                component: () => import('@/views/dm/model/logicTable/add/index.vue'),
                name: '新增逻辑表FromConceptual',
                meta: { title: '新增逻辑表', activeMenu: '/dm/business/conceptualModel' }
            }
        ]
    },
];
