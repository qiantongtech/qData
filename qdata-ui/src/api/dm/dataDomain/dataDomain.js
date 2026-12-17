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

// 查询数据域管理列表
export function listDataDomain(query) {
  return request({
    url: '/dm/dataDomain/list',
    method: 'get',
    params: query
  })
}
// 查询业务分类
export function listDataDomainlist(query) {
  return request({
    url: '/dm/dataDomain/listByCategoryId',
    method: 'get',
    params: query
  })
}

// 查询数据域管理详细
export function getDataDomain(id) {
  return request({
    url: '/dm/dataDomain/' + id,
    method: 'get'
  })
}


// 新增数据域管理
export function addDataDomain(data) {
  return request({
    url: '/dm/dataDomain',
    method: 'post',
    data: data
  })
}

// 修改数据域管理
export function updateDataDomain(data) {
  return request({
    url: '/dm/dataDomain',
    method: 'put',
    data: data
  })
}

// 删除数据域管理
export function delDataDomain(id) {
  return request({
    url: '/dm/dataDomain/' + id,
    method: 'delete'
  })
}

// 批量删除数据域管理 业务分层绑定的
export function getDeletebyDomainId(query) {
  return request({
    url: '/dm/BusinessDomainRel/deletebyDomainId/' + query.domainId + '/' + query.businessCategoryId,
    method: 'delete'
  })
}