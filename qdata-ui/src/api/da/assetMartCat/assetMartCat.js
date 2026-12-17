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

// 查询数据集市类目列表
export function listAssetMartCat(query) {
  return request({
    url: '/da/AssetMartCat/listAll',
    method: 'get',
    params: query
  })
}

// 查询数据集市类目详细
export function getAssetMartCat(id) {
  return request({
    url: '/da/AssetMartCat/' + id,
    method: 'get'
  })
}

// 新增数据集市类目
export function addAssetMartCat(data) {
  return request({
    url: '/da/AssetMartCat',
    method: 'post',
    data: data
  })
}

// 修改数据集市类目
export function updateAssetMartCat(data) {
  return request({
    url: '/da/AssetMartCat',
    method: 'put',
    data: data
  })
}

// 删除数据集市类目
export function delAssetMartCat(id) {
  return request({
    url: '/da/AssetMartCat/' + id,
    method: 'delete'
  })
}
