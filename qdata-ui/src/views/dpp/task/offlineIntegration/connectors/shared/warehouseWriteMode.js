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
 * @file warehouseWriteMode.js
 * @description 离线数仓写入方式、旧配置回显和页面提示。
 * @author Codex
 * @created 2026-11-15
 */
import { WAREHOUSE_WRITE_MODES } from '@/utils/dpp/task/model.js'
import { DORIS_CREATE_DEFAULTS } from '@/utils/dpp/task/dorisCreateTemplate.js'

export { WAREHOUSE_WRITE_MODES } from '@/utils/dpp/task/model.js'

/**
 * 读取新写入方式，兼容仍按旧规则运行的任务。
 * @param {Object} config 输出业务配置。
 * @returns {string} 写入方式或旧任务的显示值。
 */
export function getWarehouseWriteMode(config) {
  if (WAREHOUSE_WRITE_MODES.some(({ value }) => value === config.write_mode)) return config.write_mode
  const legacyMode = config.doris_write_mode ?? config.data_save_mode
  if (legacyMode === 'DROP_DATA') return 'overwrite'
  if (config.target_table_mode === 'new') return 'insert'
  if (legacyMode === 'ERROR_WHEN_DATA_EXISTS') return 'error_when_exists'
  if (legacyMode === '' || config.enable_upsert === true || config.sql_mode === 'custom') return ''
  if (legacyMode && legacyMode !== 'APPEND_DATA') return ''
  if (!legacyMode && config.write_mode && config.write_mode !== 'append') return ''
  return 'insert'
}

/**
 * 生成 Doris 写入方式提示。
 * @param {Object} config 输出业务配置。
 * @returns {string|undefined} 提示内容。
 */
export function getWarehouseWriteModeTip(config) {
  const mode = getWarehouseWriteMode(config)
  if (mode === 'error_when_exists' || !mode) return '请重新选择写入方式。'
  if (mode === 'upsert') {
    return '更新写入需要 Unique Key 模型并映射全部键字段，未映射的其他字段使用默认值或 NULL。'
  }
  if (mode !== 'overwrite') return undefined
  return '将清空目标整表后重新写入。<strong class="text-danger">来源过滤未读取的历史数据也会被清除。</strong>'
}

/**
 * 校验页面所选写入方式是否可继续提交。
 * @param {Object} config 输出业务配置。
 * @throws {Error} 写入方式或目标表模型无效。
 */
export function validateWarehouseWriteMode(config) {
  const mode = getWarehouseWriteMode(config)
  if (!WAREHOUSE_WRITE_MODES.some(({ value }) => value === mode)) throw new Error(getWarehouseWriteModeTip(config))
  const model = config.create_table_model ?? DORIS_CREATE_DEFAULTS.create_table_model
  if (mode === 'upsert' && config.target_table_mode === 'new' && model !== 'UNIQUE') {
    throw new Error('Doris 更新写入需要 Unique Key 模型，请调整目标表模型')
  }
}
