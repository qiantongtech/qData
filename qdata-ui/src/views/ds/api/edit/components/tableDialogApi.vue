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
      :title="dialogTitle"
      v-model="dialogVisible"
      width="70%"
      style="min-height:600px;"
      :close-on-click-modal="false"
      @close="handleClose"
    >
        <qt-wrap
          :columns="tableColumns"
          :table-ref="multipleTable"
          :config="{ fullContent: false, actions: { show: false } }"
        >
          <qt-table
            :columns="tableColumns"
            v-if="apiServiceType == 3"
            :height="tableHeight"
            :data="tableData"
            row-key="id"
            ref="multipleTable"
            stripe
            tooltip-effect="dark"
            default-expand-all
            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
            :check-strictly="false"
            :selectable="checkSelectable"
            @selection-change="handleSelectionChange"
            style="width: 100%; margin: 15px 0;"
            :refresh="() => (tableData)"
          >

          </qt-table>
        </qt-wrap>

        <template #footer>
            <span class="dialog-footer">
                <el-button @click="handleClose">{{ td('common.button.cancel') }}</el-button>
                <el-button type="primary" @click="confirm">{{ td('common.button.confirm') }}</el-button>
            </span>
        </template>
    </el-dialog>
</template>

<script setup name="AddList">
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const props = defineProps({
    dialogTitle: { type: String, default: undefined },
    visible: Boolean,
    tableData: { type: Array, default: undefined },
    list: { type: Array, default: undefined },
    apiServiceType: { type: String, default: undefined },
    inputList: { type: Array, default: undefined }
});

const data = reactive({
    isInitialized: false,
    checkedTableColumns: [],
    total: 0,
    queryParams: {
        pageNum: 1,
        pageSize: 20,
        tableAlias: '',
        documentId: '',
        tableName: ""
    },
    loading: true,
    tableHeight: document.body.offsetHeight - 400 + 'px',
    AddListRows: [],
    firstDialogVisible: false,
    secondDialogVisible: false,
    sortDialogVisible: false,
    isShowTooltip: false,
    filteredTableOptions: [],
});

const {
    queryParams, AddListRows, tableHeight, loading, isInitialized,
    checkedTableColumns, total, firstDialogVisible, secondDialogVisible,
    sortDialogVisible, isShowTooltip, filteredTableOptions
} = toRefs(data);

const dialogVisible = computed({
    get: () => props.visible,
    set: (newValue) => {
        if (!newValue) {
            handleClose();
        }
    }
});

function handleClose() {
    proxy.$emit("close");
    isInitialized.value = false;
    AddListRows.value = [];
}

function confirm() {
    // Emit selected rows to parent component
    console.log("🚀 ~ confirm ~ AddListRows.value:", AddListRows.value);
    proxy.$emit("confirm", AddListRows.value);
}

// Handle selection change events and update AddListRows
function handleSelectionChange(selectedRows) {
    AddListRows.value = selectedRows;
}

// echo selected rows
function echoSelected() {
    proxy.$nextTick(() => {
        proxy.$refs.multipleTable.elTableRef.clearSelection();
        props.tableData.forEach(item => {
            if (AddListRows.value.some(row => row.id == item.id)) {
                proxy.$refs.multipleTable.elTableRef.toggleRowSelection(item, true);
            }
        });
        isInitialized.value = true;
    });
}

function checkSelectable(row) {
    return row.parentId === null; // Only the first level can be selected
}

// Table instances and pagination state for the shared list components.
const multipleTable = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    reserveSelection: true,
    selectable: checkSelectable,
    minWidth: 55,
  },
  {
    label: unref(td)('ds.apiEdit.tableDialogApi.serialNumber'),
    width: 80,
    align: "center",
    fixed: "left",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "name",
    label: unref(td)('ds.apiEdit.tableDialogApi.paramName'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    fixed: "left",
  },
  {
    prop: "remark",
    label: unref(td)('common.texts.description'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    fixed: "left",
  },
  {
    label: unref(td)('ds.apiEdit.tableDialogApi.dataType'),
    fixed: "left",
    align: "center",
    prop: "columnType",
    showOverflowTooltip: {effect: 'light'},
    formatter: formatTableCell,
  },
  {
    prop: "exampleValue",
    label: unref(td)('ds.apiEdit.tableDialogApi.exampleValue'),
    width: 120,
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    fixed: "left",
    minWidth: 120,
  },
  {
    label: unref(td)('ds.apiEdit.tableDialogApi.nullable'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    fixed: "left",
    columnKey: "requestFlag",
    formatter: (row) => (row.requestFlag == '1' ? unref(td)('ds.apiEdit.tableDialogApi.yes') : unref(td)('ds.apiEdit.tableDialogApi.no')),
  }
]));
</script>

<style scoped lang="scss">
.button-style-right {
    margin: -15px 15px 15px 15px;
    background-color: var(--qt-surface-background);
    text-align: right;
    padding: var(--qt-space-5) 0;
}
</style>
