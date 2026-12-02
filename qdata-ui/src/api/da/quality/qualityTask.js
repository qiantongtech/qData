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

// Query data quality task list
export function listDppQualityTask(query) {
  return request({
    url: '/dpp/qualityTask/list',
    method: 'get',
    params: query
  })
}

// Query data quality task details
export function getDppQualityTask(id) {
  return request({
    url: '/dpp/qualityTask/' + id,
    method: 'get'
  })
}

// Add new data quality tasks
export function addDppQualityTask(data) {
  return request({
    url: '/dpp/qualityTask',
    method: 'post',
    data: data
  })
}

// Modify data quality tasks
export function updateDppQualityTask(data) {
  return request({
    url: '/dpp/qualityTask',
    method: 'put',
    data: data
  })
}

// Delete data quality tasks
export function delDppQualityTask(id) {
  return request({
    url: '/dpp/qualityTask/' + id,
    method: 'delete'
  })
}


//Check interface
export function verifyInterfaceValue(query) {
  return request({
    url: '/dpp/qualityTaskEvaluate/verifyInterfaceValue',
    method: 'get',
    params: query
  })
}
//Error spot check function
export function validationErrorDataSql(data) {
  return request({
    url: '/dpp/qualityTaskEvaluate/validationErrorDataSql',
    method: 'post',
    data: data
  })
}
// Successful spot check function
export function validationValidDataSql(data) {
  return request({
    url: '/dpp/qualityTaskEvaluate/validationValidDataSql',
    method: 'post',
    data: data
  })
}
//Execute once
export function startDppQualityTask(id) {
  return request({
    url: `/dpp/qualityTask//startDppQualityTask/${id}`,
    method: 'put',
  })
}
// task switch
export function updateDppQualityTaskStatus(query) {
  return request({
    url: '/dpp/qualityTask/updateDppQualityTaskStatus',
    method: 'post',
    data: query
  })
}

// Scheduling cycle

export function updateDaDiscoveryTaskCronExpression(query) {
  return request({
    url: '/dpp/qualityTask/updateDaDiscoveryTaskCronExpression',
    method: 'post',
    data: query
  })
}// Data Quality Query asset quality details

export function getQualityTaskAsset(query) {
  return request({
    url: '/dpp/qualityTask/getQualityTaskAsset',
    method: 'get',
    params: query
  });
}
// Data quality Log data quality dimension statistics

export function statisticsEvaluateAssetOne(query) {
  return request({
    url: 'dpp/evaluateLog/statisticsEvaluateAssetOne',
    method: 'get',
    params: query
  });
}
// View log

export function qualityLogLogDetailCat(query) {
  return request({
    url: '/dpp/qualityLog/logDetailCat',
    method: 'get',
    params: query
  });
}
