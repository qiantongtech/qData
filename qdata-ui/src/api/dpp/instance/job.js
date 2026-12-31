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

// Query the list of data integration task instances
export function listDppEtlTaskInstance(query) {
  return request({
    url: '/dpp/etlTaskInstance/list',
    method: 'get',
    params: query
  })
}

export function getPythonOutputs(id) {
  return request({
    url: `/dpp/etlTaskInstance/pythonOutputs/${id}`,
    method: 'get'
  })
}

// Query ETL task instance statistics
export function getEtlTaskInstanceStatistics(query) {
  return request({
    url: '/dpp/etlTaskInstance/statistics',
    method: 'get',
    params: query
  })
}

// Query data integration task instance details
export function getDppEtlTaskInstance(id) {
  return request({
    url: '/dpp/etlTaskInstance/' + id,
    method: 'get'
  })
}

// Query the list of data integration task instances
export function listDppEtlTreeList(query) {
  return request({
    url: '/dpp/etlTaskInstance/treeList',
    method: 'get',
    params: query
  })
}
// Get a list of subtasks
export function subNodeList(query) {
  return request({
    url: '/dpp/etlTaskInstance/subNodeList',
    method: 'get',
    params: query
  })
}

// 获取作业实例的平铺汇总日志
export function getJobLogByTaskInstanceId(query) {
  return request({
    url: '/dpp/etlTaskInstance/getJobLogByTaskInstanceId',
    method: 'get',
    params: query
  })
}

// 查询作业实例的流程图和任务节点
export function getJobInstanceDetail(taskInstanceId, silent = false) {
  return request({
    url: '/dpp/etlTaskInstance/jobDetail/' + taskInstanceId,
    headers: { hideErrorMessage: silent },
    method: 'get'
  })
}
