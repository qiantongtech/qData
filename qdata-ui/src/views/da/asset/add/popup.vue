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
    :title="title"
    v-model="visibleDialog"
    class="medium-dialog"
    draggable
    destroy-on-close
  >
    <!-- <div class="hint-div">
      <el-icon color="var(--qt-primary)" size="16px">
        <InfoFilled />
      </el-icon>
      <span>
        文件资产发布确认说明:该文件(格式:PDF,大小:15.4
        MB)将直接以原文件形态上架至前台集市提供下载。
      </span>
    </div> -->
    <el-form :model="form" label-width="110px" class="column-form" disabled>
      <el-form-item label="资产类型" prop="type">
        <el-select
          v-model="form.type"
          placeholder="请输入类型"
          filterable
          style="width: 100%"
          disabled
        >
          <el-option
            v-for="dict in filteredAssetTypes"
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
        :isRegister="props.isRegister"
        :type="props.type"
        :disabled="true"
        :disabledValidation="true"
      />
    </el-form>
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      :rules="rules"
      label-width="110px"
      @submit.prevent
      class="column-form"
      style="margin-top: 18px"
    >
      <el-form-item label="挂载集市类目" prop="cade">
        <el-tree-select
          filterable
          v-model="form.cade"
          :data="cadeList"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          placeholder="请选择挂载集市类目"
          check-strictly
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="集市展示名称" prop="displayName">
        <el-input v-model="form.displayName" placeholder="请输入集市展示名称" />
      </el-form-item>
      <el-form-item label="更新频率" prop="updateFrequency">
        <el-select
          v-model="form.updateFrequency"
          placeholder="请选择更新频率"
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="dict in da_asset_mart_frequency"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <qt-form-item
        label="交付状态"
        prop="deliveryStatus"
        :tip="
          form.type === '1' &&
          (form.deliveryStatus?.includes('3') ||
            form.deliveryStatus?.includes(3))
            ? '库表资产按 CSV、Excel、格式导出，超过 50,000 行时不开放'
            : undefined
        "
      >
        <el-checkbox-group v-model="form.deliveryStatus">
          <el-checkbox
            v-for="dict in filteredDeliveryStatus"
            :key="dict.value"
            :value="dict.value"
            :label="dict.label"
          />
        </el-checkbox-group>
      </qt-form-item>
      <el-form-item
        label="关联API"
        prop="relatedApi"
        v-if="
          form.deliveryStatus?.includes('2') || form.deliveryStatus?.includes(2)
        "
      >
        <el-select
          v-model="form.relatedApi"
          placeholder="请选择关联API"
          filterable
          remote
          reserve-keyword
          :remote-method="remoteApiSearch"
          :loading="apiLoading"
          @visible-change="handleApiSelectVisible"
        >
          <el-option
            v-for="item in apiList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
          v-model="form.description"
          :min-height="192"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="saveData" :loading="loading"
          >确定</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, watch } from "vue";
import tableConfigForm from "./tableAdd.vue";
import apiConfigForm from "./apiAdd.vue";
import Unstructured from "./unstructuredAdd.vue";
import { getThemeList } from "@/api/att/theme/theme.js";
import useUserStore from "@/store/system/user";
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { da_asset_type, da_asset_mart_type, da_asset_mart_frequency } =
  proxy.useDict(
    "da_asset_type",
    "da_asset_mart_type",
    "da_asset_mart_frequency"
  );
import { updateDaAsset } from "@/api/da/asset/asset";
import { addAssetMart } from "@/api/da/assetMart/assetMart";
import { deptUserTree } from "@/api/system/system/user.js";
import { listDsApi } from "@/api/ds/api/api.js";
import { listAssetMartCat } from "@/api/da/assetMartCat/assetMartCat.js";

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  deptOptions: { type: Object, default: () => ({}) },
  type: { type: Boolean, default: false },
  isEdit: { type: Boolean, default: false },
  isRegister: { type: Boolean, default: false },
});

let loading = ref(false);
const isInitializing = ref(false);
const userList = ref([]);
const apiList = ref([]);
const apiLoading = ref(false);
const cadeList = ref([]);
const isPublishMode = ref(true);

const emit = defineEmits(["update:visible", "confirm"]);

const daDiscoveryTaskRef = ref(null);
let ApiConfigRef = ref();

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
  tableName: "",
  sourceTableName: "",
  datasourceId: "",
  tableComment: "",
  sourceTableComment: "",
  datasourceType: "",
  dbname: "",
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
  daAssetApi: {
    appName: "",
    url: "",
    httpMethod: "",
    developerName: "",
  },
  daAssetApiParamList: [],
  fileInfo: {},
  filePath: "",
  displayName: "",
  cade: "",
  updateFrequency: "",
  deliveryStatus: [],
  relatedApi: null,
});

const filteredAssetTypes = computed(() => {
  return (
    da_asset_type.value?.filter((item) =>
      ["1", "2", "7"].includes(item.value)
    ) || []
  );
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

const rules = {
  displayName: [
    { required: true, message: "请输入集市展示名称", trigger: "blur" },
  ],
  cade: [{ required: true, message: "请选择挂载集市类目", trigger: "change" }],

  updateFrequency: [
    { required: true, message: "请选择更新频率", trigger: "change" },
  ],
  deliveryStatus: [
    { required: true, message: "请选择交付状态", trigger: "blur" },
  ],
  relatedApi: [
    {
      required: true,
      message: "请选择关联API",
      trigger: "change",
      validator: (rule, value, callback) => {
        if (
          form.value.deliveryStatus?.includes("2") ||
          form.value.deliveryStatus?.includes(2)
        ) {
          if (!value) {
            callback(new Error("请选择关联API"));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
    },
  ],
};

const filteredDeliveryStatus = computed(() => {
  if (form.value.type === "1") {
    return da_asset_mart_type.value || [];
  }
  return (da_asset_mart_type.value || []).filter((item) => item.value === "3");
});

let themeList = ref([]);
async function getAssetThemeList() {
  const response = await getThemeList();
  themeList.value = response.data;
}

function getUserList() {
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}

function getApiList() {
  remoteApiSearch("");
}

function getcadeList() {
  listAssetMartCat().then((response) => {
    cadeList.value = proxy.handleTree(response.data, "id", "parentId") || [];
  });
}

function remoteApiSearch(query) {
  apiLoading.value = true;
  const params = {
    pageNum: 1,
    pageSize: 50,
    orderByColumn: "create_time",
    isAsc: "descending",
    status: "1",
  };
  if (query) {
    params.name = query;
  }
  listDsApi(params)
    .then((response) => {
      apiList.value = response.data.rows || [];
      apiLoading.value = false;
    })
    .catch(() => {
      apiLoading.value = false;
    });
}

function handleApiSelectVisible(visible) {
  if (visible) {
    remoteApiSearch("");
  }
}

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

const closeDialog = async () => {
  emit("update:visible", false);
};

watch(
  () => props.visible,
  async (newVal) => {
    if (newVal) {
      isInitializing.value = true;
      getAssetThemeList();
      getUserList();
      getApiList();
      getcadeList();
      isInitializing.value = false;
    } else {
      clearForm();
    }
  }
);

watch(
  () => props.data,
  (newVal) => {
    if (newVal && Object.keys(newVal).length > 0) {
      isInitializing.value = true;
      if (props.data.id) {
        form.value = JSON.parse(JSON.stringify(newVal));
        form.value.datasourceId = Number(form.value.datasourceId) || "";
        form.value.themeIdList =
          form.value?.daAssetThemeRelList?.map((item) =>
            Number(item.themeId)
          ) || [];
        form.value.createType = props.isRegister ? "2" : form.value.createType;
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
        form.value.statisticsGranularity = form.value.statisticsGranularity || "";
        form.value.tableCase =
          form.value.tableCase !== undefined ? Number(form.value.tableCase) : 1;
        form.value.displayName = newVal.displayName || "";
        form.value.cade = newVal.cade || "";
        form.value.updateFrequency = newVal.updateFrequency || "";
        form.value.deliveryStatus = newVal.deliveryStatus || [];
        form.value.relatedApi = newVal.relatedApi || null;
        form.value.description = "";
      } else {
        if (newVal.type) {
          form.value.type = newVal.type;
          // 文件类型（非库表资产）默认选中 3
          if (newVal.type !== "1") {
            form.value.deliveryStatus = ["3"];
          } else {
            form.value.deliveryStatus = [];
          }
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

watch(
  () => form.value.type,
  (newType) => {
    // 监听类型变化，文件类型默认选中 3
    if (newType && newType !== "1") {
      form.value.deliveryStatus = ["3"];
    } else if (newType === "1") {
      form.value.deliveryStatus = [];
    }
  }
);

const saveData = () => {
  if (!daDiscoveryTaskRef.value) return;
  daDiscoveryTaskRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        const row = props.data;
        const params = {
          assetId: row.id,
          name: form.value.displayName,
          catCode: form.value.cade,
          frequency: form.value.updateFrequency,
          martType: form.value.deliveryStatus.join(","),
        };
        if (
          form.value.deliveryStatus?.includes("2") ||
          form.value.deliveryStatus?.includes(2)
        ) {
          params.relatedApi = form.value.relatedApi;
        }
        await addAssetMart(params);
        proxy.$modal.msgSuccess("发布成功");
        emit("update:visible", false);
        emit("confirm");
      } finally {
        loading.value = false;
      }
    }
  });
};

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
    tableName: "",
    sourceTableName: "",
    datasourceId: "",
    tableComment: "",
    sourceTableComment: "",
    datasourceType: "",
    dbname: "",
    daAssetApi: {
      appName: "",
      url: "",
      httpMethod: "",
      developerName: "",
    },
    daAssetApiParamList: [],
    fileInfo: {},
    filePath: "",
    displayName: "",
    cade: "",
    updateFrequency: "",
    deliveryStatus: [],
    relatedApi: null,
  };
};
</script>
