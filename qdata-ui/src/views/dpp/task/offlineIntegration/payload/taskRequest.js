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
 * @description 离线集成单节点请求；仅在请求边界序列化。
 */
import { OFFLINE_TASK_TYPE } from '@/api/dpp/task/offlineIntegration.js'
import { CONNECTOR_CATEGORIES, getConnectorTypeName } from './adapterRegistry.js'
import { buildBusinessSnapshot } from './businessConfig.js'
import { buildTaskParams } from './taskParams.js'

/** 创建草稿与完整保存共用的展示摘要；不包含页面模型或连接凭证。 */
export function buildTaskDraft(task, sourceConfig = task.source?.config || {}, sinkConfig = task.sink?.config || {}) {
  return {
    taskType: 'SEATUNNEL',
    origin: CONNECTOR_CATEGORIES[task.source.connectorId],
    originDb: sourceConfig.datasourceName || '', originDesc: '',
    originType: getConnectorTypeName(task.source.connectorId, sourceConfig.datasourceType),
    target: CONNECTOR_CATEGORIES[task.sink.connectorId],
    targetDb: sinkConfig.datasourceName || '', targetDesc: '',
    targetType: getConnectorTypeName(task.sink.connectorId, sinkConfig.datasourceType),
  }
}

/**
 * 构建控制台预览，请求与待确认项分离。
 * @param {Object} task 任务
 * @param {Object} sourceConfig 输入
 * @param {Object} sinkConfig 输出
 * @param {Object} context 项目、节点标识
 * @returns {Object} 请求及诊断
 * @throws {Error} 参数无法转换
 */
export function buildSubmissionPreview(task, sourceConfig, sinkConfig, context = {}, localSave = false) {
  // 草稿允许端点、映射和运行参数尚未完成，不执行引擎参数转换。
  const { taskParams, runConfig, pending } = localSave
    ? { taskParams: { source: { datasourceId: sourceConfig.datasourceId }, sink: { datasourceId: sinkConfig.datasourceId } }, runConfig: {}, pending: [] }
    : buildTaskParams(task, sourceConfig, sinkConfig)
  // 执行配置保持原样, 只追加一个业务配置快照供回显（详细版.md 14.2 / 14.2.1）。
  // 后端原样存、详情原样返; 生成 SeaTunnel 作业前需剥离 businessConfig, 引擎看到的配置逐字不变。
  taskParams.businessConfig = buildBusinessSnapshot(task, sourceConfig, sinkConfig, context)
  // 本地预览标识不能当作后台生成的任务编码；同次编辑由 useEditor 保持稳定。
  const code = String(context.nodeCode ?? task.nodeCode ?? 'preview-node')
  const version = context.nodeVersion ?? task.nodeVersion ?? 1
  const node = {
    id: context.nodeId ?? task.nodeId ?? null,
    version, taskType: 'SEATUNNEL', componentType: 'OFFLINE_DB_SYNC', name: task.name, code, taskParams,
    failRetryTimes: runConfig.failRetryTimes, failRetryInterval: runConfig.failRetryInterval,
    cpuQuota: runConfig.cpuQuota, memoryMax: runConfig.maxMemory, delayTime: runConfig.delayExecTime,
  }
  const draft = buildTaskDraft(task, sourceConfig, sinkConfig)
  const runMode = task.executionMode === 'CRON' ? '1' : '2'
  const request = {
    ...(task.id != null ? { id: task.id } : {}),
    ...(task.code != null ? { code: task.code } : {}),
    catCode: task.catCode, executionType: task.executionType || 'SERIAL_DISCARD',
    type: OFFLINE_TASK_TYPE, name: task.name, projectId: context.projectId ?? null, projectCode: context.projectCode ?? null,
    personCharge: task.personCharge, contactNumber: task.contactNumber, releaseState: task.releaseState,
    description: task.description, remark: task.remark ?? null, runMode,
    crontab: runMode === '1' ? task.schedule?.cronExpression || '' : '',
    locations: [{ taskCode: code, x: 0, y: 0 }],
    taskRelationJson: JSON.stringify([{ name: '', preTaskCode: 0, preTaskVersion: 0, postTaskCode: code, postTaskVersion: version, conditionType: 'NONE', conditionParams: {} }]),
    draftJson: JSON.stringify(draft), taskDefinitionList: JSON.stringify([node]),
  }
  if (runMode === '1' && task.schedule?.mode === 'EXISTING') pending.push({ path: 'schedule.bindTaskId', value: task.schedule.bindTaskId, reason: '当前仅输出 Cron，已有调度绑定协议待定义' })
  return {
    request, pending, previewOnly: true,
    notes: [
      '当前仅打印参数，不调用任务新增或修改 API，也不持久化草稿。',
      '离线任务使用 BATCH；重试字段按字段名语义封装，request 示例说明待同步。',
      'datasourceConfig 留空，按本地参数说明由 datasourceId 解析连接，不复制连接密码。',
      '节点编码为本地预览标识；接入 API 时须使用后台编码并保留编辑节点版本。',
      'localParams 未设置 dataType 时以 VARCHAR/IN 表达当前值；不会执行增量位点更新。',
      'taskParams.businessConfig 是前端业务配置快照，后端原样存取、不参与引擎执行，仅供详情回显。',
    ],
  }
}

/**
 * 输出固定快照，避免控制台对象随表单变化。
 * @param {Object} preview 请求及诊断
 */
export function printSubmissionPreview(preview) {
  const request = JSON.parse(JSON.stringify(preview.request))
  console.group('[离线集成] 提交参数预览（未发送请求）')
  console.log('请求 JSON（可复制）', JSON.stringify(request, null, 2))
  console.log('展开后的任务节点', JSON.parse(request.taskDefinitionList))
  console.log('节点关系', JSON.parse(request.taskRelationJson))
  console.log('展示信息', JSON.parse(request.draftJson))
  if (preview.pending.length) console.warn('待确认/未转换配置（不在请求体中）', JSON.parse(JSON.stringify(preview.pending)))
  console.info('封装说明', [...preview.notes])
  console.groupEnd()
}
