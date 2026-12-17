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
    title="文件执行结果"
    width="1000px"
    destroy-on-close
    draggable
    :append-to="$refs['app-container']"
  >
    <div v-loading="loading">
      <!-- <QtDetailInfo :data="infoData" :items="detailItems" mode="free">
        <template #statusSlot="{ data }">
          <el-tag v-if="data.isPartial" type="warning">部分成功</el-tag>
          <StatusTag v-else :status="data.currentStatus" />
        </template>
      </QtDetailInfo> -->

      <div class="hint-div mt15">
        <div style="display: flex; align-items: center">
          <el-icon color="var(--qt-primary)" size="16px">
            <InfoFilled />
          </el-icon>
          <span v-if="activeTab === 'all'">
            当前共有 未执行
            <span class="count-number info">{{ idleCount }}</span>
            个， 成功
            <span class="count-number success">{{ successCount }}</span> 个， 部分成功
            <span class="count-number warning">{{ partialSuccessCount }}</span> 个， 失败
            <span class="count-number failed">{{ failedCount }}</span> 个文件
          </span>
          <span v-else-if="activeTab === 'idle'">
            当前共有
            <span class="count-number info">{{ totalCount }}</span>
            个文件未执行
          </span>
          <span v-else-if="activeTab === 'success'">
            当前共有
            <span class="count-number success">{{ totalCount }}</span>
            个文件成功
          </span>
          <span v-else-if="activeTab === 'partial_success'">
            当前共有
            <span class="count-number warning">{{ totalCount }}</span>
            个文件部分成功
          </span>
          <span v-else-if="activeTab === 'failed'">
            当前共有
            <span class="count-number failed">{{ totalCount }}</span>
            个文件失败
          </span>
        </div>
        <div class="refresh-info">
          <span class="refresh-time">最后刷新时间：{{ lastRefreshTime }}</span>
          <el-button
            :icon="Refresh"
            link
            type="primary"
            :loading="loading"
            @click="handleRefresh"
          ></el-button>
        </div>
      </div>

      <div class="tabs-header">
        <el-tabs
          v-model="activeTab"
          class="instance-tabs"
        >
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="未执行" name="idle" />
          <el-tab-pane label="成功" name="success" />
          <el-tab-pane label="部分成功" name="partial_success" />
          <el-tab-pane label="失败" name="failed" />
        </el-tabs>
      </div>

      <div class="mt15">
        <el-table :data="filteredRows" stripe style="width: 100%" row-key="name" max-height="500">
          <el-table-column prop="name" label="文件名" min-width="260" />
          <el-table-column prop="targetTable" label="目标表" width="180" />
          <el-table-column label="执行进度" width="180">
            <template #default="{ row }">
              <el-progress :percentage="row.progress" :stroke-width="6" :show-text="true" />
            </template>
          </el-table-column>
          <el-table-column label="文件状态" width="150">
            <template #default="{ row }">
              <el-tag :type="fileStatusType(row.status)">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="结果说明" min-width="260" show-overflow-tooltip />
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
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
import { InfoFilled, Refresh } from "@element-plus/icons-vue"
import { parseTime } from "@/utils/anivia"

const { proxy } = getCurrentInstance()
const visible = ref(false)
const loading = ref(false)
const task = ref({})
const instance = ref({})
const nodeInstances = ref([])
const taskId = ref(null)
const instanceId = ref(null)

const activeTab = ref('all')
const lastRefreshTime = ref(parseTime(new Date()))

function handleRefresh() {
  load(true)
}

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
const partialSuccessCount = computed(() => rows.value.filter(row => row.status === '部分成功').length)
const idleCount = computed(() => rows.value.filter(row => row.status === '未执行').length)

const totalCount = computed(() => {
  if (activeTab.value === 'all') return rows.value.length
  if (activeTab.value === 'idle') return idleCount.value
  if (activeTab.value === 'success') return successCount.value
  if (activeTab.value === 'partial_success') return partialSuccessCount.value
  if (activeTab.value === 'failed') return failedCount.value
  return 0
})

const filteredRows = computed(() => {
  if (activeTab.value === 'all') return rows.value
  if (activeTab.value === 'success') return rows.value.filter(row => row.status === '成功')
  if (activeTab.value === 'partial_success') return rows.value.filter(row => row.status === '部分成功')
  if (activeTab.value === 'failed') return rows.value.filter(row => row.status === '失败')
  if (activeTab.value === 'idle') return rows.value.filter(row => row.status === '未执行')
  return rows.value
})

function getInstanceStatusStr(status) {
  const value = String(status || '').toLowerCase()
  if (['0', '1', '12', 'running'].includes(value)) return 'running'
  if (['7', 'success'].includes(value)) return 'success'
  if (['6', 'failed', 'error'].includes(value)) return 'failed'
  return 'idle'
}

const infoData = computed(() => {
  let statusStr = getInstanceStatusStr(instance.value.status)
  if (waitingCallback.value) statusStr = 'waiting'
  return {
    name: task.value.name || '-',
    id: instance.value.id || '-',
    commandType: '手动执行',
    currentStatus: statusStr,
    startTime: instance.value.startTime,
    endTime: instance.value.endTime,
    isPartial: successCount.value > 0 && failedCount.value > 0 && statusStr !== 'waiting'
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

const fileStatusType = (status) => {
  if (status === '成功') return 'success'
  if (status === '失败') return 'danger'
  if (status === '部分成功') return 'warning'
  if (['未执行'].includes(status)) return 'info'
  return 'primary'
}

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
    lastRefreshTime.value = parseTime(new Date())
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
.hint-div {
  margin: 0;
  width: 100%;
  display: flex;
  justify-content: space-between;
}

.refresh-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}

.count-number {
  font-weight: var(--qt-font-weight-bold);
}

.info {
  color: var(--el-color-info);
}

.success {
  color: var(--el-color-success);
}

.warning {
  color: var(--el-color-warning);
}

.failed {
  color: var(--el-color-danger);
}
</style>
