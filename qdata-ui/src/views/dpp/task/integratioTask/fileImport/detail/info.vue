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
  <div class="basicInfo">
    <QtDescriptionsInfo
      :column="2"
      :data="infoData"
      :items="items"
      :border="true"
    >
      <template #executionResult="{ data }">
        <el-tag :type="data.executionResultType">{{ data.executionResult }}</el-tag>
      </template>
    </QtDescriptionsInfo>
  </div>
</template>

<script setup name="FileImportInfo">
import { computed } from 'vue'

const props = defineProps({
  task: {
    type: Object,
    default: () => ({})
  },
  databaseType: {
    type: String,
    default: '-'
  },
  latestInstance: {
    type: Object,
    default: () => null
  },
  successFileCount: {
    type: [Number, String],
    default: '-'
  },
  failedFileCount: {
    type: [Number, String],
    default: '-'
  }
})

function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).replace('T', ' ').replace(/\.\d+([+-]\d{2}:?\d{2}|Z)?$/, '')
  const pad = (number) => String(number).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const latestExecutionTime = computed(() => formatDateTime(props.latestInstance?.startTime || props.latestInstance?.createTime || props.task.lastExecuteTime))

function instanceStatus(status) {
  const value = String(status || '').toLowerCase()
  if (['0', '1', '12', 'running'].includes(value)) return 'running'
  if (['7', 'success'].includes(value)) return 'success'
  if (['6', 'failed', 'error'].includes(value)) return 'failed'
  return 'idle'
}

const executionResult = computed(() => {
  if (!props.latestInstance) return '未执行'
  if (props.successFileCount > 0 && props.failedFileCount > 0) return '最近部分成功'
  if (props.failedFileCount > 0 || instanceStatus(props.latestInstance.status) === 'failed') return '失败'
  if (props.successFileCount > 0 || instanceStatus(props.latestInstance.status) === 'success') return '成功'
  return '执行中'
})

const executionResultType = computed(() => ({ 成功: 'success', 失败: 'danger', 最近部分成功: 'warning', 执行中: 'info', 未执行: 'info' }[executionResult.value] || 'info'))

const infoData = computed(() => ({
  createBy: props.task.createBy || props.task.createByName || '-',
  createTime: props.task.createTime || '-',
  databaseType: props.databaseType,
  latestExecutionTime: latestExecutionTime.value,
  executionResult: executionResult.value,
  executionResultType: executionResultType.value,
  successFileCount: props.successFileCount,
  failedFileCount: props.failedFileCount,
  remark: props.task.remark || '-'
}))

const items = computed(() => [

  { key: "databaseType", label: "数据库类型" },
  { key: "latestExecutionTime", label: "最近执行时间" },
  { key: "executionResult", label: "执行结果", slot: "executionResult" },
  { key: "successFileCount", label: "成功文件" },
  { key: "failedFileCount", label: "失败文件" },
    { key: "createBy", label: "创建人" },
  { key: "createTime", label: "创建时间" },
  { key: "remark", label: "备注", span: 2 }
])
</script>
