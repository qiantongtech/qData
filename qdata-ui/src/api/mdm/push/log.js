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

// 查询主数据推送-实例-日志列表
export function listLog(query) {
  return request({
    url: '/mdm/pushInstanceLog/list',
    method: 'get',
    params: query
  })
}

// 查询主数据推送-实例-日志详细
export function getLog(pushInstanceId) {
  return request({
    url: '/mdm/pushInstanceLog/' + pushInstanceId,
    method: 'get'
  })
}

// 新增主数据推送-实例-日志
export function addLog(data) {
  return request({
    url: '/mdm/pushInstanceLog',
    method: 'post',
    data: data
  })
}

// 修改主数据推送-实例-日志
export function updateLog(data) {
  return request({
    url: '/mdm/pushInstanceLog',
    method: 'put',
    data: data
  })
}

// 删除主数据推送-实例-日志
export function delLog(pushInstanceId) {
  return request({
    url: '/mdm/pushInstanceLog/' + pushInstanceId,
    method: 'delete'
  })
}
