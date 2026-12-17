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
    <!-- View spot check result dialog - Step 3: inspection rule info  -->
    <el-dialog
      v-model="visible"
      :title="td('da.qualityTask.spotCheckResult.title')"
      width="1200px"
      :before-close="handleClose"
    >
        <el-tabs v-model="activeTab" @tab-click="handleTabClick">
            <el-tab-pane :label="td('da.qualityTask.spotCheckResult.problemData')" name="problem">
                <qt-wrap
                  :columns="resultColumns"
                  :table-ref="sharedTableRef1"
                  :config="{ fullContent: false, actions: { show: false } }"
                >
                  <qt-table
                    :columns="resultColumns"
                    ref="sharedTableRef1"
                    :data="problemData"
                    height="600px"
                    stripe
                    :loading="loading"
                    :refresh="() => (problemData)"
                  >
                    <template #result="{ row }">
                              <span style="color: red;">{{ row.result }}</span>
                          </template>
                  </qt-table>
                </qt-wrap>
            </el-tab-pane>

            <el-tab-pane :label="td('da.qualityTask.spotCheckResult.normalData')" name="normal">
                <qt-wrap
                  :columns="resultColumns"
                  :table-ref="sharedTableRef2"
                  :config="{ fullContent: false, actions: { show: false } }"
                >
                  <qt-table
                    :columns="resultColumns"
                    ref="sharedTableRef2"
                    :data="normalData"
                    height="600px"
                    stripe
                    :loading="loading"
                    :refresh="() => (normalData)"
                  >
                    <template #result="{ row }">
                              <span style="color: green;">{{ row.result }}</span>
                          </template>
                  </qt-table>
                </qt-wrap>
            </el-tab-pane>
        </el-tabs>

        <template #footer>
            <el-button @click="visible = false">{{ td('common.button.close') }}</el-button>
        </template>
    </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"

import { ref } from 'vue'
import { validationErrorDataSql, validationValidDataSql } from '@/api/da/quality/qualityTask'

const { td } = useDefaultLang();
const visible = ref(false)
const activeTab = ref('problem')
const loading = ref(false)

const tableColumns = ref([])
const problemData = ref([])
const normalData = ref([])
const currentForm = ref(null)

const dataLoaded = ref({
    problem: false,
    normal: false,
})

async function openDialog(form) {
    if (loading.value) return

    resetData()
    activeTab.value = 'problem'
    if (await loadData(form, 'problem')) {
        currentForm.value = form
        visible.value = true
    }
}

async function handleTabClick(tab) {
    const tabName = tab.props.name
    if (!dataLoaded.value[tabName] && currentForm.value) {
        await loadData(currentForm.value, tabName)
    }
}

async function loadData(form, tabName = activeTab.value) {
    loading.value = true
    try {
        let res
        if (tabName == 'problem') {
            res = await validationErrorDataSql(form)
        } else {
            res = await validationValidDataSql({ ...form, pageNum: 1, pageSize: 999 })
        }

        if (
            res &&
            res.code == 200 &&
            res.data &&
            Array.isArray(res.data.showErrorColumns) &&
            res.data.showErrorColumns.length > 0
        ) {
            if (tableColumns.value.length == 0) {
                tableColumns.value = convertColumns(res.data.showErrorColumns)
            }

            const dataList = res.data.dataList || []
            const resultText = tabName == 'problem' ? td('da.qualityTask.spotCheckResult.fail') : td('da.qualityTask.spotCheckResult.pass')

            if (tabName == 'problem') {
                problemData.value = convertData(dataList, resultText)
                dataLoaded.value.problem = true
            } else {
                normalData.value = convertData(dataList, resultText)
                dataLoaded.value.normal = true
            }
            return true
        }
        return false
    } catch {
        // The request interceptor displays the localized failure reason.
        return false
    } finally {
        loading.value = false
    }
}

function convertColumns(columns = []) {
    return (columns || [])
        .filter(col => typeof col?.colName == 'string' && col.colName.trim() != '')
        .map(col => {
            const colName = col.colName.trim()
            return {
                field: colName,
                en: colName,
                cn: col.colComment?.trim() || colName,
            }
        })
}
function convertData(data = [], resultText = '') {
    return data.map(row => ({
        ...row,
        result: resultText,
    }))
}

function resetData() {
    tableColumns.value = []
    problemData.value = []
    normalData.value = []
    dataLoaded.value.problem = false
    dataLoaded.value.normal = false
}

function handleClose() {
    visible.value = false
    resetData()
}

defineExpose({
    openDialog,
})

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);

// 查询结果列保留中英文双行表头，两个页签共用配置。
const resultColumns = computed(() => reactive([
  ...tableColumns.value.map((column) => ({
    prop: column.field,
    label: column.en,
    minWidth: 150,
    align: "center",
    showOverflowTooltip: { effect: "light" },
    renderHeader: () => h("div", {
      class: "column-header",
      style: { display: "flex", flexDirection: "column", alignItems: "center" },
    }, [column.en, column.cn].map((label) => h("div", {
      class: "column-item",
      style: { fontSize: "12px", lineHeight: "18px", whiteSpace: "nowrap" },
    }, label))),
  })),
  {
    label: td('da.qualityTask.spotCheckResult.result'),
    columnKey: "result",
    minWidth: 100,
    align: "center",
    slot: "result",
  },
]));
</script>

<style scoped>
.column-header {
    display: flex;
    flex-direction: column;
    align-items: center;
}

.column-item {
    font-size: 12px;
    line-height: 18px;
    white-space: nowrap;
}

.el-table .cell {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    text-align: center;
}
</style>
