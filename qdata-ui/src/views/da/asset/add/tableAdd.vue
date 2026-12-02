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
  <!-- // database table -->

  <el-form-item :label="td('dpp.asset.add.table.tableName')" prop="tableName">
    <el-input v-model="localForm.tableName" :placeholder="td('dpp.asset.add.table.tableName')" disabled />
  </el-form-item>
  <el-form-item :label="td('dpp.asset.add.table.tableComment')" prop="tableComment">
    <el-input v-model="localForm.tableComment" :placeholder="td('dpp.asset.add.table.tableComment')" disabled />
  </el-form-item>
  <el-form-item
      :label="td('dpp.asset.add.table.assetName')"
      prop="name"
      :rules="[{ required: true, message: td('dpp.asset.add.table.assetNameRequired'), trigger: 'blur' }]"
  >
    <el-input v-model="localForm.name" :placeholder="td('dpp.asset.add.table.assetNamePlaceholder')" />
  </el-form-item>
  <el-form-item
      :label="td('dpp.asset.add.table.tableType')"
      prop="tableType"
      :rules="[{ required: true, message: td('dpp.asset.add.table.tableTypeRequired'), trigger: 'change' }]"
  >
    <el-select v-model="localForm.tableType" style="width: 100%">
      <el-option
          v-for="item in table_type"
          :key="item.value"
          :label="item.label"
          :value="item.value"
      />
    </el-select>
  </el-form-item>
  <el-form-item
      :label="td('dpp.asset.add.table.hierarchy')"
      prop="dataLayerId"
      :rules="[
      {
        required: true,
        message: td('dpp.asset.add.table.hierarchyRequired'),
        trigger: 'change',
      },
    ]"
  >
    <el-tree-select
        v-model="localForm.dataLayerId"
        :data="dataLayerList"
        :loading="layerLoading"
        :props="{
        value: 'id',
        label: 'displayName',
        children: 'children',
      }"
        node-key="id"
        value-key="id"
        :placeholder="td('dpp.asset.add.table.hierarchyPlaceholder')"
        check-strictly
        filterable
        default-expand-all
        clearable
        style="width: 100%"
    />
  </el-form-item>

  <template v-if="localForm.tableType != '4'">
    <el-form-item
        :label="td('dpp.asset.add.table.businessCategory')"
        prop="businessDomainId"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.table.businessCategoryRequired'),
          trigger: 'change',
        },
      ]"
    >
      <el-tree-select
          v-model="localForm.businessDomainId"
          :data="businessCategoryList"
          :loading="businessLoading"
          :props="{
          value: 'id',
          label: 'displayName',
          children: 'children',
        }"
          node-key="id"
          value-key="id"
          :placeholder="td('dpp.asset.add.table.businessCategoryPlaceholder')"
          check-strictly
          filterable
          clearable
          style="width: 100%"
      />
    </el-form-item>
    <el-form-item
        :label="td('dpp.asset.add.table.dataDomain')"
        prop="dataDomainId"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.table.dataDomainRequired'),
          trigger: 'change',
        },
      ]"
    >
      <el-tree-select
          v-model="localForm.dataDomainId"
          :data="dataDomainList"
          :loading="domainLoading"
          :props="{
          value: 'id',
          label: 'displayName',
          children: 'children',
        }"
          node-key="id"
          value-key="id"
          :placeholder="td('dpp.asset.add.table.dataDomainPlaceholder')"
          check-strictly
          filterable
          clearable
          style="width: 100%"
      />
    </el-form-item>
  </template>

  <template v-else>
    <el-form-item
        :label="td('dpp.asset.add.table.themeDomain')"
        prop="themeDomainId"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.table.themeDomainRequired'),
          trigger: 'change',
        },
      ]"
    >
      <el-tree-select
          v-model="localForm.themeDomainId"
          :data="themeDomainList"
          :loading="themeLoading"
          :props="{
          value: 'id',
          label: 'displayName',
          children: 'children',
        }"
          node-key="id"
          value-key="id"
          :placeholder="td('dpp.asset.add.table.themeDomainPlaceholder')"
          check-strictly
          filterable
          clearable
          style="width: 100%"
      />
    </el-form-item>
  </template>

  <el-form-item
      :label="td('dpp.asset.add.table.tableNamingRule')"
      prop="tableCase"
      :rules="[
      {
        required: true,
        message: td('dpp.asset.add.table.tableCaseRequired'),
        trigger: 'change',
      },
    ]"
  >
    <el-select
        v-model="localForm.tableCase"
        :placeholder="td('dpp.asset.add.table.tableNamingRulePlaceholder')"
        style="width: 100%"
    >
      <el-option
          v-for="dict in table_name_case"
          :key="dict.value"
          :label="dict.label"
          :value="Number(dict.value)"
      />
    </el-select>
  </el-form-item>
  <el-form-item
      :label="td('dpp.asset.add.table.tableNamingRule')"
      prop="namingSpec"
      :rules="[
      {
        required: true,
        message: td('dpp.asset.add.table.namingSpecRequired'),
        trigger: 'change',
      },
    ]"
  >
    <el-input
        v-model="localForm.namingSpec"
        :placeholder="td('dpp.asset.add.table.namingSpecPlaceholder')"
        disabled
    />
  </el-form-item>
  <qt-form-item
      :label="td('dpp.asset.add.table.connectionName')"
      prop="datasourceId"
      :rules="[
      { required: true, message: td('dpp.asset.add.table.datasourceNameRequired'), trigger: 'change' },
    ]"
      :tip="{ content: td('dpp.asset.add.table.datasourceNameTip') }"
  >
    <DatasourceList
        v-model="localForm.datasourceId"
        :placeholder="td('dpp.asset.add.table.connectionNamePlaceholder')"
        @change="handleDatasourceChange"
        filterable
        :disabled="
        !props.isRegister && localForm.id && localForm.createType == '2'
      "
        flag="daAsset"
        :project="props.type == '1' ? true : false"
    />
  </qt-form-item>

  <el-form-item :label="td('dpp.asset.add.table.connectionType')" prop="datasourceType">
    <el-input
        v-model="localForm.datasourceType"
        disabled
        :placeholder="td('dpp.asset.add.table.connectionTypePlaceholder')"
    />
  </el-form-item>

  <el-form-item
      :label="td('dpp.asset.add.table.selectTable')"
      prop="tableName"
      :rules="[{ required: true, message: td('dpp.asset.add.table.selectTableRequired'), trigger: 'change' }]"
  >
    <el-select
        v-model="localForm.tableName"
        filterable
        remote
        :remote-method="remoteSearchTables"
        @visible-change="handleTableSelectVisible"
        :placeholder="td('dpp.asset.add.table.selectTablePlaceholder')"
        @change="handleTableChange"
        :loading="loadingList"
        :disabled="
        !props.isRegister && localForm.id && localForm.createType == '2'
      "
    >
      <el-option
          v-for="item in tablesByDataSource"
          :key="item.tableName"
          :label="item.tableName"
          :value="item.tableName"
      />
    </el-select>
  </el-form-item>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { ref, watch, getCurrentInstance, onMounted } from "vue";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/system/user.js";

const { td } = useDefaultLang();
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
  getDaDatasourceList,
} from "@/api/dpp/task/index.js";
import { dppNoPageList } from "@/api/da/asset/asset.js";
import {
  getDaDatasource,
  listDaDatasourceNoKafkaByProjectCode,
} from "@/api/da/dataSource/dataSource.js";
import DatasourceList from "@/components/Datasource/List.vue";
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import { listBusinessCategory } from "@/api/dm/businessCategory/businessCategory";
import { listDataDomain } from "@/api/dm/dataDomain/dataDomain";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { formatModelName, findInTree } from "@/utils/dm/utils";

const props = defineProps({
  form: Object,
  isRegister: Boolean,
  type: String,
});
const emit = defineEmits(["update:form"]);

const { proxy } = getCurrentInstance();
const { dpp_connection, table_type, table_name_case } = proxy.useDict(
    "dpp_connection",
    "table_type",
    "table_name_case"
);

const userStore = useUserStore();
const createTypeList = ref([]); // Data source list
let loading = ref(false);
const loadingList = ref(false);
const dppAssetList = ref([]);
const columnsByAssetTable = ref([]);
const tablesByDataSource = ref([]);

let layerLoading = ref(false);
let businessLoading = ref(false);
let domainLoading = ref(false);
let themeLoading = ref(false);
let dataLayerList = ref([]);
let businessCategoryList = ref([]);
let dataDomainList = ref([]);
let themeDomainList = ref([]);
const isInitializing = ref(false);
const isResetting = ref(false);

const localForm = ref({
  ...props.form,
  datasourceId: props.form.datasourceId == -1 ? null : props.form.datasourceId,
  tableName: props.form.tableName == -1 ? null : props.form.tableName,
});

const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item };
    newItem.id = Number(item.id); // Cast to number to match echo
    const abbreviation = item.engName || item.shortName;
    newItem.displayName = abbreviation
        ? `${item.name} / ${abbreviation}`
        : item.name;
    if (item.children && item.children.length) {
      newItem.children = formatTreeData(item.children);
    }
    return newItem;
  });
};

const fetchAllOptions = (currentType) => {
  const targetType = currentType || localForm.value.tableType;
  // Data warehouse stratification
  layerLoading.value = true;
  const p1 = treeDataLayer()
      .then((res) => {
        const tree = res.data || res.rows || [];
        const processTree = (list) => {
          return list.map((item) => {
            const newItem = { ...item };
            newItem.id = Number(item.id); // Cast to number to match echo
            const abbreviation = item.engName || item.shortName;
            newItem.displayName = abbreviation
                ? `${item.name} / ${abbreviation}`
                : item.name;
            if (!item.parentId || item.parentId === 0 || item.parentId === "0") {
              newItem.disabled = true;
            }
            if (item.children && item.children.length) {
              newItem.children = processTree(item.children);
            }
            return newItem;
          });
        };
        dataLayerList.value = processTree(tree);
      })
      .finally(() => {
        layerLoading.value = false;
      });

  let p2;
  if (targetType == "4") {
    // subject area
    themeLoading.value = true;
    p2 = listThemeDomain({ pageNum: 1, pageSize: 1000, validFlag: true })
        .then((res) => {
          const tree = proxy.handleTree(
              res.data?.rows || res.data || res.rows || [],
              "id",
              "parentId"
          );
          themeDomainList.value = formatTreeData(tree);
        })
        .finally(() => {
          themeLoading.value = false;
        });
  } else {
    // Business classification
    businessLoading.value = true;
    p2 = listBusinessCategory({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      validFlag: true,
    })
        .then((res) => {
          const tree = proxy.handleTree(
              res.data?.rows || res.data || res.rows || [],
              "id",
              "parentId"
          );
          businessCategoryList.value = formatTreeData(tree);
        })
        .finally(() => {
          businessLoading.value = false;
        });
  }
  return Promise.all([p1, p2]);
};

const fetchDataDomain = (businessDomainId) => {
  if (!businessDomainId) {
    dataDomainList.value = [];
    return Promise.resolve();
  }
  const query = {
    pageNum: 1,
    pageSize: 1000,
    orderByColumn: "create_time",
    isAsc: "descending",
    businessCategoryId: businessDomainId,
    validFlag: true,
  };
  domainLoading.value = true;
  return listDataDomain(query)
      .then((res) => {
        const tree = proxy.handleTree(
            res.data?.rows || res.data || res.rows || [],
            "id",
            "parentId"
        );
        dataDomainList.value = formatTreeData(tree);
      })
      .finally(() => {
        domainLoading.value = false;
      });
};

const generateModelName = (initialData = null) => {
  if (isResetting.value) return;

  const options = {
    dataLayerList: dataLayerList.value,
    dataLayerId: localForm.value.dataLayerId,
    tableType: localForm.value.tableType,
    themeDomainList: themeDomainList.value,
    themeDomainId: localForm.value.themeDomainId,
    businessCategoryList: businessCategoryList.value,
    businessDomainId: localForm.value.businessDomainId,
    dataDomainList: dataDomainList.value,
    dataDomainId: localForm.value.dataDomainId,
    modelName: localForm.value.tableName,
    tableCase: localForm.value.tableCase,
  };

  if (initialData) {
    // Merge the properties in the initial data into options in case the list has not been loaded yet
    Object.assign(options, initialData);
  } else {
    if (isInitializing.value) return;
  }

  localForm.value.namingSpec = formatModelName(options);

  // Sync business/topic codes
  if (localForm.value.tableType === "4") {
    const theme = findInTree(
        themeDomainList.value,
        localForm.value.themeDomainId
    );
    if (theme) localForm.value.themeDomainCode = theme.code;
  } else {
    const biz = findInTree(
        businessCategoryList.value,
        localForm.value.businessDomainId
    );
    if (biz) localForm.value.businessCategoryCode = biz.code;
  }
  emit("update:form", localForm.value);
};

// General data acquisition function
const fetchData = async (requestFn, params, loadingState) => {
  try {
    loadingState.value = true;
    const response = await requestFn(params);
    return response?.data || [];
  } finally {
    loadingState.value = false;
  }
};

const remoteSearchTables = async (query) => {
  const dsId = localForm.value?.datasourceId;
  if (!dsId) {
    tablesByDataSource.value = [];
    return;
  }
  tablesByDataSource.value = await fetchData(
      getTablesByDataSourceId,
      { datasourceId: dsId, tableName: query },
      loadingList
  );
};

const handleTableSelectVisible = (visible) => {
  if (visible) {
    remoteSearchTables("");
  }
};

// When the data source changes
const handleDatasourceChange = async (id, selected) => {
  if (!selected) return;
  const { datasourceType, datasourceName, datasourceConfig, ip, port } =
      selected;
  const config = JSON.parse(datasourceConfig);

  Object.assign(localForm.value, {
    datasourceType,
    datasourceIp: ip,
    datasourceName,
    dbname: config.dbname,
    datasourceId: id,
  });
  localForm.value.tableName = "";
  emit("update:form", localForm.value);

  await remoteSearchTables("");
  columnsByAssetTable.value = [];
};

// When the table changes
const handleTableChange = (tableName) => {
  const selected = tablesByDataSource.value.find(
      (item) => item.tableName == tableName
  );
  if (!selected) return;
  localForm.value.tableName = tableName;
  localForm.value.tableComment = selected.tableComment;
  if (!localForm.value.name) {
    localForm.value.name = selected.tableComment || tableName;
  }
  emit("update:form", localForm.value);
  columnsByAssetTable.value = [];
};

watch(
    () => localForm.value.businessDomainId,
    (newVal) => {
      if (newVal) {
        fetchDataDomain(newVal);
      } else {
        dataDomainList.value = [];
      }
      if (!isInitializing.value) {
        localForm.value.dataDomainId = null;
      }
      emit("update:form", localForm.value);
    }
);

watch(
    () => localForm.value.tableType,
    (newVal) => {
      fetchAllOptions(newVal);
      if (!isInitializing.value) {
        localForm.value.dataLayerId = null;
        localForm.value.businessDomainId = null;
        localForm.value.dataDomainId = null;
        localForm.value.themeDomainId = null;
      }
      emit("update:form", localForm.value);
    }
);

watch(
    [
      () => localForm.value.dataLayerId,
      () => localForm.value.businessDomainId,
      () => localForm.value.dataDomainId,
      () => localForm.value.themeDomainId,
      () => localForm.value.tableName,
      () => localForm.value.tableCase,
      () => localForm.value.tableType,
      () => dataLayerList.value,
      () => businessCategoryList.value,
      () => dataDomainList.value,
      () => themeDomainList.value,
    ],
    () => {
      generateModelName();
    }
);

watchEffect(() => {
  localForm.value = {
    ...props.form,
    datasourceId:
        props.form.datasourceId == -1 ? null : props.form.datasourceId,
    tableName: props.form.tableName == -1 ? null : props.form.tableName,
  };
});

onMounted(async () => {
  isInitializing.value = true;
  await fetchAllOptions();
  if (localForm.value.businessDomainId) {
    await fetchDataDomain(localForm.value.businessDomainId);
  }
  isInitializing.value = false;
  generateModelName(localForm.value.id ? localForm.value : null);
});
</script>
