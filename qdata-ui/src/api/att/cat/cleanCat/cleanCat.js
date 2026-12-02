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

// Query the cleaning rule category list
export function listAttCleanCat(query) {
  return request({
    url: '/att/cleanCat/list',
    method: 'get',
    params: query
  })
}

// Query cleaning rule category details
export function getAttCleanCat(ID) {
  return request({
    url: '/att/cleanCat/' + ID,
    method: 'get'
  })
}

// Added cleaning rule category
export function addAttCleanCat(data) {
  return request({
    url: '/att/cleanCat',
    method: 'post',
    data: data
  })
}

// Modify cleaning rule category
export function updateAttCleanCat(data) {
  return request({
    url: '/att/cleanCat',
    method: 'put',
    data: data
  })
}

// Delete cleaning rule category
export function delAttCleanCat(ID) {
  return request({
    url: '/att/cleanCat/' + ID,
    method: 'delete'
  })
}
