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

// Query Data Assets - List of Geospatial Services
export function listDaAssetGis(query) {
  return request({
    url: '/da/daAssetGis/list',
    method: 'get',
    params: query
  })
}

// Query data assets-Geospatial service details
export function getDaAssetGis(id) {
  return request({
    url: '/da/daAssetGis/' + id,
    method: 'get'
  })
}

// New data assets-Geospatial services
export function addDaAssetGis(data) {
  return request({
    url: '/da/daAssetGis',
    method: 'post',
    data: data
  })
}

// Modify Data Assets - Geospatial Services
export function updateDaAssetGis(data) {
  return request({
    url: '/da/daAssetGis',
    method: 'put',
    data: data
  })
}

// Delete Data Assets - Geospatial Services
export function delDaAssetGis(id) {
  return request({
    url: '/da/daAssetGis/' + id,
    method: 'delete'
  })
}
