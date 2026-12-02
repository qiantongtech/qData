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

// Query the list of data integration task instances
export function listDppEtlTaskInstance(query) {
  return request({
    url: '/dpp/etlTaskInstance/list',
    method: 'get',
    params: query
  })
}

// Query ETL task instance statistics
export function getEtlTaskInstanceStatistics(query) {
  return request({
    url: '/dpp/etlTaskInstance/statistics',
    method: 'get',
    params: query
  })
}

// Query data integration task instance details
export function getDppEtlTaskInstance(id) {
  return request({
    url: '/dpp/etlTaskInstance/' + id,
    method: 'get'
  })
}

// Added data integration task instance
export function addDppEtlTaskInstance(data) {
  return request({
    url: '/dpp/etlTaskInstance',
    method: 'post',
    data: data
  })
}

// Modify data integration task instance
export function updateDppEtlTaskInstance(data) {
  return request({
    url: '/dpp/etlTaskInstance',
    method: 'put',
    data: data
  })
}

// Delete a data integration task instance
export function delDppEtlTaskInstance(id) {
  return request({
    url: '/dpp/etlTaskInstance/' + id,
    method: 'delete'
  })
}

// Query the list of data integration task instances
export function listDppEtlTreeList(query) {
  return request({
    url: '/dpp/etlTaskInstance/treeList',
    method: 'get',
    params: query
  })
}
// Get a list of subtasks
export function subNodeList(query) {
  return request({
    url: '/dpp/etlTaskInstance/subNodeList',
    method: 'get',
    params: query
  })
}

