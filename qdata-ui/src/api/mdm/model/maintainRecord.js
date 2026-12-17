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

// 查询实体模型-维护记录列表
export function listRecord(query) {
  return request({
    url: '/mdm/modelMaintainRecord/list',
    method: 'get',
    params: query
  })
}

// 查询实体模型-维护记录详细
export function getRecord(id) {
  return request({
    url: '/mdm/modelMaintainRecord/' + id,
    method: 'get'
  })
}

// 新增实体模型-维护记录
export function addRecord(data) {
  return request({
    url: '/mdm/modelMaintainRecord',
    method: 'post',
    data: data
  })
}

// 修改实体模型-维护记录
export function updateRecord(data) {
  return request({
    url: '/mdm/modelMaintainRecord',
    method: 'put',
    data: data
  })
}

// 删除实体模型-维护记录
export function delRecord(id) {
  return request({
    url: '/mdm/modelMaintainRecord/' + id,
    method: 'delete'
  })
}

// 导出实体模型-维护记录
export function exportRecord(query) {
  return request({
    url: '/mdm/modelMaintainRecord/export',
    method: 'post',
    params: query
  })
}

// 导入实体模型-维护记录
export function importRecord(file, updateSupport) {
  return request({
    url: '/mdm/modelMaintainRecord/importData',
    method: 'post',
    data: {
      file: file,
      updateSupport: updateSupport
    },
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
