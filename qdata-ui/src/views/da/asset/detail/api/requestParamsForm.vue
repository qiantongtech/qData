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
    <!-- 请求参数 tab-->
    <div class="app-container">
        <!-- 正文区域 -->
        <div class="body-wrapper">
            <!-- 请求数据部分 -->
            <div class="clearfix header-text" style="margin: var(--qt-space-3) 0 0 0">
                <div class="header-left">
                    <div class="blue-bar"></div>
                    请求参数
                </div>
            </div>
            <el-form :model="{ inputList }" :rules="rules" ref="inputForm" label-width="0">
                <!-- <div class="clearfix header-text" style="margin: 12px 0 0 0">
                                    <div class="header-left">
                                        <div class="blue-bar"></div>
                                        请求数据
                                    </div>
                                </div> -->
                <el-row>
                    <el-col :span="24">
                        <el-table :data="inputList" class="tableStyle" row-key="id" stripe default-expand-all
                            :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }">
                            <el-table-column label="序号" width="80" align="left" fixed="left">
                                <template #default="{ $index }">
                                    {{ $index + 1 }}
                                </template>
                            </el-table-column>
                            <el-table-column label="参数名称" fixed="left" align="left" prop="name"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <!-- <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].name`"
                                        :rules="rules.name">
                                        <el-input v-model="row.name" placeholder="请输入参数名称" />
                                    </el-form-item> -->
                                    {{ row?.name || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column label="描述" fixed="left" align="left" prop="remark"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <!-- <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].remark`"
                                        :rules="rules.fieldDefault">
                                        <el-input v-model="row.remark" placeholder="请输入描述" />
                                    </el-form-item> -->
                                    {{ row?.remark || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column label="是否为空" width="70" fixed="left" align="left" prop="requestFlag"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].requestFlag`"
                                        :rules="rules.requestFlag">
                                        <el-checkbox v-model="row.requestFlag" disabled :true-label="'1'"
                                            :false-label="'0'">
                                        </el-checkbox>
                                    </el-form-item>
                                </template>
                            </el-table-column>
                            <el-table-column label="参数类型" fixed="left" align="left" prop="columnType"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <!-- <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].columnType`"
                                        :rules="rules.columnType">
                                        <el-select v-model="row.columnType" placeholder="请选择参数类型">
                                            <el-option v-for="dict in da_asset_api_column_type" :key="dict.value"
                                                :label="dict.label" :value="dict.value" />
                                        </el-select>
                                    </el-form-item> -->
                                    {{ row?.columnType || '' }}
                                </template>
                            </el-table-column>

                            <el-table-column label="示例值" fixed="left" align="left" prop="exampleValue"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].exampleValue`"
                                        :rules="hasChildren(row) ? rules.fieldDefault : []">
                                        <el-input v-model="row.fieldDefault" placeholder="请输入示例值"
                                            :disabled="hasChildren(row)" />
                                    </el-form-item>
                                </template>
                            </el-table-column>

                            <el-table-column label="默认值" fixed="left" align="left" prop="defaultValue"
                                :show-overflow-tooltip="{ effect: 'light' }">
                                <template #default="{ row, $index }">
                                    <el-form-item :prop="`inputList[${findPosi(inputList, row.id)}].defaultValue`"
                                        :rules="hasChildren(row) ? rules.defaultValue : []">
                                        <el-input v-model="row.defaultValue" placeholder="请输入默认值"
                                            :disabled="hasChildren(row)" />
                                    </el-form-item>
                                </template>
                            </el-table-column>

                            <!-- <el-table-column label="操作"  align="left" class-name="small-padding fixed-width">
                                <template #default="{ row }">
                                    <el-button link type="primary" icon="icon-xinzeng"
                                        @click="handleAddRow(1, row)">新增</el-button>
                                    <el-button type="danger" link @click="handleDelete(1, row)">删除</el-button>
                                </template>
                            </el-table-column> -->
                          <template #empty>
                            <div class="emptyBg">
                              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                              <p>暂无记录</p>
                            </div>
                          </template>
                        </el-table>

                    </el-col>
                </el-row>
            </el-form>
        </div>
    </div>
</template>

<script setup>
// 引入 Vue 和必要的 API 方法
import { ref, reactive, onMounted } from 'vue';
// import { getApiCall, postApiCall } from "@/api/market/apimapping";
// import { getYApiConfig } from "@/api/market/yapiConfig";
// import { getDataApi } from "@/api/market/dataapi";

import { queryServiceForwarding } from "@/api/da/assetApply/assetApply";
const props = defineProps({
    form1: {
        type: Object,
        default: {}
    },
});
const { proxy } = getCurrentInstance();
import request from '@/utils/request';
const hasChildren = (row) => {
    return Array.isArray(row.daAssetApiParamList) && row.daAssetApiParamList.length > 0;
};
// 定义响应式数据
const title = ref('数据API调用');  // 标题
const form = reactive({});  // 表单数据
const treeData1 = ref([]);  // 请求头数据
const treeData2 = ref([]);  // 请求参数数据
const activeTabName = ref('table0');  // 当前激活的 Tab
const bashUrl = ref(null);  // 调用路径
const apiExecuting = ref(false);  // 是否正在调用API
const apiExecuting2 = ref(false);  // 是否返回HTML数据
const htmlData = ref(null);  // 返回的HTML数据
const jsonFlag = ref(false);  // 是否为JSON格式
const callData = reactive({
    dataList: [],  // 接口返回的数据列表
    columnList: [],  // 数据的列名列表
    pageNum: 1,  // 当前页码
    pageSize: 20,  // 每页数据量
    dataTotal: 0  // 数据总数
});
const inputList = computed(() => {
    return props.form1?.daAssetApiParamList?.filter(item => Number(item.type) == 1) || [];
});

const headerList = computed(() => {
    return props.form1?.daAssetApiParamList?.filter(item => Number(item.type) == 3) || [];
});
const rules = {
    name: [{ required: true, message: "请输入参数名称", trigger: "blur" }],
    columnType: [{ required: true, message: "请选择参数类型", trigger: "change" }],
};
const findPosi = (array, targetId, path = '') => {
    for (let i = 0; i < array.length; i++) {
        const item = array[i];
        if (item.id === targetId) {
            return path + i; // 返回当前节点的索引作为路径
        }
        if (item.daAssetApiParamList && item.daAssetApiParamList.length > 0) {
            // 递归查找子节点
            const childPath = `${path}${i}.daAssetApiParamList.`;
            const result = findPosi(item.daAssetApiParamList, targetId, childPath);
            if (result !== null) {
                return result; // 找到则返回路径
            }
        }
    }
    return null; // 没找到返回 null
}
// 获取YAPI配置
const getYApiConfig = (id) => {
    queryServiceForwarding(id).then((response) => {
        console.log("🚀 ~ queryServiceForwarding ~ response:", response)
        if (response.code == 200) {
            treeData1.value = response.content.fieldHerderList || [];
            treeData1.value.unshift({
                fieldName: "Authorization",
                fieldDescribes: `通过分配的账号密码作为参数调用${request.defaults.baseURL}/system/auth/getToken接口得到accessToken`,
            });
        }
    });
};
const baseUrl = import.meta.env.VITE_APP_BASE_API;
// 获取数据API配置
const getDataApi = async () => {
    getYApiConfig(props.form1?.daAssetApi.id);
};
// console.log("🚀 ~ getDataApi ~ props.form1?.daAssetApi.id:", props.form1?.daAssetApi.id)

// 组件挂载时获取数据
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

        // 有子节点，递归构建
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
        title: '提示',
        message: '接口调用成功',
        type: 'success',
        duration: 2000,
    });
};

const showErrorNotify = (msg) => {
    ElNotification({
        title: '提示',
        message: msg || '接口调用失败',
        type: 'error',
        duration: 2000,
    });
};

// 调用接口
const handleCall = () => {
    const isParamInvalid = (param) => {
        const hasChildren = Array.isArray(param.daAssetApiParamList) && param.daAssetApiParamList.length > 0;
        return !hasChildren && param.requestFlag === '0' &&
            (param.defaultValue === null || param.defaultValue === undefined || param.defaultValue === '' || isNaN(param.defaultValue));
    };
    const isJSON = (obj) => {
        return Object.prototype.toString.call(obj) === '[object Object]';
    }
    // 参数校验
    const isNull = inputList.value.some(param => {
        if (isParamInvalid(param)) {
            proxy.$message.warning(`输入参数‘${param.name}’不能为空`);
            return true;
        }
        return false;
    });
    if (isNull) return;

    // 构造请求体
    const data = {
        id: props.form1?.daAssetApi.id,
        queryParams: {
            params: buildParamsTree(inputList.value),
            fieldHerderList: headerList.value.map(item => ({
                name: item.name,
                defaultValue: item.defaultValue
            }))
        }
    };

    // 请求接口
    queryServiceForwarding(data).then((response) => {
        console.log("🚀 ~ queryServiceForwarding ~ response:", response);
        if (response.code == 200) {
            // proxy.$message.msgSuccess('接口调用成功');
            const dataList = response.data?.data || [];
            const columnList = dataList.length > 0 ? Object.keys(dataList[0]) : [];
            callData.dataList = dataList;
            callData.columnList = columnList;
            callData.dataTotal = response.data.total;
            apiExecuting.value = true;
        } else if (response && response.code == null) {
            // proxy.$message.msgSuccess('接口调用成功');
            htmlData.value = response;
            jsonFlag.value = isJSON(response);
            console.log("🚀 ~ queryServiceForwarding ~ response:", response)
            apiExecuting2.value = true;
        } else {
            // proxy.$message.error(response.msg || '接口调用失败');
        }
    });
};


// 处理API响应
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
<style lang="less" scoped>
.app-container {
    margin-top: -15px;
    min-height: 65vh;
    margin-left: 0px;
    background-color: var(--qt-surface-background);
    border-radius: 8px;
    // box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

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
        flex: 0 0 var(--qt-title-marker-width);
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        margin-right: var(--qt-title-marker-gap);
        border-radius: var(--qt-title-marker-radius);
        background-color: var(--qt-title-marker-color);
    }

    .header-text {
        display: flex;
        align-items: center;
        margin-bottom: 3px;
        margin: 10px 0;
    }

    .header-container {
        height: 36px;
        background-color: #f8f8f9;
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 5px -10px;
        margin: 10px 0;
        border-radius: var(--qt-radius-medium);
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    }

    .header-left {
        display: flex;
        align-items: center;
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

    .tableStyle {
        font-size: var(--qt-font-size-base);
        margin: 0px !important;

        ::v-deep {
            th.el-table__cell>.cell {
                padding: 0 5px !important;
                font-style: normal;
                text-transform: none;
                background-color: var(--qt-page-background);
                color: var(--qt-text-primary);
                white-space: nowrap;
            }

            .el-table__row {
                .el-table__cell {
                    padding: var(--qt-space-1) 0 !important;
                    transition: background-color var(--qt-motion-duration);

                    &:hover {
                        background-color: var(--qt-element-fixed-table-row-hover-background);
                    }
                }
            }

            .el-table__header-wrapper th {
                padding: var(--qt-space-1) 0;
            }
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
        border: 1px solid #ebeef5;
        border-radius: var(--qt-radius-medium);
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
