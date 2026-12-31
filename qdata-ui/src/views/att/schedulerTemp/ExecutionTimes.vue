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
  <template v-if="!inTab">
    <div class="h2-title">基础信息</div>
    <el-form class="preview-info" label-width="110px">
      <el-form-item label="调度名称"><div class="form-readonly">{{ name }}</div></el-form-item>
      <el-form-item label="调度周期"><div class="form-readonly">{{ formatScheduleTime(content) }}</div></el-form-item>
      <el-form-item label="Cron 表达式"><div class="form-readonly">{{ content }}</div></el-form-item>
    </el-form>
    <div class="h2-title">未来5次执行时间</div>
  </template>
  <qt-wrap :columns="columns" :table-ref="{ getList: refresh }"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
>
    <template #actions-data>
      <qt-guide-tip-panel
        type="plain"
        title="根据当前调度周期计算未来 5 次执行时间，仅供参考，不代表实际任务运行记录。"
      />
    </template>
    <CrontabResult :key="previewKey" :ex="content" v-slot="{ times }">
      <el-table :data="times.slice(offset, offset + limit)" stripe empty-text="暂无后续执行时间">
        <el-table-column v-if="!columns[0].hide" type="index" :index="offset + 1"
          :label="columns[0].label" width="100" align="center"
/>
        <el-table-column v-if="!columns[1].hide" :label="columns[1].label" min-width="200">
          <template #default="{ row }">{{ row }}</template>
        </el-table-column>
        <el-table-column v-if="!columns[2].hide" :label="columns[2].label" min-width="110">
          <template #default="{ row }">{{ weekday.format(new Date(row.replace(' ', 'T'))) }}</template>
        </el-table-column>
      </el-table>
      <qt-pagination v-model:page="page" v-model:limit="limit"
        :total="times.length" :page-sizes="[5, 10, 20, 50]" :auto-scroll="false"
/>
    </CrontabResult>
  </qt-wrap>
</template>

<script setup>
import { computed, ref } from 'vue'
import { formatScheduleTime } from '@/utils/cronUtils'
import CrontabResult from '@/components/QtCrontab/result.vue'

defineProps({ name: String, inTab: Boolean, content: { type: String, required: true } })
const columns = ref([
  { prop: 'index', label: '序号' },
  { prop: 'time', label: '预计执行时间' },
  { prop: 'weekday', label: '星期' }
])
const page = ref(1)
const limit = ref(5)
const offset = computed(() => (page.value - 1) * limit.value)
const previewKey = ref(0)
const weekday = new Intl.DateTimeFormat('zh-CN', { weekday: 'long' })

function refresh() {
  page.value = 1
  previewKey.value++
}
</script>

<style scoped>
.preview-info {
  margin-bottom: 22px;
}
</style>
