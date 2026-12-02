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

// Query data classification list
export function listDataCategory(query) {
  return request({
    url: '/dg/dataCategory/list',
    method: 'get',
    params: query
  })
}

export function listDataCategoryAll(query) {
  return request({
    url: '/dg/dataCategory/listAll',
    method: 'get',
    params: query
  })
}


// Query data classification details
export function getDataCategory(id) {
  return request({
    url: '/dg/dataCategory/' + id,
    method: 'get'
  })
}

// Query data classification tree
export function selectTreeDataCategory(query) {
  return request({
    url: '/dg/dataCategory/selectTree',
    method: 'get',
    params: query
  })
}

// Add new data classification
export function addDataCategory(data) {
  return request({
    url: '/dg/dataCategory',
    method: 'post',
    data: data
  })
}

// Modify data classification
export function updateDataCategory(data) {
  return request({
    url: '/dg/dataCategory',
    method: 'put',
    data: data
  })
}

// Delete data classification
export function delDataCategory(id) {
  return request({
    url: '/dg/dataCategory/' + id,
    method: 'delete'
  })
}

// Batch grading
export function batchDataLevel(data) {
  return request({
    url: '/dg/dataCategory/batchDataLevel',
    method: 'PUT',
    data: data
  })
}
