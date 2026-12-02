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

// Query collection task list
export function listTask(query) {
  return request({
    url: '/mc/task/list',
    method: 'get',
    params: query
  })
}

// Query collection task details
export function getTask(id) {
  return request({
    url: '/mc/task/' + id,
    method: 'get'
  })
}

// Add new collection tasks
export function addTask(data) {
  return request({
    url: '/mc/task',
    method: 'post',
    data: data
  })
}

// Modify collection tasks
export function updateTask(data) {
  return request({
    url: '/mc/task',
    method: 'put',
    data: data
  })
}

// Delete collection task
export function delTask(id) {
  return request({
    url: '/mc/task/' + id,
    method: 'delete'
  })
}

// Get collection range
export function getRealtimeMcTaskScopeList(id) {
  return request({
    url: '/mc/task/getRealtimeMcTaskScopeList/' + id,
    method: 'get'
  })
}

// Task online and offline
export function updateReleaseJobTask(data) {
  return request({
    url: 'mc/task/updateReleaseJobTask',
    method: 'post',
    data
  })
}

// Scheduling online and offline
export function updateReleaseSchedule(data) {
  return request({
    url: 'mc/task/updateReleaseSchedule',
    method: 'post',
    data
  })
}

//Execute once
export function runJobOnce(data) {
  return request({
    url: `/mc/task/runJobOnce`,
    method: 'post',
    data
  })
}

// Get source system tree
export function sourceSystemTree(query) {
  return request({
    url: '/mc/task/sourceSystemTree',
    method: 'get',
    params: query
  })
}
// Delete collection tasks in batches
export function batchDeleteCheck(id) {
  return request({
    url: '/mc/task/batchDeleteCheck/' + id,
    method: 'get'
  });
}
