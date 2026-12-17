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
import Layout from '@/layout/index.vue'

// System module dynamic routing, dynamic loading based on user permissions
export default [
  {
      path: '/sys/message',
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
      path: '/user/profile',
      component: Layout,
      hidden: true,
      redirect: 'noredirect',
      children: [
          {
              path: '',
              component: () => import('@/views/sys/system/user/profile/index.vue'),
              name: 'Profile',
              meta: { title: 'Personal Center', icon: 'user', lang: 'public.personalCenter' }
          }
      ]
  },
  {
      path: '/sys/notice/detail',
      component: Layout,
      hidden: true,
      children: [
          {
              path: '',
              component: () => import('@/views/sys/system/notice/detail/index.vue'),
              name: 'noticeDetail',
              meta: { title: 'Notice Details', activeMenu: '/sys/notice', lang: 'public.noticeDetail' }
          }
      ]
  },
  {
    path: '/sys/user/role-auth/:userId(\\d+)',
    component: Layout,
    hidden: true,
    permissions: ['system:user:edit'],
    children: [
      {
        path: '',
        component: () => import('@/views/sys/system/user/authRole.vue'),
        name: 'AuthRole',
        meta: { title: 'Assign Roles', activeMenu: '/sys/user', lang: 'public.assignRole' }
      }
    ]
  },
  {
    path: '/sys/role/user-auth/:roleId(\\d+)',
    component: Layout,
    hidden: true,
    permissions: ['system:role:edit'],
    children: [
      {
        path: '',
        component: () => import('@/views/sys/system/role/authUser.vue'),
        name: 'AuthUser',
        meta: { title: 'Assign Users', activeMenu: '/sys/role', lang: 'public.assignUser' }
      }
    ]
  },
  {
    path: '/sys/dict/data/:dictId(\\d+)',
    component: Layout,
    hidden: true,
    permissions: ['system:dict:list'],
    children: [
      {
        path: '',
        component: () => import('@/views/sys/system/dict/data/index.vue'),
        name: 'Data',
        meta: { title: 'Dictionary Data', activeMenu: '/sys/dict', lang: 'public.dictionaryData' }
      }
    ]
  },
  {
    path: '/monitor/job/log/:jobId(\\d+)',
    component: Layout,
    hidden: true,
    permissions: ['monitor:job:list'],
    children: [
      {
        path: '',
        component: () => import('@/views/sys/monitor/job/log/index.vue'),
        name: 'JobLog',
        meta: { title: 'Schedule Log', activeMenu: '/monitor/job', lang: 'public.scheduleLog' }
      }
    ]
  },
  {
    path: '/tool/gen/edit/:tableId(\\d+)',
    component: Layout,
    hidden: true,
    permissions: ['tool:gen:edit'],
    children: [
      {
        path: '',
        component: () => import('@/views/sys/tool/gen/edit/index.vue'),
        name: 'GenEdit',
        meta: { title: 'Edit Generation Configuration', activeMenu: '/tool/gen', lang: 'public.editGenerationConfig' }
      }
    ]
  }
]
