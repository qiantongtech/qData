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
  <!-- Preview data tab -->
  <div class="app-container">
    <!-- head area -->
    <div slot="header" class="header-container">
      <div class="header-left">
        <div class="blue-bar"></div>
        {{ td('dpp.asset.detail.api.apiCall') }}
      </div>
      <el-button v-hasPerm="['market:api:example']" size="small" style="border-radius: 30px !important ;" round
        @click="handleCall"> {{ td('dpp.asset.detail.api.callApi') }} </el-button>
    </div>

    <!-- text area -->
    <div class="body-wrapper">
      <!-- Request data part -->
      <div class="clearfix header-text" style="margin: 12px 0 0 0">
        <div class="header-left">
          <div class="blue-bar"></div>
          {{ td('dpp.asset.detail.api.authParams') }}
        </div>
      </div>
      <el-form :model="{ headerList }" :rules="rules" ref="headerForm" label-width="0">

        <el-table :data="headerList" class="tableStyle" row-key="id" border default-expand-all
          :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }">
          <el-table-column :label="td('dpp.asset.detail.api.index')" width="100" align="left" fixed="left">
            <template #default="{ $index }">
              {{ $index + 1 }}
            </template>
          </el-table-column>
          <el-table-column :label="td('dpp.asset.detail.api.key')" fixed="left" align="left" prop="name" :show-overflow-tooltip="{ effect: 'light' }">
            <template #default="{ row, $index }">
              {{ row.name || "-" }}
            </template>
          </el-table-column>
          <el-table-column :label="td('common.texts.description')" fixed="left" align="left" prop="remark"
            :show-overflow-tooltip="{ effect: 'light' }">
            <template #default="{ row, $index }">
              {{ row.remark || "-" }}
            </template>
          </el-table-column>
          <el-table-column :label="td('dpp.asset.detail.api.value')" fixed="left" align="left" prop="defaultValue"
            :show-overflow-tooltip="{ effect: 'light' }">
            <template #default="{ row, $index }">
              <el-form-item :prop="`headerList[${findPosi(headerList, row.dataSculptor)}].defaultValue`"
                :rules="rules.defaultValue">
                <el-input v-model="row.defaultValue" :placeholder="td('dpp.asset.detail.api.defaultValuePlaceholder')" />
              </el-form-item>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <div class="clearfix header-text" style="margin: 12px 0 0 0">
        <div class="header-left">
          <div class="blue-bar"></div>
          {{ td('dpp.asset.detail.api.requestParams') }}
        </div>
      </div>
      <el-form :model="{ inputList }" :rules="rules" ref="inputForm" label-width="0">
        <!-- <div class="clearfix header-container" style="margin: 12px 0 0 0">
                                    <div class="header-left">
                                        <div class="blue-bar"></div>
                                        Request data
                                    </div>
                                </div> -->
        <el-row>
          <el-col :span="24">
            <el-table :data="inputList" class="tableStyle" row-key="id" stripe default-expand-all
              :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }">
              <el-table-column :label="td('dpp.asset.detail.api.index')" width="80" align="left" fixed="left">
                <template #default="{ $index }">
                  {{ $index + 1 }}
                </template>
              </el-table-column>
              <el-table-column :label="td('dpp.asset.detail.api.paramName')" fixed="left" align="left" prop="name"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  {{ row?.name || "" }}
                </template>
              </el-table-column>

              <el-table-column :label="td('common.texts.description')" fixed="left" align="left" prop="remark"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  {{ row?.remark || "" }}
                </template>
              </el-table-column>

              <el-table-column :label="td('dpp.asset.detail.api.isNull')" width="70" fixed="left" align="left" prop="requestFlag"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].requestFlag`"
                    :rules="rules.requestFlag">
                    <el-checkbox v-model="row.requestFlag" disabled :true-label="'1'" :false-label="'0'">
                    </el-checkbox>
                  </el-form-item>
                </template>
              </el-table-column>
              <el-table-column :label="td('dpp.asset.detail.api.paramType')" fixed="left" align="left" prop="columnType"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  {{ row?.columnType || "" }}
                </template>
              </el-table-column>

              <el-table-column :label="td('dpp.asset.detail.api.exampleValue')" fixed="left" align="left" prop="exampleValue"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].exampleValue`"
                    :rules="hasChildren(row) ? rules.fieldDefault : []">
                    <el-input v-model="row.fieldDefault" :placeholder="td('dpp.asset.detail.api.exampleValuePlaceholder')" :disabled="hasChildren(row)" />
                  </el-form-item>
                </template>
              </el-table-column>

              <el-table-column :label="td('dpp.asset.detail.api.defaultValue')" fixed="left" align="left" prop="defaultValue"
                :show-overflow-tooltip="{ effect: 'light' }">
                <template #default="{ row, $index }">
                  <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].defaultValue`"
                    :rules="hasChildren(row) ? rules.defaultValue : []">
                    <el-input v-model="row.defaultValue" :placeholder="td('dpp.asset.detail.api.defaultValuePlaceholder')" :disabled="hasChildren(row)" />
                  </el-form-item>
                </template>
              </el-table-column>

              <!-- <el-table-column label="Operation" align="left" class-name="small-padding fixed-width">
                                <template #default="{ row }">
                                    <el-button link type="primary" icon="icon-xinzeng"
                                        @click="handleAddRow(1, row)">Add</el-button>
                                    <el-button type="danger" link @click="handleDelete(1, row)">Delete</el-button>
                                </template>
                            </el-table-column> -->
            </el-table>
          </el-col>
        </el-row>
      </el-form>
      <!-- Return result part -->
      <div class="clearfix header-text" style=" margin: 12px 0 0 0">
        <div class="header-left">
          <div class="blue-bar"></div>
          {{ td('dpp.asset.detail.api.responseResult') }}
        </div>
      </div>
      <el-row>
        <el-col :span="24">
          <div v-if="apiExecuting">
            <el-table :data="callData.dataList" stripe border :max-height="600" style="width: 100%; margin: 15px 0">
              <el-table-column :label="td('dpp.asset.detail.api.index')" align="left">
                <template #default="{ scope }">
                  <span>{{ scope.$index + 1 }}</span>
                </template>
              </el-table-column>
              <template v-for="(column, index) in callData.columnList" :key="index">
                <el-table-column :prop="column" :label="column" align="left"
                  :show-overflow-tooltip="{ effect: 'light' }" />
              </template>
            </el-table>
            <!-- Pagination -->
            <el-pagination :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper"
              :current-page.sync="callData.pageNum" :page-size.sync="callData.pageSize" :total="callData.dataTotal"
              @size-change="handleSizeChange" @current-change="handleCurrentChange" />
          </div>
          <!-- Return data in HTML format -->
          <div v-if="apiExecuting2" class="html-container">
            <!-- <json-editor v-if="jsonFlag" v-model="htmlData" /> -->
            <VAceEditor v-if="jsonFlag" ref="aceRef" v-model:value="htmlData" class="editor-content" placeholder=""
              :options="aceOptions" lang="json" readonly theme="github" />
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
// Introduce Vue and necessary API methods
import { ref, reactive, onMounted } from "vue";
import { VAceEditor } from "vue3-ace-editor";
// import { getApiCall, postApiCall } from "@/api/market/apimapping";
// import { getYApiConfig } from "@/api/market/yapiConfig";
// import { getDataApi } from "@/api/market/dataapi";

import { queryServiceForwarding } from "@/api/da/assetApply/assetApply";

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
const props = defineProps({
  form1: {
    type: Object,
    default: {},
  },
});
const { proxy } = getCurrentInstance();
import request from "@/utils/request";
const hasChildren = (row) => {
  return Array.isArray(row.daAssetApiParamList) && row.daAssetApiParamList.length > 0;
};
// Define responsive data
const title = ref("数据API调用"); // Title
const form = reactive({}); // form data
const treeData1 = ref([]); // Request header data
const treeData2 = ref([]); // Request parameter data
const activeTabName = ref("table0"); // Currently active Tab
const bashUrl = ref(null); // Call path
const apiExecuting = ref(false); // Whether the API is being called
const apiExecuting2 = ref(false); // Whether to return HTML data
const htmlData = ref(null); // Returned HTML data
const jsonFlag = ref(false); // Is it in JSON format?
const callData = reactive({
  dataList: [], // Data list returned by the interface
  columnList: [], // List of column names of data
  pageNum: 1, // Current page number
  pageSize: 20, // Amount of data per page
  dataTotal: 0, // Total data
});
const inputList = computed(() => {
  return props.form1?.daAssetApiParamList?.filter(item => Number(item.type) == 1) || [];
});

const headerList = computed(() => {
  return props.form1?.daAssetApiParamList?.filter(item => Number(item.type) == 3) || [];
});

const rules = {
  name: [{ required: true, message: td('dpp.asset.detail.api.paramNameRequired'), trigger: "blur" }],
  columnType: [{ required: true, message: td('dpp.asset.detail.api.paramTypeRequired'), trigger: "change" }],
};
const findPosi = (array, targetId, path = "") => {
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
};
// Get YAPI configuration
const getYApiConfig = (id) => {
  queryServiceForwarding(id).then((response) => {
    console.log("🚀 ~ queryServiceForwarding ~ response:", response);
    if (response.code == 200) {
      treeData1.value = response.content.fieldHerderList || [];
      treeData1.value.unshift({
        fieldName: "Authorization",
        fieldDescribes: `${td('dpp.asset.detail.api.authDesc')}${request.defaults.baseURL}/system/auth/getToken${td('dpp.asset.detail.api.authDescEnd')}`,
      });
    }
  });
};
const baseUrl = import.meta.env.VITE_APP_BASE_API;
// Get data API configuration
const getDataApi = async () => {
  getYApiConfig(props.form1?.daAssetApi.id);
};
// console.log("🚀 ~ getDataApi ~ props.form1?.daAssetApi.id:", props.form1?.daAssetApi.id)

// Get data when component is mounted
onMounted(() => {
  // getDataApi();
});
let apiHeader = ref({});
function buildParamsTree(paramList) {
  const result = {};

  paramList.forEach((param) => {
    let value = undefined;

    if (param.defaultValue !== null && param.defaultValue !== "" && param.defaultValue !== undefined) {
      value = !isNaN(param.defaultValue) ? parseInt(param.defaultValue) : param.defaultValue;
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
    title: td('common.message.prompt'),
    message: td('dpp.asset.detail.api.callSuccess'),
    type: "success",
    duration: 2000,
  });
};

const showErrorNotify = (msg) => {
  ElNotification({
    title: td('common.message.prompt'),
    message: msg || td('dpp.asset.detail.api.callFailed'),
    type: "error",
    duration: 2000,
  });
};

// Call interface
const handleCall = () => {
  const isParamInvalid = (param) => {
    const hasChildren = Array.isArray(param.daAssetApiParamList) && param.daAssetApiParamList.length > 0;
    return !hasChildren && param.requestFlag === "0" && (param.defaultValue === null || param.defaultValue === undefined || param.defaultValue === "" || isNaN(param.defaultValue));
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
  const isNull = inputList.value.some((param) => {
    if (isParamInvalid(param)) {
      proxy.$message.warning(`${td('dpp.asset.detail.api.paramRequired')}${param.name}${td('dpp.asset.detail.api.paramRequiredEnd')}`);
      return true;
    }
    return false;
  });
  if (isNull) return;

  // Construct request body
  const data = {
    id: props.form1?.daAssetApi.id,
    queryParams: {
      params: buildParamsTree(inputList.value),
      fieldHerderList: headerList.value.map((item) => ({
        name: item.name,
        defaultValue: item.defaultValue,
      })),
    },
  };

  // Request interface
  queryServiceForwarding(data).then((response) => {
    console.log("🚀 ~ queryServiceForwarding ~ response:", response);
    if (response.code == 200) {
      // proxy.$message.msgSuccess('Interface call successful');
      const dataList = response.data?.data || [];
      const columnList = dataList.length > 0 ? Object.keys(dataList[0]) : [];
      callData.dataList = dataList;
      callData.columnList = columnList;
      callData.dataTotal = response.data.total;
      apiExecuting.value = true;
    } else if (response && response.code == null) {
      // proxy.$message.msgSuccess('Interface call successful');
      htmlData.value = response;
      jsonFlag.value = isJSON(response);
      console.log("🚀 ~ queryServiceForwarding ~ response:++++++++++++", response);
      apiExecuting2.value = true;
      if (jsonFlag.value) {
        htmlData.value = JSON.stringify(response, null, 2);
      }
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
</script>
<style lang="scss" scoped>
.app-container {
  margin-top: -5px;
  min-height: 65vh;
  margin-left: 0px;
  // padding: 20px;
  background-color: #ffffff;
  border-radius: 8px;

  .html-container {
    width: 100%;
    height: 300px;

    .editor-content {
      width: 100%;
      height: 300px;
    }
  }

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
    font-weight: bold;
    color: #333;
  }

  .section-title span {
    display: flex;
    align-items: center;
  }

  .blue-bar {
    background-color: #2666FB; // Blue bar color
    width: 5px; // Width 5px
    height: 20px; // Height 20px
    margin-right: 10px; // Space between image and text
  }

  .header-container {
    height: 36px;
    background-color: #f8f8f9;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 5px 0;
    margin: 10px 0;
    border-radius: 4px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  .header-left {
    display: flex;
    align-items: center;
  }

  .el-form {
    margin-top: 20px;
  }

  .el-form-item {
    margin-bottom: 15px;
  }

  .el-input,
  .el-select {
    width: 100%;
  }

  .el-button {
    transition: background-color 0.3s;

    &:hover {
      background-color: #2666fb;
      color: #ffffff;
    }
  }

  .tableStyle {
    font-size: 14px;
    margin: 0px !important;

    ::v-deep {
      th.el-table__cell>.cell {
        padding: 0 5px !important;
        font-style: normal;
        text-transform: none;
        background-color: #f0f2f5;
        color: #333;
        white-space: nowrap;
      }

      .el-table__row {
        .el-table__cell {
          padding: 4px 0 !important;
          transition: background-color 0.3s;

          &:hover {
            background-color: #f5f7fa;
          }
        }
      }

      .el-table__header-wrapper th {
        padding: 4px 0;
      }
    }
  }

  .no-data {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 250px;
    text-align: center;
    font-size: 14px;
    color: #909399;
    background-color: #f8f8f9;
    border: 1px solid #ebeef5;
    border-radius: 4px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
}

.el-card ::v-deep .el-card__body {
  height: calc(100vh - 230px);
  overflow-y: auto;
}

.html-iframe {
  width: 100%;
  height: 500px;
}
</style>
