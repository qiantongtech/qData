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

// 查询实体模型列表
export function listModel(query) {
  return request({
    url: '/mdm/model/list',
    method: 'get',
    params: query
  })
}

// 查询实体模型详细
export function getModel(id) {
  return request({
    url: '/mdm/model/' + id,
    method: 'get'
  })
}

// 新增实体模型
export function addModel(data) {
  return request({
    url: '/mdm/model',
    method: 'post',
    data: data
  })
}

// 修改实体模型
export function updateModel(data) {
  return request({
    url: '/mdm/model',
    method: 'put',
    data: data
  })
}

// 删除实体模型
export function delModel(id) {
  return request({
    url: '/mdm/model/' + id,
    method: 'delete'
  })
}

// 发布实体模型
export function createMdmMaterializedTable(data) {
  return request({
    url: '/mdm/model/createMdmMaterializedTable',
    method: 'post',
    data
  })
}

// 查询模型数据
export function getModelData(modelId, params) {
  return request({
    url: '/mdm/model/data/' + modelId,
    method: 'get',
    params: params
  })
}

// 新增模型数据
export function addModelData(modelId, data) {
  return request({
    url: '/mdm/model/data/' + modelId,
    method: 'post',
    data: data
  })
}

// 修改模型数据
export function updateModelData(modelId, data) {
  return request({
    url: '/mdm/model/data/' + modelId,
    method: 'put',
    data: data
  })
}

// 删除模型数据
export function deleteModelData(modelId, dataId) {
  return request({
    url: '/mdm/model/data/' + modelId,
    method: 'delete',
    params: { dataId }
  })
}

// 停用/启用模型数据
export function updateModelDataStatus(modelId, dataId, status) {
  return request({
    url: '/mdm/model/data/' + modelId + '/status',
    method: 'put',
    params: { dataId, status }
  })
}

// 获取自动编码预览
export function getAutoCodes(modelId) {
  return request({
    url: '/mdm/model/data/' + modelId + '/autoCodes',
    method: 'get'
  })
}
