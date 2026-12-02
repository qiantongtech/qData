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

// Query the data integration task category management list
const buildHeaders = (options = {}) => ({
  hideErrorMessage: options.hideErrorMessage === true
})

export function listAttTaskCat(query, options = {}) {
  return request({
    url: '/att/taskCat/list',
    method: 'get',
    params: query,
    headers: buildHeaders(options)
  })
}

// Query data integration task category management details
export function getAttTaskCat(id, options = {}) {
  return request({
    url: '/att/taskCat/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Check whether data integration tasks exist under the category
export function hasIntegrationTask(id, options = {}) {
  return request({
    url: '/att/taskCat/hasIntegrationTask/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Check whether the category name is already used under the same parent
export function isTaskCatNameUsed(query, options = {}) {
  return request({
    url: '/att/taskCat/nameUsed',
    method: 'get',
    params: query,
    headers: buildHeaders(options)
  })
}

// Query the number of data integration tasks associated with the category
export function getTaskCatIntegrationTaskCount(id, options = {}) {
  return request({
    url: '/att/taskCat/integrationTaskCount/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Added data integration task category management
export function addAttTaskCat(data, options = {}) {
  return request({
    url: '/att/taskCat',
    method: 'post',
    data: data,
    headers: buildHeaders(options)
  })
}

// Modify data integration task category management
export function updateAttTaskCat(data, options = {}) {
  return request({
    url: '/att/taskCat',
    method: 'put',
    data: data,
    headers: buildHeaders(options)
  })
}

// Delete data integration task category management
export function delAttTaskCat(id, options = {}) {
  return request({
    url: '/att/taskCat/' + id,
    method: 'delete',
    headers: buildHeaders(options)
  })
}
