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
 * @description 实时同步向导状态、步骤校验、详情回填及参数预览。
 *              流程与离线集成 useEditor.js 同构: 快照回填、标识刷新、暂存/提交分离。
 */
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getNodeUniqueKey } from '@/api/dpp/task/index.js'
import { createRealtimeIntegrationTask, getRealtimeIntegrationTask, updateRealtimeIntegrationTask } from '@/api/dpp/task/realtimeIntegration.js'
import useUserStore from '@/store/system/user'

import { APPEND_CAPTURE_EVENTS_TIP, createEmptyTask, isDdlSyncEnabled, requiresInsertOnlyCapture } from './model.js'
import { buildDraftSavePayload, buildSubmitPayload, parseTaskDetail } from './payload.js'
import { getConnectorMetadata } from './payload/adapterRegistry.js'
import { getServerIdCapacityError, validateRunConfig } from './payload/taskParams.js'

// 任务配置 / 输入配置 / 输出配置 / 字段映射 / 运行管理
export const STEP_COUNT = 5

/**
 * 两批字段是否同一结构: 只按下标比 id, 顺序变化视为结构变化
 * @param {Array<Object>} current 当前字段
 * @param {Array<Object>} next 新字段
 * @returns {Boolean} 是否一致
 */
function isSameSchema(current, next) {
  return current.length === next.length && current.every((item, index) => item.id === next[index].id)
}

export function useEditor() {
  const userStore = useUserStore()

  const step = ref(0)
  const task = reactive(createEmptyTask())
  const serverIdCapacityError = computed(() => getServerIdCapacityError(task.source, task.runConfig))

  const basicFormRef = ref(null)
  const sourceRef = ref(null)
  const sinkRef = ref(null)
  // 字段映射组件: 第四步基础校验通过后, 由它确认有风险的映射
  const mappingRef = ref(null)

  const detailLoading = ref(false)
  const saving = ref(false)
  // 步骤校验/跳转进行中: 内容区展示 loading, 同时阻止重复点击
  const validating = ref(false)
  // 后端任务状态: '-1' 暂存 / '0' 停用 / '1' 启用, 供向导控制「确认并退出」显隐
  const taskStatus = ref('')
  const newTaskSession = ref(false)
  const insertOnlyCapture = computed(() => requiresInsertOnlyCapture(
      getConnectorMetadata(task.sink.connectorId, 'sink')?.connectorType,
      task.sink.config,
      newTaskSession.value,
  ))
  const created = ref(false)
  const loaded = ref(false)
  const platformCreated = ref(false)
  const projectContext = ref({})

  // 保留回填字段，直到字段来源变化或用户主动刷新。
  const hydrating = { source: null, sink: null }

  /**
   * 端点配置的特征串: 决定字段来源的配置键任一变化即视为来源变化
   * @param {Object} config 本端配置
   * @returns {String} 特征串
   */
  function schemaKey(config = {}) {
    return JSON.stringify([
      config.datasourceId ?? '',
      config.read_mode || '',
      config.tables || [],
      config.target_table || '',
      config.target_table_mode || '',
      config.topic || '',
      config.schema || '',
      config.field_mode || '',
      config.scan_start || '',
      config.tables_configs,
    ])
  }

  /**
   * 输出端是否自动创建表: 目标字段直接沿用上游字段
   * @returns {Boolean} 是否自动建表
   */
  function isAutoCreateSink() {
    return task.sink.config?.target_table_mode === 'new'
  }

  /**
   * 自动建表时的固定映射: 来源与目标字段同名, 按同名一一配对
   * @returns {Array<Object>} 映射数组
   */
  function buildAutoMappings() {
    const sourceIds = new Set(task.source.fields.map((field) => field.id))
    return task.sink.fields
      .filter((field) => sourceIds.has(field.id))
      .map((field) => ({ sourceFieldId: field.id, sinkFieldId: field.id }))
  }

  /**
   * 丢弃引用了已失效来源字段的处理规则
   * @param {Array<Object>} fields 来源字段
   */
  function pruneFieldRules(fields) {
    task.fieldRules = task.fieldRules.filter((rule) =>
      fields.some((field) => field.id === rule.field)
    )
  }

  /**
   * 端点字段结构变化
   * @param {String} side source | sink
   * @param {Array<Object>} fields 统一字段结构
   */
  function handleSchemaChange(side, fields) {
    const endpoint = task[side]
    const changed = !isSameSchema(endpoint.fields, fields)
    const inHydrating = hydrating[side] === schemaKey(endpoint.config)
    if (inHydrating) return
    hydrating[side] = null
    endpoint.fields = fields

    // 处理规则只引用来源字段, 来源结构变化后丢弃失效规则; 输出端结构变化不该把它们全丢掉
    if (side === 'source' && changed) pruneFieldRules(fields)

    // 自动建表时目标字段沿用上游, 结构变化后按同名重排默认映射; 用户仍可手工调整
    if (isAutoCreateSink()) {
      if (changed) task.mappings = buildAutoMappings()
      return
    }

    // 结构没实际变化(例如只改了批次大小)时保留已配置的映射
    if (!changed) return
    task.mappings = []
  }

  /**
   * 按 id 拉详情, 只读后端原样返回的业务配置快照灌回业务结构。
   * 不反向解析 SeaTunnel 执行配置; 老任务缺快照时保留基础信息并提示。
   * @param {String|Number} id 任务 id
   * @param {Boolean} identityOnly 只刷新任务标识, 不覆盖未保存的表单修改
   */
  async function loadTask(id, identityOnly = false) {
    if (!id) return
    detailLoading.value = true
    try {
      const res = await getRealtimeIntegrationTask(id)
      if (Number(res?.code) !== 200 || !res.data) {
        ElMessage.error(res?.msg || '任务详情加载失败')
        return
      }
      const normalized = parseTaskDetail({ ...res.data, id: res.data.id ?? id })
      taskStatus.value = res.data.status == null ? '' : String(res.data.status)
      platformCreated.value = Number(res.data.dsId) > 0
      projectContext.value = { projectId: res.data.projectId, projectCode: res.data.projectCode }
      if (identityOnly) {
        for (const key of ['id', 'code', 'nodeId', 'nodeCode', 'nodeVersion']) task[key] = normalized[key]
      } else {
        Object.assign(task, normalized)
        const hasSnapshot = Boolean(normalized.source.connectorId && normalized.sink.connectorId)
        if (!hasSnapshot && res.data.taskDefinitionList?.length) ElMessage.warning('该任务缺少业务配置快照，请补充步骤配置后保存')
        hydrating.source = schemaKey(task.source.config)
        hydrating.sink = schemaKey(task.sink.config)
      }
      loaded.value = true
      return true
    } catch (error) {
      // 请求失败已由全局拦截器提示, 这里只避免未处理的 Promise 异常
      ElMessage.error(error.message || '任务详情加载失败')
    } finally {
      detailLoading.value = false
    }
  }

  /**
   * 字段映射校验: 两端字段存在、映射非空、映射引用的字段未失效
   */
  function validateMappings() {
    if (!task.source.fields.length || !task.sink.fields.length) {
      throw new Error('请先获取输入和输出字段')
    }
    if (!task.mappings.length) {
      throw new Error('请配置字段映射')
    }

    const sourceIds = new Set(task.source.fields.map((item) => item.id))
    const sinkIds = new Set(task.sink.fields.map((item) => item.id))

    for (const item of task.mappings) {
      if (!sourceIds.has(item.sourceFieldId) || !sinkIds.has(item.sinkFieldId)) {
        throw new Error('字段映射已失效，请重新配置')
      }
    }
  }

  /**
   * 校验指定步骤
   * @param {Number} index 步骤下标
   * @param {Object} [options] 选项
   * @param {Boolean} [options.confirm=true] 第四步是否弹窗确认有风险的映射; 「校验映射」按钮只提示不弹窗
   * @returns {Promise<Boolean>} 是否通过
   */
  async function validateStep(index, { confirm = true } = {}) {
    if (index === 0) {
      return basicFormRef.value ? basicFormRef.value.validate() : false
    }
    if (index === 1 || index === 2) {
      const side = index === 1 ? 'source' : 'sink'
      if (!task[side].connectorId) {
        ElMessage.warning('数据源类型缺失，请重新新增任务')
        return false
      }
      const panel = index === 1 ? sourceRef.value : sinkRef.value
      if (!panel) {
        ElMessage.warning('数据源表单尚未加载完成')
        return false
      }
      // 端点容器在表单未就绪时抛错, 这里统一转成校验不通过
      try {
        if (side === 'sink' && insertOnlyCapture.value && getConnectorMetadata(task.source.connectorId, 'source')?.cdc) {
          const events = sourceRef.value?.getData().capture_events
          if (events?.length !== 1 || events[0] !== 'INSERT') {
            ElMessage.warning(APPEND_CAPTURE_EVENTS_TIP)
            return false
          }
        }
        const ok = await panel.validate()
        // 输入端开启 DDL 结构变更同步后两端表结构必须完全一致, 离开本步时清空全部字段处理规则(连生成的 transform 也不允许)
        if (ok && side === 'source' && isDdlSyncEnabled(
          task.source.config, getConnectorMetadata(task.source.connectorId, 'source')?.cdc, task.sink.connectorId,
        )) task.fieldRules = []
        return ok
      } catch {
        ElMessage.warning('数据源表单尚未加载完成')
        return false
      }
    }
    if (index === 3) {
      try {
        validateMappings()
      } catch (error) {
        ElMessage.warning(error.message)
        return false
      }
      // 有不兼容/提醒项时只弹窗确认不阻断: 字段处理规则可能已处理, 由用户决定是否继续
      if (!confirm || !mappingRef.value?.confirmIncompatible) return true
      return mappingRef.value.confirmIncompatible()
    }
    if (index === 4) {
      try {
        validateRunConfig(task.runConfig)
        return !serverIdCapacityError.value
      } catch (error) {
        ElMessage.warning(error.message)
        return false
      }
    }
    return true
  }

  /**
   * 重新加载两端字段: 交回端点容器重新装载表单, 由表单按当前配置重取字段结构
   */
  function refreshFields() {
    hydrating.source = null
    hydrating.sink = null
    sourceRef.value?.refresh()
    sinkRef.value?.refresh()
  }

  /**
   * 映射校验: 直接跑第四步的分步校验, 与「下一步」同一条路径、同一句失败提示
   */
  async function checkMappings() {
    if (!(await validateStep(3, { confirm: false }))) return
    const incompatible = mappingRef.value?.getIncompatibleCount?.() || 0
    if (incompatible) ElMessage.warning(`字段映射校验通过，但有 ${incompatible} 个字段类型不兼容，请查看「需关注」`)
    else ElMessage.success('字段映射校验通过')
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
   * 跳转到第一步: 供保存前拦截缺基本信息时使用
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
      projectId: projectContext.value.projectId ?? task.projectId ?? userStore.projectId,
      projectCode: projectContext.value.projectCode ?? task.projectCode ?? userStore.projectCode,
      nodeCode: task.nodeCode,
      nodeId: task.nodeId,
      nodeVersion: task.nodeVersion,
    }
  }

  /**
   * 保存未完成的业务配置，成功后保持当前步骤。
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
      const res = await updateRealtimeIntegrationTask(buildDraftSavePayload(task, context()), true).catch(() => null)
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
   * 补齐节点编码: 首次保存前向后端取号, 已有则直接复用
   */
  async function ensureNodeCode() {
    if (task.nodeCode) return true
    const res = await getNodeUniqueKey({ projectCode: context().projectCode }).catch(() => null)
    if (!res) return false
    if (Number(res.code) !== 200 || res.data == null) throw new Error(res.msg || '获取节点编码失败')
    task.nodeCode = String(res.data)
    return true
  }

  /**
   * 完整校验后，按调度平台任务是否已创建选择新增或修改。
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
      if (!(await loadTask(task.id, true)) || !(await ensureNodeCode())) return false
      const payload = buildSubmitPayload(task, sourceRef.value.getData(), sinkRef.value.getData(), context())
      const save = platformCreated.value ? updateRealtimeIntegrationTask : createRealtimeIntegrationTask
      const res = await save(payload).catch(() => null)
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
    serverIdCapacityError,
    basicFormRef,
    sourceRef,
    sinkRef,
    mappingRef,
    detailLoading,
    saving,
    validating,
    taskStatus,
    newTaskSession,
    insertOnlyCapture,

    loadTask,
    handleSchemaChange,
    validateStep,
    validateMappings,
    refreshFields,
    checkMappings,
    previousStep,
    nextStep,
    goToStep,
    jumpToStep,
    saveDraft,
    submit,
  }
}
