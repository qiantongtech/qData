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
  getDatasourceTypeLabel, 
  getDatasourceTypeTagColor, 
  getDatasourceCategoryLabel, 
  getDatasourceCategoryIcon 
} from './datasource.js'

// 扩展参数的说明, 与两端表单的提示口径一致
export const SOURCE_ADVANCED_TIP =
  '如数据源不支持可留空，不同数据源支持的参数不同，具体请参考相应数据源文档。'

export const SINK_ADVANCED_TIP = '不同输出端支持的参数不同，未出现的参数不配置。'

// 读取方式: 决定数据对象与分片/分区两组参数谁成立
export const READ_MODE_OPTIONS = [
  { label: '选择数据表', value: 'table', elTagType: 'primary' },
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

/**
 * JDBC 族输入端展示分组, mysql/oracle/doris 共用
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSourceGroups() {
  return [
    {
      title: '基础配置',
      items: [
        { 
          label: '数据来源类型', 
          get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
          dictOptions: (ctx) => {
            const label = getDatasourceCategoryLabel(ctx.datasourceType)
            return label ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }] : []
          }
        },
        { 
          label: '数据来源库', 
          get: (ctx) => ctx.datasourceType, 
          dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType) 
        },
        { 
          label: '来源数据源', 
          get: (ctx) => ctx.config.datasourceName,
          dictOptions: (ctx) => [{ value: ctx.config.datasourceName, label: ctx.config.datasourceName, elTagType: getDatasourceTypeTagColor(ctx.datasourceType), datasourceType: ctx.datasourceType }]
        },
        { label: '数据库/模式', get: (ctx) => ctx.config.database },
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
        {
          label: '读取批次大小',
          get: (ctx) => withUnit(ctx.config.fetch_size, '行'),
        },
        {
          label: '数据过滤',
          get: (ctx) => ctx.config.where_condition,
          span: 2,
        },
      ],
    },
    {
      title: '分片读取',
      items: [
        {
          label: '分片方式',
          get: (ctx) => ctx.config.split_mode,
          dictOptions: SPLIT_MODE_OPTIONS,
          show: isTableRead,
        },
        {
          label: '分片字段',
          get: (ctx) => ctx.config.split_field,
          show: isTableRead,
        },
        {
          label: '分片大小',
          get: (ctx) => withUnit(ctx.config.split_size, '行'),
          show: isTableRead,
        },
        { label: '分片数量', get: (ctx) => ctx.config.partition_num },
        {
          label: '分区配置',
          get: (ctx) => ctx.config.partition_mode,
          dictOptions: PARTITION_MODE_OPTIONS,
          show: isSqlRead,
        },
        {
          label: '分区字段',
          get: (ctx) => ctx.config.partition_field,
          show: isSqlRead,
        },
        {
          label: '分区数量',
          get: (ctx) => ctx.config.partition_num,
          show: isSqlRead,
        },
      ],
    },
    advancedGroup(SOURCE_ADVANCED_TIP),
  ]
}

/**
 * JDBC 族输出端展示分组, mysql/oracle/doris 共用
 * @returns {Array<Object>} 分组数组
 */
export function jdbcSinkGroups() {
  return [
    {
      title: '基础配置',
      items: [
        { 
          label: '数据目标类型', 
          get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
          dictOptions: (ctx) => {
            const label = getDatasourceCategoryLabel(ctx.datasourceType)
            return label ? [{ value: label, label, icon: getDatasourceCategoryIcon(ctx.datasourceType), elTagType: 'primary' }] : []
          }
        },
        { 
          label: '数据目标库', 
          get: (ctx) => ctx.datasourceType, 
          dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType) 
        },
        { 
          label: '目标数据源', 
          get: (ctx) => ctx.config.datasourceName,
          dictOptions: (ctx) => [{ value: ctx.config.datasourceName, label: ctx.config.datasourceName, elTagType: getDatasourceTypeTagColor(ctx.datasourceType), datasourceType: ctx.datasourceType }]
        },
        { label: '数据库/模式', get: (ctx) => ctx.config.database },
        {
          label: '目标表配置',
          get: (ctx) => ctx.config.target_table_mode,
          dictOptions: TARGET_TABLE_MODE_OPTIONS,
        },
        { label: '目标表名', get: (ctx) => ctx.config.target_table },
        { label: '表级表名', get: (ctx) => ctx.config.target_table_name },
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
        { label: '批次最大字节数', get: (ctx) => ctx.config.batch_bytes },
        {
          label: '批次刷新间隔',
          get: (ctx) => withUnit(ctx.config.batch_interval, '毫秒'),
        },
        {
          label: '写入重试次数',
          get: (ctx) => withUnit(ctx.config.retry_times, '次'),
        },
        {
          label: '写入重试间隔',
          get: (ctx) => withUnit(ctx.config.retry_interval, '秒'),
        },
        { label: '写入前执行语句', get: (ctx) => ctx.config.pre_sql, span: 2 },
      ],
    },
    advancedGroup(SINK_ADVANCED_TIP),
  ]
}
