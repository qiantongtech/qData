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
    <el-form
      ref="form2"
      :model="form2"
      label-width="100px"
      :label="td('ds.api.apiDetail.parameter.fieldList') + '：'"
    >
        <template v-if="form2.apiServiceType != 3">
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.requestParams')}}
                </div>
            </div>

            <qt-wrap
              :columns="tableColumns"
              :table-ref="sharedTableRef1"
              :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns"
                ref="sharedTableRef1"
                :data="form2.reqParams"
                max-height="250"
                stripe
                :refresh="() => (form2.reqParams)"
              >
                <template #nullable="scope">
                    <el-checkbox
                      disabled
                      v-model="scope.row.nullable"
                      true-value="1"
                      false-value="0"
                    />
                </template>

                <template #dictParamType="{ row }">
                  <qt-dict-tag :options="ds_api_param_type" :value="row.paramType" />
                </template>
                <template #dictWhereType="{ row }">
                  <qt-dict-tag :options="da_api_param_operator" :value="row.whereType" />
                </template>
              </qt-table>
            </qt-wrap>
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.returnFields')}}
                </div>
            </div>
            <qt-wrap
              :columns="tableColumns2"
              :table-ref="sharedTableRef2"
              :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns2"
                ref="sharedTableRef2"
                :data="form2.resParams"
                stripe
                :refresh="() => (form2.resParams)"
              >

              </qt-table>
            </qt-wrap>
        </template>
        <template v-if="form2.apiServiceType == 3">
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.requestData')}}
                </div>
            </div>
            <el-form
              :model="form2.reqParams"
              :rules="rules"
              ref="inputForm"
              label-width="0"
            >
                <el-row>
                    <el-col :span="24">
                        <qt-wrap
                          :columns="tableColumns3"
                          :table-ref="sharedTableRef3"
                          :config="{ fullContent: false, actions: { show: false } }"
                        >
                          <qt-table
                            :columns="tableColumns3"
                            ref="sharedTableRef3"
                            :data="form2.reqParams"
                            row-key="id"
                            stripe
                            default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
                            class="table-style"
                            :refresh="() => (form2.reqParams)"
                          >
                            <template #requestFlag="{ row }">
                                <el-form-item>
                                    <el-checkbox
                                      v-model="row.requestFlag"
                                      disabled
                                      :true-value="'1'"
                                      :false-value="'0'"
                                    > </el-checkbox>
                                </el-form-item>
                            </template>
                          </qt-table>
                        </qt-wrap>
                    </el-col>
                </el-row>
            </el-form>
            <div class="clearfix header-text">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.api.apiDetail.parameter.returnParams')}}
                </div>
            </div>
            <el-form
              :model="form2.resParams"
              :rules="rules"
              ref="inputForm"
              label-width="0"
            >
                <el-row>
                    <el-col :span="24">
                        <qt-wrap
                          :columns="tableColumns4"
                          :table-ref="sharedTableRef4"
                          :config="{ fullContent: false, actions: { show: false } }"
                        >
                          <qt-table
                            :columns="tableColumns4"
                            ref="sharedTableRef4"
                            :data="form2.resParams"
                            row-key="id"
                            stripe
                            default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
                            class="table-style"
                            :refresh="() => (form2.resParams)"
                          >

                          </qt-table>
                        </qt-wrap>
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
const { ds_api_log_status, ds_api_bas_info_api_service_type, ds_api_bas_info_api_method_type, ds_api_bas_info_res_data_type } = proxy.useDict('ds_api_log_status', 'ds_api_bas_info_api_service_type', 'ds_api_bas_info_api_method_type', 'ds_api_bas_info_res_data_type');

const dsApiList = ref([]);
const props = defineProps({
    form2: {
        type: Object,
        default: () => ({})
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
    if (daterangeCreateTime.value?.length === 2) {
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

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);
const sharedTableRef3 = ref(null);
const sharedTableRef4 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableContext = getCurrentInstance();

/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "paramName",
    label: unref(td)('ds.api.apiDetail.parameter.paramName'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.nullable'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "nullable",
    slot: "nullable",
  },
  {
    prop: "paramComment",
    label: unref(td)('common.texts.description'),
    align: "center",
    formatter: formatTableCell,
  },
  {
    columnKey: "paramType",
    label: unref(td)('ds.api.apiDetail.parameter.paramType'),
    align: "center",
    slot: "dictParamType",
  },
  ...(tableContext.proxy.splReult !== true ? [{
    columnKey: "whereType",
    label: unref(td)('ds.api.apiDetail.parameter.operator'),
    align: "center",
    slot: "dictWhereType",
  }] : []),
  {
    prop: "exampleValue",
    label: unref(td)('ds.api.apiDetail.parameter.exampleValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  },
  {
    prop: "defaultValue",
    label: unref(td)('ds.api.apiDetail.parameter.defaultValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  }
]));

const tableColumns2 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "fieldName",
    label: unref(td)('ds.api.apiDetail.parameter.chineseName'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    prop: "fieldComment",
    label: unref(td)('common.texts.description'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  },
  {
    prop: "dataType",
    label: unref(td)('ds.api.apiDetail.parameter.dataType'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  },
  {
    prop: "exampleValue",
    label: unref(td)('ds.api.apiDetail.parameter.exampleValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  }
]));

const tableColumns3 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    fixed: "left",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.paramName'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "name",
    formatter: (row) => (row?.name || ''),
  },
  {
    label: unref(td)('common.texts.description'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "remark",
    formatter: (row) => (row?.remark || ''),
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.nullable'),
    width: 100,
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "requestFlag",
    slot: "requestFlag",
    minWidth: 100,
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.columnType'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "columnType",
    formatter: (row) => (row?.columnType || ''),
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.exampleValue'),
    fixed: "left",
    align: "center",
    prop: "reqParams",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.defaultValue'),
    fixed: "left",
    align: "center",
    prop: "defaultValue",
    showOverflowTooltip: { effect: 'light' },
  }
]));

const tableColumns4 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    fixed: "left",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.paramName'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "name",
    formatter: (row) => (row?.name || ''),
  },
  {
    label: unref(td)('common.texts.description'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "remark",
    formatter: (row) => (row?.remark || ''),
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.columnType'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "columnType",
    formatter: (row) => (row?.columnType || ''),
  },
  {
    label: unref(td)('ds.api.apiDetail.parameter.exampleValue'),
    fixed: "left",
    align: "center",
    prop: "reqParams",
    showOverflowTooltip: { effect: 'light' },
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { ds_api_param_type, da_api_param_operator } = getCurrentInstance().proxy.useDict("ds_api_param_type", "da_api_param_operator");
</script>

<style scoped lang="scss">
.blue-bar {
    background-color: var(--qt-primary);
    width: 5px;
    height: 20px;
    margin-right: 10px;
    border-radius: var(--qt-radius-small);
}

.header-text {
    margin: var(--qt-space-3) 0
}

.header-left {
    display: flex;
    align-items: center;
    font-size: 16px;
    line-height: 24px;
    font-style: normal;
}
</style>
