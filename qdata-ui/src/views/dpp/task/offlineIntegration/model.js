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

// 离线同步任务的前端业务结构与跨页面共用的展示口径: 外层结构统一, 端点内部 config 按数据源各自不同

import { getWarehouseWriteMode } from './connectors/shared/warehouseWriteMode.js'

// 公共口径收口到上级 task/utils/model.js, 这里转出口保持页面引用路径不变
import { buildEmptyTask } from '@/utils/dpp/task/model.js'

export {
  EXECUTION_MODE_OPTIONS,
  SCHEDULE_MODE_OPTIONS,
  ENABLE_OPTIONS,
  YES_NO_OPTIONS,
  PARAM_TYPE_OPTIONS,
  PARAM_TYPE_PREFIX,
  withUnit,
  toYesNo,
  limitText,
  createEndpoint,
} from '@/utils/dpp/task/model.js'

// 运行管理默认值: 新建与详情缺字段时按此兜底, -1 表示不限制
export const DEFAULT_RUN_CONFIG = {
  parallelism: 1,
  sourceParallelism: 1,
  sinkParallelism: 1,
  failRetryTimes: 0,
  failRetryInterval: 1,
  cpuQuota: -1,
  maxMemory: -1,
  delayExecTime: -1,
}

// 写入方式展示口径: 列表、详情头部、实例列表共用同一份标签定义
export const WRITE_MODE_OPTIONS = [
  { label: '追加写入', value: 'insert', elTagType: 'success' },
  { label: '追加写入', value: 'append', elTagType: 'success' },
  { label: '覆盖写入', value: 'overwrite', elTagType: 'primary' },
  { label: '更新写入', value: 'upsert', elTagType: 'warning' },
  { label: '自定义 SQL', value: 'custom_sql', elTagType: 'info' },
  { label: '自定义处理', value: 'custom_processing', elTagType: 'info' },
  { label: '有数据时报错', value: 'error_when_exists', elTagType: 'warning' },
]

// 同步模式展示口径: 详情头部按 readMode 展示, 全量用中性灰标签, 与写入方式区分
export const READ_MODE_OPTIONS = [
  { label: '全量同步', value: 'FULL', elTagType: 'info' },
  { label: '全量+增量', value: 'FULL_INCREMENT', elTagType: 'warning' },
  { label: '仅增量', value: 'INCREMENT_ONLY', elTagType: 'success' },
]

// 数仓类目标端用 write_mode, 文件类目标端用 write_pattern
export function getWriteMode(endpoint) {
  const config = endpoint?.config || {}
  if (['doris', 'starrocks'].includes(endpoint?.connectorId)) {
    return getWarehouseWriteMode(config)
  }
  if (config.sql_mode === 'custom') return 'custom_sql'
  if (config.data_save_mode === 'DROP_DATA') return 'overwrite'
  if (config.data_save_mode === 'CUSTOM_PROCESSING') return 'custom_processing'
  if (config.data_save_mode === 'ERROR_WHEN_DATA_EXISTS') return 'error_when_exists'
  if (typeof config.enable_upsert === 'boolean') return config.enable_upsert ? 'upsert' : 'insert'
  return config.write_mode || config.write_pattern || ''
}

// 全局参数说明: 配置弹窗顶部提示与详情页参数块说明共用, 原型为标题加说明两行结构
export const GLOBAL_PARAMS_GUIDE = {
  title: '全局参数说明',
  content:
    '自定义任务参数，用于在同步过程中进行动态替换，支持固定参数、时间类型参数。参数可在SQL、过滤条件等配置中使用。',
}

/**
 * 新建任务的空结构
 * @returns {Object} 任务业务结构
 */
export function createEmptyTask() {
  return buildEmptyTask(DEFAULT_RUN_CONFIG)
}
