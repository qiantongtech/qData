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

// Query application management list
export function listClient(query) {
  return request({
    url: '/att/client/list',
    method: 'get',
    params: query
  })
}

// Query application management details
export function getClient(id) {
  return request({
    url: '/att/client/' + id,
    method: 'get'
  })
}

// Added application management
export function addClient(data) {
  return request({
    url: '/att/client',
    method: 'post',
    data: data
  })
}

// Modify application management
export function updateClient(data) {
  return request({
    url: '/att/client',
    method: 'put',
    data: data
  })
}

// Delete application management
export function delClient(id) {
  return request({
    url: '/att/client/' + id,
    method: 'delete'
  })
}

// Reset application key
export function resetSecret(id) {
  return request({
    url: '/att/client/reset/secret',
    params: {
      id: id
    },
    method: 'post'
  })
}
