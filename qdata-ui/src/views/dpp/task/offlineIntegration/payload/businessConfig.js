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
 * @file businessConfig.js
 * @description 业务配置快照的写入与读取。
 *
 * 详细版.md 14.2 / 二十章第 6 条：新增、暂存时前端提交的业务 JSON 由后端原样存、原样返，
 * 编辑与详情只读这份快照做归一化灌回，不反向解析 SeaTunnel 执行配置。
 * 快照落点：taskDefinitionList[].taskParams.businessConfig。
 * 边界：不改动执行配置的任何既有键（executionMode / env / source / transforms / sink / localParams），
 *       只追加这一个键；后端生成引擎作业前剥离它，交给 SeaTunnel 的配置与改造前逐字一致。
 */
// 业务结构里一进一出对称的任务级字段; node* 三个是编辑保存时回传的节点标识
export const BASIC_FIELDS = [
  'id', 'code', 'projectId', 'projectCode', 'executionType', 'remark',
  'nodeId',
  'nodeCode',
  'nodeVersion',
  'catCode',
  'name',
  'description',
  'personCharge',
  'contactNumber',
  'releaseState',
  'executionMode',
]

// 写入用 businessConfig; 其余为后端可能采用的别名，读取时依次探测
const SNAPSHOT_KEYS = ['businessConfig', 'taskConfigJson', 'businessJson']

/**
 * JSON 字符串或对象统一转对象，解析失败返回 null
 * @param {*} value 原始值
 * @returns {Object|Array|null} 解析结果
 */
function toObject(value) {
  if (!value) return null
  if (typeof value === 'object') return value
  try {
    const parsed = JSON.parse(value)
    return parsed && typeof parsed === 'object' ? parsed : null
  } catch {
    return null
  }
}

/**
 * 深拷贝一条字段处理规则: 规则参数是按类型自由组合的对象, 不能与接口数据共用引用
 * @param {Object} rule 规则
 * @returns {Object} 独立的规则对象
 */
export function cloneFieldRule(rule) {
  return JSON.parse(JSON.stringify(rule))
}

/**
 * 生成业务配置快照: 与 parseTaskDetail 一进一出对称, 内容就是向导当前配置。
 * 与提交请求同一口径, 不把连接凭证写进后端。
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目上下文
 * @returns {Object} 业务配置快照
 */
export function buildBusinessSnapshot(task, sourceConfig, sinkConfig, context = {}) {
  const source = { ...(sourceConfig || {}) }
  const sink = { ...(sinkConfig || {}) }
  delete source.datasourceConfig
  delete sink.datasourceConfig

  return {
    ...BASIC_FIELDS.reduce((acc, field) => {
      acc[field] = task[field]
      return acc
    }, {}),
    schedule: { ...task.schedule },
    globalParams: (task.globalParams || []).map((item) => ({ ...item })),
    runConfig: { ...task.runConfig },
    source: {
      connectorId: task.source.connectorId,
      config: source,
      fields: (task.source.fields || []).map((item) => ({ ...item })),
    },
    sink: {
      connectorId: task.sink.connectorId,
      config: sink,
      fields: (task.sink.fields || []).map((item) => ({ ...item })),
    },
    mappings: (task.mappings || []).map((item) => ({ ...item })),
    fieldRules: (task.fieldRules || []).map(cloneFieldRule),
    projectId: context.projectId ?? task.projectId,
    projectCode: context.projectCode ?? task.projectCode,
  }
}

/**
 * 从平台详情里取出业务配置快照。
 * 只识别后端原样存回来的业务结构, 取不到返回 null 由调用方提示留空; 绝不解析执行配置。
 * @param {Object} data 详情接口 data
 * @returns {Object|null} 业务结构, 附带节点标识; 无快照返回 null
 */
export function readBusinessDetail(data = {}) {
  const definitions = toObject(data.taskDefinitionList)
  const nodes = Array.isArray(definitions) ? definitions : []
  const node = nodes.find((item) => item?.componentType === 'OFFLINE_DB_SYNC')
    || nodes.find((item) => item?.taskType === 'SEATUNNEL')
    || nodes[0]
  // 后端 DppEtlNodeRespVO 的 taskParams 字段只在构造时取了一次 parameters（彼时为 null），
  // 节点参数（含 businessConfig），这里对两者都做探测。
  const taskParams = toObject(node?.taskParams) || toObject(node?.parameters)

  let snapshot = null
  // 后端若把业务 JSON 直接放在 taskParams 上, 同样按快照处理
  if (taskParams?.source?.connectorId) {
    snapshot = taskParams
  } else {
    for (const key of SNAPSHOT_KEYS) {
      const candidate = toObject(taskParams?.[key])
      if (candidate?.source?.connectorId) {
        snapshot = candidate
        break
      }
    }
  }
  // 本地草稿与新增弹窗传来的初始配置: 顶层就是业务结构
  if (!snapshot && data.source?.connectorId) snapshot = data
  if (!snapshot) return null

  return {
    ...snapshot,
    id: data.id ?? snapshot.id,
    nodeId: node?.id ?? snapshot.nodeId,
    nodeCode: node?.code ?? snapshot.nodeCode,
    nodeVersion: node?.version ?? snapshot.nodeVersion,
  }
}
