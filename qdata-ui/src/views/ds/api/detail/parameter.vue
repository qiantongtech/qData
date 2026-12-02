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
    <el-form ref="form2" :model="form2" label-width="100px" :label="td('ds.api.apiDetail.parameter.fieldList') + '：'">
        <template v-if="form2.apiServiceType != 3">
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.requestParams')}}
                </div>
            </div>

            <el-table :data="form2.reqParams" max-height="250" stripe>
                <el-table-column :label="td('common.display.index')" width="80" align="center">
                    <template #default="scope">
                        <span>{{ scope.$index + 1 }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="paramName" :label="td('ds.api.apiDetail.parameter.paramName')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }" />
                <el-table-column prop="nullable" :label="td('ds.api.apiDetail.parameter.nullable')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        <el-checkbox disabled v-model="scope.row.nullable" true-label="1" false-label="0" />
                    </template>
                </el-table-column>
                <el-table-column prop="paramComment" :label="td('common.texts.description')" align="center">
                    <template #default="scope">
                        {{ scope.row.paramComment || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="paramType" :label="td('ds.api.apiDetail.parameter.paramType')" align="center">
                    <template #default="scope">
                        <dict-tag :options="ds_api_param_type" :value="scope.row.paramType" />
                    </template>
                </el-table-column>
                <el-table-column
                  prop="whereType"
                  :label="td('ds.api.apiDetail.parameter.operator')"
                  align="center"
                  v-if="splReult !== true"
                >
                  <template #default="scope">
                    <dict-tag :options="da_api_param_operator" :value="scope.row.whereType" />
                  </template>
                </el-table-column>
                <el-table-column prop="exampleValue" :label="td('ds.api.apiDetail.parameter.exampleValue')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        {{ scope.row.exampleValue || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="defaultValue" :label="td('ds.api.apiDetail.parameter.defaultValue')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        {{ scope.row.defaultValue || '-' }}
                    </template>
                </el-table-column>
            </el-table>
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.returnFields')}}
                </div>
            </div>
            <el-table :data="form2.resParams" stripe>
                <el-table-column :label="td('common.display.index')" width="80" align="center">
                    <template #default="scope">
                        <span>{{ scope.$index + 1 }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="fieldName" :label="td('ds.api.apiDetail.parameter.chineseName')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }" />
                <el-table-column prop="fieldComment" :label="td('common.texts.description')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        {{ scope.row.fieldComment || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="dataType" :label="td('ds.api.apiDetail.parameter.dataType')" align="center" :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        {{ scope.row.dataType || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="exampleValue" :label="td('ds.api.apiDetail.parameter.exampleValue')" align="center"
                    :show-overflow-tooltip="{ effect: 'light' }">
                    <template #default="scope">
                        {{ scope.row.exampleValue || '-' }}
                    </template>
                </el-table-column>
            </el-table>
        </template>
        <template v-if="form2.apiServiceType == 3">
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.requestData')}}
                </div>
            </div>
            <el-form :model="form2.reqParams" :rules="rules" ref="inputForm" label-width="0">
                <el-row>
                    <el-col :span="24">
                        <el-table :data="form2.reqParams" class="tableStyle" row-key="id" stripe default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }">
                            <el-table-column :label="td('common.display.index')" width="80" align="center" fixed="left">
                                <template #default="{ $index }">
                                    {{ $index + 1 }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.paramName')" fixed="left" align="center" prop="name"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.name || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('common.texts.description')" fixed="left" align="center" prop="remark"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.remark || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.nullable')" width="100" fixed="left" align="center" prop="requestFlag"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    <el-form-item>
                                        <el-checkbox v-model="row.requestFlag" disabled :true-label="'1'"
                                            :false-label="'0'"> </el-checkbox>
                                    </el-form-item>
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.columnType')" fixed="left" align="center" prop="columnType"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.columnType || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.exampleValue')" fixed="left" align="center" prop="exampleValue"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    <!-- <el-form-item
                                        :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].exampleValue`"
                                        :rules="hasChildren(row) ? rules.fieldDefault : []">
                                        <el-input v-model="row.fieldDefault" placeholder="Please enter a sample value"
                                            :disabled="hasChildren(row)" />
                                    </el-form-item> -->
                                    {{ row.reqParams }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.defaultValue')" fixed="left" align="center" prop="defaultValue"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    <!-- <el-form-item
                                        :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].defaultValue`"
                                        :rules="hasChildren(row) ? rules.defaultValue : []">
                                        <el-input v-model="row.defaultValue" placeholder="Please enter the default value"
                                            :disabled="hasChildren(row)" />
                                    </el-form-item> -->
                                    {{ row.defaultValue }}
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-col>
                </el-row>
            </el-form>
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.returnParams')}}
                </div>
            </div>
            <el-form :model="form2.resParams" :rules="rules" ref="inputForm" label-width="0">
                <el-row>
                    <el-col :span="24">
                        <el-table :data="form2.resParams" class="tableStyle" row-key="id" stripe default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }">
                            <el-table-column :label="td('common.display.index')" width="80" align="center" fixed="left">
                                <template #default="{ $index }">
                                    {{ $index + 1 }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.paramName')" fixed="left" align="center" prop="name"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.name || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('common.texts.description')" fixed="left" align="center" prop="remark"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.remark || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.columnType')" fixed="left" align="center" prop="columnType"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    {{ row?.columnType || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column :label="td('ds.api.apiDetail.parameter.exampleValue')" fixed="left" align="center" prop="exampleValue"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row }">
                                    <!-- <el-form-item
                                        :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].exampleValue`"
                                        :rules="hasChildren(row) ? rules.fieldDefault : []">
                                        <el-input v-model="row.fieldDefault" placeholder="Please enter a sample value"
                                            :disabled="hasChildren(row)" />
                                    </el-form-item> -->
                                    {{ row.reqParams }}
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-col>
                </el-row>
            </el-form>
        </template>
    </el-form>
</template>

<script setup name="ComponentOne">
import useDefaultLang from "@/composables/useDefaultLang";
import { listDsApi, getDsApi, delDsApi, addDsApi, updateDsApi } from '@/api/ds/api/api.js';

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const {
    ds_api_log_status,
    ds_api_bas_info_api_service_type,
    ds_api_bas_info_api_method_type,
    ds_api_bas_info_res_data_type,
    da_api_param_operator,
    ds_api_param_type,
} = proxy.useDict(
    'ds_api_log_status',
    'ds_api_bas_info_api_service_type',
    'ds_api_bas_info_api_method_type',
    'ds_api_bas_info_res_data_type',
    "da_api_param_operator",
    "ds_api_param_type",
);

const dsApiList = ref([]);
const props = defineProps({
    form2: {
        type: Object,
        default: {}
    }
});

const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref('');
const daterangeCreateTime = ref([]);
const defaultSort = ref({ prop: 'createTime', order: 'desc' });

const data = reactive({
    dsApiDetail: {},
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        NAME: null,
        STATUS: null,
        createTime: null
    },
    rules: {}
});

const { queryParams, form, dsApiDetail, rules } = toRefs(data);

/** Query API service list */
function getList() {
    loading.value = true;
    queryParams.value.params = {};
    if (null != daterangeCreateTime && '' != daterangeCreateTime) {
        queryParams.value.params['beginCreateTime'] = daterangeCreateTime.value[0];
        queryParams.value.params['endCreateTime'] = daterangeCreateTime.value[1];
    }
    listDsApi(queryParams.value).then((response) => {
        dsApiList.value = response.data.rows;
        total.value = response.data.total;
        loading.value = false;
    });
}

// Cancel button
function cancel() {
    open.value = false;
    openDetail.value = false;
    reset();
}

// form reset
function reset() {
    form.value = {
        ID: null,
        NAME: null,
        apiVersion: null,
        apiUrl: null,
        reqMethod: null,
        apiServiceType: null,
        resDataType: null,
        denyIp: null,
        configJson: null,
        limitJson: null,
        reqParams: null,
        resParams: null,
        DESCRIPTION: null,
        STATUS: null,
        validFlag: null,
        delFlag: null,
        createBy: null,
        creatorId: null,
        createTime: null,
        updateBy: null,
        updaterId: null,
        updateTime: null,
        REMARK: null
    };
    proxy.resetForm('dsApiRef');
}

/** Search button action */
function handleQuery() {
    queryParams.value.pageNum = 1;
    getList();
}

/** reset button action */
function resetQuery() {
    daterangeCreateTime.value = [];
    proxy.resetForm('queryRef');
    handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
    ids.value = selection.map((item) => item.ID);
    single.value = selection.length != 1;
    multiple.value = !selection.length;
}

/** Sorting trigger events */
function handleSortChange(column, prop, order) {
    queryParams.value.orderByColumn = column.prop;
    queryParams.value.isAsc = column.order;
    getList();
}

/** Add button operation */
function handleAdd() {
    reset();
    open.value = true;
    title.value = td('ds.api.addApi');
}

/** Modify button actions */
function handleUpdate(row) {
    reset();
    const _ID = row.ID || ids.value;
    getDsApi(_ID).then((response) => {
        form.value = response.data;
        open.value = true;
        title.value = td('ds.api.editApi');
    });
}

/** Detail button operation */
function handleDetail(row) {
    reset();
    const _ID = row.ID || ids.value;
    getDsApi(_ID).then((response) => {
        form.value = response.data;
        openDetail.value = true;
        title.value = td('ds.api.detailApi');
    });
}

/** submit button */
function submitForm() {
    proxy.$refs['dsApiRef'].validate((valid) => {
        if (valid) {
            if (form.value.ID != null) {
                updateDsApi(form.value)
                    .then((response) => {
                        proxy.$modal.msgSuccess(td('common.message.editSuccess'));
                        open.value = false;
                        getList();
                    })
                    .catch((error) => { });
            } else {
                addDsApi(form.value)
                    .then((response) => {
                        proxy.$modal.msgSuccess(td('common.message.addSuccess'));
                        open.value = false;
                        getList();
                    })
                    .catch((error) => { });
            }
        }
    });
}

/** Delete button action */
function handleDelete(row) {
    const _IDs = row.ID || ids.value;
    proxy.$modal
        .confirm(td('ds.api.deleteConfirm') + _IDs + td('ds.api.deleteConfirmSuffix'))
        .then(function () {
            return delDsApi(_IDs);
        })
        .then(() => {
            getList();
            proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
        })
        .catch(() => { });
}

/** Export button action */
function handleExport() {
    proxy.download(
        'ds/dsApi/export',
        {
            ...queryParams.value
        },
        `dsApi_${new Date().getTime()}.xlsx`
    );
}

getList();
</script>

<style scoped lang="scss">
.blue-bar {
    background-color: #2666fb;
    width: 5px;
    height: 20px;
    margin-right: 10px;
    border-radius: 2px;
}

.header-text {
    margin: 12px 0
}

.header-left {
    display: flex;
    align-items: center;
    font-size: 16px;
    line-height: 24px;
    font-style: normal;
}
</style>
