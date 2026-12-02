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

// Query data assets-topic association list
export function listDaAssetThemeRel(query) {
  return request({
    url: '/da/daAssetThemeRel/list',
    method: 'get',
    params: query
  })
}

// Query data assets-topic association details
export function getDaAssetThemeRel(id) {
  return request({
    url: '/da/daAssetThemeRel/' + id,
    method: 'get'
  })
}

// Added new data asset-theme association relationship
export function addDaAssetThemeRel(data) {
  return request({
    url: '/da/daAssetThemeRel',
    method: 'post',
    data: data
  })
}

// Modify the data asset-topic association relationship
export function updateDaAssetThemeRel(data) {
  return request({
    url: '/da/daAssetThemeRel',
    method: 'put',
    data: data
  })
}

// Delete data asset-topic association relationship
export function delDaAssetThemeRel(id) {
  return request({
    url: '/da/daAssetThemeRel/' + id,
    method: 'delete'
  })
}
