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
  <div class="app-container logical-edit" v-loading="loading">
    <div class="steps-card">
      <qt-steps
        v-model:active-step="activeStep"
        :steps="steps"
        :clickable="false"
      />
    </div>
    <div class="content-card">
      <el-form
        v-show="activeStep === 0"
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="column-form"
      >
        <div class="h2-titles row-full">基础信息</div>
        <el-form-item label="业务板块" prop="dataSectionId">
          <data-section-select
            v-model="form.dataSectionId"
            :options="options.businessSections"
            :loading="optionLoading.businessSections"
            :disabled="!!form.id"
            @change="handleDataSectionChange"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="主题域" prop="themeDomainId">
          <el-tree-select
            v-model="form.themeDomainId"
            :data="options.themes"
            :loading="optionLoading.themes"
            :props="treeSelectProps"
            node-key="id"
            value-key="id"
            check-strictly
            filterable
            clearable
            :disabled="!!form.id"
            placeholder="请选择主题域"
            @change="handleThemeDomainChange"
          />
        </el-form-item>
        <el-form-item :label="'业务活动'" prop="entityId">
          <business-entity-selector
            v-model="form.entityId"
            mode="activity"
            allow-created
            :data="options.businessActivities"
            :loading="optionLoading.entities"
            :disabled="!!form.id"
            placeholder="请选择业务活动"
            @change="handleBusinessActivityChange"
            @search="handleEntitySearch"
          />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-input
            :model-value="businessTypeLabel"
            readonly
            disabled
            placeholder="请选择事实类型"
          />
        </el-form-item>

        <el-form-item label="数据时效" prop="dataTimeliness">
          <el-radio-group v-model="form.dataTimeliness">
            <el-radio
              v-for="item in dm_model_data_timeliness"
              :key="item.value"
              :value="String(item.value)"
              @change="handleDataTimelinessChange"
              >{{ item.label }}</el-radio
            >
          </el-radio-group>
          <div
            v-if="duplicateWarningVisible && duplicateWarning"
            class="el-form-item__error timeliness-warning"
            role="alert"
          >
            {{ duplicateWarning }}
          </div>
        </el-form-item>

        <el-form-item :label="'事实逻辑表名'" prop="tableName">
          <el-input v-model="form.tableName" placeholder="请输入英文表名">
            <template #prepend
              ><span class="table-name-prefix">{{
                tablePrefix
              }}</span></template
            >
            <template #append>
              <el-tooltip
                :content="`切换为${nextTableCaseLabel}`"
                placement="top"
              >
                <el-button
                  type="primary"
                  native-type="button"
                  class="case-toggle"
                  @click="toggleTableCase"
                >
                  {{ currentTableCaseLabel }}
                </el-button>
              </el-tooltip>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="中文名称" prop="chineseName">
          <el-input
            v-model="form.chineseName"
            maxlength="50个字符"
            placeholder="请输入中文名称"
          />
        </el-form-item>
        <el-form-item label="标准类型" prop="documentType">
          <el-select
            v-model="form.documentType"
            clearable
            placeholder="请选择标准类型"
            @change="fetchSecondLevelDocs"
          >
            <el-option
              v-for="item in dp_document_type"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标准登记" prop="documentId">
          <el-select
            v-model="form.documentId"
            clearable
            placeholder="请选择标准登记"
          >
            <el-option
              v-for="item in secondLevelDocs"
              :key="item.value"
              :label="item.label"
              :value="Number(item.value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="contact">
          <el-tree-select
            v-model="form.contact"
            :data="options.owners"
            :props="ownerTreeProps"
            value-key="userId"
            filterable
            check-strictly
            clearable
            placeholder="请选择负责人"
            @change="handleOwnerChange"
          />
        </el-form-item>
        <el-form-item label="联系电话"
          ><el-input
            v-model="form.contactNumber"
            disabled
            placeholder="请输入联系电话"
        /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="1">启用</el-radio>
            <el-radio value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" class="row-full">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            show-word-limit
            maxlength="256个字符"
            :placeholder="'请输入业务活动、事件或流程口径等描述'"
          />
        </el-form-item>
      </el-form>

      <div v-show="activeStep === 1">
        <div class="h2-titles mb15">属性字段设计</div>
        <div class="field-toolbar">
          <div>
            <el-button type="primary" plain icon="Plus" @click="addField"
              >新增字段</el-button
            >

            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="openImportLogicalTableDialog"
              >从逻辑表引入</el-button
            >

            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="openSqlParseDialog"
              >SQL解析</el-button
            >
            <el-button
              type="danger"
              plain
              :disabled="!selectedFields.length"
              @click="removeSelectedFields"
              icon="Delete"
            >
              批量删除
            </el-button>
          </div>
          <!-- 字段搜索框，左侧放大镜图标参考目录树 DeptTree 组件的 prefix-icon="Search" 实现 -->
          <el-input
            v-model="keyword"
            clearable
            placeholder="请输入字段中文/英文名称"
            class="field-search"
            prefix-icon="Search"
          />
        </div>
        <el-table
          class="field-design-table"
          :data="visibleFields"
          stripe
          height="490"
          scrollbar-always-on
          @selection-change="selectedFields = $event"
        >
          <el-table-column
            type="selection"
            width="45"
            :selectable="isFieldSelectable"
          />
          <el-table-column type="index" label="编号" width="55" />
          <el-table-column label="字段英文名称" min-width="190">
            <template #default="{ row }"
              ><el-input
                v-model="row.fieldName"
                placeholder="请输入字段英文名称"
            /></template>
          </el-table-column>
          <el-table-column label="字段中文名称" min-width="170">
            <template #default="{ row }"
              ><el-input
                v-model="row.fieldComment"
                placeholder="请输入字段中文名"
            /></template>
          </el-table-column>
          <el-table-column label="数据类型" width="145">
            <template #default="{ row }">
              <el-select
                v-model="row.dataType"
                :disabled="row.isPrimary"
                filterable
                placeholder="请选择数据类型"
                @change="handleDataTypeChange(row)"
              >
                <el-option
                  v-for="item in column_type"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </template>
          </el-table-column>

          <el-table-column :label="'字段类别'" width="130">
            <template #default="{ row }"
              ><el-select
                v-model="row.columnCat"
                :disabled="row.isPrimary"
                placeholder="请选择字段类别"
                @change="handleColumnCategoryChange(row)"
                ><el-option
                  v-for="item in getColumnCategoryOptions(row)"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value" /></el-select
            ></template>
          </el-table-column>
          <el-table-column label="关联维度" min-width="300">
            <template #default="{ row }">
              <div class="dimension-relation-cell">
                <span
                  v-if="
                    !row.dimensionRelations?.length &&
                    String(row.columnCat) !== '2'
                  "
                  >-</span
                >
                <qt-collapse-tag-list
                :tags="row.dimensionRelations || []"
                label-key="dimensionRole"
                :action-text="String(row.columnCat) === '2' ? '关联维度' : ''"
                action-icon="Plus"
                @remove="handleDimensionRelationRemove(row, $event.index)"
                @tag-click="handleDimensionRelationTagClick(row, $event)"
                @action="openDimensionRelationDialog(row)"
              />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="属性长度" width="180"
            ><template #default="{ row }"
              ><el-input-number
                v-model="row.columnLength"
                :min="
                  String(row.dataType || '').toUpperCase() === 'NUMBER' ? 1 : 0
                "
                controls-position="right"
                placeholder="请输入属性长度" /></template
          ></el-table-column>
          <el-table-column label="小数位数" width="180"
            ><template #default="{ row }"
              ><el-input-number
                :disabled="
                  !['DECIMAL', 'NUMBER', 'NUMERIC', 'FLOAT', 'DOUBLE'].includes(
                    String(row.dataType || '').toUpperCase()
                  )
                "
                :step="1"
                step-strictly
                v-model="row.columnScale"
                style="width: 100%"
                controls-position="right"
                :min="0"
                :max="100"
                placeholder="请输入小数位数" /></template
          ></el-table-column>
          <el-table-column label="默认值" width="130"
            ><template #default="{ row }"
              ><el-input
                v-model="row.defaultValue"
                placeholder="请输入默认值" /></template
          ></el-table-column>
          <el-table-column label="字段约束" width="260">
            <template #default="{ row }">
              <el-select
                v-model="row.constraints"
                multiple
                collapse-tags-tooltip
                clearable
                :disabled="row.isPrimary"
                placeholder="请选择字段约束"
              >
                <el-option
                  v-for="item in fieldConstraintOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="标准数据元" width="190">
            <template #default="{ row }">
              <el-select
                v-model="row.dataElemId"
                filterable
                clearable
                placeholder="请选择标准数据元"
                @change="handleStandardDataElementChange(row, $event)"
              >
                <el-option
                  v-for="item in options.dataElements"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="标准代码表" width="190">
            <template #default="{ row }">
              <el-select
                v-model="row.dataElemCodeId"
                filterable
                clearable
                placeholder="请选择标准代码表"
                @change="handleStandardCodeTableChange(row, $event)"
              >
                <el-option
                  v-for="item in options.codeTables"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }"
              ><el-button
                link
                type="danger"
                icon="Delete"
                :disabled="row.isPrimary"
                @click="removeField(row)"
                >删除</el-button
              ></template
            >
          </el-table-column>
        </el-table>
      </div>

      <div class="button-style">
        <el-button @click="backToList">返回列表</el-button>
        <el-button v-if="activeStep === 1" @click="activeStep = 0"
          >上一步</el-button
        >
        <el-button v-if="activeStep === 0" type="primary" @click="nextStep"
          >下一步</el-button
        >
        <el-button v-else type="primary" @click="submit">保存并返回</el-button>
      </div>
    </div>

    <import-logical-table-dialog
      ref="importLogicalTableDialogRef"
      @success="handleImportLogicalTableSuccess"
    />

    <sql-parse-dialog ref="sqlParseDialogRef" @success="handleSqlParseSuccess" />

    <dimension-relation-dialog
      ref="dimensionRelationDialogRef"
      targetType="DWD"
      @success="handleDimensionRelationSuccess"
    />
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { useRoute, useRouter } from "vue-router";
import BusinessEntitySelector from "@/views/dm/model/components/businessEntitySelector.vue";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import ImportLogicalTableDialog from "@/views/dm/model/components/importLogicalTableDialog.vue";
import SqlParseDialog from "@/views/dm/model/components/sqlParseDialog.vue";
import DimensionRelationDialog from "@/views/dm/model/components/dimensionRelationDialog.vue";
import {
  getLogicalModel,
  listDmModel,
  saveLogicalModel,
  generateDefaultColumns,
  hasCreatedModel,
} from "@/api/dm/model/model";
import { listModelColumn } from "@/api/dm/model/column";
import {
  listDataSection,
  listNamingRule,
} from "@/api/dm/dataSection/dataSection";
import {
  listDmEntity,
  listDmEntityWithModelStatus,
} from "@/api/dm/entity/entity";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { deptUserTree } from "@/api/system/system/user";
import { getDpDataElemList } from "@/api/dp/dataElem/dataElem";
import { listDpDocument } from "@/api/dp/document/document";
import {
  generateAssetTableNames,
  getDefaultLengthAndScale,
} from "@/utils/dm/utils";

const { proxy } = getCurrentInstance();
const {
  dwd_column_cat,
  dm_model_data_timeliness,
  dm_model_table_case,
  column_type,
  dp_document_type,
  dm_table_type,
} = proxy.useDict(
  "dwd_column_cat",
  "dm_model_data_timeliness",
  "dm_model_table_case",
  "column_type",
  "dp_document_type",
  "dm_table_type"
);
const route = useRoute();
const router = useRouter();
const formRef = ref(null);
const loading = ref(false);
const activeStep = ref(0);
const lastGeneratedEntityId = ref(null);
const keyword = ref("");
const selectedFields = ref([]);
const duplicateWarning = ref("");
const duplicateWarningVisible = ref(false);

const isApplication = false;
const steps = [{ title: "基础信息" }, { title: "属性字段设计" }];
const fieldConstraintOptions = [
  { label: "非空", value: "NOT_NULL" },
  { label: "唯一性", value: "UNIQUE" },
];
const constraintRemarkPrefix = "__FIELD_CONSTRAINTS__=";
const treeSelectProps = {
  value: "id",
  label: "displayName",
  children: "children",
};
const ownerTreeProps = {
  value: "userId",
  label: "nickName",
  children: "children",
};
const secondLevelDocs = ref([]);
const namingRuleList = ref([]);
const lastTimelinessSuffix = ref("");

const options = reactive({
  businessSections: [],
  businessActivities: [],
  businessObjects: [],
  themes: [],
  themeGroups: [],
  owners: [],
  dataElements: [],
  codeTables: [],
});
const optionLoading = reactive({
  businessSections: false,
  themes: false,
  entities: false,
});
const form = reactive({
  id: null,
  dataSectionId: null,
  themeDomainId: null,
  entityId: null,
  entityType: "2",
  objType: "1",
  businessType: null,
  tableCase: "1",
  dataTimeliness: "1",
  tableName: "",
  chineseName: "",
  contact: null,
  contactNumber: "",
  status: "0",
  description: "",
  documentType: "",
  documentId: null,
  fields: [],
});

const businessTypeLabel = computed(() => {
  if (!form.entityId) return "";
  return String(form.businessType) === "2" ? "业务流程" : "业务事件";
});
const tablePrefix = computed(() => {
  const prefix = "dwd_";
  return String(form.tableCase) === "1" ? prefix.toUpperCase() : prefix;
});
const tableCaseLabel = (value) =>
  dm_model_table_case.value.find((item) => String(item.value) === String(value))
    ?.label || (String(value) === "1" ? "大写" : "小写");
const currentTableCaseLabel = computed(() => tableCaseLabel(form.tableCase));
const nextTableCaseLabel = computed(() =>
  tableCaseLabel(form.tableCase === "1" ? "2" : "1")
);
const rules = {
  dataSectionId: [
    { required: true, message: "请选择业务板块", trigger: "change" },
  ],
  entityId: [{ required: true, message: "请选择业务活动", trigger: "change" }],

  themeDomainId: [
    { required: true, message: "请选择主题域", trigger: "change" },
  ],
  dataTimeliness: [
    { required: true, message: "请选择数据时效", trigger: "change" },
  ],
  tableName: [
    { required: true, message: "请输入表名", trigger: "blur" },
    {
      pattern: /^[A-Za-z][A-Za-z0-9_]*$/,
      message: "仅允许字母、数字或下划线，且首字符必须为字母",
      trigger: "blur",
    },
  ],
  chineseName: [{ required: true, message: "请输入中文名称", trigger: "blur" }],
};
const columnCategoryOptions = computed(() => {
  return dwd_column_cat.value;
});
const visibleFields = computed(() => {
  const value = keyword.value.trim().toLowerCase();
  return value
    ? form.fields.filter((item) =>
        `${item.fieldName || ""}${item.fieldComment || ""}`
          .toLowerCase()
          .includes(value)
      )
    : form.fields;
});

function responseRows(response) {
  return response?.data?.rows || response?.data || response?.rows || [];
}

function isEnabled(item) {
  return item.validFlag !== false && String(item.validFlag) !== "0";
}

function formatTreeData(list = []) {
  return list.map((item) => {
    const abbreviation = item.engName || item.shortName;
    return {
      ...item,
      id: Number(item.id),
      displayName: abbreviation ? `${item.name} / ${abbreviation}` : item.name,
      children: item.children?.length
        ? formatTreeData(item.children)
        : undefined,
    };
  });
}

function findTreeNode(nodes, predicate) {
  for (const node of nodes || []) {
    if (predicate(node)) return node;
    const found = findTreeNode(node.children, predicate);
    if (found) return found;
  }
  return null;
}

async function loadBusinessSections() {
  optionLoading.businessSections = true;
  try {
    const response = await listDataSection({
      pageNum: 1,
      pageSize: 1000,
      validFlag: true,
    });
    options.businessSections = formatTreeData(responseRows(response))
      .filter(isEnabled)
      .sort(
        (a, b) => new Date(b.createTime || 0) - new Date(a.createTime || 0)
      );
  } finally {
    optionLoading.businessSections = false;
  }
}

function collectTreeNodes(nodes = []) {
  return nodes.flatMap((item) => [
    item,
    ...collectTreeNodes(item.children || []),
  ]);
}

function decorateThemeTree(nodes, dataSection) {
  return (nodes || []).map((item) => ({
    ...item,
    id: Number(item.id),
    dataSectionId: Number(dataSection.id),
    displayName: item.engName ? `${item.name} / ${item.engName}` : item.name,
    children: item.children?.length
      ? decorateThemeTree(item.children, dataSection)
      : undefined,
  }));
}

function refreshThemeOptions() {
  if (form.dataSectionId) {
    options.themes =
      options.themeGroups.find(
        (item) => Number(item.dataSectionId) === Number(form.dataSectionId)
      )?.children || [];
    return;
  }
  options.themes = options.themeGroups;
}

async function loadThemes() {
  optionLoading.themes = true;
  try {
    const dataSections = collectTreeNodes(options.businessSections);
    const responses = await Promise.allSettled(
      dataSections.map((item) =>
        listThemeDomain({ dataSectionId: item.id, validFlag: true })
      )
    );
    options.themeGroups = responses.flatMap((result, index) => {
      if (result.status !== "fulfilled") return [];
      const dataSection = dataSections[index];
      const children = decorateThemeTree(
        proxy.handleTree(responseRows(result.value), "id", "parentId"),
        dataSection
      );
      if (!children.length) return [];
      return [
        {
          id: `data-section-${dataSection.id}`,
          dataSectionId: Number(dataSection.id),
          displayName: dataSection.displayName,
          disabled: true,
          children,
        },
      ];
    });
    refreshThemeOptions();
  } finally {
    optionLoading.themes = false;
  }
}

/**
 * 加载业务活动实体
 * @param {string} [entitySubtypes] 实体子类型，逗号拼接的 activity:x token
 */
async function loadEntities(entitySubtypes) {
  optionLoading.entities = true;
  try {
    const entityResponse = await listDmEntityWithModelStatus({
      pageNum: 1,
      pageSize: 1000,
      validFlag: true,
      entityType: "2",
      entitySubtypes: entitySubtypes || undefined,
      dataSectionId: form.dataSectionId || undefined,
      themeDomainId: form.themeDomainId || undefined,
    });
    options.businessActivities = normalizeBusinessActivities(
      responseRows(entityResponse)
    );
  } finally {
    optionLoading.entities = false;
  }
}

/**
 * 选择器左侧类型切换：携带 entitySubtypes 重新加载
 * @param {Object} param
 * @param {string} param.entitySubtypes
 */
function handleEntitySearch({ entitySubtypes }) {
  return loadEntities(entitySubtypes);
}

function normalizeBusinessActivities(entityRows) {
  return entityRows
    .filter((item) => item.validFlag !== false && item.validFlag !== "0")
    .map((item) => ({
      value: Number(item.id),
      name: item.name,
      code: item.engName || "",
      label: item.engName ? `${item.name}（${item.engName}）` : item.name,
      businessType: String(item.businessType || "1"),
      entityType: "2",
      dataSectionId:
        item.dataSectionId == null ? null : Number(item.dataSectionId),
      themeDomainId:
        item.themeDomainId == null ? null : Number(item.themeDomainId),
      hasCreatedModel: !!item.hasCreatedModel,
      factCreated: !!item.hasCreatedModel,
      createdDataTimeliness: item.modelList
        ? item.modelList
            .filter((row) => !form.id || String(row.id) !== String(form.id))
            .map((row) => String(row.dataTimeliness))
        : [],
    }));
}

async function fetchSecondLevelDocs(type, preserveSelection = false) {
  if (!type) {
    secondLevelDocs.value = [];
    if (!preserveSelection) form.documentId = null;
    return;
  }
  const selected = preserveSelection ? form.documentId : null;
  try {
    const response = await listDpDocument({ type });
    secondLevelDocs.value = responseRows(response).map((item) => ({
      label: item.name,
      value: item.id,
    }));
    form.documentId = selected;
  } catch {
    secondLevelDocs.value = [];
    if (!preserveSelection) form.documentId = null;
  }
}

async function fetchNamingRules(dataSectionId) {
  if (!dataSectionId) return;
  try {
    const response = await listNamingRule({
      dataSectionId,
      type: form.businessType === "2" ? "2" : "3",
    });
    namingRuleList.value = responseRows(response);
  } catch {
    namingRuleList.value = [];
  }
}

function clearDuplicateWarning() {
  duplicateWarning.value = "";
  duplicateWarningVisible.value = false;
}

async function handleDataSectionChange() {
  clearDuplicateWarning();
  form.themeDomainId = null;
  form.entityId = null;
  options.businessObjects = [];
  options.businessActivities = [];
  refreshThemeOptions();
  await fetchNamingRules(form.dataSectionId);
  await loadEntities();
}

async function handleThemeDomainChange() {
  clearDuplicateWarning();
  form.entityId = null;
  form.businessType = null;
  const theme = findTreeNode(
    options.themes,
    (item) => Number(item.id) === Number(form.themeDomainId)
  );
  if (theme?.dataSectionId) form.dataSectionId = theme.dataSectionId;
  refreshThemeOptions();
  options.businessActivities = [];
  options.businessObjects = [];
  await loadEntities();
}

async function handleBusinessActivityChange(value, item) {
  clearDuplicateWarning();
  const activity =
    item ||
    options.businessActivities.find(
      (option) => Number(option.value) === Number(value)
    );
  form.businessType = activity?.businessType || "1";
  if (activity) {
    if (!form.id)
      form.chineseName = `${String(activity.name || "").trim()}事实逻辑表`;
    form.dataSectionId = activity.dataSectionId;
    form.themeDomainId = activity.themeDomainId;
    await fetchNamingRules(form.dataSectionId);
    updatePrimaryFieldDefaults(activity);
    generateFactTableName(activity);
    warnFactDuplicate(activity);
    refreshThemeOptions();
    await loadEntities();
  }
}

function updatePrimaryFieldDefaults(item) {
  if (form.id || !item) return;
  const primaryField = form.fields.find(
    (field) => field.isPrimary || field.primaryKey
  );
  if (!primaryField) return;
  const entityCode = String(item.code || item.engName || "")
    .trim()
    .replace(/[^A-Za-z0-9_]/g, "_")
    .replace(/^_+|_+$/g, "")
    .toLowerCase();
  if (!entityCode) return;
  primaryField.fieldName = `${entityCode}_id`;
  primaryField.fieldComment = `${item.name || ""}ID`;
}

function generateFactTableName(item) {
  if (!item) return;

  // 依据 utils 的统一 DWD 命名规则生成表名 (分层前缀 + 主题域 + 业务事件/业务流程 + 时效)
  const context = {
    namingRules: namingRuleList.value || [],
    themeList: options.themes || [],
    entityOptions: options.businessActivities || [],
    granularityOptions: [],
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };

  const row = {
    tableType: "DWD",
    tableCase: form.tableCase,
    businessType: String(form.businessType || "1"),
    themeDomainId: form.themeDomainId,
    entityId: item.value ?? item.id,
    dataTimeliness: form.dataTimeliness,
  };

  const { tableName, chineseName } = generateAssetTableNames(row, context);

  // 中文名与 utils 统一规则保持一致
  form.chineseName = chineseName || form.chineseName;

  // 去掉固定的分层前缀，剩余部分作为可编辑的表英文名 (表前缀在输入框 prepend 展示)
  const pref = tablePrefix.value;
  let suffix = tableName || "";
  if (pref && suffix.toLowerCase().startsWith(pref.toLowerCase())) {
    suffix = suffix.substring(pref.length);
  }
  lastTimelinessSuffix.value = getTimelinessSuffix(
    namingRuleList.value[0] || {}
  );
  form.tableName = suffix || "";
}

function getTimelinessSuffix(rule = namingRuleList.value[0] || {}) {
  const suffixMap = {
    1: rule.dayPrefix || "",
    2: rule.hourPrefix || "",
    3: rule.minutesPrefix || "",
  };
  return String(suffixMap[String(form.dataTimeliness)] || "").trim();
}

function warnFactDuplicate(
  item = options.businessActivities.find(
    (option) => Number(option.value) === Number(form.entityId)
  )
) {
  clearDuplicateWarning();
  if (item?.createdDataTimeliness?.includes(String(form.dataTimeliness))) {
    duplicateWarning.value =
      "同业务活动、同数据时效下已创建事实逻辑表，建议修改。";
  }
}

function handleDataTimelinessChange() {
  warnFactDuplicate();
  const item = options.businessActivities.find(
    (option) => Number(option.value) === Number(form.entityId)
  );
  if (item) generateFactTableName(item);
}

function handleOwnerChange(value) {
  const owner = findTreeNode(
    options.owners,
    (item) => Number(item.userId) === Number(value)
  );
  form.contactNumber = owner?.phonenumber || "";
}

function toggleTableCase() {
  form.tableCase = form.tableCase === "1" ? "2" : "1";
  form.tableName =
    form.tableCase === "1"
      ? String(form.tableName || "").toUpperCase()
      : String(form.tableName || "").toLowerCase();
}

function normalizeOwnerId(value) {
  if (value == null || value === "") return null;
  const numericValue = Number(value);
  if (Number.isFinite(numericValue)) return numericValue;
  const owner = findTreeNode(options.owners, (item) => item.nickName === value);
  return owner?.userId ?? value;
}

function handleColumnCategoryChange(row) {
  row.pkFlag = row.columnCat === "1" ? "1" : "0";
  if (row.pkFlag === "1") row.constraints = ["NOT_NULL", "UNIQUE"];
}

function getColumnCategoryOptions(row) {
  if (!row.isPrimary)
    return columnCategoryOptions.value.filter(
      (item) => String(item.value) !== "1"
    );
  return columnCategoryOptions.value;
}

function isFieldSelectable(row) {
  return !row.isPrimary;
}

function getDefaultColumnCategory(dataType) {
  return /^(DATE|DATETIME2?|DATETIMEOFFSET|TIMESTAMP|TIME)(?:\b|\()/i.test(
    String(dataType || "").trim()
  )
    ? "4"
    : "2";
}

function handleDataTypeChange(row) {
  const defaults = getDefaultLengthAndScale(row.dataType);
  row.columnLength = defaults.columnLength;
  row.columnScale = defaults.columnScale;
  if (!row.isPrimary) {
    const defaultCategory = getDefaultColumnCategory(row.dataType);
    if (defaultCategory === "4" || String(row.columnCat) === "4") {
      row.columnCat = defaultCategory;
    }
  }
}

function applyStandardField(row, item) {
  if (!item) return;
  // 选完标准数据元/代码表后，不再覆盖字段中英文名称
  // row.fieldName = item.engName || item.code || row.fieldName;
  // row.fieldComment = item.name || row.fieldComment;
  if (item.columnType && row.dataType !== item.columnType) {
    row.dataType = item.columnType;
    handleDataTypeChange(row);
  }
}

async function handleStandardDataElementChange(row, value) {
  if (!value) return;
  applyStandardField(
    row,
    options.dataElements.find((item) => Number(item.id) === Number(value))
  );
}

async function handleStandardCodeTableChange(row, value) {
  if (!value) return;
  applyStandardField(
    row,
    options.codeTables.find((item) => Number(item.id) === Number(value))
  );
}

function createField(isPrimary = false) {
  const dataType = isPrimary ? "NUMBER" : "VARCHAR";
  const defaults = getDefaultLengthAndScale(dataType);
  return {
    id: `new-${Date.now()}-${Math.random()}`,
    isPrimary,
    fieldName: "",
    fieldComment: "",
    description: "",
    dataType,
    columnCat: isPrimary ? "1" : "2",
    pkFlag: isPrimary ? "1" : "0",
    primaryKey: isPrimary,
    nullableFlag: isPrimary ? "1" : "0",
    constraints: isPrimary ? ["NOT_NULL", "UNIQUE"] : [],
    source: "",
    remark: "",
    dataElemId: null,
    dataElemCodeId: null,
    columnLength: isPrimary ? 19 : defaults.columnLength,
    columnScale: isPrimary ? 0 : defaults.columnScale,
    defaultValue: "",
    dimensionRelations: [], // 用于存储多个关联维度
  };
}

function addField() {
  form.fields.push(createField(false));
}

function removeField(row) {
  if (row.isPrimary) return;
  form.fields = form.fields.filter((item) => item.id !== row.id);
}

function removeSelectedFields() {
  const selectedIds = new Set(
    selectedFields.value
      .filter((item) => !item.isPrimary)
      .map((item) => item.id)
  );
  form.fields = form.fields.filter((item) => !selectedIds.has(item.id));
}

function normalizeLogicalFields(fields) {
  // 按照 sortOrder 进行升序排序（如果有 sortOrder），否则保持原顺序
  const sortedFields = [...fields].sort((a, b) => {
    if (a.sortOrder != null && b.sortOrder != null) {
      return a.sortOrder - b.sortOrder;
    }
    return 0;
  });
  const normalized = [...sortedFields];
  const primaryIndex = normalized.findIndex(
    (field) => String(field.pkFlag) === "1" || String(field.columnCat) === "1"
  );
  if (primaryIndex > 0)
    normalized.unshift(normalized.splice(primaryIndex, 1)[0]);
  if (primaryIndex < 0) normalized.unshift(createField(true));
  return normalized.map((field, index) => ({
    ...field,
    dataType:
      field.dataType ||
      field.columnType ||
      (index === 0 ? "NUMBER" : "VARCHAR"),
    isPrimary: index === 0,
    columnCat:
      index === 0
        ? "1"
        : !field.columnCat || String(field.columnCat) === "1"
        ? getDefaultColumnCategory(field.dataType || field.columnType)
        : String(field.columnCat),
    pkFlag: index === 0 ? "1" : "0",
    primaryKey: index === 0,
    constraints:
      index === 0
        ? ["NOT_NULL", "UNIQUE"]
        : field.constraints || parseFieldConstraints(field),
  }));
}

function parseFieldConstraints(field) {
  const constraints = [];
  if (String(field.nullableFlag) === "1") constraints.push("NOT_NULL");
  const match = String(field.remark || "").match(
    /__FIELD_CONSTRAINTS__=([^;]*);?/
  );
  if (match?.[1]) {
    match[1].split(",").forEach((value) => {
      if (value && !constraints.includes(value)) constraints.push(value);
    });
  }
  if (String(field.pkFlag) === "1" && !constraints.includes("UNIQUE"))
    constraints.push("UNIQUE");
  return constraints;
}

function buildConstraintRemark(field) {
  const originalRemark = String(field.remark || "").replace(
    /__FIELD_CONSTRAINTS__=[^;]*;?\s*/,
    ""
  );
  return field.constraints?.length
    ? `${constraintRemarkPrefix}${field.constraints.join(
        ","
      )};${originalRemark}`
    : originalRemark;
}

function validateFields() {
  if (!form.fields.length) {
    ElMessage.warning("请至少添加一个字段");
    return false;
  }
  const names = new Set();
  for (let index = 0; index < form.fields.length; index += 1) {
    const field = form.fields[index];
    const rowNumber = index + 1;
    const fieldName = String(field.fieldName || "").trim();
    if (!fieldName) {
      ElMessage.warning(`第${rowNumber}行字段名称不能为空`);
      return false;
    }
    if (!/^[A-Za-z][A-Za-z0-9_]*$/.test(fieldName)) {
      ElMessage.warning(
        `第${rowNumber}行字段英文名称只能包含字母、数字或下划线，且首字符必须为字母`
      );
      return false;
    }
    const normalizedName = fieldName.toLowerCase();
    if (names.has(normalizedName)) {
      ElMessage.warning(`字段名称“${fieldName}”不能重复`);
      return false;
    }
    names.add(normalizedName);
    if (!String(field.fieldComment || "").trim()) {
      ElMessage.warning(`第${rowNumber}行字段中文名称不能为空`);
      return false;
    }
    if (!field.dataType) {
      ElMessage.warning(`第${rowNumber}行数据类型不能为空`);
      return false;
    }
    if (String(field.dataType).toUpperCase() === "NUMBER") {
      if (field.columnLength != null && Number(field.columnLength) < 0) {
        ElMessage.warning(`第${rowNumber}行 NUMBER 精度必须大于 0`);
        return false;
      }
      const precision =
        Number(field.columnLength) > 0 ? Number(field.columnLength) : 19;
      const scale = field.columnScale == null ? 0 : Number(field.columnScale);
      if (scale < 0 || scale > precision) {
        ElMessage.warning(
          `第${rowNumber}行 NUMBER 小数位数必须在 0 到精度之间`
        );
        return false;
      }
      field.columnLength = precision;
      field.columnScale = scale;
    }
    if (!isApplication && !field.columnCat) {
      ElMessage.warning(`第${rowNumber}行字段类别不能为空`);
      return false;
    }
    field.fieldName = fieldName;
    field.fieldComment = String(field.fieldComment).trim();
  }
  {
    const primaryFields = form.fields.filter(
      (field) => String(field.pkFlag) === "1" && String(field.columnCat) === "1"
    );
    if (primaryFields.length !== 1 || !form.fields[0].isPrimary) {
      ElMessage.warning(`${"事实表"}必须有且只能有一个主键字段`);
      return false;
    }
  }
  return true;
}

const importLogicalTableDialogRef = ref(null);

function openImportLogicalTableDialog() {
  importLogicalTableDialogRef.value?.open({ id: form.id });
}

function handleImportLogicalTableSuccess(selectedColumns) {
  let addedCount = 0;
  selectedColumns.forEach((col) => {
    const newFieldName = col.engName || col.fieldName || "";
    if (!newFieldName) return;

    // Check if the fieldName already exists in form.fields
    const exists = form.fields.find(
      (f) =>
        String(f.fieldName || "").toLowerCase() ===
        String(newFieldName).toLowerCase()
    );
    if (!exists) {
      const newField = createField(false);
      newField.fieldName = newFieldName;
      newField.fieldComment = col.cnName || col.fieldComment || "";
      newField.dataType = col.columnType || col.dataType || "VARCHAR";
      const defaults = getDefaultLengthAndScale(newField.dataType);
      newField.columnCat = getDefaultColumnCategory(newField.dataType);
      newField.pkFlag = "0";
      newField.primaryKey = false;
      newField.nullableFlag =
        col.nullableFlag != null ? String(col.nullableFlag) : "0";
      newField.description = col.description || col.remark || "";
      newField.dataElemId = col.dataElemId ? Number(col.dataElemId) : null;
      newField.dataElemCodeId = col.dataElemCodeId
        ? Number(col.dataElemCodeId)
        : null;
      newField.columnLength =
        col.columnLength != null
          ? Number(col.columnLength)
          : defaults.columnLength;
      newField.columnScale =
        col.columnScale != null
          ? Number(col.columnScale)
          : defaults.columnScale;
      newField.defaultValue = col.defaultValue || "";
      if (Array.isArray(col.dimensionRelations)) {
        newField.dimensionRelations = col.dimensionRelations;
      } else {
        try {
          newField.dimensionRelations = col.dimensionRelations
            ? JSON.parse(col.dimensionRelations)
            : [];
        } catch {
          newField.dimensionRelations = [];
        }
      }

      form.fields.push(newField);
      addedCount++;
    }
  });

  if (addedCount > 0) {
    ElMessage.success(`成功引入 ${addedCount} 个字段`);
  } else {
    ElMessage.info(`选中的字段均已存在`);
  }
}

const sqlParseDialogRef = ref(null);

function openSqlParseDialog() {
  sqlParseDialogRef.value?.open();
}

function handleSqlParseSuccess(parsedFields) {
  let addedCount = 0;

  // 按照 sortOrder 排序
  const sortedFields = [...parsedFields].sort((a, b) => {
    return (a.sortOrder || 0) - (b.sortOrder || 0);
  });

  sortedFields.forEach((col) => {
    const newFieldName = col.fieldName || "";
    if (!newFieldName) return;

    // 检查字段是否已存在
    const exists = form.fields.find(
      (f) =>
        String(f.fieldName || "").toLowerCase() ===
        String(newFieldName).toLowerCase()
    );
    if (!exists) {
      const newField = createField(false);
      newField.fieldName = newFieldName;
      newField.fieldComment = col.fieldComment || "";
      newField.dataType = col.dataType || "VARCHAR";
      const defaults = getDefaultLengthAndScale(newField.dataType);
      newField.columnCat = getDefaultColumnCategory(newField.dataType);
      newField.pkFlag = "0";
      newField.primaryKey = false;
      newField.nullableFlag = col.nullableFlag || "1";
      if (
        col.nullableFlag === "0" &&
        !newField.constraints.includes("NOT_NULL")
      ) {
        newField.constraints.push("NOT_NULL");
      }
      if (col.columnLength != null) {
        newField.columnLength = Number(col.columnLength);
      } else {
        newField.columnLength = defaults.columnLength;
      }
      if (col.columnScale != null) {
        newField.columnScale = Number(col.columnScale);
      } else {
        newField.columnScale = defaults.columnScale;
      }
      if (col.defaultValue != null) {
        newField.defaultValue = col.defaultValue;
      }

      form.fields.push(newField);
      addedCount++;
    }
  });

  if (addedCount > 0) {
    ElMessage.success(`成功解析并引入 ${addedCount} 个字段`);
  } else {
    ElMessage.info(`选中的字段均已存在`);
  }
}

async function nextStep() {
  await formRef.value.validate();

  // 通过接口实时校验同业务活动、同数据时效下是否已创建事实模型，避免依赖列表缓存数据
  loading.value = true;
  try {
    const res = await hasCreatedModel(
      "DWD",
      form.entityId,
      form.dataTimeliness,
      form.id || undefined
    );
    const hasCreated = res?.data === true || res?.data === "true";
    if (hasCreated) {
      duplicateWarning.value =
        "同业务活动、同数据时效下已创建事实逻辑表，建议修改。";
      duplicateWarningVisible.value = true;
      return;
    }
  } finally {
    loading.value = false;
  }

  if (duplicateWarning.value) {
    duplicateWarningVisible.value = true;
    return;
  }
  duplicateWarningVisible.value = false;

  if (form.entityId && lastGeneratedEntityId.value !== form.entityId) {
    loading.value = true;
    try {
      const reqData = {
        entityId: form.entityId,
        tableType: "DWD",
      };
      if (form.id) {
        reqData.modelId = form.id;
      }
      const res = await generateDefaultColumns(reqData);
      const columns = res?.data?.columns || [];
      if (columns.length > 0) {
        let addedCount = 0;
        columns.forEach((col) => {
          const newFieldName = col.engName || col.fieldName || "";
          if (!newFieldName) return;

          const exists = form.fields.find(
            (f) =>
              String(f.fieldName || "").toLowerCase() ===
              String(newFieldName).toLowerCase()
          );
          if (!exists) {
            const newField = createField(false);
            newField.fieldName = newFieldName;
            newField.fieldComment = col.cnName || col.fieldComment || "";
            newField.dataType = col.columnType || col.dataType || "VARCHAR";
            const defaults = getDefaultLengthAndScale(newField.dataType);
            newField.columnCat =
              col.columnCat != null
                ? String(col.columnCat)
                : getDefaultColumnCategory(newField.dataType);
            newField.pkFlag = "0";
            newField.primaryKey = false;
            newField.nullableFlag =
              col.nullableFlag != null ? String(col.nullableFlag) : "0";
            newField.description = col.description || col.remark || "";
            newField.dataElemId = col.dataElemId
              ? Number(col.dataElemId)
              : null;
            newField.dataElemCodeId = col.dataElemCodeId
              ? Number(col.dataElemCodeId)
              : null;
            newField.columnLength =
              col.columnLength != null
                ? Number(col.columnLength)
                : defaults.columnLength;
            newField.columnScale =
              col.columnScale != null
                ? Number(col.columnScale)
                : defaults.columnScale;
            newField.defaultValue = col.defaultValue || "";

            if (
              col.dimensionRelations &&
              Array.isArray(col.dimensionRelations)
            ) {
              newField.dimensionRelations = col.dimensionRelations;
            } else {
              try {
                newField.dimensionRelations = col.dimensionRelations
                  ? JSON.parse(col.dimensionRelations)
                  : [];
              } catch {
                newField.dimensionRelations = [];
              }
            }

            form.fields.push(newField);
            addedCount++;
          }
        });
        if (addedCount > 0) {
          ElMessage.success(`成功根据业务活动生成并引入 ${addedCount} 个字段`);
        }
      }
      lastGeneratedEntityId.value = form.entityId;
    } catch (e) {
      console.error(e);
    } finally {
      loading.value = false;
    }
  }

  activeStep.value = 1;
}

function backToList() {
  if (
    route.query.from === "conceptual" ||
    route.query.from === "dimensionRelation"
  ) {
    proxy.$tab.closePage(route).then(() => {
      router.back();
    });
    return;
  }
  const routeName = "fact";
  router.push({
    path: `/dm/model/${routeName}`,
    query: route.query.layerId ? { layerId: route.query.layerId } : {},
  });
}

async function persist(message) {
  loading.value = true;
  try {
    const prefix = "dwd_";
    const tableNameNotation =
      String(form.tableCase) === "1"
        ? `${prefix}${form.tableName}`.toUpperCase()
        : `${prefix}${form.tableName}`.toLowerCase();
    const modelPayload = {
      id: form.id,
      version: form.version,
      modelName: form.tableName,
      modelComment: form.chineseName,
      tableNameNotation,
      tableCase: form.tableCase,
      tableType: "DWD",
      dataSectionId: form.dataSectionId,
      themeDomainId: form.themeDomainId,
      entityId: form.entityId,
      entityType: "2",
      objType: null,
      businessType: form.businessType,
      dataTimeliness: form.dataTimeliness,
      contact: form.contact == null ? null : String(form.contact),
      contactNumber: form.contactNumber,
      status: form.status,
      description: form.description,
      documentId: form.documentId || null,
    };

    // 属性字段设计随模型一次性提交，后端按 columnList 全量同步字段的增删改
    const columnList = form.fields.map((field, index) =>
      buildFieldPayload(field, index, form.id)
    );

    const saveRes = await saveLogicalModel({ ...modelPayload, columnList });
    ElMessage.success(message);
  } finally {
    loading.value = false;
  }
}

function buildFieldPayload(field, index, modelId) {
  const isNewField = !field.id || String(field.id).startsWith("new-");
  const payload = {
    ...field,
    modelId,
    engName: field.fieldName,
    cnName: field.fieldComment,
    columnType: field.dataType,
    pkFlag: field.pkFlag,
    nullableFlag: field.constraints?.includes("NOT_NULL") ? "1" : "0",
    sortOrder: index + 1,
    entityId: form.entityId,
    dimensionRelations: Array.isArray(field.dimensionRelations)
      ? field.dimensionRelations.map((rel) => {
          const relPayload = {
            creatorId: rel.creatorId || null,
            createBy: rel.createBy || "",
            createTime: rel.createTime || "",
            updateBy: rel.updateBy || "",
            updateTime: rel.updateTime || "",
            remark: rel.remark || "",
            params: rel.params || {},
            id: isNewField ? null : rel.id || null,
            version: rel.version || 0,
            columnId: isNewField ? null : field.id || null,
            modelId: modelId || null,
            logicModelId: rel.dimModelId || "",
            logicModelName: rel.dimensionRole || "",
            description: rel.description || "",
            dimEntityId: rel.dimEntityId || 0,
            dimModelId: rel.dimModelId || 0,
            dimensionName: rel.dimensionName || "",
            entityName: rel.entityName || "",
            dimensionRole: rel.dimensionRole || "",
            updatorId: rel.updatorId || null,
          };
          return relPayload;
        })
      : [],
    // 应用表的来源模型/字段在后端沿用备注字段持久化，避免编辑后丢失。
    remark: buildConstraintRemark(field),
  };
  delete payload.isPrimary;
  delete payload.fieldName;
  delete payload.fieldComment;
  delete payload.dataType;
  delete payload.primaryKey;
  delete payload.constraints;
  delete payload.dimEntityId;
  delete payload.dimModelId;
  if (isNewField) delete payload.id;
  return payload;
}

const dimensionRelationDialogRef = ref(null);

function openDimensionRelationDialog(row) {
  dimensionRelationDialogRef.value?.open({
    row,
    id: form.id,
    allFields: form.fields,
    dataTimeliness: form.dataTimeliness,
  });
}

/**
 * 点击关联维度标签，打开弹窗修改已有关联维度
 * @param {Object} row 字段行数据
 * @param {Object} payload 标签点击数据
 * @param {number} payload.index 关联维度序号
 * @param {Object} payload.item 关联维度数据
 */
function handleDimensionRelationTagClick(row, { index, item }) {
  dimensionRelationDialogRef.value?.open({
    row,
    id: form.id,
    index,
    relation: item,
    allFields: form.fields,
    dataTimeliness: form.dataTimeliness,
  });
}

/**
 * 关联维度弹窗保存回调
 * @param {Object} payload 弹窗回传数据
 * @param {number|string} payload.rowId 字段 id
 * @param {number} [payload.index] 编辑时的关联维度序号，新增时不传
 * @param {Object} payload.newRelation 关联维度数据
 */
function handleDimensionRelationSuccess({ rowId, index, newRelation }) {
  const field = form.fields.find((f) => f.id === rowId);
  if (!field) return;
  if (!field.dimensionRelations) field.dimensionRelations = [];
  if (index == null) {
    field.dimensionRelations.push(newRelation);
    return;
  }
  const target = field.dimensionRelations[index];
  if (!target) return;
  Object.assign(target, newRelation);
}

/**
 * 移除字段上指定序号的关联维度
 * @param {Object} row 字段行数据
 * @param {number} index 关联维度序号
 */
function handleDimensionRelationRemove(row, index) {
  if (row.dimensionRelations) {
    row.dimensionRelations.splice(index, 1);
  }
}

async function submit() {
  await formRef.value.validate();
  if (!validateFields()) return;
  await persist(route.query.id ? "修改成功" : "新增成功");
  backToList();
}

async function loadCommonOptions() {
  const [ownerResponse, elementResponse, codeResponse] = await Promise.all([
    deptUserTree(),
    getDpDataElemList({ type: "1" }),
    getDpDataElemList({ type: "2" }),
  ]);
  options.owners = responseRows(ownerResponse);
  options.dataElements = responseRows(elementResponse).filter(isEnabled);
  options.codeTables = responseRows(codeResponse).filter(isEnabled);
}

onMounted(async () => {
  loading.value = true;
  try {
    await Promise.all([loadBusinessSections(), loadCommonOptions()]);
    await Promise.all([loadThemes(), loadEntities()]);
    if (route.query.id) {
      const [{ data }, columnResponse] = await Promise.all([
        getLogicalModel(route.query.id),
        listModelColumn({
          modelId: route.query.id,
          pageNum: 1,
          pageSize: 1000,
        }),
      ]);
      const resolvedTableCase = String(
        data.tableCase ??
          (data.tableNameNotation &&
          data.tableNameNotation === data.tableNameNotation.toUpperCase()
            ? "1"
            : "2")
      );
      Object.assign(form, {
        ...data,
        dataSectionId: data.dataSectionId ? Number(data.dataSectionId) : null,
        themeDomainId: data.themeDomainId ? Number(data.themeDomainId) : null,
        entityId: data.entityId ? Number(data.entityId) : null,
        contact: normalizeOwnerId(data.contact),
        status:
          data.status === true
            ? "1"
            : data.status === false
            ? "0"
            : String(data.status ?? "0"),
        objType: String(data.objType ?? "1"),
        businessType:
          data.businessType == null ? null : String(data.businessType),
        tableCase: resolvedTableCase,
        dataTimeliness: String(data.dataTimeliness ?? "1"),
        tableName:
          resolvedTableCase === "1"
            ? String(data.modelName || "").toUpperCase()
            : String(data.modelName || "").toLowerCase(),
        chineseName: data.modelComment,
        fields: normalizeLogicalFields(
          responseRows(columnResponse).map((field) => {
            let dimensionRelations = [];
            if (Array.isArray(field.dimensionRelations)) {
              dimensionRelations = field.dimensionRelations;
            } else if (typeof field.dimensionRelations === "string") {
              try {
                dimensionRelations = JSON.parse(field.dimensionRelations);
              } catch {
                // fall back for old data
              }
            } else if (
              field.dimEntityId ||
              field.dimModelId ||
              field.dimensionName
            ) {
              dimensionRelations = [
                {
                  dimEntityId: field.dimEntityId,
                  dimModelId: field.dimModelId,
                  dimensionName: field.dimensionName,
                  entityName: field.entityName,
                },
              ];
            }
            return {
              ...field,
              fieldName: field.engName,
              fieldComment: field.cnName,
              dataType: field.columnType,
              columnCat:
                field.columnCat == null ? null : String(field.columnCat),
              nullableFlag:
                field.nullableFlag == null ? null : String(field.nullableFlag),
              constraints: parseFieldConstraints(field),
              primaryKey: String(field.pkFlag) === "1",
              source: field.remark || field.source || "",
              dataElemId: field.dataElemId ? Number(field.dataElemId) : null,
              dataElemCodeId: field.dataElemCodeId
                ? Number(field.dataElemCodeId)
                : null,
              dimensionRelations,
            };
          })
        ),
      });
      await fetchNamingRules(form.dataSectionId);
      if (form.documentType)
        await fetchSecondLevelDocs(form.documentType, true);
      refreshThemeOptions();
      await loadEntities();
      lastGeneratedEntityId.value = form.entityId;
    } else {
      form.fields = [createField(true)];
      // 处理预填参数
      if (route.query.dataSectionId) {
        form.dataSectionId = Number(route.query.dataSectionId);
        await fetchNamingRules(form.dataSectionId);
      }
      if (route.query.themeDomainId) {
        form.themeDomainId = Number(route.query.themeDomainId);
      }
      if (route.query.dataTimeliness) {
        form.dataTimeliness = String(route.query.dataTimeliness);
      }
      if (route.query.entityId) {
        form.entityId = Number(route.query.entityId);
        // 触发业务活动变更逻辑以自动填充相关信息
        await handleBusinessActivityChange(form.entityId);
      }
      refreshThemeOptions();
      await loadEntities();
    }
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.dimension-relation-cell {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
  min-width: 0;
}
.dimension-relation-cell .collapse-tag-list {
  flex: 1 1 auto;
  min-width: 0;
}
.logical-edit {
  background: var(--qt-page-background);
}
.steps-card {
  padding: 18px 8%;
  margin-bottom: 15px;
  background: var(--qt-surface-background);
}
.content-card {
  position: relative;
  min-height: 72vh;
  padding: 15px 40px 70px;
  background: var(--qt-surface-background);
}
.column-form {
  padding-right: 90px;
}
.column-form :deep(.el-select),
.column-form :deep(.el-input) {
  width: 100%;
}
.column-form :deep(.el-input-group__prepend) {
  box-sizing: border-box;
  width: 68px;
  padding: 0 var(--qt-space-2);
  justify-content: center;
}
.description-input {
  position: relative;
  width: 100%;
}
.description-input :deep(.el-textarea__inner) {
  text-align: left;
}
.description-count {
  position: absolute;
  right: 8px;
  bottom: 6px;
  color: var(--el-text-color-placeholder);
  font-size: 12px;
  line-height: 14px;
  pointer-events: none;
}
.field-toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}
.field-search {
  width: 260px;
}
.field-design-table :deep(.el-input),
.field-design-table :deep(.el-input-number),
.field-design-table :deep(.el-select) {
  width: 100%;
  min-width: 0;
}
.field-design-table :deep(.el-input__inner) {
  text-align: left;
}
.field-design-table :deep(.el-input-number .el-input__inner) {
  text-align: left;
}
.field-design-table :deep(.el-table__cell) {
  border: 0;
}
.button-style {
  position: absolute;
  right: 30px;
  bottom: 20px;
}
.case-toggle {
  width: 64px;
  height: var(--qt-control-height);
  padding: 0;
  color: var(--qt-text-inverse) !important;
  background: var(--qt-primary) !important;
  border-color: var(--qt-primary) !important;
  border-radius: var(--qt-radius-small);
}
.table-name-prefix {
  display: inline-block;
  width: 46px;
  text-align: center;
  white-space: nowrap;
}
.case-toggle:hover,
.case-toggle:focus {
  color: var(--qt-text-inverse) !important;
  background: var(--qt-primary-hover) !important;
  border-color: var(--qt-primary-hover) !important;
}
.timeliness-warning {
  color: var(--el-color-danger);
}
.dimension-tag-cell {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--qt-space-1);
}
</style>
