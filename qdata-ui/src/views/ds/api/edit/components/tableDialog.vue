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
      :title="computedTitle"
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
            :height="tableHeight"
            :data="tableData"
            ref="multipleTable"
            stripe
            tooltip-effect="dark"
            show-selection
            @selection-change="handleSelectionChange"
            style="width: 100%; margin: 15px 0;"
            :refresh="() => (tableData)"
          >
            <template #pkFlag="scope">
                <span v-if="scope.row.pkFlag === '1'">{{td('ds.apiEdit.tableDialog.yes')}}</span>
                <span v-if="scope.row.pkFlag === '0'">{{td('ds.apiEdit.tableDialog.no')}}</span>
            </template>
            <template #nullableFlag="scope">
                <span v-if="scope.row.nullableFlag === '1'">{{td('ds.apiEdit.tableDialog.yes')}}</span>
                <span v-if="scope.row.nullableFlag === '0'">{{td('ds.apiEdit.tableDialog.no')}}</span>
            </template>
          </qt-table>
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="handleClose">{{ td('common.button.cancel') }}</el-button>
                <el-button type="primary" @click="confirm">{{ td('common.button.confirm') }}</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="AddList">
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const props = defineProps({
    dialogTitle: {
        type: String,
        default: '',
    },
    visible: {
        type: Boolean,
        default: false,
    },
    tableData: {
        type: Array,
        default: () => [],
    },
    list: {
        type: Array,
        default: () => [],
    },
})

const data = reactive({
    isInitialized: false, // Identifies whether the selected item has been initialized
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
    AddListRows: [], lastSqlText: '', // Stores the last SQL text to detect whether changes have occurred
    firstDialogVisible: false,
    secondDialogVisible: false,
    sortDialogVisible: false,
    isShowTooltip: false,
    filteredTableOptions: [],
});
const { queryParams, AddListRows, tableHeight, loading, isInitialized,
    checkedTableColumns, total, firstDialogVisible, secondDialogVisible,
    sortDialogVisible, isShowTooltip, filteredTableOptions } = toRefs(data);

const computedTitle = computed(() => props.dialogTitle || td('ds.apiEdit.tableDialog.tableData'));

//Add computed properties
const dialogVisible = computed({
    get: () => props.visible,
    set: (newValue) => {
        console.log("dialogVisible", newValue)
        if (!newValue) {
            handleClose();
        }
    },

});
function handleClose() {
    proxy.$emit("close");
    isInitialized.value = false;
    AddListRows.value = [];
}
function echoSelected() {
    const selectedIds = new Set(AddListRows.value.map(row => row.id));
    return nextTick(() => {
        const table = multipleTable.value?.elTableRef;
        if (!table) return;
        table.clearSelection();
        props.tableData.forEach(item => {
            if (selectedIds.has(item.id)) {
                table.toggleRowSelection(item, true);
            }
        });
        isInitialized.value = true;
    });
}

function confirm() {
    proxy.$emit("confirm", AddListRows.value);
}
function handleSelectionChange(selectedRows) {
    AddListRows.value = selectedRows;
}

function resetQuery() {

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
    minWidth: 55,
  },
  {
    prop: "sortOrder",
    label: unref(td)('ds.apiEdit.tableDialog.serialNumber'),
    width: 80,
    align: "center",
    minWidth: 80,
  },
  {
    prop: "engName",
    label: unref(td)('ds.apiEdit.tableDialog.columnName'),
    align: "center",
    width: 200,
    showOverflowTooltip: {effect: 'light'},
    minWidth: 200,
  },
  {
    prop: "columnType",
    label: unref(td)('ds.apiEdit.tableDialog.dataType'),
    align: "center",
    width: 120,
    showOverflowTooltip: {effect: 'light'},
    minWidth: 120,
  },
  {
    prop: "columnLength",
    label: unref(td)('ds.apiEdit.tableDialog.dataLength'),
    width: 90,
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    minWidth: 90,
  },
  {
    prop: "columnScale",
    label: unref(td)('ds.apiEdit.tableDialog.decimalPlaces'),
    width: 100,
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    minWidth: 100,
  },
  {
    label: unref(td)('ds.apiEdit.tableDialog.primaryKey'),
    align: "center",
    width: 100,
    showOverflowTooltip: {effect: 'light'},
    columnKey: "pkFlag",
    slot: "pkFlag",
    minWidth: 100,
  },
  {
    label: unref(td)('ds.apiEdit.tableDialog.allowNull'),
    align: "center",
    width: 100,
    showOverflowTooltip: {effect: 'light'},
    columnKey: "nullableFlag",
    slot: "nullableFlag",
    minWidth: 100,
  },
  {
    prop: "defaultValue",
    label: unref(td)('ds.apiEdit.tableDialog.columnDefault'),
    width: 100,
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    formatter: formatTableCell,
    minWidth: 100,
  },
  {
    prop: "cnName",
    label: unref(td)('ds.apiEdit.tableDialog.columnRemark'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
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
