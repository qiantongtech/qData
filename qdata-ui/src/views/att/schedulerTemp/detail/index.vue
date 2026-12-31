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
    <template v-if="detail">
      <qt-detail-info mode="free" :data="detail" :header="{ className: 'clearfixs qt-actions-sm', nameKey: 'name' }"
        :items="detailItems" time-format="{y}-{m}-{d} {h}:{i}:{s}">
        <template #period="{ data }">
          <div class="flex-center grey-black-text">
            <el-icon class="mr5 blue-text"><Clock /></el-icon>
            <span class="text-ellipsis" :title="formatScheduleTime(data.content)">{{ formatScheduleTime(data.content) }}</span>
          </div>
        </template>
      </qt-detail-info>
      <div class="pagecont-bottom">
        <el-tabs model-value="execution">
          <el-tab-pane label="未来5次执行时间" name="execution">
            <ExecutionTimes :content="detail.content" in-tab />
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
    <el-empty v-else-if="!loading" :description="failed ? '调度详情加载失败' : '调度不存在或已删除'">
      <el-button type="primary" plain @click="router.back()">返回</el-button>
    </el-empty>
  </div>
</template>

<script setup name="attSchedulerTempDetail">
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock } from '@element-plus/icons-vue'
import ExecutionTimes from '../ExecutionTimes.vue'
import { formatScheduleTime } from '@/utils/cronUtils'
import { listSchedules } from '@/api/att/schedulerTemp'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const loading = ref(false)
const failed = ref(false)
const detailItems = [
  { label: '调度周期', key: 'content', slot: 'period' },
  { label: 'Cron 表达式', key: 'content' },
  { label: '负责人', key: 'ownerName', formatter: (name, row) => [name, row.contactNumber].filter(Boolean).join(' / ') },
  { label: '描述', key: 'description', span: 24 },
  { label: '创建人', key: 'creatorName', formatter: (name, row) => [name || row.createBy, row.creatorContact].filter(Boolean).join(' / ') },
  { label: '创建时间', key: 'createTime' },
  { label: '更新时间', key: 'updateTime' }
]

watch(() => route.query.id, async id => {
  detail.value = null
  failed.value = false
  loading.value = false
  if (!id) return
  loading.value = true
  try {
    const { data: page } = await listSchedules({ id, pageNum: 1, pageSize: 1 })
    const rows = page?.rows || []
    if (route.query.id === id) detail.value = rows.find(row => String(row.id) === id)
  } catch {
    if (route.query.id === id) failed.value = true
  } finally {
    if (route.query.id === id) loading.value = false
  }
}, { immediate: true })
</script>
