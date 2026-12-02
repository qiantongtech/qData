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

// Query data assets-external API list
export function listApi(query) {
  return request({
    url: '/da/api/list',
    method: 'get',
    params: query
  })
}

// Query data assets-external API details
export function getApi(id) {
  return request({
    url: '/da/api/' + id,
    method: 'get'
  })
}

// New data assets-external API
export function addApi(data) {
  return request({
    url: '/da/api',
    method: 'post',
    data: data
  })
}

// Modify data assets - external API
export function updateApi(data) {
  return request({
    url: '/da/api',
    method: 'put',
    data: data
  })
}

// Deleting Data Assets - External API
export function delApi(id) {
  return request({
    url: '/da/api/' + id,
    method: 'delete'
  })
}
