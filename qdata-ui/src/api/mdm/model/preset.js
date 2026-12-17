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

// 查询实体模型-字段(预置)列表
export function listPreset(query) {
  return request({
    url: '/mdm/modelColumnPreset/list',
    method: 'get',
    params: query
  })
}

// 查询实体模型-字段(预置)详细
export function getPreset(id) {
  return request({
    url: '/mdm/modelColumnPreset/' + id,
    method: 'get'
  })
}

// 新增实体模型-字段(预置)
export function addPreset(data) {
  return request({
    url: '/mdm/modelColumnPreset',
    method: 'post',
    data: data
  })
}

// 修改实体模型-字段(预置)
export function updatePreset(data) {
  return request({
    url: '/mdm/modelColumnPreset',
    method: 'put',
    data: data
  })
}

// 删除实体模型-字段(预置)
export function delPreset(id) {
  return request({
    url: '/mdm/modelColumnPreset/' + id,
    method: 'delete'
  })
}
