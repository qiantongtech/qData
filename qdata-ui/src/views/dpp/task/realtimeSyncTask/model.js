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

// 离线同步任务的前端业务结构与跨页面共用的展示口径: 外层结构统一, 端点内部 config 按数据源各自不同

// 同步方式页签图标: 设计切图原色(离线红盾/实时绿盾), 经 Vite 以 URL 引入后用 img 渲染
import offlineTabIcon from '@/assets/modules/dpp/icons/task/offline.svg'
import realtimeTabIcon from '@/assets/modules/dpp/icons/task/realtime.svg'

// 公共口径收口到上级 task/utils/model.js, 这里转出口保持页面引用路径不变
import { buildEmptyTask, createEndpoint } from '@/utils/dpp/task/model.js'
import { DORIS_CREATE_DEFAULTS } from '@/utils/dpp/task/dorisCreateTemplate.js'
import { STARROCKS_CREATE_DEFAULTS } from '@/utils/dpp/task/starrocksCreateTemplate.js'
// 目标表模型选项复用系统实时整库的建表模型定义(唯一键模型/明细模型), 保持跨页面口径一致
import { DORIS_TABLE_MODEL_OPTIONS } from '../realtimeIntegration/model.js'

export {
  EXECUTION_MODE_OPTIONS,
  SCHEDULE_MODE_OPTIONS,
  ENABLE_OPTIONS,
  YES_NO_OPTIONS,
  PARAM_TYPE_OPTIONS,
  PARAM_TYPE_PREFIX,
  withUnit,
  toYesNo,
  limitText,
  createEndpoint,
} from '@/utils/dpp/task/model.js'

// 运行管理默认值: 新建与详情缺字段时按此兜底, -1 表示不限制
export const DEFAULT_RUN_CONFIG = {
  parallelism: 4,
  sourceParallelism: 1,
  sinkParallelism: 1,
  tableFailStrategy: 'stop',
  failRetryTimes: 0,
  failRetryInterval: 1,
  cpuQuota: -1,
  maxMemory: -1,
  delayExecTime: -1,
}

// 写入方式展示口径: 列表、详情头部、实例列表共用同一份标签定义
export const WRITE_MODE_OPTIONS = [
  { label: '追加写入', value: 'insert', elTagType: 'success' },
  { label: '追加写入', value: 'append', elTagType: 'success' },
  { label: '覆盖写入', value: 'overwrite', elTagType: 'primary' },
  { label: '更新写入', value: 'upsert', elTagType: 'warning' },
  { label: '自定义 SQL', value: 'custom_sql', elTagType: 'info' },
  { label: '自定义处理', value: 'custom_processing', elTagType: 'info' },
  { label: '有数据时报错', value: 'error_when_exists', elTagType: 'warning' },
]

// 数仓类目标端用 write_mode, 文件类目标端用 write_pattern
export function getWriteMode(endpoint) {
  const config = endpoint?.config || {}
  if (config.sql_mode === 'custom') return 'custom_sql'
  if (config.data_save_mode === 'DROP_DATA') return 'overwrite'
  if (config.data_save_mode === 'CUSTOM_PROCESSING') return 'custom_processing'
  if (config.data_save_mode === 'ERROR_WHEN_DATA_EXISTS') return 'error_when_exists'
  if (typeof config.enable_upsert === 'boolean') return config.enable_upsert ? 'upsert' : 'insert'
  return config.write_mode || config.write_pattern || ''
}

// 同步方式页签: value 沿用后端处理类型口径 (1 流处理 2 批处理), 列表按 processType 过滤
export const SYNC_MODE_TABS = [
  { label: '离线同步', value: '2', icon: offlineTabIcon },
  { label: '实时同步', value: '1', icon: realtimeTabIcon },
]

// 读取方式: 整库同步的三种取数策略, 列表接口未下发该投影时展示 -
export const READ_MODE_OPTIONS = [
  { label: '全量同步', value: 'FULL', elTagType: 'primary' },
  { label: '全量+增量', value: 'FULL_INCREMENT', elTagType: 'warning' },
  { label: '仅增量', value: 'INCREMENT_ONLY', elTagType: 'success' },
]

// 单任务二次确认口径: 标题、正文、按钮文案逐字对齐原型, 正文不插值
export const TASK_CONFIRM_TEXT = {
  enable: {
    title: '启用任务',
    message: '启用后可手动执行或开启周期调度，确定启用当前任务吗？',
    confirmButtonText: '确认启用',
  },
  disable: {
    title: '停用任务',
    message: '停用后需重新启用才能运行任务，确定停用当前任务吗？',
    confirmButtonText: '确认停用',
  },
  startSchedule: {
    title: '开启调度',
    message: '开启后将按照已配置的调度周期自动执行，确定开启当前任务的周期调度吗？',
    confirmButtonText: '确认开启',
  },
  stopSchedule: {
    title: '停止调度',
    message: '停止后将不再自动触发执行（已运行的实例不受影响），确定停止当前任务的周期调度吗？',
    confirmButtonText: '确认停止',
  },
  runOnce: {
    title: '立即运行',
    message: '确定按照现有配置立即运行一次整库同步吗？',
    confirmButtonText: '确认运行',
  },
  terminate: {
    title: '终止运行',
    message: '终止后系统将立即结束运行且不保证保存同步进度，可能导致部分数据需要重新同步，确定终止当前任务吗？',
    confirmButtonText: '确认终止',
  },
  remove: {
    title: '删除任务',
    message: '删除后任务配置将无法恢复，确定删除当前任务吗？',
    confirmButtonText: '确认删除',
  },
  // 实时同步页签的启动文案, 原型未给文案, 按同一口径补
  start: {
    title: '启动任务',
    message: '启动后将持续同步源端新增与变更的数据，确定启动当前任务吗？',
    confirmButtonText: '确认启动',
  },
}

// 批量二次确认口径: 正文的 {count} 由列表页按实际变更条数替换
export const BATCH_CONFIRM_TEXT = {
  remove: {
    title: '批量删除任务',
    message: '删除后任务配置将无法恢复，确定删除选中的 {count} 个任务吗？',
    confirmButtonText: '确认删除',
  },
}

export const GLOBAL_PARAMS_GUIDE =
  '自定义任务参数，用于在同步过程中进行动态替换，支持固定参数、时间类型参数和ID增量参数。参数可在SQL、过滤条件等配置中使用。'

/**
 * 新建任务的空结构
 * @returns {Object} 任务业务结构
 */
export function createEmptyTask() {
  return buildEmptyTask(DEFAULT_RUN_CONFIG)
}

// ── 实时整库同步 ──

export const DEFAULT_REALTIME_SOURCE_CONFIG = {
  datasourceId: null,
  datasourceName: '',
  database: '',
  readMode: 'initial',
  startPoint: 'latest',
  startTime: '',
  serverId: '',
  syncScope: 'selected',
  selectedTables: [],
  tableOverrides: {},
  splitSize: 8096,
  fetchSize: 1024,
  readRate: '',
  captureEvents: ['INSERT', 'UPDATE', 'DELETE'],
  syncDDL: false,
  ddlEvents: ['add.column', 'drop.column', 'change.column', 'modify.column'],
  advancedConfig: [],
}

export const DEFAULT_REALTIME_SINK_CONFIG = {
  datasourceId: null,
  datasourceName: '',
  targetDatabase: '',
  namingRule: 'same',
  prefix: '',
  suffix: '',
  tableMode: 'existing',
  writeMode: 'upsert',
  batchSize: 1000,
  flushInterval: 0,
  retryTimes: 3,
  advancedConfig: [],
}

export const DEFAULT_REALTIME_RUN_CONFIG = {
  parallelism: 1,
  sourceParallelism: 4,
  sinkParallelism: 4,
  checkpointInterval: 30,
  checkpointTimeout: 180,
  autoRestore: true,
  maxRestoreTimes: 3,
  restoreDelay: 30,
}

export const REALTIME_READ_MODE_OPTIONS = [
  { label: '首次全量 + 增量', value: 'initial' },
  { label: '仅增量', value: 'incremental' },
]

export const INCREMENT_POINT_OPTIONS = [
  { label: '最新位置', value: 'latest' },
  { label: '最早位置', value: 'earliest' },
  { label: '指定时间', value: 'timestamp' },
]

export const DML_EVENT_OPTIONS = [
  { label: '新增', value: 'INSERT' },
  { label: '修改', value: 'UPDATE' },
  { label: '删除', value: 'DELETE' },
]

export const DDL_EVENT_OPTIONS = [
  { label: '新增字段', value: 'add.column' },
  { label: '删除字段', value: 'drop.column' },
  { label: '重命名字段', value: 'change.column' },
  { label: '修改字段类型', value: 'modify.column' },
]

export const TABLE_NAMING_RULE_OPTIONS = [
  { label: '保持来源表名', value: 'same' },
  { label: '添加前缀', value: 'prefix' },
  { label: '添加后缀', value: 'suffix' },
  { label: '添加前缀和后缀', value: 'both' },
]

export const TARGET_TABLE_MODE_OPTIONS = [
  { label: '使用已有表', value: 'existing' },
  { label: '自动创建表', value: 'auto' },
]

export const REALTIME_WRITE_MODE_OPTIONS = [
  { label: '追加写入', value: 'append', disabled: true },
  { label: '覆盖写入', value: 'overwrite', disabled: true },
  { label: '更新写入', value: 'upsert' },
]

export const SYNC_SCOPE_OPTIONS = [
  { label: '全部表', value: 'all' },
  { label: '指定表同步', value: 'selected' },
]

export const CDC_SOURCE_TYPES = [
  'MySql', 'Oracle', 'PostgreSQL', 'SQL_Server', 'DB2', 'openGauss',
]

export const REALTIME_SINK_TYPES = [
  'MySql', 'PostgreSQL', 'Oracle', 'SQL_Server', 'DM8', 'Doris', 'StarRocks',
]

export const DDL_ALLOWED_SOURCES = ['MySql', 'Oracle']

export function isWarehouseSink(datasourceType = '') {
  return ['Doris', 'StarRocks'].includes(datasourceType)
}

export function isDDLAllowed(sourceType = '', sinkType = '') {
  if (sourceType === 'MySql')
    return ['MySql', 'PostgreSQL', 'SQL_Server', 'DM8', 'Doris', 'StarRocks'].includes(sinkType)
  if (sourceType === 'Oracle')
    return ['Oracle', 'MySql'].includes(sinkType)
  return false
}

/**
 * 新建实时整库同步任务的空结构
 * @returns {Object} 实时任务业务结构
 */
export function createRealtimeTask() {
  return {
    id: null,
    catCode: '',
    name: '',
    description: '',
    personCharge: '',
    contactNumber: '',
    processType: '1',
    source: createEndpoint(),
    sink: createEndpoint(),
    runConfig: { ...DEFAULT_REALTIME_RUN_CONFIG },
    sourceTables: [],
  }
}

// ── 离线整库同步 ──

// 输入端默认值: 读取批次 2000 行、并发读取开启、指定表同步、自动发现表默认关闭
export const DEFAULT_OFFLINE_SOURCE_CONFIG = {
  datasourceId: null,
  datasourceName: '',
  datasourceType: '',
  database: '',
  database_scope: null,
  fetchSize: 2000,
  parallelRead: true,
  syncScope: 'selected',
  autoDiscover: false,
  selectedTables: [],
  // 分片字段按表覆盖: 缺省自动识别, 手动指定时存字段名
  tableOverrides: {},
  // 过滤条件按表覆盖: 支持 ${参数} 动态替换
  tableFilters: {},
}

// 输出端默认值: 保持来源名、自动建表、追加写入、批次 1000 行 / 间隔 3 毫秒 / 重试 3 次
export const DEFAULT_OFFLINE_SINK_CONFIG = {
  datasourceId: null,
  datasourceName: '',
  datasourceType: '',
  targetDatabase: '',
  // 「数据库/模式」下拉所选的目标模式。
  targetSchema: '',
  namingRule: 'same',
  prefix: '',
  suffix: '',
  tableStructure: 'auto',
  writeMode: 'append',
  batchSize: 1000,
  batchInterval: 3,
  retryTimes: 3,
  // 目标表逐表覆盖: { 表名: { targetName, model, keyFields, writeMode } }, 缺省跟随全局规则
  sinkTableOverrides: {},
}

// 表名规则: 文案与示例逐字对齐原型, example 为示例小字(表单展示用)
export const OFFLINE_TABLE_NAMING_RULE_OPTIONS = [
  { label: '保持来源表名', value: 'same', },
  { label: '添加前缀', value: 'prefix',  },
  { label: '添加后缀', value: 'suffix',  },
  { label: '添加前缀和后缀', value: 'both',  },
]

// 数仓离线整库「目标表结构」: 原型只开放两项, 删除重建不在本期范围
export const WAREHOUSE_TABLE_STRUCTURE_OPTIONS = [
  { label: '目标表不存在时自动创建', value: 'auto', desc: '按每张表的模型和字段生成建表模板；已有表不改动' },
  { label: '仅使用已有表', value: 'existing', desc: '目标表不存在或结构不兼容时校验不通过' },
]

// 数仓离线整库「已有数据处理」: 原型只开放追加/覆盖, 是否按键合并由目标表模型决定
export const WAREHOUSE_WRITE_MODE_OPTIONS = [
  { label: '保留并追加', value: 'append', desc: '保留现有数据；主键/唯一键模型按键合并，明细模型保留重复行' },
  { label: '清空目标数据后写入', value: 'overwrite', desc: '启动同步前清空本任务涉及的目标表数据' },
]

// 目标表结构策略
export const TABLE_STRUCTURE_OPTIONS = [
  { label: '自动建表(不存在时自动创建)', value: 'auto' },
  { label: '仅使用已有表', value: 'existing' },
  { label: '删除并重建目标表', value: 'recreate' },
]

// 写入方式: 离线整库同步三种均开放
export const OFFLINE_WRITE_MODE_OPTIONS = [
  { label: '追加写入', value: 'append' },
  { label: '更新写入', value: 'upsert' },
  { label: '覆盖写入', value: 'overwrite' },
]

// 目标表模型: 逐表配置弹窗使用, 与系统实时整库 Doris 建表模型(唯一键模型/明细模型)共用同一份选项
export const OFFLINE_SINK_TABLE_MODEL_OPTIONS = DORIS_TABLE_MODEL_OPTIONS

// 可作建表键的字段类型: 逐字对齐原型 issue() 的键类型白名单
export const SINK_KEY_TYPE_PATTERN = /^(BIGINT|INT|SMALLINT|TINYINT|DATE|DATETIME|TIMESTAMP|VARCHAR|CHAR)/i

/**
 * 字段元数据归一化: 来源表字段可能是字符串, 也可能是 name/type 或 engName/columnType 形态。
 * @param {Object|string} field 字段或字段名。
 * @returns {{name: string, type: string, nullable: boolean}} 归一化字段。
 */
export function normalizeSinkField(field) {
  if (typeof field === 'string') return { name: field, type: '', nullable: false }
  return {
    name: field?.name || field?.engName || '',
    type: String(field?.columnType || field?.type || ''),
    length: field?.length ?? field?.columnLength,
    precision: field?.precision ?? field?.columnPrecision ?? field?.columnLength,
    scale: field?.scale ?? field?.columnScale,
    // nullableFlag: '1' 表示必填/非空(与字段接口口径一致)
    nullable:
      field?.nullable ?? (field?.nullableFlag == null ? false : String(field.nullableFlag) !== '1'),
  }
}

export function getDorisDuplicateKeyIssue(field) {
  const type = field.type.trim();
  return /^(FLOAT|DOUBLE|REAL|STRING|TEXT|ARRAY|MAP|STRUCT|JSONB?|VARIANT|BITMAP|HLL|QUANTILE_STATE|AGG_STATE)\b/i.test(type)
    ? "字段类型不支持作为 Doris 排序键"
    : "";
}

/**
 * 明细模型默认排序键: 优先第一个非空且类型可作键的字段, 否则第一个类型可作键的字段。
 * 对齐原型 recommendation() 的兜底口径; 字段结构未加载或均不可用时返回空数组。
 * @param {Array<Object|string>} fields 来源字段列表。
 * @returns {string[]} 排序键字段。
 */
export function pickSinkSortKey(fields = []) {
  const items = (fields || []).map(normalizeSinkField).filter((field) => field.name)
  // 类型未知(未取到字段类型)时不参与判断, 避免误判为不可作键
  const usable = (field) => !field.type || SINK_KEY_TYPE_PATTERN.test(field.type)
  const preferred = items.find((field) => usable(field) && !field.nullable) || items.find(usable)
  return preferred ? [preferred.name] : []
}

/**
 * 目标表模型自动识别: 优先采用来源主键, 没有可靠唯一标识时使用明细模型。
 * 明细模型按原型自动带一个可用排序键, 避免无主键表全部落在「待处理」。
 * 原型中的「非空唯一键」识别因字段接口暂无唯一键标志位, 本期未实现。
 * @param {Object} row 来源表行（含 primaryKeys、fields）。
 * @returns {{model: string, keyFields: string[], reason: string}} 识别结果。
 */
export function recognizeSinkTableModel(row) {
  const pks = (row?.primaryKeys || []).filter(Boolean)
  if (pks.length) return { model: 'unique', keyFields: pks, reason: '检测到来源主键' }
  return {
    model: 'duplicate',
    keyFields: pickSinkSortKey(row?.fields),
    reason: '未发现可靠唯一标识，自动使用明细模型',
  }
}

// 表级失败处理
export const TABLE_FAIL_STRATEGY_OPTIONS = [
  { label: '停止任务', value: 'stop' },
  { label: '继续其他表', value: 'continue' },
]

/**
 * 新建离线整库同步任务的空结构
 * @returns {Object} 离线整库任务业务结构
 */
export function createOfflineSyncTask() {
  return {
    id: null,
    nodeId: null,
    nodeCode: '',
    nodeVersion: 1,
    catCode: '',
    name: '',
    description: '',
    personCharge: '',
    contactNumber: '',
    releaseState: '0',
    executionMode: 'MANUAL',
    schedule: { mode: 'CUSTOM', bindTaskId: null, cronExpression: '' },
    globalParams: [],
    processType: '2',
    source: createEndpoint(),
    sink: createEndpoint(),
    runConfig: { ...DEFAULT_RUN_CONFIG },
    sourceTables: [],
  }
}

export const WAREHOUSE_TYPES = { doris: 'Doris', starrocks: 'StarRocks' }

export function getStarRocksMatchScope(source = {}, sink = {}) {
  return JSON.stringify([source.datasourceId, source.database, sink.datasourceId, sink.targetDatabase]
    .map((value) => String(value ?? '')))
}
export const WAREHOUSE_INT_MAX = 2147483647

// 自动建表分桶和副本的默认值及取值范围
const DEFAULT_WAREHOUSE_BUCKET_COUNT = 8
export const WAREHOUSE_BUCKET_MAX = 4096
export const WAREHOUSE_REPLICA_MAX = 9

// 写入参数取值范围: 逐字对齐原型「写入参数」(批次 1~10000000 行 / 重试 0~100 次 / 缓存 0.01~2047 MB)
export const WAREHOUSE_BATCH_MAX = 10000000
export const WAREHOUSE_RETRY_MAX = 100
export const WAREHOUSE_BUFFER_MIN = 0.01
export const WAREHOUSE_BUFFER_MAX = 2047
export const WAREHOUSE_BYTES_PER_MB = 1024 * 1024

const ADVANCED = {
  doris: {
    source: [
      ['doris.exec.mem.limit', '扫描内存上限（Byte）', 'long'],
      ['doris.request.retries', '请求重试次数', 'nonnegative'],
      ['doris.request.connect.timeout.ms', '连接超时（毫秒）'],
      ['doris.request.read.timeout.ms', '读取超时（毫秒）'],
      ['doris.request.query.timeout.s', '查询超时（秒）'],
      ['doris.deserialize.arrow.async', 'Arrow 异步反序列化', 'boolean'],
    ],
    sink: [
      ['sink.buffer-size', '写入缓冲大小（Byte）'],
      ['sink.buffer-count', '缓冲区数量'],
      ['sink.check-interval', '异常检查间隔（毫秒）'],
      ['case_sensitive', '保持名称大小写', 'boolean'],
      ['needs_unsupported_type_casting', '非常规类型转换', 'boolean'],
      ['doris.config.strict_mode', 'Stream Load 严格模式', 'extension'],
    ],
  },
  starrocks: {
    source: [
      ['scan_connect_timeout_ms', '扫描连接超时（毫秒）'],
      ['scan_query_timeout_sec', '扫描查询超时（秒，-1 为不限制）', 'timeout'],
      ['scan_keep_alive_min', '查询保活时间（分钟）'],
      ['scan_mem_limit', '扫描内存上限（Byte）', 'long'],
      ['max_retries', '扫描重试次数', 'nonnegative'],
    ],
    sink: [
      ['http_socket_timeout_ms', 'HTTP Socket 超时（毫秒）'],
      ['retry_backoff_multiplier_ms', '重试退避倍数（毫秒）'],
      ['max_retry_backoff_ms', '最大重试退避（毫秒）'],
      ['starrocks.config.strict_mode', 'Stream Load 严格模式', 'extension'],
    ],
  },
}

/**
 * 获取数仓离线整库的差异默认值。
 * @param {string} id 连接器 ID。
 * @param {'source'|'sink'} side 端点方向。
 * @returns {Object} 表单默认值。
 */
export function getWarehouseReplicaDefaults(id, side) {
  if (!Object.hasOwn(WAREHOUSE_TYPES, id)) return {}
  // 扫描内存上限: 原型默认 2048 MB, 页面按 MB 展示, 提交时换算为字节
  // StarRocks 不提供自动发现表，默认值不携带该开关（回落到通用默认 false）。
  if (side === 'source') return { fetchSize: 1024, tabletSize: null, tableReadOptions: {}, frozenTables: null, ...(id === 'doris' ? { autoDiscover: true } : {}), ...(id === 'doris' || id === 'starrocks' ? { scanMemLimit: 2048 } : {}) }
  return {
    batchSize: 1024,
    retryTimes: 3,
    bucketCount: DEFAULT_WAREHOUSE_BUCKET_COUNT,
    replicaCount: (id === 'doris' ? DORIS_CREATE_DEFAULTS : STARROCKS_CREATE_DEFAULTS).create_table_replicas,
    bufferMB: id === 'doris' ? 0.25 : 5,
  }
}

/**
 * 读取最终同步表名，全部表保留已确认的快照。
 * @param {Object} form 来源配置。
 * @param {Object[]} tables 当前来源表。
 * @returns {string[]} 去重后的表名。
 */
export function getWarehouseTableNames(form, tables = []) {
  const names = form.syncScope === 'all'
    ? form.frozenTables ?? tables.map(({ tableName }) => tableName)
    : form.selectedTables
  return [...new Set((names || []).filter(Boolean))]
}

/**
 * 获取高级参数预置清单。
 * @param {string} id 连接器 ID。
 * @param {'source'|'sink'} side 端点方向。
 * @param {Object} form 表单。
 * @returns {Object[]} 高级参数行。
 */
export function getWarehouseAdvancedRows(id, side, form) {
  const rows = form.advancedConfig || []
  if (form.warehouseAdvancedInitialized || !ADVANCED[id]) return rows
  const existing = new Set(rows.map(({ name }) => name))
  return [...rows, ...ADVANCED[id][side].filter(([name, , type]) => type !== 'extension' && !existing.has(name))
    .map(([name, description]) => ({ name, description, value: '' }))]
}

/**
 * 检查是否填写可选参数。
 * @param {*} value 表单值。
 * @returns {boolean} 是否非空。
 */
export function hasWarehouseParameterValue(value) {
  return value != null && String(value).trim() !== ''
}

/**
 * 校验整数参数，避免截断大整数。
 * @param {*} value 表单值。
 * @param {string} label 参数名。
 * @param {number} min 最小值。
 * @param {number} max 最大值。
 * @returns {number} 整数。
 * @throws {Error} 类型或取值错误。
 */
export function parseWarehouseInteger(value, label, min = 1, max = WAREHOUSE_INT_MAX) {
  const number = Number(value)
  if (typeof value === 'boolean' || !hasWarehouseParameterValue(value) || !Number.isSafeInteger(number) || number < min || number > max) {
    throw new Error(`${label}须填写 ${min} 至 ${max} 之间的整数`)
  }
  return number
}

/**
 * 校验小数参数（如写入缓存 MB），避免整数校验把 0.25 判为非法。
 * @param {*} value 表单值。
 * @param {string} label 参数名。
 * @param {number} min 最小值。
 * @param {number} max 最大值。
 * @returns {number} 数值。
 * @throws {Error} 类型或取值错误。
 */
export function parseWarehouseDecimal(value, label, min, max) {
  const number = Number(value)
  if (typeof value === 'boolean' || !hasWarehouseParameterValue(value) || !Number.isFinite(number) || number < min || number > max) {
    throw new Error(`${label}须填写 ${min} 至 ${max} 之间的数值`)
  }
  return number
}

/**
 * 补齐输出默认值并转换旧任务的建表和写入配置。
 */
export function normalizeOfflineSinkConfig(id, config) {
  const defaults = { ...DEFAULT_OFFLINE_SINK_CONFIG, ...getWarehouseReplicaDefaults(id, 'sink') }
  if (!Object.hasOwn(WAREHOUSE_TYPES, id)) return { ...defaults, ...config }

  const { bucketMode, replicaMode, batchBytes, ...rest } = config || {}
  const normalized = {
    ...defaults,
    ...rest,
    bucketCount: normalizeWarehouseCount(bucketMode, rest.bucketCount, defaults.bucketCount, WAREHOUSE_BUCKET_MAX),
    replicaCount: normalizeWarehouseCount(replicaMode, rest.replicaCount, defaults.replicaCount, WAREHOUSE_REPLICA_MAX),
  }
  if (id === 'starrocks') {
    if (!hasWarehouseParameterValue(rest.retryTimes)) normalized.retryTimes = defaults.retryTimes
    if (!hasWarehouseParameterValue(rest.bufferMB)) {
      const bytes = Number(batchBytes)
      normalized.bufferMB = Number.isSafeInteger(bytes) && bytes > 0
        ? bytes / WAREHOUSE_BYTES_PER_MB
        : defaults.bufferMB
    }
  }
  return normalized
}

function normalizeWarehouseCount(mode, value, fallback, max) {
  // 新配置的空值可能来自未填写完的草稿，回显后继续由表单校验。
  if (mode === undefined) return value === undefined ? fallback : value
  const number = Number(value)
  return mode === 'manual' && typeof value !== 'boolean' && Number.isInteger(number) && number >= 1 && number <= max
    ? number
    : fallback
}

/** 校验并读取自动建表使用的分桶和副本数量。 */
export function resolveWarehouseBucketParams(form) {
  return {
    buckets: parseWarehouseInteger(form.bucketCount, '分桶数量', 1, WAREHOUSE_BUCKET_MAX),
    replicationNum: parseWarehouseInteger(form.replicaCount, '副本数量', 1, WAREHOUSE_REPLICA_MAX),
  }
}

/**
 * 按连接器白名单转换已填写的高级参数。
 * @param {string} id 连接器 ID。
 * @param {'source'|'sink'} side 端点方向。
 * @param {Object[]} rows 表格配置。
 * @returns {Object} 原生配置。
 * @throws {Error} 参数重复，超出白名单或值不合法。
 */
export function buildWarehouseAdvancedConfig(id, side, rows = []) {
  const options = new Map(ADVANCED[id][side].map(([name, , type]) => [name, type || 'integer']))
  const result = {}
  const seen = new Set()
  for (const row of rows) {
    const name = String(row.name ?? '').trim()
    if (!name && !hasWarehouseParameterValue(row.value)) continue
    const type = options.get(name)
    if (!type) throw new Error(`不支持的高级参数：${name || '未填写名称'}`)
    if (seen.has(name)) throw new Error(`高级参数重复：${name}`)
    seen.add(name)
    if (!hasWarehouseParameterValue(row.value)) continue
    if (type === 'boolean' || type === 'extension') {
      if (!['true', 'false'].includes(String(row.value))) throw new Error(`${name} 须填写 true 或 false`)
      result[name] = type === 'extension' ? String(row.value) : String(row.value) === 'true'
    } else if (type === 'timeout' && String(row.value).trim() === '-1') {
      result[name] = -1
    } else {
      result[name] = parseWarehouseInteger(
        row.value, name, type === 'nonnegative' ? 0 : 1, type === 'long' ? Number.MAX_SAFE_INTEGER : WAREHOUSE_INT_MAX,
      )
    }
  }
  return result
}

/**
 * 计算已确认规则下的目标表名或引擎模板。
 * @param {Object} form 目标配置。
 * @param {string} sourceName 来源表名或占位符。
 * @returns {string} 目标表名。
 */
export function getWarehouseTargetName(form, sourceName) {
  const prefix = ['prefix', 'both'].includes(form.namingRule) ? form.prefix || '' : ''
  const suffix = ['suffix', 'both'].includes(form.namingRule) ? form.suffix || '' : ''
  return `${prefix}${sourceName}${suffix}`
}
