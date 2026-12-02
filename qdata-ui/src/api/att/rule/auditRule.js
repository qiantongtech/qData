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

// Query the list of audit rules
export function listAttAuditRule(query) {
  return request({
    url: '/att/auditRule/list',
    method: 'get',
    params: query
  })
}

// Query detailed audit rules
export function getAttAuditRule(id) {
  return request({
    url: '/att/auditRule/' + id,
    method: 'get'
  })
}

// Add new audit rules
export function addAttAuditRule(data) {
  return request({
    url: '/att/auditRule',
    method: 'post',
    data: data
  })
}

// Modify audit rules
export function updateAttAuditRule(data) {
  return request({
    url: '/att/auditRule',
    method: 'put',
    data: data
  })
}

// Delete audit rules
export function delAttAuditRule(id) {
  return request({
    url: '/att/auditRule/' + id,
    method: 'delete'
  })
}

// tree
export function treeAttAuditRule(params) {
  return request({
    url: '/att/attAuditRule/tree',
    method: 'get',
    params
  })
}
