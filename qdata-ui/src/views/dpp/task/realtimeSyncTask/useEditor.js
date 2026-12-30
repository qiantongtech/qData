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
 * @file useEditor.js
 * @description 离线整库同步向导状态、步骤校验、详情回填及提交。
 *              四步：任务配置 / 输入配置 / 输出配置 / 运行管理。
 *              提交走平台任务信封（createDBSyncTask），节点 businessConfig 用于回显。
 *              对齐 offlineIntegration 口径：jumpToStep / loadTask(identityOnly) / saveDraft 完整流程。
 */
import { computed, nextTick, onMounted, provide, reactive, ref, watch } from 'vue'
import { previewRealtimeSyncTask } from './api/index.js'
import { isMysqlSync, mysqlSourceDefaults, validateMysqlSource } from './connectors/mysql/realtime.js'
import { normalizeJdbcSplitField } from './connectors/shared/jdbcSplitFields.js'
import { ElMessage } from 'element-plus'

import { getTablesByDataSourceId, listQueryPrimaryKeys } from '@/api/dpp/task/index.js'
import { getRealtimeMcTaskScopeList } from '@/api/mc/task/task.js'
import { columnsList } from '@/api/da/dataSource/dataSource.js'
import {
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  getDatasourceCategoryLabel,
  getDatasourceCategoryIcon,
  parseDatasourceConfig,
} from './connectors/shared/datasource.js'
import { useDatasourceOptions } from './connectors/shared/useDatasourceOptions.js'
import { useModelForm } from './connectors/shared/useModelForm.js'
import { useDatabaseScopeOptions } from './connectors/shared/useDatabaseScopeOptions.js'
import { getStarRocksCreateKeyIssue } from '@/utils/dpp/task/starrocksCreateTemplate.js'
import {
  findDefaultOfflineDatabaseScope,
  getOfflineDatabaseScopes,
  getOfflineMetadataScope,
  usesOfflineDatabaseSchema,
} from './connectors/shared/offlineDatabaseScope.js'
import {
  getJdbcReplicaConnectionDatabase,
  isJdbcReplicaConnector,
  jdbcReplicaSinkUsesSchema,
  supportsJdbcReplicaAutoDiscover,
} from './connectors/shared/jdbcAdapter.js'
import {
  createOfflineIntegrationTask,
  updateOfflineIntegrationTask,
  getOfflineIntegrationNodeCode,
  getDBSyncTaskDetail,
} from '@/api/dpp/task/offlineIntegration.js'
import useUserStore from '@/store/system/user'

import {
  getWarehouseReplicaDefaults,
  normalizeOfflineSinkConfig,
  DEFAULT_OFFLINE_SOURCE_CONFIG,
  REALTIME_READ_MODE_OPTIONS,
  INCREMENT_POINT_OPTIONS,
  getRealtimeReadCapability,
  buildWarehouseAdvancedConfig,
  getWarehouseAdvancedRows,
  getWarehouseTableNames,
  hasWarehouseParameterValue,
  parseWarehouseDecimal,
  parseWarehouseInteger,
  normalizeSinkField,
  getDorisDuplicateKeyIssue,
  getStarRocksMatchScope,
  WAREHOUSE_TYPES,
  WAREHOUSE_BATCH_MAX,
  WAREHOUSE_RETRY_MAX,
  WAREHOUSE_BUFFER_MIN,
  WAREHOUSE_BUFFER_MAX,
  DEFAULT_OFFLINE_SINK_CONFIG,
  getWarehouseTargetName,
  createOfflineSyncTask,
} from './model.js'
import {
  buildWarehouseReplicaSink,
  buildSyncRequest,
  readSyncBusinessDetail,
  parseOfflineTaskDetail,
} from './payload/offlineRequest.js'

export const STEP_COUNT = 4

export const STEPS = [
  { title: '任务配置', id: 0 },
  { title: '输入配置', id: 1 },
  { title: '输出配置', id: 2 },
  { title: '运行管理', id: 3 },
]

// 基本信息表单只负责这些键（含调度）, 其余业务数据由本 composable 持有
const BASIC_KEYS = ['catCode', 'name', 'description', 'personCharge', 'contactNumber', 'releaseState', 'executionMode', 'schedule']

// 保存/暂存前只刷新这些标识字段, 不覆盖用户未保存的表单修改
const IDENTITY_KEYS = ['id', 'nodeId', 'nodeCode', 'nodeVersion']

async function loadWarehouseTableModels(id, dbname, tableNames, isCurrent) {
  const metadata = new Map()
  const concurrency = 8
  for (let start = 0; start < tableNames.length && isCurrent(); start += concurrency) {
    await Promise.all(tableNames.slice(start, start + concurrency).map(async (tableName) => {
      try {
        const { data } = await columnsList({ id, dbname, tableName, includeTableModel: true }, { quiet: true })
        const tableModel = String(data?.tableModel || '').trim().toLowerCase().replace(/[_\s]+key$/, '')
        if (!['primary', 'unique', 'duplicate', 'aggregate'].includes(tableModel) || !Array.isArray(data.keyFields)) {
          return
        }
        metadata.set(tableName, {
          tableModel,
          keyFields: ['primary', 'unique'].includes(tableModel) ? data.keyFields : [],
          sortKeyFields: tableModel === 'duplicate' ? data.keyFields : [],
          status: 'ok',
        })
      } catch {
        // 单表查询失败时保留已有匹配结果，允许单独重试。
      }
    }))
  }
  return metadata
}

/**
 * 将新增弹窗传来的初始任务合并到整库同步任务结构
 * @param {Object} initialTask 新增弹窗产出的草稿
 * @returns {Object} 整库同步任务业务结构
 */
function mergeInitialTask(initialTask) {
  const task = createOfflineSyncTask()
  BASIC_KEYS.forEach((key) => {
    if (initialTask[key] != null) task[key] = initialTask[key]
  })
  task.id = initialTask.id ?? null
  task.processType = initialTask.processType || '2'
  if (initialTask.source) {
    task.source.connectorId = initialTask.source.connectorId || ''
    const sourceConfig = { ...DEFAULT_OFFLINE_SOURCE_CONFIG, ...getWarehouseReplicaDefaults(task.source.connectorId, 'source'), ...(initialTask.source.config || {}) }
    // 来源不支持的增量起点(如旧草稿给 PostgreSQL 存了指定时间)回退到最新位置
    const capability = getRealtimeReadCapability(task.source.connectorId, sourceConfig.datasourceType)
    if (capability && !capability.startPoints.includes(sourceConfig.startPoint)) {
      sourceConfig.startPoint = 'latest'
      sourceConfig.startTime = ''
    }
    task.source.config = sourceConfig
  }
  if (initialTask.sink) {
    task.sink.connectorId = initialTask.sink.connectorId || ''
    task.sink.config = normalizeOfflineSinkConfig(task.sink.connectorId, initialTask.sink.config)
  }
  if (isMysqlSync(task.source.connectorId, task.sink.connectorId)) {
    task.source.config = mysqlSourceDefaults(task.source.config)
    task.sink.config.writeMode = initialTask.sink.config?.writeMode || 'upsert'
  }
  return task
}

export function useEditor() {
  const userStore = useUserStore()

  const step = ref(0)
  const task = reactive(createOfflineSyncTask())

  const basicFormRef = ref(null)
  const inputFormRef = ref(null)
  const outputFormRef = ref(null)
  const runFormRef = ref(null)

  const detailLoading = ref(false)
  const saving = ref(false)
  // 步骤校验中: 防止「下一步」被连续点击触发多次异步校验, 每完成一次就多加一步
  const validating = ref(false)
  // 后端任务状态: '-1' 暂存 / '0' 停用 / '1' 启用, 供向导控制「确认并退出」显隐
  const taskStatus = ref('')
  const newTaskSession = ref(false)
  const created = ref(false)
  // 详情是否已加载过, 提交前置校验用
  const loaded = ref(false)
  // 调度平台任务是否已创建: 决定提交走 update 还是 create
  const platformCreated = ref(false)
  // 详情带回的项目上下文, 优先于用户当前切换的项目
  const projectContext = ref({})
  provide('realtimeSyncProject', context)

  // 基本信息表单是受控组件, 只持有 BASIC_KEYS 这一段, 其余业务数据留在 task
  const basicModel = computed(() => {
    const model = {}
    BASIC_KEYS.forEach((key) => { model[key] = task[key] })
    return model
  })

  /**
   * 基本信息表单回写: 只合并它负责的键
   * @param {Object} value 基本信息表单产出的配置
   */
  function applyBasic(value) {
    BASIC_KEYS.forEach((key) => {
      if (key in value) task[key] = value[key]
    })
  }

  /**
   * 新增入口: 用弹窗草稿初始化任务, 标记为新建会话
   * @param {Object} initialTask 新增弹窗产出的草稿
   */
  function initFromDraft(initialTask) {
    if (initialTask.projectCode) {
      projectContext.value = { projectId: initialTask.projectId, projectCode: initialTask.projectCode }
    }
    Object.assign(task, mergeInitialTask(initialTask))
    newTaskSession.value = true
  }

  /**
   * 按 id 拉详情, 只读后端原样返回的业务配置快照灌回业务结构。
   * 不反向解析 SeaTunnel 执行配置; 老任务缺快照时留空并提示。
   * identityOnly=true 时只刷新任务标识与状态, 不覆盖未保存的表单修改。
   * @param {String|Number} id 任务 id
   * @param {Boolean} identityOnly 是否仅刷新标识
   * @returns {Promise<Boolean>} 是否加载成功
   */
  async function loadTask(id, identityOnly = false) {
    if (!id) return false
    detailLoading.value = true
    try {
      const res = await getDBSyncTaskDetail(id)
      if (Number(res?.code) !== 200 || !res.data) {
        ElMessage.error(res?.msg || '任务详情加载失败')
        return false
      }
      taskStatus.value = res.data.status == null ? '' : String(res.data.status)
      platformCreated.value = Number(res.data.dsId) > 0
      projectContext.value = { projectId: res.data.projectId, projectCode: res.data.projectCode }
      if (identityOnly) {
        const business = readSyncBusinessDetail(res.data)
        if (business) {
          const parsed = parseOfflineTaskDetail(business)
          IDENTITY_KEYS.forEach((key) => { task[key] = parsed[key] })
        }
        loaded.value = true
        return true
      }
      const business = readSyncBusinessDetail(res.data)
      if (!business) {
        ElMessage.warning('该任务缺少业务配置快照，请重新配置后保存')
        loaded.value = true
        return false
      }
      Object.assign(task, parseOfflineTaskDetail(business))
      loaded.value = true
      return true
    } catch {
      // 请求失败已由全局拦截器提示, 这里只避免未处理的 Promise 异常
      return false
    } finally {
      detailLoading.value = false
    }
  }

  /**
   * 校验指定步骤: 输入/输出步先确认类型存在, 再跑对应表单校验
   * @param {Number} index 步骤下标
   * @returns {Promise<Boolean>} 是否通过
   */
  async function validateStep(index) {
    if (index === 1 && !task.source.connectorId) {
      ElMessage.warning('输入数据源类型缺失，请重新新增任务')
      return false
    }
    if (index === 2 && !task.sink.connectorId) {
      ElMessage.warning('输出数据源类型缺失，请重新新增任务')
      return false
    }
    const refs = [basicFormRef, inputFormRef, outputFormRef, runFormRef]
    const form = refs[index]?.value
    if (!form) return true
    try {
      return await form.validate()
    } catch {
      return false
    }
  }

  function previousStep() {
    if (step.value > 0) step.value--
  }

  async function nextStep() {
    if (validating.value || step.value >= STEP_COUNT - 1) return
    const index = step.value
    validating.value = true
    try {
      if (!(await validateStep(index))) return
      // 校验是异步的, 期间用户可能已回退或跳步; 只在仍停留在原步骤时前进
      if (step.value === index) step.value++
    } finally {
      validating.value = false
    }
  }

  /**
   * 跳转到指定步骤: 供保存前拦截缺配置时使用
   * @param {Number} index 步骤下标
   */
  function goToStep(index) {
    step.value = index
  }

  /**
   * 步骤条点击跳转: 向前逐级校验, 任一步不通过则停在该步并提示; 向后直接回退
   * @param {Number} index 目标步骤下标
   */
  async function jumpToStep(index) {
    if (validating.value || index === step.value || index < 0 || index >= STEP_COUNT) return
    if (index < step.value) {
      step.value = index
      return
    }
    validating.value = true
    try {
      for (let current = step.value; current < index; current++) {
        if (!(await validateStep(current))) {
          step.value = current
          return
        }
      }
      step.value = index
    } finally {
      validating.value = false
    }
  }

  function context() {
    return {
      projectId: projectContext.value.projectId ?? userStore.projectId,
      projectCode: projectContext.value.projectCode ?? userStore.projectCode,
      nodeCode: task.nodeCode,
      nodeId: task.nodeId,
      nodeVersion: task.nodeVersion,
    }
  }

  async function ensureNodeCode() {
    if (task.nodeCode) return true
    const res = await getOfflineIntegrationNodeCode({ projectCode: context().projectCode }).catch(() => null)
    if (!res) return false
    if (Number(res?.code) !== 200 || res.data == null) throw new Error(res?.msg || '获取节点编码失败')
    task.nodeCode = String(res.data)
    return true
  }

  /**
   * 暂存: 只校验基本信息必填项, 刷新标识后以 localSave 更新任务, 成功后刷新标识。
   * @returns {Promise<Boolean>} 是否暂存成功
   */
  async function saveDraft() {
    if (saving.value || detailLoading.value || !task.id) return false
    saving.value = true
    try {
      if (!(await loadTask(task.id, true))) return false
      if (!(await basicFormRef.value?.validateDraft())) {
        goToStep(0)
        return false
      }
      if (!(await ensureNodeCode())) return false
      // 草稿不跑运行参数校验, 输入/输出配置直接取当前表单数据, 允许未配置完整
      const warehouseWriteRows = outputFormRef.value?.getTableRows?.()
      // 整库实时任务固定按 processType=1 组装: 外层 type=5、draftJson.type=2、formState.processType=1
      const payload = await buildSyncRequest({ ...task, processType: '1' }, task.source.config, task.sink.config, context(), {
        localSave: true,
        warehouseWriteRows,
      })
      const res = await updateOfflineIntegrationTask(payload, true).catch(() => null)
      if (!res) return false
      if (Number(res.code) !== 200) throw new Error(res.msg || '暂存失败')
      ElMessage.success('暂存成功')
      await loadTask(task.id, true)
      return true
    } catch (error) {
      ElMessage.error(error.message || '暂存失败')
      return false
    } finally {
      saving.value = false
    }
  }

  /**
   * 保存: 完整校验后刷新标识并提交整库同步任务信封,
   * 按调度平台任务是否已创建（platformCreated）选择 update 或 create。
   * @returns {Promise<Boolean>} 是否保存成功
   */
  async function submit() {
    if (saving.value || detailLoading.value || created.value) return false
    if (!task.id || (!loaded.value && !newTaskSession.value)) {
      ElMessage.warning('请先加载任务详情')
      return false
    }
    saving.value = true
    try {
      for (let index = 0; index < STEP_COUNT; index++) {
        if (!(await validateStep(index))) {
          goToStep(index)
          return false
        }
      }
      if (task.schedule?.mode === 'EXISTING' && task.executionMode === 'CRON') throw new Error('已有调度绑定尚未接入，请使用自定义 Cron')
      if (!(await loadTask(task.id, true)) || !(await ensureNodeCode())) return false
      const sourceConfig = inputFormRef.value.getData()
      const sourceSchemas = task.source.connectorId === 'starrocks' ? await inputFormRef.value.loadSourceSchemas(sourceConfig) : undefined
      const outputForm = outputFormRef.value
      const warehouseWriteRows = await outputForm.getWriteRows?.()
      // 整库实时任务固定按 processType=1 组装: 外层 type=5、draftJson.type=2、formState.processType=1
      const payload = await buildSyncRequest({ ...task, processType: '1' }, sourceConfig, outputForm.getData(), context(), {
        sourceSchemas, warehouseWriteRows, preview: previewRealtimeSyncTask,
      })
      const request = platformCreated.value ? updateOfflineIntegrationTask : createOfflineIntegrationTask
      const res = await request(payload).catch(() => null)
      if (!res) return false
      if (Number(res?.code) !== 200) throw new Error(res?.msg || '任务保存失败')
      created.value = true
      ElMessage.success('任务保存成功')
      return true
    } catch (error) {
      ElMessage.error(error.message || '任务保存失败')
      return false
    } finally {
      saving.value = false
    }
  }

  return {
    step,
    task,
    basicFormRef,
    inputFormRef,
    outputFormRef,
    runFormRef,
    detailLoading,
    saving,
    validating,
    taskStatus,
    newTaskSession,
    basicModel,

    applyBasic,
    initFromDraft,
    loadTask,
    validateStep,
    previousStep,
    nextStep,
    goToStep,
    jumpToStep,
    saveDraft,
    submit,
  }
}

/**
 * 管理离线整库来源数据、同步表清单和按表配置。
 * @param {Object} props 表单属性。
 * @param {Function} emit 表单事件回调。
 * @returns {Object} 表单状态、事件和向导接口。
 */
export function useOfflineInputState(props, emit) {
  const { config, update, bind } = useModelForm(
    props,
    emit,
    DEFAULT_OFFLINE_SOURCE_CONFIG
  );

  const formRef = ref(null);
  const advancedTableRef = ref(null);
  const isWarehouse = computed(() => Object.hasOwn(WAREHOUSE_TYPES, props.connectorId));
  const mysqlSync = computed(() => isMysqlSync(props.connectorId, props.targetConnectorId));
  const showWarehouseReadOptions = computed(() => props.connectorId === "starrocks");
  const fixedTableScope = computed(() => isWarehouse.value || Object.hasOwn(WAREHOUSE_TYPES, props.targetConnectorId));
  const showAllTableRefresh = computed(() =>
    (fixedTableScope.value || mysqlSync.value) && config.value.syncScope === "all" && !props.readonly
  );
  const advancedRows = computed(() => getWarehouseAdvancedRows(props.connectorId, "source", config.value));
  const displayTables = computed(() => {
    if (!fixedTableScope.value || config.value.syncScope !== "all" || !Array.isArray(config.value.frozenTables)) return props.sourceTables;
    const rows = new Map(props.sourceTables.map((row) => [row.tableName, row]));
    return config.value.frozenTables.map((tableName) => rows.get(tableName) || { tableName });
  });
  // 按 draftJson 的 originType 精确筛选: config.datasourceType 是什么就传什么
  const datasource = useDatasourceOptions(() =>
    config.value.datasourceType ? [config.value.datasourceType] : []
  );

  const currentDatasourceType = computed(
    () => config.value.datasourceType || props.connectorId
  );
  const dataTypeLabel = computed(() =>
    getDatasourceTypeLabel(currentDatasourceType.value)
  );
  const dataTypeTagColor = computed(() =>
    getDatasourceTypeTagColor(currentDatasourceType.value)
  );
  const dataCategoryLabel = computed(() =>
    getDatasourceCategoryLabel(currentDatasourceType.value)
  );
  const dataCategoryIcon = computed(() =>
    getDatasourceCategoryIcon(currentDatasourceType.value)
  );
  const showAutoDiscover = computed(
    () =>
      !props.readonly && !mysqlSync.value &&
      (isWarehouse.value ||
        (supportsJdbcReplicaAutoDiscover(props.connectorId) &&
          !fixedTableScope.value &&
          config.value.syncScope === "all"))
  );

  const syncScopeTip = computed(() =>
    config.value.syncScope === "all"
      ? (fixedTableScope.value ? "同步本次确认的全部表，刷新清单后可纳入新增表。" : "同步当前库/模式下的全部表。")
      : "仅同步勾选的表。"
  );

  // 实时 CDC 读取配置: 能力由来源类型决定(MySQL / SQL Server 支持指定时间, 其余仅最新/最早位置)
  const realtimeReadCapability = computed(() =>
    getRealtimeReadCapability(props.connectorId, config.value.datasourceType)
  );
  const showRealtimeServerId = computed(
    () => realtimeReadCapability.value?.requiresServerId === true
  );
  const showRealtimeReadConfig = computed(() =>
    Boolean(realtimeReadCapability.value)
  );
  // 采集标识提示按来源区分
  const serverIdTip = computed(() =>
    String(props.connectorId || "").toLowerCase().includes("sqlserver") ||
    String(config.value.datasourceType || "").toLowerCase().includes("sql_server")
      ? "SQL Server 采集标识，可填单个编号或连续范围（如 5408 或 5400-5500），不同任务须错开。"
      : "MySQL Server ID，可填单个编号或连续范围（如 5408 或 5400-5500），不同任务须错开。"
  );
  // 增量起点按来源能力收敛: 不支持指定时间的来源只保留最新/最早位置
  const startPointOptions = computed(() => {
    const allowed = realtimeReadCapability.value?.startPoints || [];
    return INCREMENT_POINT_OPTIONS.filter((item) =>
      allowed.includes(item.value)
    );
  });
  const showIncrementalStart = computed(
    () => config.value.readMode === "incremental"
  );
  // 快照读取参数只在「首次全量 + 增量」时成立
  const showSnapshotReadConfig = computed(
    () => showRealtimeReadConfig.value && config.value.readMode === "initial"
  );
  // 切到仅增量时快照参数不再成立, 一律收回默认值
  const SNAPSHOT_READ_RESET = {
    enableConcurrentRead: DEFAULT_OFFLINE_SOURCE_CONFIG.enableConcurrentRead,
    splitSize: DEFAULT_OFFLINE_SOURCE_CONFIG.splitSize,
  };
  const showStartTime = computed(
    () =>
      showIncrementalStart.value &&
      config.value.startPoint === "timestamp" &&
      Boolean(realtimeReadCapability.value?.startPoints.includes("timestamp"))
  );
  function handleReadModeChange(value) {
    const capability = realtimeReadCapability.value;
    const patch = { readMode: value };
    if (value !== "initial") {
      Object.assign(patch, SNAPSHOT_READ_RESET);
      if (!mysqlSync.value) patch.incrementalParallelism = DEFAULT_OFFLINE_SOURCE_CONFIG.incrementalParallelism;
    }
    if (capability && !capability.startPoints.includes(config.value.startPoint)) {
      patch.startPoint = "latest";
      patch.startTime = "";
    }
    update(patch);
  }
  function handleStartPointChange(value) {
    update(
      value === "timestamp"
        ? { startPoint: value }
        : { startPoint: value, startTime: "" }
    );
  }

  const required = (message, trigger = "change") => [
    { required: true, message, trigger },
  ];
  const rules = {
    datasourceId: required("请选择来源数据源"),
    database: required("请选择数据库/模式"),
    fetchSize: required("请输入读取批次大小"),
    splitSize: required("请输入快照分片大小"),
    incrementalParallelism: required("请输入增量读取并行度"),
    readMode: required("请选择读取方式"),
    startPoint: required("请选择增量起点"),
    startTime: required("请选择时间"),
    serverId: required("请输入采集标识"),
    syncScope: required("请选择同步范围"),
  };

  // ── 数据库/模式 ──
  // 复用采集任务探查接口：GET /mc/task/getRealtimeMcTaskScopeList/{datasourceId}
  // 返回拍平的 [{ dbName, schemaName }]，无模式库（如 MySQL）schemaName 为空
  const sourceUsesSchema = computed(() => usesOfflineDatabaseSchema(props.connectorId));
  const sourceConnection = computed(() => {
    const selected = datasource.find(config.value.datasourceId);
    return parseDatasourceConfig(selected || config.value);
  });
  const scopeRows = ref([]);
  const scopeOptions = computed(() => buildScopeOptions(sourceUsesSchema.value
    ? getOfflineDatabaseScopes(props.connectorId, scopeRows.value, sourceConnection.value)
    : scopeRows.value));
  const databaseOptions = computed(() => scopeOptions.value.leaves);
  const databaseTree = computed(() => scopeOptions.value.tree);
  const sourceDatabaseModel = computed(() => {
    const database = config.value.database;
    return !sourceUsesSchema.value || databaseOptions.value.some(({ value }) => value === database)
      ? database : "";
  });
  const databaseLoading = ref(false);
  let databaseRequestId = 0;
  let loadedDatasourceId = null;
  // 库/模式选项已就绪的数据源 id：就绪前表列表不查询，避免用过期范围多查一次
  const databaseOptionsReadyFor = ref(null);
  const databaseScopeVersion = ref(0);

  /**
   * 拍平行重建为叶子选项与「库 → 模式」两级树
   * @param {Array<Object>} rows 接口返回的 [{ dbName, schemaName }]
   * @returns {{leaves: Array<Object>, tree: Array<Object>}} 拍平叶子与树节点
   */
  function buildScopeOptions(rows) {
    const seen = new Set();
    const leaves = (rows || []).reduce((list, item) => {
      const dbName = item.dbName || "";
      const schemaName = item.schemaName || "";
      const label = schemaName || dbName;
      const value = schemaName ? JSON.stringify([dbName, schemaName]) : dbName;
      if (!value || seen.has(value)) return list;
      seen.add(value);
      // displayLabel 仅用于输入框回显: 有模式时按「库/模式」展示, 取值仍用 value
      list.push({
        label,
        displayLabel: schemaName ? `${dbName}/${schemaName}` : label,
        value,
        dbName,
        schemaName,
      });
      return list;
    }, []);

    const tree = [];
    const dbIndex = new Map();
    leaves.forEach((leaf) => {
      if (!leaf.dbName) {
        tree.push({ ...leaf });
        return;
      }
      let node = dbIndex.get(leaf.dbName);
      if (!node) {
        node = {
          value: leaf.dbName,
          label: leaf.dbName,
          displayLabel: leaf.dbName,
          dbName: leaf.dbName,
          schemaName: "",
          children: [],
        };
        dbIndex.set(leaf.dbName, node);
        tree.push(node);
      }
      if (leaf.schemaName) node.children.push({ ...leaf });
    });
    tree.forEach((node) => {
      if (node.children?.length) node.disabled = true;
    });

    return { leaves, tree };
  }

  async function loadDatabaseOptions(datasourceId) {
    const currentId = ++databaseRequestId;
    loadedDatasourceId = datasourceId ?? null;
    scopeRows.value = [];
    if (!datasourceId) {
      databaseLoading.value = false;
      databaseOptionsReadyFor.value = null;
      return;
    }
    databaseLoading.value = true;
    try {
      const res = await getRealtimeMcTaskScopeList(datasourceId);
      if (currentId !== databaseRequestId) return;
      scopeRows.value = res?.data || [];
      if (sourceUsesSchema.value) return;
      const leaves = databaseOptions.value;
      const { database, database_scope: scope } = config.value;
      const legacy = leaves.filter((item) => item.label === database);
      const selected = leaves.find((item) => item.value === database) ||
        (scope && leaves.find((item) => item.dbName === scope.dbName && item.schemaName === (scope.schemaName || ""))) ||
        (legacy.length === 1 ? legacy[0] : null);
      if (selected && selected.value !== database) {
        update({ database: selected.value });
      } else if (!selected && legacy.length > 1) {
        update({ database: "", database_scope: null, selectedTables: [], tableFilters: {}, tableOverrides: {} });
      } else if (!selected) {
        const preferred = leaves.find((item) => item.dbName === database) ||
          (!database ? leaves[0] : null);
        if (preferred) update({ database: preferred.value });
      }
    } catch {
      if (currentId !== databaseRequestId) return;
      scopeRows.value = [];
    } finally {
      if (currentId === databaseRequestId) {
        databaseLoading.value = false;
        databaseOptionsReadyFor.value = datasourceId;
        databaseScopeVersion.value++;
      }
    }
  }

  // 已保存的库/模式优先；连接参数或模式列表晚到时也能补齐旧草稿。
  watch([sourceUsesSchema, databaseOptions, sourceConnection, databaseLoading, config], () => {
    if (!sourceUsesSchema.value || databaseLoading.value) return;
    const { database, database_scope: scope } = config.value;
    const leaves = databaseOptions.value;
    let selected = leaves.find(({ value }) => value === database);
    if (!selected && scope?.dbName && scope.schemaName) {
      selected = leaves.find(({ dbName, schemaName }) => dbName === scope.dbName && schemaName === scope.schemaName);
    } else if (!selected && !scope?.schemaName) {
      selected = findDefaultOfflineDatabaseScope(
        props.connectorId, leaves, sourceConnection.value, scope?.dbName || database,
      );
    }
    if (selected && (database !== selected.value || scope?.dbName !== selected.dbName || scope?.schemaName !== selected.schemaName)) {
      update({
        database: selected.value,
        database_scope: { dbName: selected.dbName, schemaName: selected.schemaName },
      });
    }
  });

  // 由所选「数据库/模式」反查库/模式，作为来源表查询的筛选条件
  function resolveDatabaseScope() {
    const { database: value, database_scope: scope } = config.value;
    if (!value) return {};
    const hit = databaseOptions.value.find((o) => o.value === value);
    if (!hit) {
      if (sourceUsesSchema.value) return {};
      if (scope?.dbName && (value === scope.dbName || value === scope.schemaName ||
        value === JSON.stringify([scope.dbName, scope.schemaName]))) return scope;
      return { dbName: value };
    }
    return hit.schemaName
      ? { dbName: hit.dbName, schemaName: hit.schemaName }
      : { dbName: hit.dbName || value };
  }

  // ── 同步表 ──

  const tablesLoading = ref(false);
  let tableRequestId = 0;
  let lastTableScope = "";

  // 指定表同步：表格只展示已选表，增删通过「选择表」弹窗与行内「移除」完成
  function handleRemoveTable(tableName) {
    update({
      selectedTables: config.value.selectedTables.filter(
        (name) => name !== tableName
      ),
    });
  }

  async function loadTables(datasourceId, { force = false } = {}) {
    if (!datasourceId) {
      tableRequestId++;
      lastTableScope = "";
      emit("update:sourceTables", []);
      return;
    }
    const scope = getOfflineMetadataScope(props.connectorId, resolveDatabaseScope());
    const scopeKey = `${datasourceId}|${scope.dbName || ""}|${
      scope.schemaName || ""
    }`;
    if (!force && scopeKey === lastTableScope) return;
    const currentId = ++tableRequestId;
    lastTableScope = scopeKey;
    tablesLoading.value = true;
    try {
      const res = await getTablesByDataSourceId(
        { datasourceId, ...scope, includeColumnCount: true },
        -1
      );
      if (currentId !== tableRequestId) return;
      const list = (res.data || []).map((item) => ({
        tableName: item.tableName,
        tableComment: item.tableComment || "",
        columnCount: item.columnCount ?? null,
        ...(props.targetConnectorId === "starrocks" || mysqlSync.value ? {} : { primaryKeys: [] }),
        fields: [],
      }));
      emit("update:sourceTables", list);
      const includeTableModel = isWarehouse.value && Object.hasOwn(WAREHOUSE_TYPES, props.targetConnectorId);
      const keyRequest = loadTablePrimaryKeys(datasourceId, scope, list, currentId, includeTableModel);
      if (includeTableModel || mysqlSync.value) await keyRequest;
      return list;
    } catch {
      if (currentId !== tableRequestId) return;
      lastTableScope = "";
      emit("update:sourceTables", []);
    } finally {
      if (currentId === tableRequestId) tablesLoading.value = false;
    }
  }

  // 批量查询主键回填到列表行，供「分片字段」列展示自动识别结果；
  // 失败不阻塞列表，仅回退为「自动识别」占位
  async function loadTablePrimaryKeys(datasourceId, scope, list, requestId, includeTableModel) {
    const names = list.map((t) => t.tableName);
    if (!names.length) return;
    try {
      let metadata;
      if (includeTableModel) {
        metadata = await loadWarehouseTableModels(datasourceId, scope.dbName, names, () => requestId === tableRequestId);
      } else {
        const res = await listQueryPrimaryKeys({
          id: datasourceId,
          dbName: scope.dbName || "",
          schemaName: scope.schemaName || "",
          tableNameList: names,
        });
        metadata = new Map(names.map((name, index) => [name, { keyFields: res.data?.[index] || [] }]));
      }
      if (requestId !== tableRequestId) return;
      const updated = (props.sourceTables || []).map((table) => {
        const entry = metadata.get(table.tableName);
        if (!entry) return table;
        return {
          ...table,
          primaryKeys: entry.keyFields,
          ...(includeTableModel ? { warehouseMetadata: entry } : {}),
        };
      });
      emit("update:sourceTables", updated);
    } catch {
      // 主键查询失败保持当前列表
    }
  }

  function handleDatasourceChange(value) {
    const target = datasource.find(value);
    const dbname = getDatasourceDbname(target);
    update({
      datasourceId: value ?? null,
      datasourceName: target?.datasourceName || "",
      datasourceType: target?.datasourceType || currentDatasourceType.value,
      datasourceDesc: target?.description || "",
      datasourceConfig: parseDatasourceConfig(target),
      database: sourceUsesSchema.value ? "" : dbname,
      database_scope: null,
      selectedTables: [],
      tableOverrides: {},
      tableFilters: {},
      // StarRocks 不提供自动发现表开关，仅其余数仓类型下发该参数。
      ...(isWarehouse.value ? { tableReadOptions: {}, ...(props.connectorId === "starrocks" ? {} : { autoDiscover: true }) } : {}),
      ...(fixedTableScope.value ? { frozenTables: null } : {}),
    });
    emit("update:sourceTables", []);
    loadDatabaseOptions(value);
  }

  function handleDatabaseChange(database) {
    const selected = sourceUsesSchema.value && databaseOptions.value.find(({ value }) => value === database);
    update({
      database,
      database_scope: selected ? { dbName: selected.dbName, schemaName: selected.schemaName } : null,
      selectedTables: [],
      tableOverrides: {},
      tableFilters: {},
      // StarRocks 不提供自动发现表开关，仅其余数仓类型下发该参数。
      ...(isWarehouse.value ? { tableReadOptions: {}, ...(props.connectorId === "starrocks" ? {} : { autoDiscover: true }) } : {}),
      ...(fixedTableScope.value ? { frozenTables: null } : {}),
    });
    emit("update:sourceTables", []);
  }

  function handleSyncScopeChange(value) {
    // 切到「全部表」时清空「指定表」的勾选, 避免残留选择被保存并干扰计数
    const patch = { syncScope: value, ...(value === "all" ? { selectedTables: [] } : {}) };
    if (fixedTableScope.value) {
      update({
        ...patch,
        ...(value === "all" && config.value.frozenTables == null && !tablesLoading.value && props.sourceTables.length
          ? { frozenTables: props.sourceTables.map(({ tableName }) => tableName) }
          : {}),
      });
      return;
    }
    if (value === "all") update(patch);
    // 全部表必须展示数据源当前的所有表：编辑旧任务时强制按数据源实时刷新
    if (value === "all" && config.value.datasourceId) {
      loadTables(config.value.datasourceId, { force: true });
    }
  }

  /**
   * 按当前数据库重新确认全部表，保留同名表的设置。
   */
  async function refreshWarehouseTables() {
    const id = config.value.datasourceId;
    const database = config.value.database;
    columnCache.clear();
    const rows = await loadTables(id, { force: true });
    if (fixedTableScope.value && rows && id === config.value.datasourceId && database === config.value.database && config.value.syncScope === "all") {
      update({ frozenTables: rows.map(({ tableName }) => tableName) });
    }
  }

  // 数据源变化后重新加载「数据库/模式」下拉选项（编辑回填兜底；按 id 去重）
  watch(
    () => config.value.datasourceId,
    (id) => {
      if (id === loadedDatasourceId) return;
      loadDatabaseOptions(id);
    },
    { immediate: true }
  );

  // 表单回填保留已选表，只有用户主动切换库或数据源才清空。
  watch(
    () => [
      config.value.datasourceId,
      config.value.database,
      databaseScopeVersion.value,
      sourceDatabaseModel.value,
    ],
    ([id, db, , model], prev) => {
      const [prevId, prevDb, , prevModel] = prev || [];
      if (prevId !== id || prevDb !== db || prevModel !== model) {
        tableRequestId++;
        lastTableScope = "";
        tablesLoading.value = false;
      }
      if (!id || !model || databaseOptionsReadyFor.value !== id) return;
      loadTables(id);
    },
    { immediate: true }
  );

  // ── 选表弹窗 ──

  const pickerVisible = ref(false);

  function openTablePicker() {
    if (!config.value.datasourceId) {
      ElMessage.warning("请选择来源数据源");
      return;
    }
    pickerVisible.value = true;
  }

  function applyTablePicker(names) {
    const next = Array.isArray(names) ? names : [];
    const current = config.value.selectedTables || [];
    const currentSet = new Set(current);
    const same =
      next.length === current.length &&
      next.every((name) => currentSet.has(name));
    if (!same) update({ selectedTables: next });
  }

  // ── 表详情弹窗（复用 TableDetailDialog） ──

  const detailVisible = ref(false);
  const detailTable = ref(null);

  // 弹窗的来源库/模式：与来源表列表查询同口径，由所选「数据库/模式」反查
  // 来源数据库取反查出的真实库名，避免 PG 等场景显示模式名
  const detailScope = computed(() => getOfflineMetadataScope(props.connectorId, resolveDatabaseScope()));

  // 过滤条件编辑器的字段面板: 按数据源+库+模式+表缓存字段, 只读查询, 不写任何配置
  const columnCache = new Map();

  /**
   * 读取单表字段（名称、类型、说明、是否主键）, 查询参数口径与表详情弹窗一致
   * @param {string} tableName 表名
   * @returns {Promise<Array<{name: string, type: string, comment: string, primaryKey: boolean}>>}
   */
  function loadTableColumns(tableName) {
    const scope = detailScope.value;
    const dbName = scope.dbName || config.value.database || "";
    const schemaName = scope.schemaName || "";
    const key = `${config.value.datasourceId}|${dbName}|${schemaName}|${tableName}`;
    if (!columnCache.has(key)) {
      const request = columnsList({
        id: config.value.datasourceId,
        dbname: dbName || undefined,
        sid: schemaName || undefined,
        tableName,
      })
        .then((response) =>
          (response.data || [])
            .map((column) => ({
              name: column.engName || "",
              type: column.columnType || "",
              comment: column.cnName || "",
              primaryKey: String(column.pkFlag) === "1",
            }))
            .filter((column) => column.name)
        )
        .catch((error) => {
          // 失败不缓存, 便于重试
          columnCache.delete(key);
          throw error;
        });
      columnCache.set(key, request);
    }
    return columnCache.get(key);
  }

  function openTableDetail(row) {
    // 表详情信息项对齐原型: 附带建议分片字段与默认过滤条件(取当前表级配置)
    detailTable.value = {
      ...row,
      splitField: config.value.tableOverrides?.[row.tableName] || "",
      tableFilter: config.value.tableFilters?.[row.tableName] || "",
    };
    detailVisible.value = true;
  }

  // ── 表配置弹窗 ──

  const splitVisible = ref(false);
  const splitTableName = ref("");
  const splitMode = ref("auto");
  const splitField = ref("");
  const tabletConfigVisible = ref(false);
  const tableBatchSize = ref(null);
  const tableTabletSize = ref(null);
  const tableFilter = ref("");
  // 数仓(Doris/StarRocks)单表分片字段: 自动识别或手动指定（写入 tableOverrides, 随 table_list 输出 partition_column）
  const tableSplitMode = ref("auto");
  const tableSplitField = ref("");

  // 选择字段下拉：列出该表的主键字段（来自 listQueryPrimaryKeys 批量查询结果）
  const splitKeyFields = computed(() => {
    const table = (props.sourceTables || []).find(
      (t) => t.tableName === splitTableName.value
    );
    return (table?.primaryKeys || []).map((name) => ({ name }));
  });

  const splitFields = ref([]);
  const splitFieldsLoading = ref(false);
  const splitFieldsError = ref(false);
  let splitFieldsRequestId = 0;
  const splitFieldInvalid = computed(() => splitMode.value === "manual" && splitField.value &&
    !splitFieldsLoading.value && !splitFieldsError.value &&
    !splitFields.value.some((field) => field.name === splitField.value && field.supported));

  async function loadSplitFields() {
    const requestId = ++splitFieldsRequestId;
    const scope = detailScope.value;
    splitFields.value = [];
    splitFieldsLoading.value = true;
    splitFieldsError.value = false;
    try {
      const response = await columnsList({
        id: config.value.datasourceId,
        dbname: scope.dbName || undefined,
        sid: scope.schemaName || undefined,
        tableName: splitTableName.value,
      });
      if (requestId !== splitFieldsRequestId) return;
      splitFields.value = (response.data || []).map((column) => {
        const field = normalizeJdbcSplitField(column);
        if (mysqlSync.value) {
          field.supported = String(column.pkFlag) === "1" || column.primaryKey === true;
          field.unsupportedReason = "";
        }
        return field;
      }).filter((field) => field.name);
    } catch {
      if (requestId === splitFieldsRequestId) splitFieldsError.value = true;
    } finally {
      if (requestId === splitFieldsRequestId) splitFieldsLoading.value = false;
    }
  }

  watch(() => [config.value.datasourceId, config.value.database], () => {
    splitVisible.value = false;
  });
  watch(splitVisible, (visible) => {
    if (!visible) {
      splitFieldsRequestId++;
      splitFields.value = [];
      splitFieldsLoading.value = false;
    }
  });

  // 弹窗顶部来源表信息（QtDescriptionsInfo 数据源）
  const splitTableInfo = computed(() => {
    const table = (props.sourceTables || []).find(
      (t) => t.tableName === splitTableName.value
    );
    return {
      tableName: table?.tableName || splitTableName.value,
      tableComment: table?.tableComment || "",
      fieldCount: table?.fields?.length || table?.columnCount || null,
      primaryKeys: (table?.primaryKeys || []).join(",") || "未识别",
    };
  });

  const splitTableItems = [
    { key: "tableName", label: "来源表" },
    { key: "tableComment", label: "表描述" },
    { key: "fieldCount", label: "字段数" },
    { key: "primaryKeys", label: "主键字段" },
  ];

  function openSplitConfig(row) {
    if (props.readonly) return;
    splitTableName.value = row.tableName;
    if (props.connectorId === "doris" || props.connectorId === "starrocks") {
      const settings = Object.hasOwn(config.value.tableReadOptions || {}, row.tableName)
        ? config.value.tableReadOptions[row.tableName]
        : {};
      tableBatchSize.value = settings.fetchSize ?? null;
      tableTabletSize.value = settings.tabletSize ?? null;
      tableFilter.value = config.value.tableFilters[row.tableName] || "";
      const splitOverride = config.value.tableOverrides[row.tableName];
      tableSplitMode.value = splitOverride ? "manual" : "auto";
      tableSplitField.value = splitOverride || "";
      tabletConfigVisible.value = true;
      return;
    }
    const override = config.value.tableOverrides[row.tableName];
    splitMode.value = override ? "manual" : "auto";
    splitField.value = override || "";
    splitVisible.value = true;
    loadSplitFields();
  }

  /**
   * 保存数仓(Doris/StarRocks)单表读取覆盖项、分片字段和条件表达式。
   */
  function applyTabletConfig() {
    const name = splitTableName.value;
    if (tableSplitMode.value === "manual" && !tableSplitField.value) {
      ElMessage.warning("请选择分片字段");
      return;
    }
    const tableReadOptions = { ...config.value.tableReadOptions };
    const tableFilters = { ...config.value.tableFilters };
    const tableOverrides = { ...config.value.tableOverrides };
    const filter = tableFilter.value.trim();
    if (tableBatchSize.value == null && tableTabletSize.value == null) {
      delete tableReadOptions[name];
    } else {
      tableReadOptions[name] = { fetchSize: tableBatchSize.value, tabletSize: tableTabletSize.value };
    }
    if (filter) {
      tableFilters[name] = filter;
    } else {
      delete tableFilters[name];
    }
    if (tableSplitMode.value === "manual") {
      tableOverrides[name] = tableSplitField.value;
    } else {
      delete tableOverrides[name];
    }
    update({ tableReadOptions, tableFilters, tableOverrides });
    tabletConfigVisible.value = false;
  }

  function applySplitConfig() {
    if (splitMode.value === "manual") {
      if (splitFieldsLoading.value || splitFieldsError.value) {
        ElMessage.warning("请先成功加载字段列表");
        return;
      }
      if (splitField.value && !splitFields.value.some((field) => field.name === splitField.value && field.supported)) {
        ElMessage.warning("分片字段已失效或类型不支持，请重新选择");
        return;
      }
    }
    if (splitMode.value === "manual" && !splitField.value) {
      ElMessage.warning("请选择分片字段");
      return;
    }
    const overrides = { ...config.value.tableOverrides };
    if (splitMode.value === "manual") {
      overrides[splitTableName.value] = splitField.value;
    } else {
      delete overrides[splitTableName.value];
    }
    update({ tableOverrides: overrides });
    splitVisible.value = false;
  }

  // ── 按表过滤条件（列表行内编辑） ──

  /**
   * 行内输入框确认后回写过滤条件，留空表示删除该表配置
   * @param {string} tableName 表名
   * @param {string} value 输入值
   */
  function handleFilterInput(tableName, value) {
    const filters = { ...config.value.tableFilters };
    const trimmed = (value || "").trim();
    if (trimmed) {
      filters[tableName] = trimmed;
    } else {
      delete filters[tableName];
    }
    update({ tableFilters: filters });
  }

  /**
   * 批量回写过滤条件, 规则与 handleFilterInput 一致（trim 后为空即删除该表配置）, 只触发一次更新
   * @param {Object<string, string>} patch { 表名: 过滤条件 }
   */
  function handleBatchFilterChange(patch) {
    const filters = { ...config.value.tableFilters };
    Object.entries(patch || {}).forEach(([tableName, value]) => {
      const trimmed = (value || "").trim();
      if (trimmed) {
        filters[tableName] = trimmed;
      } else {
        delete filters[tableName];
      }
    });
    update({ tableFilters: filters });
  }

  /**
   * 批量恢复自动识别分片, 等同逐表在分片设置中选择「自动识别」
   * @param {string[]} tableNames 表名
   */
  function handleBatchSplitReset(tableNames) {
    const overrides = { ...config.value.tableOverrides };
    (tableNames || []).forEach((tableName) => delete overrides[tableName]);
    update({ tableOverrides: overrides });
  }

  async function validate() {
    if (!formRef.value) return false;
    if (sourceUsesSchema.value && config.value.datasourceId) {
      if (databaseLoading.value || !sourceDatabaseModel.value) {
        ElMessage.warning(databaseLoading.value ? "请等待来源数据库/模式加载完成" : "请选择来源数据库/模式");
        return false;
      }
    }
    if (
      config.value.syncScope === "all" &&
      !(fixedTableScope.value && Array.isArray(config.value.frozenTables)) &&
      (databaseLoading.value || tablesLoading.value || !lastTableScope)
    ) {
      ElMessage.warning("请等待来源表清单加载完成");
      return false;
    }
    if (
      config.value.syncScope === "selected" &&
      !config.value.selectedTables.length
    ) {
      ElMessage.warning("请至少选择一张同步表");
      return false;
    }
    if (config.value.syncScope === "all" && !displayTables.value.length) {
      ElMessage.warning("当前数据库/模式下没有可同步的表");
      return false;
    }
    if (mysqlSync.value) {
      if (advancedTableRef.value && !advancedTableRef.value.validate()) return false;
      try {
        validateMysqlSource(config.value, props.parallelism);
      } catch (error) {
        ElMessage.warning(error.message);
        return false;
      }
    }
    if (isWarehouse.value) {
      try {
        parseWarehouseInteger(config.value.fetchSize, "读取批次大小");
        if (config.value.tabletSize != null) parseWarehouseInteger(config.value.tabletSize, "Tablet 分片大小");
        if ((props.connectorId === "doris" || props.connectorId === "starrocks") && config.value.scanMemLimit != null) parseWarehouseInteger(config.value.scanMemLimit, "扫描内存上限");
        const rows = showWarehouseReadOptions.value ? advancedRows.value : config.value.advancedConfig;
        buildWarehouseAdvancedConfig(props.connectorId, "source", rows);
      } catch (error) {
        ElMessage.warning(error.message);
        return false;
      }
    }
    if (fixedTableScope.value && config.value.syncScope === "all" && config.value.frozenTables == null) {
      update({ frozenTables: getWarehouseTableNames(config.value, props.sourceTables) });
    }
    return formRef.value.validate().then(
      () => true,
      () => false
    );
  }

  function getData() {
    const form = { ...config.value };
    form.database_scope = resolveDatabaseScope();
    // 来源不支持的增量起点(如仅增量时旧数据存了指定时间)提交前回退到最新位置
    const capability = realtimeReadCapability.value;
    if (capability && !capability.startPoints.includes(form.startPoint)) {
      form.startPoint = "latest";
      form.startTime = "";
    }
    // 读取限速留空统一输出 null, 避免空字符串提交给后端 Integer 字段
    if (form.readRate === "") form.readRate = null;
    // 快照读取参数只在「首次全量 + 增量」时成立, 其余读取方式不提交
    if (form.readMode !== "initial") {
      delete form.enableConcurrentRead;
      delete form.splitSize;
      if (!mysqlSync.value) {
        delete form.incrementalParallelism;
        delete form.readRate;
      }
    }
    if (["oracle", "oceanbase_oracle", "dm8"].includes(props.connectorId) && !form.database_scope.schemaName) {
      // 这几种连接的元数据接口会把单层模式名放在 dbName 中。
      const scope = databaseOptions.value.find((option) => option.value === form.database);
      const target = datasource.find(form.datasourceId);
      const connection = target ? parseDatasourceConfig(target) : form.datasourceConfig;
      const database = getJdbcReplicaConnectionDatabase(props.connectorId, connection);
      if (scope?.dbName && database) {
        form.database_scope = { dbName: database, schemaName: scope.dbName };
      }
    }
    // StarRocks 整库同步不提供自动发现表，提交参数不再携带该开关。
    if (props.connectorId === "starrocks") delete form.autoDiscover;
    else if (!isWarehouse.value && !supportsJdbcReplicaAutoDiscover(props.connectorId)) form.autoDiscover = false;
    if (fixedTableScope.value) {
      if (form.syncScope === "all") form.frozenTables = getWarehouseTableNames(form, props.sourceTables);
    }
    // 旧任务可能在「全部表」下仍带着切换前的勾选, 保存时一并清掉
    if (form.syncScope === "all") form.selectedTables = [];
    if (showWarehouseReadOptions.value) {
      form.advancedConfig = advancedRows.value;
      form.warehouseAdvancedInitialized = true;
    }
    return form;
  }

  /**
   * 读取 StarRocks 各来源表的真实字段，用于组装逐表 Schema。
   * @param {Object} form 已校验的来源配置。
   * @returns {Promise<Object>} 表名到字段数组的映射。
   * @throws {Error} 字段查询失败。
   */
  async function loadSourceSchemas(form) {
    // 字段接口须带库名与模式名, 否则后端按连接默认库取元数据
    const database = form.database_scope?.dbName || form.database;
    const sourceSchema = form.database_scope?.schemaName || undefined;
    const names = getWarehouseTableNames(form, props.sourceTables);
    const result = Object.create(null);
    for (let offset = 0; offset < names.length; offset += 6) {
      await Promise.all(names.slice(offset, offset + 6).map(async (tableName) => {
        const response = await columnsList({ id: form.datasourceId, dbname: database, sid: sourceSchema, tableName }).catch(() => null);
        const fields = response?.data;
        if (!Array.isArray(fields) || !fields.length) throw new Error(`未获取 StarRocks 表 ${tableName} 的字段结构`);
        result[tableName] = fields.map((field) => ({
          name: field.engName,
          type: field.columnType,
          precision: field.columnLength == null ? null : Number(field.columnLength),
          scale: field.columnScale == null ? null : Number(field.columnScale),
          primaryKey: String(field.pkFlag) === "1",
        }));
      }));
    }
    return result;
  }

  return {
    config,
    dataCategoryLabel,
    dataTypeTagColor,
    dataCategoryIcon,
    dataTypeLabel,
    currentDatasourceType,
    rules,
    mysqlSync,
    advancedTableRef,
    showRealtimeServerId,
    serverIdTip,
    showRealtimeReadConfig,
    readModeOptions: REALTIME_READ_MODE_OPTIONS,
    startPointOptions,
    showIncrementalStart,
    showSnapshotReadConfig,
    showStartTime,
    handleReadModeChange,
    handleStartPointChange,
    datasource,
    handleDatasourceChange,
    handleDatabaseChange,
    sourceDatabaseModel,
    databaseTree,
    databaseLoading,
    bind,
    syncScopeTip,
    handleSyncScopeChange,
    showAutoDiscover,
    showAllTableRefresh,
    tablesLoading,
    refreshWarehouseTables,
    displayTables,
    openTablePicker,
    handleRemoveTable,
    openTableDetail,
    openSplitConfig,
    handleFilterInput,
    handleBatchFilterChange,
    handleBatchSplitReset,
    loadTableColumns,
    pickerVisible,
    applyTablePicker,
    detailVisible,
    detailTable,
    detailScope,
    splitVisible,
    applySplitConfig,
    splitTableInfo,
    splitTableItems,
    splitMode,
    splitKeyFields,
    splitFields,
    splitFieldsLoading,
    splitFieldsError,
    splitFieldInvalid,
    loadSplitFields,
    splitField,
    formRef,
    validate,
    getData,
    tabletConfigVisible,
    applyTabletConfig,
    splitTableName,
    tableBatchSize,
    tableTabletSize,
    tableFilter,
    tableSplitMode,
    tableSplitField,
    advancedRows,
    update,
    loadSourceSchemas,
  };
}

/**
 * 管理离线整库目标库、命名映射和写入配置。
 * @param {Object} props 表单属性。
 * @param {Function} emit 表单事件回调。
 * @returns {Object} 表单状态、事件和向导接口。
 */
export function useOfflineOutputState(props, emit) {
  const { config, update, bind } = useModelForm(
    props,
    emit,
    DEFAULT_OFFLINE_SINK_CONFIG
  );

  const formRef = ref(null);
  const advancedTableRef = ref(null);
  const isWarehouse = computed(() => Object.hasOwn(WAREHOUSE_TYPES, props.connectorId));
  const advancedRows = computed(() => getWarehouseAdvancedRows(props.connectorId, "sink", config.value));
  // 按 draftJson 的 targetType 精确筛选: config.datasourceType 是什么就传什么
  const datasource = useDatasourceOptions(
    () => (config.value.datasourceType ? [config.value.datasourceType] : [])
  );

  const currentDatasourceType = computed(
    () => config.value.datasourceType || props.connectorId
  );
  const dataTypeLabel = computed(() =>
    getDatasourceTypeLabel(currentDatasourceType.value)
  );
  const dataTypeTagColor = computed(() =>
    getDatasourceTypeTagColor(currentDatasourceType.value)
  );
  const dataCategoryIcon = computed(() =>
    getDatasourceCategoryIcon(currentDatasourceType.value)
  );
  const targetCategoryLabel = computed(() =>
    getDatasourceCategoryLabel(currentDatasourceType.value)
  );

  const targetConnection = computed(() => {
    const selected = datasource.find(config.value.datasourceId);
    return selected ? parseDatasourceConfig(selected) : config.value.datasourceConfig || {};
  });

  const targetUsesSchema = computed(() => usesOfflineDatabaseSchema(props.connectorId));
  const {
    databaseOptions: discoveredDatabases,
    databaseScopes: discoveredScopes,
    databaseTree: targetDatabaseTree,
    databaseLoading,
    loadDatabaseOptions,
  } = useDatabaseScopeOptions(config, update, {
    databasesOnly: true,
    targetMode: targetUsesSchema,
    filterTargetScopes: (rows) => getOfflineDatabaseScopes(props.connectorId, rows, targetConnection.value),
  });

  watch([() => config.value.datasourceId, targetUsesSchema], ([id]) => loadDatabaseOptions(id), { immediate: true });

  const targetDatabaseScope = computed(() => {
    const { targetDatabase, targetSchema } = config.value;
    return discoveredScopes.value.find(({ dbName, schemaName }) =>
      dbName === targetDatabase && schemaName === targetSchema
    );
  });

  // 编辑详情中的连接参数会由数据源列表补齐，列表与模式接口可能先后返回。
  watch([
    targetConnection,
    discoveredScopes,
    databaseLoading,
    () => config.value.targetDatabase,
    () => config.value.targetSchema,
  ], () => {
    if (!targetUsesSchema.value || databaseLoading.value) return;
    const { targetDatabase, targetSchema } = config.value;
    if (targetSchema) return;
    const preferred = findDefaultOfflineDatabaseScope(
      props.connectorId, discoveredScopes.value, targetConnection.value, targetDatabase,
    );
    if (preferred) {
      update({ targetDatabase: preferred.dbName, targetSchema: preferred.schemaName });
    }
  });

  const isJdbcTarget = computed(() => isJdbcReplicaConnector(props.connectorId));
  // dm8 与输入端同口径：目标库下拉枚举接口返回的全部模式，不再锁定连接库名
  const connectionDatabaseOnly = computed(() => ["oracle", "oceanbase_oracle"].includes(props.connectorId));
  const configuredDatabase = computed(() =>
    getJdbcReplicaConnectionDatabase(props.connectorId, targetConnection.value)
  );

  const databaseOptions = computed(() => {
    if (!config.value.datasourceId) return [];
    if (props.connectorId === "oracle") {
      return [...new Set(discoveredScopes.value
        .map((scope) => scope.schemaName || scope.dbName)
        .filter(Boolean))];
    }
    if (connectionDatabaseOnly.value && configuredDatabase.value) return [configuredDatabase.value];
    const names = discoveredDatabases.value.map((option) => option.value);
    return [
      ...new Set([...names, configuredDatabase.value, !isJdbcTarget.value && config.value.targetDatabase].filter(Boolean)),
    ];
  });

  // Oracle 此处选择模式；连接 SID 仍保留在 datasourceConfig 中。
  watch(
    () => [databaseOptions.value, databaseLoading.value, config.value.targetDatabase],
    () => {
      if (props.connectorId !== "oracle" || databaseLoading.value) return;
      const names = databaseOptions.value;
      if (!names.includes(config.value.targetDatabase)) {
        const database = names[0] || "";
        if (config.value.targetDatabase !== database) update({ targetDatabase: database });
      }
    },
    { immediate: true }
  );

  function resolveTargetDatabase() {
    if (targetUsesSchema.value) return targetDatabaseScope.value?.dbName || "";
    if (props.connectorId === "oracle") {
      return databaseOptions.value.includes(config.value.targetDatabase) ? config.value.targetDatabase : "";
    }
    if (connectionDatabaseOnly.value) return configuredDatabase.value;
    const database = config.value.targetDatabase;
    if (databaseOptions.value.includes(database)) return database;
    const candidates = new Set(discoveredScopes.value
      .filter((scope) => scope.schemaName === database && scope.dbName)
      .map((scope) => scope.dbName));
    return candidates.size === 1 ? candidates.values().next().value : "";
  }

  const showPrefix = computed(() =>
    ["prefix", "both"].includes(config.value.namingRule)
  );
  const showSuffix = computed(() =>
    ["suffix", "both"].includes(config.value.namingRule)
  );

  /**
   * 表名规则单选绑定: 切换规则时清空新规则不使用的表名前/后缀, 避免残留值在切回规则时复现
   * @returns {Object} el-radio-group 绑定
   */
  const namingRuleBind = computed(() => ({
    modelValue: config.value.namingRule,
    "onUpdate:modelValue": (value) => {
      const patch = { namingRule: value };
      if (!["prefix", "both"].includes(value)) patch.prefix = "";
      if (!["suffix", "both"].includes(value)) patch.suffix = "";
      update(patch);
    },
  }));

  const tableStructureTip = computed(() => {
    if (config.value.tableStructure === "auto")
      return "目标表不存在时按来源结构自动创建，目标账号需具备建表权限。";
    if (config.value.tableStructure === "recreate")
      return isWarehouse.value
        ? '<strong class="text-danger">将删除并重建预览中涉及的目标表。</strong>此策略仅支持追加写入。'
        : "每次运行先删除并重建目标表，会清空已有数据，请谨慎使用。";
    return "仅写入已存在的目标表，启动时检查缺表则报错。";
  });

  const writeModeTip = computed(() => {
    if (config.value.writeMode === "upsert")
      return isWarehouse.value
        ? `仅使用已有表，按${props.connectorId === "doris" ? " Doris Unique Key " : " StarRocks Primary Key "}匹配并写入。`
        : "按主键或唯一键更新已有记录、插入新记录，目标表需有对应主键或唯一约束。";
    if (config.value.writeMode === "overwrite")
      return isWarehouse.value
        ? '<strong class="text-danger">写入前清空预览中涉及的目标整表。</strong>来源过滤未读取的数据也会被清空。'
        : "写入前清空目标表数据，再全量写入。";
    if (isWarehouse.value) return "保留已有数据，同键行为遵循目标表模型。";
    return "直接追加写入，不处理主键冲突，适合无主键表或已清空的目标表。";
  });

  // 目标表清单展示文案
  const WRITE_MODE_LABELS = { append: "追加写入", upsert: "更新写入", overwrite: "覆盖写入" };
  const SCHEMA_MODE_LABELS = {
    auto: "目标表不存在时自动创建",
    existing: "仅使用已有表",
    recreate: "删除并重建目标表",
  };
  const writeModeLabel = computed(() => WRITE_MODE_LABELS[config.value.writeMode] || "");
  const schemaModeLabel = computed(() => SCHEMA_MODE_LABELS[config.value.tableStructure] || "");

  const activeTables = computed(() => {
    const all = props.sourceTables || [];
    if (props.syncScope === "all" && Array.isArray(props.frozenTables)) {
      return props.frozenTables.map((tableName) => ({ tableName }));
    }
    if (props.syncScope === "all") return all;
    // 用 Set 判断已选, 避免表数 × 已选数的线性查找(上万张表时会卡死页面)
    const selected = new Set(props.selectedTables);
    return all.filter((t) => selected.has(t.tableName));
  });

  /**
   * 按当前命名规则拼接目标表名
   * @param {String} tableName 来源表名
   * @returns {String} 目标表名
   */
  function targetName(tableName) {
    return getWarehouseTargetName(config.value, tableName);
  }

  // 来源表按表名索引: 目标表清单逐行按表名取来源行, 避免每行都在全量表中线性查找。
  // 只记录同名表第一次出现的行, 与原 Array.find 取第一个匹配项的口径一致
  const sourceTableMap = computed(() => {
    const map = new Map();
    for (const table of props.sourceTables || []) {
      if (!map.has(table.tableName)) map.set(table.tableName, table);
    }
    return map;
  });

  // 来源主键在「同步表配置」步骤已批量查询并回填到 sourceTables, 目标表清单直接消费, 不再重复请求
  const sourcePkMap = computed(() => {
    const map = new Map();
    for (const table of props.sourceTables || []) {
      if (Array.isArray(table.primaryKeys)) {
        map.set(table.tableName, table.primaryKeys.filter(Boolean));
      }
    }
    return map;
  });

  // 历史草稿兼容: 来源主键回填后清理被烘焙进覆盖项的自动识别模型
  function cleanLegacyOverrides() {
    if (props.connectorId === "starrocks") return;
    cleanLegacyModelOverrides(sourcePkMap.value);
  }
  onMounted(cleanLegacyOverrides);
  watch(() => props.sourceTables, cleanLegacyOverrides);

  /**
   * 清理历史草稿里被烘焙进覆盖项的自动识别模型:
   * 无来源主键且键字段为空的 unique 覆盖视为旧版残留, 去掉模型覆盖回到「空 + 待处理」
   * @param {Map<string, string[]>} pkMap 来源主键查询结果
   */
  function cleanLegacyModelOverrides(pkMap) {
    const overrides = config.value.sinkTableOverrides || {};
    const cleaned = {};
    let changed = false;
    for (const [name, override] of Object.entries(overrides)) {
      const isLegacy =
        override &&
        override.model === "unique" &&
        !(override.keyFields || []).length &&
        !(pkMap.get(name) || []).length;
      if (!isLegacy) {
        cleaned[name] = override;
        continue;
      }
      changed = true;
      const rest = { ...override };
      delete rest.model;
      if (rest.targetName || rest.writeMode || (rest.keyFields || []).length) {
        cleaned[name] = rest;
      }
    }
    if (changed) update({ sinkTableOverrides: cleaned });
  }

  const targetTableSet = ref(null);
  const targetTableMetadata = ref(null);
  const matchWarehouseModels = computed(() =>
    props.connectorId === "starrocks" || Object.hasOwn(WAREHOUSE_TYPES, props.sourceConnectorId)
  );
  const savedTableMatches = computed(() => {
    const saved = config.value.savedTableMatches;
    if (props.connectorId !== "starrocks" || !Array.isArray(saved?.rows) ||
        saved.scope !== getStarRocksMatchScope(props.sourceForm, config.value)) return new Map();
    return new Map(saved.rows.map((row) => [row.sourceTable, row]));
  });
  const targetMetadataError = ref("");
  const targetMatching = ref(false);
  // 逐表覆盖了目标表名时, 存在性/键查询按最终表名执行
  const targetNames = computed(() => activeTables.value.map(({ tableName }) => {
    const overrides = config.value.sinkTableOverrides || {};
    const override = Object.hasOwn(overrides, tableName) ? overrides[tableName] : null;
    const customName = String(override?.targetName || "").trim();
    return customName || targetName(tableName);
  }));
  let metadataRequest = 0;
  let metadataScope = "";
  // 目标库表清单缓存: 目标数据源/库不变时复用, 避免改表名规则等操作反复请求 tableList
  let targetTableCache = { scope: "", promise: null };

  /**
   * 读取目标库表名集合; 同一数据源+库复用已请求结果(含进行中的请求)。
   * @param {string} datasourceId 目标数据源 ID
   * @param {string} targetDatabase 目标库名
   * @param {string} scope 数据源+库缓存键
   * @returns {Promise<Set<string>>} 目标库表名集合
   */
  function fetchTargetTableNames(datasourceId, targetDatabase, scope) {
    if (targetTableCache.scope === scope && targetTableCache.promise) return targetTableCache.promise;
    let promise;
    promise = getTablesByDataSourceId({ datasourceId, dbName: targetDatabase }, -1)
      .then((response) => {
        if (!Array.isArray(response?.data)) throw new Error("目标表清单响应无效");
        return new Set(response.data.map(({ tableName }) => tableName));
      })
      .catch((error) => {
        // 请求失败不缓存, 下次重新请求
        if (targetTableCache.promise === promise) targetTableCache = { scope: "", promise: null };
        throw error;
      });
    targetTableCache = { scope, promise };
    return promise;
  }

  const targetMetadataCache = new Map();

  async function fetchTargetTableMetadata(datasourceId, targetDatabase, scope, tableNames, refresh, request) {
    if (!targetMetadataCache.has(scope)) targetMetadataCache.set(scope, new Map());
    const cache = targetMetadataCache.get(scope);
    const includeTableModel = matchWarehouseModels.value;
    const missing = tableNames.filter((name) => refresh || cache.get(name)?.status !== "ok");
    if (missing.length) {
      if (includeTableModel) {
        const rows = await loadWarehouseTableModels(datasourceId, targetDatabase, missing, () => request === metadataRequest);
        if (request !== metadataRequest) return new Map();
        for (const name of missing) {
          if (rows.has(name)) cache.set(name, rows.get(name));
          else cache.delete(name);
        }
      } else {
        const response = await listQueryPrimaryKeys({
          id: datasourceId,
          dbName: targetDatabase,
          tableNameList: missing,
        });
        if (request !== metadataRequest) return new Map();
        if (!Array.isArray(response?.data)) throw new Error("目标表键字段响应无效");
        missing.forEach((name, index) => {
          const keys = response.data[index];
          if (Array.isArray(keys)) cache.set(name, { keyFields: keys, status: "ok" });
        });
      }
    }
    const result = new Map();
    for (const name of tableNames) {
      if (cache.has(name)) result.set(name, cache.get(name));
    }
    return result;
  }

  /**
   * 从目标库读取存在性，并查询目标表键字段。查询结果仅供预览。
   * @returns {Promise<void>}
   */
  async function loadTargetMetadata(selectedNames = null) {
    const request = ++metadataRequest;
    if (!selectedNames) {
      targetTableSet.value = null;
      targetTableMetadata.value = null;
    }
    targetMatching.value = false;
    targetMetadataError.value = "";
    const { datasourceId, targetDatabase } = config.value;
    // 换数据源/库时先清空, 避免用旧库结果判定新库; 仅表名变化时保留上一次结果直到新结果返回
    const scope = `${datasourceId}|${targetDatabase}|${matchWarehouseModels.value}`;
    if (scope !== metadataScope) {
      metadataScope = scope;
      targetTableSet.value = null;
      targetTableMetadata.value = null;
    }
    if (!isWarehouse.value || !datasourceId || !targetDatabase || !targetNames.value.length) return;
    const names = [...new Set(targetNames.value)];
    const existingOnly = config.value.tableStructure === "existing";
    targetMatching.value = existingOnly;
    try {
      if (selectedNames && matchWarehouseModels.value) targetTableCache = { scope: "", promise: null };
      const existing = await fetchTargetTableNames(datasourceId, targetDatabase, scope);
      if (request !== metadataRequest) return;
      targetTableSet.value = existing;
      const metadata = new Map([...(targetTableMetadata.value || [])].filter(([name]) =>
        existing.has(name) && !selectedNames?.has(name)
      ));
      targetTableMetadata.value = metadata;
      const existingNames = names.filter((name) => existing.has(name) && (!selectedNames || selectedNames.has(name)));
      if (!existingNames.length) return;
      const loaded = await fetchTargetTableMetadata(
        datasourceId, targetDatabase, scope, existingNames, Boolean(selectedNames && matchWarehouseModels.value), request,
      );
      if (request !== metadataRequest) return;
      targetTableMetadata.value = new Map([...metadata, ...loaded]);
    } catch {
      if (request !== metadataRequest) return;
      targetMetadataError.value = "无法查询目标库元数据，请检查连接后重试";
    } finally {
      if (request === metadataRequest) targetMatching.value = false;
    }
  }

  // 目标元数据查询中: 供清单展示 loading, 避免表模型/状态在刷新过程中反复跳动
  const metadataLoading = ref(false);

  // 存在性/主键只与数据源、库、目标表名有关; 切换「目标表处理」「写入方式」或改逐表模型/键字段不应重新查询数据库。
  // 依赖必须拼成字符串按值比较: 数组 getter 每次返回新引用, 会让逐表覆盖项变化也触发重新查询并闪现 loading。
  const targetMetadataKey = computed(() =>
    [
      config.value.datasourceId,
      config.value.targetDatabase,
      JSON.stringify(targetNames.value),
      isWarehouse.value,
      matchWarehouseModels.value,
    ].join("|")
  );
  let targetMetadataLoading = null;
  watch(
    targetMetadataKey,
    async () => {
      const current = loadTargetMetadata();
      targetMetadataLoading = current;
      metadataLoading.value = true;
      try {
        await current;
      } finally {
        // 并发重载时只由最后一次请求关闭 loading
        if (targetMetadataLoading === current) metadataLoading.value = false;
      }
    },
    { immediate: true },
  );

  const showJdbcTargetTables = computed(() =>
    isJdbcTarget.value && config.value.tableStructure === "existing"
  );
  const jdbcTargetAutoDiscover = computed(() =>
    props.syncScope === "all" && props.sourceForm?.autoDiscover === true &&
    supportsJdbcReplicaAutoDiscover(props.sourceConnectorId)
  );
  const jdbcSourceNames = computed(() => {
    if (isMysqlSync(props.sourceConnectorId, props.connectorId)) {
      const selected = new Set(props.selectedTables || []);
      return (props.sourceTables || []).filter(row => row.primaryKeys?.length !== 0 &&
        (props.syncScope === "all" || selected.has(row.tableName))).map(row => row.tableName);
    }
    if (props.syncScope !== "all") return [...new Set(props.selectedTables || [])].filter(Boolean);
    const sourceTables = props.sourceTables || [];
    if (isJdbcReplicaConnector(props.sourceConnectorId)) {
      return sourceTables.map(({ tableName }) => tableName);
    }
    return getWarehouseTableNames(props.sourceForm || {}, sourceTables);
  });
  const jdbcTargetScope = computed(() => {
    if (!showJdbcTargetTables.value || !jdbcSourceNames.value.length) return null;
    if (targetUsesSchema.value && databaseLoading.value) return null;
    const { datasourceId } = config.value;
    const dbName = resolveTargetDatabase();
    if (!datasourceId || !dbName) return null;
    // Oracle / 达梦的表清单接口以 dbName 接收 owner，使用页面选中的目标模式。
    if (["oracle", "dm8"].includes(props.connectorId)) return { datasourceId, dbName };

    const sourceForm = props.sourceForm || {};
    const schemaName = targetUsesSchema.value ? targetDatabaseScope.value?.schemaName : sourceForm.database_scope?.schemaName;
    if (!jdbcReplicaSinkUsesSchema(props.connectorId, sourceForm)) {
      return { datasourceId, dbName };
    }
    if (!schemaName) return null;
    if (connectionDatabaseOnly.value) {
      // Oracle 系的表清单接口用 dbName 接收 owner，连接实例取数据源配置。
      return { datasourceId, dbName: schemaName };
    }
    return { datasourceId, dbName, schemaName };
  });
  const jdbcTargetScopeKey = computed(() => JSON.stringify(jdbcTargetScope.value));
  const jdbcTableMetadata = ref(null);
  let jdbcMetadataRequest = 0;

  async function loadJdbcTargetTables() {
    const request = ++jdbcMetadataRequest;
    const scope = jdbcTargetScope.value;
    const scopeKey = jdbcTargetScopeKey.value;
    jdbcTableMetadata.value = null;
    if (!scope) return;

    jdbcTableMetadata.value = { scopeKey, status: "loading" };
    try {
      const response = await getTablesByDataSourceId(scope, -1);
      if (request !== jdbcMetadataRequest || scopeKey !== jdbcTargetScopeKey.value) return;
      if (!Array.isArray(response?.data)) throw new Error("目标表清单响应无效");
      const names = new Set(response.data.map(({ tableName }) => tableName));
      jdbcTableMetadata.value = { scopeKey, status: "ready", names };
    } catch {
      if (request === jdbcMetadataRequest && scopeKey === jdbcTargetScopeKey.value) {
        jdbcTableMetadata.value = { scopeKey, status: "error" };
      }
    }
  }

  watch(jdbcTargetScopeKey, loadJdbcTargetTables, { immediate: true });

  const jdbcTargetMetadata = computed(() =>
    jdbcTableMetadata.value?.scopeKey === jdbcTargetScopeKey.value ? jdbcTableMetadata.value : null
  );
  const jdbcTargetRows = computed(() => {
    if (!showJdbcTargetTables.value) return [];
    const metadata = jdbcTargetMetadata.value;
    const sourceForm = props.sourceForm || {};
    const schema = targetUsesSchema.value ? targetDatabaseScope.value?.schemaName
      // 达梦目标表写入时带所选模式前缀，清单展示与实际写入保持一致
      : props.connectorId === "dm8" ? resolveTargetDatabase()
      : jdbcReplicaSinkUsesSchema(props.connectorId, sourceForm) ? sourceForm.database_scope?.schemaName : "";
    return jdbcSourceNames.value.map((sourceTable) => {
      const name = targetName(sourceTable);
      const status = metadata?.status === "ready"
        ? (metadata.names.has(name) ? "exists" : "missing")
        : (metadata?.status === "loading" ? "loading" : "unknown");
      return { sourceTable, targetTable: schema ? `${schema}.${name}` : name, status };
    });
  });

  // 键字段下拉选项缓存: 来源表行 fields 为空时按表懒加载字段结构
  const sinkFieldCache = ref(new Map());
  const sourceMetadataScope = computed(() => {
    const source = props.sourceForm || {};
    return getOfflineMetadataScope(props.sourceConnectorId, {
      dbName: source.database_scope?.dbName || source.database,
      schemaName: source.database_scope?.schemaName,
    });
  });
  const sourceFieldScope = computed(() => {
    const source = props.sourceForm || {};
    return JSON.stringify([
      source.datasourceId,
      sourceMetadataScope.value.dbName,
      sourceMetadataScope.value.schemaName,
    ]);
  });
  watch(sourceFieldScope, () => { sinkFieldCache.value = new Map(); }, { flush: "sync" });

  /**
   * 目标表清单行: 补充表模型、键字段、写入方式、覆盖标记与校验状态。
   * 表模型口径: 逐表覆盖 > 有主键时默认主键/唯一键模型; 无主键保持为空, 由人工指定。
   */
  const targetRows = computed(() => activeTables.value.map((row, index) => {
    const source = sourceTableMap.value.get(row.tableName) || null;
    const overrides = config.value.sinkTableOverrides || {};
    const override = Object.hasOwn(overrides, row.tableName) ? overrides[row.tableName] || {} : null;
    const customName = String(override?.targetName || "").trim();
    const writeMode = override?.writeMode || config.value.writeMode;
    // 显式写入的键字段(含空数组)优先, 未写入时按模型取识别结果
    const hasOverrideKeys = Array.isArray(override?.keyFields);
    const overrideKeys = hasOverrideKeys ? override.keyFields.filter(Boolean) : [];
    const name = targetNames.value[index];
    const isStarRocks = props.connectorId === "starrocks";
    const targetTable = customName || name;
    const savedRow = savedTableMatches.value.get(row.tableName);
    const savedMatch = savedRow?.targetTable === targetTable ? savedRow : null;
    const exists = targetTableSet.value?.has(targetTable);
    const knownExist = exists === true;
    const existingOnly = config.value.tableStructure === "existing";
    // 字段结构: 来源表行自带优先, 否则取键字段懒加载缓存(明细模型排序键依赖字段类型)
    const fields = Array.isArray(source?.fields) && source.fields.length
      ? source.fields
      : sinkFieldCache.value.get(row.tableName) || [];
    // 来源主键: 优先进入清单时的批量查询结果, 未查到时回退来源表行已回填的主键
    const sourceKeys = sourcePkMap.value.get(row.tableName) ?? savedMatch?.sourceKeys;
    const pks = sourceKeys || [];
    const targetMetadata = targetTableMetadata.value?.get(targetTable);
    const targetRowKeys = isStarRocks && targetMetadata?.tableModel === "duplicate"
      ? targetMetadata.sortKeyFields || []
      : targetMetadata?.keyFields || [];
    const useTargetModel = matchWarehouseModels.value && knownExist;
    const defaultKeyModel = isStarRocks ? "primary" : "unique";
    const sourceModel = source?.warehouseMetadata?.tableModel;
    let autoModel = (knownExist ? targetRowKeys : pks).length ? defaultKeyModel : "";
    if (useTargetModel) {
      autoModel = targetMetadata?.tableModel || savedMatch?.model || (isStarRocks ? override?.model : "") || "";
    } else if (!knownExist && sourceModel === "duplicate") {
      autoModel = "duplicate";
    } else if (!knownExist && isStarRocks && sourceModel === "unique" && props.sourceConnectorId === "starrocks") {
      autoModel = "unique";
    }
    if (!knownExist && !autoModel) autoModel = savedMatch?.model || "";
    const model = useTargetModel ? autoModel : override?.model || autoModel;
    const createDuplicate = !knownExist && !existingOnly && model === "duplicate";
    let keyFields = knownExist ? targetRowKeys : [];
    if (useTargetModel && isStarRocks && !targetMetadata?.tableModel) {
      keyFields = savedMatch?.keyFields || overrideKeys;
    } else if (!useTargetModel && hasOverrideKeys) {
      keyFields = overrideKeys;
    } else if (!knownExist && (model === "unique" || model === "primary")) {
      keyFields = pks.length ? pks : model === savedMatch?.model && !savedMatch.manualKeys ? savedMatch.keyFields : [];
    }
    const primaryFields = isStarRocks && model === "primary" && !knownExist && fields.length
      ? fields.map(normalizeSinkField)
      : [];
    const primaryKeyIssue = primaryFields.length ? getPrimaryKeyIssue(keyFields, primaryFields) : "";
    if (primaryKeyIssue && !hasOverrideKeys) keyFields = [];
    const issues = [];
    // 自动建表才需要键字段: 仅使用已有表沿用目标端结构与键
    if (config.value.tableStructure === "auto" && !knownExist) {
      if (!model) issues.push(sourceModel === "aggregate"
        ? "来源表为聚合模型，请指定目标表模型和键字段"
        : "未发现来源主键，请指定表模型和键字段");
      if (model === "unique" && !keyFields.length) issues.push("唯一键模型缺少键字段");
      if (model === "primary") {
        if (primaryKeyIssue) issues.push(primaryKeyIssue);
        else if (!keyFields.length) issues.push("主键模型缺少键字段");
      }
    }
    // 仅使用已有表且确认目标表不存在: 行内置为待处理, 清单里给出改回自动创建的引导
    if (config.value.tableStructure === "existing" && exists === false) {
      issues.push("仅使用已有表，目标表不存在");
    }
    const includesSourcePrimaryKey = pks.length > 0 && pks.every((key) => keyFields.includes(key));
    if (!knownExist && keyFields.length && (
      (isStarRocks && model === "primary" && !includesSourcePrimaryKey) ||
      (model === "unique" && pks.length && !keyFields.every((key) => pks.includes(key)))
    )) {
      issues.push("人工指定键字段尚未验证唯一性");
    }
    const overridden = Boolean(
      customName || override?.model || override?.writeMode || overrideKeys.length
    );
    // 人工修改模型或指定键字段归为已指定，缺关键信息归为待处理。
    const specifiedKeys = hasOverrideKeys && overrideKeys.length > 0;
    const modelPresent = Boolean(model);
    const autoAdapted =
      modelPresent && !override?.model && !specifiedKeys && model === autoModel;
    const targetModelReady = modelPresent && (
      (model !== "primary" && model !== "unique") || keyFields.length > 0
    );
    let status;
    if (useTargetModel) {
      status = targetModelReady ? "自动适配" : "待处理";
    } else if (existingOnly) {
      // 仅使用已有表: 目标表存在即视为可直接复用, 不再要求模型/键字段
      status = exists === true ? "自动适配" : "待处理";
    } else if (knownExist) {
      if (!modelPresent || !keyFields.length) status = "待处理";
      else status = autoAdapted ? "自动适配" : "已指定";
    } else if (primaryKeyIssue || !modelPresent) {
      status = "待处理";
    } else if (specifiedKeys) {
      status = "已指定";
    } else if ((!createDuplicate && !keyFields.length) || issues.length) {
      status = "待处理";
    } else {
      status = autoAdapted ? "自动适配" : "已指定";
    }
    return {
      sourceTable: row.tableName,
      comment: source?.tableComment || "",
      fieldCount: fields.length || source?.columnCount || null,
      fields,
      primaryKeyIssue,
      ruleTargetTable: targetName(row.tableName),
      targetTable,
      model,
      keyFields,
      // 来源主键(切换模型时作为唯一键候选)
      declaredKeys: pks,
      recognizedKeyFields: model === "unique" || model === "primary" ? pks : [],
      writeMode,
      override,
      knownExist,
      exists,
      showExistingMetadata: useTargetModel,
      // 无主键表统计口径: 来源主键为空(与原型 statNoKey 一致), 与识别出的排序键无关
      hasSourceKey: pks.length > 0,
      sourceKeyKnown: Array.isArray(sourceKeys),
      reason:
        useTargetModel
          ? targetModelReady
            ? targetMetadata?.tableModel ? "已识别目标表模型，沿用目标结构" : "已回显保存的目标表模型和键字段"
            : "无法识别目标表模型或键字段，请重新匹配"
          : existingOnly
            ? exists === true
              ? "已比对到目标表，沿用目标结构"
              : exists === false
                ? "仅使用已有表，目标表不存在"
                : "等待比对目标库表，目标表存在性未确认"
            : knownExist
              ? modelPresent
                ? "已存在目标表，沿用目标结构"
                : "已有目标表未发现主键，请指定表模型和键字段"
              : override?.model
                ? "用户指定表模型"
                : sourceModel
                  ? issues[0] || "已识别来源表模型"
                  : pks.length
                    ? "检测到来源主键"
                    : "未发现来源主键，需人工指定表模型",
      issues,
      status,
      overridden,
    };
  }));

  function getPrimaryKeyIssue(keys, fields) {
    for (const key of keys) {
      const field = fields.find(({ name }) => name === key);
      const issue = getStarRocksCreateKeyIssue(field, "PRIMARY", { allowNullableSourcePrimaryKey: true });
      if (issue) return `主键字段 ${key}：${issue}`;
    }
    return "";
  }

  // 目标表清单校验: 点「下一步」时汇总, 与原型 issue()/checkGlobal() 口径一致
  // strict=false 供「下一步」使用: 元数据未返回的表先放行, 提交时统一严格校验
  function collectTableIssues(strict) {
    if (!isWarehouse.value) return [];
    const issues = [];
    const counts = new Map();
    // 键字段/表模型只在自动建表时生效; 仅使用已有表沿用目标端结构与键
    const autoCreate = config.value.tableStructure === "auto";
    const targetConfirmed = targetTableSet.value != null;
    for (const row of targetRows.value) {
      const targetName = String(row.targetTable || "");
      const key = targetName.toLowerCase();
      counts.set(key, (counts.get(key) || 0) + 1);
      if (config.value.tableStructure === "existing" && row.exists === false) {
        issues.push(`${row.sourceTable}：仅使用已有表，目标表不存在`);
      }
      if (!autoCreate || row.knownExist) continue;
      // 非严格模式: 目标表存在性或来源主键尚未确认时, 表模型/键字段结论可能是误判
      if (!strict && !targetConfirmed) continue;
      if (!strict && !row.sourceKeyKnown && row.model !== "duplicate") continue;
      if (!row.model) {
        issues.push(`${row.sourceTable}：请指定目标表模型和键字段`);
        continue;
      }
      if (row.primaryKeyIssue) {
        issues.push(`${row.sourceTable}：${row.primaryKeyIssue}`);
        continue;
      }
      if (!row.keyFields.length) {
        if (row.model === "duplicate") continue;
        issues.push(
          `${row.sourceTable}：${row.issues.find((issue) => issue.includes("缺少")) || "缺少建表键字段"}`
        );
        continue;
      }
      if (row.model === "duplicate" && new Set(row.keyFields).size !== row.keyFields.length) {
        issues.push(`${row.sourceTable}：排序键字段不能重复`);
        continue;
      }
      // 字段结构只做本地比对(来源表清单已带字段时), 不再请求 columnsList
      const fields = (row.fields || []).map(normalizeSinkField).filter((field) => field.name);
      if (fields.length && row.keyFields.some((name) => !fields.some((field) => field.name === name))) {
        issues.push(`${row.sourceTable}：模型键字段必须是来源表字段`);
      }
    }
    const duplicated = [...counts.entries()].filter(([, count]) => count > 1).map(([name]) => name);
    if (duplicated.length) issues.push(`存在重复目标表名：${duplicated.join("、")}`);
    return issues;
  }

  // 提交时的严格校验: 必须等元数据返回后再判定
  const tableIssues = computed(() => collectTableIssues(true));
  // 「下一步」用的宽松校验: 不等待元数据查询, 已确认的部分先判定
  const pendingTableIssues = computed(() => collectTableIssues(false));

  const existingTargetMatchIssue = computed(() => {
    if (!isWarehouse.value || config.value.tableStructure !== "existing" ||
      !config.value.datasourceId || !config.value.targetDatabase) return "";
    if (targetMatching.value) return "正在匹配目标表，完成后可继续";
    if (targetMetadataError.value) return targetMetadataError.value;
    const rows = targetRows.value;
    if (!rows.length) return "请返回输入配置确认要同步的来源表";
    if (!targetTableSet.value) return "目标表尚未匹配，请重新匹配后继续";

    const missing = rows.filter(({ exists }) => exists === false);
    if (missing.length) {
      const names = missing.slice(0, 3).map(({ targetTable }) => targetTable).join("、");
      return `有 ${missing.length} 张目标表不存在：${names}${missing.length > 3 ? "等" : ""}。补建后请重新匹配`;
    }
    const pending = rows.filter(({ status }) => status !== "自动适配");
    return pending.length ? `有 ${pending.length} 张目标表未完成匹配，请重新匹配后继续` : "";
  });

  /**
   * 读取来源表字段结构（带缓存），供键字段下拉与表模型识别使用。
   * @param {string} tableName 来源表名。
   * @returns {Promise<Object[]>} 字段列表 [{ name, type, nullable }]。
   */
  async function loadSinkTableFields(tableName) {
    if (sinkFieldCache.value.has(tableName)) return sinkFieldCache.value.get(tableName);
    const source = sourceTableMap.value.get(tableName);
    if (Array.isArray(source?.fields) && source.fields.length) {
      const fields = source.fields.map(normalizeSinkField);
      sinkFieldCache.value = new Map(sinkFieldCache.value).set(tableName, fields);
      return fields;
    }
    const sourceForm = props.sourceForm || {};
    const { dbName: dbname, schemaName } = sourceMetadataScope.value;
    const loadError = `表 ${tableName}：无法确认来源字段，请重试`;
    if (!sourceForm.datasourceId || !dbname) throw new Error(loadError);
    const scope = sourceFieldScope.value;
    const response = await columnsList({
      id: sourceForm.datasourceId,
      dbname,
      sid: schemaName,
      tableName,
    }).catch((error) => {
      throw new Error(loadError, { cause: error });
    });
    if (scope !== sourceFieldScope.value) throw new Error(loadError);
    const fields = (response?.data || []).map(normalizeSinkField).filter(({ name }) => name);
    if (fields.length) sinkFieldCache.value = new Map(sinkFieldCache.value).set(tableName, fields);
    return fields;
  }

  /**
   * 保存逐表覆盖项; 覆盖项为空时清除该表覆盖, 恢复跟随全局规则。
   * @param {string} tableName 来源表名
   * @param {Object|null} override 覆盖项 { targetName, model, keyFields, writeMode }
   */
  function handleSinkTableOverrideSave(tableName, override) {
    const overrides = { ...(config.value.sinkTableOverrides || {}) };
    const hasValue = override && (String(override.targetName || "").trim() ||
      override.model || override.writeMode ||
      (Array.isArray(override.keyFields) && override.keyFields.length));
    if (hasValue) {
      overrides[tableName] = override;
    } else {
      delete overrides[tableName];
    }
    update({ sinkTableOverrides: overrides });
  }

  /**
   * 批量保存逐表覆盖项: 受控表单同帧多次 update 会基于旧 props 互相覆盖, 必须一次合并写回。
   * @param {Object} entries 来源表名 -> 覆盖项映射
   */
  function handleSinkTableOverrideBatchSave(entries = {}) {
    const overrides = { ...(config.value.sinkTableOverrides || {}) };
    for (const [tableName, override] of Object.entries(entries)) {
      overrides[tableName] = override;
    }
    update({ sinkTableOverrides: overrides });
  }

  /**
   * 恢复自动识别: 清除指定表（缺省全部）的逐表覆盖, 重新按来源主键识别。
   * @param {string[]|null} names 来源表名列表, null 表示全部。
   */
  async function handleSinkTableReset(names = null) {
    if (props.readonly) return;
    if (config.value.tableStructure === "existing") {
      if (targetMatching.value) return;
      const nameSet = names == null ? null : new Set(names);
      const rows = targetRows.value.filter((row) => nameSet == null || nameSet.has(row.sourceTable));
      if (!rows.length) return;
      const matching = loadTargetMetadata(new Set(rows.map(({ targetTable }) => targetTable)));
      targetMetadataLoading = matching;
      await matching;
      if (targetMetadataLoading !== matching) return;
      const selected = new Set(rows.map(({ sourceTable }) => sourceTable));
      const matched = targetRows.value.filter((row) => selected.has(row.sourceTable) && row.status === "自动适配").length;
      if (targetMetadataError.value) ElMessage.warning(targetMetadataError.value);
      else if (matched === rows.length) ElMessage.success(`已自动匹配 ${matched} 张表`);
      else ElMessage.warning(`已匹配 ${matched} 张表，${rows.length - matched} 张待处理`);
      return;
    }
    const previousMetadataKey = targetMetadataKey.value;
    const overrides = names == null ? {} : { ...(config.value.sinkTableOverrides || {}) };
    for (const name of names || []) delete overrides[name];
    const saved = config.value.savedTableMatches;
    const nameSet = names == null ? null : new Set(names);
    update({
      sinkTableOverrides: overrides,
      ...(props.connectorId === "starrocks" && Array.isArray(saved?.rows)
        ? { savedTableMatches: { ...saved, rows: nameSet ? saved.rows.filter((row) => !nameSet.has(row.sourceTable)) : [] } }
        : {}),
    });
    if (!matchWarehouseModels.value) return;
    await nextTick();
    await targetMetadataLoading;
    if (targetMetadataKey.value !== previousMetadataKey) return;
    const selectedTargets = targetRows.value
      .filter(({ sourceTable }) => nameSet == null || nameSet.has(sourceTable))
      .map(({ targetTable }) => targetTable);
    if (!selectedTargets.length) return;
    const matching = loadTargetMetadata(new Set(selectedTargets));
    targetMetadataLoading = matching;
    await matching;
    if (targetMetadataLoading === matching && targetMetadataError.value) {
      ElMessage.warning(targetMetadataError.value);
    }
  }

  const required = (message, trigger = "change") => [
    { required: true, message, trigger },
  ];
  const validatePrefixSuffix = (rule, value, callback) => {
    // 前后缀输入框常显, 仅在选择了对应表名规则时才要求必填
    const needed = rule.field === "prefix" ? ["prefix", "both"] : ["suffix", "both"];
    if (!needed.includes(config.value.namingRule)) {
      callback();
      return;
    }
    if (!value) {
      callback(new Error("请输入表名前缀或后缀"));
      return;
    }
    if (!/^[a-zA-Z0-9_]+$/.test(value)) {
      callback(new Error("表名前后缀可使用字母、数字和下划线"));
      return;
    }
    callback();
  };
  const rules = {
    datasourceId: required("请选择目标数据源"),
    targetDatabase: required(targetUsesSchema.value ? "请选择目标数据库/模式" : "请选择目标数据库"),
    namingRule: required("请选择表名规则"),
    prefix: [
      { required: true, validator: validatePrefixSuffix, trigger: "blur" },
    ],
    suffix: [
      { required: true, validator: validatePrefixSuffix, trigger: "blur" },
    ],
    tableStructure: required("请选择目标表结构"),
    bucketCount: required("请输入分桶数量"),
    replicaCount: required("请输入副本数量"),
    writeMode: required("请选择写入方式"),
    batchSize: required("请输入写入批次大小"),
    batchInterval: required("请输入批次间隔"),
    retryTimes: required("请输入批次失败重试"),
    bufferMB: required("请输入写入缓存大小"),
  };

  function handleDatasourceChange(value) {
    const target = datasource.find(value);
    const connection = parseDatasourceConfig(target);
    const dbname = getJdbcReplicaConnectionDatabase(props.connectorId, connection);
    update({
      datasourceId: value ?? null,
      datasourceName: target?.datasourceName || "",
      datasourceType: target?.datasourceType || currentDatasourceType.value,
      datasourceDesc: target?.description || "",
      datasourceConfig: connection,
      targetDatabase: targetUsesSchema.value || props.connectorId === "oracle" ? "" : dbname,
      // 切换目标数据源后库/模式需重新选择
      targetSchema: "",
    });
  }

  async function validate() {
    if (!formRef.value) return false;
    if (isJdbcTarget.value && config.value.datasourceId) {
      if (targetUsesSchema.value) {
        if (databaseLoading.value) {
          ElMessage.warning("请等待目标数据库/模式加载完成");
          return false;
        }
        if (!targetDatabaseScope.value) {
          ElMessage.warning("请选择可用的目标数据库/模式");
          return false;
        }
      }
      const database = resolveTargetDatabase();
      if (!database) {
        ElMessage.warning(databaseLoading.value ? "请等待目标库列表加载完成" : "请选择实际的目标数据库或实例");
        return false;
      }
      if (database !== config.value.targetDatabase) {
        update({ targetDatabase: database });
        await nextTick();
      }
    }
    if (!(await formRef.value.validate().catch(() => false))) return false;
    if (!isWarehouse.value) {
      const missingTables = jdbcTargetRows.value.filter(({ status }) => status === "missing");
      if (!missingTables.length) return true;
      const names = missingTables.slice(0, 3).map(({ targetTable }) => targetTable).join("、");
      const tableNames = missingTables.length > 3 ? `${names} 等` : names;
      ElMessage.warning(
        `${tableNames}（共 ${missingTables.length} 张目标表）不存在，请在目标表清单中查看并处理`
      );
      return false;
    }
    if (!advancedTableRef.value?.validate()) return false;
    if (existingTargetMatchIssue.value) {
      ElMessage.warning(existingTargetMatchIssue.value);
      return false;
    }
    // 自动建表时，未确认的元数据在提交阶段做严格校验。
    try {
      parseWarehouseInteger(config.value.batchSize, "写入批次大小", 1, WAREHOUSE_BATCH_MAX);
      if (hasWarehouseParameterValue(config.value.retryTimes)) {
        parseWarehouseInteger(config.value.retryTimes, "写入重试次数", 0, WAREHOUSE_RETRY_MAX);
      }
      parseWarehouseDecimal(config.value.bufferMB, "写入缓存大小", WAREHOUSE_BUFFER_MIN, WAREHOUSE_BUFFER_MAX);
      buildWarehouseReplicaSink(
        props.connectorId,
        getData(),
        activeTables.value.map(({ tableName }) => tableName),
        null,
        props.sourceTables
      );
    } catch (error) {
      ElMessage.warning(error.message);
      return false;
    }
    // 目标表逐表校验放最后: 前面的表级/参数级错误信息更具体
    if (pendingTableIssues.value.length) {
      const [first] = pendingTableIssues.value;
      ElMessage.warning(
        pendingTableIssues.value.length > 1 ? `${first} 等 ${pendingTableIssues.value.length} 项待处理` : first
      );
      return false;
    }
    return true;
  }

  function getData() {
    if (isJdbcTarget.value) {
      return { ...config.value, targetDatabase: resolveTargetDatabase(), datasourceConfig: targetConnection.value };
    }
    if (!isWarehouse.value) return { ...config.value };
    return {
      ...config.value,
      advancedConfig: advancedRows.value,
      warehouseAdvancedInitialized: true,
    };
  }

  async function getWriteRows() {
    await targetMetadataLoading;
    if (!targetTableSet.value) throw new Error("无法确认目标表是否存在，请检查连接后重试");
    if (tableIssues.value.length) throw new Error(tableIssues.value[0]);
    return Promise.all(targetRows.value.map(async (row) => {
      if (config.value.tableStructure !== "auto" || row.knownExist || !row.keyFields.length) return row;
      const isStarRocks = props.connectorId === "starrocks";
      if (!isStarRocks && row.model !== "duplicate" && row.fieldCount != null) return row;
      const fields = row.fields.length ? row.fields.map(normalizeSinkField) : await loadSinkTableFields(row.sourceTable);
      if (!fields.length) throw new Error(`表 ${row.sourceTable}：无法确认来源字段，请重试`);
      if (row.keyFields.some((key) => !fields.some((field) => field.name === key))) {
        throw new Error(`表 ${row.sourceTable}：模型键字段必须是来源表字段`);
      }
      if (isStarRocks && row.model === "primary") {
        const issue = getPrimaryKeyIssue(row.keyFields, fields);
        if (issue) throw new Error(`表 ${row.sourceTable}：${issue}`);
      }
      if (!isStarRocks && row.model === "duplicate") {
        const invalid = fields.find((field) => row.keyFields.includes(field.name) && getDorisDuplicateKeyIssue(field));
        if (invalid) throw new Error(`表 ${row.sourceTable}：排序键字段 ${invalid.name} 的类型 ${invalid.type} 不受支持`);
      }
      return { ...row, fields, fieldCount: fields.length };
    }));
  }

  return {
    config,
    targetCategoryLabel,
    dataTypeTagColor,
    dataCategoryIcon,
    dataTypeLabel,
    currentDatasourceType,
    rules,
    datasource,
    handleDatasourceChange,
    bind,
    databaseLoading,
    databaseOptions,
    targetUsesSchema,
    targetDatabaseScope,
    targetDatabaseTree,
    databaseScopes: discoveredScopes,
    showPrefix,
    showSuffix,
    namingRuleBind,
    activeTables,
    showJdbcTargetTables,
    jdbcTargetRows,
    jdbcTargetMetadata,
    jdbcTargetScope,
    jdbcTargetAutoDiscover,
    loadJdbcTargetTables,
    targetRows,
    metadataLoading,
    tableIssues,
    loadSinkTableFields,
    writeModeLabel,
    schemaModeLabel,
    handleSinkTableOverrideSave,
    handleSinkTableOverrideBatchSave,
    handleSinkTableReset,
    targetMatching,
    existingTargetMatchIssue,
    tableStructureTip,
    writeModeTip,
    formRef,
    validate,
    getData,
    getWriteRows,
    advancedRows,
    update,
    advancedTableRef,
  };
}
