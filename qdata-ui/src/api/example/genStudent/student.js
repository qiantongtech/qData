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

// Query student list
export function listStudent(query) {
  return request({
    url: '/example/student/list',
    method: 'get',
    params: query
  })
}

// Check student details
export function getStudent(id) {
  return request({
    url: '/example/student/' + id,
    method: 'get'
  })
}

// Add new student
export function addStudent(data) {
  return request({
    url: '/example/student',
    method: 'post',
    data: data
  })
}

// Modify students
export function updateStudent(data) {
  return request({
    url: '/example/student',
    method: 'put',
    data: data
  })
}

// Delete students
export function delStudent(id) {
  return request({
    url: '/example/student/' + id,
    method: 'delete'
  })
}
