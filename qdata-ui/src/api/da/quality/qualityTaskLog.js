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

// Query the data quality log list
export function listDppQualityLog(query) {
  return request({
    url: '/dpp/qualityLog/list',
    method: 'get',
    params: query
  })
}

// Query data quality log details
export function getDppQualityLog(id) {
  return request({
    url: '/dpp/qualityLog/' + id,
    method: 'get'
  })
}

// Added data quality log
export function addDppQualityLog(data) {
  return request({
    url: '/dpp/qualityTask',
    method: 'post',
    data: data
  })
}

// Modify data quality log
export function updateDppQualityLog(data) {
  return request({
    url: '/dpp/qualityLog',
    method: 'put',
    data: data
  })
}

// Delete data quality logs
export function delDppQualityLog(id) {
  return request({
    url: '/dpp/qualityLog/' + id,
    method: 'delete'
  })
}
//Send message
export function doSendMessage(id) {
  return request({
    url: '/dpp/qualityLog/sendMessage',
    method: 'POST',
    params: {id}
  })
}
// Log data quality dimension statistics
export function statisticsEvaluateOne(id) {
  return request({
    url: '/dpp/evaluateLog/statisticsEvaluateOne/' + id,
    method: 'get',
  })
}
// Log details Change trend of governance data volume
export function statisticsEvaluateTow(query) {
  console.log("🚀 ~ statisticsEvaluateTow ~ query:", query)
  return request({
    url: '/dpp/evaluateLog/statisticsEvaluateTow',
    method: 'get',
    params: query
  })
}
//Log rule list
export function statisticsEvaluateTable(id) {
  return request({
    url: '/dpp/evaluateLog/statisticsEvaluateTable/' + id,
    method: 'get',
  })
}
//  Wrong data
export function pageErrorData(query) {
  return request({
    url: '/dpp/evaluateLog/pageErrorData',
    method: 'get',
    params: query
  })
}
// Modify interface data and status, all are this interface
export function updateErrorData(data) {
  return request({
    url: 'dpp/evaluateLog/updateErrorData',
    method: 'post',
    data: data
  })
}

