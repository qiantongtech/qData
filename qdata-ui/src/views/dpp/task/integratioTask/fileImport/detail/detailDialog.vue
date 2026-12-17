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
  <el-dialog
    v-model="visible"
    title="任务实例详情"
    width="800px"
    destroy-on-close
    draggable
    :append-to="$refs['app-container']"
  >
    <div v-loading="loading">
      <QtDetailInfo :data="infoData" :items="detailItems" mode="free">
        <template #statusSlot="{ data }">
          <el-tag v-if="data.isPartial" type="warning">部分成功</el-tag>
          <StatusTag v-else :status="data.currentStatus" />
        </template>
      </QtDetailInfo>

      <div class="mt15">
        <div class="instance-stats">
          <div class="instance-stat"><b>{{ files.length }}</b><div class="text-gray">文件总数</div></div>
          <div class="instance-stat text-success"><b>{{ successCount }}</b><div>成功</div></div>
          <div class="instance-stat text-danger"><b>{{ failedCount }}</b><div>失败</div></div>
          <div class="instance-stat"><b>{{ runningCount }}</b><div class="text-gray">执行中/等待</div></div>
        </div>
      </div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, ref, onBeforeUnmount } from 'vue'
import { etlTask } from '@/api/dpp/task/index.js'
import { getDppEtlTaskInstance } from '@/api/dpp/instance/job.js'
import { listDppEtlNodeInstance } from '@/api/dpp/instance/integratio.js'
import { resolveFileExecutionState, shouldPollFileProgress } from '../instanceDetail/progress.js'
import StatusTag from "@/views/dpp/components/logs/statusTag.vue"

const { proxy } = getCurrentInstance()
const visible = ref(false)
const loading = ref(false)
const task = ref({})
const instance = ref({})
const nodeInstances = ref([])
const taskId = ref(null)
const instanceId = ref(null)

const files = computed(() => {
  try { return JSON.parse(task.value.draftJson || '{}').fileImport?.files || [] } catch { return [] }
})
const waitingCallback = computed(() => Number(instance.value.dsId || 0) <= 0 && String(instance.value.status || '') === '0')

const rows = computed(() => files.value.map((file, index) => {
  const reader = nodeInstances.value.find((node) => node.nodeCode === `file-reader-${index}`)
  const writer = nodeInstances.value.find((node) => node.nodeCode === `file-writer-${index}`)
  const executionState = resolveFileExecutionState({
    waitingCallback: waitingCallback.value,
    schedulerStatus: instance.value.status,
    readerStatus: reader?.status,
    writerStatus: writer?.status
  })
  return {
    name: file.name,
    targetTable: file.targetTable || '-',
    ...executionState
  }
}))
const successCount = computed(() => rows.value.filter(row => row.status === '成功').length)
const failedCount = computed(() => rows.value.filter(row => row.status === '失败').length)
const runningCount = computed(() => rows.value.length - successCount.value - failedCount.value)

function getInstanceStatusStr(status) {
  const value = String(status || '').toLowerCase()
  if (['0', '1', '12', 'running'].includes(value)) return 'running'
  if (['7', 'success'].includes(value)) return 'success'
  if (['6', 'failed', 'error'].includes(value)) return 'failed'
  return 'idle'
}

const infoData = computed(() => {
  let statusStr = getInstanceStatusStr(instance.value.status)
  // 等待回调期间实例仍在执行, 按运行中展示
  if (waitingCallback.value) statusStr = 'running'
  return {
    name: task.value.name || '-',
    id: instance.value.id || '-',
    commandType: '手动执行',
    currentStatus: statusStr,
    startTime: instance.value.startTime,
    endTime: instance.value.endTime,
    isPartial: successCount.value > 0 && failedCount.value > 0 && statusStr !== 'running'
  }
})

const detailItems = computed(() => [
  { label: '任务名称', key: 'name' },
  { label: '执行方式', key: 'commandType' },
  { label: '实例状态', key: 'status', slot: 'statusSlot' },
  { label: '编号', key: 'id' },
  { label: '开始时间', key: 'startTime' },
  { label: '结束时间', key: 'endTime' },
])

let refreshTimer
let refreshGeneration = 0

function clearRefreshTimer() {
  if (refreshTimer) {
    window.clearTimeout(refreshTimer)
    refreshTimer = undefined
  }
}

function scheduleRefresh(generation) {
  clearRefreshTimer()
  if (generation !== refreshGeneration || !shouldPollFileProgress({
    waitingCallback: waitingCallback.value,
    schedulerStatus: instance.value.status,
    nodeCount: nodeInstances.value.length,
    fileStates: rows.value
  })) return
  if (!visible.value) return
  refreshTimer = window.setTimeout(async () => {
    try {
      await load(false)
    } finally {
      scheduleRefresh(generation)
    }
  }, 2000)
}

async function load(showLoading = true) {
  if (!taskId.value || !instanceId.value) return
  if (showLoading) loading.value = true
  try {
    const [taskRes, instanceRes, nodeRes] = await Promise.all([
      etlTask(taskId.value),
      getDppEtlTaskInstance(instanceId.value),
      listDppEtlNodeInstance({ pageNum: 1, pageSize: 200, taskInstanceId: instanceId.value })
    ])
    task.value = taskRes.data || {}
    instance.value = instanceRes.data || {}
    const nodeData = nodeRes.data || {}
    nodeInstances.value = Array.isArray(nodeData) ? nodeData : nodeData.rows || []
  } finally {
    if (showLoading) loading.value = false
  }
}

function open(tId, iId) {
  taskId.value = tId
  instanceId.value = iId
  visible.value = true

  refreshGeneration += 1
  const generation = refreshGeneration
  clearRefreshTimer()

  load(true).then(() => {
    scheduleRefresh(generation)
  })
}

onBeforeUnmount(() => {
  refreshGeneration += 1
  clearRefreshTimer()
})

defineExpose({ open })
</script>

<style scoped>
.instance-stats {
  display: flex;
  align-items: stretch;
  width: 100%;
}
.instance-stat {
  flex: 1 1 0;
  min-width: 0;
  padding: 0 var(--qt-space-5);
  border-right: 1px solid var(--el-border-color-lighter);
  color: var(--el-color-primary);
}
.instance-stat:first-child {
  padding-left: 0;
}
.instance-stat:last-child {
  border-right: 0;
}
.instance-stat b {
  display: block;
  margin-bottom: var(--qt-space-1);
  font-size: 24px;
  line-height: 1.2;
}
.instance-stat > div {
  line-height: 20px;
}
</style>
