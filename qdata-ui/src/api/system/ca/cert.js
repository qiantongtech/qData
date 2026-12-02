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

import request from '@/utils/request.js'

// Query certificate management list
export function listCert(query) {
  return request({
    url: '/ca/cert/list',
    method: 'get',
    params: query
  })
}

// Query certificate management details
export function getCert(id) {
  return request({
    url: '/ca/cert/' + id,
    method: 'get'
  })
}

// Added certificate management
export function addCert(data) {
  return request({
    url: '/ca/cert',
    method: 'post',
    data: data
  })
}

// Modify certificate management
export function updateCert(data) {
  return request({
    url: '/ca/cert',
    method: 'put',
    data: data
  })
}

// Remove certificate management
export function delCert(id) {
  return request({
    url: '/ca/cert/' + id,
    method: 'delete'
  })
}
