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
 * @file useRealtimeEditor.js
 * @description 实时整库同步向导状态、步骤校验、详情回填及提交。
 *              对齐 offlineIntegration 口径：taskStatus/isDraft、jumpToStep、
 *              loadTask(identityOnly) 标识刷新、saveDraft 完整流程、
 *              提交按新建/编辑区分 create 与 update。
 */
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

import {
  getRealtimeSyncTask,
  addRealtimeSyncTask,
  updateRealtimeSyncTask,
} from '@/api/dpp/task/realtimeIntegration.js'
import { getDBSyncTaskDetail } from '@/api/dpp/task/offlineIntegration.js'
import useUserStore from '@/store/system/user'
import { readSyncBusinessDetail } from './payload/offlineRequest.js'

import {
  createRealtimeTask,
  DEFAULT_REALTIME_SOURCE_CONFIG,
  DEFAULT_REALTIME_SINK_CONFIG,
  DEFAULT_REALTIME_RUN_CONFIG,
} from './model.js'

export const REALTIME_STEP_COUNT = 4

export const REALTIME_STEPS = [
  { title: '任务配置', id: 0 },
  { title: '输入配置', id: 1 },
  { title: '输出配置', id: 2 },
  { title: '运行管理', id: 3 },
]

const BASIC_KEYS = ['catCode', 'name', 'description', 'personCharge', 'contactNumber']

/**
 * 将新增弹窗传来的初始任务合并到实时任务结构
 * @param {Object} initialTask 新增弹窗产出的草稿
 * @returns {Object} 实时任务业务结构
 */
function mergeInitialTask(initialTask) {
  const task = createRealtimeTask()
  BASIC_KEYS.forEach((key) => {
    if (initialTask[key] != null) task[key] = initialTask[key]
  })
  task.id = initialTask.id ?? null
  task.processType = initialTask.processType || '1'
  if (initialTask.source) {
    task.source.connectorId = initialTask.source.connectorId || ''
    task.source.config = {
      ...DEFAULT_REALTIME_SOURCE_CONFIG,
      ...(initialTask.source.config || {}),
    }
  }
  if (initialTask.sink) {
    task.sink.connectorId = initialTask.sink.connectorId || ''
    task.sink.config = {
      ...DEFAULT_REALTIME_SINK_CONFIG,
      ...(initialTask.sink.config || {}),
    }
  }
  return task
}

export function useRealtimeEditor() {
  const userStore = useUserStore()

  const step = ref(0)
  const task = reactive(createRealtimeTask())

  const basicFormRef = ref(null)
  const inputFormRef = ref(null)
  const outputFormRef = ref(null)
  const runFormRef = ref(null)

  const detailLoading = ref(false)
  const saving = ref(false)
  // 步骤校验/跳转进行中: 内容区展示 loading, 同时阻止重复点击
  const validating = ref(false)
  // 后端任务状态: '-1' 暂存 / '0' 停用 / '1' 启用, 供向导控制「确认并退出」显隐
  const taskStatus = ref('')
  const newTaskSession = ref(false)
  const created = ref(false)
  // 详情是否已加载过, 提交前置校验用
  const loaded = ref(false)

  const basicModel = computed(() =>
    BASIC_KEYS.reduce((model, key) => ({ ...model, [key]: task[key] }), {})
  )

  function applyBasic(value) {
    BASIC_KEYS.forEach((key) => {
      task[key] = value[key]
    })
  }

  /**
   * 按 id 拉详情回填。
   * identityOnly=true 时只刷新任务状态, 不覆盖未保存的表单修改。
   * @param {String|Number} id 任务 id
   * @param {Boolean} identityOnly 是否仅刷新标识
   * @returns {Promise<Boolean>} 是否加载成功
   */
  async function loadTask(id, identityOnly = false) {
    if (!id) return false
    detailLoading.value = true
    try {
      const platform = await getDBSyncTaskDetail(id).catch(() => null)
      const snapshot = Number(platform?.code) === 200 && platform.data
        ? readSyncBusinessDetail(platform.data)
        : null
      const res = snapshot
        ? { ...platform, data: { ...platform.data, ...snapshot } }
        : await getRealtimeSyncTask(id)
      if (Number(res?.code) !== 200 || !res.data) {
        ElMessage.error(res?.msg || '任务详情加载失败')
        return false
      }
      const data = res.data
      taskStatus.value = data.status == null ? '' : String(data.status)
      if (identityOnly) {
        // 实时任务标识只有 id, 状态已刷新, 不覆盖表单
        loaded.value = true
        return true
      }
      const merged = mergeInitialTask(data)
      if (data.runConfig) {
        merged.runConfig = { ...DEFAULT_REALTIME_RUN_CONFIG, ...data.runConfig }
      }
      if (data.sourceTables) {
        merged.sourceTables = data.sourceTables
      }
      Object.assign(task, merged)
      loaded.value = true
      return true
    } catch {
      // 请求失败已由全局拦截器提示
      return false
    } finally {
      detailLoading.value = false
    }
  }

  /**
   * 校验指定步骤
   * @param {Number} index 步骤下标
   * @returns {Promise<Boolean>} 是否通过
   */
  async function validateStep(index) {
    const refs = [basicFormRef, inputFormRef, outputFormRef, runFormRef]
    const formRef = refs[index]?.value
    if (!formRef) return false
    try {
      return await formRef.validate()
    } catch {
      return false
    }
  }

  function previousStep() {
    if (step.value > 0) step.value--
  }

  async function nextStep() {
    if (validating.value || step.value >= REALTIME_STEP_COUNT - 1) return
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

  function goToStep(index) {
    step.value = index
  }

  /**
   * 步骤条点击跳转: 向前逐级校验, 任一步不通过则停在该步并提示; 向后直接回退
   * @param {Number} index 目标步骤下标
   */
  async function jumpToStep(index) {
    if (validating.value || index === step.value || index < 0 || index >= REALTIME_STEP_COUNT) return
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

  /**
   * 从新增弹窗草稿初始化任务
   * @param {Object} initialTask 新增弹窗产出的草稿
   * @returns {Boolean} 是否成功初始化
   */
  function initFromDraft(initialTask) {
    if (!initialTask) return false
    Object.assign(task, mergeInitialTask(initialTask))
    newTaskSession.value = true
    return true
  }

  function context() {
    return { projectId: userStore.projectId, projectCode: userStore.projectCode }
  }

  /**
   * 组装保存请求体
   * @param {Object} task 任务业务结构
   * @param {Object} context 项目上下文
   * @returns {Object} 请求体
   */
  function buildPayload(task, context) {
    return {
      id: task.id,
      name: task.name,
      description: task.description,
      catCode: task.catCode,
      personCharge: task.personCharge,
      contactNumber: task.contactNumber,
      projectId: context.projectId,
      projectCode: context.projectCode,
      processType: '1',
      source: task.source,
      sink: task.sink,
      runConfig: task.runConfig,
      sourceTables: task.sourceTables,
    }
  }

  /**
   * 暂存: 只校验基本信息必填项, 以 localSave 更新任务。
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
      const res = await updateRealtimeSyncTask(buildPayload(task, context()), true).catch(() => null)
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
   * 提交保存: 完整校验后按新建/编辑选择 add 或 update
   * @returns {Promise<Boolean>} 是否成功
   */
  async function submit() {
    if (saving.value || detailLoading.value || created.value) return false
    if (!task.id || (!loaded.value && !newTaskSession.value)) {
      ElMessage.warning('请先加载任务详情')
      return false
    }
    saving.value = true
    try {
      for (let index = 0; index < REALTIME_STEP_COUNT; index++) {
        if (!(await validateStep(index))) {
          goToStep(index)
          return false
        }
      }
      const payload = buildPayload(task, context())
      const save = newTaskSession.value ? addRealtimeSyncTask : updateRealtimeSyncTask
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
