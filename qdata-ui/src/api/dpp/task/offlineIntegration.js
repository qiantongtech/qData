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

export const OFFLINE_TASK_TYPE = '1'

// 查询数据集成同步任务分页列表
export function listDBSyncTask(query) {
  return request({
    url: '/dpp/etlTask/listDBSyncTask',
    method: 'get',
    params: query,
  })
}

// 整库同步任务类型: 后端 DPP_ETL_TASK.TYPE
export const SYNCHRONIZE_TASK_TYPE = '5'

// 查询整库同步任务分页列表: 与离线/实时同步列表同一接口, 按 type=5 过滤,
// 排序回传值需转成列表 SQL 的 asc/desc
export const listSynchronizeTask = (query) => {
  const { isAsc, ...rest } = query || {}
  return listDBSyncTask({
    ...rest,
    type: SYNCHRONIZE_TASK_TYPE,
    isAsc: { descending: 'desc', ascending: 'asc' }[isAsc] || isAsc || 'desc',
  })
}

// 查询离线集成任务分页列表: 真实接口, 排序回传值需转成列表 SQL 的 asc/desc
export const listOfflineSyncTask = (query) => {
  const { isAsc, ...rest } = query || {}
  return listDBSyncTask({
    ...rest,
    isAsc: { descending: 'desc', ascending: 'asc' }[isAsc] || isAsc || 'desc',
  })
}

// 查询平台任务详情: 调用方按 code/data 判断
export function getDBSyncTaskDetail(id) {
  return request({ url: '/dpp/etlTask/dbSyncTask/' + id, method: 'get' })
}

// 创建离线同步任务基础草稿
export const createOfflineIntegrationDraft = (data) =>
  request({ url: '/dpp/etlTask/createEtlTaskFront', method: 'post', data: data })

// 新增保存离线同步任务配置
export const createOfflineIntegrationTask = (data) =>
  request({ url: '/dpp/etlTask/createDBSyncTask', method: 'post', data: data })

// 暂存仅落本地任务；正式修改同时更新调度平台。
export const updateOfflineIntegrationTask = (data, localSave = false) =>
  request({ url: '/dpp/etlTask/updateDBSyncTask', method: 'post', ...(localSave ? { params: { localSave: true } } : {}), data })

// 获取离线同步任务节点编码
export const getOfflineIntegrationNodeCode = (params) =>
  request({ url: '/dpp/etlTask/getNodeUniqueKey', method: 'get', params: params })
