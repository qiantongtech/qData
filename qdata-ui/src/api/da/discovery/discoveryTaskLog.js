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

// Query the data discovery task log list
export function listDaDiscoveryTaskLog(query) {
  return request({
    url: '/da/discoveryTaskLog/list',
    method: 'get',
    params: query
  })
}
// View
export function logDetailCat(query) {
  return request({
    url: '/da/discoveryTaskLog/logDetailCat',
    method: 'get',
    params: query
  })
}

export function downloadLog(query) {
  return request({
    url: '/da/discoveryTaskLog/downloadLog',
    method: 'get',
    params: query
  })
}


// Query data discovery task log details
export function getDaDiscoveryTaskLog(id) {
  return request({
    url: '/da/discoveryTaskLog/' + id,
    method: 'get'
  })
}

// Added data discovery task log
export function addDaDiscoveryTaskLog(data) {
  return request({
    url: '/da/discoveryTaskLog',
    method: 'post',
    data: data
  })
}

// Modify data discovery task log
export function updateDaDiscoveryTaskLog(data) {
  return request({
    url: '/da/discoveryTaskLog',
    method: 'put',
    data: data
  })
}

// Delete data discovery task logs
export function delDaDiscoveryTaskLog(id) {
  return request({
    url: '/da/discoveryTaskLog/' + id,
    method: 'delete'
  })
}
