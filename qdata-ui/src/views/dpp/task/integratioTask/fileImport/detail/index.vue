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
    <QtDetailInfo
      :show="true"
      :data="task"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        idKey: 'code',
      statusKey: 'status',
        statusOptions: dpp_etl_task_status,
      }"
      :items="detailItems"
      :mode="'free'"
      @back="router.push('/dpp/integratioTask/fileImport')"
    />

    <div class="pagecont-bottom">
      <el-tabs v-model="activeTab" class="demo-tabs">

        <el-tab-pane label="文件列表" name="files">
          <FilesTab
            ref="filesTabRef"
            :files="files"
            :database-type="databaseType"
            :latest-instance="latestInstance"
            @loaded="onFilesLoaded"
          />
        </el-tab-pane>
        <el-tab-pane label="目标表关系" name="targets">
          <TargetsTab
            :target-groups="targetGroups"
            :file-rows="fileRows"
            :files="files"
            :file-count="files.length"
            :latest-instance="latestInstance"
          />
        </el-tab-pane>
        <el-tab-pane label="任务实例" name="instances">
          <InstancesTab
            ref="instancesTabRef"
            :task-id="route.query.id"
            :files-length="files.length"
            @loaded="onInstancesLoaded"
          />
        </el-tab-pane>
           <el-tab-pane label="详细信息" name="info">
          <InfoTab
            :task="task"
            :database-type="databaseType"
            :latest-instance="latestInstance"
            :success-file-count="successFileCount"
            :failed-file-count="failedFileCount"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="FileImportDetail">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const { proxy } = getCurrentInstance();
import { etlTask } from '@/api/dpp/task/index.js'

import InfoTab from './info.vue'
import FilesTab from './files.vue'
import TargetsTab from './targets.vue'
import InstancesTab from './instances.vue'
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");
const route = useRoute()
const router = useRouter()
const loading = ref(false)
const activeTab = ref(route.query.tab === 'instances' ? 'instances' : (route.query.tab || 'files'))

const task = ref({})
const instancesList = ref([])
const fileRows = ref([])
const latestNodeInstances = ref([])

const instancesTabRef = ref()
const filesTabRef = ref()

/**
 * 解析任务的导入配置信息
 * 从 draftJson 中提取 fileImport 配置项
 */
const importConfig = computed(() => {
  try {
    return JSON.parse(task.value.draftJson || '{}').fileImport || {}
  } catch {
    return {}
  }
})

/**
 * 获取文件列表
 */
const files = computed(() => importConfig.value.files || [])

/**
 * 将文件按目标表进行分组归类
 * @returns {Array} 分组后的目标表及对应文件列表数组
 */
const targetGroups = computed(() => Object.values(files.value.reduce((groups, file) => {
  const key = file.targetTable || '未命名表'
  ;(groups[key] ||= { targetTable: key, files: [] }).files.push(file)
  return groups
}, {})))

/**
 * 获取最新一次运行的任务实例
 */
const latestInstance = computed(() => instancesList.value[0])

/**
 * 计算目标数据源的数据库类型
 * 优先取配置中的类型，没有则取任务层级的类型，并将 mysql 统一格式化为 MySQL
 */
const databaseType = computed(() => {
  const type = importConfig.value.targetDatasource?.datasourceType || importConfig.value.targetDatasource?.type || task.value.datasourceType
  return type ? String(type).replace(/^MySql$/i, 'MySQL') : '-'
})

/**
 * 统计执行成功的文件数量
 * 通过调用 filesTabRef 子组件的方法获取单个文件执行状态
 */
const successFileCount = computed(() => {
  if (!latestInstance.value) return '-'
  if (!filesTabRef.value) return 0
  return files.value.reduce((count, file, index) => count + (filesTabRef.value.getFileExecutionStatus(index) === 'success' ? 1 : 0), 0)
})

/**
 * 统计执行失败的文件数量
 * 通过调用 filesTabRef 子组件的方法获取单个文件执行状态
 */
const failedFileCount = computed(() => {
  if (!latestInstance.value) return '-'
  if (!filesTabRef.value) return 0
  return files.value.reduce((count, file, index) => count + (filesTabRef.value.getFileExecutionStatus(index) === 'failed' ? 1 : 0), 0)
})

/**
 * 顶部详情栏展示的配置项列表
 */
const detailItems = computed(() => [
  { label: '文件数量', value: files.value.length },
  { label: '目标表数量', value: targetGroups.value.length },
  { label: '目标数据源', value: importConfig.value.targetDatasource?.datasourceName || '-' },
  { label: '描述', key: 'description', span: 24, ellipsisClass: 'ellipsis-2', className: 'mt2 mb2' }
])

/**
 * 实例列表数据加载完成后的回调处理
 * @param {Object} data - 包含实例列表的数据对象
 */
function onInstancesLoaded(data) {
  instancesList.value = data.instancesList || []
}

/**
 * 文件列表数据加载完成后的回调处理
 * @param {Object} data - 包含文件行和最新节点实例的数据对象
 */
function onFilesLoaded(data) {
  fileRows.value = data.fileRows || []
  latestNodeInstances.value = data.latestNodeInstances || []
}

/**
 * 加载当前任务的详情数据
 * 通过路由中的 id 参数请求后端接口获取任务信息
 */
async function loadTaskDetail() {
  if (!route.query.id) return
  loading.value = true
  try {
    const taskRes = await etlTask(route.query.id)
    task.value = taskRes.data || {}
  } finally {
    loading.value = false
  }
}

// 监听路由中任务ID的变化，自动触发任务详情的加载
watch(() => route.query.id, loadTaskDetail, { immediate: true })
</script>
