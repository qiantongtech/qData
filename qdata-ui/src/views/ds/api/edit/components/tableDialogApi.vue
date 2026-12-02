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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="70%" style="min-height:600px;"
        :close-on-click-modal="false" append-to-body @close="handleClose">
        <el-table v-if="apiServiceType == 3" :height="tableHeight" :data="tableData" row-key="id" ref="multipleTable"
                  stripe tooltip-effect="dark" default-expand-all style="width: 100%; margin: 15px 0;"
            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }" :check-strictly="false"
            :selectable="checkSelectable" @selection-change="handleSelectionChange">
            <!-- Selection Column with Condition -->
            <el-table-column type="selection" width="55" :reserve-selection="true" :selectable="checkSelectable" />
            <el-table-column :label="td('ds.apiEdit.parameter.tableDialog.serialNumber')" width="80" align="center" fixed="left">
                <template #default="{ $index }">
                    {{ $index + 1 }}
                </template>
            </el-table-column>
            <el-table-column prop="name" :label="td('ds.apiEdit.parameter.tableDialog.paramName')" align="center" :show-overflow-tooltip="{effect: 'light'}" fixed="left" />
            <el-table-column prop="remark" :label="td('common.texts.description')" align="center" :show-overflow-tooltip="{effect: 'light'}" fixed="left" />
            <el-table-column :label="td('ds.apiEdit.parameter.tableDialog.dataType')" fixed="left" align="center" prop="columnType" :show-overflow-tooltip="{effect: 'light'}">
                <template #default="{ row }">
                    {{ row.columnType || '-' }}
                </template>
            </el-table-column>
            <el-table-column prop="exampleValue" :label="td('ds.apiEdit.parameter.tableDialog.exampleValue')" width="120" align="center" :show-overflow-tooltip="{effect: 'light'}" fixed="left" />
            <el-table-column prop="requestFlag" :label="td('ds.apiEdit.parameter.tableDialog.nullable')" align="center" :show-overflow-tooltip="{effect: 'light'}" fixed="left">
                <template #default="scope">
                    <span>{{ scope.row.requestFlag == '1' ? td('ds.apiEdit.parameter.tableDialog.nullableYes') : td('ds.apiEdit.parameter.tableDialog.nullableNo') }}</span>
                </template>
            </el-table-column>
        </el-table>

        <span slot="footer" class="dialog-footer">
            <el-button @click="handleClose">{{ td('common.button.cancel') }}</el-button>
            <el-button type="primary" @click="confirm">{{ td('common.button.confirm') }}</el-button>
        </span>
    </el-dialog>
</template>

<script setup name="AddList">
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const props = defineProps({
    dialogTitle: String,
    visible: Boolean,
    tableData: Array,
    list: Array,
    apiServiceType: String,
    inputList: Array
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
        proxy.$refs.multipleTable.clearSelection();
        props.tableData.forEach(item => {
            if (AddListRows.value.some(row => row.id == item.id)) {
                proxy.$refs.multipleTable.toggleRowSelection(item, true);
            }
        });
        isInitialized.value = true;
    });
}

function checkSelectable(row) {
    return row.parentId === null; // Only the first level can be selected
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
