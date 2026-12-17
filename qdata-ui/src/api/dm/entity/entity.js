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

// 复用业务实体目录：数据板块 -> 主题域 -> 业务实体。
export function getDmEntityCatTree() {
  return request({ url: '/dm/entity/getCatTree', method: 'get' })
}

// 查询业务实体（业务对象/业务活动）列表
export function listDmEntity(query) {
  return request({
    url: '/dm/entity/list',
    method: 'get',
    params: query
  })
}

// 查询带是否创建模型状态的业务实体列表
export function listDmEntityWithModelStatus(query) {
  return request({
    url: '/dm/entity/hasCreatedModelList',
    method: 'get',
    params: query
  })
}

// 查询业务实体详情
export function getDmEntity(id) {
  return request({
    url: '/dm/entity/' + id,
    method: 'get'
  })
}

// 查询关系选择约束；编辑时传 entityId 以排除当前实体自己的关系
export function getDmEntityRelationConstraints(entityId) {
  return request({
    url: '/dm/entity/relationConstraints',
    method: 'get',
    params: entityId == null ? {} : { entityId }
  })
}

// 新增业务实体
export function addDmEntity(data) {
  return request({
    url: '/dm/entity',
    method: 'post',
    data
  })
}

// 修改业务实体
export function updateDmEntity(data) {
  return request({
    url: '/dm/entity',
    method: 'put',
    data
  })
}

// 删除业务实体
export function delDmEntity(ids) {
  return request({
    url: '/dm/entity/' + ids,
    method: 'delete'
  })
}

// 更改业务实体状态（上线/下线）
// 接口风格参考 /dm/model/updateStatus/{id}/{status}
// status: "1"=上线，"0"=下线
export function updateEntityStatus(id, status) {
  return request({
    url: `/dm/entity/updateStatus/${id}/${status}`,
    method: 'post'
  })
}

// 获取实体类目树
export function getCatTree(params) {
  return request({
    url: '/dm/entity/getCatTree',
    method: 'get',
    params
  })
}

// 查询概念模型实体关系图
export function getConceptModelGraph(data) {
  return request({
    url: '/dm/entity/conceptModel/graph',
    method: 'post',
    data: data
  })
}
