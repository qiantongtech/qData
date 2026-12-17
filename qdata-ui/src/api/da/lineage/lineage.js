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

export function getSourceSystemTree(keyword) {
  return request({
    url: '/mc/task/lineage/sourceSystemTree',
    method: 'get',
    params: { keyword }
  })
}

export function getSourceSystemTreeTables(dbId, pageNum, pageSize, keyword) {
  return request({
    url: '/mc/task/lineage/sourceSystemTree/tables',
    method: 'get',
    params: { dbId, pageNum, pageSize, keyword }
  })
}

// 数据血缘左侧目录树统一接口
export function getLineageTree(params) {
  return request({
    url: '/da/lineage/tree',
    method: 'get',
    params: {
      ...(params || {}),
      _t: Math.random()
    }
  })
}

// 获取血缘图数据
export function getLineageGraph(data) {
  return request({
    url: '/da/lineage/graph',
    method: 'POST',
    data: {
      ...data,
      _t: Math.random()
    }
  })
}

// 获取节点详情
export function getNodeDetail(data) {
  return request({
    url: '/da/lineage/nodeDetail',
    method: 'POST',
    data
  })
}

// 获取表字段详情
export function getTableColumns(data) {
  return request({
    url: '/da/lineage/tableColumns',
    method: 'POST',
    data
  })
}

// 保存血缘维护结果
export function saveLineageMaintenance(data) {
  return request({
    url: '/da/lineage/maintenance/save',
    method: 'POST',
    data
  })
}
