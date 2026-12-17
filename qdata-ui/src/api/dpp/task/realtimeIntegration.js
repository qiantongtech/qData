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

/**
 * @file realtimeIntegration.js
 * @description 实时集成向导使用 /dpp/etlTask 同步任务接口。
 *              旧版向导仍使用原来的兼容接口。
 */
import request from '@/utils/request'
import { delDppEtlTask, etlTask, updateReleaseJobTask } from './index.js'
import { listDBSyncTask } from './offlineIntegration.js'

// 数据集成同步任务保存及分页合同中的实时类型。
export const REALTIME_TASK_TYPE = '2'

export const createRealtimeIntegrationTask = (data) =>
  request({ url: '/dpp/etlTask/createDBSyncTask', method: 'post', data })

export const createRealtimeIntegrationDraft = (data) =>
  request({ url: '/dpp/etlTask/createEtlTaskFront', method: 'post', data })

export const updateRealtimeIntegrationTask = (data, localSave = false) =>
  request({
    url: '/dpp/etlTask/updateDBSyncTask', method: 'post', data,
    ...(localSave ? { params: { localSave: true } } : {}),
  })

export const getRealtimeIntegrationTask = (id) =>
  request({ url: '/dpp/etlTask/dbSyncTask/' + id, method: 'get' })

/**
 * 查询实时同步任务分页列表: 复用数据集成同步任务分页接口,
 * 该接口按节点 $.source/$.sink 的 datasourceId 解析源/目标数据源, 与实时任务的参数结构一致。
 */
export const listRealtimeSyncTask = (query) => {
  const { isAsc, ...rest } = query || {}
  return listDBSyncTask({
    ...rest,
    type: REALTIME_TASK_TYPE,
    isAsc: { descending: 'desc', ascending: 'asc' }[isAsc] || isAsc || 'desc',
  })
}

// 删除实时同步任务: 与整库同步、离线集成共用任务删除接口
export const delRealtimeSyncTask = (ids) => delDppEtlTask(ids)

// 任务上线/下线: 复用数据集成任务的上下线接口, releaseState 取列表行的 status
export const changeRealtimeSyncTaskStatus = ({ id, status, projectId, projectCode }) =>
  updateReleaseJobTask({ id, releaseState: status, projectId, projectCode })

/**
 * 查询真实详情: /dpp/etlTask/updateQuery/{id} 只给任务基本信息和节点,
 * 页面模型（输入/输出/字段映射）要等后端把草稿写进 draftJson 后才能回填。
 * @param {String|Number} id 任务 ID
 * @returns {Object} 与列表同口径的任务详情
 */
async function loadRealtimeSyncTaskDetail(id) {
  const res = await etlTask(id)
  const data = res?.data
  if (!data) return res
  const node = data.taskDefinitionList?.[0] || {}
  return {
    ...res,
    data: {
      ...data,
      nodeId: node.id,
      nodeCode: node.code,
      nodeVersion: node.version,
      releaseState: data.status,
      executionMode: data.runMode === '1' ? 'CRON' : 'MANUAL',
      schedule: { mode: 'CUSTOM', cronExpression: data.cronExpression || '' },
    },
  }
}

// 查询实时同步任务详情: 读取方式与运行时长同列表口径, 详情页头部与输入配置都要用
export const getRealtimeSyncTask = loadRealtimeSyncTaskDetail

// 新增实时同步任务
export const addRealtimeSyncTask = (data) =>
  request({ url: '/dpp/realtimeSyncTask', method: 'post', data: data })

// 保存实时同步任务配置: localSave=true 暂存草稿, 不触发调度/发布
export const updateRealtimeSyncTask = (data, localSave = false) =>
  request({
    url: '/dpp/realtimeSyncTask',
    method: 'put',
    ...(localSave ? { params: { localSave: true } } : {}),
    data: data,
  })

// 暂停任务: 保存当前同步进度后停止同步, 后端为 POST, id 走路径参数
export const pauseRealtimeSyncTask = (id) =>
  request({ url: `/dpp/etlTaskInstance/pauseDBSyncTask/${id}`, method: 'post' })

// 恢复任务: 从上次保存的同步进度继续, 后端为 POST, id 走路径参数
export const resumeRealtimeSyncTask = (id) =>
  request({ url: `/dpp/etlTaskInstance/resumeDBSyncTask/${id}`, method: 'post' })
