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
  <div class="app-container" ref="app-container">
    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
      <template #search>
        <qt-search-bar :items="searchItems" :params="tableStore.params"
          @query="tableRef.resetQuery()" @reset="tableRef.resetQuery()" />
      </template>
      <template #actions-data>
        <el-button type="primary" plain @click="edit()">
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button type="danger" plain icon="Delete"
          :disabled="!selection.length || busy || selection.some(row => row.validFlag)" @click="remove(selection)">批量删除</el-button>
      </template>

      <qt-table ref="tableRef" v-bind="tableStore">
        <template #name="{ row }">
          <el-button link type="primary" @click="openDetail(row)">{{ row.name }}</el-button>
        </template>
        <template #content="{ row }">
          <button type="button" class="period-link flex-center fz14 grey-black-text" @click="openPreview(row)">
            <el-icon class="mr5 blue-text"><Clock /></el-icon>
            <span class="text-ellipsis" :title="formatScheduleTime(row.content)">{{ formatScheduleTime(row.content) }}</span>
          </button>
        </template>
        <template #validFlag="{ row }">
          <el-switch :model-value="row.validFlag" :disabled="busy" @change="toggle(row)" />
        </template>
        <template #ownerName="{ row }">
          {{ row.ownerName || '-' }}
          <div v-if="row.contactNumber" class="text-muted">{{ row.contactNumber }}</div>
        </template>
        <template #creatorName="{ row }">
          {{ row.creatorName || row.createBy || '-' }}
          <div v-if="row.creatorContact" class="text-muted">{{ row.creatorContact }}</div>
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="View" @click="openDetail(row)">详情</el-button>
          <el-button link type="primary" icon="Edit"
            :disabled="row.validFlag || busy" @click="edit(row)">修改</el-button>
          <el-button link type="danger" icon="Delete"
            :disabled="row.validFlag || busy" @click="remove([row])">删除</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog v-model="previewOpen" title="执行时间预览" width="min(620px, 95vw)" align-center :append-to="$refs['app-container']" destroy-on-close draggable>
      <dl class="preview-info">
        <dt>调度名称：</dt><dd>{{ previewRow.name }}</dd>
        <dt>调度周期：</dt><dd>{{ formatScheduleTime(previewRow.content) }}</dd>
        <dt>Cron 表达式：</dt><dd>{{ previewRow.content }}</dd>
      </dl>
      <ExecutionTimes :content="previewRow.content" />
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="previewOpen = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="editing" :title="draft.id ? '修改调度' : '新增调度'" width="700px" draggable
      destroy-on-close :append-to="$refs['app-container']" :close-on-click-modal="!busy">
      <el-form ref="form" :model="draft" label-width="110px" @submit.prevent>
        <el-form-item label="调度名称" prop="name" :rules="{ required: true, message: '请输入调度名称' }">
          <el-input v-model.trim="draft.name" maxlength="64" placeholder="请输入调度名称" />
        </el-form-item>
        <el-form-item label="调度周期" prop="content" :rules="{ required: true, message: '请配置调度周期' }">
          <el-input readonly :model-value="draft.content ? formatScheduleTime(draft.content) : ''"
            placeholder="请配置调度周期" @click="cronOpen = true">
            <template #append><el-button type="primary" class="qt-btn-theme" @click="cronOpen = true">配置</el-button></template>
          </el-input>
        </el-form-item>
        <el-form-item label="Cron 表达式">
          <el-input :model-value="draft.content" disabled placeholder="配置调度周期后自动生成" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="draft.ownerUserId" filterable clearable placeholder="请选择负责人">
            <el-option v-for="u in users" :key="u.userId" :value="u.userId" :label="u.nickName || '-'" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input :model-value="contactNumber" disabled placeholder="随负责人自动带出" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder" :rules="{ required: true, message: '请输入排序' }">
          <el-input-number v-model="draft.sortOrder" style="width: 100%" controls-position="right" :min="0" :max="999999" :precision="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="draft.validFlag">
            <el-radio :value="true">启用</el-radio><el-radio :value="false">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input class="schedule-description" v-model="draft.description" type="textarea" :rows="3" maxlength="512" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editing = false">取消</el-button>
          <el-button type="primary" :loading="busy" @click="save">确定</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog v-model="cronOpen" title="Cron表达式生成器" width="850px" destroy-on-close :append-to="$refs['app-container']">
      <Crontab :expression="draft.content" @fill="draft.content = $event" @hide="cronOpen = false" />
    </el-dialog>
  </div>
</template>

<script setup name="attSchedulerTemp">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock } from '@element-plus/icons-vue'
import ExecutionTimes from './ExecutionTimes.vue'
import Crontab from '@/components/QtCrontab/index.vue'
import { formatScheduleTime } from '@/utils/cronUtils'
import { deptUserTree } from '@/api/system/system/user'
import { listSchedules, saveSchedule, deleteSchedules, changeStatus } from '@/api/att/schedulerTemp'

const users = ref([])
const selection = ref([])
const tableRef = ref(null)
const tableStore = reactive({
  config: {
    sort: true,
    search: true,
    table: {
      stripe: true,
      rowKey: 'id',
      defaultSort: { prop: 'sortOrder', order: 'ascending' },
      onSelectionChange: rows => { selection.value = rows }
    }
  },
  columns: [
    { type: 'selection', width: 55, align: 'center' },
    { label: '编号', prop: 'id', width: 90, align: 'center', sortable: true },
    { label: '调度名称', prop: 'name', slot: 'name', minWidth: 160, align: 'left' },
    { label: '描述', prop: 'description', minWidth: 150, align: 'left', showOverflowTooltip: { effect: 'light' } },
    { label: '调度周期', prop: 'content', slot: 'content', minWidth: 200, align: 'left' },
    { label: '状态', prop: 'validFlag', slot: 'validFlag', width: 80, align: 'center' },
    { label: '排序', prop: 'sortOrder', width: 90, align: 'center', sortable: true },
    { label: '负责人', prop: 'ownerName', slot: 'ownerName', minWidth: 130, align: 'left' },
    { label: '创建人', prop: 'creatorName', slot: 'creatorName', minWidth: 130, align: 'left' },
    { label: '创建时间', prop: 'createTime', width: 175, align: 'left', sortable: true, date: true },
    { label: '操作', slot: 'action', fixed: 'right', width: 220, align: 'center', class: 'small-padding fixed-width' }
  ],
  params: { name: undefined, validFlag: undefined, creatorId: undefined, createTime: [] },
  func: async ({ createTime, isAsc, ...params }) => {
    if (createTime?.length === 2) {
      params.beginTime = createTime[0] + ' 00:00:00'
      params.endTime = createTime[1] + ' 23:59:59'
    }
    params.isAsc = isAsc === 'descending' ? 'desc' : 'asc'
    return { data: (await listSchedules(params)).data }
  }
})

const searchItems = computed(() => [
  { label: '调度名称', prop: 'name', component: { is: 'input', placeholder: '请输入调度名称' } },
  {
    label: '状态', prop: 'validFlag',
    component: { is: 'select', options: [{ label: '启用', value: true }, { label: '禁用', value: false }] }
  },
  {
    label: '创建人', prop: 'creatorId',
    component: { is: 'select', options: users.value.map(u => ({ label: u.nickName || '-', value: u.userId })) }
  },
  {
    label: '创建时间', prop: 'createTime',
    component: { is: 'date-picker', type: 'daterange', valueFormat: 'YYYY-MM-DD',
      startPlaceholder: '开始日期', endPlaceholder: '结束日期' }
  }
])

const router = useRouter()
const previewOpen = ref(false)
const previewRow = ref({})

function openDetail(row) {
  router.push({ path: '/att/schedulerTemp/detail', query: { id: row.id } })
}

function openPreview(row) {
  previewRow.value = row
  previewOpen.value = true
}

const editing = ref(false)
const cronOpen = ref(false)
const draft = ref({})
const contactNumber = computed(() => {
  const owner = users.value.find(user => user.userId == draft.value.ownerUserId)
  return owner?.phonenumber || ''
})
const form = ref()
const busy = ref(false)

function edit(row = {}) {
  const { id, name, content, ownerUserId, sortOrder = 0, validFlag = false, description } = row
  draft.value = { id, name, content, ownerUserId, sortOrder, validFlag, description }
  editing.value = true
}

async function mutate(action, message) {
  if (busy.value) return
  busy.value = true
  try {
    await action()
    ElMessage.success(message)
    tableRef.value.getList()
  } finally {
    busy.value = false
  }
}

function confirmDisable(name) {
  return ElMessageBox.confirm('确定禁用「' + name + '」吗？禁用后不可新选该周期，已配置的任务不受影响。',
    '禁用调度', { type: 'warning', confirmButtonText: '确认禁用' }).catch(() => false)
}

async function save() {
  if (!await form.value.validate().catch(() => false)) return
  const data = { ...draft.value, ownerUserId: draft.value.ownerUserId || null, contactNumber: contactNumber.value }
  await mutate(async () => {
    await saveSchedule(data)
    editing.value = false
  }, data.id ? '修改成功' : '新增成功')
}

async function toggle(row) {
  const disabling = row.validFlag
  if (disabling && !await confirmDisable(row.name)) return
  await mutate(() => changeStatus(row.id, !disabling), disabling ? '禁用成功' : '启用成功')
}

async function remove(items) {
  if (items.some(row => row.validFlag)) {
    ElMessage.warning('所选调度中存在已启用的配置，请先禁用')
    return
  }
  const target = items.length === 1 ? '「' + items[0].name + '」' : '所选 ' + items.length + ' 个调度周期'
  const confirmed = await ElMessageBox.confirm('确定删除' + target + '吗？删除后将无法恢复。',
    '删除确认', { type: 'warning', confirmButtonText: '删除' }).catch(() => false)
  if (confirmed) await mutate(() => deleteSchedules(items.map(row => row.id)), '删除成功')
}

onMounted(() => {
  deptUserTree().then(res => { users.value = res.data })
})
</script>

<style scoped>
.preview-info {
  display: grid;
  grid-template-columns: 100px minmax(0, 1fr);
  gap: var(--qt-space-3);
  margin: 0 0 22px;
  font-size: var(--qt-font-size-base);
  line-height: 1.7;
}
.preview-info dt {
  color: var(--qt-text-secondary);
  font-weight: var(--qt-font-weight-regular);
}
.preview-info dd {
  margin: 0;
  color: var(--qt-text-primary);
  overflow-wrap: anywhere;
}
.period-link {
  max-width: 100%;
  padding: 0;
  border: none;
  background: none;
  color: inherit;
  cursor: pointer;
}
.schedule-description :deep(.el-input__count)::after {
  content: '个字符';
}
</style>
