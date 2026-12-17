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
    <div class="app-container">
        <div class="header-container">
            <div class="header-left">
                <div class="blue-bar"></div>
                {{ td('ds.apiEdit.simulation.apiCall') }}
            </div>
            <el-button
              size="small"
              round
              @click="handleCall"
              style="border-radius: 30px !important"
            >
                {{td('ds.apiEdit.simulation.interfaceCall')}}
            </el-button>
        </div>
        <div class="body-wrapper">
            <el-form
              v-if="isChange"
              :model="form"
              :disabled="true"
              :label-position="labelPosition"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.simulation.apiName')">
                            <el-input v-model="form.name" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.simulation.apiVersion')">
                            <el-input v-model="form.apiVersion" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.simulation.requestType')">
                            <!--                            <el-input v-model="form.reqMethod"/>-->
                            <qt-dict-tag :options="ds_api_bas_info_api_method_type" :value="form.reqMethod" />
                        </el-form-item>
                        <!--                        <el-table-column v-if="getColumnVisibility(4)" label="Request method" align="center" prop="reqMethod">-->
                        <!--                            <template #default="scope">-->
                        <!--                                <qt-dict-tag :options="ds_api_bas_info_api_method_type" :value="scope.row.reqMethod"/>-->
                        <!--                            </template>-->
                        <!--                        </el-table-column>-->
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.simulation.returnFormat')" prop="resDataType">
                            <qt-dict-tag :options="ds_api_bas_info_res_data_type" :value="form.resDataType" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row>
                    <el-col :span="24">
                        <el-form-item :label="td('ds.apiEdit.simulation.callAddress')">
                            <el-input v-model="form.apiUrl" />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <div class="header-container">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.apiEdit.simulation.requestData')}}
                </div>
            </div>
            <el-row>
                <el-col :span="24">
                    <qt-wrap
                      :columns="tableColumns"
                      :table-ref="sharedTableRef1"
                      :config="{ fullContent: false, actions: { show: false } }"
                    >
                      <qt-table
                        :columns="tableColumns"
                        ref="sharedTableRef1"
                        :data="form.reqParams"
                        stripe
                        :max-height="250"
                        class="table-style"
                        style="width: 100%; margin: 15px 0"
                        :refresh="() => (form.reqParams)"
                      >
                        <template #nullable="scope">
                            <el-checkbox
                              v-model="scope.row.nullable"
                              true-value="1"
                              false-value="0"
                              disabled
                            />
                        </template>
                        <template #whereType="scope">
                            <el-select v-model="scope.row.whereType" :placeholder="td('ds.apiEdit.simulation.operatorPlaceholder')" disabled>
                              <el-option
                                v-for="dict in da_api_param_operator"
                                :key="dict.id"
                                :label="dict.label"
                                :value="dict.value"
                              />
                            </el-select>
                        </template>
                        <template #paramValue="scope">
                            <el-input v-if="scope.row.paramType != '2'" v-model="scope.row.paramValue"
                                :placeholder="td('ds.apiEdit.simulation.paramValuePlaceholder')"
                            />
                            <el-input
                              v-else-if="scope.row.paramType === '2'"
                              v-model="scope.row.paramValue"
                              :placeholder="td('ds.apiEdit.simulation.paramValuePlaceholder')"
                              type="number"
                            />
                        </template>

                        <template #dictParamType="{ row }">
                          <qt-dict-tag :options="ds_api_param_type" :value="row.paramType" />
                        </template>
                      </qt-table>
                    </qt-wrap>
                </el-col>
            </el-row>
            <div class="header-container">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.apiEdit.simulation.returnData')}}
                </div>
            </div>
            <el-row>
                <el-col :span="24">
                    <div v-if="apiExecuting">
                        <qt-wrap
                          :columns="tableColumns2"
                          :table-ref="sharedTableRef2"
                          :config="{ fullContent: false, actions: { show: false } }"
                        >
                          <qt-table
                            :columns="tableColumns2"
                            ref="sharedTableRef2"
                            :data="callData.dataList"
                            stripe
                            border
                            :max-height="250"
                            style="width: 100%; margin: 15px 0"
                            :refresh="() => (callData.dataList)"
                            v-model:page="callData.pageNum"
                            v-model:limit="callData.pageSize"
                            :total="callData.dataTotal"
                            @update:limit="qtPaginationSizeChanged2 = true"
                            @pagination="({ page, limit }) => { if (qtPaginationSizeChanged2) { qtPaginationSizeChanged2 = false; handleSizeChange(limit); } else { handleCurrentChange(page); } }"
                            :hide-empty-pagination="false"
                            :config="{ pagination: { pageSizes: [10, 20, 50, 100], layout: 'total, sizes, prev, pager, next, jumper', hidden: !((form.resDataType == '1' || form.resDataType == '3') && (callData.dataTotal)), autoScroll: false } }"
                          >

                          </qt-table>
                        </qt-wrap>

                    </div>
                    <div v-else class="no-data">{{td('common.noData')}}</div>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
import { serviceTesting } from '@/api/ds/api/api.js';
const { proxy } = getCurrentInstance();
const emit = defineEmits(['showCard']);
const { ds_api_bas_info_api_method_type, ds_api_bas_info_res_data_type, da_api_param_operator } = proxy.useDict('ds_api_bas_info_api_method_type', 'ds_api_bas_info_res_data_type', "da_api_param_operator");

defineProps({
    data: {
        type: Object,
        default: function () {
            return {};
        }
    },
    reqMethodOptions: {
        type: Array,
        required: true
    },

    resTypeOptions: {
        type: Array,
        required: true
    },
    whetherOptions: {
        type: Array,
        required: true
    },
    statusOptions: {
        type: Array,
        required: true
    },
    isChange: {
        type: Boolean,
        default: true
    }
});

const form = defineModel("form", {
        type: Object,
        default: () => ({})
    });
const simulationState = reactive({
    title: td('ds.apiEdit.simulation.dataApiCall'),
    // display toggle
    showOptions: {
        data: {},
        showList: true,
        showAdd: false,
        showEdit: false,
        showDetail: false,
        showExample: false
    },
    activeTabName: 'table0',
    apiHeader: {},
    apiHeaderList: [],
    // operator data dictionary
    whereTypeOptions: [],
    // Parameter type data dictionary
    paramTypeOptions: [],
    apiExecuting: false,
    callData: {
        dataList: [],
        columnList: [],
        pageNum: 1,
        pageSize: 20,
        dataTotal: 0
    },
    bashUrl: null
});

const {
    apiHeader,
    apiHeaderList,
    whereTypeOptions,
    activeTabName,
    showOptions,
    title,
    paramTypeOptions,
    apiExecuting,
    callData,
    bashUrl
} = toRefs(simulationState);

function showCard() {
    emit('showCard', showOptions.value);
}

function handleSizeChange(val) {
    callData.value.pageNum = 1;
    callData.value.pageSize = val;
    handleCall();
}

function handleCurrentChange(val) {
    callData.value.pageNum = val;
    handleCall();
}

function handleCall() {
    let isNull = false;
    form.value.reqParams.forEach((param) => {
        if (
            param.nullable == '0' &&
            (param.paramValue == null ||
                param.paramValue == undefined ||
                param.paramValue == '')
        ) {
            proxy.$message.warning(td('ds.apiEdit.simulation.nullableWarning') + '‘' + param.paramName + '’' + td('ds.apiEdit.simulation.cannotBeEmpty'));
            isNull = true;
            return;
        }
    });
    if (isNull) {
        return;
    }
    const data = {};
    data.pageNum = callData.value.pageNum;
    data.pageSize = callData.value.pageSize;
    form.value.reqParams.forEach((initialParam) => {
        let param = initialParam;
        param = JSON.parse(JSON.stringify(param));
        if (param.paramType == 2) {
            if (
                param.paramValue != null &&
                param.paramValue != '' &&
                param.paramValue != undefined
            ) {
                param.paramValue = parseInt(param.paramValue);
            }
        }
      if (param.paramType == 5) {
        if (
            param.paramValue != null &&
            param.paramValue != '' &&
            param.paramValue != undefined
        ) {
          try {
            param.paramValue = JSON.parse(param.paramValue);
          } catch (error) {
            proxy.$message.warning(td('ds.apiEdit.simulation.nullableWarning') + '‘' + param.paramName + '’' + td('ds.apiEdit.simulation.formatError'));
            return;
          }
        }
      }
        data[param.paramName] = param.paramValue;
    });
    form.value.params = data;
    let params = {};
    //Give all the values of form.value to params
    Object.assign(params, form.value);
    params.reqParamsList = params.reqParams;
    params.resParamsList = params.resParams;
    //Remove reqParams and resParams
    delete params.reqParams;
    delete params.resParams;
    delete params.createTime;
    delete params.updateTime;
    // Processed based on request method (GET / POST)
    if (form.value.reqMethod === '1') {
        // Use serviceTesting to simulate GET requests
        serviceTesting(params).then((response) => {
            if (response.code === 200) {
                proxy.$message.success(td('ds.apiEdit.simulation.callSuccess'));
                const { data } = response;
                const dataList = [];

                // Process the returned data according to resDataType
                if (form.value.resDataType == 3) {
                    dataList.push(...data.data);
                } else if (form.value.resDataType == '2') {
                    dataList.push(...data);
                } else {
                    dataList.push(data);
                }

                // Get column names
                let columnList = [];
                if (dataList.length > 0) {
                    columnList = Object.keys(dataList[0]);
                }

                // Update data and column names
                callData.value.dataList = dataList;
                callData.value.columnList = columnList;

                // If resDataType is '1', update total
                if (form.value.resDataType == '1' || form.value.resDataType == '3') {
                    callData.value.dataTotal = data.total;
                }
                // Update API execution status
                apiExecuting.value = true;
            } else {
                // Handling of failed requests
                proxy.$message.warning(td('ds.apiEdit.simulation.callFailed'));
            }
        });
    } else if (form.value.reqMethod === '2') {
        serviceTesting(params).then((response) => {
            if (response.code === 200) {
                proxy.$message.success(td('ds.apiEdit.simulation.callSuccess'));

                const { data } = response;
                const dataList = [];

                // Process the returned data according to resDataType
                if (form.value.resDataType == 3) {
                    dataList.push(...data.data);
                } else if (form.value.resDataType === '2') {
                    dataList.push(...data);
                } else {
                    dataList.push(data);
                }

                // Get column names
                let columnList = [];
                if (dataList.length > 0) {
                    columnList = Object.keys(dataList[0]);
                }

                // Update data and column names
                callData.value.dataList = dataList;
                callData.value.columnList = columnList;

                // If resDataType is '1', update total
                if (form.value.resDataType === '1' || form.value.resDataType == '3') {
                    callData.value.dataTotal = data.total;
                }
                // Update API execution status
                apiExecuting.value = true;
            } else {
                proxy.$message.warning(td('ds.apiEdit.simulation.callFailed'));
            }
        });
    }
}

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);
const qtPaginationSizeChanged2 = ref(false);

// 表格列配置；交互列通过具名插槽渲染。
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
    label: unref(td)('ds.apiEdit.simulation.paramName'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
  },
  {
    label: unref(td)('ds.apiEdit.simulation.nullable'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "nullable",
    slot: "nullable",
  },
  {
    prop: "paramComment",
    label: unref(td)('common.texts.description'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
  },
  {
    columnKey: "paramType",
    label: unref(td)('ds.apiEdit.simulation.paramType'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    slot: "dictParamType",
  },
  {
    label: unref(td)('ds.apiEdit.simulation.operator'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "whereType",
    slot: "whereType",
  },
  {
    label: unref(td)('ds.apiEdit.simulation.paramValue'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "paramValue",
    slot: "paramValue",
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
  ...(unref(callData).columnList || []).flatMap((column) => [
  {
    prop: column,
    label: column,
    align: "center",
    minWidth: 180,
    showOverflowTooltip: {effect: 'light'},
  }
  ])
]));

// Keep dictionary refs in the page while using configured table columns.
const { ds_api_param_type } = getCurrentInstance().proxy.useDict("ds_api_param_type");
</script>

<style lang="scss" scoped>
.app-container {
    margin-top: -5px;
    min-height: 65vh;
    margin-left: 0px;
    // padding: 20px;
    background-color: var(--qt-surface-background);
    border-radius: 8px;

    // box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

    .header-text {
        display: flex;
        align-items: center;
        margin-bottom: 3px;
        margin: 10px 0;
    }

    .section-title {
        width: 100%;
        height: 36px;
        background-color: #f8f8f9;
        display: flex;
        align-items: center;
        padding-left: 10px;
        margin-bottom: 10px;
        font-size: 16px;
        font-weight: var(--qt-font-weight-bold);
        color: var(--qt-text-primary);
    }

    .section-title span {
        display: flex;
        align-items: center;
    }

    .blue-bar {
        background-color: var(--qt-primary);
        width: 5px;
        height: 20px;
        margin-right: 10px;
        border-radius: var(--qt-radius-small);
    }

    .header-container {
        height: 36px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 5px 0;
        margin: 10px 0;
        border-radius: var(--qt-radius-medium);
    }

    .header-left {
        display: flex;
        align-items: center;
        font-size: 16px;
        line-height: 24px;
        font-style: normal;
    }

    .el-form {
        margin-top: var(--qt-space-5);
    }

    .el-form-item {
        margin-bottom: 15px;
    }

    .el-input,
    .el-select {
        width: 100%;
    }

    .el-button {
        transition: background-color var(--qt-motion-duration);

        &:hover {
            background-color: var(--qt-primary);
            color: var(--qt-text-inverse);
        }
    }

    .table-style {
        font-size: var(--qt-font-size-base);
        margin: 0px !important;

            :deep(th.el-table__cell>.cell) {
                padding: 0 5px !important;
                font-style: normal;
                text-transform: none;
                background-color: var(--qt-page-background);
                color: var(--qt-text-primary);
                white-space: nowrap;
            }

            :deep(.el-table__row) {
                .el-table__cell {
                    padding: var(--qt-space-1) 0 !important;
                    transition: background-color var(--qt-motion-duration);

                    &:hover {
                        background-color: var(--qt-element-fixed-table-row-hover-background);
                    }
                }
            }

            :deep(.el-table__header-wrapper th) {
                padding: var(--qt-space-1) 0;
            }

    }

    .no-data {
        display: flex;
        justify-content: center;
        align-items: center;
        height: 250px;
        text-align: center;
        font-size: var(--qt-font-size-base);
        color: var(--qt-text-secondary);
        background-color: #f8f8f9;
        border: 1px solid var(--qt-element-fixed-table-border);
        border-radius: var(--qt-radius-medium);
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    }
}
</style>
