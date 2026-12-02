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

// Query tag management list
export function listAttTag(query) {
  return request({
    url: '/att/AttTag/list',
    method: 'get',
    params: query
  })
}
export function listDict(query) {
  return request({
    url: '/att/tag/listDict',
    method: 'get',
    params: query
  })
}

// Query tag management details
export function getAttTag(id) {
  return request({
    url: '/att/AttTag/' + id,
    method: 'get'
  })
}

// Add tag management
export function addAttTag(data) {
  return request({
    url: '/att/AttTag',
    method: 'post',
    data: data
  })
}

// Modify tag management
export function updateAttTag(data) {
  return request({
    url: '/att/AttTag',
    method: 'put',
    data: data
  })
}

// Delete tag management
export function delAttTag(id) {
  return request({
    url: '/att/AttTag/' + id,
    method: 'delete'
  })
}
