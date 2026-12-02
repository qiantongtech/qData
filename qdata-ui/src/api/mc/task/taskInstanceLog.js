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

// Query collection task instance-log list
export function listTaskInstanceLog(query) {
  return request({
    url: '/mc/taskInstanceLog/list',
    method: 'get',
    params: query
  })
}

// Query collection task instance-log details
export function getTaskInstanceLog(taskInstanceId) {
  return request({
    url: '/mc/taskInstanceLog/' + taskInstanceId,
    method: 'get'
  })
}

// Added new collection task instance-log
export function addTaskInstanceLog(data) {
  return request({
    url: '/mc/taskInstanceLog',
    method: 'post',
    data: data
  })
}

// Modify the collection task instance-log
export function updateTaskInstanceLog(data) {
  return request({
    url: '/mc/taskInstanceLog',
    method: 'put',
    data: data
  })
}

// Delete collection task instance-log
export function delTaskInstanceLog(taskInstanceId) {
  return request({
    url: '/mc/taskInstanceLog/' + taskInstanceId,
    method: 'delete'
  })
}
