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

// 受控表单的读写: 配置对象由父层持有, 表单只读 props.modelValue、改动一律 emit 新对象
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { columnsList } from '@/api/da/dataSource/dataSource.js'
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from './datasource.js'
import { useDatabaseScopeOptions } from './useDatabaseScopeOptions.js'
import { useDatasourceOptions } from './useDatasourceOptions.js'
import { buildWarehouseSink } from '../../payload/adapterUtils.js'
import {
  getWarehouseAdvancedOptions,
  getWarehouseAdvancedRows,
  getWarehouseDefaults,
  getRealtimeWarehouseWriteModeTip,
  WAREHOUSE_WRITE_MODES,
} from '../../model.js'

/**
 * 表单配置读写
 * @param {Object} props 表单 props, 需含 modelValue 与 readonly
 * @param {Function} emit 组件 emit
 * @param {Object} defaults 本表单的参数默认值, 只参与展示与取值, 不写回配置对象
 * @returns {Object} config 带默认值的配置视图、update 局部写回、bind 控件绑定
 */
export function useModelForm(props, emit, defaults = {}) {
  // 展示口径与提交口径都从这里取值, 避免为补齐默认值再改父层数据
  const config = computed(() => ({ ...defaults, ...(props.modelValue || {}) }))

  /**
   * 写回一处或多处配置, 只合并传入的键
   * @param {Object} patch 配置增量
   */
  function update(patch) {
    if (props.readonly) return
    emit('update:modelValue', { ...props.modelValue, ...patch })
  }

  /**
   * 生成控件绑定: v-bind="bind('fetch_size')"
   * @param {String} key 配置键
   * @returns {Object} modelValue 与更新回调
   */
  function bind(key) {
    return {
      modelValue: config.value[key],
      'onUpdate:modelValue': (value) => update({ [key]: value }),
    }
  }

  return { config, update, bind }
}

/**
 * 管理实时目标连接、字段查询、配置回填和向导校验。
 * @param {Object} props 表单属性。
 * @param {Function} emit 表单事件回调。
 * @param {string} connectorType 目标连接器类型。
 * @returns {Object} 表单状态、事件和向导接口。
 */
export function useWarehouseSinkState(props, emit, connectorType) {
  const formRef = ref(null)
  const advancedTableRef = ref(null)
  const fields = ref([])
  const targetModel = ref('')
  const targetKeys = ref([])
  const metadataLoading = ref(false)
  const metadataError = ref('')
  const datasource = useDatasourceOptions([connectorType])
  const isDoris = connectorType === 'Doris'
  const defaults = getWarehouseDefaults(connectorType)

  const config = computed(() => ({ ...defaults, ...props.modelValue }))
  // 标签展示按当前连接的平台数据源类型取活值, 与 shared/jdbcSinkForm 同一口径
  const currentDatasourceType = computed(() => config.value.datasourceType
    || datasource.find(config.value.datasourceId)?.datasourceType
    || connectorType)
  const dataTypeLabel = computed(() => getDatasourceTypeLabel(currentDatasourceType.value))
  const dataCategoryLabel = computed(() => getDatasourceCategoryLabel(currentDatasourceType.value))
  const dataCategoryIcon = computed(() => getDatasourceCategoryIcon(currentDatasourceType.value))
  const dataTypeTagColor = computed(() => getDatasourceTypeTagColor(currentDatasourceType.value))
  const autoCreate = computed(() => config.value.target_table_mode === 'new')
  const defaultTargetTableName = computed(() => {
    const name = props.upstreamTableName.split('.').at(-1)?.trim() || ''
    return /^[\p{L}\p{N}_]{1,64}$/u.test(name) ? name : ''
  })
  let autoFilledTableName = ''
  const databaseName = computed(() => config.value.database_scope?.dbName || config.value.database)
  const targetTableNames = computed(() => config.value.target_table ? [config.value.target_table] : [])
  const hasExpectedModel = computed(() => targetModel.value === (isDoris ? 'UNIQUE KEY' : 'PRIMARY KEY'))
  const engine = computed(() => String(props.warehouseContext.engine || '').trim())

  const captureEvents = computed(() => {
    const events = props.warehouseContext?.captureEvents
    return Array.isArray(events) ? events : []
  })
  // 目标表是否支持实时更新/删除: 自动建表取用户选择的表模型, 已有表取元数据读到的真实模型
  // Doris 要求唯一键模型, StarRocks 要求主键模型
  const supportedModel = computed(() => autoCreate.value
    ? (isDoris ? config.value.target_table_model === 'unique' : config.value.target_table_model === 'primary')
    : targetModel.value === (isDoris ? 'UNIQUE KEY' : 'PRIMARY KEY'))
  const explicitWriteMode = computed(() => props.warehouseContext.newTask === true || config.value.write_mode_selected === true)
  const writeMode = computed(() => (explicitWriteMode.value && props.modelValue.write_mode)
    || defaults.write_mode)
  const enableDelete = computed(() => isDoris
    && supportedModel.value
    && (writeMode.value === 'upsert' || writeMode.value === 'overwrite')
    && captureEvents.value.includes('DELETE'))
  const writeModeTip = computed(() => getRealtimeWarehouseWriteModeTip(connectorType, writeMode.value))

  const tableModeTip = '目标表不存在时，任务启动会自动创建；已存在时沿用现有表结构。'
  const advancedOptions = computed(() => getWarehouseAdvancedOptions(connectorType))
  const advancedRows = computed(() => getWarehouseAdvancedRows(connectorType, config.value))
  const rules = {
    datasourceId: [{ required: true, message: '请选择目标数据源', trigger: 'change' }],
    database: [{ required: true, message: '请选择数据库/模式', trigger: 'change' }],
    target_table_name: [{ required: true, message: '请输入目标表名', trigger: 'blur' }],
    write_mode: [{
      required: true,
      trigger: 'change',
      validator: () => WAREHOUSE_WRITE_MODES.some(({ value }) => value === writeMode.value) || new Error('请选择写入方式'),
    }],
  }

  /**
   * 写回受控输出表单。
   * @param {Object} patch 更新的配置项。
   */
  function update(patch) {
    if (!props.readonly) emit('update:modelValue', { ...props.modelValue, ...patch })
  }

  function changeWriteMode(mode) {
    if (mode === 'insert' || mode === 'upsert') {
      update({ write_mode: mode, write_mode_selected: true })
    }
  }

  function changedTargetWriteMode() {
    return {
      write_mode_selected: true,
      write_mode: writeMode.value,
    }
  }

  /**
   * 生成控件绑定。
   * @param {string} key 表单字段。
   * @returns {Object} 控件值与更新事件。
   */
  function bind(key) {
    return {
      modelValue: config.value[key],
      'onUpdate:modelValue': (value) => {
        if (value === config.value[key]) return
        if (key === 'target_table_name') autoFilledTableName = ''
        update(key === 'target_table_name' ? { ...changedTargetWriteMode(), [key]: value } : { [key]: value })
      },
    }
  }

  const { databaseOptions, databaseTree, databasePopperClass, databaseLoading, loadDatabaseOptions } = useDatabaseScopeOptions(config, update)

  /**
   * 更换目标连接，清除旧库表。
   * @param {number|string|null} id 数据源 ID。
   */
  function changeDatasource(id) {
    autoFilledTableName = autoCreate.value ? defaultTargetTableName.value : ''
    update({
      ...changedTargetWriteMode(),
      datasourceId: id ?? null,
      datasourceName: datasource.find(id)?.datasourceName || '',
      datasourceType: connectorType,
      datasourceConfig: undefined,
      database: '',
      database_scope: null,
      target_table: '',
      target_table_name: autoFilledTableName,
      enable_delete: false,
    })
  }

  /**
   * 更新目标库。
   * @param {string} value 数据库选项。
   */
  function changeDatabase(value) {
    const scope = databaseOptions.value.find((item) => item.value === value)
    update({
      ...changedTargetWriteMode(),
      database: value || '',
      database_scope: scope ? { dbName: scope.dbName, schemaName: scope.schemaName } : null,
      target_table: '',
      enable_delete: false,
    })
  }

  /**
   * 自动建表的专属参数：切换目标表配置时归位，避免旧表的模型/键/分桶残留
   * @returns {Object} 表模型、键字段、分桶、副本的默认值
   */
  function autoCreateParams() {
    const patch = {}
    ;['target_table_model', 'key_field', 'bucket_num', 'replica_num'].forEach((key) => {
      if (key in defaults) patch[key] = defaults[key]
    })
    if (isDoris) patch.key_fields = undefined
    return patch
  }

  /**
   * 切换目标表模式并为自动建表带出来源表名。
   * @param {string} mode 已有或新建。
   */
  function changeTableMode(mode) {
    autoFilledTableName = mode === 'new' ? defaultTargetTableName.value : ''
    const patch = {
      ...changedTargetWriteMode(),
      target_table_mode: mode,
      target_table: '',
      target_table_name: autoFilledTableName,
      enable_delete: false,
      ...autoCreateParams(),
    }
    update(patch)
    // 两种模式字段不同, 清掉上一模式遗留的校验提示
    formRef.value?.clearValidate()
  }

  // 回显空白草稿或上游换表时，只补齐空白名称或更新之前自动带出的名称。
  function fillDefaultTargetTableName() {
    if (props.readonly || !autoCreate.value) return
    const current = config.value.target_table_name || ''
    if (current === defaultTargetTableName.value || (current && current !== autoFilledTableName)) return
    autoFilledTableName = defaultTargetTableName.value
    update({ target_table_name: autoFilledTableName })
  }
  onMounted(() => nextTick(fillDefaultTargetTableName))
  watch([defaultTargetTableName, autoCreate], fillDefaultTargetTableName)

  /**
   * 更新已有目标表。
   * @param {string[]} tables 选中的目标表。
   */
  function changeTable(tables) {
    const table = tables[0] || ''
    if (table === config.value.target_table) return
    update({ ...changedTargetWriteMode(), target_table: table, enable_delete: false })
  }

  /**
   * 保存高级参数行。
   * @param {Object[]} rows 高级参数行。
   */
  function updateAdvancedRows(rows) {
    update({ advancedConfig: rows, warehouseAdvancedInitialized: true })
  }

  /**
   * 切换高级参数时重置旧参数值。
   * @param {Object} row 当前行。
   * @param {Function} commit 同步行数据。
   */
  function changeAdvancedName(row, commit) {
    row.value = ''
    row.description = advancedOptions.value.find(({ name }) => name === row.name)?.description || ''
    commit()
  }

  let columnsRequest = 0
  // 进行中的字段请求: 校验时先等它结束, 由下一步按钮的 loading 承接
  let columnsPromise = null

  /**
   * 从选定库表读取目标字段，忽略过期响应。
   * @returns {Promise<void>}
   */
  async function fetchColumns() {
    const request = ++columnsRequest
    fields.value = []
    targetModel.value = ''
    targetKeys.value = []
    metadataLoading.value = false
    metadataError.value = ''
    if (autoCreate.value) {
      emit('schemaChange', props.upstreamFields)
      return
    }

    const { datasourceId, target_table: tableName } = config.value
    if (!datasourceId || !databaseName.value || !tableName) {
      emit('schemaChange', [])
      return
    }

    metadataLoading.value = true
    try {
      const database = databaseName.value
      const prefix = `${database}.`
      const name = tableName.startsWith(prefix) ? tableName.slice(prefix.length) : tableName
      // 字段接口须带库名与模式名, 否则后端按连接默认库取元数据
      const response = await columnsList({
        id: datasourceId,
        dbname: database,
        sid: config.value.database_scope?.schemaName || undefined,
        tableName: name,
        includeTableModel: true,
      })
      if (request !== columnsRequest) return
      const { tableModel, keyFields, columns } = response.data || {}
      if (!tableModel || !Array.isArray(keyFields)) throw new Error('未获取到目标表模型和键字段')
      if (!Array.isArray(columns) || !columns.length) throw new Error('未获取到目标表字段')
      const keys = new Set(keyFields)
      const seen = new Set()
      const targetFields = columns.filter(({ engName }) => engName).flatMap((column) => {
        const name = column.engName
        if (seen.has(name)) return []
        seen.add(name)
        return [{
          id: name,
          name,
          type: column.columnType,
          // 长度/小数位与 JDBC 端口径一致, 字段映射靠它判断截断与精度丢失
          length: column.columnLength == null ? null : Number(column.columnLength),
          scale: column.columnScale == null ? null : Number(column.columnScale),
          nullable: String(column.nullableFlag) !== '1',
          primaryKey: keys.has(name),
          comment: column.cnName,
        }]
      })
      if (!targetFields.length || keyFields.some((key) => !seen.has(key))) {
        throw new Error('目标表结构已变化或元数据不完整，请重新读取')
      }
      targetKeys.value = keyFields
      targetModel.value = tableModel
      fields.value = targetFields
      emit('schemaChange', fields.value)
    } catch (error) {
      if (request !== columnsRequest) return
      metadataError.value = error?.message || error?.msg || '目标表结构读取失败'
      emit('schemaChange', [])
    } finally {
      if (request === columnsRequest) metadataLoading.value = false
    }
  }

  /**
   * 触发目标字段读取并登记进行中的请求。
   * @returns {Promise<void>}
   */
  async function loadColumns() {
    const task = fetchColumns()
    columnsPromise = task
    try {
      await task
    } finally {
      if (columnsPromise === task) columnsPromise = null
    }
  }

  watch(() => config.value.datasourceId, loadDatabaseOptions, { immediate: true })
  watch(
    [() => config.value.datasourceId, databaseName, () => config.value.target_table, autoCreate],
    (_, previous) => {
      if (previous?.length) emit('schemaChange', [])
      loadColumns()
    },
    { immediate: true },
  )
  watch(() => props.upstreamFields, () => {
    if (autoCreate.value) loadColumns()
  })

  watch([writeMode, enableDelete, explicitWriteMode], ([mode, deleteEnabled, explicit]) => {
    if (props.readonly) return
    const patch = {}
    if (!explicit && config.value.write_mode !== mode) patch.write_mode = mode
    if ((config.value.enable_delete === true) !== deleteEnabled) patch.enable_delete = deleteEnabled
    if (Object.keys(patch).length) update(patch)
  }, { immediate: true })

  /**
   * 返回当前表单有效值。
   * @returns {Object} 供向导提交的输出配置。
   */
  function getData() {
    return {
      ...config.value,
      write_mode: writeMode.value,
      write_mode_selected: explicitWriteMode.value,
      existing_target_model: autoCreate.value ? undefined : targetModel.value,
      existing_target_keys: autoCreate.value ? undefined : targetKeys.value,
      enable_delete: enableDelete.value,
      // 定时刷新与两阶段提交已按原型去掉, 提交时不再下发
      flush_interval: null,
      advancedConfig: advancedRows.value,
    }
  }

  /**
   * 校验当前输出配置。
   * @returns {Promise<boolean>} 校验是否通过。
   */
  async function validate() {
    if (!autoCreate.value && metadataError.value && !columnsPromise) loadColumns()
    // 字段仍在加载时等本次请求结束, 由下一步按钮的 loading 承接
    while (columnsPromise) await columnsPromise
    if (!(await formRef.value?.validate().catch(() => false)) || !advancedTableRef.value?.validate()) return false
    try {
      if (!autoCreate.value && !fields.value.length) throw new Error(metadataError.value || '未获取到目标表字段')
      const data = getData()
      buildWarehouseSink(connectorType, data, { captureEvents: captureEvents.value })
      return true
    } catch (error) {
      ElMessage.warning(error.message)
      return false
    }
  }

  return {
    formRef,
    advancedTableRef,
    validate,
    getData,
    update,
    config,
    currentDatasourceType,
    dataTypeLabel,
    dataCategoryLabel,
    dataCategoryIcon,
    dataTypeTagColor,
    rules,
    datasource,
    changeDatasource,
    engine,
    databaseTree,
    databasePopperClass,
    databaseLoading,
    changeDatabase,
    tableModeTip,
    changeTableMode,
    autoCreate,
    targetTableNames,
    targetModel,
    databaseName,
    changeTable,
    bind,
    metadataLoading,
    metadataError,
    loadColumns,
    targetKeys,
    hasExpectedModel,
    writeMode,
    writeModeTip,
    changeWriteMode,
    enableDelete,
    advancedRows,
    updateAdvancedRows,
    changeAdvancedName,
    advancedOptions,
  }
}
