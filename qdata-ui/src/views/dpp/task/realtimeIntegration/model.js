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

// 实时同步任务的前端业务结构与跨页面共用的展示口径: 外层结构统一, 端点内部 config 按数据源各自不同

// 公共口径收口到上级 task/utils/model.js, 这里转出口保持页面引用路径不变
import { buildEmptyTask, WAREHOUSE_WRITE_MODES } from '@/utils/dpp/task/model.js'
import { DORIS_CREATE_DEFAULTS } from '@/utils/dpp/task/dorisCreateTemplate.js'
import { STARROCKS_CREATE_DEFAULTS, STARROCKS_CREATE_MODELS } from '@/utils/dpp/task/starrocksCreateTemplate.js'
import { getDorisCreateKeys } from './connectors/doris/ddl.js'

export {
  SCHEDULE_MODE_OPTIONS,
  ENABLE_OPTIONS,
  YES_NO_OPTIONS,
  PARAM_TYPE_OPTIONS,
  PARAM_TYPE_PREFIX,
  withUnit,
  toYesNo,
  createEndpoint,
} from '@/utils/dpp/task/model.js'

// 运行管理默认值: 新建与详情缺字段时按此兜底, 口径同原型第五步
export const DEFAULT_RUN_CONFIG = {
  parallelism: 1,
  // 读取/写入并行度留空即继承全局并行度
  sourceParallelism: '',
  sinkParallelism: '',
  checkpointEnabled: 'true',
  checkpointTimeout: 180,
  checkpointInterval: 30,
  autoRecovery: 'true',
  maxRestoreTimes: 3,
  restoreInterval: 30,
}

// 并行度继承口径的展示文本: 表单占位符与详情取值共用
export const PARALLELISM_INHERIT_TEXT = '默认继承全局并行度'

// 写入方式展示口径: 列表、详情头部、实例列表共用同一份标签定义
export const WRITE_MODE_OPTIONS = [
  { label: '追加写入', value: 'insert', elTagType: 'success' },
  { label: '追加写入', value: 'append', elTagType: 'success' },
  { label: '覆盖写入', value: 'overwrite', elTagType: 'primary' },
  { label: '更新写入', value: 'upsert', elTagType: 'warning' },
]

// 数仓类目标端用 write_mode, 文件类目标端用 write_pattern
export function getWriteMode(endpoint) {
  return endpoint?.config?.write_mode || endpoint?.config?.write_pattern || ''
}

// 执行方式: 基本信息表单与详情页调度块共用
export const EXECUTION_MODE_OPTIONS = [
  { label: '手动执行', value: 'MANUAL', elTagType: 'info' },
  { label: 'Cron表达式', value: 'CRON', elTagType: 'primary' },
]

export const GLOBAL_PARAMS_GUIDE =
  '自定义任务参数，用于在同步过程中进行动态替换，支持固定参数、时间类型参数和ID增量参数。参数可在SQL、过滤条件等配置中使用。'

/**
 * 新建任务的空结构
 * @returns {Object} 任务业务结构
 */
export function createEmptyTask() {
  return buildEmptyTask(DEFAULT_RUN_CONFIG)
}

// 实时同步任务的读取方式: 首次全量+增量 vs 仅增量
export const READ_MODE_OPTIONS = [
  { label: '首次全量+增量', value: 'FULL_INCREMENT', elTagType: 'primary' },
  { label: '仅增量', value: 'INCREMENT_ONLY', elTagType: 'success' },
]

// 字段选择: 整表同步全部字段并支持结构变更, 指定字段只同步勾选的列
export const FIELD_MODE_OPTIONS = [
  { label: '全部字段（整表）', value: 'all', elTagType: 'primary' },
  { label: '指定字段', value: 'custom', elTagType: 'warning' },
]

export const FIELD_MODE_TIPS = {
  all: '开启后部分数据源支持系统可自动同步来源表新增、删除、重命名及修改字段等结构变更，如MySQL、Oracle',
  custom: '指定字段仅同步选中字段，需保留必要的主键字段',
}

// 增量采集的日志起始位置
export const SCAN_START_OPTIONS = [
  { label: '最新位置', value: 'LATEST', elTagType: 'primary' },
  { label: '最早位置', value: 'EARLIEST', elTagType: 'warning' },
  { label: '指定时间', value: 'TIMESTAMP', elTagType: 'success' },
]

// CDC 采集的变更事件
export const CAPTURE_EVENT_OPTIONS = [
  { label: '监听新增', value: 'INSERT', elTagType: 'success' },
  { label: '监听修改', value: 'UPDATE', elTagType: 'warning' },
  { label: '监听删除', value: 'DELETE', elTagType: 'danger' },
]

// 表结构变更同步范围
export const DDL_SCOPE_OPTIONS = [
  { label: '新增字段', value: 'ADD_COLUMN', elTagType: 'success' },
  { label: '删除字段', value: 'DROP_COLUMN', elTagType: 'danger' },
  { label: '重命名字段', value: 'RENAME_COLUMN', elTagType: 'primary' },
  { label: '修改字段类型', value: 'ALTER_COLUMN_TYPE', elTagType: 'warning' },
]

const DDL_SYNC_SINK_IDS = new Set(['mysql', 'oracle', 'postgresql', 'dm8', 'sqlserver'])

export function canConfigureDdlSync(config = {}, profile, sinkConnectorId) {
  return Boolean(profile?.ddl && (config.field_mode ?? 'all') === 'all' && DDL_SYNC_SINK_IDS.has(sinkConnectorId))
}

export function isDdlSyncEnabled(config = {}, profile, sinkConnectorId) {
  return Boolean(canConfigureDdlSync(config, profile, sinkConnectorId) &&
    (config.ddl_sync_enabled === true || config.ddl_sync_enabled === 'true'))
}

// 目标表建表方式: 与输出端表单的两种模式一一对应
export const TARGET_TABLE_MODE_OPTIONS = [
  { label: '选择已有表', value: 'existing', elTagType: 'primary' },
  { label: '新建目标表', value: 'new', elTagType: 'success' },
]

// 运行状态口径: 列表、详情头部、搜索栏共用
export const RUN_STATUS_OPTIONS = [
  { label: '运行中', value: 'RUNNING', elTagType: 'success' },
  { label: '已暂停', value: 'PAUSED', elTagType: 'warning' },
  { label: '已停止', value: 'STOPPED', elTagType: 'info' },
  { label: '未启动', value: 'NEVER_STARTED', elTagType: 'info' },
  { label: '异常', value: 'ERROR', elTagType: 'danger' },
]

/**
 * 从接口返回的任务行推断运行状态
 * 优先取显式 runStatus 字段, 回退到 lastRun.status 与 status (上线/下线) 组合推断
 * @param {Object} row 列表行或详情数据
 * @returns {String} 运行状态值: RUNNING | PAUSED | STOPPED | NEVER_STARTED | ERROR
 */
export function getRunStatus(row = {}) {
  if (!row) return 'NEVER_STARTED'
  const explicit = row.runStatus || row.run_status
  if (explicit) return explicit
  const lastRun = row.lastRun || row.last_run
  const lastStatus = lastRun?.status || lastRun?.currentStatus
  if (lastStatus) {
    const upper = String(lastStatus).toUpperCase()
    if (['RUNNING', 'PAUSED', 'STOPPED', 'ERROR'].includes(upper)) return upper
  }
  // 未上线或无运行记录
  if (String(row.status) !== '1') return 'STOPPED'
  return 'NEVER_STARTED'
}

export const WAREHOUSE_SINK_IDS = ['doris', 'starrocks']
export { WAREHOUSE_WRITE_MODES }

export const APPEND_CAPTURE_EVENTS_TIP = '追加写入时，请在「输入配置 → 捕获变更 → 变更事件」中仅勾选「监听新增」。'

export function hasUpdateOrDelete(events) {
  return Array.isArray(events) && (events.includes('UPDATE') || events.includes('DELETE'))
}

export function requiresInsertOnlyCapture(connectorType, form, newTask = false) {
  if (form.write_mode !== 'insert') return false
  return connectorType === 'Jdbc' ||
      (['Doris', 'StarRocks'].includes(connectorType) && (newTask || form.write_mode_selected === true))
}

export function validateRealtimeWarehouseWriteMode(type, form, { captureEvents, mappedFieldNames } = {}) {
  const mode = form.write_mode
  if (!WAREHOUSE_WRITE_MODES.some(({ value }) => value === mode)) throw new Error('请选择写入方式')
  const isDoris = type === 'Doris'
  const isNew = form.target_table_mode === 'new'
  const changes = hasUpdateOrDelete(captureEvents)

  // 兼容历史任务中由来源事件推导的追加写入配置。
  if (mode === 'insert' && form.write_mode_selected !== true) return
  if (mode === 'insert') {
    if (changes) throw new Error(APPEND_CAPTURE_EVENTS_TIP)
    return
  }
  if (mode === 'overwrite' && !changes) return
  const expectedModel = isDoris ? 'UNIQUE KEY' : 'PRIMARY KEY'
  const createModel = isDoris ? 'unique' : 'primary'
  if (isNew ? form.target_table_model !== createModel : form.existing_target_model !== expectedModel) {
    throw new Error(`${type} 同步更新或删除需要 ${expectedModel} 目标表，请检查目标表模型`)
  }
  const keys = isNew ? (isDoris ? getDorisCreateKeys(form) : [form.key_field].filter(Boolean)) : form.existing_target_keys
  if (!keys?.length) throw new Error(`${type} 同步更新或删除需要目标键字段，请检查目标表配置`)
  if (mappedFieldNames) {
    const mapped = new Set(mappedFieldNames)
    const missing = keys.filter((key) => !mapped.has(key))
    if (missing.length) throw new Error(`${type} 同步更新或删除需要映射全部目标键字段，缺少：${missing.join('、')}`)
  }
}

export function getRealtimeWarehouseWriteModeTip(type, mode) {
  if (mode === 'overwrite') {
    return '覆盖写入会清空目标表，来源未读取的历史数据也会被清除。重新启动任务时可能再次清空。'
  }
  if (mode === 'upsert') {
    return type === 'Doris'
      ? '适用于唯一键模型，按完整唯一键整行更新或插入。'
      : '仅适用于主键模型，按目标表主键匹配更新或插入。'
  }
  return APPEND_CAPTURE_EVENTS_TIP + (type === 'Doris'
      ? '明细表保留同键记录，唯一键表可能覆盖同键旧记录。'
      : '目标表可能合并同键记录。')
}

// Doris 自动建表的表模型: 实时更新/删除只支持唯一键模型, 明细模型仅适合追加写入
export const DORIS_TABLE_MODEL_OPTIONS = [
  { label: '唯一键模型（Unique Key）', value: 'unique' },
  { label: '明细模型（Duplicate Key）', value: 'duplicate' },
]

// StarRocks 自动建表的表模型: 实时 UPDATE / DELETE 传播只支持主键模型
export const STARROCKS_TABLE_MODEL_OPTIONS = STARROCKS_CREATE_MODELS.map(({ label, value }) => ({ label, value: value.toLowerCase() }))

// 写入缓存大小按 MB 配置, 0.25 MB 为最小粒度
export const DORIS_BUFFER_SIZE_MIN = 0.25
export const DORIS_BUFFER_SIZE_MAX = 2048
export const DORIS_BUFFER_SIZE_STEP = 0.25

const ADVANCED_OPTIONS = {
  Doris: [
    { name: 'sink.check-interval', description: '写入异常检测间隔（毫秒）' },
    { name: 'case_sensitive', description: '保留字段名大小写', boolean: true },
    { name: 'needs_unsupported_type_casting', description: '非常规类型转换，可能损失精度', boolean: true },
    { name: 'doris.config.strict_mode', description: 'Stream Load 严格模式', boolean: true, extension: 'strict_mode', optional: true },
  ],
  StarRocks: [
    { name: 'retry_backoff_multiplier_ms', description: '失败重试时的退避时间乘数（毫秒）' },
    { name: 'max_retry_backoff_ms', description: '重试时允许的最长退避时间（毫秒）' },
  ],
}

/**
 * 返回普通配置默认值。
 * @param {string} type 连接器类型。
 * @returns {Object} 默认值。
 */
export function getWarehouseDefaults(type) {
  return {
    target_table_mode: 'existing',
    write_mode: 'upsert',
    batch_size: 1024,
    ...(type === 'Doris'
      ? {
          retry_times: 3,
          enable_delete: false,
          // 自动建表参数: 表模型/键字段/分桶/副本由平台在首次启动前建表时使用
          target_table_model: 'unique',
          key_field: '',
          bucket_num: 8,
          replica_num: DORIS_CREATE_DEFAULTS.create_table_replicas,
          // 写入缓存: 默认 0.25 MB(256 KiB) 与 3 个缓存
          buffer_size: DORIS_BUFFER_SIZE_MIN,
          buffer_count: 3,
        }
      : {
          retry_times: 3,
          // 自动建表参数: 表模型/键字段/分桶/副本由平台在首次启动前建表时使用
          target_table_model: STARROCKS_CREATE_DEFAULTS.create_table_model.toLowerCase(),
          key_field: '',
          bucket_num: STARROCKS_CREATE_DEFAULTS.create_table_buckets,
          replica_num: STARROCKS_CREATE_DEFAULTS.create_table_replicas,
          // 写入缓存大小按 MiB 配置, 导入请求超时按秒配置
          buffer_size: 5,
          http_socket_timeout: 180,
          // 旧草稿直接存批次字节数, 仅作 buffer_size 缺失时的兜底
          batch_max_bytes: 5242880,
        }),
    flush_interval: null,
  }
}

/**
 * 获取当前配置可用的高级参数。
 * @param {string} type 连接器类型。
 * @returns {Object[]} 参数定义。
 */
export function getWarehouseAdvancedOptions(type) {
  return ADVANCED_OPTIONS[type]
}

/**
 * 展示已存高级参数和空值预置行。
 * @param {string} type 连接器类型。
 * @param {Object} config 输出业务配置。
 * @returns {Object[]} 表格行。
 */
export function getWarehouseAdvancedRows(type, config) {
  const options = getWarehouseAdvancedOptions(type)
  const aliases = { stream_load_buffer_size: 'sink.buffer-size', 'sink.label_prefix': '', 'sink.max_retries': '' }
  const rows = (config.advancedConfig || []).map((row) => ({
    ...row,
    name: type === 'Doris' && Object.hasOwn(aliases, row.name) ? aliases[row.name] : row.name,
  })).filter(({ name }) => options.some((option) => option.name === name) || !name && config.warehouseAdvancedInitialized)
  if (config.warehouseAdvancedInitialized) return rows
  const names = new Set(rows.map(({ name }) => name))
  return [...rows, ...options.filter(({ name, optional }) => !optional && !names.has(name))
    .map(({ name, description }) => ({ name, description, value: '' }))]
}
