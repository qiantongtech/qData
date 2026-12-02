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

import request from '@/utils/request.js'

// Query data asset field list
export function listDaAssetColumn(query) {
  return request({
    url: '/da/assetColumn/list',
    method: 'get',
    params: query
  })
}

// Query data asset field details
export function getDaAssetColumn(id) {
  return request({
    url: '/da/assetColumn/' + id,
    method: 'get'
  })
}

// Add new data asset field
export function addDaAssetColumn(data) {
  return request({
    url: '/da/assetColumn',
    method: 'post',
    data: data
  })
}

// Modify data asset fields
export function updateDaAssetColumn(data) {
  return request({
    url: '/da/assetColumn',
    method: 'put',
    data: data
  })
}

// Delete data asset fields
export function delDaAssetColumn(id) {
  return request({
    url: '/da/assetColumn/' + id,
    method: 'delete'
  })
}
// Preview

export function preview(data) {
  return request({
    url: '/da/asset/preview',
    method: 'post',
    data: data
  })
}

export function pageListByIds(query) {
  return request({
    url: '/da/assetColumn/listAssetColumnTerm',
    method: 'get',
    params: query
  });
}
