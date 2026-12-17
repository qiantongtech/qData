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

// JDBC 插件高级参数。页面空值表示不覆盖引擎默认值。
const option = (name, label, type = 'string', description = '', database = '') => ({ name, label, type, description, database })
const common = [
  option('connection_check_timeout_sec', '连接校验超时（秒）', 'integer'),
  option('connect_timeout_ms', '连接超时（毫秒）', 'integer'),
  option('socket_timeout_ms', '读取超时（毫秒）', 'integer'),
  option('properties', '附加连接属性', 'object', '填写 JSON 对象，仅用于 JDBC 驱动连接属性'),
]
export const sourceAdvanced = [
  option('split.even-distribution.factor.lower-bound', '均匀分布因子下界', 'number'),
  option('split.even-distribution.factor.upper-bound', '均匀分布因子上界', 'number'),
  option('split.sample-sharding.threshold', '采样切分阈值', 'integer'),
  option('split.inverse-sampling.rate', '采样率倒数', 'integer'),
  option('split.allow-sampling', '允许采样切分', 'boolean'),
  option('split.string_split_mode', '字符串切分算法', 'string', 'sample / charset_based'),
  option('split.string-strategy', '字符串分片策略', 'string', 'none / hash / range / auto；依赖方言支持'),
  option('split.string_split_mode_collate', '字符串排序规则'),
  option('use_select_count', '使用 COUNT 获取行数', 'boolean', '', 'oracle'),
  option('skip_analyze', '跳过统计分析', 'boolean', '', 'oracle'),
  option('decimal_type_narrowing', 'DECIMAL 类型收窄', 'boolean', '可能改变输出字段类型', 'oracle'),
  option('int_type_narrowing', '整数类型收窄', 'boolean', '可能改变输出字段类型', 'mysql'),
  option('handle_blob_as_string', 'BLOB 转为字符串', 'boolean', '可能改变输出字段类型', 'oracle'),
  ...common,
]
export const sinkAdvanced = [
  option('max_commit_attempts', '提交最大尝试次数', 'integer'),
  option('transaction_timeout_sec', '事务超时（秒）', 'integer'),
  option('auto_commit', '自动提交', 'boolean'),
  option('field_ide', '字段大小写策略', 'string', 'ORIGINAL / UPPERCASE / LOWERCASE'),
  option('is_primary_key_updated', '允许主键更新', 'boolean'),
  option('support_upsert_by_insert_only', '仅通过 INSERT 实现 Upsert', 'boolean', '仅适用方言支持时使用'),
  option('table_options', '建表扩展选项', 'object'),
  option('create_index', '创建索引', 'boolean', '仅适用自动建表及支持的方言'),
  option('use_copy_statement', '使用 COPY 写入', 'boolean', '需数据库及驱动支持'),
  option('oracle_insert_mode', 'Oracle 插入模式', 'string', '按插件支持的模式填写', 'oracle'),
  ...common,
]
export const sourceTypes = Object.fromEntries(sourceAdvanced.map(({ name, type }) => [name, type]))
export const sinkTypes = Object.fromEntries(sinkAdvanced.map(({ name, type }) => [name, type]))
