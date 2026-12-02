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

// Query desensitization list list
export function listDgDesensitizeList(query) {
  return request({
    url: '/dg/DgDesensitizeList/list',
    method: 'get',
    params: query
  })
}

// Query the desensitization list list associated with the desensitization rule (pass the ruleId more than the desensitization list list)
export function listDgDesensitizeListByRuleId(query) {
  return request({
    url: '/dg/DgDesensitizeList/listByRuleId',
    method: 'get',
    params: query
  })
}

// Check the desensitization list details
export function getDgDesensitizeList(id) {
  return request({
    url: '/dg/DgDesensitizeList/' + id,
    method: 'get'
  })
}

// Added desensitization list
export function addDgDesensitizeList(data) {
  return request({
    url: '/dg/DgDesensitizeList',
    method: 'post',
    data: data
  })
}

// Modify desensitization list
export function updateDgDesensitizeList(data) {
  return request({
    url: '/dg/DgDesensitizeList',
    method: 'put',
    data: data
  })
}

// Delete desensitization list
export function delDgDesensitizeList(ids) {
  const idStr = Array.isArray(ids) ? ids.join(',') : ids
  return request({
    url: '/dg/DgDesensitizeList/' + idStr,
    method: 'delete'
  })
}
