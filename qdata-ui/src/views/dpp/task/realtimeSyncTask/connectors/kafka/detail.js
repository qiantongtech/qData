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

import { WRITE_MODE_OPTIONS, withUnit } from '../../model.js'
import {
  SINK_ADVANCED_TIP,
  SOURCE_ADVANCED_TIP,
  SPLIT_MODE_OPTIONS,
  advancedGroup,
} from '../shared/detailGroups.js'
import {
  getDatasourceCategoryLabel,
  getDatasourceCategoryIcon,
  getDatasourceTypeTagColor,
  datasourceTypeOptions,
} from '../shared/datasource.js'

// Kafka 的位点/格式等下拉文案仍留在各自表单里, 详情页按存储原值展示
const startTimeVisible = (ctx) => ctx.config.start_point === 'timestamp'
const endTimeVisible = (ctx) => ctx.config.end_point === 'timestamp'
const splitManual = (ctx) => ctx.config.split_mode === 'manual'
const customNullValue = (ctx) => ctx.config.null_value_mode === 'custom'

const sourceGroups = [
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
      { label: '主题', get: (ctx) => ctx.config.topic },
      { label: '消息群组ID', get: (ctx) => ctx.config.consumer_group },
      { label: '字段结构', get: (ctx) => ctx.config.schema },
      { label: '时区', get: (ctx) => ctx.config.timezone },
      { label: '键类型', get: (ctx) => ctx.config.key_type },
      { label: '值类型', get: (ctx) => ctx.config.value_type },
      { label: '编码', get: (ctx) => ctx.config.encoding },
    ],
  },
  {
    title: '数据读取配置',
    items: [
      { label: '读取起始位点', get: (ctx) => ctx.config.start_point },
      { label: '起始时间', get: (ctx) => ctx.config.start_time, show: startTimeVisible },
      { label: '读取结束位点', get: (ctx) => ctx.config.end_point },
      { label: '结束时间', get: (ctx) => ctx.config.end_time, show: endTimeVisible },
      { label: '同步结束策略', get: (ctx) => ctx.config.finish_strategy },
      { label: '位点重置策略', get: (ctx) => ctx.config.reset_strategy },
      { label: '单次最小读取大小', get: (ctx) => ctx.config.min_read_size },
      { label: '单次读取时间', get: (ctx) => ctx.config.fetch_max_wait },
      { label: '单次超时时间', get: (ctx) => ctx.config.session_timeout },
      { label: '读取批次大小', get: (ctx) => withUnit(ctx.config.fetch_size, '行') },
    ],
  },
  {
    title: '分片读取',
    items: [
      {
        label: '分片方式',
        get: (ctx) => ctx.config.split_mode,
        dictOptions: SPLIT_MODE_OPTIONS,
      },
      { label: '分片字段', get: (ctx) => ctx.config.split_field, show: splitManual },
      {
        label: '分片大小',
        get: (ctx) => withUnit(ctx.config.split_size, '行'),
        show: splitManual,
      },
      { label: '数据过滤', get: (ctx) => ctx.config.where_condition, span: 2 },
    ],
  },
  advancedGroup(SOURCE_ADVANCED_TIP),
]

const sinkGroups = [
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
      { label: '主题', get: (ctx) => ctx.config.topic },
      { label: '键取值列', get: (ctx) => ctx.config.key_columns, type: 'tags' },
      { label: '写入模式', get: (ctx) => ctx.config.format },
      { label: '分隔符', get: (ctx) => ctx.config.field_delimiter },
      { label: 'Null值替代字符串', get: (ctx) => ctx.config.null_value_mode },
      {
        label: '自定义字符串',
        get: (ctx) => ctx.config.null_value_string,
        show: customNullValue,
      },
      { label: '写入成功确认方式', get: (ctx) => ctx.config.acks },
      {
        label: '自定义Header',
        get: (ctx) =>
          (ctx.config.custom_headers || [])
            .filter((item) => item.name)
            .map((item) => `${item.name}=${item.value ?? ''}`),
        span: 2,
      },
      { label: '单次写入大小', get: (ctx) => ctx.config.single_write_size },
      { label: '写入超时时间', get: (ctx) => ctx.config.write_timeout },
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
      { label: '写入批次大小', get: (ctx) => withUnit(ctx.config.batch_size, '条') },
      { label: '批次最大字节数', get: (ctx) => withUnit(ctx.config.batch_bytes, 'MB') },
      { label: '批次刷新间隔', get: (ctx) => withUnit(ctx.config.batch_interval, '秒') },
      { label: '写入重试次数', get: (ctx) => withUnit(ctx.config.retry_times, '次') },
      { label: '写入重试间隔', get: (ctx) => withUnit(ctx.config.retry_interval, '秒') },
      { label: '写入前执行语句', get: (ctx) => ctx.config.pre_sql, span: 2 },
    ],
  },
  advancedGroup(SINK_ADVANCED_TIP),
]

export default {
  source: sourceGroups,
  sink: sinkGroups,
}
