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

import { WRITE_MODE_OPTIONS, withUnit } from '../../model.js'
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from './datasource.js'

// 扩展参数的说明, 仅输入端按原型给出, 输出端不展示
export const SOURCE_ADVANCED_TIP =
  '扩展参数用于补充输入端的读取设置，支持通过扩展参数调整读取策略及性能，不同数据源支持的参数有所差异。'

// 读取方式: 决定数据对象与分片/分区两组参数谁成立
export const READ_MODE_OPTIONS = [
  { label: '选择表', value: 'table', elTagType: 'primary' },
  { label: '自定义 SQL', value: 'sql', elTagType: 'success' },
]

export const SPLIT_MODE_OPTIONS = [
  { label: '自动分片', value: 'auto', elTagType: 'primary' },
  { label: '手动分片', value: 'manual', elTagType: 'warning' },
  { label: '不分片', value: 'none', elTagType: 'info' },
]

// 文件类连接器用 yes/no 存开关, 与表单的单选取值一致
export const SWITCH_YES_NO_OPTIONS = [
  { label: '是', value: 'yes', elTagType: 'primary' },
  { label: '否', value: 'no', elTagType: 'info' },
]

export const PARTITION_MODE_OPTIONS = [
  { label: '开启分区', value: 'on', elTagType: 'success' },
  { label: '关闭分区', value: 'off', elTagType: 'info' },
]

// 目标表建表方式: 与输出端表单的两种模式一一对应
export const TARGET_TABLE_MODE_OPTIONS = [
  { label: '选择已有表', value: 'existing', elTagType: 'primary' },
  { label: '新建表', value: 'new', elTagType: 'success' },
]

const isTableRead = (ctx) => ctx.config.read_mode !== 'sql'
const isSqlRead = (ctx) => ctx.config.read_mode === 'sql'

// 与输入端表单同口径: 手动分片才有分片字段/分片大小, 开启分区才有分区字段/分区数量
const isManualSplit = (ctx) => isTableRead(ctx) && ctx.config.split_mode === 'manual'
const isPartitionOn = (ctx) => isSqlRead(ctx) && ctx.config.partition_mode === 'on'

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
 * 「数据来源信息」的前四项: 按原型两项一行左右交替, 顺序不要调整
 * 分类名带分类图标, 数据库类型带品牌图标, 连接名带数据源图标, 读取方式转中文后纯文本展示
 * @returns {Array<Object>} 描述项
 */
export function sourceIdentityItems() {
  return [
    {
      label: '数据来源类型',
      get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
      dictOptions: (ctx) => {
        const label = getDatasourceCategoryLabel(ctx.datasourceType)
        return label
          ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }]
          : []
      },
    },
    {
      label: '数据来源库',
      get: (ctx) => ctx.datasourceType,
      dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType),
    },
    {
      label: '来源数据源',
      get: (ctx) => ctx.config.datasourceName,
      dictOptions: (ctx) => [
        {
          value: ctx.config.datasourceName,
          label: ctx.config.datasourceName,
          datasourceType: ctx.datasourceType,
          elTagType: getDatasourceTypeTagColor(ctx.datasourceType),
        },
      ],
    },
    {
      label: '读取方式',
      get: (ctx) => ctx.config.read_mode,
      dictOptions: (ctx) => [
        {
          value: ctx.config.read_mode,
          label:
            READ_MODE_OPTIONS.find((item) => item.value === ctx.config.read_mode)
              ?.label || ctx.config.read_mode,
        },
      ],
    },
  ]
}

/**
 * 「数据目标信息」的六项: 按原型两项一行左右交替, 顺序不要调整
 * 数据模型类型取分类名带分类图标, 数据目标库取数据库类型带品牌图标, 目标数据源是连接名
 * @returns {Array<Object>} 描述项
 */
export function sinkIdentityItems() {
  return [
    {
      label: '数据模型类型',
      get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
      dictOptions: (ctx) => {
        const label = getDatasourceCategoryLabel(ctx.datasourceType)
        return label
          ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }]
          : []
      },
    },
    {
      label: '数据目标库',
      get: (ctx) => ctx.datasourceType,
      dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType),
    },
    {
      label: '目标数据源',
      get: (ctx) => ctx.config.datasourceName,
      dictOptions: (ctx) => [
        {
          value: ctx.config.datasourceName,
          label: ctx.config.datasourceName,
          datasourceType: ctx.datasourceType,
          elTagType: getDatasourceTypeTagColor(ctx.datasourceType),
        },
      ],
    },
    { label: '数据库/模式', get: (ctx) => ctx.config.database },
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
  ]
}

/**
 * 扩展参数块: 端点 config.advancedConfig 参数行
 * @param {String} [tip] 块说明文案, 输出端不传即不展示
 * @returns {Object} 表格块
 */
export function advancedGroup(tip) {
  return {
    title: '扩展参数',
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

export function endpointTypeAndSourceItems(direction) {
  const isSource = direction === 'source'
  return [
    {
      label: isSource ? '数据来源类型' : '数据模型类型',
      get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
      dictOptions: (ctx) => {
        const label = getDatasourceCategoryLabel(ctx.datasourceType)
        return label
          ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }]
          : []
      },
    },
    {
      label: isSource ? '数据来源库' : '数据目标库',
      get: (ctx) => ctx.datasourceType,
      dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType),
    },
    {
      label: isSource ? '来源数据源' : '目标数据源',
      get: (ctx) => ctx.config.datasourceName,
      dictOptions: (ctx) => [
        {
          value: ctx.config.datasourceName,
          label: ctx.config.datasourceName,
          elTagType: getDatasourceTypeTagColor(ctx.datasourceType),
          datasourceType: ctx.datasourceType,
        },
      ],
    },
  ]
}

/**
 * JDBC 族输入端展示分组, mysql/oracle/doris 共用
 * 原型按「数据来源信息 / 数据读取信息 / 扩展参数」三块展示, 描述项在 column=2 下两项一行
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSourceGroups() {
  return [
    {
      title: '数据来源信息',
      items: [
        ...sourceIdentityItems(),
        // SQL 读取下「来源表」不成立, 让本项独占整行, 避免补位空白格
        { label: '数据库/模式', get: (ctx) => ctx.config.database, span: (ctx) => (isSqlRead(ctx) ? 2 : 1) },
        {
          label: '来源表',
          get: (ctx) => ctx.config.tables?.[0],
          show: isTableRead,
        },
        {
          label: '自定义 SQL',
          get: (ctx) => ctx.config.query_sql,
          show: isSqlRead,
          span: 2,
        },
      ],
    },
    {
      title: '数据读取信息',
      // 与输入端表单「数据读取配置」同字段: 表读取展示分片口径, SQL 读取展示分区口径, 数据过滤独占一行
      items: [
        {
          label: '读取批次大小',
          get: (ctx) => withUnit(ctx.config.fetch_size, '行'),
        },
        {
          label: '分片方式',
          get: (ctx) => ctx.config.split_mode,
          dictOptions: SPLIT_MODE_OPTIONS,
          show: isTableRead,
        },
        {
          label: '分片字段',
          get: (ctx) => ctx.config.split_field,
          show: isManualSplit,
        },
        {
          label: '分片大小',
          get: (ctx) => withUnit(ctx.config.split_size, '行'),
          show: isManualSplit,
        },
        {
          label: '分区配置',
          get: (ctx) => ctx.config.partition_mode,
          dictOptions: PARTITION_MODE_OPTIONS,
          show: isSqlRead,
        },
        {
          label: '分区字段',
          get: (ctx) => ctx.config.partition_field,
          show: isPartitionOn,
        },
        {
          label: '分区数量',
          get: (ctx) => ctx.config.partition_num,
          show: isPartitionOn,
        },
        {
          label: '数据过滤',
          get: (ctx) => ctx.config.where_condition,
          span: 2,
        },
      ],
    },
    advancedGroup(SOURCE_ADVANCED_TIP),
  ]
}

/**
 * JDBC 族输出端展示分组, mysql/oracle/doris 共用
 * 原型按「数据目标信息 / 数据写入配置 / 扩展参数」三块展示, 描述项在 column=2 下两项一行
 * 写入批次等数值单位沿用输出端表单口径, 值由 config 决定, 不在展示层造数
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSinkGroups() {
  return [
    {
      title: '数据目标信息',
      items: sinkIdentityItems(),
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
          span: 2,
        },
      ],
    },
    advancedGroup(),
  ]
}
