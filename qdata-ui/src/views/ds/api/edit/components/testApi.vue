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
        <!-- head area -->
        <div class="header-container">
            <div class="header-left">
                <div class="blue-bar"></div>
              {{ td('ds.apiEdit.testApi.apiCall') }}
            </div>
            <el-button
              size="small"
              round
              @click="handleCall"
              style="border-radius: 30px !important"
            >
                {{ td('ds.apiEdit.testApi.interfaceCall') }}
            </el-button>
        </div>

        <!-- text area -->
        <div class="body-wrapper">
            <el-form
              v-if="isChange"
              ref="data"
              :model="apiData"
              label-width="100px"
              :disabled="true"
            >
                <el-row>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.testApi.apiName')">
                            <el-input v-model="apiData.name" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.testApi.apiVersion')">
                            <el-input v-model="apiData.apiVersion" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.testApi.requestType')">
                            <!--                            <el-input v-model="form.reqMethod"/>-->
                            <qt-dict-tag :options="ds_api_bas_info_api_method_type" :value="apiData.reqMethod" />
                        </el-form-item>

                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('ds.apiEdit.testApi.returnFormat')" prop="resDataType">
                            <qt-dict-tag :options="ds_api_bas_info_res_data_type" :value="apiData.resDataType" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row>
                    <el-col :span="24">
                        <el-form-item :label="td('ds.apiEdit.testApi.callAddress')">
                            <el-input v-model="apiData.apiUrl" />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <!-- Request data part -->
            <div class="header-container">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.apiEdit.testApi.requestData')}}
                </div>
            </div>
            <el-form
              :model="apiData.reqParams"
              :rules="rules"
              ref="inputForm"
              label-width="0"
            >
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
                            :data="apiData.reqParams"
                            row-key="id"
                            stripe
                            default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
                            class="table-style"
                            :refresh="() => (apiData.reqParams)"
                          >
                            <template #requestFlag="{ row }">
                                <el-form-item
                                    :prop="`apiData.reqParams[${findPosi(apiData.reqParams, row.id)}].requestFlag`"
                                    :rules="rules.requestFlag"
                                >
                                    <el-checkbox
                                      v-model="row.requestFlag"
                                      disabled
                                      :true-value="'1'"
                                      :false-value="'0'"
                                    > </el-checkbox>
                                </el-form-item>
                            </template>
                            <template #exampleValue="{ row }">
                                <el-form-item
                                    :prop="`apiData.reqParams[${findPosi(apiData.reqParams, row.id)}].exampleValue`"
                                    :rules="hasChildren(row) ? rules.fieldDefault : []"
                                >
                                    <el-input v-model="row.fieldDefault" :placeholder="td('ds.apiEdit.testApi.exampleValuePlaceholder')"
                                        :disabled="hasChildren(row)"
                                    />
                                </el-form-item>
                            </template>
                            <template #defaultValue="{ row }">
                                <el-form-item
                                    :prop="`apiData.reqParams[${findPosi(apiData.reqParams, row.id)}].defaultValue`"
                                    :rules="hasChildren(row) ? rules.defaultValue : []"
                                >
                                    <el-input v-model="row.defaultValue" :placeholder="td('ds.apiEdit.testApi.defaultValuePlaceholder')"
                                        :disabled="hasChildren(row)"
                                    />
                                </el-form-item>
                            </template>
                          </qt-table>
                        </qt-wrap>
                    </el-col>
                </el-row>
            </el-form>
            <!-- Return result part -->
            <div class="header-container">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    {{td('ds.apiEdit.testApi.returnData')}}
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
                            :max-height="600"
                            style="width: 100%; margin: 15px 0"
                            :refresh="() => (callData.dataList)"
                            v-model:page="callData.pageNum"
                            v-model:limit="callData.pageSize"
                            :total="callData.dataTotal"
                            :hide-empty-pagination="false"
                            :config="{ pagination: { pageSizes: [10, 20, 50, 100], layout: 'total, sizes, prev, pager, next, jumper', autoScroll: false } }"
                          >

                          </qt-table>
                        </qt-wrap>
                        <!-- Pagination -->

                    </div>
                    <!-- Return data in HTML format -->
                    <div v-if="apiExecuting2" class="html-container">
                        <VAceEditor
                          v-if="jsonFlag"
                          ref="aceRef"
                          v-model:value="htmlData"
                          class="editor-content"
                          placeholder=""
                          :options="aceOptions"
                          lang="json"
                          readonly
                          theme="github"
                        />
                        <iframe class="html-iframe" v-if="!jsonFlag" :srcdoc="htmlData"></iframe>
                    </div>
                    <!-- Display prompt when no data is returned -->
                    <div v-else>{{td('common.noData')}}</div>
                </el-col>
            </el-row>
        </div>
    </div>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
import { queryServiceForwarding } from '@/api/ds/api/api.js';

import { VAceEditor } from "vue3-ace-editor";
defineProps({
    form: {
        type: Object,
        default: () => ({})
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

const apiData = defineModel("data", {
        type: Object,
        default: function () {
            return {};
        }
    });
const { proxy } = getCurrentInstance();
const { ds_api_bas_info_api_method_type, ds_api_param_type, ds_api_bas_info_res_data_type } =
    proxy.useDict(
        'ds_api_bas_info_api_method_type',
        'ds_api_param_type',
        'ds_api_bas_info_res_data_type'
    );
import request from '@/utils/request';
const hasChildren = (row) => {
    return Array.isArray(row.daAssetApiParamList) && row.daAssetApiParamList.length > 0;
};
const aceOptions = ref({
    printMarginColumn: 30,
    displayIndentGuides: false,
    useWorker: true,
    showPrintMargin: false,
    useSoftTabs: true, // Use spaces instead of tabs
    highlightActiveLine: true, // Highlight current line
    enableMultiselect: true,
    readOnly: true,
    wrap: true,
    showLineNumbers: false,
    showGutter: false,
});
// Define responsive data
const title = ref(td('ds.apiEdit.testApi.dataApiCall'));  // Title
const testForm = reactive({});  // form data
const treeData1 = ref([]);  // Request header data
const treeData2 = ref([]);  // Request parameter data
const activeTabName = ref('table0');  // Currently active Tab
const bashUrl = ref(null);  // Call path
const apiExecuting = ref(false);  // Whether the API is being called
const apiExecuting2 = ref(false);  // Whether to return HTML data
const htmlData = ref(null);  // Returned HTML data
const jsonFlag = ref(false);  // Is it in JSON format?
const callData = reactive({
    dataList: [],  // Data list returned by the interface
    columnList: [],  // List of column names of data
    pageNum: 1,  // Current page number
    pageSize: 20,  // Amount of data per page
    dataTotal: 0  // Total data
});

const rules = {
    name: [{ required: true, message: td('ds.apiEdit.testApi.paramNameRequired'), trigger: "blur" }],
    columnType: [{ required: true, message: td('ds.apiEdit.testApi.paramTypeRequired'), trigger: "change" }],
};
const findPosi = (array, targetId, path = '') => {
    for (let i = 0; i < array.length; i++) {
        const item = array[i];
        if (item.id === targetId) {
            return path + i; // Returns the index of the current node as a path
        }
        if (item.daAssetApiParamList && item.daAssetApiParamList.length > 0) {
            // Find child nodes recursively
            const childPath = `${path}${i}.daAssetApiParamList.`;
            const result = findPosi(item.daAssetApiParamList, targetId, childPath);
            if (result !== null) {
                return result; // If found, return the path
            }
        }
    }
    return null; // Not found returns null
}
// Get YAPI configuration
const getYApiConfig = (id) => {
    queryServiceForwarding(id).then((response) => {
        console.log("🚀 ~ queryServiceForwarding ~ response:", response)
        if (response.code == 200) {
            treeData1.value = response.content.fieldHerderList || [];
            treeData1.value.unshift({
                fieldName: "Authorization",
                fieldDescribes: td('ds.apiEdit.testApi.authHelpText') + request.defaults.baseURL + td('ds.apiEdit.testApi.authHelpSuffix'),
            });
        }
    });
};
const baseUrl = import.meta.env.VITE_APP_BASE_API;
// Get data API configuration
const getDataApi = async () => {
    getYApiConfig(apiData.value?.daAssetApi.id);
};
// console.log("🚀 ~ getDataApi ~ apiData.value ?.daAssetApi.id:", apiData.value ?.daAssetApi.id)

// Get data when component is mounted
onMounted(() => {
    // getDataApi();
});
let apiHeader = ref({})
function buildParamsTree(paramList) {
    const result = {};

    paramList.forEach(param => {
        let value = undefined;

        if (
            param.defaultValue !== null &&
            param.defaultValue !== '' &&
            param.defaultValue !== undefined
        ) {
            value = !isNaN(param.defaultValue)
                ? parseInt(param.defaultValue)
                : param.defaultValue;
        }

        // There are child nodes and are constructed recursively.
        if (Array.isArray(param.daAssetApiParamList) && param.daAssetApiParamList.length > 0) {
            result[param.name] = buildParamsTree(param.daAssetApiParamList);
        } else {
            result[param.name] = value;
        }
    });

    return result;
}
const showSuccessNotify = () => {
    ElNotification({
        title: td('ds.apiEdit.testApi.prompt'),
        message: td('ds.apiEdit.testApi.callSuccess'),
        type: 'success',
        duration: 2000,
    });
};

const showErrorNotify = (msg) => {
    ElNotification({
        title: td('ds.apiEdit.testApi.prompt'),
        message: msg || td('ds.apiEdit.testApi.callFailed'),
        type: 'error',
        duration: 2000,
    });
};

// Call interface
const handleCall = () => {
    const isParamInvalid = (param) => {
        const hasChildren = Array.isArray(param.daAssetApiParamList) && param.daAssetApiParamList.length > 0;
        return !hasChildren && param.requestFlag === '0' &&
            (param.defaultValue === null || param.defaultValue === undefined || param.defaultValue === '' || isNaN(param.defaultValue));
    };
    const isJSON = (obj) => {
        if (typeof obj === 'string' && obj.trim().startsWith('<?xml')) {
            const parser = new DOMParser();
            const xmlDoc = parser.parseFromString(obj, 'application/xml');

            if (xmlDoc.documentElement.nodeName === 'Capabilities') {
                return true;
            }
        }

        // Determine whether it is a standard JSON object
        return Object.prototype.toString.call(obj) === '[object Object]';
    };

    // Parameter verification
    const isNull = apiData.value.reqParams.some(param => {
        if (isParamInvalid(param)) {
            proxy.$message.warning(td('ds.apiEdit.testApi.nullableWarning') + `‘${param.name}’` + td('ds.apiEdit.testApi.cannotBeEmpty'));
            return true;
        }
        return false;
    });
    if (isNull) return;
    // Construct request body
    const data = {
        ...apiData.value,
        id: apiData.value.apiId,
        headerJson: JSON.stringify(apiData.value.headerJson),
        transmitType: apiData.value.transmitType,
        daAssetApi: apiData.value.daAssetApi,
        apiServiceType: apiData.value.apiServiceType,
        queryParams: {
            params: buildParamsTree(apiData.value.reqParams),
        }
    };
    console.log("🚀 ~ queryServiceForwarding ~ data:", data)

    // Request interface
    queryServiceForwarding(data).then((response) => {
        if (response.code == 200) {
            // proxy.$message.msgSuccess('Interface call successful');
            const dataList = response.data?.data || [];
            const columnList = dataList.length > 0 ? Object.keys(dataList[0]) : [];
            callData.dataList = dataList;
            callData.columnList = columnList;
            callData.dataTotal = response.data.total;
            apiExecuting.value = true;
        } else if (response && response.code == null) {
            htmlData.value = response;
            jsonFlag.value = isJSON(response);
            if (jsonFlag.value) {
                htmlData.value = JSON.stringify(response, null, 2);
            }
            apiExecuting2.value = true;
        } else {
            // proxy.$message.error(response.msg || 'Interface call failed');
        }
    });
};

// Handling API responses
const handleApiResponse = (response) => {
    apiExecuting.value = true;
    apiExecuting2.value = false;
    callData.dataList = response.data.dataList || [];
    callData.columnList = response.data.columnList || [];
    callData.pageNum = response.data.pageNum || 1;
    callData.pageSize = response.data.pageSize || 20;
    callData.dataTotal = response.data.dataTotal || 0;
};

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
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
    label: unref(td)('ds.apiEdit.testApi.paramName'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "name",
    formatter: (row) => (row?.name || ''),
  },
  {
    label: unref(td)('common.texts.description'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "remark",
    formatter: (row) => (row?.remark || ''),
  },
  {
    label: unref(td)('ds.apiEdit.testApi.nullable'),
    width: 70,
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "requestFlag",
    slot: "requestFlag",
    minWidth: 70,
  },
  {
    label: unref(td)('ds.apiEdit.testApi.paramType'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "columnType",
    formatter: (row) => (row?.columnType || ''),
  },
  {
    label: unref(td)('ds.apiEdit.testApi.exampleValue'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "exampleValue",
    slot: "exampleValue",
  },
  {
    label: unref(td)('ds.apiEdit.testApi.defaultValue'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "defaultValue",
    slot: "defaultValue",
  }
]));

const tableColumns2 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    align: "center",
    type: "index",
    index: (index) => (index + 1),
  },
  ...(unref(callData).columnList || []).flatMap((column) => [
  {
    prop: column,
    label: column,
    align: "center",
    showOverflowTooltip: {effect: 'light'},
  }
  ])
]));
</script>

<style lang="scss" scoped>
.app-container {
    margin-top: -5px;
    min-height: 65vh;
    margin-left: 0px;
    // padding: 20px;
    background-color: var(--qt-surface-background);
    border-radius: 8px;

    .header-text {
        display: flex;
        align-items: center;
        margin-bottom: 3px;
        margin: 10px 0;
    }

    // box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    .html-container {
        width: 100%;
        height: 300px;

        .editor-content {
            width: 100%;
            height: 300px;
        }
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

<style lang="less" scoped>
.el-card :deep(.el-card__body) {
    height: calc(100vh - 230px);
    overflow-y: auto;
}

.html-iframe {
    width: 100%;
    height: 500px;
}
</style>
