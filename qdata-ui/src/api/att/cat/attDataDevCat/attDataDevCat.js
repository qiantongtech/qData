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

// Query the data development category management list
export function listAttDataDevCat(query) {
  return request({
    url: '/att/AttDataDevCat/list',
    method: 'get',
    params: query
  })
}

// Query data development category management details
export function getAttDataDevCat(id) {
  return request({
    url: '/att/AttDataDevCat/' + id,
    method: 'get'
  })
}

// Added new data development category management
export function addAttDataDevCat(data) {
  return request({
    url: '/att/AttDataDevCat',
    method: 'post',
    data: data
  })
}

// Modify data development category management
export function updateAttDataDevCat(data) {
  return request({
    url: '/att/AttDataDevCat',
    method: 'put',
    data: data
  })
}

// Delete data development category management
export function delAttDataDevCat(id) {
  return request({
    url: '/att/AttDataDevCat/' + id,
    method: 'delete'
  })
}
