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
// Copyright (c) 2026 江苏千桐科技有限公司。原子指标接口。
import request from '@/utils/request'

// 查询原子指标列表
export function listDmMetricAtomic(query) {
  return request({
    url: '/dm/metric/atomic/list',
    method: 'get',
    params: query
  })
}

// 查询原子指标详情
export function getDmMetricAtomic(id) {
  return request({
    url: `/dm/metric/atomic/${id}`,
    method: 'get'
  })
}

// 新增原子指标
export function addDmMetricAtomic(data) {
  return request({
    url: '/dm/metric/atomic',
    method: 'post',
    data
  })
}

// 修改原子指标
export function updateDmMetricAtomic(data) {
  return request({
    url: '/dm/metric/atomic',
    method: 'put',
    data
  })
}

// 删除原子指标
export function delDmMetricAtomic(ids) {
  return request({
    url: `/dm/metric/atomic/${Array.isArray(ids) ? ids.join(',') : ids}`,
    method: 'delete'
  })
}

// 查询原子指标类目树
export function getDmMetricAtomicCatTree(query) {
  return request({
    url: '/dm/metric/atomic/getCatTree',
    method: 'get',
    params: query
  })
}

// 查询度量单位树
export function getMetricAtomicUnitTree() {
  return request({
    url: '/system/category/tree/A01',
    method: 'get'
  })
}
