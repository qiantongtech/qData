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

// 查询逻辑模型字段列表
export function listModelColumn(query) {
  return request({ url: '/dm/modelColumn/list', method: 'get', params: query })
}

// 查询逻辑模型字段详情
export function getModelColumn(id) {
  return request({ url: `/dm/modelColumn/${id}`, method: 'get' })
}

// 新增逻辑模型字段
export function addModelColumn(data) {
  return request({ url: '/dm/modelColumn', method: 'post', data })
}

// 修改逻辑模型字段
export function updateModelColumn(data) {
  return request({ url: '/dm/modelColumn', method: 'put', data })
}

// 删除逻辑模型字段
export function delModelColumn(ids) {
  return request({ url: `/dm/modelColumn/${ids}`, method: 'delete' })
}
