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
  <div class="file-list-tab">
    <qt-wrap
      :columns="fileTableStore.columns"
      :table-ref="fileTableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="fileTableStore" ref="fileTableRef">
        <template #fileInfo="{ row }">
          <div class="qt-table-info">
            <div class="qt-table-info__main">
              <span class="info-title pointer" @click="openFieldDrawer(row)">{{ row.name }}</span>
            </div>
            <div class="info-desc" :title="row.description">{{ row.description }}</div>
          </div>
        </template>
        <template #targetTable="{ row }"><qt-dict-tag type="primary">{{ row.targetTable }}</qt-dict-tag></template>
        <template #executionStatus="{ row }">
          <el-tag v-if="row.executionStatus === 'notExecuted'" type="info" >未执行</el-tag>
          <StatusTag v-else size="small" :status="row.executionStatus" />
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="Tickets" @click="openFieldDrawer(row)">字段</el-button>
          <el-button link type="primary" icon="View" @click="openExecutionDrawer(row)">详情</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog v-model="fieldDrawerVisible" :title="`${selectedFile?.name || ''} - 字段结构`" width="600px" :append-to="$refs['app-container']">
      <QtGuideTipPanel type="hint" class="mb15" title="字段类型为该文件最终确认后的结构。" />
      <el-table :data="selectedFile?.fields || []" border class="mt15">
        <el-table-column prop="columnName" label="字段名称" />
        <el-table-column prop="type" label="字段类型" />
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
      <template #footer>
        <el-button @click="fieldDrawerVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="executionDrawerVisible" :title="`${selectedFile?.name || ''} - 执行详情`" width="600px" :append-to="$refs['app-container']">
      <!-- <QtGuideTipPanel
        :type="executionAlertType"
        :title="executionAlertTitle"
      >
        {{ selectedFile?.description || '暂无文件执行说明。' }}
      </QtGuideTipPanel> -->
      <QtDetailInfo
        type="dialog"
        :data="{
          name: selectedFile?.name || '-',
          executionStatus: selectedFile?.executionStatus,
          databaseType: databaseType
        }"
        :items="[
          { label: '文件名称', key: 'name' },
          { label: '执行状态', key: 'executionStatus', slot: 'statusSlot', className: 'mt2 mb2' },
          { label: '目标数据库', key: 'databaseType' }
        ]"
        :defaultSpan="24"
        mode="free"
      >
        <template #statusSlot="{ data }">
          <el-tag v-if="data.executionStatus === 'notExecuted'" type="info">未执行</el-tag>
          <StatusTag v-else :status="data.executionStatus || 'running'" />
        </template>
      </QtDetailInfo>
      <template #footer>
        <el-button @click="executionDrawerVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="FileImportFiles">
import { ref, reactive, computed, watch, defineExpose } from 'vue'
import { formatFileSize } from '@/utils'
import { listDppEtlNodeInstance, logDetailCat } from '@/api/dpp/instance/integratio.js'
import StatusTag from '@/views/dpp/components/logs/statusTag.vue'

const props = defineProps({
  files: {
    type: Array,
    default: () => []
  },
  databaseType: {
    type: String,
    default: '-'
  },
  latestInstance: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['loaded'])
const fileTableRef = ref()
const fieldDrawerVisible = ref(false)
const executionDrawerVisible = ref(false)
const selectedFile = ref(null)
const latestNodeInstances = ref([])
const fileWriteCounts = ref({})

// 获取实例状态
function instanceStatus(status) {
  const value = String(status || '').toLowerCase()
  if (['0', '1', '12', 'running'].includes(value)) return 'running'
  if (['7', 'success'].includes(value)) return 'success'
  if (['6', 'failed', 'error'].includes(value)) return 'failed'
  return 'idle'
}

// 获取文件执行状态
function getFileExecutionStatus(index) {
  if (!props.latestInstance) return 'notExecuted'
  const reader = latestNodeInstances.value.find((node) => node.nodeCode === `file-reader-${index}`)
  const writer = latestNodeInstances.value.find((node) => node.nodeCode === `file-writer-${index}`)
  return writer?.status ? instanceStatus(writer.status) : reader?.status ? instanceStatus(reader.status) : instanceStatus(props.latestInstance.status)
}

// 获取节点写入行数
function nodeWriteCount(node) {
  const count = node?.writeCount ?? node?.outputCount ?? node?.writeRows ?? node?.rowCount ?? node?.outputRows ?? node?.dataCount
  return count === undefined || count === null || count === '' ? undefined : count
}

// 解析日志中的行数
function parseLogRowCount(content) {
  const matched = String(content || '').match(/(?:数据库输出数据量为|输出数据量为|输入数据量为|写入行数(?:为)?|写入数据量(?:为)?)\s*[:：]?\s*([\d,]+)/)
  if (!matched) return undefined
  const count = Number(matched[1].replace(/,/g, ''))
  return Number.isFinite(count) ? count : undefined
}

// 加载节点日志行数
async function loadNodeLogRowCount(node) {
  if (!node?.id) return undefined
  try {
    const response = await logDetailCat(node.id)
    return parseLogRowCount(response.data)
  } catch {
    return undefined
  }
}

// 加载所有文件写入行数
async function loadFileWriteCounts() {
  const entries = await Promise.all(props.files.map(async (file, index) => {
    const reader = latestNodeInstances.value.find((node) => node.nodeCode === `file-reader-${index}`)
    const writer = latestNodeInstances.value.find((node) => node.nodeCode === `file-writer-${index}`)
    const directCount = nodeWriteCount(writer)
    if (directCount !== undefined) return [index, directCount]
    const writerCount = await loadNodeLogRowCount(writer)
    if (writerCount !== undefined) return [index, writerCount]
    return [index, await loadNodeLogRowCount(reader)]
  }))
  fileWriteCounts.value = Object.fromEntries(entries.filter(([, count]) => count !== undefined))
}

// 加载数据
const loadData = async () => {
  if (!props.latestInstance?.id) {
    latestNodeInstances.value = []
    fileWriteCounts.value = {}
    return
  }

  try {
    const nodeRes = await listDppEtlNodeInstance({ pageNum: 1, pageSize: 200, taskInstanceId: props.latestInstance.id })
    const nodeData = nodeRes.data || {}
    latestNodeInstances.value = Array.isArray(nodeData) ? nodeData : nodeData.rows || []
    await loadFileWriteCounts()

    // 通知父组件文件执行状态已加载，可用于计算成功/失败数量
    emit('loaded', {
      fileRows: fileRows.value,
      latestNodeInstances: latestNodeInstances.value
    })
  } catch (error) {
    console.error('Failed to load node instances:', error)
  }
}

const fileRows = computed(() => props.files.map((file, index) => {
  const writer = latestNodeInstances.value.find((node) => node.nodeCode === `file-writer-${index}`)
  const executionStatus = getFileExecutionStatus(index)
  const writeCount = nodeWriteCount(writer) ?? fileWriteCounts.value[index] ?? '-'
  return {
    ...file,
    fileIndex: index + 1,
    sizeText: formatFileSize(file.size),
    targetTable: file.targetTable || '-',
    executionStatus: executionStatus === 'idle' ? 'notExecuted' : executionStatus,
    writeCount,
    description: writer?.remark || writer?.description || file.description || (executionStatus === 'failed' ? '文件执行失败。' : '固定结构文件，已完成结构确认。')
  }
}))

const fileTableStore = reactive({
  config: { notPagination: true, table: { stripe: true, rowKey: 'name', width: '100%', fit: true } },
  columns: [
    { label: '编号', prop: 'fileIndex', width: 90, sortable: true },
    { label: '文件信息', prop: 'name', slot: 'fileInfo', minWidth: 360, align: 'left' },
    { label: '文件类型', prop: 'type', width: 100, tag: true },
    { label: '文件大小', prop: 'sizeText', width: 120, sortable: true, sortBy: 'size' },
    { label: '目标表', prop: 'targetTable', slot: 'targetTable', width: 180 },
    { label: '执行状态', prop: 'executionStatus', slot: 'executionStatus', width: 130 },
    { label: '写入行数', prop: 'writeCount', width: 120 },
    { label: '操作', slot: 'action', width: 150, fixed: 'right' }
  ],
  func: () => Promise.resolve({ data: fileRows.value })
})

const executionAlertType = computed(() => selectedFile.value?.executionStatus === 'failed' ? 'danger' : selectedFile.value?.executionStatus === 'success' ? 'primary' : 'hint')
const executionAlertTitle = computed(() => selectedFile.value?.executionStatus === 'failed' ? '文件执行失败' : selectedFile.value?.executionStatus === 'success' ? '文件执行成功' : '文件尚未执行')

// 打开字段抽屉
function openFieldDrawer(file) {
  selectedFile.value = file
  fieldDrawerVisible.value = true
}

// 打开执行详情抽屉
function openExecutionDrawer(file) {
  selectedFile.value = file
  executionDrawerVisible.value = true
}

watch(() => props.latestInstance, loadData, { immediate: true })
watch(fileRows, () => {
  fileTableRef.value?.getList()
}, { flush: 'post', deep: true })

defineExpose({
  loadData,
  fileRows,
  getFileExecutionStatus
})
</script>
