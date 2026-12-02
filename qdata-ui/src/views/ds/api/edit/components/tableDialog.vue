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
    <el-dialog :title="computedTitle" v-model="dialogVisible" width="70%" style="min-height:600px;"
        :close-on-click-modal="false" append-to-body @close="handleClose">
        <el-table :height="tableHeight" :data="tableData" ref="multipleTable" stripe tooltip-effect="dark"
            style="width: 100%; margin: 15px 0;" @selection-change="handleSelectionChange" show-selection>
            <el-table-column type="selection" width="55" :reserve-selection="true">
            </el-table-column>
            <el-table-column prop="sortOrder" :label="td('ds.apiEdit.parameter.tableDialogColumn.serialNumber')" width="80" align="center" />
            <el-table-column prop="engName" :label="td('ds.apiEdit.parameter.tableDialogColumn.columnName')" align="center" width="200" :show-overflow-tooltip="{effect: 'light'}" />
            <el-table-column prop="columnType" :label="td('ds.apiEdit.parameter.tableDialogColumn.dataType')" align="center" width="120" :show-overflow-tooltip="{effect: 'light'}" />
            <el-table-column prop="columnLength" :label="td('ds.apiEdit.parameter.tableDialogColumn.dataLength')" width="90" align="center" :show-overflow-tooltip="{effect: 'light'}" />
            <!--            <el-table-column prop="dataPrecision" label="data precision" align="center" :show-overflow-tooltip="{effect: 'light'}" />-->
            <el-table-column prop="columnScale" :label="td('ds.apiEdit.parameter.tableDialogColumn.dataDecimal')" width="100" align="center" :show-overflow-tooltip="{effect: 'light'}" />
            <el-table-column prop="pkFlag" :label="td('ds.apiEdit.parameter.tableDialogColumn.primaryKey')" align="center" width="100" :show-overflow-tooltip="{effect: 'light'}">
                <template #default="scope">
                    <span v-if="scope.row.pkFlag === '1'">{{td('ds.apiEdit.parameter.tableDialogColumn.yes')}}</span>
                    <span v-if="scope.row.pkFlag === '0'">{{td('ds.apiEdit.parameter.tableDialogColumn.no')}}</span>
                </template>
            </el-table-column>
            <el-table-column prop="nullableFlag" :label="td('ds.apiEdit.parameter.tableDialogColumn.allowNull')" align="center" width="100" :show-overflow-tooltip="{effect: 'light'}">
                <template #default="scope">
                    <span v-if="scope.row.nullableFlag === '1'">{{td('ds.apiEdit.parameter.tableDialogColumn.yes')}}</span>
                    <span v-if="scope.row.nullableFlag === '0'">{{td('ds.apiEdit.parameter.tableDialogColumn.no')}}</span>
                </template>
            </el-table-column>
            <el-table-column prop="defaultValue" :label="td('ds.apiEdit.parameter.tableDialogColumn.columnDefault')" width="100" align="center" :show-overflow-tooltip="{effect: 'light'}" >
                <template #default="scope">
                    {{scope.row.defaultValue || "-"}}
                </template>
            </el-table-column>
            <el-table-column prop="cnName" :label="td('ds.apiEdit.parameter.tableDialogColumn.columnComment')" align="center" :show-overflow-tooltip="{effect: 'light'}" />
        </el-table>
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
function echoSelected() { // echo selected
    this.$nextTick(() => {
        proxy.$refs.multipleTable.clearSelection();
        tableData.forEach(item => {
            if (AddListRows.some(user => user.id === item.id)) {
                proxy.$refs.multipleTable.toggleRowSelection(item, true);
            }

        });

        isInitialized.value = true;
    });
}

function confirm() {
    proxy.$emit("confirm", AddListRows.value);
}
function handleSelectionChange(selectedRows) {
    if (isInitialized) {
        AddListRows.value = selectedRows;
    }
}

function resetQuery() {

}
</script>

<style scoped lang="scss">
.button-style-right {
    margin: -15px 15px 15px 15px;
    background-color: white;
    text-align: right;
    padding: 20px 0;
}
</style>
