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
  <div v-loading="loading" class="api-parameter-container">
    <div v-if="apiDetail" class="basic-info-section">
      <div class="clearfix mb15">
        <div class="bar-test">
          <div class="header-left">
            <div class="blue-bar"></div>
            基本信息
          </div>
          <el-button
            size="mini"
            type="primary"
            :loading="callData.loading"
            @click="handleCall"
          >
            接口调用
          </el-button>
        </div>
      </div>
      <qt-descriptions
        :column="2"
        :data="infoData"
        :items="infoItems"
        :border="true"
      />
    </div>
    <el-form
      :model="form2"
      label-width="100px"
      label="字段列表："
      v-if="apiDetail"
    >
      <template v-if="form2.apiServiceType != 3">
        <div class="clearfix mb15 mt15">
          <div class="header-left">
            <div class="blue-bar"></div>
            请求参数
          </div>
        </div>

        <el-table
          :data="displayReqParams"
          max-height="250"
          stripe
          class="tableStyle"
        >
          <el-table-column label="序号" width="80" align="center">
            <template #default="scope">
              <span>{{ scope.$index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column
            prop="paramName"
            label="参数名称"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          />
          <el-table-column
            prop="nullable"
            label="是否允许为空"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              <el-checkbox
                disabled
                v-model="scope.row.nullable"
                true-label="1"
                false-label="0"
              />
            </template>
          </el-table-column>
          <el-table-column prop="paramComment" label="描述" align="center">
            <template #default="scope">
              {{ scope.row.paramComment || "-" }}
            </template>
          </el-table-column>
          <el-table-column prop="paramType" label="参数类型" align="center">
            <template #default="scope">
              <qt-dict-tag
                :options="paramTypeOptions"
                :value="scope.row.paramType"
              />
            </template>
          </el-table-column>
          <el-table-column
            prop="exampleValue"
            label="示例值"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.exampleValue || "-" }}
            </template>
          </el-table-column>
          <el-table-column
            prop="defaultValue"
            label="默认值"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.defaultValue || "-" }}
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img
                src="@/assets/common/images/empty-state/empty-nodata.png"
                alt=""
              />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <div class="clearfix mb15 mt15">
          <div class="header-left">
            <div class="blue-bar"></div>
            返回字段
          </div>
        </div>
        <el-table :data="displayResParams" stripe class="tableStyle">
          <el-table-column label="序号" width="80" align="center">
            <template #default="scope">
              <span>{{ scope.$index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column
            prop="fieldName"
            label="中文名称"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          />
          <el-table-column
            prop="fieldComment"
            label="描述"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.fieldComment || "-" }}
            </template>
          </el-table-column>
          <el-table-column
            prop="dataType"
            label="数据类型"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.dataType || "-" }}
            </template>
          </el-table-column>
          <el-table-column
            prop="exampleValue"
            label="示例值"
            align="center"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">
              {{ scope.row.exampleValue || "-" }}
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img
                src="@/assets/common/images/empty-state/empty-nodata.png"
                alt=""
              />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>

        <!-- 新增：返回数据区块 -->
        <div class="clearfix mb15 mt15">
          <div class="header-left">
            <div class="blue-bar"></div>
            返回数据
          </div>
        </div>
        <el-row>
          <el-col :span="24">
            <div v-if="apiExecuting">
              <el-table
                :data="pagedCallDataList"
                stripe
                border
                max-height="250"
                class="tableStyle"
              >
                <el-table-column label="序号" width="80" align="center">
                  <template #default="scope">
                    <span>{{ scope.$index + 1 }}</span>
                  </template>
                </el-table-column>
                <template v-for="column in callData.columnList" :key="column">
                  <el-table-column
                    :prop="column"
                    :label="column"
                    align="center"
                    min-width="180"
                    :show-overflow-tooltip="{ effect: 'light' }"
                  />
                </template>
                <template #empty>
                  <div class="emptyBg">
                    <img
                      src="@/assets/common/images/empty-state/empty-nodata.png"
                      alt=""
                    />
                    <p>暂无记录</p>
                  </div>
                </template>
              </el-table>
              <div
                style="
                  display: flex;
                  justify-content: flex-end;
                  margin-top: var(--qt-space-5);
                "
                v-if="callData.dataTotal > 0"
              >
                <el-pagination
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  v-model:current-page="callData.pageNum"
                  v-model:page-size="callData.pageSize"
                  :total="callData.dataTotal"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
            <div v-else class="no-data">暂无数据</div>
          </el-col>
        </el-row>
      </template>

      <template v-if="form2.apiServiceType == 3">
        <div class="clearfix mb15">
          <div class="header-left">
            <div class="blue-bar"></div>
            请求数据
          </div>
        </div>
        <el-form :model="displayReqParams" ref="inputForm" label-width="0">
          <el-row>
            <el-col :span="24">
              <el-table
                :data="displayReqParams"
                class="tableStyle"
                row-key="id"
                stripe
                default-expand-all
                :tree-props="{
                  children: 'daAssetApiParamList',
                  hasChildren: 'hasChildren',
                }"
              >
                <el-table-column
                  label="序号"
                  width="80"
                  align="center"
                  fixed="left"
                >
                  <template #default="{ $index }">
                    {{ $index + 1 }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="参数名称"
                  fixed="left"
                  align="center"
                  prop="name"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.name || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="描述"
                  fixed="left"
                  align="center"
                  prop="remark"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.remark || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="是否为空"
                  width="100"
                  fixed="left"
                  align="center"
                  prop="requestFlag"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    <el-form-item>
                      <el-checkbox
                        v-model="row.requestFlag"
                        disabled
                        :true-label="'1'"
                        :false-label="'0'"
                      >
                      </el-checkbox>
                    </el-form-item>
                  </template>
                </el-table-column>

                <el-table-column
                  label="参数类型"
                  fixed="left"
                  align="center"
                  prop="columnType"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.columnType || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="示例值"
                  fixed="left"
                  align="center"
                  prop="exampleValue"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row.exampleValue || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="默认值"
                  fixed="left"
                  align="center"
                  prop="defaultValue"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row.defaultValue || "" }}
                  </template>
                </el-table-column>
                <template #empty>
                  <div class="emptyBg">
                    <img
                      src="@/assets/common/images/empty-state/empty-nodata.png"
                      alt=""
                    />
                    <p>暂无记录</p>
                  </div>
                </template>
              </el-table>
            </el-col>
          </el-row>
        </el-form>
        <div class="clearfix mb15">
          <div class="header-left">
            <div class="blue-bar"></div>
            返回参数
          </div>
        </div>
        <el-form :model="displayResParams" ref="inputForm" label-width="0">
          <el-row>
            <el-col :span="24">
              <el-table
                :data="displayResParams"
                class="tableStyle"
                row-key="id"
                stripe
                default-expand-all
                :tree-props="{
                  children: 'daAssetApiParamList',
                  hasChildren: 'hasChildren',
                }"
              >
                <el-table-column
                  label="序号"
                  width="80"
                  align="center"
                  fixed="left"
                >
                  <template #default="{ $index }">
                    {{ $index + 1 }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="参数名称"
                  fixed="left"
                  align="center"
                  prop="name"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.name || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="描述"
                  fixed="left"
                  align="center"
                  prop="remark"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.remark || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="参数类型"
                  fixed="left"
                  align="center"
                  prop="columnType"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row?.columnType || "" }}
                  </template>
                </el-table-column>

                <el-table-column
                  label="示例值"
                  fixed="left"
                  align="center"
                  prop="exampleValue"
                  :show-overflow-tooltip="{ effect: 'light' }"
                >
                  <template #default="{ row }">
                    {{ row.exampleValue || "" }}
                  </template>
                </el-table-column>
                <template #empty>
                  <div class="emptyBg">
                    <img
                      src="@/assets/common/images/empty-state/empty-nodata.png"
                      alt=""
                    />
                    <p>暂无记录</p>
                  </div>
                </template>
              </el-table>
            </el-col>
          </el-row>
        </el-form>

        <!-- 新增：返回数据区块 -->
        <div class="clearfix mb15">
          <div class="header-left">
            <div class="blue-bar"></div>
            返回数据
          </div>
        </div>
        <el-row>
          <el-col :span="24">
            <div v-if="apiExecuting">
              <el-table
                :data="pagedCallDataList"
                stripe
                border
                max-height="250"
                class="tableStyle"
              >
                <el-table-column label="序号" width="80" align="center">
                  <template #default="scope">
                    <span>{{ scope.$index + 1 }}</span>
                  </template>
                </el-table-column>
                <template v-for="column in callData.columnList" :key="column">
                  <el-table-column
                    :prop="column"
                    :label="column"
                    align="center"
                    min-width="180"
                    :show-overflow-tooltip="{ effect: 'light' }"
                  />
                </template>
                <template #empty>
                  <div class="emptyBg">
                    <img
                      src="@/assets/common/images/empty-state/empty-nodata.png"
                      alt=""
                    />
                    <p>暂无记录</p>
                  </div>
                </template>
              </el-table>
              <div
                style="
                  display: flex;
                  justify-content: flex-end;
                  margin-top: var(--qt-space-5);
                "
                v-if="callData.dataTotal > 0"
              >
                <el-pagination
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  v-model:current-page="callData.pageNum"
                  v-model:page-size="callData.pageSize"
                  :total="callData.dataTotal"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
            <div v-else class="no-data">暂无数据</div>
          </el-col>
        </el-row>
      </template>
    </el-form>
    <!--    <el-empty v-else description="暂无API数据" />-->
    <div class="empty" v-else>
      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
      <p>暂无记录</p>
    </div>
  </div>
</template>

<script setup name="ApiParameter">
import { computed, ref, reactive, watch, getCurrentInstance } from "vue";
import {
  getDsApi,
  queryServiceForwarding,
  serviceTesting,
} from "@/api/ds/api/api.js";
import QtDescriptions from "@/components/QtDescriptions/index.vue";
const props = defineProps({
  form1: {
    type: Object,
    default: () => ({}),
  },
});

const { proxy } = getCurrentInstance();
const {
  ds_api_param_type,
  ds_api_bas_info_api_method_type,
  ds_api_bas_info_res_data_type,
} = proxy.useDict(
  "ds_api_param_type",
  "ds_api_bas_info_api_method_type",
  "ds_api_bas_info_res_data_type"
);

const paramTypeOptions = computed(() => ds_api_param_type?.value || []);
const loading = ref(false);
const apiDetail = ref(null);
const FRONTEND_PAGE_FETCH_SIZE = 10000;
// 新增：是否执行过接口调用
const apiExecuting = ref(false);

const infoItems = computed(() => {
  const base = [
    {
      label: "服务名称",
      key: "name",
    },
    {
      label: "请求方式",
      key: "reqMethod",
      dictOptions: ds_api_bas_info_api_method_type.value,
    },
    {
      label: "返回结果类型",
      key: "resDataType",
      dictOptions: ds_api_bas_info_res_data_type.value,
    },
    {
      label: "接口路径",
      formatter: () =>
        apiDetail.value?.apiVersion && apiDetail.value?.apiUrl
          ? `/services/${apiDetail.value.apiVersion}${apiDetail.value.apiUrl}`
          : "-",
    },
  ];
  if ((apiDetail.value?.apiServiceType || "") === "3") {
    return [...base, { label: "转发类型", key: "transmitType" }];
  }
  return base;
});
const infoData = computed(() => apiDetail.value || {});
const form2 = reactive({
  apiServiceType: "",
  configType: "",
  executeConfig: null,
  reqParams: [],
  resParams: [],
  headerJson: [],
});
const displayReqParams = ref([]);
const displayResParams = ref([]);
const displayHeaderJson = ref([]);
const callData = reactive({
  rawDataList: [],
  columnList: [],
  pageNum: 1,
  pageSize: 10,
  dataTotal: 0,
  loading: false,
});

function resetCallData() {
  callData.rawDataList = [];
  callData.columnList = [];
  callData.pageNum = 1;
  callData.pageSize = 10;
  callData.dataTotal = 0;
  apiExecuting.value = false;
}

function safeParse(str, defaultVal) {
  if (!str) return defaultVal;
  try {
    return typeof str === "string"
      ? JSON.parse(str)
      : cloneData(str, defaultVal);
  } catch (e) {
    console.warn("JSON 解析失败，返回原值：", str, e);
    return cloneData(str, defaultVal);
  }
}

function cloneData(data, defaultVal) {
  if (data === undefined || data === null || data === "") {
    return defaultVal;
  }
  return JSON.parse(JSON.stringify(data));
}

function createParamSnapshot() {
  return {
    reqParams: cloneData(
      Array.isArray(form2.reqParams) ? form2.reqParams : [],
      []
    ),
    resParams: cloneData(
      Array.isArray(form2.resParams) ? form2.resParams : [],
      []
    ),
    headerJson: cloneData(
      Array.isArray(form2.headerJson) ? form2.headerJson : [],
      []
    ),
    displayReqParams: cloneData(displayReqParams.value, []),
    displayResParams: cloneData(displayResParams.value, []),
    displayHeaderJson: cloneData(displayHeaderJson.value, []),
  };
}

function restoreParamSnapshot(snapshot) {
  if (!snapshot) {
    return;
  }
  if (
    (!Array.isArray(form2.reqParams) || form2.reqParams.length === 0) &&
    snapshot.reqParams.length > 0
  ) {
    form2.reqParams = cloneData(snapshot.reqParams, []);
  }
  if (
    (!Array.isArray(form2.resParams) || form2.resParams.length === 0) &&
    snapshot.resParams.length > 0
  ) {
    form2.resParams = cloneData(snapshot.resParams, []);
  }
  if (
    (!Array.isArray(form2.headerJson) || form2.headerJson.length === 0) &&
    snapshot.headerJson.length > 0
  ) {
    form2.headerJson = cloneData(snapshot.headerJson, []);
  }
  if (
    (!Array.isArray(displayReqParams.value) ||
      displayReqParams.value.length === 0) &&
    snapshot.displayReqParams.length > 0
  ) {
    displayReqParams.value = cloneData(snapshot.displayReqParams, []);
  }
  if (
    (!Array.isArray(displayResParams.value) ||
      displayResParams.value.length === 0) &&
    snapshot.displayResParams.length > 0
  ) {
    displayResParams.value = cloneData(snapshot.displayResParams, []);
  }
  if (
    (!Array.isArray(displayHeaderJson.value) ||
      displayHeaderJson.value.length === 0) &&
    snapshot.displayHeaderJson.length > 0
  ) {
    displayHeaderJson.value = cloneData(snapshot.displayHeaderJson, []);
  }
}

// 前端切片分页（只切rawDataList，不请求接口）
const pagedCallDataList = computed(() => {
  const start = (callData.pageNum - 1) * callData.pageSize;
  return callData.rawDataList.slice(start, start + callData.pageSize);
});

async function fetchApiDetail() {
  const relatedApi = props.form1?.relatedApi;
  resetCallData();
  if (!relatedApi) {
    apiDetail.value = null;
    return;
  }
  loading.value = true;
  try {
    const response = await getDsApi(relatedApi);
    const detail = cloneData(response.data, {});
    apiDetail.value = detail;

    if (detail.apiServiceType == 3) {
      form2.apiServiceType = detail.apiServiceType;
      form2.executeConfig = safeParse(detail.configJson, null);
      form2.resParams = safeParse(detail.resParams, []);
      form2.reqParams = safeParse(detail.reqParams, []);
      form2.headerJson = safeParse(detail.headerJson, []);
    } else {
      form2.apiServiceType = detail.apiServiceType;
      form2.executeConfig = safeParse(detail.configJson, null);
      form2.configType = detail.configType;
      form2.resParams = safeParse(detail.resParams, []);
      form2.reqParams = safeParse(detail.reqParams, []);
      form2.headerJson = safeParse(detail.headerJson, []);
    }
    displayReqParams.value = cloneData(form2.reqParams, []);
    displayResParams.value = cloneData(form2.resParams, []);
    displayHeaderJson.value = cloneData(form2.headerJson, []);
  } catch (error) {
    console.error("获取API详情失败:", error);
    apiDetail.value = null;
  } finally {
    loading.value = false;
  }
}

function normalizeResultRows(data) {
  if (Array.isArray(data)) {
    return data;
  }
  if (Array.isArray(data?.data)) {
    return data.data;
  }
  if (Array.isArray(data?.data?.data)) {
    return data.data.data;
  }
  if (Array.isArray(data?.rows)) {
    return data.rows;
  }
  if (Array.isArray(data?.records)) {
    return data.records;
  }
  if (Array.isArray(data?.list)) {
    return data.list;
  }
  if (data && typeof data === "object") {
    return [data];
  }
  return data === undefined || data === null ? [] : [{ value: data }];
}

function buildTestParams() {
  const params = cloneData(apiDetail.value, {});
  const reqParams = cloneData(
    Array.isArray(form2.reqParams) ? form2.reqParams : [],
    []
  );
  const resParams = cloneData(
    Array.isArray(form2.resParams) ? form2.resParams : [],
    []
  );
  // 后端一次性拉取全部数据，固定大分页，前端自己切片
  const queryParams = {
    pageNum: 1,
    pageSize: FRONTEND_PAGE_FETCH_SIZE,
  };

  for (const param of reqParams) {
    const name = param.paramName || param.name;
    if (!name) {
      continue;
    }
    const value = param.paramValue ?? param.defaultValue ?? param.exampleValue;
    const nullable = param.nullable ?? param.requestFlag;
    if (
      (nullable === "0" || nullable === 0) &&
      (value === undefined || value === null || value === "")
    ) {
      proxy.$message.warning(`输入参数“${name}”不能为空`);
      return null;
    }
    queryParams[name] =
      param.paramType == 2 &&
      value !== "" &&
      value !== undefined &&
      value !== null
        ? Number(value)
        : value;
  }

  params.params = queryParams;
  params.executeConfig = form2.executeConfig;
  params.reqParamsList = reqParams;
  params.resParamsList = resParams;
  delete params.reqParams;
  delete params.resParams;
  delete params.createTime;
  delete params.updateTime;
  return params;
}

function buildParamsTree(paramList) {
  const result = {};

  paramList.forEach((param) => {
    const name = param.paramName || param.name;
    if (!name) {
      return;
    }
    const children = Array.isArray(param.daAssetApiParamList)
      ? param.daAssetApiParamList
      : [];
    const value = param.paramValue ?? param.defaultValue ?? param.exampleValue;
    result[name] = children.length > 0 ? buildParamsTree(children) : value;
  });

  return result;
}

function buildForwardingParams() {
  const reqParams = cloneData(
    Array.isArray(form2.reqParams) ? form2.reqParams : [],
    []
  );
  const headerJson = cloneData(
    Array.isArray(form2.headerJson) ? form2.headerJson : [],
    []
  );
  const requestParams = buildParamsTree(reqParams);

  for (const param of reqParams) {
    const name = param.paramName || param.name;
    if (!name) {
      continue;
    }
    const value = param.paramValue ?? param.defaultValue ?? param.exampleValue;
    const nullable = param.nullable ?? param.requestFlag;
    if (
      (nullable === "0" || nullable === 0) &&
      (value === undefined || value === null || value === "")
    ) {
      proxy.$message.warning(`输入参数“${name}”不能为空`);
      return null;
    }
  }

  const params = {
    ...cloneData(apiDetail.value, {}),
    headerJson: JSON.stringify(headerJson),
    transmitType: apiDetail.value?.transmitType,
    apiId: apiDetail.value?.apiId,
    queryParams: {
      params: {
        ...requestParams,
        // 固定一次性拉满，前端分页
        pageNum: 1,
        pageSize: FRONTEND_PAGE_FETCH_SIZE,
      },
      fieldHerderList: headerJson.map((item) => ({
        name: item.name || item.paramName,
        defaultValue: item.defaultValue ?? item.paramValue ?? item.exampleValue,
      })),
    },
  };
  delete params.reqParams;
  delete params.resParams;
  delete params.createTime;
  delete params.updateTime;
  return params;
}

function buildCallParams() {
  return form2.apiServiceType == 3
    ? buildForwardingParams()
    : buildTestParams();
}

function getCallResponseData(response) {
  return response?.code === 200 ? response.data : response;
}

async function runCall({ resetPage = false, showSuccess = true } = {}) {
  if (!apiDetail.value) {
    proxy.$message.warning("暂无API数据");
    return;
  }
  if (resetPage) {
    callData.pageNum = 1;
  }

  const paramSnapshot = createParamSnapshot();
  const params = buildCallParams();
  if (!params) {
    restoreParamSnapshot(paramSnapshot);
    return;
  }

  try {
    callData.loading = true;
    callData.rawDataList = [];
    callData.columnList = [];
    callData.dataTotal = 0;
    const response =
      form2.apiServiceType == 3
        ? await queryServiceForwarding(params)
        : await serviceTesting(params);
    if (response?.code && response.code !== 200) {
      proxy.$message.warning(response.msg || "接口调用失败");
      return;
    }

    const rows = normalizeResultRows(getCallResponseData(response));
    callData.rawDataList = rows;
    callData.columnList = rows.length > 0 ? Object.keys(rows[0]) : [];
    callData.dataTotal = rows.length;
    // 标记已执行调用，展示返回数据区域
    apiExecuting.value = true;
    if (showSuccess) {
      proxy.$message.success("接口调用成功");
    }
  } catch (error) {
    console.error("接口调用失败:", error);
    proxy.$message.error("接口调用失败");
  } finally {
    restoreParamSnapshot(paramSnapshot);
    callData.loading = false;
  }
}

// 点击调用按钮，直接执行，不再弹窗
async function handleCall() {
  await runCall({ resetPage: true });
}

// 分页切换仅修改页码/每页条数，不请求后端
function handleSizeChange(val) {
  callData.pageSize = val;
  callData.pageNum = 1;
}
function handleCurrentChange(val) {
  callData.pageNum = val;
}

watch(
  () => props.form1?.relatedApi,
  () => {
    fetchApiDetail();
  },
  { immediate: true }
);
</script>

<style scoped lang="scss">
.api-parameter-container {
  padding: 0;
}

.blue-bar {
  flex: 0 0 var(--qt-title-marker-width);
  width: var(--qt-title-marker-width);
  height: var(--qt-title-marker-height);
  margin-right: var(--qt-title-marker-gap);
  border-radius: var(--qt-title-marker-radius);
  background-color: var(--qt-title-marker-color);
}

.bar-test {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  font-size: 16px;
  line-height: 24px;
  font-style: normal;
}

// 新增参考组件table样式
.tableStyle {
  font-size: var(--qt-font-size-base);
  margin: 0px !important;

  ::v-deep {
    th.el-table__cell > .cell {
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
  /*增加外边距，留出阴影渲染空间 */
  margin: 0px 0px 10px 0px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
.empty {
  display: flex;
  align-content: center;
  flex-direction: column;
  align-items: center;

  img {
    width: 200px;
    margin-top: 60px;
  }
  p {
    font-size: var(--qt-font-size-base);
    color: var(--qt-text-secondary, #909399);
  }
}

.emptyBg {
  padding: var(--qt-space-5) 0;
  img {
    width: 120px;
  }
  p {
    color: var(--qt-text-secondary);
    margin-top: var(--qt-space-2);
  }
}
</style>
