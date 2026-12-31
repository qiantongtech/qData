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
  SWITCH_YES_NO_OPTIONS,
  advancedGroup,
} from '../shared/detailGroups.js'
import {
  getDatasourceCategoryLabel,
  getDatasourceCategoryIcon,
  getDatasourceTypeTagColor,
  datasourceTypeOptions,
} from '../shared/datasource.js'

// HDFS 的文件类型/压缩方式等下拉文案仍留在各自表单里, 详情页按存储原值展示
const nullFormatVisible = (ctx) => ctx.config.null_format === 'invisible'
const kerberosEnabled = (ctx) => ctx.config.kerberos_enabled === 'yes'
const splitManual = (ctx) => ctx.config.split_mode === 'manual'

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
      { label: '文件路径', get: (ctx) => ctx.config.path },
      { label: '文件类型', get: (ctx) => ctx.config.file_format_type },
      { label: '文件结构', get: (ctx) => ctx.config.schema },
      { label: '字段分隔符', get: (ctx) => ctx.config.field_delimiter },
      { label: '文件压缩方式', get: (ctx) => ctx.config.compress_codec },
      { label: '文件编码', get: (ctx) => ctx.config.encoding },
      { label: '读取批次大小', get: (ctx) => withUnit(ctx.config.fetch_size, '行') },
      {
        label: 'Kerberos认证',
        get: (ctx) => ctx.config.kerberos_enabled,
        dictOptions: SWITCH_YES_NO_OPTIONS,
      },
      {
        label: 'Keytab文件路径',
        get: (ctx) => ctx.config.kerberos_keytab,
        show: kerberosEnabled,
      },
      { label: 'Principal名', get: (ctx) => ctx.config.kerberos_principal, show: kerberosEnabled },
      {
        label: '是否忽略(文件不存在时)',
        get: (ctx) => ctx.config.skip_file_not_exist,
        dictOptions: SWITCH_YES_NO_OPTIONS,
      },
      { label: 'Null值', get: (ctx) => ctx.config.null_format },
      { label: '不可见字符', get: (ctx) => ctx.config.null_charset_value, show: nullFormatVisible },
      { label: 'HadoopConfig', get: (ctx) => ctx.config.hadoop_conf, span: 2 },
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
      { label: '分片大小', get: (ctx) => withUnit(ctx.config.split_size, '行'), show: splitManual },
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
      { label: '文件路径', get: (ctx) => ctx.config.path },
      { label: '文件类型', get: (ctx) => ctx.config.file_format_type },
      { label: '写入文件名', get: (ctx) => ctx.config.custom_filename },
      { label: '写入模式', get: (ctx) => ctx.config.write_pattern },
      { label: '文件结构', get: (ctx) => ctx.config.schema },
      { label: '文件压缩方式', get: (ctx) => ctx.config.compress_codec },
      { label: '字段分隔符', get: (ctx) => ctx.config.field_delimiter },
      { label: '文件编码', get: (ctx) => ctx.config.encoding },
      {
        label: 'Kerberos认证',
        get: (ctx) => ctx.config.kerberos_enabled,
        dictOptions: SWITCH_YES_NO_OPTIONS,
      },
      {
        label: 'Keytab文件路径',
        get: (ctx) => ctx.config.kerberos_keytab,
        show: kerberosEnabled,
      },
      { label: 'Principal名', get: (ctx) => ctx.config.kerberos_principal, show: kerberosEnabled },
      { label: 'ParquetMode', get: (ctx) => ctx.config.parquet_mode },
      { label: 'HadoopConfig', get: (ctx) => ctx.config.hadoop_conf, span: 2 },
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
      { label: '主键配置', get: (ctx) => ctx.config.primary_keys, type: 'tags' },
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
