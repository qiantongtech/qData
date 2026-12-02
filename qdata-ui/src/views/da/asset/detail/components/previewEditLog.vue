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
    <!-- Modification record pop-up window for data preview -->
    <el-dialog v-model="visible" class="dialog" width="1200px" draggable destroy-on-close>
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
            </span>
        </template>
        <el-form ref="queryForm" :model="queryParams" inline :label-position="labelPosition">
            <el-form-item :label="td('common.texts.time')" prop="dataTime" :label-position="labelPosition">
                <el-date-picker v-model="queryParams.dataTime" style="width: 250px" :clearable="false" type="daterange"
                    align="right" unlink-panels range-separator="~" :start-placeholder="td('common.form.startDatePlaceholder')" :end-placeholder="td('common.form.endDatePlaceholder')"
                    @change="handleDateChange" />
            </el-form-item>
            <el-form-item :label="td('common.texts.createdBy')" prop="createBy" :label-position="labelPosition">
                <el-input v-model="queryParams.createBy" :placeholder="td('dpp.asset.editorPlaceholder')" style="width: 180px; margin-right: 10px"
                    class="filter-item" />
            </el-form-item>
            <el-form-item :label-position="labelPosition">
                <el-button style="margin-left: 7px" plain type="primary" @click="fetchData"
                    @mousedown="(e) => e.preventDefault()">
                    <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
                </el-button>
                <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                    <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
                </el-button>
            </el-form-item>
        </el-form>
        <el-table v-loading="loading" :data="list" stripe :default-sort="defaultSort" @sort-change="handleSortChange"
            tooltip-effect="dark" :size="tableSize" :height="tableHeight" style="width: 100%; margin: 15px 0;">
            <el-table-column v-if="tableColumns.length > 0" :label="td('common.texts.number')" width="75" align="left">
                <!--                <template #default="{ $index }">-->
                <!--                    <span>{{ $index + 1 }}</span>-->
                <!--                </template>-->
                <template #default="scope">
                    <div>{{ scope.row.id || '-' }}</div>
                </template>
            </el-table-column>

            <!-- <el-table-column v-for="(item, index) in tableColumns" :key="index" :prop="item.prop" :label="item.label"
                :show-overflow-tooltip="{effect: 'light'}"  align="left" /> -->

            <el-table-column :label="td('common.texts.createdBy')" align="left">
                <template #default="scope">
                    <div>{{ scope.row.createBy || '-' }}</div>
                </template>
            </el-table-column>
            <el-table-column :label="td('common.texts.createdTime')" align="left" sortable="custom" column-key="create_time"
                :sort-orders="['descending', 'ascending']">
                <template #default="scope">
                    <div>{{ parseTime(scope.row.createTime, "{y}-{m}-{d} {h}:{i}") || '-' }}</div>
                </template>
            </el-table-column>
            <el-table-column :label="td('common.texts.updatedBy')" align="left">
                <template #default="scope">
                    <div>{{ scope.row.updateBy || '-' }}</div>
                </template>
            </el-table-column>
            <el-table-column :label="td('common.texts.updatedTime')" align="left" sortable="custom" column-key="update_time"
                :sort-orders="['descending', 'ascending']">
                <template #default="scope">
                    <div>{{ parseTime(scope.row.updateTime, "{y}-{m}-{d} {h}:{i}") || '-' }}</div>
                </template>
            </el-table-column>
            <el-table-column :label="td('common.texts.status')" align="left">
                <template #default="scope">
                    <dict-tag :options="da_asset_operate_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column :label="td('dpp.asset.viewDiff')" align="left" width="150px">
                <template #default="{ row }">
                    <el-button link v-if="row.updateBefore" type="primary" icon="view"
                        @click="showDataDialog(row.id, row.updateBefore, row.updateAfter)">{{ td('dpp.asset.view') }}</el-button>
                    <el-button link icon="Stopwatch" :disabled="row.status == 5" type="primary"
                        @click="rollBackrollBack(row)">{{ td('dpp.asset.rollBack') }}</el-button>
                </template>
            </el-table-column>
        </el-table>
        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize" @pagination="getList" />
        <dataDiffDialog ref="dataDiff" @ok="ok" />
    </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from "vue"
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
// import { page } from "@/api/metadata/contentsTypeTaUp";
import dataDiffDialog from "./previewEditDiff.vue";
import { getDaAssetList, rollBack } from '@/api/da/assetchild/operate/daAssetOperateLog.js';

const { proxy } = getCurrentInstance();
const { da_asset_operate_status, } = proxy.useDict(
    "da_asset_operate_status",
);
const emit = defineEmits(['success']);
const props = defineProps({
    columns: {
        type: Array,
        default: () => [],
    },
});

const title = td('dpp.asset.updateRecord');
const loading = ref(false);
const visible = ref(false);
const tableSize = ref("medium");
const list = ref([]);
const total = ref(0);
const tableHeight = ref(document.body.offsetHeight - 650 + "px");
const queryForm = ref(null);
const dataDiff = ref(null);
const tableColumns = reactive([
    { prop: "updateTime", label: td('dpp.asset.editTime'), show: true, width: 150 },
    { prop: "createBy ", label: td('dpp.asset.editor'), show: true, width: 150 },
]);
const defaultSort = ref({ columnKey: 'create_time', order: 'desc' });

const queryParams = reactive({
    startTime: null,
    endTime: null,
    dataTime: [],
    pageNum: 1,
    pageSize: 10,
    creatorId: ""
    // updateWhere: {},
});

/** Sorting trigger events */
function handleSortChange({ column, prop, order }) {
    queryParams.orderByColumn = column?.columnKey || prop;
    queryParams.isAsc = column.order;
    getList();
}

function formatDateTime(date) {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, "0");
    const day = date.getDate().toString().padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function handleDateChange(value) {
    if (value && value.length === 2) {
        queryParams.startTime = formatDateTime(value[0]) + " 00:00:00";
        queryParams.endTime = formatDateTime(value[1]) + " 23:59:59";
    } else {
        queryParams.startTime = "";
        queryParams.endTime = "";
    }
}
function resetQuery() {
    queryParams.pageNum = 1;
    queryParams.startTime = null;
    queryParams.endTime = null;
    queryParams.dataTime = [];
    queryParams.creatorId = "";
    queryParams.createBy = "";
    // queryForm.value.resetFields
    getList();
}
function fetchData() {
    queryParams.pageNum = 1;
    getList();
}

function showDataDialog(id, updateBefore, updateAfter) {
    dataDiff.value.show(id, updateBefore, updateAfter);
}
let columnsTwo = ref([])
function show(row, data) {
    queryParams.pageNum = 1;
    queryParams.startTime = null;
    queryParams.endTime = null;
    queryParams.dataTime = [];
    queryParams.creatorId = "";
    visible.value = true;
    list.value = [];
    queryParams.updateBefore = JSON.stringify(row)
    getList();

}
let uniqueKeys = ref([])
watch(
    () => props.columns,
    (arr) => {
        if (arr && arr.length > 0) {
            // Required fields
            const requiredFields = arr.filter(item => item.columnNullable == true);
            // All non-unique key fields
            columnsTwo.value = arr.filter(item => item.columnKey == false);
            // All unique key fields
            uniqueKeys.value = arr.filter(item => item.columnKey != false);
        }
    },
    { immediate: true }
);

function getList() {
    loading.value = true;
    // Unique key field array assembled into string
    const commentKeyList = uniqueKeys.value.map(item => item.en).join(',');
    const tableCommentList = [];
    // Assemble the map-json structure object
    const fieldNamesObj = {
        tableCommentList,
        commentKeyList,
    };
    getDaAssetList({ ...queryParams, fieldNames: JSON.stringify(fieldNamesObj) }).then((response) => {
        loading.value = false;
        if (response.code == '200') {
            const { data } = response;
            list.value = data.rows;
            total.value = parseInt(data.total);
        }
    });
}

function rollBackrollBack(row) {
    loading.value = true
    rollBack(row.id)
        .then(res => {
            if (res.code == '200') {
                getList()
                emit('success');
            }
        })
        .finally(() => {
            loading.value = false
        })
}
function ok() {
    queryParams.pageNum = 1;
    getList();
}
defineExpose({ show });
</script>
