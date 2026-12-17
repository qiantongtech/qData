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

<!-- problemData.vue -->
<template>
    <el-dialog
      v-model="visible"
      :title="td('da.qualityTaskLog.problemData.title')"
      class="medium-dialog"
      destroy-on-close
    >
        <qt-wrap
          :columns="tableColumns"
          :table-ref="sharedTableRef1"
          :config="{ fullContent: false, search: true, actions: { table: { columns: false } } }"
        >
          <template #search>
            <qt-search-bar
              :params="queryParams"
              ref="queryRef"
              :config="{ form: { class: 'btn-style', labelPosition: labelPosition } }"
            >
              <template #fields>
                <el-form-item
                  v-for="(fieldName, index) in visibleFields"
                  :key="index"
                  :label="getFieldLabel(fieldName)"
                  :prop="'keyWordData.' + fieldName"
                  :label-position="labelPosition"
                >
                    <el-input
                      v-model="queryParams.keyWordData[fieldName]"
                      :placeholder="`${td('da.qualityTaskLog.inputPlaceholder')} ${getFieldLabel(fieldName)}`"
                      clearable
                      class="el-form-input-width"
                    />
                </el-form-item>
                <template v-if="showMoreFields">
                    <el-form-item
                      v-for="(fieldName, index) in moreFields"
                      :key="'more-' + index"
                      :label="getFieldLabel(fieldName)"
                      :prop="'keyWordData.' + fieldName"
                      :label-position="labelPosition"
                    >
                        <el-input
                          v-model="queryParams.keyWordData[fieldName]"
                          :placeholder="`${td('da.qualityTaskLog.inputPlaceholder')} ${getFieldLabel(fieldName)}`"
                          clearable
                          class="el-form-input-width"
                        />
                    </el-form-item>
                </template>
                <!-- More/collapse button -->
                <!-- Query/reset buttons -->
              </template>
              <template #actions>
                <el-form-item v-if="columnFields.length > 3" :label-position="labelPosition">
                    <el-button type="primary" link @click="toggleMore">
                        {{ showMoreFields ? td('da.qualityTaskLog.problemData.collapse') : td('da.qualityTaskLog.problemData.more') }}
                        <el-icon>
                            <ArrowUp v-if="showMoreFields" />
                            <ArrowDown v-else />
                        </el-icon>
                    </el-button>
                </el-form-item>
                <el-form-item :label-position="labelPosition">
                    <el-button
                      plain
                      type="primary"
                      @click="handleQuery"
                      @mousedown.prevent
                    >
                        <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
                    </el-button>
                    <el-button @click="resetQuery" @mousedown.prevent>
                        <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
                    </el-button>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <div class="dialog-header">

                        <el-row align="middle" justify="space-between" style="width: 100%">
                            <el-col :span="12">
                                <el-space>
                                    <el-button
                                      link
                                      type="danger"
                                      :icon="SemiSelect"
                                      :disabled="selectedRows.length === 0"
                                      @click="addIgnore"
                                    >
                                        {{ td('da.qualityTaskLog.problemData.batchIgnore') }}
                                    </el-button>
                                    <el-button link type="info" :icon="SemiSelect">{{ td('da.qualityTaskLog.problemData.batchReFix') }}</el-button>
                                    <el-button link type="info" :icon="RefreshLeft">{{ td('da.qualityTaskLog.problemData.batchRevokeIgnored') }}</el-button>
                                    <el-button link type="info" :icon="RefreshLeft">{{ td('da.qualityTaskLog.problemData.batchRevokeDeferred') }}</el-button>
                                    <el-button link type="info" :icon="RefreshLeft">{{ td('da.qualityTaskLog.problemData.batchReturn') }}</el-button>
                                </el-space>
                            </el-col>
                        </el-row>
                    </div>
          </template>
          <qt-table
            :columns="tableColumns"
            ref="sharedTableRef1"
            :data="filteredData"
            border
            style="width: 100%; "
            @selection-change="handleSelectionChange"
            height="55vh"
            :loading="loading"
            :refresh="getList"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #column2="scope">
                <div class="data-field" :title="td('da.qualityTaskLog.problemData.viewAll')" @click="openDetails(scope.row)">
                    <div v-for="(item, index) in getLabelAndValueFromStr(obj.columnName, obj.rule, scope.row.dataJsonStr)"
                        :key="index"
                    >
                        {{ item }}
                    </div>
                </div>
            </template>
            <template #column3="scope">
                <div v-for="(item, index) in getLabelAndValueFromStr(obj.columnName, obj.rule, scope.row.dataJsonStr)"
                    :key="index"
                >
                    {{ item }}
                </div>
            </template>
            <template #warningLevel="scope">
                <qt-dict-tag :options="quality_warning_status" :value="obj?.rule?.warningLevel" />
            </template>
            <template #actions="scope">
                <el-button
                  v-if="scope.row.repair != 2"
                  link
                  type="primary"
                  icon="CircleClose"
                  @click="addIgnore(scope.row)"
                >
                    {{ td('da.qualityTaskLog.problemData.ignore') }}
                </el-button>

                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  @click="addComment(scope.row)"
                >
                    {{ td('da.qualityTaskLog.problemData.addRemark') }}
                </el-button>

                <el-button
                  v-if="scope.row.repair == 0"
                  link
                  type="primary"
                  icon="Tools"
                  @click="openupDetails(scope.row)"
                >
                    {{ td('da.qualityTaskLog.problemData.handle') }}
                </el-button>
            </template>

            <template #dictRepair="{ row }">
              <qt-dict-tag :options="quality_log_data_repair" :value="row.repair" />
            </template>
          </qt-table>
        </qt-wrap>

        <template #footer>
            <el-button @click="close">{{ td('common.button.close') }}</el-button>
        </template>
        <ProblemDataDetailDialog ref="detailDialogRef" />
        <updateDataDialog ref="updateDialogRef" @ok="onSave" />
        <el-dialog
          v-model="commentDialogVisible"
          :title="td('da.qualityTaskLog.problemData.remarkTitle')"
          width="800px"
          @close="resetComment"
        >
            <el-form :model="commentForm" label-width="80px" :label-position="labelPosition">
                <el-form-item :label="td('common.texts.remark')" :label-position="labelPosition">
                    <el-input
                      type="textarea"
                      v-model="commentForm.comment"
                      rows="4"
                      :placeholder="td('da.qualityTaskLog.problemData.remarkPlaceholder')"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="commentDialogVisible = false">{{ td('common.button.cancel') }}</el-button>
                <el-button type="primary" @click="submitComment">{{ td('common.button.save') }}</el-button>
            </template>
        </el-dialog>

    </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"

import {
    SemiSelect,
    RefreshLeft,
    ArrowUp,
    ArrowDown,
    Search,
    InfoFilled,
} from '@element-plus/icons-vue'
import moment from 'moment'

import { ref, computed, getCurrentInstance } from 'vue'

import updateDataDialog from './problemDataEdit.vue'
import ProblemDataDetailDialog from './problemDataDetail.vue'
import { pageErrorData, updateErrorData } from "@/api/da/quality/qualityTaskLog"

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance()
const { quality_warning_status } = proxy.useDict('quality_warning_status');
// Parse columnName to array
const columnFields = computed(() => {
    return obj.value.columnName
        ? obj.value.columnName.split(',').map(name => name.trim())
        : []
})

const showMoreFields = ref(false)

const visibleFields = computed(() => columnFields.value.slice(0, 3))

const moreFields = computed(() => columnFields.value.slice(3))

function toggleMore() {
    showMoreFields.value = !showMoreFields.value
}
function getFieldLabel(fieldName) {
    const evaCols = obj.value.rule?.evaColumns
    if (!evaCols) return fieldName

    const match = Array.isArray(evaCols)
        ? evaCols.find(col => col.name?.toLowerCase?.() === fieldName.toLowerCase())
        : Object.values(evaCols).find(col => col.name?.toLowerCase?.() === fieldName.toLowerCase())

    return match?.name || fieldName
}
async function handleUpdateErrorData(params) {
    loading.value = true
    try {
        const res = await updateErrorData(params)
        if (res?.data) {
            await getList()
        }
    } finally {
        loading.value = false
    }
}

let row = ref(null)
let obj = ref({})
const detailDialogRef = ref(null)
const updateDialogRef = ref(null)
const commentDialogVisible = ref(false)
const commentForm = ref({ comment: '' })
let commentTarget = ref(null)
let total = ref(0)
let loading = ref(false)
const visible = ref(false)
const search = ref('')
const selectedRows = ref([])
const showDetailsDialog = ref(false)
const detailData = ref({})
const advancedVisible = ref(false)
const filters = ref({
    position: '',
    severity: '',
})
const tableData = ref([])

// Query parameters
let queryParams = ref({
    pageNum: 1,
    pageSize: 10,
    id: '',
    keyWordData: '',
})

// Search and reset
function handleQuery() {
    queryParams.value.pageNum = 1
    getList()
}

function resetQuery() {
    proxy.resetForm('queryRef')
    handleQuery()
}

// Fetch list data
async function getList() {
    loading.value = true
    try {
        const res = await pageErrorData(queryParams.value)
        console.log("🚀 ~ getList ~ queryParams.value:", queryParams.value)
        if (res.code == '200') {
            tableData.value = res.data.content || []
            total.value = res.data?.totalElements || 0
        }
    } finally {
        loading.value = false
    }
}

// Selection change
function handleSelectionChange(val) {
    selectedRows.value = val.map(item => item.id)
}

// Ignore data
async function addIgnore(row) {
    let errorDataId = row?.id ? [row.id] : selectedRows.value
    const isBatch = errorDataId.length > 1
    const message = isBatch
        ? td('da.qualityTaskLog.problemData.confirmBatchIgnore', { count: errorDataId.length })
        : td('da.qualityTaskLog.problemData.confirmSingleIgnore')

    proxy.$modal.confirm(message, td('common.message.prompt'), {
        dangerouslyUseHTMLString: true,
    }).then(() => {
        handleUpdateErrorData({
            errorDataId,
            reportId: obj.value.id,
            updateType: '3',
        })
    })
}

// Add remark
function addComment(obj) {
    row.value = obj
    commentForm.value.comment = obj.remark
    commentDialogVisible.value = true
}

async function submitComment() {
    if (!commentForm.value.comment.trim()) {
        ElMessage.warning(td('da.qualityTaskLog.problemData.remarkRequired'))
        return
    }

    await handleUpdateErrorData({
        id: row.value.id,
        reportId: obj.value.id,
        remark: commentForm.value.comment,
        updateType: '2',
    })

    commentDialogVisible.value = false
}

// Save data
async function onSave(updatedData, oldData, keyWordData) {
    await handleUpdateErrorData({
        keyWordData,
        updatedData,
        oldData,
        tableName: obj.value.tableName,
        datasourceId: obj.value.datasourceId,
        reportId: obj.value.id,
        updateType: '1',
    })
}

// Open detail dialog
async function openDetails(row) {
    detailDialogRef.value?.open(row, obj.value.rule)
}

async function openupDetails(row) {
    updateDialogRef.value?.open(row, obj.value.rule, obj.value.columnName)
}

// Advanced filter
const toggleAdvanced = () => {
    advancedVisible.value = !advancedVisible.value
}

const applyAdvancedFilters = () => {
    console.log('Apply advanced filters:', filters.value)
}

const resetFilters = () => {
    filters.value = {
        position: '',
        severity: '',
    }
}

// Display field formatting
function getLabelAndValueFromStr(columnName, rule, dataJsonStr) {
    if (!columnName || !rule || !dataJsonStr) return ['-']

    let jsonData
    try {
        jsonData = JSON.parse(dataJsonStr)
    } catch (e) {
        console.warn('dataJsonStr parse failed:', e)
        return ['-']
    }

    let evaColumns = []
    try {
        evaColumns = Array.isArray(rule.evaColumns)
            ? rule.evaColumns
            : Object.values(rule.evaColumns || {})
    } catch (err) {
        console.warn('rule.evaColumns parse failed', err)
        return ['-']
    }

    const fieldNames = columnName.split(',').map(n => n.trim())

    return fieldNames.map(name => {
        const lowerName = name.toLowerCase()
        const match = evaColumns.find(col => col.name?.toLowerCase?.() === lowerName)
        const label = match?.label || name
        const value = Object.keys(jsonData).find(key => key.toLowerCase() === lowerName)
        const finalValue = value ? jsonData[value] : '-'
        return `${label}：${finalValue}`
    })
}

// Open main dialog
async function open(row) {
    obj.value = {
        ...row,
        rule: typeof row.rule === 'string' ? JSON.parse(row.rule) : row.rule,
    }
    // Initialize fields in keyWordData
    const fieldNames = obj.value.columnName?.split(',') || []
    const keyWordData = {}
    fieldNames.forEach(name => {
        keyWordData[name.trim()] = ''
    })
    queryParams.value.keyWordData = keyWordData
    queryParams.value.reportId = row.id
    getList()
    visible.value = true
}

const close = () => (visible.value = false)
const closeDetails = () => (showDetailsDialog.value = false)
const handleProcess = row => (row.processing = true)

const filteredData = computed(() => {
    return tableData.value.filter(item => {
        const matchesSearch =
            !search.value ||
            item.employeeName.includes(search.value) ||
            item.employeeId.includes(search.value)
        const matchesPosition = !filters.value.position || item.position.includes(filters.value.position)
        const matchesSeverity = !filters.value.severity || item.severity === filters.value.severity
        return matchesSearch && matchesPosition && matchesSeverity
    })
})

// Expose methods
defineExpose({ open, close })

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 50,
    align: "center",
    minWidth: 50,
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.problemData'),
    align: "center",
    width: 300,
    showOverflowTooltip: {effect: 'light'},
    slot: "column2",
    minWidth: 300,
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.evaluationField'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    width: 300,
    slot: "column3",
    minWidth: 300,
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.severity'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "warningLevel",
    slot: "warningLevel",
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.isFixed'),
    align: "center",
    columnKey: "repair",
    showOverflowTooltip: {effect: 'light'},
    slot: "dictRepair",
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.errorDesc'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    width: 300,
    columnKey: "errDescription",
    formatter: () => (unref(obj).rule.errDescription || '-'),
    minWidth: 300,
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.fixSuggestion'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    width: 300,
    columnKey: "suggestion",
    formatter: () => (unref(obj).rule?.suggestion || '-'),
    minWidth: 300,
  },
  {
    label: unref(td)('da.qualityTaskLog.problemData.evaluationDate'),
    align: "center",
    width: 100,
    columnKey: "time",
    formatter: (row) => (row.time ? unref(moment)(row.time).format('YYYY-MM-DD') : '-'),
    minWidth: 100,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    showOverflowTooltip: {effect: 'light'},
    width: 300,
    formatter: formatTableCell,
    minWidth: 300,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    width: 240,
    fixed: "right",
    slot: "actions",
    minWidth: 240,
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { quality_log_data_repair } = getCurrentInstance().proxy.useDict("quality_log_data_repair");
</script>

<style scoped>
.data-field {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: var(--qt-text-primary);
    cursor: pointer;
    max-height: 80px;
    overflow-y: scroll;
    scrollbar-width: none;
    -ms-overflow-style: none;
    background-color: #c3dcfd;
    border-radius: 5px;
    padding: var(--qt-space-2);
    box-sizing: border-box;
    text-align: center;
}

.data-field::-webkit-scrollbar {
    display: none;
}

.popover-content {
    padding: 10px;
}

.popover-multi-line {
    max-width: 260px;
}

.popover-line {
    line-height: 24px;
    border-bottom: 1px solid #eee;
    padding: var(--qt-space-1) 0;
    color: var(--qt-text-primary);
}

.popover-line:last-child {
    border-bottom: none;
}

.dialog-header {
    padding-bottom: var(--qt-space-3);
    border-bottom: 1px solid var(--qt-element-fixed-table-border);
}

.advanced-filters {
    margin-top: var(--qt-space-2);
}

.filter-form {
    width: 100%;
}
</style>
