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
  <div class="instances-list-tab">
    <qt-wrap
      :columns="instanceTableStore.columns"
      :table-ref="instanceTableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <template #actions-data>
        <el-button type="primary" icon="VideoPlay" :loading="executing" @click="executeTask">执行一次</el-button>
      </template>
      <qt-table v-bind="instanceTableStore" ref="instanceTableRef">
        <template #instanceNo="{ row }">
          <el-button link type="primary" @click="openDetail(row)">{{ row.id || '-' }}</el-button>
        </template>
        <template #commandType>手动执行</template>
        <template #startTime="{ row }">{{ formatDateTime(row.startTime) }}</template>
        <template #endTime="{ row }">{{ formatDateTime(row.endTime) }}</template>
        <template #fileCount="{ row }">{{ row.fileCount }}</template>
        <template #executionStatus="{ row }">
          <el-tag v-if="row.executionStatus === 'partial_success'" type="warning" size="small">部分成功</el-tag>
          <el-tag v-else-if="row.executionStatus === 'idle'" type="info" size="small">未执行</el-tag>
          <StatusTag v-else size="small" :status="row.executionStatus" />
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="Tickets" @click="openFileResult(row)">文件执行结果</el-button>
          <el-button link type="primary" icon="Document" @click="openLog(row)">日志</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 弹窗组件 -->
    <DetailDialog ref="detailDialogRef" />
    <FileResultDialog ref="fileResultDialogRef" />
    <TaskLogDialog ref="logDialogRef" />
  </div>
</template>

<script setup name="FileImportInstances">
import { ref, reactive, computed, watch, defineExpose } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listDppEtlTaskInstance } from '@/api/dpp/instance/job.js'
import { listDppEtlNodeInstance, logDetailCat } from '@/api/dpp/instance/integratio.js'
import { startDppEtlTask } from '@/api/dpp/task/index.js'
import StatusTag from '@/views/dpp/components/logs/statusTag.vue'
import DetailDialog from './detailDialog.vue'
import FileResultDialog from './fileResultDialog.vue'
import TaskLogDialog from '@/views/dpp/components/logs/taskLog.vue'

const props = defineProps({
  taskId: {
    type: [String, Number],
    required: true
  },
  filesLength: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['loaded'])
const router = useRouter()
const route = useRoute()
const instanceTableRef = ref()
const instancesList = ref([])
const executing = ref(false)

const detailDialogRef = ref()
const fileResultDialogRef = ref()
const logDialogRef = ref()

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).replace('T', ' ').replace(/\.\d+([+-]\d{2}:?\d{2}|Z)?$/, '')
  const pad = (number) => String(number).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function instanceStatus(status) {
  const value = String(status || '').toLowerCase()
  if (['0', '1', '12', 'running'].includes(value)) return 'running'
  if (['7', 'success'].includes(value)) return 'success'
  if (['6', 'failed', 'error'].includes(value)) return 'failed'
  return 'idle'
}

function displayInstanceStatus(instance) {
  const successCount = Number(instance?.successFileCount)
  const failedCount = Number(instance?.failedFileCount)
  if (Number.isFinite(successCount) && Number.isFinite(failedCount) && successCount > 0 && failedCount > 0) return 'partial_success'
  return instanceStatus(instance?.currentStatus || instance?.status)
}

function fallbackFileCounts(instance) {
  const status = instanceStatus(instance?.currentStatus || instance?.status)
  if (status === 'success') return { successFileCount: props.filesLength, failedFileCount: 0 }
  if (status === 'failed') return { successFileCount: 0, failedFileCount: props.filesLength }
  return { successFileCount: '-', failedFileCount: '-' }
}

async function loadFileCounts(instance) {
  try {
    const nodeRes = await listDppEtlNodeInstance({ pageNum: 1, pageSize: 200, taskInstanceId: instance.id })
    const nodeData = nodeRes.data || {}
    const nodes = Array.isArray(nodeData) ? nodeData : nodeData.rows || []
    if (!nodes.length) return { ...instance, fileCount: props.filesLength, ...fallbackFileCounts(instance) }
    const nodeMap = new Map(nodes.map((node) => [node.nodeCode, node]))
    let successFileCount = 0
    let failedFileCount = 0
    for (let index = 0; index < props.filesLength; index++) {
      const reader = nodeMap.get(`file-reader-${index}`)
      const writer = nodeMap.get(`file-writer-${index}`)
      if (instanceStatus(writer?.status) === 'success') successFileCount += 1
      else if (instanceStatus(reader?.status) === 'failed' || instanceStatus(writer?.status) === 'failed') failedFileCount += 1
    }
    if (successFileCount === 0 && failedFileCount === 0) {
      const fallback = fallbackFileCounts(instance)
      successFileCount = fallback.successFileCount
      failedFileCount = fallback.failedFileCount
    }
    return {
      ...instance,
      fileCount: props.filesLength,
      successFileCount,
      failedFileCount,
      currentStatus: displayInstanceStatus({ ...instance, successFileCount, failedFileCount })
    }
  } catch {
    return { ...instance, fileCount: props.filesLength, ...fallbackFileCounts(instance) }
  }
}

const loadData = async () => {
  if (!props.taskId) return

  try {
    const instanceRes = await listDppEtlTaskInstance({ pageNum: 1, pageSize: 100, taskId: props.taskId, taskType: '7' })
    const instanceData = instanceRes.data || {}
    const rawInstances = Array.isArray(instanceData) ? instanceData : instanceData.rows || []
    instancesList.value = await Promise.all(rawInstances.map(loadFileCounts))

    // 通知父组件实例数据已加载
    emit('loaded', { instancesList: instancesList.value })
  } catch (error) {
    console.error('Failed to load instances:', error)
  }
}

const instanceRows = computed(() => instancesList.value.map((instance) => ({
  ...instance,
  fileCount: instance.fileCount ?? props.filesLength,
  executionStatus: displayInstanceStatus(instance)
})))

const instanceTableStore = reactive({
  config: { notPagination: true, table: { stripe: true, rowKey: 'id', width: '100%', fit: true } },
  columns: [
    { label: '编号', prop: 'id',  minWidth: 190, align: 'left', sortable: true },
    { label: '执行方式', slot: 'commandType', width: 130 },
    { label: '开始时间', prop: 'startTime', slot: 'startTime', minWidth: 170, align: 'left', sortable: true },
    { label: '结束时间', prop: 'endTime', slot: 'endTime', minWidth: 170, align: 'left', sortable: true },
    { label: '文件总数', prop: 'fileCount', slot: 'fileCount', width: 110, sortable: true },
    { label: '成功', prop: 'successFileCount', width: 90, sortable: true },
    { label: '失败', prop: 'failedFileCount', width: 90, sortable: true },
    { label: '执行结果', prop: 'executionStatus', slot: 'executionStatus', width: 130 },
    { label: '操作', slot: 'action', width: 220, fixed: 'right', align: 'center' }
  ],
  func: () => Promise.resolve({ data: instanceRows.value })
})

function openDetail(instance) {
  detailDialogRef.value?.open(props.taskId || route.query.id, instance.id)
}
function openFileResult(instance) {
  fileResultDialogRef.value?.open(props.taskId || route.query.id, instance.id)
}
function openLog(instance) {
  logDialogRef.value?.open(instance.id)
}

async function executeTask() {
  if (!props.taskId || executing.value) return
  executing.value = true
  try {
    await startDppEtlTask(props.taskId)
    ElMessage.success('已提交执行请求，实例生成后会自动展示')
    window.setTimeout(loadData, 1500)
  } finally {
    executing.value = false
  }
}

watch(() => props.taskId, loadData, { immediate: true })
watch(instanceRows, () => {
  instanceTableRef.value?.getList()
}, { flush: 'post', deep: true })

defineExpose({
  loadData
})
</script>
