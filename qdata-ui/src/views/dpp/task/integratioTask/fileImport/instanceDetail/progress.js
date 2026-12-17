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

const SUCCESS_STATUSES = new Set(['7', '13', 'success', 'SUCCESS'])
const FAILURE_STATUSES = new Set(['5', '6', '9', 'failed', 'failure', 'error', 'FAILURE'])
const RUNNING_INSTANCE_STATUSES = new Set(['0', '1', '2', '4', '12', '14', '15', '17'])

function executionResult(status) {
  const value = String(status ?? '')
  if (SUCCESS_STATUSES.has(value)) return 'success'
  if (FAILURE_STATUSES.has(value)) return 'failure'
  return value ? 'running' : 'empty'
}

export function resolveFileExecutionState({
  waitingCallback = false,
  schedulerStatus,
  readerStatus,
  writerStatus
} = {}) {
  if (waitingCallback) {
    return {
      progress: 5,
      status: '等待调度回执',
      description: '任务已提交，等待调度器返回实例回执'
    }
  }

  const schedulerResult = executionResult(schedulerStatus)
  const readerResult = executionResult(readerStatus)
  const writerResult = executionResult(writerStatus)

  if (writerResult === 'success') {
    return { progress: 100, status: '成功', description: '文件写入完成' }
  }
  if (writerResult === 'failure') {
    return { progress: 100, status: '失败', description: '写入目标表失败' }
  }
  if (writerResult === 'running') {
    return { progress: 75, status: '写入中', description: '正在写入目标表' }
  }
  if (readerResult === 'failure') {
    return { progress: 100, status: '失败', description: '文件读取或解析失败' }
  }
  if (schedulerResult === 'failure') {
    return { progress: 100, status: '失败', description: '任务执行失败' }
  }
  if (readerResult === 'success') {
    return { progress: 50, status: '读取完成', description: '文件读取完成，等待写入目标表' }
  }
  if (readerResult === 'running') {
    return { progress: 30, status: '读取中', description: '正在读取并解析文件' }
  }
  if (schedulerResult === 'success') {
    return { progress: 100, status: '成功', description: '任务执行完成' }
  }
  if (RUNNING_INSTANCE_STATUSES.has(String(schedulerStatus ?? ''))) {
    return { progress: 15, status: '未执行', description: '任务已进入调度，正在初始化执行环境' }
  }
  return { progress: 0, status: '未执行', description: '-' }
}

export function shouldPollInstance(status) {
  return RUNNING_INSTANCE_STATUSES.has(String(status ?? ''))
}

export function shouldPollFileProgress({
  waitingCallback = false,
  schedulerStatus,
  nodeCount = 0,
  fileStates = []
} = {}) {
  if (waitingCallback || shouldPollInstance(schedulerStatus)) return true
  if (nodeCount <= 0) return false
  return fileStates.some((item) => !['成功', '失败'].includes(item.status))
}
