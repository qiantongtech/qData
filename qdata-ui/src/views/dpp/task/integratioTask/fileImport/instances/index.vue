<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="app-container" v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="justify-between">
          <div>
            <span>{{ task.name || '批量文件入库任务' }} - 任务实例</span>
            <span class="ml10 text-gray">{{ task.code || '-' }}</span>
          </div>
          <div>
            <el-button type="primary" icon="VideoPlay" :loading="executing" @click="executeTask">执行一次</el-button>
            <el-button icon="Back" @click="router.push('/dpp/integratioTask/fileImport')">返回任务列表</el-button>
          </div>
        </div>
      </template>
      <qt-search-bar
        v-bind="searchStore"
        :params="tableStore.params"
        @query="handleQuery"
        @reset="resetQuery"
      />
    </el-card>

    <el-card shadow="never" class="mt15">
      <template #header>
        <span>实例列表</span>
        <span class="ml10 text-gray">每次“执行一次”生成一条独立实例</span>
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #instanceNo="{ row }">
          <el-button link type="primary" @click="openInstance(row)">{{ row.id || '-' }}</el-button>
        </template>
        <template #commandType>手动执行</template>
        <template #startTime="{ row }">{{ proxy.parseTime(row.startTime) || '-' }}</template>
        <template #endTime="{ row }">{{ proxy.parseTime(row.endTime) || '-' }}</template>
        <template #fileCount>{{ files.length }}</template>
        <template #status="{ row }">
          <el-tag v-if="isWaitingCallback(row)" type="info">等待调度回执</el-tag>
          <el-tag v-else-if="displayStatus(row) === 'partial_success'" type="warning">部分成功</el-tag>
          <StatusTag v-else :status="displayStatus(row)" />
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="View" @click="openInstance(row)">详情</el-button>
          <el-button link type="primary" icon="Document" @click="openLog(row)">日志</el-button>
        </template>
      </qt-table>
    </el-card>

  </div>
</template>

<script setup name="FileImportInstances">
import { computed, getCurrentInstance, nextTick, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { etlTask, startDppEtlTask } from '@/api/dpp/task/index.js'
import { listDppEtlTaskInstance } from '@/api/dpp/instance/job.js'
import { listDppEtlNodeInstance } from '@/api/dpp/instance/integratio.js'
import StatusTag from '@/views/dpp/components/logs/statusTag.vue'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const loading = ref(false)
const executing = ref(false)
const tableRef = ref()
const task = ref({})
const files = computed(() => {
  try {
    return JSON.parse(task.value.draftJson || '{}').fileImport?.files || []
  } catch {
    return []
  }
})

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: 'id',
      defaultSort: { prop: 'start_time', order: 'descending' }
    }
  },
  columns: [
    { label: '编号', prop: 'id', slot: 'instanceNo', minWidth: 190, sortable: true },
    { label: '执行方式', slot: 'commandType', width: 130 },
    { label: '开始时间', prop: 'startTime', slot: 'startTime', minWidth: 170, sortable: true },
    { label: '结束时间', prop: 'endTime', slot: 'endTime', minWidth: 170 },
    { label: '文件总数', slot: 'fileCount', width: 110 },
    { label: '成功', prop: 'successFileCount', width: 90 },
    { label: '失败', prop: 'failedFileCount', width: 90 },
    { label: '执行状态', prop: 'status', slot: 'status', width: 130 },
    { label: '操作', slot: 'action', width: 160, fixed: 'right', align: 'center' }
  ],
  func: async (params) => {
    const queryStatus = params.status === 'partial_success' ? undefined : params.status
    const res = await listDppEtlTaskInstance({
      ...params,
      status: queryStatus,
      ...(params.status === 'partial_success' ? { pageNum: 1, pageSize: 200 } : {}),
      taskId: route.query.id,
      taskType: '7',
      projectId: task.value.projectId,
      projectCode: task.value.projectCode
    })
    const data = res.data || {}
    const rows = Array.isArray(data) ? data : data.rows || []
    const countedRows = await Promise.all(rows.map(loadFileCounts))
    const filteredRows = params.status === 'partial_success'
      ? countedRows.filter((row) => displayStatus(row) === 'partial_success')
      : countedRows
    res.data = Array.isArray(data)
      ? filteredRows
      : { ...data, rows: filteredRows, total: params.status === 'partial_success' ? filteredRows.length : data.total }
    return res
  },
  params: { status: undefined }
})

const searchStore = reactive({
  items: [{
    label: '实例状态',
    prop: 'status',
    component: {
      is: 'select',
      options: [
        { label: '全部', value: undefined },
        { label: '运行中', value: 'running' },
        { label: '成功', value: 'success' },
        { label: '部分成功', value: 'partial_success' },
        { label: '失败', value: 'failed' }
      ],
      placeholder: '全部'
    }
  }]
})

function instanceStatus(status) {
  const value = String(status || '').toLowerCase()
  if (['running', 'success', 'failed', 'idle'].includes(value)) return value
  if (['0', '1', '12'].includes(value)) return 'running'
  if (value === '7') return 'success'
  if (['6', 'error'].includes(value)) return 'failed'
  return 'idle'
}

function displayStatus(instance) {
  const status = instanceStatus(instance?.currentStatus || instance?.status)
  const successCount = Number(instance?.successFileCount)
  const failedCount = Number(instance?.failedFileCount)
  if (Number.isFinite(successCount) && Number.isFinite(failedCount) && successCount > 0 && failedCount > 0) {
    return 'partial_success'
  }
  return status
}

function isWaitingCallback(instance) {
  return Number(instance?.dsId || 0) <= 0 && String(instance?.status || '') === '0'
}

async function loadFileCounts(instance) {
  try {
    const res = await listDppEtlNodeInstance({ pageNum: 1, pageSize: 200, taskInstanceId: instance.id })
    const data = res.data || {}
    const nodes = Array.isArray(data) ? data : data.rows || []
    if (!nodes.length) return { ...instance, ...fallbackFileCounts(instance) }
    const nodeMap = new Map(nodes.map((node) => [node.nodeCode, node]))
    let successFileCount = 0
    let failedFileCount = 0
    files.value.forEach((file, index) => {
      const reader = nodeMap.get(`file-reader-${index}`)
      const writer = nodeMap.get(`file-writer-${index}`)
      if (instanceStatus(writer?.status) === 'success') {
        successFileCount += 1
      } else if (instanceStatus(reader?.status) === 'failed' || instanceStatus(writer?.status) === 'failed') {
        failedFileCount += 1
      }
    })
    if (successFileCount === 0 && failedFileCount === 0) {
      const fallback = fallbackFileCounts(instance)
      successFileCount = fallback.successFileCount
      failedFileCount = fallback.failedFileCount
    }
    return { ...instance, successFileCount, failedFileCount, currentStatus: displayStatus({ ...instance, successFileCount, failedFileCount }) }
  } catch {
    return { ...instance, ...fallbackFileCounts(instance) }
  }
}

function fallbackFileCounts(instance) {
  const status = instanceStatus(instance?.currentStatus || instance?.status)
  if (status === 'success') return { successFileCount: files.value.length, failedFileCount: 0 }
  if (status === 'failed') return { successFileCount: 0, failedFileCount: files.value.length }
  return { successFileCount: '-', failedFileCount: '-' }
}

async function loadTask() {
  if (!route.query.id) return
  loading.value = true
  try {
    const res = await etlTask(route.query.id)
    task.value = res.data || {}
    await nextTick()
    tableRef.value?.getList()
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  tableRef.value?.getList()
}

function resetQuery() {
  tableStore.params.status = undefined
  handleQuery()
}

async function executeTask() {
  if (!task.value.id || executing.value) return
  executing.value = true
  try {
    await startDppEtlTask(task.value.id)
    ElMessage.success('已提交执行请求，实例生成后会自动展示')
    window.setTimeout(handleQuery, 1500)
  } finally {
    executing.value = false
  }
}

function openInstance(instance) {
  router.push({ path: '/dpp/integratioTask/fileImport/instanceDetail', query: { taskId: route.query.id, instanceId: instance.id, tab: 'files' } })
}

function openLog(instance) {
  router.push({ path: '/dpp/integratioTask/fileImport/instanceDetail', query: { taskId: route.query.id, instanceId: instance.id, tab: 'log' } })
}

watch(() => route.query.id, loadTask, { immediate: true })
</script>
