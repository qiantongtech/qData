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
  <div class="app-container" ref="appContainer">
    <StatsCardContainer
      :cards="stats"
      :selected-index="selectedStatsIndex"
      :show-panel="selectedStatsIndex >= 0"
      :stats-time="statsTime"
      @card-click="handleStatsCardClick"
      @refresh="handleQuery"
    />
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar v-bind="searchStore" :params="tableStore.params" @query="handleQuery" @reset="resetQuery" />
      </template>
      <template #actions-data>
        <el-button type="primary" plain @click="openCreate"><i class="iconfont-mini icon-xinzeng mr5"></i>新增</el-button>
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #taskCode="{ row }"><div class="text-ellipsis" :title="String(row.taskCode || row.code || row.id || '-')">{{ row.taskCode || row.code || row.id || '-' }}</div></template>
        <template #lastExecute="{ row }">
          <el-tag v-if="executionStatus(row) === 'partial_success'" type="warning" size="small" @click="openTaskLogDialog(row)" style="cursor: pointer;">部分成功</el-tag>
          <el-tag v-else-if="executionStatus(row) === 'idle'" type="info" size="small">未执行</el-tag>
          <StatusTag v-else size="small" :status="executionStatus(row)" @click="openTaskLogDialog(row)" style="cursor: pointer;" />
          <div class="last-execute-info">
            <div class="last-execute-info__row">
              <el-tooltip
                effect="dark"
                :content="row.lastExecutionTime"
                placement="top"
                :disabled="!row.lastExecutionTime"
              >
                <span class="last-execute-info__value">{{
                  row.lastExecutionTime ? timeAgo(row.lastExecutionTime) : '-'
                }}</span>
              </el-tooltip>
              <span class="ml10"></span>
              <span class="last-execute-info__value">{{
                row.duration || "-"
              }}</span>
            </div>
          </div>
        </template>
        <template #status="{ row }">
          <el-switch
            v-model="row.status"
            active-value="1"
            :inactive-value="getStatus(row.status)"
            @change="handleStatusChange(row)"
            :disabled="row.status == '-1'"
          />
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="Edit" :disabled="row.status == 1" @click="openEdit(row)">配置</el-button>
          <el-button link type="primary" icon="View" @click="openDetail(row)">详情</el-button>
          <el-popover placement="bottom" :width="100" trigger="click">
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div class="task-action-list">
              <el-button link type="primary" icon="VideoPlay" :disabled="row.status != 1" :loading="executeLoading[row.id]" @click="execute(row)">执行一次</el-button>
              <el-button link type="primary" icon="Stopwatch" @click="openInstances(row)">运行实例</el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <instance
      :visible="DataView"
      :taskType="7"
      @update:visible="DataView = $event"
      :data="form"
      title="运行实例"
    />
    <TaskLogDialog ref="taskLogDialogRef" />
  </div>
</template>

<script setup name="FileImport">
import { computed, reactive, ref, watch, onActivated, getCurrentInstance } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from '@/store/system/user'
import { listDppEtlTask, startDppEtlTask, updateReleaseJobTask } from '@/api/dpp/task/index.js'
import { getEtlTaskInstanceStatistics } from '@/api/dpp/instance/job.js'
import { timeAgo } from "@/utils/time"
import StatsCardContainer from '@/views/dpp/components/logs/statsCardContainer.vue'
import StatusTag from '@/views/dpp/components/logs/statusTag.vue'
import instance from '@/views/dpp/components/logs/instance.vue'
import TaskLogDialog from '@/views/dpp/components/logs/taskLog.vue'
import runningTaskIcon from '@/assets/modules/dpp/icons/etl/instance/running-task.svg'
import todayErrorTaskIcon from '@/assets/modules/dpp/icons/etl/instance/today-error-task.svg'
import todayExecutionIcon from '@/assets/modules/dpp/icons/etl/instance/today-execution.svg'
import todaySuccessRateIcon from '@/assets/modules/dpp/icons/etl/instance/today-success-rate.svg'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const router = useRouter()

const appContainer = ref()
const tasks = ref([])
const total = ref(0)
const statsTime = ref('')
const executeLoading = reactive({})

const instanceStats = ref({ todaySuccessCount: 0, todayErrorCount: 0, todayExecuteCount: 0 })
const selectedStatsIndex = ref(-1)
const taskTotal = ref(0)

const stats = computed(() => [
  { name: '入库任务', value: taskTotal.value, iconSrc: runningTaskIcon, unit: '个' },
  { name: '成功实例', value: instanceStats.value.todaySuccessCount || 0, iconSrc: todaySuccessRateIcon, unit: '个' },
  { name: '异常实例', value: instanceStats.value.todayErrorCount || 0, iconSrc: todayErrorTaskIcon, unit: '个' },
  { name: '任务实例', value: instanceStats.value.todayExecuteCount || 0, iconSrc: todayExecutionIcon, unit: '个' }
])

// 补充任务对象的附加信息，如文件数、目标表数等
function enrichTask(task) {
  let draft = {}
  try { draft = task.draftJson ? JSON.parse(task.draftJson) : {} } catch { draft = {} }
  const files = draft.fileImport?.files || []
  return {
    ...task,
    description: task.description || '固定结构文件批量入库任务',
    taskCode: task.code || task.taskCode || task.id,
    fileCount: task.fileCount ?? files.length,
    tableCount: task.tableCount ?? new Set(files.map((file) => file.targetTable).filter(Boolean)).size,
    lastExecutionTime: task.lastExecuteTime || task.lastExecutionTime || task.executeTime || task.endTime || '',
    lastExecutionStatus: task.lastExecuteStatus || task.lastExecutionStatus || ''
  }
}

// 解析并返回任务的执行状态文本
function executionStatusText(task) {
  const status = String(task.lastExecuteStatus || task.currentStatus || task.executionStatus || task.lastExecutionStatus || '').toLowerCase()
  if (['partial_success', 'partial'].includes(status)) return '部分成功'
  if (['1', '2', '7', 'success', 'succeeded'].includes(status)) return '成功'
  if (['6', '-3', 'failed', 'failure', 'error'].includes(status)) return '失败'
  return '未执行'
}

// 将执行状态文本映射为状态标识符
function executionStatus(task) {
  const status = executionStatusText(task)
  return status === '成功' ? 'success' : status === '部分成功' ? 'partial_success' : status === '失败' ? 'failed' : 'idle'
}

const tableRef = ref()
const tableStore = reactive({
  config: { sort: true, table: { stripe: true, rowKey: 'id', width: '100%', fit: true, defaultSort: { prop: 'create_time', order: 'descending' } } },
  columns: [
    { label: '编号', prop: 'taskCode', slot: 'taskCode', width: 190, sortable: true },
    {
      label: '任务信息',
      prop: 'name',
      align: 'left',
      width: 420,
      info: {
        title: 'name',
        desc: 'description',
        click: (row) => openDetail(row)
      }
    },
    { label: '文件数', prop: 'fileCount', width: 100,sortable: true,
      sortableKey: "fileCount", },
    { label: '目标表数', prop: 'tableCount', sortable: true,
      sortableKey: "tableCount",  },
    { label: '最近执行信息', width: 300, slot: 'lastExecute', align: 'left',  headerTooltip: "点击下方的状态标签，任务运行中可查看实时日志，运行结束可查看最新日志。",
      showHeaderTooltip: true,},
    {
      label: "任务状态",
      minWidth: 100,
      slot: "status",

    },
    { label: '更新时间', prop: 'updateTime', date: true, width: 200, sortable: true,
      sortableKey: "updateTime",},
    { label: '操作', align: 'center', fixed: 'right', slot: 'action', width: 220 }
  ],
  func: listWrapper,
  params: { type: '7', projectId: userStore.projectId, projectCode: userStore.projectCode, name: '', status: '', cardFilter: '' },
  events: { formatData: (rows) => rows.map(enrichTask) }
})

const searchStore = reactive({
  items: [
    { label: '任务名称', prop: 'name', align: 'left', component: { is: 'input', placeholder: '请输入任务名称' } },
    { label: '最近状态', prop: 'status', component: { is: 'select', placeholder: '请选择最近状态', options: [{ label: '未执行', value: 'idle' }, { label: '成功', value: 'success' }, { label: '部分成功', value: 'partial_success' }, { label: '失败', value: 'failed' }] } }
  ]
})

// 检查当前是否有选中的项目范围
function hasProjectScope() { return Boolean(userStore.projectId || userStore.projectCode) }
// 将当前项目参数同步到表格请求参数中
function syncProjectParams() { tableStore.params.projectId = userStore.projectId; tableStore.params.projectCode = userStore.projectCode }

// 清空列表并重置相关统计数据
function emptyListResult() {
  tasks.value = []
  total.value = 0
  taskTotal.value = 0
  instanceStats.value = { todaySuccessCount: 0, todayErrorCount: 0, todayExecuteCount: 0 }
  return Promise.resolve({ code: 200, data: { rows: [], total: 0 } })
}

// 加载当前项目下的任务实例统计信息
function loadInstanceStatistics() {
  return getEtlTaskInstanceStatistics({ projectId: userStore.projectId, projectCode: userStore.projectCode, taskType: '7' }).then((res) => {
    const data = res.data || {}
    const todayExecuteCount = Number(data.todayExecuteCount ?? data.executeCount ?? data.totalCount ?? 0) || 0
    const todayErrorCount = Number(data.todayErrorCount ?? data.errorCount ?? data.failedCount ?? 0) || 0
    const todaySuccessCount = Number(data.todaySuccessCount ?? data.successCount ?? Math.max(todayExecuteCount - todayErrorCount, 0)) || 0
    instanceStats.value = { ...data, todayExecuteCount, todayErrorCount, todaySuccessCount }
  })
}

// 列表数据获取的包装函数，处理数据聚合与本地过滤逻辑
function listWrapper(params) {
  if (!hasProjectScope()) return emptyListResult()
  const cardFilter = String(params.cardFilter || '')
  const statusFilter = String(params.status || '')
  const query = { ...params, type: '7', projectId: userStore.projectId, projectCode: userStore.projectCode }
  delete query.cardFilter
  if (statusFilter) { delete query.status; query.pageNum = 1; query.pageSize = 1000 }
  return Promise.all([listDppEtlTask(query), loadInstanceStatistics()]).then(([res]) => {
    const data = res.data || {}
    const allRows = (data.rows || []).map(enrichTask)
    const rowsWithInstances = cardFilter === 'instances' ? allRows.filter((row) => row.taskInstanceId || row.lastExecutionTime) : allRows
    const filteredRows = statusFilter ? rowsWithInstances.filter((row) => executionStatus(row) === statusFilter) : rowsWithInstances
    const pageNum = Number(params.pageNum) || 1
    const pageSize = Number(params.pageSize) || 10
    const isClientFiltered = Boolean(statusFilter || cardFilter === 'instances')
    const rows = isClientFiltered ? filteredRows.slice((pageNum - 1) * pageSize, pageNum * pageSize) : filteredRows
    tasks.value = filteredRows
    total.value = isClientFiltered ? filteredRows.length : data.total || 0
    if (!params.name && !statusFilter && !cardFilter) taskTotal.value = data.total || 0
    statsTime.value = new Date().toLocaleString('zh-CN', { hour12: false })
    res.data = { ...data, rows, total: total.value }
    return res
  })
}

// 触发列表数据重新查询
function handleQuery() { tableRef.value?.getList() }

// 处理顶部统计卡片的点击过滤逻辑
function handleStatsCardClick(index) {
  const filters = ['', 'success', 'failed', 'instances']
  const filter = filters[index] || ''
  selectedStatsIndex.value = index
  tableStore.params.cardFilter = filter
  tableStore.params.status = filter === 'success' || filter === 'failed' ? filter : ''
  handleQuery()
}

// 重置查询条件及卡片过滤状态
function resetQuery() {
  selectedStatsIndex.value = -1
  tableStore.params.type = '7'
  tableStore.params.name = ''
  tableStore.params.status = ''
  tableStore.params.cardFilter = ''
  handleQuery()
}

// 跳转至新增页面
function openCreate() { router.push('/dpp/integratioTask/fileImport/add') }
// 跳转至修改页面
function openEdit(row) { router.push({ path: '/dpp/integratioTask/fileImport/edit', query: { id: row.id } }) }
// 跳转至详情页面
function openDetail(row) { router.push({ path: '/dpp/integratioTask/fileImport/detail', query: { id: row.id } }) }
// 实例查看
const DataView = ref(false)
const form = ref({})
const taskLogDialogRef = ref(null)

function openTaskLogDialog(row) {
  try {
    if (!row?.taskInstanceId) {
      proxy.$modal.msgWarning('暂无最近执行日志')
      return
    }
    if (taskLogDialogRef.value) {
      taskLogDialogRef.value.open(row.taskInstanceId)
    }
  } catch {
    //
  }
}

function openInstances(row) {
  form.value = { ...row, processType: 7 }
  DataView.value = true
}

// 提交执行一次任务的请求
async function execute(row) {
  if (!row?.id || executeLoading[row.id]) return
  executeLoading[row.id] = true
  try {
    await startDppEtlTask(row.id)
    proxy.$modal.msgSuccess('已提交执行请求，实例生成后会自动展示')
    window.setTimeout(handleQuery, 1500)
  } finally {
    executeLoading[row.id] = false
  }
}

const getStatus = (status) => {
  if (status == "-1") {
    return "-1";
  } else {
    return "0";
  }
};

function handleStatusChange(row) {
  const text = row.status == "1" ? "上线" : "下线";
  proxy.$modal.confirm('确认要"' + text + '","' + (row.name || row.taskCode) + '"文件入库任务吗？')
    .then(function () {
      updateReleaseJobTask({
        id: row.id,
        releaseState: row.status,
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      })
        .then(() => {
          proxy.$modal.msgSuccess("操作成功");
          handleQuery();
        })
        .catch(() => {
          row.status = row.status === "1" ? "0" : "1";
        });
    })
    .catch(() => {
      row.status = row.status === "1" ? "0" : "1";
    });
}

onActivated(() => {
  if (hasProjectScope() && tableRef.value) {
    handleQuery()
  }
})

watch(() => [userStore.projectId, userStore.projectCode], () => {
  syncProjectParams()
  if (hasProjectScope() && tableRef.value) handleQuery()
}, { immediate: true })
</script>

<style scoped lang="scss">
.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 auto;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}

.last-execute-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: var(--qt-font-size-base);
  color: #1e293b;
}

.last-execute-info__row {
  display: flex;
  align-items: center;
  min-width: 0;
}

.last-execute-info :deep(.el-tag) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  vertical-align: middle;
}

.last-execute-info :deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.last-execute-info :deep(.status-icon) {
  display: block;
  width: 12px !important;
  height: 12px !important;
}

.last-execute-info :deep(.status-text) {
  position: static;
  top: auto;
}

.last-execute-info :deep(.el-tag--small) {
  height: 20px;
  padding: 3px 6px;
  font-size: 10px !important;
  line-height: 18px;
}

.last-execute-info__label {
  flex: 0 0 auto;
  color: #64748b;
}

.last-execute-info__value {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
