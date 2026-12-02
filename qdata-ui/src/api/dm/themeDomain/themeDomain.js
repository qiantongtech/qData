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

// Query the subject domain management list
export function listThemeDomain(query) {
  return request({
    url: '/dm/themeDomain/list',
    method: 'get',
    params: query
  })
}

// Query subject domain management details
export function getThemeDomain(id) {
  return request({
    url: '/dm/themeDomain/' + id,
    method: 'get'
  })
}

// Added subject domain management
export function addThemeDomain(data) {
  return request({
    url: '/dm/themeDomain',
    method: 'post',
    data: data
  })
}

// Modify subject area management
export function updateThemeDomain(data) {
  return request({
    url: '/dm/themeDomain',
    method: 'put',
    data: data
  })
}

// Delete subject domain management
export function delThemeDomain(id) {
  return request({
    url: '/dm/themeDomain/' + id,
    method: 'delete'
  })
}
