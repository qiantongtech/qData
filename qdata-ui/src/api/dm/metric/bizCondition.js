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

// 查询业务限定列表
export function listBizCondition(query) {
  return request({
    url: '/dm/metric/bizCondition/list',
    method: 'get',
    params: query,
  })
}

// 查询业务板块-主题域-来源逻辑表树
export function getBizConditionTree(params) {
  return request({ url: '/dm/metric/bizCondition/tree', method: 'get', params })
}

// 查询业务限定详情
export function getBizCondition(id) {
  return request({ url: `/dm/metric/bizCondition/${id}`, method: 'get' })
}

// 新增业务限定
export function addBizCondition(data) {
  return request({ url: '/dm/metric/bizCondition', method: 'post', data })
}

// 修改业务限定
export function updateBizCondition(data) {
  return request({ url: '/dm/metric/bizCondition', method: 'put', data })
}

// 使用后端 Druid 校验 SQL 条件和来源字段
export function validateBizConditionLogic(data) {
  return request({ url: '/dm/metric/bizCondition/validateLogic', method: 'post', data })
}

// 修改业务限定状态
export function updateBizConditionStatus(id, status) {
  return request({ url: `/dm/metric/bizCondition/updateStatus/${id}/${status}`, method: 'post' })
}

// 删除业务限定
export function delBizCondition(ids) {
  return request({ url: `/dm/metric/bizCondition/${ids}`, method: 'delete' })
}

// 批量删除校验
export function batchDeleteCheck(ids) {
  return request({ url: `/dm/metric/bizCondition/batchDeleteCheck/${ids}`, method: 'get' })
}
