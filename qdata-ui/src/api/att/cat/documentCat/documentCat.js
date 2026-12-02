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

// Query standard information classification management list
export function listAttDocumentCat(query) {
  return request({
    url: '/att/documentCat/list',
    method: 'get',
    params: query
  })
}

// Query standard information classification management details
export function getAttDocumentCat(id) {
  return request({
    url: '/att/documentCat/' + id,
    method: 'get'
  })
}

// Added standard information classification management
export function addAttDocumentCat(data) {
  return request({
    url: '/att/documentCat',
    method: 'post',
    data: data
  })
}

// Modify standard information classification management
export function updateAttDocumentCat(data) {
  return request({
    url: '/att/documentCat',
    method: 'put',
    data: data
  })
}

// Delete standard information classification management
export function delAttDocumentCat(id) {
  return request({
    url: '/att/documentCat/' + id,
    method: 'delete'
  })
}
