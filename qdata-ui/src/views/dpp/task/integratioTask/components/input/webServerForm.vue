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
  <el-dialog
    v-model="visibleDialog"
    :draggable="true"
    class="medium-dialog"
    :title="form.taskParams.typeName"
    :show-close="false"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <qt-steps :steps="stepsList" :active-step="currentStep" />

    <el-form
      ref="dpModelRefs"
      :rules="rules"
      :model="form"
      label-width="120px"
      @submit.prevent
      v-loading="loading"
    >
      <div v-if="currentStep === 0">
        <div>
          <el-form-item
            label="节点名称"
            prop="name"
            :validate-state="'success'"
          >
             <el-input v-model="form.name" placeholder="请输入节点名称" maxlength="50个字符" />
            <!--            <span class="msg">-->
            <!--              <el-icon><InfoFilled /></el-icon>-->
            <!--              任何有意义且能描述本节点的说明-->
            <!--            </span>-->
          </el-form-item>
        </div>
        <el-form-item label="类型" prop="taskParams.typeName">
          <el-input
            v-if="!info"
            v-model="form.taskParams.typeName"
            placeholder="请输入类型"
            disabled
          />
          <div v-else class="form-readonly">
            {{ form.taskParams.typeName }}
          </div>
        </el-form-item>
        <div class="hasMsg">
          <el-form-item label="API URL" prop="taskParams.apiUrl">
            <el-input
              v-model="form.taskParams.apiUrl"
              placeholder="请输入 WSDL URL"
              @change="handleWsdlUrlChange"
              @blur="handleParseWsdl"
            >
            </el-input>
            <span class="msg">
              输入 WSDL 地址后自动解析服务、端口、端点地址、请求接口和请求方式。
            </span>
          </el-form-item>
        </div>

        <el-form-item label="请求接口" prop="taskParams.operationName">
          <el-select
            v-model="form.taskParams.operationName"
            placeholder="请先解析 WSDL"
            filterable
            style="width: 100%"
            :disabled="operationOptions.length === 0"
            @change="handleOperationChange"
          >
            <el-option
              v-for="item in operationOptions"
              :key="item.name"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="请求方式" prop="taskParams.apiMethod">
          <el-select
            v-model="form.taskParams.apiMethod"
            placeholder="请选择请求方式"
            style="width: 100%"
            :disabled="!form.taskParams.operationName"
            @change="handleMethodChange"
          >
            <el-option
              v-for="item in methodOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              :disabled="!availableMethods.includes(item.value)"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="服务" v-if="form.taskParams.selectedPort">
          <el-input
            v-model="form.taskParams.serviceName"
            placeholder="-"
            disabled
          />
        </el-form-item>

        <el-form-item label="端口" v-if="form.taskParams.selectedPort">
          <el-input
            v-model="form.taskParams.selectedPort.portName"
            placeholder="-"
            disabled
          />
        </el-form-item>

        <el-form-item label="端点地址" v-if="form.taskParams.selectedPort">
          <el-input
            v-model="form.taskParams.selectedPort.endpoint"
            placeholder="-"
            disabled
          />
        </el-form-item>

        <el-form-item
          label="SOAP Action"
          v-if="form.taskParams.selectedOperation?.soapAction"
        >
          <el-input
            v-model="form.taskParams.selectedOperation.soapAction"
            disabled
          />
        </el-form-item>

        <el-form-item
          label="HTTP Location"
          v-if="form.taskParams.selectedOperation?.httpLocation"
        >
          <el-input
            v-model="form.taskParams.selectedOperation.httpLocation"
            disabled
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-if="!info"
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="256个字符"
            show-word-limit
            placeholder="请输入描述"
          />
          <div v-else class="form-readonly textarea">
            {{ form.description || "-" }}
          </div>
        </el-form-item>
      </div>

      <div class="inParams" v-if="currentStep === 1">
        <!-- <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button type="primary" icon="Plus" @click="handleInParamsAdd">
                添加参数
              </el-button>
            </el-col>
          </el-row>
        </div> -->
        <el-table
          stripe
          height="500px"
          :data="form.taskParams.inParams.urlParams"
          v-loading="loadingList"
        >
          <el-table-column
            label="参数字段"
            fixed="left"
            align="left"
            prop="name"
          />
          <el-table-column
            label="参数类型"
            align="left"
            prop="type"
            width="160"
          />
          <el-table-column
            label="参数值"
            fixed="left"
            align="left"
            prop="value"
          >
            <template #default="{ row }">
              <el-input
                show-word-limit
                v-model="row.value"
                placeholder="请输入参数值，支持 ${变量id}"
                :autosize="{ minRows: 1 }"
                resize="vertical"
              />
            </template>
          </el-table-column>
          <!-- <el-table-column label="操作" fixed="right" align="left" width="120">
            <template #default="{ $index }">
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleInParamsParam($index)"
              >
                删除
              </el-button>
            </template>
          </el-table-column> -->
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <div class="hasMsg">
          <div>
            <span class="field-config-tip">
              <!--              <el-icon><InfoFilled /></el-icon>输入参数来自 WSDL-->
              解析结果，可按实际调用需要填写参数值
            </span>
          </div>
        </div>
      </div>

      <div class="Header" v-if="currentStep === 2">
        <!--        <div class="justify-between mb15">-->
        <!--          <el-row :gutter="15" class="btn-style">-->
        <!--            <el-col :span="1.5">-->
        <!--              <el-button type="primary" icon="Plus" @click="handleHeaderAdd">-->
        <!--                添加Header头-->
        <!--              </el-button>-->
        <!--            </el-col>-->
        <!--          </el-row>-->
        <!--        </div>-->
        <el-table
          stripe
          height="500px"
          :data="form.taskParams.apiHeaders"
          v-loading="loadingList"
        >
          <el-table-column
            label="header"
            fixed="left"
            align="left"
            prop="name"
          />
          <el-table-column label="参数值" align="left" prop="value" />
          <!-- <el-table-column label="操作" fixed="right" align="left" width="120">
            <template #default="{ $index }">
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleRemoveHeader($index)"
              >
                删除
              </el-button>
            </template>
          </el-table-column> -->
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <div class="hasMsg">
          <div>
            <span class="field-config-tip">
              <!--              <el-icon><InfoFilled /></el-icon>Header来自 WSDL-->
              解析结果，仅支持自动回填
            </span>
          </div>
        </div>
      </div>

      <div class="output" v-loading="loadingList" v-if="currentStep === 3">
        <!-- <div class="justify-between mb15">
          <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
              <el-button type="primary" icon="Plus" @click="handleAddField"
                >添加字段</el-button
              >
              <el-button
                type="danger"
                icon="Delete"
                @click="handleDeleteField"
                :disabled="!multiple.length"
              >
                删除字段
              </el-button>
            </el-col>
          </el-row>
        </div> -->

        <el-table
          stripe
          height="500px"
          class="outParams"
          :data="form.taskParams.outParams"
          @selection-change="handleSelectionChange"
        >
          <!-- <el-table-column type="selection" width="55" /> -->
          <el-table-column label="序号" type="index" width="80" align="left" />
          <el-table-column
            label="字段名称"
            align="left"
            prop="name"
            width="180"
          />
          <el-table-column
            label="字段类型"
            align="left"
            prop="type"
            width="140"
          />
          <el-table-column
            label="字段格式"
            align="left"
            prop="format"
            width="150"
          >
            <template #default="scope">
              <el-form-item
                label-width="0px"
                :prop="'taskParams.outParams.' + scope.$index + '.format'"
              >
                <el-input
                  :disabled="scope.row.type !== 'DATE'"
                  v-model="scope.row.format"
                  placeholder="请输入字段格式"
                  style="width: 100%"
                />
              </el-form-item>
            </template>
          </el-table-column>
          <el-table-column label="缺省值" align="left" prop="defaultValue">
            <template #default="scope">
              <el-form-item
                label-width="0px"
                :prop="'taskParams.outParams.' + scope.$index + '.defaultValue'"
              >
                <el-input
                  v-model="scope.row.defaultValue"
                  placeholder="请输入值"
                  style="width: 100%"
                />
              </el-form-item>
            </template>
          </el-table-column>
          <!-- <el-table-column
            label="操作"
            align="center"
            fixed="right"
            width="120"
          >
            <template #default="scope">
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(scope.row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column> -->
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <div class="hasMsg">
          <div>
            <span class="field-config-tip">
              <!--              <el-icon><InfoFilled /></el-icon>输出字段来自 WSDL-->
              解析结果，可按实际调用需要填写缺省值
            </span>
          </div>
        </div>
      </div>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button type="primary" v-if="currentStep > 0" @click="handleMinus"
          >上一步</el-button
        >
        <el-button
          type="primary"
          v-if="currentStep < stepsList.length - 1"
          @click="handlePlus"
        >
          下一步
        </el-button>
        <el-button @click="closeDialog">关闭</el-button>
        <el-button
          type="primary"
          @click="saveData"
          v-if="!info"
          :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="WebServerForm">
import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
import { getDataByWsdl } from "@/api/dpp/webserver/webService.js";
import useUserStore from "@/store/system/user.js";
import { verifyEtlComponent } from "../../../../../../api/dpp/componentVerify/componentVerify.js";

const { proxy } = getCurrentInstance();
const userStore = useUserStore();

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
});
const emit = defineEmits(["update", "confirm"]);

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

const loading = ref(false);
const loadingList = ref(false);
const wsdlLoading = ref(false);
const dpModelRefs = ref();
const currentStep = ref(0);
const wsdlData = ref({ targetNamespace: "", services: [] });
const multiple = ref([]);

const stepsList = ref([
  { title: "基本属性" },
  { title: "输入参数" },
  { title: "Header" },
  { title: "输出字段" },
]);

const methodOptions = [
  { label: "SOAP 1.1", value: "soap11" },
  { label: "SOAP 1.2", value: "soap12" },
  { label: "HTTP GET", value: "httpGet" },
  { label: "HTTP POST", value: "httpPost" },
];

const headerNameOptions = [
  "Content-Type",
  "SOAPAction",
  "Authorization",
  "Connection",
  "Accept",
  "access_token",
];

const columntype = [
  { value: "STRING", label: "STRING" },
  { value: "INTEGER", label: "INTEGER" },
  { value: "LONG", label: "LONG" },
  { value: "DOUBLE", label: "DOUBLE" },
  { value: "DATE", label: "DATE" },
  { value: "TIMESTAMP", label: "TIMESTAMP" },
];

const defaultForm = () => ({
  name: "WebServer输入组件",
  description: "",
  taskParams: {
    typeName: "WebServer输入组件",
    apiUrl: "",
    apiMethod: "",
    operationName: "",
    targetNamespace: "",
    serviceName: "",
    selectedPort: null,
    selectedOperation: null,
    apiHeaders: [],
    inParams: {
      urlParams: [],
      type: 1,
      bodyParams: "",
    },
    outParams: [],
    wsdlData: null,
  },
});

const form = ref(defaultForm());

const rules = ref({
  name: [
    { required: true, message: "请输入节点名称", trigger: "blur" },
    { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'blur' }
  ],
  "taskParams.typeName": [
    { required: true, message: "请输入类型", trigger: "blur" },
  ],
  "taskParams.apiUrl": [
    { required: true, message: "请输入 WSDL URL", trigger: "blur" },
    { pattern: /^(?!\s+$)/, message: 'WSDL URL不能为空格', trigger: 'blur' }
  ],
  "taskParams.operationName": [
    { required: true, message: "请选择请求接口", trigger: "change" },
  ],
  "taskParams.apiMethod": [
    { required: true, message: "请选择请求方式", trigger: "change" },
  ],
});

const allOperationItems = computed(() => {
  const items = [];
  (wsdlData.value.services || []).forEach((service) => {
    (service.ports || []).forEach((port) => {
      (port.operations || []).forEach((operation) => {
        items.push({ service, port, operation });
      });
    });
  });
  return items;
});

const operationOptions = computed(() => {
  const map = new Map();
  allOperationItems.value.forEach((item) => {
    if (!map.has(item.operation.name)) {
      map.set(item.operation.name, { name: item.operation.name });
    }
  });
  return Array.from(map.values());
});

const availableMethods = computed(() => {
  if (!form.value.taskParams.operationName) return [];
  return allOperationItems.value
    .filter(
      (item) => item.operation.name === form.value.taskParams.operationName
    )
    .map((item) => item.port.bindingType)
    .filter(Boolean);
});

const handleMinus = () => {
  currentStep.value--;
};

const handlePlus = async () => {
  const valid = await dpModelRefs.value.validate();
  if (!valid) return;
  if (currentStep.value === 0 && !form.value.taskParams.selectedOperation) {
    proxy.$message.warning("请先解析 WSDL 并选择请求接口、请求方式");
    return;
  }
  currentStep.value++;
};

const handleWsdlUrlChange = () => {
  wsdlData.value = { targetNamespace: "", services: [] };
  Object.assign(form.value.taskParams, {
    operationName: "",
    apiMethod: "",
    targetNamespace: "",
    serviceName: "",
    selectedPort: null,
    selectedOperation: null,
    wsdlData: null,
    apiHeaders: [],
    inParams: { urlParams: [], type: 1, bodyParams: "" },
    outParams: [],
  });
};

const handleParseWsdl = async () => {
  if (!form.value.taskParams.apiUrl) {
    // proxy.$message.warning("请先填写 WSDL URL");
    return;
  }
  wsdlLoading.value = true;
  try {
    const response = await getDataByWsdl(form.value.taskParams.apiUrl);
    // 兼容两种返回格式：{code, data} 或 直接返回数据体
    const wsdlResult =
      (response.code === 200 ? response.data : response) || response;

    // 校验数据结构有效性
    if (wsdlResult && Array.isArray(wsdlResult.services)) {
      wsdlData.value = wsdlResult;
      form.value.taskParams.wsdlData = wsdlResult;
      form.value.taskParams.targetNamespace = wsdlResult.targetNamespace || "";
      proxy.$message.success("WSDL解析成功");
    } else {
      proxy.$message.error(response.msg || "WSDL解析失败，返回数据格式无效");
    }
  } catch (error) {
    console.error("解析WSDL异常：", error);
    // proxy.$message.error("WSDL解析失败");
  } finally {
    wsdlLoading.value = false;
  }
};

const handleOperationChange = () => {
  form.value.taskParams.apiMethod = "";
  applySelectedOperation();
};

const handleMethodChange = () => {
  applySelectedOperation();
};

const applySelectedOperation = () => {
  const item = allOperationItems.value.find(
    (candidate) =>
      candidate.operation.name === form.value.taskParams.operationName &&
      candidate.port.bindingType === form.value.taskParams.apiMethod
  );
  if (!item) {
    form.value.taskParams.selectedPort = null;
    form.value.taskParams.selectedOperation = null;
    return;
  }

  form.value.taskParams.serviceName = item.service.serviceName;
  form.value.taskParams.selectedPort = deepCopy(item.port);
  form.value.taskParams.selectedOperation = deepCopy(item.operation);
  syncOperationParams(item.operation);
  syncHeaders(item.port.bindingType, item.operation);
};

const syncOperationParams = (operation) => {
  form.value.taskParams.inParams = {
    urlParams: (operation.inputParams || [])
      .filter((item) => item.name)
      .map((item) => ({
        name: item.name,
        type: item.type || "STRING",
        minOccurs: item.minOccurs,
        value: "",
      })),
    type: 1,
    bodyParams: "",
  };

  form.value.taskParams.outParams = (operation.outputParams || [])
    .map((item) => ({
      name: item.name || "responseBody",
      type: toSparkType(item.type),
      rawType: item.type,
      minOccurs: item.minOccurs,
      defaultValue: null,
      source: form.value.name,
      format: "-",
    }))
    .filter((item) => item.name);
};

const syncHeaders = (method, operation) => {
  if (method === "soap11") {
    form.value.taskParams.apiHeaders = [
      { name: "Content-Type", value: "text/xml; charset=utf-8" },
      {
        name: "SOAPAction",
        value: operation.soapAction ? `"${operation.soapAction}"` : "",
      },
    ];
  } else if (method === "soap12") {
    const action = operation.soapAction
      ? `; action="${operation.soapAction}"`
      : "";
    form.value.taskParams.apiHeaders = [
      {
        name: "Content-Type",
        value: `application/soap+xml; charset=utf-8${action}`,
      },
    ];
  } else if (method === "httpPost") {
    form.value.taskParams.apiHeaders = [
      { name: "Content-Type", value: "application/x-www-form-urlencoded" },
      { name: "Accept", value: "*/*" },
    ];
  } else {
    form.value.taskParams.apiHeaders = [{ name: "Accept", value: "*/*" }];
  }
};

const toSparkType = (wsdlType) => {
  const type = String(wsdlType || "").toLowerCase();
  if (type.includes("int")) return "INTEGER";
  if (type.includes("long")) return "LONG";
  if (
    type.includes("double") ||
    type.includes("decimal") ||
    type.includes("float")
  )
    return "DOUBLE";
  if (type.includes("date")) return "DATE";
  return "STRING";
};

const handleInParamsAdd = () => {
  const emptyParam = form.value.taskParams.inParams.urlParams.find(
    (item) => !item.name || item.name.trim() === ""
  );
  if (emptyParam) {
    proxy.$message.warning("添加失败，请先填写完整已有的参数字段");
    return;
  }
  form.value.taskParams.inParams.urlParams.push({
    name: "",
    type: "STRING",
    value: "",
  });
};

const handleInParamsParam = (index) => {
  form.value.taskParams.inParams.urlParams.splice(index, 1);
};

const handleHeaderAdd = () => {
  const emptyHeader = form.value.taskParams.apiHeaders.find(
    (item) => !item.name || item.name.trim() === ""
  );
  if (emptyHeader) {
    proxy.$message.warning("添加失败，请先填写完整已有的 Header");
    return;
  }
  const names = form.value.taskParams.apiHeaders.map((item) =>
    item.name.trim().toLowerCase()
  );
  if (new Set(names).size !== names.length) {
    proxy.$message.warning("添加失败，Header 名称不能重复");
    return;
  }
  form.value.taskParams.apiHeaders.push({ name: "", value: "" });
};

const handleRemoveHeader = (index) => {
  form.value.taskParams.apiHeaders.splice(index, 1);
};

const handleSelectionChange = (selection) => {
  multiple.value = selection;
};

const handleAddField = () => {
  const lastEmpty = form.value.taskParams.outParams.find((item) => !item.name);
  if (lastEmpty) {
    proxy.$message.warning("添加失败，请先填写当前字段名称");
    return;
  }
  form.value.taskParams.outParams.push({
    name: null,
    type: "STRING",
    defaultValue: null,
    source: form.value.name,
    format: "-",
  });
};

const handleDeleteField = () => {
  multiple.value.forEach((item) => handleDelete(item));
};

function handleDelete(row) {
  const index = form.value.taskParams.outParams.findIndex(
    (item) => item.name === row.name
  );
  if (index !== -1) {
    form.value.taskParams.outParams.splice(index, 1);
  }
}

function validateUniqueAndNotEmptyName(list, label) {
  if (!list || list.length === 0) return true;
  const names = list.map((item) => (item.name || "").trim());
  if (names.some((name) => !name)) {
    proxy.$message.warning(`校验未通过，${label}名称不能为空`);
    return false;
  }
  if (new Set(names).size !== names.length) {
    proxy.$message.warning(`校验未通过，${label}名称不能重复`);
    return false;
  }
  return true;
}

const scrollToFirstError = () => {
  nextTick(() => {
    const firstError = document.querySelector(".el-form-item__error");
    if (firstError) {
      firstError.scrollIntoView({ behavior: "smooth", block: "center" });
    }
  });
};

const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    if (
      !validateUniqueAndNotEmptyName(form.value.taskParams.apiHeaders, "Header")
    )
      return;
    if (
      !validateUniqueAndNotEmptyName(
        form.value.taskParams.inParams.urlParams,
        "参数字段"
      )
    )
      return;
    if (
      !validateUniqueAndNotEmptyName(
        form.value.taskParams.outParams,
        "输出字段"
      )
    )
      return;

    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode || "133545087166112",
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }

    form.value.taskParams = {
      ...form.value.taskParams,
      tableFields: form.value.taskParams.outParams.map((item) => ({
        ...item,
        columnName: item.name,
        columnType: item.type,
        code: form.value.code,
      })),
    };
    emit("confirm", form.value);
  } catch (error) {
    scrollToFirstError();
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  form.value = defaultForm();
  wsdlData.value = { targetNamespace: "", services: [] };
  currentStep.value = 0;
};

const closeDialog = () => {
  off();
  emit("update", false);
};

function deepCopy(data) {
  if (data === undefined || data === null) return data;
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return data;
  }
}

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      // 仅在弹窗打开时，用传入的 currentNode 初始化表单
      form.value = {
        ...defaultForm(),
        ...deepCopy(props.currentNode.data),
        taskParams: {
          ...defaultForm().taskParams,
          ...(deepCopy(props.currentNode.data?.taskParams) || {}),
        },
      };
      wsdlData.value = form.value.taskParams.wsdlData || {
        targetNamespace: "",
        services: [],
      };
    } else {
      // 弹窗关闭时重置表单
      off();
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}

.inparams-desc {
  line-height: 2;
  color: var(--qt-text-regular);
  font-size: var(--qt-font-size-base);

  :deep(.el-switch__core) {
    height: 25px;
    line-height: 25px;
    border-radius: 100px;
  }

  .inparams-tip {
  }
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  font-weight: var(--qt-font-weight-regular);
}
.outParams {
  :deep(.el-form-item) {
    margin-top: var(--qt-space-4);
  }
}
//消除表格底部横线
:deep(.el-table) {
  --el-table-border-color: transparent;
}
</style>
