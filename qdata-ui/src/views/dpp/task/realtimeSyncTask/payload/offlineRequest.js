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
 * @file offlineRequest.js
 * @description 整库同步提交与回显。实时向导暂存表单，正式保存按预检结果组装流式节点。
 */
import { buildStreaming, cdcSourceDefaults, cdcSourceSnapshot } from '../connectors/shared/realtime.js'
import { v4 as uuid } from 'uuid'
import { buildSourceSchema } from '../../offlineIntegration/connectors/starrocks/adapter.js'
import { buildStarRocksCreateTemplate } from '@/utils/dpp/task/starrocksCreateTemplate.js'
import {
  getRealtimeReadCapability,
  getWarehouseReplicaDefaults,
  normalizeOfflineSinkConfig,
  getWarehouseTableNames,
  getStarRocksMatchScope,
  WAREHOUSE_TYPES,
  WAREHOUSE_BUCKET_MAX,
  hasWarehouseParameterValue,
  buildWarehouseAdvancedConfig,
  parseWarehouseInteger,
  parseWarehouseDecimal,
  WAREHOUSE_BUFFER_MIN,
  WAREHOUSE_BUFFER_MAX,
  WAREHOUSE_BYTES_PER_MB,
  recognizeSinkTableModel,
  resolveWarehouseBucketParams,
  getWarehouseTargetName,
  createOfflineSyncTask,
  DEFAULT_OFFLINE_SOURCE_CONFIG,
  DEFAULT_RUN_CONFIG,
} from '../model.js'
import { BASIC_FIELDS } from './businessConfig.js'
import { CONNECTOR_CATEGORIES, getConnectorTypeName } from './adapterRegistry.js'
import { validateRunConfig } from './taskParams.js'
import { buildJdbcReplicaSourceConfig, buildJdbcReplicaSinkConfig, isJdbcReplicaConnector, validateRealtimeWrite } from '../connectors/shared/jdbcAdapter.js'

// 业务快照里不进引擎的连接凭证: 由 datasourceId 解析, 不复制账号密码
function stripCredentials(config = {}) {
  const rest = { ...(config || {}) }
  for (const key of ['datasourceConfig', 'password', 'username', 'url', 'rawScript']) delete rest[key]
  return rest
}

/**
 * JSON 字符串或对象统一转对象, 解析失败返回 null
 * @param {*} value 原始值
 * @returns {Object|null} 解析结果
 */
function toObject(value) {
  if (!value) return null
  if (typeof value === 'object') return value
  try {
    const parsed = JSON.parse(value)
    return parsed && typeof parsed === 'object' ? parsed : null
  } catch {
    return null
  }
}

/**
 * 全局参数转引擎 localParams: 仅封装当前值, 名称非空且唯一
 * @param {Array<Object>} params 页面全局参数
 * @returns {Array<Object>} localParams
 * @throws {Error} 参数名缺失或重复
 */
function buildLocalParams(params = []) {
  const names = new Set()
  return params.filter((item) => item.enabled !== false).map((item) => {
    const prop = String(item.name || '').trim()
    if (!prop || names.has(prop)) throw new Error('全局参数名称不能为空或重复')
    names.add(prop)
    return { prop, direct: 'IN', type: item.dataType || 'VARCHAR', value: item.value ?? '' }
  })
}

/**
 * 保存表单值供编辑与详情回显。
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目上下文
 * @returns {Object} 业务快照
 */
export function buildOfflineBusinessSnapshot(task, sourceConfig, sinkConfig, context = {}) {
  const sourceTables = task.sourceTables || []
  const frozen = (Object.hasOwn(WAREHOUSE_TYPES, task.source.connectorId) || Object.hasOwn(WAREHOUSE_TYPES, task.sink.connectorId)) &&
    sourceConfig.syncScope === 'all' && Array.isArray(sourceConfig.frozenTables)
  const rowsByName = new Map(sourceTables.map((row) => [row.tableName, row]))
  const snapshotTables = frozen ? sourceConfig.frozenTables.map((tableName) => rowsByName.get(tableName) || { tableName }) : sourceTables
  return {
    ...BASIC_FIELDS.reduce((acc, field) => {
      acc[field] = task[field]
      return acc
    }, {}),
    processType: task.processType ?? '2',
    executionType: task.executionType,
    remark: task.remark,
    schedule: { ...task.schedule },
    globalParams: (task.globalParams || []).map((item) => ({ ...item })),
    runConfig: { ...task.runConfig },
    source: { connectorId: task.source.connectorId, config: stripCredentials(sourceConfig) },
    sink: { connectorId: task.sink.connectorId, config: stripCredentials(sinkConfig) },
    sourceTables: snapshotTables.map((item) => ({ tableName: item.tableName, tableComment: item.tableComment || '', columnCount: item.columnCount ?? null })),
    projectId: context.projectId,
    projectCode: context.projectCode,
  }
}

export function buildSyncDraft(snapshot) {
  const { source, sink } = snapshot
  const realtime = snapshot.processType === '1'
  return {
    taskType: 'SEATUNNEL',
    type: realtime ? '2' : '1',
    origin: realtime ? '7' : CONNECTOR_CATEGORIES[source.connectorId],
    originDb: source.config.datasourceName || '',
    originType: source.config.datasourceType || getConnectorTypeName(source.connectorId),
    originDesc: source.config.datasourceDesc || '',
    target: CONNECTOR_CATEGORIES[sink.connectorId],
    targetDb: sink.config.datasourceName || '',
    targetType: sink.config.datasourceType || getConnectorTypeName(sink.connectorId),
    targetDesc: sink.config.datasourceDesc || '',
    ...(realtime ? { formState: snapshot } : {}),
  }
}

/**
 * 组装平台任务请求体。
 * @param {Object} task 任务业务结构
 * @param {Object} sourceConfig 输入端有效配置
 * @param {Object} sinkConfig 输出端有效配置
 * @param {Object} context 项目、节点标识
 * @param {Object} options 暂存标记、预检接口与数仓表配置
 * @returns {Promise<Object>} 后端请求体
 * @throws {Error} 运行参数或全局参数无效
 */
export async function buildSyncRequest(task, sourceConfig, sinkConfig, context = {}, options = {}) {
  if (task.processType !== '1') {
    return buildOfflineSyncRequest(task, sourceConfig, sinkConfig, context, options)
  }
  const { localSave, preview } = options
  // 正式保存只使用预检表清单，避免复制页面加载的全部表。
  const snapshot = buildOfflineBusinessSnapshot(
    localSave ? task : { ...task, sourceTables: [] }, cdcSourceSnapshot(sourceConfig), sinkConfig, context,
  )
  snapshot.nodeCode = context.nodeCode ?? task.nodeCode
  snapshot.nodeVersion = context.nodeVersion ?? task.nodeVersion ?? 1
  if (localSave) {
    return buildTaskRequest(task, context, DEFAULT_RUN_CONFIG, snapshot, {
      executionMode: 'STREAMING', localParams: [],
    })
  }
  snapshot.runConfig = validateRunConfig(task.runConfig)
  delete snapshot.sourceTables
  const params = await buildStreaming(snapshot, preview)
  applyExecutionParallelism(params, snapshot.runConfig)
  return buildTaskRequest(task, context, snapshot.runConfig, snapshot, {
    ...params, localParams: buildLocalParams(task.globalParams),
  })
}

function buildOfflineSyncRequest(task, sourceConfig, sinkConfig, context, options) {
  const { localSave = false } = options
  const runConfig = localSave ? DEFAULT_RUN_CONFIG : validateRunConfig(task.runConfig)
  const snapshot = buildOfflineBusinessSnapshot(task, sourceConfig, sinkConfig, context)
  const rows = options.warehouseWriteRows || []
  if (task.sink.connectorId === 'starrocks' && rows.length) {
    snapshot.sink.config.savedTableMatches = {
      scope: getStarRocksMatchScope(sourceConfig, sinkConfig),
      rows: rows.filter(({ model }) => model).map((row) => ({
        sourceTable: row.sourceTable,
        targetTable: row.targetTable,
        model: row.model,
        keyFields: row.keyFields,
        manualKeys: Array.isArray(row.override?.keyFields),
        ...(row.sourceKeyKnown ? { sourceKeys: row.declaredKeys } : {}),
      })),
    }
  }
  // 插件级并行度放在 config 内，由引擎解析。
  const source = { datasourceId: sourceConfig.datasourceId ?? null }
  const sink = { datasourceId: sinkConfig.datasourceId ?? null }
  let executionEndpoints = { source, sink, transforms: [] }
  const sourceExecutionConfig = {
    ...sourceConfig,
    database: sourceConfig.database_scope?.dbName || sourceConfig.database,
  }
  if (!localSave && isJdbcReplicaConnector(task.source.connectorId)) {
    const fixed = Object.hasOwn(WAREHOUSE_TYPES, task.sink.connectorId)
    const tables = fixed ? getWarehouseTableNames(sourceConfig, task.sourceTables).map((tableName) => ({ tableName })) : task.sourceTables
    const config = fixed ? { ...sourceExecutionConfig, autoDiscover: false } : sourceExecutionConfig
    Object.assign(source, {
      connectorType: 'Jdbc',
      dataSourceOption: { databases: [sourceExecutionConfig.database] },
      config: buildJdbcReplicaSourceConfig(config, tables, task.source.connectorId),
    })
  }
  if (!localSave && isJdbcReplicaConnector(task.sink.connectorId)) {
    validateRealtimeWrite(sinkConfig, sourceConfig)
    Object.assign(sink, { connectorType: 'Jdbc', config: buildJdbcReplicaSinkConfig(sinkConfig, task.sink.connectorId) })
  }
  if (!localSave && Object.hasOwn(WAREHOUSE_TYPES, task.source.connectorId)) {
    Object.assign(source, buildWarehouseReplicaSource(task.source.connectorId, sourceExecutionConfig, task.sourceTables, options.sourceSchemas))
  }
  if (!localSave && Object.hasOwn(WAREHOUSE_TYPES, task.sink.connectorId)) {
    const connectorId = task.sink.connectorId
    const tables = getWarehouseTableNames(sourceConfig, task.sourceTables)
    const taskId = task.id ?? context.nodeCode
    const rowsByName = new Map(rows.map((row) => [row.sourceTable, row]))
    if (!tables.length || rowsByName.size !== tables.length || tables.some((name) => !rowsByName.has(name))) {
      throw new Error('目标表清单与来源表不一致，请返回目标配置检查')
    }
    const groups = groupWarehouseWrites(
      connectorId, tables.map((name) => rowsByName.get(name)), sinkConfig, sourceConfig.datasourceType,
    )
    const buildSink = (group, branch) => buildWarehouseReplicaSink(
      connectorId, sinkConfig, tables, taskId, task.sourceTables, group, branch,
    )
    if (groups.length === 1) {
      Object.assign(sink, buildSink(groups[0]))
    } else {
      const reuseExistingOnly = sinkConfig.tableStructure === 'existing'
      if (groups.some(({ model, rows }) => model && model !== 'duplicate' &&
        rows.some((row) => !row.hasSourceKey && row.sourceKeyKnown === false))) {
        throw new Error('来源表主键识别未完成，请确认来源表信息后重试')
      }
      // StarRocks 读取参数中的 database 不会出现在此处用于过滤的 CatalogTable 库名中。
      const filterDatabase = ['mysql', 'oceanbase', 'saphana', 'doris'].includes(task.source.connectorId)
        ? sourceExecutionConfig.database
        : ''
      executionEndpoints = buildWarehouseWriteDag(source, tables, groups, buildSink, {
        database: filterDatabase, reuseExistingOnly,
      })
    }
  }

  if (!localSave) applyExecutionParallelism(executionEndpoints, runConfig)

  return buildTaskRequest(task, context, runConfig, snapshot, {
    executionMode: 'BATCH',
    env: {
      parallelism: runConfig.parallelism,
      'job.name': task.name,
      ...(runConfig.tableFailStrategy === 'continue'
        ? { multi_table: { failure_policy: 'CONTINUE_OTHER_TABLES' } } : {}),
    },
    ...executionEndpoints,
    localParams: localSave ? [] : buildLocalParams(task.globalParams),
  })
}

function buildTaskRequest(task, context, runConfig, snapshot, params) {
  const code = String(context.nodeCode ?? task.nodeCode ?? 'preview-node')
  const version = context.nodeVersion ?? task.nodeVersion ?? 1
  const node = {
    id: context.nodeId ?? task.nodeId ?? null,
    version,
    taskType: 'SEATUNNEL',
    componentType: 'ALL_DB_SYNC',
    name: task.name,
    code,
    taskParams: { ...params, businessConfig: snapshot },
    failRetryTimes: runConfig.failRetryTimes,
    failRetryInterval: runConfig.failRetryInterval,
    cpuQuota: runConfig.cpuQuota,
    memoryMax: runConfig.maxMemory,
    delayTime: runConfig.delayExecTime,
  }

  const runMode = task.executionMode === 'CRON' ? '1' : '2'
  return {
    ...(task.id != null ? { id: task.id } : {}),
    catCode: task.catCode,
    executionType: task.executionType || 'SERIAL_DISCARD',
    type: '5',
    name: task.name,
    projectId: context.projectId ?? null,
    projectCode: context.projectCode ?? null,
    personCharge: task.personCharge,
    contactNumber: task.contactNumber,
    releaseState: task.releaseState,
    description: task.description,
    remark: task.remark ?? null,
    runMode,
    crontab: runMode === '1' ? task.schedule?.cronExpression || '' : '',
    locations: [{ taskCode: code, x: 0, y: 0 }],
    taskRelationJson: JSON.stringify([{ name: '', preTaskCode: 0, preTaskVersion: 0, postTaskCode: code, postTaskVersion: version, conditionType: 'NONE', conditionParams: {} }]),
    draftJson: JSON.stringify(buildSyncDraft(snapshot)),
    taskDefinitionList: JSON.stringify([node]),
  }
}

/** Source 独立设置读取并行度；Zeta Sink 继承上游，使用透传节点调整写入并行度。 */
export function applyExecutionParallelism(endpoints, runConfig) {
  const { sourceParallelism, sinkParallelism } = runConfig
  if (endpoints.nodes) {
    endpoints.nodes.forEach((node) => {
      if (node.type === 'SOURCE') node.config = { ...node.config, parallelism: sourceParallelism }
      // 当前分支拓扑的最后一个转换是 TableFilter，直接复用，避免增加节点。
      if (node.type === 'TRANSFORM' && endpoints.edges.some((edge) => edge.sourceNodeId === node.id &&
        endpoints.nodes.some((target) => target.id === edge.targetNodeId && target.type === 'SINK'))) {
        node.config = { ...node.config, parallelism: sinkParallelism }
      }
    })
    return
  }
  endpoints.source.config = { ...endpoints.source.config, parallelism: sourceParallelism }
  if (sourceParallelism !== sinkParallelism) {
    endpoints.transforms.push({
      connectorType: 'TableFilter',
      config: { table_pattern: '.*', parallelism: sinkParallelism },
    })
  }
}

/**
 * 读取节点业务配置、历史快照或尚未生成节点的离线整库基础草稿。
 * @param {Object} data 详情接口 data
 * @returns {Object|null} 业务快照, 附带节点标识
 */
export function readSyncBusinessDetail(data = {}) {
  const draft = toObject(data.draftJson)
  const definitions = toObject(data.taskDefinitionList)
  const nodes = Array.isArray(definitions) ? definitions : []
  const node = nodes.find((item) => item?.componentType === 'ALL_DB_SYNC') || nodes[0]
  const businessConfig = toObject(node?.taskParams)?.businessConfig ?? toObject(node?.parameters)?.businessConfig
  const snapshot = [toObject(draft?.formState), draft, toObject(businessConfig), data]
    .find((item) => item?.source?.connectorId) || (!node ? readOfflineDraftSummary(data, draft) : null)
  if (!snapshot) return null

  return {
    ...snapshot,
    processType: draft?.type === '2' ? '1' : draft?.type === '1' ? '2' : snapshot.processType,
    releaseState: ['0', '1'].includes(String(data.status)) ? String(data.status) : snapshot.releaseState,
    id: data.id ?? snapshot.id,
    nodeId: node?.id ?? data.nodeId ?? snapshot.nodeId,
    nodeCode: node?.code ?? data.nodeCode ?? snapshot.nodeCode,
    nodeVersion: node?.version ?? data.nodeVersion ?? snapshot.nodeVersion,
  }
}

/**
 * 从基础草稿的摘要恢复弹窗已选类型。此时任务还没有保存库表等节点配置。
 * @param {Object} data 任务详情。
 * @param {Object|null} draft 草稿摘要。
 * @returns {Object|null} 初始业务配置。
 */
function readOfflineDraftSummary(data, draft) {
  if (draft?.taskType !== 'SEATUNNEL') return null
  // 后端回存的 draftJson 会剥掉 type 字段, 不能再强依赖 type==='1';
  // 仅显式实时('2')的草稿不走摘要恢复, 其余按 originType/targetType 兜底还原两端类型
  if (draft.type === '2') return null
  if (!draft.originType && !draft.targetType) return null
  const endpoint = (datasourceType) => ({
    connectorId: Object.keys(CONNECTOR_CATEGORIES).find((id) =>
      getConnectorTypeName(id, datasourceType) === datasourceType
    ) || '',
    config: { datasourceType },
  })
  return {
    ...Object.fromEntries(BASIC_FIELDS.map((key) => [key, data[key]])),
    source: endpoint(draft.originType),
    sink: endpoint(draft.targetType),
  }
}

/**
 * 责任人 id 归一: 后端顶层 personCharge 以字符串下发,
 * 而责任人树按数字 userId 严格匹配, 不转换会导致下拉回显空白。
 * @param {*} value 责任人 id
 * @returns {*} 数字 id 或原值
 */
function toUserId(value) {
  if (value === null || value === undefined || value === '') return value
  const num = Number(value)
  return Number.isSafeInteger(num) ? num : value
}

/**
 * 业务快照灌回整库同步任务结构: 只做归一化, 缺字段按默认值兜底。
 * @param {Object} data 业务快照（readSyncBusinessDetail 返回值或本地草稿）
 * @returns {Object} 整库同步任务业务结构
 */
export function parseOfflineTaskDetail(data = {}) {
  const task = createOfflineSyncTask()
  const picked = BASIC_FIELDS.reduce((acc, field) => {
    acc[field] = data[field] ?? task[field]
    return acc
  }, {})
  picked.personCharge = toUserId(picked.personCharge)
  // 详情快照可能未带 connectorId, 按数据源类型兜底还原, 保证向导内按类型展示
  const connectorIdFromType = (datasourceType) => {
    const type = String(datasourceType || "").toLowerCase()
    if (!type) return ""
    if (type === "sqlserver" || type === "sql server" || type === "sql_server") return "sqlserver"
    if (type.startsWith("oracle")) return "oracle"
    return type
  }
  const sourceId =
    data.source?.connectorId || connectorIdFromType(data.source?.config?.datasourceType)
  const sinkId =
    data.sink?.connectorId || connectorIdFromType(data.sink?.config?.datasourceType)
  const sourceConfig = { ...DEFAULT_OFFLINE_SOURCE_CONFIG, ...getWarehouseReplicaDefaults(sourceId, 'source'), ...data.source?.config }
  const cdc = getRealtimeReadCapability(sourceId, sourceConfig.datasourceType)
  // 旧草稿的增量起点可能不受当前来源支持，要求重新选择，避免静默跳过变更。
  if (cdc && sourceConfig.readMode === 'incremental' && !cdc.startPoints.includes(sourceConfig.startPoint)) {
    sourceConfig.startPoint = ''
    sourceConfig.startTime = ''
  }
  if (cdc && !sourceConfig.database_scope && /^[^.]+\.[^.]+$/.test(sourceConfig.database)) {
    const [dbName, schemaName] = sourceConfig.database.split('.')
    sourceConfig.database_scope = { dbName, schemaName }
  }
  return {
    ...task,
    ...picked,
    processType: data.processType ?? task.processType,
    executionType: data.executionType,
    remark: data.remark,
    schedule: { ...task.schedule, ...(data.schedule || {}) },
    globalParams: (data.globalParams || []).map((item) => ({ ...item })),
    runConfig: { ...DEFAULT_RUN_CONFIG, ...(data.runConfig || {}) },
    source: {
      connectorId: sourceId,
      config: cdc ? cdcSourceDefaults(sourceConfig) : sourceConfig,
      fields: [],
    },
    sink: {
      connectorId: sinkId,
      config: normalizeOfflineSinkConfig(sinkId, data.sink?.config),
      fields: [],
    },
    sourceTables: (data.sourceTables || []).map((item) => ({ ...item })),
  }
}

const SCHEMA_MODES = {
  auto: 'CREATE_SCHEMA_WHEN_NOT_EXIST',
  existing: 'ERROR_WHEN_SCHEMA_NOT_EXIST',
  recreate: 'RECREATE_SCHEMA',
}
const DATA_MODES = { append: 'APPEND_DATA', upsert: 'APPEND_DATA', overwrite: 'DROP_DATA' }

/**
 * 解析目标表逐表覆盖项，并按全局写入策略与来源主键识别合并出每张表的有效配置。
 * 表模型口径: 逐表覆盖 > 更新写入主键 > 来源主键识别 > 明细模型; 键字段: 覆盖项 > 识别主键。
 * @param {Object} form 目标配置。
 * @param {string[]} tables 来源表名。
 * @param {Object[]} sourceTables 来源表行（含 primaryKeys）, 缺省按明细模型处理。
 * @returns {Object[]} 表名、自定义表名、表模型、键字段、写入方式与是否覆盖。
 */
function resolveSinkTableEntries(form, tables, sourceTables = []) {
  const overrides = form.sinkTableOverrides || {}
  const rowsByName = new Map((sourceTables || []).map((row) => [row?.tableName, row]))
  return tables.map((name) => {
    const override = Object.hasOwn(overrides, name) ? overrides[name] || {} : {}
    const customName = String(override.targetName || '').trim()
    const writeMode = override.writeMode || form.writeMode
    const recognized = recognizeSinkTableModel(rowsByName.get(name))
    const model = override.model || (writeMode === 'upsert' ? 'unique' : recognized.model)
    // 显式写入的键字段(含空数组)优先; 未写入时唯一键取来源主键、明细模型取默认排序键
    const hasOverrideKeys = Array.isArray(override.keyFields)
    const overrideKeys = hasOverrideKeys ? override.keyFields.filter(Boolean) : []
    const keyFields = hasOverrideKeys
      ? overrideKeys
      : model === 'unique' && recognized.model !== 'unique'
        ? []
        : recognized.keyFields
    return {
      name,
      customName,
      writeMode,
      model,
      keyFields,
      overridden: Boolean(customName || override.model || override.writeMode || overrideKeys.length),
    }
  })
}

/**
 * 生成多表 Source 原生配置。
 * @param {string} id 连接器 ID。
 * @param {Object} form 来源业务配置。
 * @param {Object[]} tables 来源表清单。
 * @param {Object} schemas 按表查询的 StarRocks 字段。
 * @returns {Object} SeaTunnel Source。
 */
export function buildWarehouseReplicaSource(id, form, tables, schemas = {}) {
  const database = form.database
  const names = getWarehouseTableNames(form, tables)
  if (!form.datasourceId || !database || !names.length) throw new Error('请选择来源数据源、数据库和同步表')

  const batchSize = parseWarehouseInteger(form.fetchSize, '读取批次大小')
  const tabletSize = hasWarehouseParameterValue(form.tabletSize) ? parseWarehouseInteger(form.tabletSize, 'Tablet 分片大小') : null
  const config = buildWarehouseAdvancedConfig(id, 'source', form.advancedConfig)
  const isDoris = id === 'doris'
  // 扫描内存上限: 页面按 MB 展示, 提交时换算为字节覆盖高级参数取值
  if (hasWarehouseParameterValue(form.scanMemLimit)) {
    const memLimit = parseWarehouseInteger(form.scanMemLimit, '扫描内存上限') * 1024 * 1024
    if (isDoris) config['doris.exec.mem.limit'] = memLimit
    else config.scan_mem_limit = memLimit
  }
  if (!isDoris) {
    config.database = database
    config.scan_batch_rows = batchSize
    if (tabletSize != null) config.request_tablet_size = tabletSize
  }
  config.table_list = names.map((table) => {
    const filter = String(Object.hasOwn(form.tableFilters || {}, table) ? form.tableFilters[table] : '').trim()
    if (!isDoris) {
      if (!Object.hasOwn(schemas, table)) throw new Error(`未获取 StarRocks 表 ${table} 的字段结构`)
      const { fields, primaryKey } = buildSourceSchema(schemas[table], [])
      // schema.fields 默认将列标记为可空。显式传递主键列的非空约束，供 Sink 自动建表使用。
      const primaryKeyColumns = new Set(primaryKey?.columnNames)
      const schema = primaryKey ? {
        columns: Object.entries(fields).map(([name, type]) => ({ name, type, nullable: !primaryKeyColumns.has(name) })),
        primaryKey,
      } : { fields }
      return { table, schema, ...(filter ? { scan_filter: filter } : {}) }
    }
    const values = Object.hasOwn(form.tableReadOptions || {}, table) ? form.tableReadOptions[table] : {}
    const entry = {
      database,
      table,
      'doris.batch.size': hasWarehouseParameterValue(values.fetchSize) ? parseWarehouseInteger(values.fetchSize, `${table} 读取批次大小`) : batchSize,
    }
    const split = hasWarehouseParameterValue(values.tabletSize) ? parseWarehouseInteger(values.tabletSize, `${table} Tablet 分片大小`) : tabletSize
    if (split != null) entry['doris.request.tablet.size'] = split
    // 表级分片字段: 手动指定时输出 partition_column, 缺省由连接器自动识别
    const splitColumn = String(Object.hasOwn(form.tableOverrides || {}, table) ? form.tableOverrides[table] : '').trim()
    if (splitColumn) entry.partition_column = splitColumn
    if (filter) entry['doris.filter.query'] = filter
    return entry
  })
  return { connectorType: WAREHOUSE_TYPES[id], datasourceId: form.datasourceId, config }
}

/**
 * 校验本期整库写入组合和目标命名。
 * @param {Object} form 目标配置。
 * @param {string[]} tables 当前同步表名。
 * @param {Object[]} sourceTables 来源表行（含 primaryKeys）, 用于模型识别。
 * @throws {Error} 写入组合无效或表名冲突。
 */
export function validateWarehouseTarget(form, tables, sourceTables = []) {
  if (!Object.hasOwn(SCHEMA_MODES, form.tableStructure) || !Object.hasOwn(DATA_MODES, form.writeMode)) {
    throw new Error('请选择有效的目标表结构和写入方式')
  }
  if (!['same', 'prefix', 'suffix', 'both'].includes(form.namingRule)) throw new Error('请选择目标表命名规则')
  if (form.tableStructure === 'recreate' && form.writeMode !== 'append') throw new Error('删除并重建目标表仅支持追加写入')
  if (form.writeMode === 'upsert' && form.tableStructure !== 'existing') throw new Error('更新写入需选择仅使用已有表')
  for (const [rules, value] of [[['prefix', 'both'], form.prefix], [['suffix', 'both'], form.suffix]]) {
    if (rules.includes(form.namingRule) && !/^[a-z0-9_]{1,32}$/i.test(value || '')) throw new Error('请填写有效的表名前缀或后缀')
  }
  // 逐表覆盖项: 单表写入方式与建表策略组合校验, 自定义表名参与重名与合法性检查
  const entries = resolveSinkTableEntries(form, tables, sourceTables)
  for (const entry of entries) {
    if (form.tableStructure === 'recreate' && entry.writeMode !== 'append') {
      throw new Error(`表 ${entry.name}：删除并重建目标表仅支持追加写入`)
    }
    if (entry.writeMode === 'upsert' && form.tableStructure !== 'existing') {
      throw new Error(`表 ${entry.name}：更新写入需选择仅使用已有表`)
    }
    if (entry.overridden && (entry.model === 'unique' || entry.writeMode === 'upsert') && !entry.keyFields.length) {
      throw new Error(`表 ${entry.name}：唯一键模型/更新写入需填写键字段`)
    }
  }
  const names = entries.map((entry) => entry.customName || getWarehouseTargetName(form, entry.name))
  const invalid = names.find((name) => !/^[\p{L}\p{N}_]{1,64}$/u.test(name))
  // if (invalid) throw new Error(`目标表名不合法：${invalid}`)
  if (new Set(names.map((name) => name.toLowerCase())).size !== names.length) throw new Error('命名规则生成了重复的目标表名')
}

/**
 * 生成自动建表模板（SeaTunnel save_mode_create_template, 运行时按上游 schema 填充占位符）。
 * 未分组时用于表单校验。实际提交按清单中的表模型分组生成模板。
 * @param {string} id 目标连接器 ID。
 * @param {Object} form 目标配置。
 * @param {string[]} tables 来源表名。
 * @returns {string|null} 建表模板, 非自动建表返回 null。
 */
function buildWarehouseCreateTemplate(id, form, tables, sourceTables) {
  if (form.tableStructure !== 'auto') return null
  const entries = resolveSinkTableEntries(form, tables, sourceTables)
  if (!entries.length || entries.some((entry) => entry.model !== 'unique')) {
    return buildWarehouseDuplicateTemplate(id, form)
  }
  const { buckets, replicationNum } = resolveWarehouseBucketParams(form)
  return [
    'CREATE TABLE IF NOT EXISTS `${database}`.`${table_name}` (',
    '  ${rowtype_primary_key},\n  ${rowtype_fields}',
    ') ENGINE=OLAP',
    '  UNIQUE KEY (${rowtype_primary_key})',
    `  DISTRIBUTED BY HASH (\${rowtype_primary_key}) BUCKETS ${buckets}`,
    `PROPERTIES ("replication_num" = "${replicationNum}")`,
  ].join('\n')
}

/**
 * 生成目标库固定、按来源表名路由的数仓 Sink。
 * @param {string} id 连接器 ID。
 * @param {Object} form 输出配置。
 * @param {string[]} tables 来源表名。
 * @param {string|number} taskId 平台任务 ID。
 * @param {Object[]} sourceTables 来源表行（含 primaryKeys）, 用于表模型识别。
 * @returns {Object} SeaTunnel Sink。
 */
export function buildWarehouseReplicaSink(id, form, tables, taskId, sourceTables = [], group, branch) {
  if (!form.datasourceId || !form.targetDatabase) throw new Error('请选择目标数据源和目标数据库')
  validateWarehouseTarget(form, tables, sourceTables)
  // 自动建表时生成建表模板并校验分桶和副本数量
  const createTemplate = group
    ? group.createTemplate
    : buildWarehouseCreateTemplate(id, form, tables, sourceTables)
  const isDoris = id === 'doris'
  const labelPrefix = taskId == null ? '' : `qdata_replica_${taskId}${branch == null ? '' : `_${branch}`}`
  const writeMode = group?.writeMode ?? form.writeMode
  const config = {
    ...buildWarehouseAdvancedConfig(id, 'sink', form.advancedConfig),
    table: group?.targetName || getWarehouseTargetName(form, '${table_name}'),
    schema_save_mode: SCHEMA_MODES[group && !group.model ? 'existing' : form.tableStructure],
    data_save_mode: DATA_MODES[writeMode],
    [isDoris ? 'doris.batch.size' : 'batch_max_rows']: parseWarehouseInteger(form.batchSize, '写入批次大小'),
  }
  if (createTemplate != null) config.save_mode_create_template = createTemplate
  if (hasWarehouseParameterValue(form.retryTimes)) {
    config[isDoris ? 'sink.max-retries' : 'max_retries'] = parseWarehouseInteger(form.retryTimes, '批次失败重试次数', 0)
  }
  if (!isDoris || hasWarehouseParameterValue(form.bufferMB)) {
    const bufferMB = parseWarehouseDecimal(form.bufferMB, '写入缓存大小', WAREHOUSE_BUFFER_MIN, WAREHOUSE_BUFFER_MAX)
    config[isDoris ? 'sink.buffer-size' : 'batch_max_bytes'] = Math.round(bufferMB * WAREHOUSE_BYTES_PER_MB)
  }
  if (isDoris) {
    if (labelPrefix) config['sink.label-prefix'] = labelPrefix
    config['sink.enable-2pc'] = false
    config['sink.enable-delete'] = false
    config['doris.config'] = { format: 'json', read_json_by_line: 'true' }
    if (hasWarehouseParameterValue(form.writerReplicas)) config.multi_table_sink_replica = parseWarehouseInteger(form.writerReplicas, '多表写入器副本数')
  } else {
    if (labelPrefix) config.labelPrefix = labelPrefix
    config.enable_upsert_delete = writeMode === 'upsert'
    config['starrocks.config'] = { format: 'JSON', strip_outer_array: 'true' }
  }
  const streamLoadKey = `${id}.config`
  const strictModeKey = `${streamLoadKey}.strict_mode`
  if (Object.hasOwn(config, strictModeKey)) {
    config[streamLoadKey].strict_mode = config[strictModeKey]
    delete config[strictModeKey]
  }
  return { connectorType: WAREHOUSE_TYPES[id], datasourceId: form.datasourceId, dataSourceOption: { databases: [form.targetDatabase] }, config }
}

function groupWarehouseWrites(connectorId, rows, form, sourceDatasourceType) {
  const groups = new Map()
  const isStarRocks = connectorId === 'starrocks'
  const models = isStarRocks ? ['primary', 'duplicate', 'unique'] : ['unique', 'duplicate']
  for (const row of rows) {
    const reuse = form.tableStructure === 'existing' || (form.tableStructure === 'auto' && row.knownExist)
    const model = reuse ? null : row.model
    const requiresKeys = !reuse && model !== 'duplicate'
    const keys = reuse ? [] : row.keyFields
    if (!reuse && (!models.includes(model) || (requiresKeys && !keys.length) || new Set(keys).size !== keys.length)) {
      throw new Error(`表 ${row.sourceTable}：请指定有效的目标表模型和键字段`)
    }
    const sourcePrimaryKey = !isStarRocks && model === 'unique' && keys.length === row.declaredKeys.length &&
      keys.every((key, index) => key === row.declaredKeys[index])
    const explicitKeys = sourcePrimaryKey ? [] : keys
    const keyOnly = keys.length > 0 && Number(row.fieldCount) === keys.length
    const targetName = row.targetTable === row.ruleTargetTable ? null : row.targetTable
    const templateOptions = { model, sourcePrimaryKey, keys: explicitKeys, keyOnly }
    let createTemplate
    try {
      if (model === 'duplicate' && !keys.length) {
        createTemplate = buildWarehouseDuplicateTemplate(connectorId, form)
      } else {
        createTemplate = isStarRocks
          ? buildStarRocksGroupTemplate(templateOptions, form, row.fields, sourceDatasourceType)
          : buildDorisGroupTemplate(templateOptions, form)
      }
    } catch (error) {
      throw new Error(`表 ${row.sourceTable}：${error.message}`)
    }
    const groupKey = JSON.stringify([row.writeMode, model, targetName, createTemplate])
    if (!groups.has(groupKey)) {
      groups.set(groupKey, { model, createTemplate, targetName, writeMode: row.writeMode, rows: [] })
    }
    groups.get(groupKey).rows.push(row)
  }
  return [...groups.values()]
}

function buildWarehouseDuplicateTemplate(connectorId, form) {
  const { buckets, replicationNum } = resolveWarehouseBucketParams(form)
  const properties = [`"replication_num" = "${replicationNum}"`]
  if (connectorId === 'doris') properties.push('"enable_duplicate_without_keys_by_default" = "true"')
  return [
    'CREATE TABLE IF NOT EXISTS `${database}`.`${table}` (',
    '  ${rowtype_fields}',
    ') ENGINE=OLAP',
    `DISTRIBUTED BY RANDOM BUCKETS ${buckets}`,
    `PROPERTIES (${properties.join(', ')})`,
  ].join('\n')
}

function buildStarRocksGroupTemplate(group, form, fields = [], sourceDatasourceType) {
  if (!group.model) return null
  const { buckets, replicationNum } = resolveWarehouseBucketParams(form)
  // 显式映射键列，避免上游的 DECIMAL 列定义直接进入 StarRocks 主键。
  return buildStarRocksCreateTemplate({
    create_table_model: group.model.toUpperCase(),
    create_table_key_columns: group.keys,
    create_table_buckets: buckets,
    create_table_replicas: replicationNum,
  }, fields, {
    bucketMax: WAREHOUSE_BUCKET_MAX,
    allowNullableSourcePrimaryKey: true,
    requireKnownPrimaryKeyScale: true,
    // Oracle 11g 未声明小数位的 NUMBER 可能通过字段接口标准化成 DECIMAL。
    assumeBigIntForUnknownPrimaryKeyScale: String(sourceDatasourceType ?? '').trim().toLowerCase() === 'oracle11',
  })
}

function buildDorisGroupTemplate(group, form) {
  if (!group.model) return null
  const { buckets, replicationNum } = resolveWarehouseBucketParams(form)

  const keyList = group.sourcePrimaryKey
    ? '${rowtype_primary_key}'
    : group.keys.map((name) => '`' + name.replaceAll('`', '``') + '`').join(', ')
  const columns = group.keyOnly ? keyList : `${keyList},\n  \${rowtype_fields}`
  return [
    'CREATE TABLE IF NOT EXISTS `${database}`.`${table}` (',
    `  ${columns}`,
    ') ENGINE=OLAP',
    `${group.model.toUpperCase()} KEY (${keyList})`,
    ...(group.sourcePrimaryKey ? ["COMMENT '${comment}'"] : []),
    `DISTRIBUTED BY HASH (${keyList}) BUCKETS ${buckets}`,
    `PROPERTIES ("replication_num" = "${replicationNum}")`,
  ].join('\n')
}

function escapeRegex(value) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

function buildWarehouseWriteDag(source, sourceTableNames, groups, buildSink, { database, reuseExistingOnly }) {
  const sourceTables = source.config?.table_list
  if (sourceTables?.length !== sourceTableNames.length) throw new Error('来源表清单与读取配置不一致，请重新选择同步表')

  const nodes = []
  const edges = []
  let branch = 0
  function addNode(type, endpoint) {
    const id = uuid()
    nodes.push({ ...endpoint, id, type, ...(type === 'SINK' ? {} : { outputName: 'uuid_' + id.replaceAll('-', '_') }) })
    return id
  }
  function connect(sourceNodeId, targetNodeId) {
    edges.push({ id: uuid(), sourceNodeId, targetNodeId })
  }

  function addSource(tableList) {
    return addNode('SOURCE', {
      ...source,
      sceneMode: 'MULTIPLE_TABLE',
      config: { ...source.config, table_list: tableList },
    })
  }

  if (reuseExistingOnly) {
    const tablesByName = new Map(sourceTableNames.map((name, index) => [name, sourceTables[index]]))
    for (const group of groups) {
      // 写入组各自读取指定表，无需通过来源主键分类或再做表名过滤。
      const sourceId = addSource(group.rows.map(({ sourceTable }) => tablesByName.get(sourceTable)))
      const sinkId = addNode('SINK', buildSink(group, ++branch))
      connect(sourceId, sinkId)
    }
    return { schemaVersion: 1, nodes, edges }
  }

  const rowsByName = new Map(groups.flatMap((group) => group.rows.map((row) => [row.sourceTable, row])))
  for (const hasSourceKey of [true, false]) {
    const tableList = sourceTables.filter((_, index) => rowsByName.get(sourceTableNames[index]).hasSourceKey === hasSourceKey)
    if (!tableList.length) continue
    const sourceId = addSource(tableList)
    for (const group of groups) {
      const rows = group.rows.filter((row) => row.hasSourceKey === hasSourceKey)
      if (!rows.length) continue
      const tablePattern = rows.map(({ sourceTable }) => escapeRegex(sourceTable)).join('|')
      const filterId = addNode('TRANSFORM', {
        connectorType: 'TableFilter',
        config: { ...(database ? { database_pattern: `^${escapeRegex(database)}$` } : {}), table_pattern: `^(?:${tablePattern})$` },
      })
      const sinkId = addNode('SINK', buildSink(group, ++branch))
      connect(sourceId, filterId)
      connect(filterId, sinkId)
    }
  }
  return { schemaVersion: 1, nodes, edges }
}
