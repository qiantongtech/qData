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
  <el-form-item
    v-if="localForm.tableType !== 'ODS' && localForm.tableType !== 'ADS'"
    label="数仓分层"
    prop="dataLayerId"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择数仓分层',
          trigger: 'change',
        },
      ])
    "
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
      placeholder="请选择数仓分层"
      check-strictly
      filterable
      default-expand-all
      clearable
      style="width: 100%"
      :disabled="true"
      @change="handleDataLayerChange"
    />
  </el-form-item>

  <el-form-item
    label="表类型"
    prop="tableType"
    :rules="
      getValidationRules([
        { required: true, message: '请选择表类型', trigger: 'change' },
      ])
    "
  >
    <el-select
      v-model="localForm.tableType"
      style="width: 100%"
      :disabled="true"
      @change="handleTableTypeChange"
    >
      <template #prefix>
        <img
          v-if="localForm.tableType"
          :src="getTableTypeIconPath(localForm.tableType)"
          style="width: 14px; height: 14px; margin-top: 2px"
        />
      </template>
      <el-option
        v-for="item in tableTypeDict"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      >
        <div class="flex-center">
          <img
            :src="item.iconPath"
            class="mr5"
            style="width: 14px; height: 14px"
          />
          <span>{{ item.label }}</span>
        </div>
      </el-option>
    </el-select>
  </el-form-item>

  <el-form-item
    label="资产中文名称"
    prop="name"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请输入资产中文名称',
          trigger: 'blur',
        },
        {
          whitespace: true,
          message: '请输入资产中文名称',
          trigger: 'blur',
        },
        {
          max: 50,
          message: '资产中文名称不能超过50个字符',
          trigger: ['blur', 'change'],
        },
        {
          pattern: /^[\u4e00-\u9fa5a-zA-Z0-9_()（）+]+$/,
          message: '资产中文名称不能包含特殊字符',
          trigger: ['blur', 'change'],
        },
      ])
    "
  >
    <el-input
      v-model="localForm.name"
      maxlength="50个字符"
      placeholder="请输入资产中文名称"
      @input="localForm.isCustomized = true"
      :disabled="disabled"
    />
  </el-form-item>

  <el-form-item
    label="资产英文名称"
    prop="tableName"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请输入资产英文名称',
          trigger: 'blur',
        },
        {
          pattern: /^[a-zA-Z0-9_]+$/,
          message: '仅允许字母、数字或下划线',
          trigger: ['blur', 'change'],
        },
      ])
    "
  >
    <el-input
      v-model="tableNameSuffix"
      maxlength="100个字符"
      placeholder="请输入资产英文名称"
      :disabled="disabled"
    >
      <template #prepend v-if="currentPrefix">
        {{ currentPrefixFormatted }}
      </template>
      <template #append>
        <el-tooltip :content="`切换为${nextTableCaseLabel}`" placement="top">
          <el-button
            class="qt-btn-theme"
            @click="toggleTableCase"
            :disabled="disabled"
          >
            {{ currentTableCaseLabel }}
          </el-button>
        </el-tooltip>
      </template>
    </el-input>
  </el-form-item>

  <el-form-item
    v-if="localForm.tableType !== 'ODS' && localForm.tableType !== 'ADS'"
    label="业务板块"
    prop="dataSectionId"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择业务板块',
          trigger: 'change',
        },
      ])
    "
  >
    <DataSectionSelect
      v-model="localForm.dataSectionId"
      :options="dataSectionList"
      :loading="sectionLoading"
      @change="handleDataSectionChange"
      style="width: 100%"
      :disabled="true"
    />
  </el-form-item>

  <el-form-item
    v-if="localForm.tableType !== 'ODS' && localForm.tableType !== 'ADS'"
    label="主题域"
    prop="themeDomainId"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择主题域',
          trigger: 'change',
        },
      ])
    "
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
      placeholder="请选择主题域"
      check-strictly
      filterable
      clearable
      style="width: 100%"
      :disabled="true"
      @change="handleThemeDomainChange"
    />
  </el-form-item>

  <el-form-item
    v-if="localForm.tableType === 'DIM' || localForm.tableType === 'DWD'"
    label="业务实体"
    prop="entityId"
    :rules="
      getValidationRules([
        { required: true, message: '请选择业务实体', trigger: 'change' },
      ])
    "
  >
    <BusinessEntitySelector
      v-model="localForm.entityId"
      :mode="localForm.tableType === 'DIM' ? 'object' : 'activity'"
      :allow-created="localForm.tableType === 'DWD'"
      :check-created="true"
      :data="entityOptions"
      :loading="loading"
      :placeholder="
        localForm.tableType === 'DIM' ? '请选择业务对象' : '请选择业务活动'
      "
      @change="handleEntityChange"
      :disabled="true"
    />
  </el-form-item>

  <el-form-item
    v-if="localForm.tableType !== 'ODS' && localForm.tableType !== 'ADS'"
    label="数据时效"
    prop="dataTimeliness"
    :rules="
      getValidationRules([
        {
          required: true,
          message: '请选择数据时效',
          trigger: 'change',
        },
      ])
    "
  >
    <el-select
      v-model="localForm.dataTimeliness"
      placeholder="请选择数据时效"
      style="width: 100%"
      clearable
      :disabled="true"
      @change="handleTimelinessChange"
    >
      <el-option
        v-for="dict in dm_model_data_timeliness"
        :key="dict.value"
        :label="dict.label"
        :value="String(dict.value)"
      />
    </el-select>
  </el-form-item>

  <el-form-item
    v-if="localForm.tableType === 'DWS'"
    label="统计粒度"
    prop="statisticsGranularity"
    :rules="
      getValidationRules([
        { required: true, message: '请选择统计粒度', trigger: 'change' },
      ])
    "
  >
    <el-select
      v-model="localForm.statisticsGranularity"
      style="width: 100%"
      multiple
      clearable
      :disabled="true"
      @change="handleGranularityChange"
    >
      <el-option
        v-for="item in granularityOptions"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      />
    </el-select>
  </el-form-item>
  <qt-form-item
    label="数据连接名称"
    prop="datasourceId"
    :rules="
      getValidationRules([
        { required: true, message: '请选择数据连接名称', trigger: 'change' },
      ])
    "
  >
    <el-input
      v-model="localForm.datasourceName"
      :disabled="true"
      placeholder="数据连接名称"
    />
  </qt-form-item>

  <el-form-item label="数据连接类型" prop="datasourceType">
    <el-input
      v-model="localForm.datasourceType"
      :disabled="true"
      placeholder="请选择数据连接类型"
    />
  </el-form-item>
</template>

<script setup>
import { ref, watch, computed, getCurrentInstance, onMounted } from "vue";
import { isEqual } from "lodash-es";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/system/user.js";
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
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import {
  listDataSection,
  listNamingRule,
  getDataSection,
} from "@/api/dm/dataSection/dataSection";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import {
  listDmEntity,
  listDmEntityWithModelStatus,
} from "@/api/dm/entity/entity";
import { listDmModel } from "@/api/dm/model/model";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import BusinessEntitySelector from "@/views/dm/model/components/businessEntitySelector.vue";
import {
  formatModelName,
  generateAssetTableNames,
  findInTree,
  formatTableTypeDictWithIcon,
  getTableTypeIconPath,
  getAssetIconPath,
  extractBaseTableName,
} from "@/utils/dm/utils";

const tableTypeDict = computed(() =>
  formatTableTypeDictWithIcon(dm_table_type.value || [])
);
import { handleTree } from "@/utils/anivia.js";
import { useDict } from "@/utils/dict.js";

const props = defineProps({
  form: Object,
  isRegister: Boolean,
  type: String,
  disabledValidation: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
});
const emit = defineEmits(["update:form"]);

const {
  dpp_connection,
  dm_table_type,
  table_name_case,
  dm_model_data_timeliness,
  dm_model_table_case,
  da_asset_type,
} = useDict(
  "dpp_connection",
  "dm_table_type",
  "table_name_case",
  "dm_model_data_timeliness",
  "dm_model_table_case",
  "da_asset_type"
);

const getValidationRules = (rules) => {
  if (props.disabledValidation) return [];
  return rules;
};

const userStore = useUserStore();
const createTypeList = ref([]);
let loading = ref(false);
const loadingList = ref(false);
const dppAssetList = ref([]);
const columnsByAssetTable = ref([]);
const tablesByDataSource = ref([]);

let layerLoading = ref(false);
let sectionLoading = ref(false);
let themeLoading = ref(false);
let dataLayerList = ref([]);
let dataSectionList = ref([]);
let themeDomainList = ref([]);
const namingRules = ref({});
const granularityOptions = ref([]);
const entityOptions = ref([]);
const isInitializing = ref(false);
const isResetting = ref(false);

const localForm = ref({
  ...props.form,
  datasourceId: props.form.datasourceId == -1 ? null : props.form.datasourceId,
  tableName: props.form.tableName == -1 ? null : props.form.tableName,
  sourceTableName: props.form.sourceTableName,
  isCustomized: props.form.id ? true : !!props.form.isCustomized,
  statisticsGranularity: Array.isArray(props.form.statisticsGranularity)
    ? props.form.statisticsGranularity.map(Number)
    : props.form.statisticsGranularity
    ? String(props.form.statisticsGranularity).split(",").map(Number)
    : [],
});

const tableCaseLabel = (value) =>
  table_name_case.value.find((item) => String(item.value) === String(value))
    ?.label || (String(value) === "1" ? "大写" : "小写");

const currentTableCaseLabel = computed(() =>
  tableCaseLabel(localForm.value.tableCase)
);

const nextTableCaseLabel = computed(() =>
  tableCaseLabel(String(localForm.value.tableCase) === "1" ? 2 : 1)
);

const currentPrefix = computed(() => {
  if (localForm.value.dataLayerId) {
    const layer = findInTree(dataLayerList.value, localForm.value.dataLayerId);
    if (layer && layer.prefixName) {
      return layer.prefixName;
    }
  }
  const context = {
    namingRules: namingRules.value[localForm.value.dataSectionId] || [],
  };
  const ruleTypeMap = {
    DIM: 1,
    DWD: localForm.value.businessType === "1" ? 3 : 2,
    DWS: 4,
  };
  const ruleType = ruleTypeMap[localForm.value.tableType];
  const rule =
    context.namingRules.find((r) => Number(r.type) === ruleType) ||
    context.namingRules[0];

  if (rule?.tableNamePrefix) {
    return rule.tableNamePrefix.endsWith("_")
      ? rule.tableNamePrefix
      : rule.tableNamePrefix + "_";
  }
  const map = {
    ODS: "ods_",
    ADS: "ads_",
    DIM: "dim_",
    DWD: "dwd_",
    DWS: "dws_",
  };
  return map[localForm.value.tableType] || "";
});

const currentPrefixFormatted = computed(() => {
  let pref = currentPrefix.value;
  return String(localForm.value.tableCase) === "1"
    ? pref.toUpperCase()
    : pref.toLowerCase();
});

const tableNameSuffix = computed({
  get() {
    let full = localForm.value.tableName || "";
    let pref = currentPrefix.value;
    if (pref && full.toLowerCase().startsWith(pref.toLowerCase())) {
      return full.substring(pref.length);
    }
    return full;
  },
  set(val) {
    localForm.value.isCustomized = true;
    let pref = currentPrefix.value;
    if (String(localForm.value.tableCase) === "1") {
      val = val.toUpperCase();
      pref = pref.toUpperCase();
    } else {
      val = val.toLowerCase();
      pref = pref.toLowerCase();
    }
    localForm.value.tableName = pref + val;
  },
});

// 监听前缀变化，如果用户已经自定义了表名，当层级切换导致前缀变化时，自动替换表名中的前缀
watch(
  () => currentPrefix.value,
  (newPref, oldPref) => {
    if (localForm.value.isCustomized && localForm.value.tableName) {
      let full = localForm.value.tableName;
      let isUpper = String(localForm.value.tableCase) === "1";
      let formattedOld = isUpper
        ? (oldPref || "").toUpperCase()
        : (oldPref || "").toLowerCase();
      let formattedNew = isUpper
        ? (newPref || "").toUpperCase()
        : (newPref || "").toLowerCase();

      if (formattedOld && full.startsWith(formattedOld)) {
        localForm.value.tableName =
          formattedNew + full.substring(formattedOld.length);
      } else if (formattedNew && !full.startsWith(formattedNew)) {
        localForm.value.tableName = formattedNew + full;
      }
    }
  }
);

function toggleTableCase() {
  if (props.disabled) return;
  localForm.value.tableCase = String(localForm.value.tableCase) === "1" ? 2 : 1;
  localForm.value.tableName =
    String(localForm.value.tableCase) === "1"
      ? String(localForm.value.tableName || "").toUpperCase()
      : String(localForm.value.tableName || "").toLowerCase();

  // 保持 isCustomized 状态不变，只做大小写转换
  generateModelName(null, false);
}

const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item };
    newItem.id = Number(item.id);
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

const fetchAllOptions = () => {
  layerLoading.value = true;
  const p1 = treeDataLayer()
    .then((res) => {
      const tree = res.data || res.rows || [];
      const processTree = (list) => {
        return list.map((item) => {
          const newItem = { ...item };
          newItem.id = Number(item.id);
          const abbreviation = item.engName || item.shortName;
          newItem.displayName = abbreviation
            ? `${item.name} / ${abbreviation}`
            : item.name;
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

  sectionLoading.value = true;
  const p2 = listDataSection({
    pageNum: 1,
    pageSize: 1000,
    validFlag: true,
  })
    .then((res) => {
      const list = res.data?.rows || res.data || res.rows || [];
      dataSectionList.value = formatTreeData(list);
    })
    .finally(() => {
      sectionLoading.value = false;
    });

  return Promise.all([p1, p2]);
};

const fetchThemeDomain = (dataSectionId) => {
  if (!dataSectionId) {
    themeDomainList.value = [];
    return Promise.resolve();
  }
  themeLoading.value = true;
  return listThemeDomain({
    dataSectionId: dataSectionId,
    validFlag: true,
  })
    .then((res) => {
      const tree = handleTree(
        res.data?.rows || res.data || res.rows || [],
        "id",
        "parentId"
      );
      themeDomainList.value = formatTreeData(tree);
    })
    .finally(() => {
      themeLoading.value = false;
    });
};

const fetchNamingRules = async (
  dataSectionId,
  tableType = null,
  businessType = null
) => {
  if (!dataSectionId) return;

  let targetType = null;
  if (tableType) {
    if (tableType === "DWD") {
      if (String(businessType) === "1") {
        targetType = 3;
      } else if (String(businessType) === "2") {
        targetType = 2;
      }
    } else {
      const typeMap = { DIM: 1, DWS: 4 };
      targetType = typeMap[tableType];
    }
  }

  try {
    const res = await listNamingRule({
      dataSectionId,
      type: targetType || undefined,
    });
    const newRules = res.data?.rows || res.rows || [];

    // 覆盖缓存
    namingRules.value[dataSectionId] = newRules;
  } catch (e) {
    console.error("获取命名规则失败", e);
  }
};

const fetchGranularityOptions = async (themeDomainId) => {
  if (!themeDomainId) {
    granularityOptions.value = [];
    return;
  }
  try {
    loading.value = true;
    const res = await listDmEntity({
      pageNum: 1,
      pageSize: 1000,
      themeDomainId,
      entityType: "1",
      objType: "1",
      validFlag: true,
    });
    const rows = res.data?.rows || res.data || res.rows || [];
    granularityOptions.value = rows.map((item) => ({
      label: item.name,
      value: Number(item.id),
      engName: item.engName,
    }));
  } catch (e) {
    console.error("获取统计粒度失败", e);
  } finally {
    loading.value = false;
  }
};

const fetchEntityOptions = async (themeDomainId, tableType) => {
  if (!themeDomainId || !tableType) {
    entityOptions.value = [];
    return;
  }
  try {
    loading.value = true;
    const isDIM = tableType === "DIM";
    const themeId = themeDomainId ? Number(themeDomainId) : undefined;
    const sectionId =
      localForm.value.dataSectionId && localForm.value.dataSectionId !== -1
        ? Number(localForm.value.dataSectionId)
        : undefined;

    const entityRes = await listDmEntityWithModelStatus({
      pageNum: 1,
      pageSize: 1000,
      dataSectionId: sectionId,
      themeDomainId: themeId,
      entityType: isDIM ? "1" : "2",
      validFlag: true,
    });

    const getRows = (res) => {
      if (!res) return [];
      const data = res.data || res;
      if (Array.isArray(data)) return data;
      if (data && typeof data === "object") {
        return (
          data.rows || data.list || (Array.isArray(data.data) ? data.data : [])
        );
      }
      return [];
    };

    const entityRows = getRows(entityRes);

    entityOptions.value = entityRows.map((item) => ({
      ...item,
      value: Number(item.id),
      name: item.name || item.chineseName || "",
      label: item.engName ? `${item.name}（${item.engName}）` : item.name,
      objType: String(item.objType || "1"),
      businessType: String(item.businessType || "1"),
      entityType: String(item.entityType || (isDIM ? "1" : "2")),
      hasCreatedModel: !!item.hasCreatedModel,
      dimensionCreated: !!item.hasCreatedModel,
      factCreated: !!item.hasCreatedModel,
      code: item.code,
    }));
  } catch (e) {
    console.error("获取业务实体失败", e);
  } finally {
    loading.value = false;
  }
};

const generateModelName = (initialData = null, force = false) => {
  if (isResetting.value || isInitializing.value) return;

  const row = initialData || localForm.value;

  const context = {
    namingRules: namingRules.value[row.dataSectionId] || [],
    businessSections: dataSectionList.value,
    themeList: themeDomainList.value,
    entityOptions: entityOptions.value,
    granularityOptions: granularityOptions.value,
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };

  if (!row.sourceTableName && row.tableName) {
    row.sourceTableName = extractBaseTableName(row, context);
  }

  const biz = findInTree(dataSectionList.value, row.dataSectionId);
  row.businessCategoryCode = biz?.code || "";
  const theme = findInTree(themeDomainList.value, row.themeDomainId);
  row.themeDomainCode = theme ? theme.code : "";

  // 处理事实维度表是否拼接主题域 (如果 themeDomainFlag 为 0, 则清空 themeDomainCode, 生成表名时不拼接主题域)
  if (
    biz &&
    biz.themeDomainFlag === 0 &&
    (row.tableType === "DIM" ||
      row.tableType === "DWD" ||
      row.tableType === "DWS")
  ) {
    row.themeDomainCode = "";
  } else if (biz && biz.themeDomainFlag === 1 && theme) {
    row.themeDomainCode = theme.code;
  }

  const { tableName, chineseName } = generateAssetTableNames(row, context);

  if (force || !row.isCustomized) {
    localForm.value.tableName = tableName;
    localForm.value.name = chineseName;
    if (force) {
      localForm.value.isCustomized = false;
    }
  }

  if (row.tableType === "ODS") {
    row.dataLayerId = null;
    row.dataSectionId = null;
    row.themeDomainId = null;
    row.dataTimeliness = null;
    row.statisticsGranularity = [];
  } else if (row.tableType === "ADS") {
    row.dataSectionId = null;
    row.themeDomainId = null;
    row.entityId = null;
    row.dataTimeliness = null;
    row.statisticsGranularity = [];
  }
};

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

const handleTableChange = (tableName) => {
  const selected = tablesByDataSource.value.find(
    (item) => item.tableName == tableName
  );
  if (!selected) return;
  localForm.value.sourceTableName = tableName;
  localForm.value.tableName = tableName;
  localForm.value.name = selected.tableComment || tableName;
  localForm.value.sourceTableComment = selected.tableComment || tableName;
  localForm.value.isCustomized = false;
  localForm.value.tableComment = selected.tableComment;
  columnsByAssetTable.value = [];
  generateModelName(null, true);
};

const handleDataLayerChange = (val) => {
  if (val) {
    const layer = findInTree(dataLayerList.value, val);
    if (layer) {
      const name = (layer.engName || layer.shortName || "").toUpperCase();
      const types = ["ODS", "DIM", "DWD", "DWS", "ADS"];
      const type = types.find((t) => name.includes(t)) || null;
      if (type && localForm.value.tableType !== type) {
        localForm.value.tableType = type;
        localForm.value.themeDomainId = null;
        localForm.value.themeDomainCode = "";
        localForm.value.statisticsGranularity = [];
        localForm.value.entityId = null;
        granularityOptions.value = [];
        entityOptions.value = [];
      }
    }
  }
  generateModelName(null, true);
};

const handleThemeDomainChange = async (val) => {
  localForm.value.themeDomainCode = "";
  localForm.value.statisticsGranularity = [];
  localForm.value.entityId = null;
  if (val) {
    const theme = findInTree(themeDomainList.value, val);
    localForm.value.themeDomainCode = theme ? theme.code : "";
    if (localForm.value.tableType === "DWS") {
      await fetchGranularityOptions(val);
    } else if (
      localForm.value.tableType === "DIM" ||
      localForm.value.tableType === "DWD"
    ) {
      await fetchEntityOptions(val, localForm.value.tableType);
    }
  } else {
    granularityOptions.value = [];
    entityOptions.value = [];
  }
  generateModelName(null, true);
};

const handleTimelinessChange = (val) => {
  generateModelName(null, true);
};

const handleTableCaseChange = (val) => {
  generateModelName(null, true);
};

const handleGranularityChange = (val) => {
  generateModelName(null, true);
};

const handleDataSectionChange = async (val) => {
  localForm.value.themeDomainId = null;
  localForm.value.themeDomainCode = "";
  localForm.value.statisticsGranularity = [];
  localForm.value.entityId = null;
  localForm.value.businessType = null;
  localForm.value.dataTimeliness = null;

  if (val) {
    try {
      const res = await getDataSection(val);
      const bizData = res.data || res;
      if (bizData) {
        localForm.value.businessCategoryCode = bizData.code || "";
        // 覆盖 dataSectionList 中的板块信息，保留其他板块
        const bizIndex = dataSectionList.value.findIndex((b) => b.id === val);
        if (bizIndex > -1) {
          dataSectionList.value[bizIndex] = {
            ...dataSectionList.value[bizIndex],
            ...bizData,
            displayName: dataSectionList.value[bizIndex].displayName,
          };
        }
      }
    } catch (error) {
      console.error("获取业务板块详情失败:", error);
    }

    await fetchNamingRules(
      val,
      localForm.value.tableType || "DWD",
      localForm.value.businessType
    );
    await fetchThemeDomain(val);

    if (localForm.value.dataTimeliness) {
      handleTimelinessChange(localForm.value.dataTimeliness);
    }
  } else {
    themeDomainList.value = [];
    granularityOptions.value = [];
    entityOptions.value = [];
    localForm.value.businessCategoryCode = "";
  }
  generateModelName(null, true);
};

const handleEntityChange = async (val, item) => {
  if (item) {
    localForm.value.businessType = item.businessType
      ? String(item.businessType)
      : null;

    if (item.dataSectionId && !localForm.value.dataSectionId) {
      localForm.value.dataSectionId = item.dataSectionId;
      await handleDataSectionChange(item.dataSectionId);
    }
    if (item.themeDomainId && !localForm.value.themeDomainId) {
      localForm.value.themeDomainId = item.themeDomainId;
      localForm.value.themeDomainCode = item.themeDomainCode || "";
    }

    if (localForm.value.tableType === "DWD" && localForm.value.dataSectionId) {
      await fetchNamingRules(
        localForm.value.dataSectionId,
        localForm.value.tableType,
        localForm.value.businessType
      );
      if (localForm.value.dataTimeliness) {
        handleTimelinessChange(localForm.value.dataTimeliness);
      }
    }
  } else {
    localForm.value.businessType = null;
  }
  generateModelName(null, true);
};

const handleTableNameInput = () => {
  localForm.value.isCustomized = true;
  const context = {
    namingRules: namingRules.value[localForm.value.dataSectionId] || [],
    businessSections: dataSectionList.value,
    themeList: themeDomainList.value,
    entityOptions: entityOptions.value,
    granularityOptions: granularityOptions.value,
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };
  localForm.value.sourceTableName = extractBaseTableName(
    localForm.value,
    context
  );
};

const handleTableTypeChange = async () => {
  localForm.value.dataLayerId = null;
  localForm.value.dataSectionId = null;
  localForm.value.themeDomainId = null;
  localForm.value.themeDomainCode = "";
  localForm.value.statisticsGranularity = [];
  localForm.value.entityId = null;
  localForm.value.businessType = null;
  localForm.value.dataTimeliness = null;

  granularityOptions.value = [];
  entityOptions.value = [];

  if (localForm.value.tableType) {
    const layer = findLayerByType(
      localForm.value.tableType,
      dataLayerList.value
    );
    if (layer) {
      localForm.value.dataLayerId = layer.id;
    }
  }

  if (localForm.value.dataSectionId) {
    try {
      await fetchNamingRules(
        localForm.value.dataSectionId,
        localForm.value.tableType,
        localForm.value.businessType
      );
      if (localForm.value.dataTimeliness) {
        handleTimelinessChange(localForm.value.dataTimeliness);
      }
    } catch (error) {
      console.error("获取命名规则失败:", error);
    }
  }
  generateModelName(null, true);
};

const findLayerByType = (type, tree) => {
  for (const node of tree) {
    const name = (node.engName || node.shortName || "").toUpperCase();
    if (name.includes(type.toUpperCase())) return node;
    if (node.children) {
      const result = findLayerByType(type, node.children);
      if (result) return result;
    }
  }
  return null;
};

watch(
  () => localForm.value,
  (newVal) => {
    emit("update:form", newVal);
  },
  { deep: true }
);

watch(
  () => props.form,
  (newVal) => {
    if (!newVal) return;
    const mappedVal = {
      ...newVal,
      datasourceId: newVal.datasourceId == -1 ? null : newVal.datasourceId,
      tableName: newVal.tableName == -1 ? null : newVal.tableName,
      statisticsGranularity: Array.isArray(newVal.statisticsGranularity)
        ? newVal.statisticsGranularity.map(Number)
        : newVal.statisticsGranularity
        ? String(newVal.statisticsGranularity).split(",").map(Number)
        : [],
    };
    if (!isEqual(localForm.value, mappedVal)) {
      localForm.value = {
        ...localForm.value,
        ...mappedVal,
        sourceTableName: mappedVal.sourceTableName,
        isCustomized: mappedVal.id ? true : !!mappedVal.isCustomized,
      };
      if (!isInitializing.value) {
        generateModelName(localForm.value.id ? localForm.value : null);
      }
    }
  },
  { deep: true, immediate: true }
);

onMounted(async () => {
  isInitializing.value = true;
  await fetchAllOptions();
  if (localForm.value.dataSectionId) {
    await fetchThemeDomain(localForm.value.dataSectionId);
  }
  if (localForm.value.themeDomainId) {
    await Promise.all([
      fetchGranularityOptions(localForm.value.themeDomainId),
      fetchEntityOptions(
        localForm.value.themeDomainId,
        localForm.value.tableType
      ),
    ]);
  }

  if (localForm.value.entityId && !localForm.value.businessType) {
    const entity = entityOptions.value.find(
      (e) => e.value === localForm.value.entityId
    );
    if (entity) {
      localForm.value.businessType = entity.businessType
        ? String(entity.businessType)
        : null;
    }
  }

  if (localForm.value.dataSectionId) {
    await fetchNamingRules(
      localForm.value.dataSectionId,
      localForm.value.tableType,
      localForm.value.businessType
    );
  }

  isInitializing.value = false;

  if (
    localForm.value.id &&
    localForm.value.tableName &&
    !localForm.value.sourceTableName
  ) {
    const context = {
      namingRules: namingRules.value[localForm.value.dataSectionId] || [],
      businessSections: dataSectionList.value,
      themeList: themeDomainList.value,
      entityOptions: entityOptions.value,
      granularityOptions: granularityOptions.value,
      timelinessDict: dm_model_data_timeliness.value || [],
      tableTypeDict: dm_table_type.value || [],
    };
    localForm.value.sourceTableName = extractBaseTableName(
      localForm.value,
      context
    );
  }
});
</script>
