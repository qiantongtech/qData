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

// Query the data warehouse hierarchical management list
export function listDataLayer(query) {
  return request({
    url: '/dm/dataLayer/list',
    method: 'get',
    params: query
  })
}

// Query the details of hierarchical management of data warehouse
export function getDataLayer(id) {
  return request({
    url: '/dm/dataLayer/' + id,
    method: 'get'
  })
}

// Query the data warehouse hierarchical management tree
export function treeDataLayer() {
  return request({
    url: '/dm/dataLayer/tree',
    method: 'get'
  })
}

// Added new data warehouse hierarchical management
export function addDataLayer(data) {
  return request({
    url: '/dm/dataLayer',
    method: 'post',
    data: data
  })
}

// Modify data warehouse hierarchical management
export function updateDataLayer(data) {
  return request({
    url: '/dm/dataLayer',
    method: 'put',
    data: data
  })
}

// Delete data warehouse hierarchical management
export function delDataLayer(id) {
  return request({
    url: '/dm/dataLayer/' + id,
    method: 'delete'
  })
}
