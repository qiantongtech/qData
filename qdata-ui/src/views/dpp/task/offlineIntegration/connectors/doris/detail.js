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

// detail.js · renmengting · 创建于 2026-11-05
// 定义 Doris 离线任务详情的输入、输出与高级参数展示分组。

import { ENABLE_OPTIONS, getWriteMode, toYesNo, withUnit, WRITE_MODE_OPTIONS } from '../../model.js'
import { advancedGroup, endpointTypeAndSourceItems } from '../shared/detailGroups.js'
import { buildAdvancedRows, DORIS_DEFAULTS, KIB_PER_MIB, normalizeDorisConfig } from './adapter.js'

/**
 * 判断详情是否使用自动建表模式。
 * @param {Object} ctx 详情渲染上下文。
 * @returns {boolean} 是否自动建表。
 */
function isAutoCreate(ctx) {
  return ctx.config.target_table_mode === 'new'
}

/**
 * 生成 Doris 详情的高级参数分组。
 * @param {'source' | 'sink'} side 端点方向。
 * @returns {Object} 高级参数表的列和行定义。
 */
function buildDorisAdvancedGroup(side) {
  return {
    ...advancedGroup(),
    rows: ({ config }) => buildAdvancedRows(side, config.advancedConfig, config.dorisAdvancedInitialized),
  }
}

// Doris 表模型的展示文案
const TABLE_MODEL_LABELS = {
  UNIQUE: '唯一键模型（Unique Key）',
  DUPLICATE: '明细模型（Duplicate Key）',
}

export default {
  source: [
    { title: '来源数据源配置', items: endpointTypeAndSourceItems('source') },
    {
      title: '数据对象配置',
      items: [
        { label: '数据库', get: ({ config }) => config.database },
        { label: '来源表', get: ({ config }) => config.tables },
      ],
    },
    {
      title: '数据读取配置',
      items: [
        { label: '读取批次大小', get: ({ config }) => withUnit(normalizeDorisConfig(config, 'source').batch_size, '行') },
        { label: '分片大小', get: ({ config }) => withUnit(config.tablet_size ?? DORIS_DEFAULTS.source.tablet_size, '行') },
        { label: '扫描内存上限', get: ({ config }) => withUnit(normalizeDorisConfig(config, 'source').scan_mem_limit ?? DORIS_DEFAULTS.source.scan_mem_limit, 'MB') },
        { label: '数据过滤', get: ({ config }) => config.filter_query ?? config.where_condition, span: 2 },
      ],
    },
    buildDorisAdvancedGroup('source'),
  ],
  sink: [
    { title: '目标数据源配置', items: endpointTypeAndSourceItems('sink') },
    {
      title: '目标对象配置',
      items: [
        { label: '目标数据库', get: ({ config }) => config.database },
        { label: '目标表配置', get: (ctx) => isAutoCreate(ctx) ? '自动创建表' : '使用已有表' },
        { label: '目标表', get: (ctx) => isAutoCreate(ctx) ? ctx.config.target_table_name : ctx.config.target_table },
        { label: '表模型', get: (ctx) => isAutoCreate(ctx) ? TABLE_MODEL_LABELS[ctx.config.create_table_model] || ctx.config.create_table_model : ctx.config.target_table_model },
        { label: '建表 Key', get: ({ config }) => config.create_table_key_columns, show: isAutoCreate },
        { label: '分桶数量', get: ({ config }) => withUnit(config.create_table_buckets, '个'), show: isAutoCreate },
        { label: '副本数量', get: ({ config }) => withUnit(config.create_table_replicas, '个'), show: isAutoCreate },
      ],
    },
    {
      title: '目标写入配置',
      items: [
        {
          label: '写入方式',
          get: (ctx) => {
            const mode = getWriteMode({ connectorId: 'doris', config: ctx.config })
            return WRITE_MODE_OPTIONS.find(({ value }) => value === mode)?.label
          },
        },
        { label: '写入批次大小', get: ({ config }) => withUnit(config.batch_size ?? DORIS_DEFAULTS.sink.batch_size, '行') },
        { label: '写入重试次数', get: ({ config }) => withUnit(config.retry_times ?? DORIS_DEFAULTS.sink.retry_times, '次') },
        {
          label: '两阶段提交',
          get: ({ config }) => toYesNo(config.enable_2pc ?? DORIS_DEFAULTS.sink.enable_2pc),
          dictOptions: ENABLE_OPTIONS,
        },
        { label: '写入缓存大小', get: ({ config }) => withUnit((config.buffer_size ?? DORIS_DEFAULTS.sink.buffer_size) / KIB_PER_MIB, 'MB') },
        { label: '缓存数量', get: ({ config }) => withUnit(config.buffer_count ?? DORIS_DEFAULTS.sink.buffer_count, '个') },
      ],
    },
    buildDorisAdvancedGroup('sink'),
  ],
}
