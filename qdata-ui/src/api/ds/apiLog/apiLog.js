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

// Query API service call log list
export function listApiLog(query) {
  return request({
    url: '/ds/apiLog/list',
    method: 'get',
    params: query
  })
}

// Query API service call log details
export function getApiLog(ID) {
  return request({
    url: '/ds/apiLog/' + ID,
    method: 'get'
  })
}

// Added API service call log
export function addApiLog(data) {
  return request({
    url: '/ds/apiLog',
    method: 'post',
    data: data
  })
}

// Modify API service call log
export function updateApiLog(data) {
  return request({
    url: '/ds/apiLog',
    method: 'put',
    data: data
  })
}

// Delete API service call logs
export function delApiLog(ID) {
  return request({
    url: '/ds/apiLog/' + ID,
    method: 'delete'
  })
}
