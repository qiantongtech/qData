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
  <!-- 新增或修改数据资产地图任务对话框 -->
  <el-dialog
    :title="title"
    v-model="visibleDialog"
    class="medium-dialog"
    draggable
    destroy-on-close
  >
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      label-width="110px"
      @submit.prevent
      class="column-form"
    >
      <el-form-item label="资产类型" prop="type">
        <el-select
          v-model="form.type"
          placeholder="请输入类型"
          filterable
          style="width: 100%"
          :disabled="!props.isRegister"
        >
          <el-option
            v-for="dict in da_asset_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <component
        :is="currentFormComponent"
        v-model:form="form"
        ref="ApiConfigRef"
        v-if="form.createType == '2'"
        :isRegister="props.isRegister"
        :type="props.type"
      />
      <template>
        <qt-form-item
          label="资产状态"
          prop="status"
          :rules="[
            {
              required: true,
              message: '请选择资产状态',
              trigger: 'change',
            },
          ]"
          :tip="{
            content: `未发布：仅在开发或测试环境中使用，不可被下游调用<br/>已发布：已在生产环境上线，可供其他系统或用户访问`,
            custom: true,
          }"
        >
          <el-radio-group v-model="form.status">
            <el-radio value="1">未发布</el-radio>
            <el-radio value="2">已发布</el-radio>
          </el-radio-group>
        </qt-form-item>
        <el-form-item
          v-if="!props.isRegister"
          label="创建类型"
          prop="status"
          :rules="[
            {
              required: true,
              message: '请选择创建类型',
              trigger: 'change',
            },
          ]"
          :tip="{
            content: `注册资产：正式纳入资产管理，支持后续治理、质量监控、权限控制<br/>暂不注册资产：仅记录信息，不参与后续流程，适用于临时测试或非核心资产【不确定】`,
            custom: true,
          }"
        >
          <el-radio-group
            v-model="form.createType"
            :disabled="form.id"
            @change="handleCreateChange"
          >
            <el-radio value="1">暂不注册资产</el-radio>
            <el-radio value="2">注册资产</el-radio>
          </el-radio-group>
        </el-form-item>

        <template
          v-if="
            form.type == '111' &&
            (form.id != undefined || form.createType == '2')
          "
        >
          <el-form-item
            label="服务类型"
            prop="daAssetGis.type"
            :rules="[
              { required: true, message: '请输入服务类型', trigger: 'blur' },
            ]"
          >
            <el-select
              v-model="form.daAssetGis.type"
              placeholder="请选择参数类型"
            >
              <el-option
                v-for="dict in da_asset_gis_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            label="服务地址"
            prop="daAssetGis.url"
            :rules="[
              { required: true, message: '请输入服务地址', trigger: 'blur' },
            ]"
          >
            <el-input
              v-model="form.daAssetGis.url"
              placeholder="请输入服务地址"
            />
          </el-form-item>
          <el-form-item
            label="请求类型"
            prop="daAssetGis.type"
            :rules="[
              { required: true, message: '请选择请求类型', trigger: 'blur' },
            ]"
          >
            <el-select
              v-model="form.daAssetGis.httpMethod"
              placeholder="请选择请求类型"
            >
              <el-option
                v-for="dict in da_asset_api_method"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </template>

        <template
          v-if="
            form.type == '111' &&
            (form.id != undefined || form.createType == '2')
          "
        >
          <el-form-item
            label="文件类型"
            prop="daAssetGeo.fileType"
            :rules="[
              { required: true, message: '请输入文件类型', trigger: 'blur' },
            ]"
          >
            <el-select
              v-model="form.daAssetGeo.fileType"
              placeholder="请选择参数类型"
            >
              <el-option
                v-for="dict in da_asset_geo_file_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            label="上传文件"
            prop="daAssetGeo.fileUrl"
            :rules="[
              { required: true, message: '请上传文件', trigger: 'fileUrl' },
            ]"
          >
            <qt-file-upload-button
              :limit="1"
              v-model="form.daAssetGeo.fileUrl"
              :dragFlag="false"
              :fileType="['geojson']"
              :fileSize="50"
              :isShowTip="false"
              v-model:fileSize="form.fileSize"
              v-model:fileExt="form.fileType"
            />
          </el-form-item>
        </template>
      </template>

      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          :min-height="192"
          v-model="form.description"
          placeholder="请输入描述"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <!-- 关闭按钮 -->
        <el-button @click="closeDialog">取消</el-button>
        <!-- 保存按钮 -->
        <el-button type="primary" @click="saveData" :loading="loading"
          >确定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, watch } from "vue";
// import Crontab from "@/components/Crontab/ruleBase.vue";
// import { getDaDiscoveryTask } from "@/api/da/discovery/discoveryTask";
// 数据库表
import tableConfigForm from "./tableAdd.vue";
// 外部api
import apiConfigForm from "./apiAdd.vue";
// 非结构化数据
import Unstructured from "./unstructuredAdd.vue";
import { getThemeList } from "@/api/att/theme/theme.js";
import useUserStore from "@/store/system/user";
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const {
  da_asset_type,
  da_asset_gis_type,
  da_asset_geo_file_type,
  da_asset_api_method,
} = proxy.useDict(
  "da_asset_type",
  "da_asset_gis_type",
  "da_asset_geo_file_type",
  "da_asset_api_method"
);
import { addDaAsset, updateDaAsset, bindResources } from "@/api/da/asset/asset";
// import ExcelUploadDialog from "@/views/dpp/etl/components/formComponents/components/ExcelUploadDialog.vue";
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  deptOptions: { type: Object, default: () => ({}) },
  type: { type: Boolean, default: false },
  isEdit: { type: Boolean, default: false },
  isRegister: { type: Boolean, default: false },
});
let loading = ref(false); // 加载状态（全局）
const isInitializing = ref(false);
const isResetting = ref(false);

const emit = defineEmits(["update:visible", "confirm"]);

const daDiscoveryTaskRef = ref(null);
let ApiConfigRef = ref();

// 创建一个本地响应式数据，用来修改表单内容
const form = ref({
  type: "1",
  createType: "2",
  catCode: "",
  sourceType: "0",
  name: "",
  themeIdList: [],
  status: "1",
  description: "",
  source: "3",
  // 1
  tableName: "",
  sourceTableName: "",
  datasourceId: "",
  tableComment: "",
  sourceTableComment: "",
  datasourceType: "",
  dbname: "",

  // 新增字段
  tableType: "1",
  dataLayerId: null,
  dataSectionId: null,
  businessDomainId: null,
  entityId: null,
  businessCategoryCode: "",
  dataDomainId: null,
  themeDomainId: null,
  themeDomainCode: "",
  dataTimeliness: null,
  statisticsGranularity: "",
  tableCase: 1,
  namingSpec: "",

  // 2
  daAssetApi: {
    appName: "",
    url: "",
    httpMethod: "",
    developerName: "",
  },
  daAssetApiParamList: [],
  // 4
  daAssetGeo: {
    fileUrl: "",
    fileType: "",
    elementType: "",
    coordinateSystem: "",
    example: "",
    fileName: "",
  },
  daAssetGis: {
    url: "",
    type: "",
    httpMethod: "",
    coordinateSystem: "",
    remark: "",
  },
  //   7
  fileInfo: {},
  filePath: "",
  fileName: "",
  fileType: "",
  fileSize: null,
  fileUpdateTime: "",
  datasourceType: "",
  datasourceName: "",
});

const currentFormComponent = computed(() => {
  switch (form.value.type) {
    case "1":
      return tableConfigForm;
    case "2":
      return apiConfigForm;
    case "7":
      return Unstructured;
    default:
      return null;
  }
});

let themeList = ref([]);
async function getAssetThemeList() {
  const response = await getThemeList();
  themeList.value = response.data;
}
// eslint-disable-next-line no-unused-vars
const createTypeList = ref([]); // 数据源列表
// const getDatasourceList = async () => {
//   try {
//     loading.value = true;
//     const response = await listDaDatasourceNoKafkaByProjectCode({
//       projectCode: userStore.projectCode,
//       projectId: userStore.projectId,
//     });
//     createTypeList.value = response.data || [];
//   } finally {
//     loading.value = false;
//   }
// };
let openCron = ref(false);
const expression = ref("");
/** 调度周期按钮操作 */
// eslint-disable-next-line no-unused-vars
function handleShowCron() {
  expression.value = form.value.cronExpression;
  openCron.value = true;
}
/** 确定后回传值 */
// eslint-disable-next-line no-unused-vars
function crontabFill(value) {
  form.value.cronExpression = value;
}
watch(
  () => props.visible,
  async (newVal) => {
    if (newVal) {
      isInitializing.value = true;
      getAssetThemeList();
      if (props.data.id) {
        // props.data.id
      } else {
        form.value.catCode = props.data.catCode || "";
        console.log("🚀 ~ props.data:", props.data.catCode);
      }
      isInitializing.value = false;
    } else {
      clearForm();
    }
  }
);
const handleTypeChange = () => {
  // 清空表格字段
  form.value.tableName = "";
  form.value.datasourceId = "";
  form.value.tableComment = "";
  form.value.datasourceType = "";
  form.value.dbname = "";
  form.value.daAssetApi = {
    appName: "",
    url: "",
    httpMethod: "",
    developerName: "",
  };
  form.value.daAssetApiParamList = [];
  form.value.daAssetGeo = {
    fileUrl: "",
    fileType: "",
    elementType: "",
    coordinateSystem: "",
    example: "",
    fileName: "",
  };
  form.value.daAssetGis = {
    url: "",
    type: "",
    httpMethod: "",
    coordinateSystem: "",
    remark: "",
  };
};
const handleCreateChange = () => {};
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// 关闭对话框的方法
const closeDialog = async () => {
  emit("update:visible", false);
};

watch(
  () => props.data,
  (newVal) => {
    if (newVal && Object.keys(newVal).length > 0) {
      isInitializing.value = true;
      if (props.data.id) {
        form.value = JSON.parse(JSON.stringify(newVal));
        form.value.datasourceId = Number(form.value.datasourceId) || "";
        form.value.misfirePolicy = Number(form.value.misfirePolicy) || "";
        form.value.concurrent = Number(form.value.concurrent) || "";
        // form.value.status = Number(form.value.status) || "";
        form.value.themeIdList =
          form.value?.daAssetThemeRelList?.map((item) =>
            Number(item.themeId)
          ) || [];
        form.value.createType = props.isRegister ? "2" : form.value.createType;

        // 回显新增字段
        form.value.tableType = form.value.tableType || "1";
        form.value.dataLayerId = form.value.dataLayerId
          ? Number(form.value.dataLayerId)
          : null;
        form.value.entityId = form.value.entityId
          ? Number(form.value.entityId)
          : form.value.businessDomainId
          ? Number(form.value.businessDomainId)
          : null;
        form.value.businessDomainId = form.value.entityId;
        form.value.dataDomainId = form.value.dataDomainId
          ? Number(form.value.dataDomainId)
          : null;
        form.value.themeDomainId = form.value.themeDomainId
          ? Number(form.value.themeDomainId)
          : null;
        form.value.dataTimeliness = form.value.dataTimeliness
          ? String(form.value.dataTimeliness)
          : null;
        form.value.statisticsGranularity =
          form.value.statisticsGranularity || "";
        form.value.tableCase =
          form.value.tableCase !== undefined ? Number(form.value.tableCase) : 1;

        if (form.value.daAssetGis == null) {
          form.value.daAssetGis = {
            url: "",
            type: "",
            httpMethod: "",
            coordinateSystem: "",
            remark: "",
          };
        }
        if (form.value.daAssetApi == null) {
          form.value.daAssetApi = {
            appName: "",
            url: "",
            httpMethod: "",
            developerName: "",
          };
        }
        if (form.value.daAssetGeo == null) {
          form.value.daAssetGeo = {
            fileUrl: "",
            fileType: "",
            elementType: "",
            coordinateSystem: "",
            example: "",
            fileName: "",
          };
        }
        // 非结构化数据字段处理
        if (props.data.type == "7") {
          if (!form.value.fileInfo) {
            form.value.fileInfo = {};
          }
          if (!form.value.fileName) {
            form.value.fileName = "";
          }
          if (!form.value.fileType) {
            form.value.fileType = "";
          }
          if (!form.value.fileSize) {
            form.value.fileSize = null;
          }
          if (!form.value.fileUpdateTime) {
            form.value.fileUpdateTime = "";
          }
          if (!form.value.datasourceType) {
            form.value.datasourceType = "";
          }
          if (!form.value.datasourceName) {
            form.value.datasourceName = "";
          }
        }
      } else {
        // 新增模式，如果传入了 type，则同步到 form 中
        if (newVal.type) {
          form.value.type = newVal.type;
        }
        if (newVal.catCode) {
          form.value.catCode = newVal.catCode;
        }
      }
      setTimeout(() => {
        isInitializing.value = false;
      }, 200);
    }
  },
  {
    immediate: true,
    deep: true,
  }
);
function removeIdFields(data) {
  if (!Array.isArray(data)) return [];
  return data.map((item) => {
    if (item == null || typeof item != "object") return item;
    const newItem = { ...item };
    delete newItem.id;
    delete newItem.parentId;
    for (const key in newItem) {
      if (Array.isArray(newItem[key])) {
        newItem[key] = removeIdFields(newItem[key]);
      }
    }
    return newItem;
  });
}

function removeEmptyFields(obj) {
  const newObj = {};
  for (const key in obj) {
    const value = obj[key];
    if (value !== null && value !== undefined && value !== "") {
      if (typeof value === "object" && !Array.isArray(value)) {
        const nestedObj = removeEmptyFields(value);
        if (Object.keys(nestedObj).length > 0) {
          newObj[key] = nestedObj;
        }
      } else if (Array.isArray(value)) {
        if (value.length > 0) {
          newObj[key] = value;
        }
      } else {
        newObj[key] = value;
      }
    }
  }
  return newObj;
}

function getFormDataByType(type) {
  const commonFields = {
    type: form.value.type,
    catCode: form.value.catCode,
    sourceType: form.value.sourceType,
    name: form.value.name,
    status: form.value.status,
    createType: form.value.createType,
    description: form.value.description,
    source: form.value.source,
    id: form.value.id,
    themeIdList: form.value.themeIdList,

    // 新增字段
    tableType: form.value.tableType,
    dataLayerId: form.value.dataLayerId,
    dataSectionId: form.value.dataSectionId,
    businessDomainId: form.value.businessDomainId,
    entityId: form.value.entityId,
    businessCategoryCode: form.value.businessCategoryCode,
    dataDomainId: form.value.dataDomainId,
    themeDomainId: form.value.themeDomainId,
    themeDomainCode: form.value.themeDomainCode,
    dataTimeliness: form.value.dataTimeliness,
    statisticsGranularity: Array.isArray(form.value.statisticsGranularity)
      ? form.value.statisticsGranularity.join(",")
      : form.value.statisticsGranularity,
    tableCase: form.value.tableCase,
    namingSpec: form.value.namingSpec,
  };

  let result;
  switch (type) {
    case "1":
      result = {
        ...commonFields,
        tableName: form.value.tableName,
        sourceTableName: form.value.sourceTableName,
        tableComment: form.value.tableComment,
        sourceTableComment: form.value.sourceTableComment,
        datasourceId: form.value.datasourceId,
        datasourceType: form.value.datasourceType,
        dbname: form.value.dbname,
      };
      break;
    case "2":
      result = {
        ...commonFields,
        daAssetApi: { ...form.value.daAssetApi },
        daAssetApiParamList: form.value.daAssetApiParamList,
      };
      break;
    case "3":
      result = {
        ...commonFields,
        daAssetGis: { ...form.value.daAssetGis },
      };
      break;
    case "4":
      result = {
        ...commonFields,
        daAssetGeo: { ...form.value.daAssetGeo },
      };
      break;
    case "7": {
      result = {
        ...commonFields,
        datasourceId: form.value.datasourceId,
        datasourceType: form.value.datasourceType,
        datasourceName: form.value.datasourceName,
        fileInfo: form.value.fileInfo,
        filePath: form.value.filePath,
        fileName: form.value.fileName,
        fileType: form.value.fileType,
        fileSize: form.value.fileSize,
        fileUpdateTime: form.value.fileUpdateTime,
      };
      break;
    }
    default:
      result = commonFields;
  }
  return removeEmptyFields(result);
}

const saveData = async () => {
  loading.value = true; // 开始加载
  try {
    if (form.value.type === "2" && form.value.createType == "2") {
      const valid = await ApiConfigRef.value.validateForms();
      if (!valid) {
        proxy.$message.warning("校验未通过，请完善表格信息");
        return;
      }
    }
    const valid = await proxy.$refs["daDiscoveryTaskRef"].validate();
    if (valid) {
      const formData = getFormDataByType(form.value.type);
      if (form.value.id != null) {
        if (form.value.createType == "1") {
          await bindResources(formData);
          proxy.$modal.msgSuccess("配置成功");
        } else {
          await updateDaAsset(formData);
          proxy.$modal.msgSuccess("修改成功");
        }
      } else {
        if (formData.type == 2) {
          formData.daAssetApiParamList = removeIdFields(
            formData.daAssetApiParamList
          );
        }
        let payload = {
          ...formData,
        };
        if (props.type == 1) {
          payload.projectCode = userStore.projectCode;
          payload.projectId = userStore.projectId;
        }
        await addDaAsset({
          ...payload,
        });
        proxy.$modal.msgSuccess("新增成功");
      }
      emit("update:visible", false);
      emit("confirm", formData);
    } else {
      proxy.$message.warning("验证失败，请检查表单信息");
    }
  } finally {
    loading.value = false; // 结束加载
  }
};

// 清空表单数据
const clearForm = () => {
  form.value = {
    type: "1",
    catCode: "",
    sourceType: "0",
    name: "",
    themeIdList: [],
    status: "1",
    createType: "2",
    description: "",
    source: "3",

    // 新增字段
    tableType: "1",
    dataLayerId: null,
    dataSectionId: null,
    businessDomainId: null,
    entityId: null,
    businessCategoryCode: "",
    dataDomainId: null,
    themeDomainId: null,
    themeDomainCode: "",
    dataTimeliness: null,
    statisticsGranularity: "",
    tableCase: 1,
    namingSpec: "",

    // 1
    tableName: "",
    sourceTableName: "",
    datasourceId: "",
    tableComment: "",
    sourceTableComment: "",
    datasourceType: "",
    dbname: "",
    // 2
    daAssetApi: {
      appName: "",
      url: "",
      httpMethod: "",
      developerName: "",
    },
    daAssetApiParamList: [],
    // 4
    daAssetGeo: {
      fileUrl: "",
      fileType: "",
      elementType: "",
      coordinateSystem: "",
      example: "",
      fileName: "",
    },
    daAssetGis: {
      url: "",
      type: "",
      httpMethod: "",
      coordinateSystem: "",
      remark: "",
    },
    //   7
    filePath: "",
    fileName: "",
    fileType: "",
    fileSize: null,
    fileUpdateTime: "",
    datasourceType: "",
    datasourceName: "",
  };
};
</script>

<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
