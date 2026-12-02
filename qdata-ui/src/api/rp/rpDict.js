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

// Query service resource portal area dictionary list
export function listRpDict(query) {
  return request({
    url: '/rp/rpDict/list',
    method: 'get',
    params: query
  })
}

// Query service resource portal area dictionary details
export function getRpDict(ID) {
  return request({
    url: '/rp/rpDict/' + ID,
    method: 'get'
  })
}

// Added service resource portal area dictionary
export function addRpDict(data) {
  return request({
    url: '/rp/rpDict',
    method: 'post',
    data: data
  })
}

// Modify the service resource portal area dictionary
export function updateRpDict(data) {
  return request({
    url: '/rp/rpDict',
    method: 'put',
    data: data
  })
}

// Delete Service Resource Portal Zone Dictionary
export function delRpDict(ID) {
  return request({
    url: '/rp/rpDict/' + ID,
    method: 'delete'
  })
}

// Query service resource portal area dictionary list
export function dictTreeSelect(query) {
  return request({
    url: '/rp/rpDict/deptTree',
    method: 'get',
    params: query
  })
}
