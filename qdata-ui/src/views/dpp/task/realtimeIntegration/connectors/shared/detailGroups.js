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

// 详情页只读展示口径: 分组声明「描述块」与「表格块」两种形态, 由各连接器目录的 detail.js 组装
// 描述项按端点表单产出的 config 参数取值, 原型列出但表单尚未产出的参数取不到即显示占位符

import {
  withUnit,
  getWarehouseAdvancedRows,
  getWarehouseDefaults,
  DORIS_TABLE_MODEL_OPTIONS,
  STARROCKS_TABLE_MODEL_OPTIONS,
  CAPTURE_EVENT_OPTIONS,
  canConfigureDdlSync,
  DDL_SCOPE_OPTIONS,
  FIELD_MODE_OPTIONS,
  READ_MODE_OPTIONS,
  SCAN_START_OPTIONS,
  TARGET_TABLE_MODE_OPTIONS,
  WRITE_MODE_OPTIONS,
  YES_NO_OPTIONS,
  toYesNo,
} from '../../model.js'
import {
  getDatasourceCategoryLabel,
  getDatasourceCategoryIcon,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  getSourceCategoryLabel,
} from './datasource.js'
import { getDorisCreateKeys } from '../doris/ddl.js'

// 扩展参数的说明, 与两端表单的提示口径一致
export const SOURCE_ADVANCED_TIP =
  '如数据源不支持可留空，不同数据源支持的参数不同，具体请参考相应数据源文档。'

export const SINK_ADVANCED_TIP = '不同输出端支持的参数不同，未列出的可不配置。'

// 文件类连接器用 yes/no 存开关, 与表单的单选取值一致
export const SWITCH_YES_NO_OPTIONS = [
  { label: '是', value: 'yes', elTagType: 'primary' },
  { label: '否', value: 'no', elTagType: 'info' },
]

// kafka/hdfs 仍按离线表单的分片口径展示
export const SPLIT_MODE_OPTIONS = [
  { label: '自动分片', value: 'auto', elTagType: 'primary' },
  { label: '手动分片', value: 'manual', elTagType: 'warning' },
  { label: '不分片', value: 'none', elTagType: 'info' },
]

/**
 * 数据源类型标签项: 名称与配色取自平台数据源类型, DictTag 按 datasourceType 解析图标
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {Array<Object>} DictTag 的 options, 类型缺失时返回空数组
 */
export function datasourceTypeOptions(datasourceType) {
  if (!datasourceType) return []
  return [
    {
      value: datasourceType,
      label: getDatasourceTypeLabel(datasourceType),
      elTagType: getDatasourceTypeTagColor(datasourceType),
      datasourceType,
    },
  ]
}

/**
 * 扩展参数块: 端点 config.advancedConfig 参数行
 * @param {String} tip 块说明文案
 * @returns {Object} 表格块
 */
export function advancedGroup(tip) {
  return {
    title: '扩展参数',
    kind: 'advanced',
    tip,
    columns: [
      { label: '参数名称', prop: 'name', minWidth: 200 },
      { label: '参数值', prop: 'value', minWidth: 160 },
      { label: '描述', prop: 'description', minWidth: 280 },
    ],
    rows: (ctx) =>
      (ctx.config.advancedConfig || []).map((item) => ({
        name: item.name || '',
        value: item.value ?? '',
        description: item.description || '',
      })),
  }
}

const isIncrementOnly = (ctx) => ctx.config.read_mode === 'INCREMENT_ONLY'
const isFullIncrement = (ctx) => ctx.config.read_mode === 'FULL_INCREMENT'

/**
 * JDBC 族输入端展示分组, mysql/oracle/doris 共用
 * 原型按「来源数据源配置 / 数据读取配置 / 扩展参数」三块展示
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSourceGroups(profile, connectorType) {
  return [
    {
      title: '来源数据源配置',
      items: [
        {
          label: '来源类型',
          get: (ctx) => getSourceCategoryLabel(ctx.datasourceType),
          dictOptions: (ctx) => {
            const label = getSourceCategoryLabel(ctx.datasourceType)
            return label ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }] : []
          }
        },
        {
          label: '数据库类型',
          get: (ctx) => ctx.datasourceType,
          dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType)
        },
        {
          label: '来源数据源',
          get: (ctx) => ctx.config.datasourceName,
          dictOptions: (ctx) => [{ value: ctx.config.datasourceName, label: ctx.config.datasourceName, elTagType: getDatasourceTypeTagColor(ctx.datasourceType), datasourceType: ctx.datasourceType }]
        },
        { label: '数据库', get: (ctx) => ctx.config.database },
        ...(profile?.withSchema && profile.scopedMetadata ? [{ label: '模式', get: (ctx) => ctx.config.sourceSchema }] : []),
        ...(profile?.pdConnection ? [{ label: 'PD 地址', get: (ctx) => ctx.config.pd_addresses }] : []),
        { label: '来源表', get: (ctx) => ctx.config.tables?.[0] },
        {
          label: '字段选择',
          get: (ctx) => ctx.config.field_mode,
          dictOptions: FIELD_MODE_OPTIONS,
        },
        {
          label: '指定字段',
          get: (ctx) => ctx.config.selected_fields,
          show: (ctx) => ctx.config.field_mode === 'custom',
          span: 2,
        },
      ],
    },
    {
      title: '数据读取配置',
      // 与输入端表单同口径: 仅增量才有增量起点/开始时间, 全量+增量才有快照性能参数, 整表同步才有 DDL 变更
      items: [
        {
          label: '读取方式',
          get: (ctx) => ctx.config.read_mode,
          dictOptions: READ_MODE_OPTIONS,
        },
        {
          label: '增量起点',
          get: (ctx) => ctx.config.scan_start,
          dictOptions: SCAN_START_OPTIONS,
          show: isIncrementOnly,
        },
        {
          label: '开始时间',
          get: (ctx) => ctx.config.scan_start_time,
          show: (ctx) => isIncrementOnly(ctx) && ctx.config.scan_start === 'TIMESTAMP',
        },
        {
          label: '读取限速',
          get: (ctx) => withUnit(ctx.config.read_limit, '行 / 秒'),
        },
        { label: '采集标识', get: (ctx) => ctx.config.server_id, show: () => connectorType === 'MySQL-CDC' },
        {
          label: '分片字段',
          get: (ctx) => ctx.config.snapshot_split_column,
          show: isFullIncrement,
        },
        {
          label: '分片大小',
          get: (ctx) => withUnit(ctx.config.snapshot_split_size, '行'),
          show: isFullIncrement,
        },
        {
          label: '读取批次大小',
          get: (ctx) => withUnit(ctx.config.snapshot_fetch_size, '行 / 批'),
          show: isFullIncrement,
        },
        {
          label: '变更事件',
          get: (ctx) => ctx.config.capture_events,
          dictOptions: CAPTURE_EVENT_OPTIONS,
          span: 2,
        },
        {
          label: '同步表结构变更',
          get: (ctx) => toYesNo(ctx.config.ddl_sync_enabled),
          dictOptions: YES_NO_OPTIONS,
          show: (ctx) => canConfigureDdlSync(ctx.config, profile, ctx.task?.sink?.connectorId),
        },
        {
          label: '同步范围',
          get: (ctx) => ctx.config.ddl_sync_scope,
          dictOptions: DDL_SCOPE_OPTIONS,
          show: (ctx) => canConfigureDdlSync(ctx.config, profile, ctx.task?.sink?.connectorId),
        },
      ],
    },
    advancedGroup(SOURCE_ADVANCED_TIP),
  ]
}

/**
 * JDBC 族输出端展示分组, mysql/oracle/doris 共用
 * 原型按「目标数据源配置 / 数据写入配置 / 扩展参数」三块展示
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSinkGroups() {
  return [
    {
      title: '目标数据源配置',
      items: [
        {
          label: '数据流向类型',
          get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
          dictOptions: (ctx) => {
            const label = getDatasourceCategoryLabel(ctx.datasourceType)
            return label ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }] : []
          }
        },
        {
          label: '数据库类型',
          get: (ctx) => ctx.datasourceType,
          dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType)
        },
        {
          label: '目标数据源',
          get: (ctx) => ctx.config.datasourceName,
          dictOptions: (ctx) => [{ value: ctx.config.datasourceName, label: ctx.config.datasourceName, elTagType: getDatasourceTypeTagColor(ctx.datasourceType), datasourceType: ctx.datasourceType }]
        },
        { label: '数据库', get: (ctx) => ctx.config.database },
        {
          label: '目标表配置',
          get: (ctx) => ctx.config.target_table_mode,
          dictOptions: TARGET_TABLE_MODE_OPTIONS,
        },
        {
          // 两种建表方式分别落 target_table / target_table_name, 原型统一叫「目标表」
          label: '目标表',
          get: (ctx) => ctx.config.target_table || ctx.config.target_table_name,
        },
      ],
    },
    {
      title: '数据写入配置',
      items: [
        {
          label: '写入方式',
          get: (ctx) => ctx.config.write_mode,
          dictOptions: WRITE_MODE_OPTIONS,
        },
        { label: '更新匹配键', get: (ctx) => ctx.config.update_keys, type: 'tags' },
        {
          label: '写入批次大小',
          get: (ctx) => withUnit(ctx.config.batch_size, '行'),
        },
        {
          label: '批次刷新间隔',
          get: (ctx) => withUnit(ctx.config.batch_interval, '毫秒'),
        },
        {
          label: '写入重试次数',
          get: (ctx) => withUnit(ctx.config.retry_times, '次'),
        },
      ],
    },
    advancedGroup(SINK_ADVANCED_TIP),
  ]
}

/**
 * 复用实时任务详情的目标对象展示。
 * @param {string} type 连接器类型。
 * @returns {Object[]} 输出详情的配置分组。
 */
export function warehouseSinkGroups(type) {
  const [target, , advanced] = jdbcSinkGroups()
  const defaults = getWarehouseDefaults(type)
  const isDoris = type === 'Doris'
  const modelOptions = isDoris ? DORIS_TABLE_MODEL_OPTIONS : STARROCKS_TABLE_MODEL_OPTIONS
  const isAutoCreate = ({ config }) =>
    (config.target_table_mode ?? defaults.target_table_mode) === 'new'
  return [
    {
      ...target,
      items: [
        ...target.items,
        // 自动建表参数只在新建目标表时存在, 已有表按元数据中的模型展示
        {
          label: '表模型',
          get: ({ config }) => {
            const model = config.target_table_model ?? defaults.target_table_model
            if (!isDoris && model === 'aggregate') return '聚合模型（Aggregate Key）'
            return modelOptions.find(({ value }) => value === model)?.label
          },
          show: isAutoCreate,
        },
        {
          label: '键字段',
          get: ({ config }) => isDoris ? getDorisCreateKeys(config)?.join('、') : config.key_field,
          show: isAutoCreate,
        },
        { label: '分桶数量', get: ({ config }) => withUnit(config.bucket_num ?? defaults.bucket_num, '个'), show: isAutoCreate },
        { label: '副本数量', get: ({ config }) => withUnit(config.replica_num ?? defaults.replica_num, '个'), show: isAutoCreate },
      ],
    },
    {
      title: '目标写入配置',
      items: [
        // 写入方式由表模型和来源事件推导, 这里展示保存时的推导结果
        {
          label: '写入方式',
          get: ({ config }) => config.write_mode ?? defaults.write_mode,
          dictOptions: WRITE_MODE_OPTIONS,
        },
        { label: '写入批次大小', get: ({ config }) => withUnit(config.batch_size ?? defaults.batch_size, '行') },
        ...(isDoris
          ? [
              { label: '写入缓存大小', get: ({ config }) => withUnit(config.buffer_size ?? defaults.buffer_size, 'MB') },
              { label: '缓存数量', get: ({ config }) => withUnit(config.buffer_count ?? defaults.buffer_count, '个') },
              { label: 'CDC 删除事件同步', get: ({ config }) => config.enable_delete === true ? '启用' : '禁用' },
            ]
          : [
              { label: '写入缓存大小', get: ({ config }) => withUnit(config.buffer_size ?? defaults.buffer_size, 'MiB') },
              { label: '导入请求超时', get: ({ config }) => withUnit(config.http_socket_timeout ?? defaults.http_socket_timeout, '秒') },
            ]),
        { label: '写入重试次数', get: ({ config }) => withUnit(config.retry_times ?? defaults.retry_times, '次') },
      ],
    },
    { ...advanced, rows: ({ config }) => getWarehouseAdvancedRows(type, config) },
  ]
}
