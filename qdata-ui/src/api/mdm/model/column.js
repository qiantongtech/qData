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

// 查询实体模型-字段列表
export function listColumn(query) {
  return request({
    url: '/mdm/modelColumn/list',
    method: 'get',
    params: query
  })
}

// 查询实体模型-字段详细
export function getColumn(id) {
  return request({
    url: '/mdm/modelColumn/' + id,
    method: 'get'
  })
}

// 新增实体模型-字段
export function addColumn(data) {
  return request({
    url: '/mdm/modelColumn',
    method: 'post',
    data: data
  })
}

// 修改实体模型-字段
export function updateColumn(data) {
  return request({
    url: '/mdm/modelColumn',
    method: 'put',
    data: data
  })
}

// 删除实体模型-字段
export function delColumn(id) {
  return request({
    url: '/mdm/modelColumn/' + id,
    method: 'delete'
  })
}

// 根据模型id查询实体模型-字段列表
export function listByModelId(modelId) {
  return request({
    url: '/mdm/modelColumn/listByModelId',
    method: 'get',
    params: { modelId }
  })
}

// 根据模型id和presetFlag查询实体模型-字段列表
export function listByModelIdAndPresetFlag(modelId, presetFlag) {
  const params = typeof modelId === 'object' ? modelId : { modelId, presetFlag }
  return request({
    url: '/mdm/modelColumn/listByModelIdAndPresetFlag',
    method: 'get',
    params
  })
}

// 查询字段关联的元数据列表
export function listColumnAndDataElem(query) {
  return request({
    url: '/mdm/modelColumn/listColumnAndDataElem',
    method: 'get',
    params: query
  })
}

// 解除字段与元数据关系
export function removeDataElem(ids) {
  return request({
    url: '/mdm/modelColumn/removeDataElem/' + ids,
    method: 'delete'
  })
}

// 查询字段与元数据关系详情
export function getColumnAndDataElemById(id) {
  return request({
    url: '/mdm/modelColumn/getColumnAndDataElemById/' + id,
    method: 'get'
  })
}
