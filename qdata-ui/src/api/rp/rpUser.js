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
import {parseStrEmpty} from "@/utils/anivia.js";

// Query service resource portal user list
export function listRpUser(query) {
  return request({
    url: '/rp/rpUser/list',
    method: 'get',
    params: query
  })
}

// Query service resource portal user details
export function getRpUser(userId) {
  return request({
    url: '/rp/rpUser/' + parseStrEmpty(userId),
    method: 'get'
  })
}

// Add new service resource portal user
export function addRpUser(data) {
  return request({
    url: '/rp/rpUser',
    method: 'post',
    data: data
  })
}

// Modify Service Resource Portal User
export function updateRpUser(data) {
  return request({
    url: '/rp/rpUser',
    method: 'put',
    data: data
  })
}

// Delete Service Resource Portal User
export function delRpUser(userId) {
  return request({
    url: '/rp/rpUser/' + userId,
    method: 'delete'
  })
}

// Query department drop-down tree structure
export function deptTreeSelect() {
  return request({
    url: '/rp/rpUser/deptTree',
    method: 'get'
  });
}
