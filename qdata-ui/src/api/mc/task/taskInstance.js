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

import request from '@/utils/request'

// Query collection task instance list
export function listTaskInstance(query) {
  return request({
    url: '/mc/taskInstance/list',
    method: 'get',
    params: query
  })
}

// Query collection task instance details
export function getTaskInstance(id) {
  return request({
    url: '/mc/taskInstance/' + id,
    method: 'get'
  })
}

// Added collection task instance
export function addTaskInstance(data) {
  return request({
    url: '/mc/taskInstance',
    method: 'post',
    data: data
  })
}

// Modify collection task instance
export function updateTaskInstance(data) {
  return request({
    url: '/mc/taskInstance',
    method: 'put',
    data: data
  })
}

// Delete collection task instance
export function delTaskInstance(id) {
  return request({
    url: '/mc/taskInstance/' + id,
    method: 'delete'
  })
}
