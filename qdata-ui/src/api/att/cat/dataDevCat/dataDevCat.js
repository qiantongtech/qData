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

// Query the data development category management list
const buildHeaders = (options = {}) => ({
  hideErrorMessage: options.hideErrorMessage === true
})

export function listAttDataDevCat(query, options = {}) {
  return request({
    url: '/att/dataDevCat/list',
    method: 'get',
    params: query,
    headers: buildHeaders(options)
  })
}

// Query data development category management details
export function getAttDataDevCat(id, options = {}) {
  return request({
    url: '/att/dataDevCat/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Check whether data development tasks exist under the category
export function hasDataDevelopmentTask(id, options = {}) {
  return request({
    url: '/att/dataDevCat/hasDataDevelopmentTask/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Check whether the category name is already used under the same parent
export function isDataDevCatNameUsed(query, options = {}) {
  return request({
    url: '/att/dataDevCat/nameUsed',
    method: 'get',
    params: query,
    headers: buildHeaders(options)
  })
}

// Query the number of data development tasks associated with the category
export function getDataDevelopmentTaskCount(id, options = {}) {
  return request({
    url: '/att/dataDevCat/dataDevelopmentTaskCount/' + id,
    method: 'get',
    headers: buildHeaders(options)
  })
}

// Added new data development category management
export function addAttDataDevCat(data, options = {}) {
  return request({
    url: '/att/dataDevCat',
    method: 'post',
    data: data,
    headers: buildHeaders(options)
  })
}

// Modify data development category management
export function updateAttDataDevCat(data, options = {}) {
  return request({
    url: '/att/dataDevCat',
    method: 'put',
    data: data,
    headers: buildHeaders(options)
  })
}

// Delete data development category management
export function delAttDataDevCat(id, options = {}) {
  return request({
    url: '/att/dataDevCat/' + id,
    method: 'delete',
    headers: buildHeaders(options)
  })
}
