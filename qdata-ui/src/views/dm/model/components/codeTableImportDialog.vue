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
  <el-dialog
    v-model="state.visible"
    title="从代码表引入"
    width="1000px"
    draggable
    destroy-on-close
    @close="closeDialog"
  >
    <div class="code-table-import-container">
      <qt-wrap :columns="tableStore.columns" :tableRef="tableRef" :height="400"    :config="{ fullContent: false, searchShadow: false, searchPadding: false, actions: { table: { show: false } } }">
        <template #search>
          <qt-search-bar
            v-bind="searchStore"
            :params="tableStore.params"
            @query="handleQueryClick"
            @reset="handleResetQueryClick"
          />
        </template>
        <qt-table v-bind="tableStore" ref="tableRef" />
      </qt-wrap>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="handleConfirm">
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import { listDpDataElem } from "@/api/dp/dataElem/dataElem"

const emit = defineEmits(['success'])
const { proxy } = getCurrentInstance()

const tableRef = ref(null)

const state = reactive({
  visible: false,
  selectedRows: []
})

const searchStore = reactive({
  items: [
    {
      label: "中文名称",
      prop: "name",
      align: "left",
      component: { is: "input" },
    },
    { label: "英文名称", prop: "engName", component: { is: "input" } },
  ],
  config: {
    form: { labelWidth: "75px" },
  },
})

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: (rows) => {
        state.selectedRows = rows
      },
      onRowClick: (row, _column, event) => {
        // 排除点击复选框本身，避免 toggle 两次导致状态错乱
        if (event?.target?.closest?.('.el-table__checkbox, .el-checkbox')) {
          return
        }
        tableRef.value?.elTableRef?.toggleRowSelection(row)
      }
    }
  },
  columns: [
    { type: "selection", width: 50, align: "center", reserveSelection: true },
    { label: "中文名称", prop: "name", align: "left", minWidth: 150, showOverflowTooltip: { effect: "light" } },
    { label: "英文名称", prop: "engName", align: "left", minWidth: 150, showOverflowTooltip: { effect: "light" } },
    { label: "描述", prop: "description", align: "left", minWidth: 180, showOverflowTooltip: { effect: "light" } },
    { label: "创建人", prop: "createBy", align: "left", width: 120, showOverflowTooltip: { effect: "light" } },
    { label: "创建时间", prop: "createTime", width: 160, date: true, sortable: true, sortableKey: "create_time" }
  ],
  func: listDpDataElem,
  params: {
    type: "2", // 代码表类型为2
    status: "1" // 也许只能引入启用的代码表？假设如此。或者不限制状态，由后端决定。我先保留 status 字段？还是不传。先不传status，或传status='1'
  }
})

const open = () => {
  state.visible = true
  state.selectedRows = []
  // Ensure the table refreshes when opened
  setTimeout(() => {
    handleQueryClick()
  }, 0)
}

const closeDialog = () => {
  state.visible = false
}

const handleQueryClick = () => {
  if (tableRef.value) {
    tableRef.value.getList()
  }
}

const handleResetQueryClick = () => {
  if (tableRef.value) {
    tableRef.value.resetQuery()
  }
}

const handleConfirm = () => {
  if (!state.selectedRows.length) {
    ElMessage.warning('请先勾选需要引入的数据')
    return
  }
  
  emit('success', state.selectedRows)
  closeDialog()
}

defineExpose({ open })
</script>
