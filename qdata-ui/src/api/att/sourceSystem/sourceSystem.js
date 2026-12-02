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

// Query source system list
export function listSourceSystem(query) {
  return request({
    url: '/att/sourceSystem/list',
    method: 'get',
    params: query
  })
}

// Query the list of all source systems
export function listValidSourceSystem(query) {
  return request({
    url: '/att/sourceSystem/listValid',
    method: 'get',
    params: query
  })
}

// Query source system details
export function getSourceSystem(id) {
  return request({
    url: '/att/sourceSystem/' + id,
    method: 'get'
  })
}

// Add source system
export function addSourceSystem(data) {
  return request({
    url: '/att/sourceSystem',
    method: 'post',
    data: data
  })
}

// Modify source system
export function updateSourceSystem(data) {
  return request({
    url: '/att/sourceSystem',
    method: 'put',
    data: data
  })
}

// Delete source system
export function delSourceSystem(id) {
  const ids = Array.isArray(id) ? id.join(',') : id
  return request({
    url: '/att/sourceSystem/' + ids,
    method: 'delete'
  })
}
