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
 * @file detail.js
 * @description 定义 StarRocks 离线任务的只读展示分组。
 * @author Codex
 * @created 2026-11-13
 */
import { getWriteMode, withUnit, WRITE_MODE_OPTIONS } from '../../model.js'
import { advancedGroup, endpointTypeAndSourceItems } from '../shared/detailGroups.js'
import { buildAdvancedRows, DEFAULTS, normalizeStarrocksConfig } from './adapter.js'
import { STARROCKS_CREATE_MODELS as TABLE_MODELS } from '@/utils/dpp/task/starrocksCreateTemplate.js'

// 已迁入普通表单项的旧扩展参数, 详情页不再重复展示
const LEGACY_ADVANCED_NAMES = new Set(['scan_mem_limit', 'http_socket_timeout_ms'])

/**
 * 生成扩展参数详情分组。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object} 扩展参数分组。
 */
function buildAdvancedGroup(side) {
  return {
    ...advancedGroup(),
    rows: ({ config }) => {
      const normalized = normalizeStarrocksConfig(config, side)
      return buildAdvancedRows(
        side,
        (normalized.advancedConfig || []).filter(({ name }) => !LEGACY_ADVANCED_NAMES.has(name)),
        normalized.starrocksAdvancedInitialized
      )
    },
  }
}

/**
 * 读取字段展示: 未限定列时展示全部字段口径。
 * @param {Object} config 端点配置。
 * @returns {string} 展示文案。
 */
function readColumnsText({ config }) {
  const columns = Array.isArray(config.read_columns) ? config.read_columns.filter(Boolean) : []
  return columns.length ? `已选择 ${columns.length} 个：${columns.join('、')}` : '全部字段'
}

/**
 * 表模型展示文案。
 * @param {Object} config 端点配置。
 * @returns {string} 表模型名称。
 */
function tableModelText({ config }) {
  if (config.target_table_mode !== 'new') return ''
  return TABLE_MODELS.find(({ value }) => value === config.create_table_model)?.label || config.create_table_model || ''
}

/**
 * 键字段展示文案, 标签随表模型变化。
 * @param {Object} config 端点配置。
 * @returns {string} 键字段名。
 */
function createKeyText({ config }) {
  const key = (config.create_table_key_columns || []).filter(Boolean).join('、')
  return key
}

const isAutoCreate = ({ config }) => config.target_table_mode === 'new'

export default {
  source: [
    { title: '来源数据源配置', items: endpointTypeAndSourceItems('source') },
    {
      title: '数据对象配置',
      items: [
        { label: '来源数据库', get: ({ config }) => config.database },
        { label: '来源表', get: ({ config }) => config.tables },
        { label: '读取字段', get: readColumnsText, span: 2 },
      ],
    },
    {
      title: '数据读取配置',
      items: [
        { label: '读取批次大小', get: ({ config }) => withUnit(config.scan_batch_rows ?? DEFAULTS.source.scan_batch_rows, '行') },
        { label: '分片大小', get: ({ config }) => withUnit(config.request_tablet_size, '个') },
        { label: '扫描内存上限', get: ({ config }) => withUnit(config.scan_mem_limit ?? DEFAULTS.source.scan_mem_limit, 'MB') },
        { label: '数据过滤', get: ({ config }) => config.scan_filter, span: 2 },
      ],
    },
    buildAdvancedGroup('source'),
  ],
  sink: [
    { title: '目标数据源配置', items: endpointTypeAndSourceItems('sink') },
    {
      title: '目标对象配置',
      items: [
        { label: '目标数据库', get: ({ config }) => config.database },
        { label: '目标表配置', get: ({ config }) => config.target_table_mode === 'new' ? '自动创建表' : '使用已有表' },
        { label: '目标表', get: ({ config }) => config.target_table_mode === 'new' ? config.target_table_name : config.target_table },
        { label: '表模型', get: tableModelText, show: isAutoCreate },
        { label: '键字段', get: createKeyText, show: isAutoCreate },
        { label: '分桶数量', get: ({ config }) => withUnit(config.create_table_buckets ?? DEFAULTS.sink.create_table_buckets, '个'), show: isAutoCreate },
        { label: '副本数量', get: ({ config }) => withUnit(config.create_table_replicas ?? DEFAULTS.sink.create_table_replicas, '个'), show: isAutoCreate },
      ],
    },
    {
      title: '目标写入配置',
      items: [
        {
          label: '数据写入方式',
          get: ({ config }) => {
            const mode = getWriteMode({ connectorId: 'starrocks', config })
            return WRITE_MODE_OPTIONS.find(({ value }) => value === mode)?.label
          },
        },
        { label: '写入批次大小', get: ({ config }) => withUnit(config.batch_max_rows ?? DEFAULTS.sink.batch_max_rows, '行') },
        { label: '写入缓存上限', get: ({ config }) => withUnit(config.write_buffer_mib ?? DEFAULTS.sink.write_buffer_mib, 'MiB') },
        { label: '写入重试次数', get: ({ config }) => withUnit(config.max_retries ?? DEFAULTS.sink.max_retries, '次') },
        { label: '导入请求超时', get: ({ config }) => withUnit(config.http_timeout_sec ?? DEFAULTS.sink.http_timeout_sec, '秒') },
      ],
    },
    buildAdvancedGroup('sink'),
  ],
}
