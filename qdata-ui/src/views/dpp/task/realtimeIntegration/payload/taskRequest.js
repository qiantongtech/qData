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
 * @file taskRequest.js
 * @description 实时集成单节点请求；仅在请求边界序列化。
 */
import { REALTIME_TASK_TYPE } from '@/api/dpp/task/realtimeIntegration.js'
import { getConnectorMetadata } from './adapterRegistry.js'
import { buildTaskParams } from './taskParams.js'

// docs/request/draftJson.json 中的分类编码，不是连接器名称。
const CONNECTOR_CATEGORIES = { database: '1', warehouse: '2', message: '4' }

/**
 * 构建控制台预览，请求与待确认项分离。
 * @param {Object} task 任务
 * @param {Object} sourceConfig 输入
 * @param {Object} sinkConfig 输出
 * @param {Object} context 项目、节点标识
 * @returns {Object} 请求及诊断
 * @throws {Error} 参数无法转换
 */
export function buildTaskRequest(task, sourceConfig, sinkConfig, context, businessConfig, localSave = false) {
  const { taskParams, pending } = localSave
    ? {
        taskParams: { source: { datasourceId: sourceConfig.datasourceId }, sink: { datasourceId: sinkConfig.datasourceId } },
        pending: [],
      }
    : buildTaskParams(task, sourceConfig, sinkConfig)
  // 新增接口会生成节点编码，并按实际编码重建节点关系和画布坐标。
  const code = String(context.nodeCode ?? task.nodeCode ?? '0')
  const version = context.nodeVersion ?? task.nodeVersion ?? (localSave ? 1 : 0)
  const node = {
    id: context.nodeId ?? task.nodeId ?? null,
    version, taskType: 'SEATUNNEL', componentType: 'REAL_TIME_DB_SYNC', name: task.name, code,
    taskParams: { ...taskParams, businessConfig },
  }
  const source = getConnectorMetadata(task.source.connectorId, 'source')
  const sink = getConnectorMetadata(task.sink.connectorId, 'sink')
  const draft = {
    taskType: 'SEATUNNEL',
    origin: source?.cdc ? '7' : CONNECTOR_CATEGORIES[source?.category],
    originDb: sourceConfig.datasourceName || '', originDesc: '',
    originType: sourceConfig.datasourceType || source?.datasourceTypes[0],
    target: CONNECTOR_CATEGORIES[sink?.category],
    targetDb: sinkConfig.datasourceName || '', targetDesc: '',
    targetType: sinkConfig.datasourceType || sink?.datasourceTypes[0],
  }
  const runMode = task.executionMode === 'CRON' ? '1' : '2'
  if (!localSave && runMode === '1' && task.schedule?.mode === 'EXISTING') throw new Error('实时任务暂不支持绑定已有调度，请填写 Cron 表达式')
  if (!localSave && runMode === '1' && !task.schedule?.cronExpression?.trim()) throw new Error('请填写 Cron 表达式')
  const request = {
    ...(task.id != null ? { id: task.id } : {}),
    ...(task.code != null ? { code: task.code } : {}),
    catCode: task.catCode, executionType: task.executionType || 'SERIAL_DISCARD',
    type: REALTIME_TASK_TYPE, name: task.name, projectId: context.projectId ?? null, projectCode: context.projectCode ?? null,
    personCharge: task.personCharge, contactNumber: task.contactNumber, releaseState: task.releaseState,
    description: task.description, remark: task.remark ?? null, runMode,
    crontab: runMode === '1' ? task.schedule?.cronExpression || '' : '',
    locations: [{ taskCode: code, x: 0, y: 0 }],
    taskRelationJson: JSON.stringify([{ name: '', preTaskCode: 0, preTaskVersion: 0, postTaskCode: code, postTaskVersion: version, conditionType: 'NONE', conditionParams: {} }]),
    draftJson: JSON.stringify(localSave && task.id == null ? { ...draft, businessConfig } : draft),
    taskDefinitionList: JSON.stringify([node]),
  }
  return { request, pending }
}

/**
 * 输出固定快照，避免控制台对象随表单变化。
 * @param {Object} preview 请求及诊断
 */
export function printSubmissionPreview(preview) {
  const request = JSON.parse(JSON.stringify(preview.request))
  console.group('[实时集成] 提交参数预览')
  console.log('请求 JSON（可复制）', JSON.stringify(request, null, 2))
  console.log('展开后的任务节点', JSON.parse(request.taskDefinitionList))
  console.log('节点关系', JSON.parse(request.taskRelationJson))
  console.log('展示信息', JSON.parse(request.draftJson))
  if (preview.pending.length) console.warn('待确认/未转换配置（不在请求体中）', JSON.parse(JSON.stringify(preview.pending)))
  console.groupEnd()
}
