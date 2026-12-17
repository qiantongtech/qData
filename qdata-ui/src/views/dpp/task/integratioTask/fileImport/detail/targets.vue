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
  <div class="targets-list-tab">
    <qt-wrap
      :columns="targetTableStore.columns"
      :table-ref="targetTableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="targetTableStore" ref="targetTableRef">
        <template #targetTable="{ row }">
          <div>{{ row.targetTable }}</div>
          <el-link type="primary" :underline="false" size="small">
            {{ row.fileCount > 1 ? `合并 ${row.fileCount} 个文件` : '单文件' }}
          </el-link>
        </template>
        <template #fileNames="{ row }">
          <div v-for="fileName in row.fileNames" :key="fileName">{{ fileName }}</div>
        </template>
        <template #writeOrder="{ row }">
          <el-tag type="primary" effect="light" round>{{ row.writeOrder }}</el-tag>
        </template>
        <template #structureStatus="{ row }">
          <!-- 结构校验不属于执行状态字典, 页面自行渲染 -->
          <el-tag
            size="small"
            :type="row.structureStatus === 'passed' ? 'success' : 'danger'"
          >
            {{ row.structureStatus === 'passed' ? '通过' : '未通过' }}
          </el-tag>
        </template>
        <template #importStatus="{ row }">
          <el-tag v-if="row.importStatus === 'notExecuted'" type="info" size="small">未执行</el-tag>
          <StatusTag v-else size="small" :status="row.importStatus" />
        </template>
      </qt-table>
    </qt-wrap>
    <!-- <div class="text-right text-gray mt10">共{{ targetRows.length }}个目标表，{{ fileCount }}个文件</div> -->
  </div>
</template>

<script setup name="FileImportTargets">
import { ref, reactive, computed, watch } from 'vue'
import StatusTag from '@/views/dpp/components/logs/statusTag.vue'

const props = defineProps({
  targetGroups: {
    type: Array,
    default: () => []
  },
  fileRows: {
    type: Array,
    default: () => []
  },
  files: {
    type: Array,
    default: () => []
  },
  fileCount: {
    type: Number,
    default: 0
  },
  latestInstance: {
    type: Object,
    default: null
  }
})

const targetTableRef = ref()

const targetRows = computed(() => props.targetGroups.map((group, index) => {
  const groupRows = group.files.map((file) => props.fileRows.find((row) => row.name === file.name && row.targetTable === group.targetTable))
  const statuses = groupRows.map((row) => row?.executionStatus)
  const importStatus = !props.latestInstance
    ? 'notExecuted'
    : statuses.some((status) => status === 'failed')
      ? 'failed'
      : statuses.length > 0 && statuses.every((status) => status === 'success')
        ? 'success'
        : statuses.some((status) => status === 'running')
          ? 'running'
          : 'notExecuted'
  return {
    ...group,
    fileNames: group.files.map((file) => file.name),
    fileCount: group.files.length,
    writeOrder: group.files.length ? props.files.indexOf(group.files[0]) + 1 : index + 1,
    structureStatus: group.files.every((file) => file.fields?.length && file.fields.every((field) => field.columnName?.trim())) ? 'passed' : 'notPassed',
    importStatus
  }
}))

const targetTableStore = reactive({
  config: { notPagination: true, table: { stripe: true, rowKey: 'targetTable', width: '100%', fit: true } },
  columns: [
    { label: '目标表', prop: 'targetTable', slot: 'targetTable', minWidth: 180, align: 'left' },
    { label: '文件名', prop: 'fileNames', slot: 'fileNames', minWidth: 360, align: 'left' },
    { label: '写入顺序', prop: 'writeOrder', slot: 'writeOrder', width: 100, sortable: true },
    { label: '文件数量', prop: 'fileCount', width: 100, sortable: true },
    { label: '结构校验', prop: 'structureStatus', slot: 'structureStatus', width: 120 },
    { label: '入库结果', prop: 'importStatus', slot: 'importStatus', width: 120 }
  ],
  func: () => Promise.resolve({ data: targetRows.value })
})

watch(targetRows, () => {
  targetTableRef.value?.getList()
}, { flush: 'post', deep: true })
</script>
