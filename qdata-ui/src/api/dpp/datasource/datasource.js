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

/** Query data source list */
export function listDppDatasource(query) {
  return request({
    url: '/dpp/datasource/list',
    method: 'get',
    params: query
  })
}

/** Query data source details */
export function getDppDatasource(id) {
  return request({
    url: '/dpp/datasource/' + id,
    method: 'get'
  })
}

/** Add new data source */
export function addDppDatasource(data) {
  return request({
    url: '/dpp/datasource',
    method: 'post',
    data
  })
}

/** Modify data source */
export function updateDppDatasource(data) {
  return request({
    url: '/dpp/datasource',
    method: 'put',
    data
  })
}

/** Delete the data source (check whether the deletion front-end and back-end are referenced by data assets or metadata collection tasks) */
export function delDppDatasource(id) {
  return request({
    url: '/dpp/datasource/' + id,
    method: 'delete'
  })
}

/** Connection test */
export function testDppDatasource(id) {
  return request({
    url: '/dpp/datasource/test/' + id,
    method: 'post'
  })
}

/** Connection test (passing form parameters when not saved) */
export function testDppDatasourceForm(data) {
  return request({
    url: '/dpp/datasource/test',
    method: 'post',
    data
  })
}

/** Enable/disable data source */
export function toggleDppDatasourceStatus(id) {
  return request({
    url: '/dpp/datasource/status/' + id,
    method: 'put'
  })
}
