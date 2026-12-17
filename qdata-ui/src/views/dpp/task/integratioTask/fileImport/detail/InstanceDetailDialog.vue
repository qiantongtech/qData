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
    width="1000px"
    destroy-on-close
    draggable
    :append-to="$refs['app-container']"
  >
    <div v-loading="loading">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="任务名称">{{ task.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="执行方式">手动执行</el-descriptions-item>
        <el-descriptions-item label="实例状态"><el-tag :type="statusType">{{ statusName }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="编号">{{ instance.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ proxy.parseTime(instance.startTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ proxy.parseTime(instance.endTime) || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="mt15">
        <div class="instance-stats mb15">
          <div class="instance-stat"><b>{{ files.length }}</b><div class="text-gray">文件总数</div></div>
          <div class="instance-stat text-success"><b>{{ successCount }}</b><div>成功</div></div>
          <div class="instance-stat text-danger"><b>{{ failedCount }}</b><div>失败</div></div>
          <div class="instance-stat"><b>{{ runningCount }}</b><div class="text-gray">执行中/等待</div></div>
        </div>
        <el-tabs v-model="activeTab">
          <el-tab-pane label="文件执行结果" name="files">
            <el-table :data="rows" stripe style="width: 100%" row-key="name" max-height="400">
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
          </el-tab-pane>
          <el-tab-pane label="运行日志" name="log">
            <div class="log-empty" v-if="!logs.length">{{ waitingCallback ? '暂未收到调度器回执，暂无运行日志' : '暂无日志记录' }}</div>
            <pre v-else class="log-content">{{ logs.join('\n') }}</pre>
          </el-tab-pane>
        </el-tabs>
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
import { computed, getCurrentInstance, onBeforeUnmount, ref, watch } from 'vue'
import { etlTask, getLogByTaskInstanceId } from '@/api/dpp/task/index.js'
import { getDppEtlTaskInstance } from '@/api/dpp/instance/job.js'
import { listDppEtlNodeInstance } from '@/api/dpp/instance/integratio.js'
import { resolveFileExecutionState, shouldPollFileProgress } from '../instanceDetail/progress.js'

const { proxy } = getCurrentInstance()

const visible = ref(false)
const loading = ref(false)
const task = ref({})
const instance = ref({})
const nodeInstances = ref([])
const logs = ref([])
const taskId = ref(null)
const instanceId = ref(null)
const activeTab = ref('files')

const files = computed(() => {
  try { return JSON.parse(task.value.draftJson || '{}').fileImport?.files || [] } catch { return [] }
})
const waitingCallback = computed(() => Number(instance.value.dsId || 0) <= 0 && String(instance.value.status || '') === '0')
const schedulerStatusName = computed(() => ({ '7': '成功', '6': '失败', '0': '运行中', '1': '运行中', '12': '运行中' }[String(instance.value.status)] || '空闲'))
const statusName = computed(() => {
  if (waitingCallback.value) return '等待调度回执'
  const success = successCount.value
  const failed = failedCount.value
  if (success > 0 && failed > 0) return '部分成功'
  return schedulerStatusName.value
})
const statusType = computed(() => waitingCallback.value ? 'info' : (statusName.value === '成功' ? 'success' : statusName.value === '失败' ? 'danger' : statusName.value === '部分成功' ? 'warning' : 'primary'))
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
const fileStatusType = (status) => status === '成功' ? 'success' : status === '失败' ? 'danger' : ['读取中', '写入中'].includes(status) ? 'primary' : 'info'

const REFRESH_INTERVAL = 2000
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
  }, REFRESH_INTERVAL)
}

async function load(showLoading = true, includeTask = false) {
  if (!taskId.value || !instanceId.value) return
  if (showLoading) loading.value = true
  try {
    const [taskRes, instanceRes, nodeRes, logRes] = await Promise.all([
      includeTask ? etlTask(taskId.value) : Promise.resolve(null),
      getDppEtlTaskInstance(instanceId.value),
      listDppEtlNodeInstance({ pageNum: 1, pageSize: 200, taskInstanceId: instanceId.value }),
      getLogByTaskInstanceId({ taskInstanceId: instanceId.value })
    ])
    if (taskRes) task.value = taskRes.data || {}
    instance.value = instanceRes.data || {}
    const nodeData = nodeRes.data || {}
    nodeInstances.value = Array.isArray(nodeData) ? nodeData : nodeData.rows || []
    logs.value = logRes.data?.logList?.map(item => `${item.logTime || ''} [${item.level || 'INFO'}] ${item.detailContent || item.content || ''}`) || []
  } finally {
    if (showLoading) loading.value = false
  }
}

function open(tId, iId, tab = 'files') {
  taskId.value = tId
  instanceId.value = iId
  activeTab.value = tab
  visible.value = true

  refreshGeneration += 1
  const generation = refreshGeneration
  clearRefreshTimer()

  load(true, true).then(() => {
    scheduleRefresh(generation)
  })
}

watch(visible, (val) => {
  if (!val) {
    refreshGeneration += 1
    clearRefreshTimer()
  }
})

onBeforeUnmount(() => {
  refreshGeneration += 1
  clearRefreshTimer()
})

defineExpose({
  open
})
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

.log-empty { padding: 80px 0; text-align: center; color: var(--el-text-color-secondary); }
.log-content { min-height: 360px; max-height: 500px; overflow-y: auto; margin: 0; padding: 16px; background: #111827; color: #d1d5db; white-space: pre-wrap; }
</style>
