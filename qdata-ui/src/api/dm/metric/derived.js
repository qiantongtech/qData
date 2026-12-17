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

// 查询派生指标当前粒度和时效对应的上游逻辑表集合。
export function getDerivedUpstreamDependencies(id) {
  return request({ url: `/dm/metric/derived/${id}/upstreamDependencies`, method: 'get' })
}

// 查询派生指标类目树（数据板块/主题域/DWS汇总逻辑表）
export function getDmMetricDerivedCatTree(params) {
  return request({ url: '/dm/metric/derived/getCatTree', method: 'get', params })
}

// 按统计粒度和时效匹配直接逻辑表，并扩展一层关联后查询两类选项。
export function getDerivedOptionsByGrains(statisticsEntityIds, dataTimeliness) {
  return request({
    url: '/dm/metric/derived/optionsByGrains',
    method: 'get',
    params: { statisticsEntityIds: statisticsEntityIds.join(','), dataTimeliness },
  })
}

// 查询派生指标列表
export function listDerived(query) {
  return request({
    url: '/dm/metric/derived/list',
    method: 'get',
    params: { ...query, themeDomainIds: query.themeDomainIds?.length ? query.themeDomainIds.join(',') : undefined },
  })
}

// 查询真实DWS汇总表筛选选项，使用ID作为选项值。
export function getDerivedSummaryTableOptions() {
  return request({ url: '/dm/metric/derived/summaryTableOptions', method: 'get' })
}

// 新增表单英文名校验；新增接口会再次校验。
export function checkDerivedEngName(engName, id) {
  return request({ url: '/dm/metric/derived/checkEngName', method: 'get', params: { engName, id } })
}

// 启用或禁用派生指标
export function updateDerivedStatus(id, validFlag) {
  return request({ url: `/dm/metric/derived/updateStatus/${id}/${validFlag}`, method: 'post' })
}

// 查询派生指标详情
export function getDerived(id) {
  return request({ url: `/dm/metric/derived/${id}`, method: 'get' })
}

// 新增派生指标
export function addDerived(data) {
  return request({ url: '/dm/metric/derived', method: 'post', data })
}

// 修改派生指标
export function updateDerived(data) {
  return request({ url: '/dm/metric/derived', method: 'put', data })
}

// 删除派生指标
export function delDerived(ids) {
  return request({ url: `/dm/metric/derived/${ids}`, method: 'delete' })
}
