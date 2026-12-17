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
  <div ref="app-container" class="app-container" v-loading="loading">
    <qt-detail-header
      :data="detail"
      :header="{
        className: 'clearfixs',
        idKey: 'id',
        nameKey: 'chineseName',
        statusKey: 'statusValue',
        statusOptions: dp_model_status,
      }"
      :items="detailItems"
      mode="free"
    >
      <template #belongInfo="{ data }">
        <div class="flex-center text-ellipsis">
          <img
            :src="getIcon(data.dataSectionIcon)"
            alt=""
            width="16"
            class="mr5"
          />
          <span class="text-ellipsis" :title="data.subjectGroup || '-'">{{
            data.subjectGroup || "-"
          }}</span>
          <span class="mr5"> / </span>
          <span class="text-ellipsis" :title="data.subjectDomain || '-'">{{
            data.subjectDomain || "-"
          }}</span>
        </div>
      </template>
      <template #businessOrDimension="{ data }">
        <qt-dict-tag
          :options="dm_entity_business_type"
          :value="data.businessType"
        /><span class="ml5">{{ data.entityName || "-" }}</span>
      </template>
    </qt-detail-header>

    <div class="pagecont-bottom">
      <el-tabs v-model="activeTab" class="demo-tabs">
        <el-tab-pane label="属性字段" name="fields" lazy>
          <qt-wrap
            :columns="fieldStore.columns"
            :tableRef="fieldRef"
            :config="paneConfig"
          >
            <template #actions-data>
              <el-button
                type="primary"
                plain
                icon="Plus"
                @click="openFieldDialog()"
                >新增字段
              </el-button>
              <el-button
                type="danger"
                plain
                :disabled="!selectedFieldIds.length"
                @click="removeSelectedFields"
              >
                <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
              </el-button>
            </template>
            <qt-table v-bind="fieldStore" ref="fieldRef">
              <template #columnCategory="{ row }"
                >{{ columnCategoryLabel(row.columnCat) }}
              </template>
              <template #fieldConstraint="{ row }"
                >{{ fieldConstraintLabel(row) }}
              </template>
              <template #dimensionRelation="{ row }">
                <qt-collapse-tag-list
                  v-if="row.dimensionRelations && row.dimensionRelations.length"
                  :tags="row.dimensionRelations"
                  :label-key="dimensionRelationLabel"
                  :closable="false"
                />
                <span v-else class="empty-placeholder">-</span>
              </template>
              <template #action="{ row }">
                <div class="field-action-buttons">
                  <el-button
                    link
                    type="primary"
                    icon="view"
                    @click="openFieldDialog(row, true)"
                    >详情
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    icon="Edit"
                    @click="openFieldDialog(row)"
                    >修改
                  </el-button>
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    icon-class="icon-shanchu-huise"
                    @click="removeField(row)"
                    >删除
                  </el-button>
                </div>
              </template>
            </qt-table>
          </qt-wrap>
        </el-tab-pane>
        <el-tab-pane label="原子指标" name="indicators" lazy>
          <metric-atomic-list :modelId="route.query.id" :modelDetail="detail" />
        </el-tab-pane>
        <el-tab-pane label="业务限定" name="limits" lazy>
          <biz-condition-list :modelId="route.query.id" :modelDetail="detail" />
        </el-tab-pane>
        <el-tab-pane label="版本与变更" name="versions" lazy>
          <version-change
            v-if="activeTab === 'versions'"
            :dpModelDetail="detail"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog
      v-model="fieldDialog.visible"
      :title="
        fieldDialog.readonly
          ? '字段详情'
          : fieldForm.id
          ? '修改字段'
          : '新增字段'
      "
      width="980px"
      class="large-dialog field-dialog"
      draggable
      destroy-on-close
    >
      <el-form
        v-if="fieldDialog.readonly"
        label-width="110px"
        class="field-form field-form--readonly"
      >
        <el-row :gutter="20">
          <el-col v-for="item in fieldDetailItems" :key="item.label" :span="12">
            <el-form-item :label="item.label">
              <div class="field-readonly-value" :title="item.value">
                {{ item.value ?? "-" }}
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="描述">
              <div class="field-readonly-value field-readonly-description">
                {{ fieldForm.description || "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-form
        v-else
        ref="fieldFormRef"
        :model="fieldForm"
        :rules="fieldRules"
        label-width="110px"
        class="field-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字段英文名称" prop="engName">
              <el-input
                v-model="fieldForm.engName"
                placeholder="请输入字段英文名称"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字段中文名称" prop="cnName">
              <el-input
                v-model="fieldForm.cnName"
                placeholder="请输入字段中文名称"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据类型" prop="columnType">
              <el-select
                v-model="fieldForm.columnType"
                :disabled="fieldForm.primaryKey"
                filterable
                placeholder="请选择字段数据类型"
              >
                <el-option
                  v-for="item in column_type"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字段类别" prop="columnCat">
              <el-select
                v-model="fieldForm.columnCat"
                :disabled="fieldForm.primaryKey"
                placeholder="请选择字段类别"
                @change="handleFieldColumnCategoryChange"
              >
                <el-option
                  v-for="item in getColumnCategoryOptions(fieldForm)"
                  :key="item.value"
                  v-bind="item"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="属性长度">
              <el-input-number
                v-model="fieldForm.columnLength"
                :min="0"
                controls-position="right"
                style="width: 100%"
                placeholder="请输入长度"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="小数位数">
              <el-input-number
                :disabled="
                  !['DECIMAL', 'NUMBER', 'NUMERIC', 'FLOAT', 'DOUBLE'].includes(
                    String(fieldForm.columnType || '').toUpperCase()
                  )
                "
                :step="1"
                step-strictly
                v-model="fieldForm.columnScale"
                style="width: 100%"
                controls-position="right"
                :min="0"
                :max="100"
                placeholder="请输入小数位数"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="默认值">
              <el-input
                v-model="fieldForm.defaultValue"
                placeholder="请输入默认值"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="字段约束">
              <el-select
                v-model="fieldForm.constraints"
                multiple
                clearable
                collapse-tags-tooltip
                :disabled="fieldForm.primaryKey"
                placeholder="请选择字段约束"
              >
                <el-option
                  v-for="item in fieldConstraintOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联数据元">
              <el-select
                v-model="fieldForm.dataElemId"
                filterable
                clearable
                placeholder="请选择关联数据元"
                @change="handleDataElementChange"
              >
                <el-option
                  v-for="item in fieldOptions.dataElements"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联代码表">
              <el-select
                v-model="fieldForm.dataElemCodeId"
                filterable
                clearable
                placeholder="请选择关联代码表"
                @change="handleCodeTableChange"
              >
                <el-option
                  v-for="item in fieldOptions.codeTables"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否主键">
              <el-radio-group
                v-model="fieldForm.primaryKey"
                @change="handlePrimaryKeyChange"
              >
                <el-radio :value="true" :disabled="!fieldForm.primaryKey"
                  >是</el-radio
                >
                <el-radio :value="false">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述">
              <div class="field-description-input">
                <el-input
                  v-model="fieldForm.description"
                  type="textarea"
                  :rows="3"
                  maxlength="256个字符"
                  placeholder="请输入字段的业务含义、使用范围或补充说明"
                />
                <span class="field-description-count"
                  >{{
                    String(fieldForm.description || "").length
                  }}/256个字符</span
                >
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="fieldDialog.visible = false"
          >{{ fieldDialog.readonly ? "关闭" : "取消" }}
        </el-button>
        <el-button
          v-if="!fieldDialog.readonly"
          type="primary"
          :loading="fieldDialog.saving"
          @click="saveField"
          >确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import sparkIcon from "@/assets/common/icons/spark.svg";
import { computed, getCurrentInstance, onMounted, reactive, ref } from "vue";
import { ElButton, ElMessage, ElMessageBox } from "element-plus";
import { useRoute, useRouter } from "vue-router";
import { getLogicalModel } from "@/api/dm/model/model";
import {
  addModelColumn,
  delModelColumn,
  getModelColumn,
  listModelColumn,
  updateModelColumn,
} from "@/api/dm/model/column";
import { listBizCondition } from "@/api/dm/metric/bizCondition";
import { getDpDataElemList } from "@/api/dp/dataElem/dataElem";
import Developing from "@/views/sys/developing/index.vue";
import VersionChange from "@/views/dm/model/components/version/versionChange.vue";
import MetricAtomicList from "@/views/dm/metric/atomic/index.vue";
import BizConditionList from "@/views/dm/metric/bizCondition/index.vue";

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();

const getIcon = (icon) => {
  if (!icon || icon === "default") return defaultSectionIcon;
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return `${import.meta.env.VITE_APP_BASE_API}${
    icon.startsWith("/") ? "" : "/"
  }${icon}`;
};

const detailItems = computed(() => [
  {
    label: "事实逻辑表英文名",
    key: "tableName",
  },
  { label: "归属信息", key: "belongInfo", slot: "belongInfo" },
  {
    label: "业务活动",
    key: "businessOrDimension",
    slot: "businessOrDimension",
  },
  {
    label: "描述",
    key: "description",
    span: 24,
    className: "row-full",
    className: "mt2 mb2",
  },
  {
    label: "数据时效",
    key: "dataTimeliness",
    dictOptions: dm_model_data_timeliness.value,
  },
  {
    label: "字段数",
    key: "fieldCount",
    formatter: (value) => `${value ?? 0}个`,
  },
  {
    label: "负责人",
    key: "ownerName",
    formatter: (value, data) =>
      proxy.formatPersonContact(
        value || data.contact,
        data.ownerPhone || data.contactNumber
      ),
  },
]);
const loading = ref(false);
const activeTab = ref(String(route.query.tab || "fields"));
const detail = reactive({});
const fieldRef = ref(null);
const fieldFormRef = ref(null);
const selectedFieldIds = ref([]);
const selectedLimitIds = ref([]);
const paneConfig = {
  fullContent: false,
  actions: { table: { search: false } },
};
const fieldConstraintOptions = [
  { label: "非空", value: "NOT_NULL" },
  { label: "唯一性", value: "UNIQUE" },
];
const constraintRemarkPrefix = "__FIELD_CONSTRAINTS__=";
const {
  column_type,
  dp_model_status,
  dm_model_data_timeliness,
  dm_entity_business_type,
  dwd_column_cat,
} = proxy.useDict(
  "column_type",
  "dp_model_status",
  "dm_model_data_timeliness",
  "dm_entity_business_type",
  "dm_metric_configuration_type",
  "dwd_column_cat"
);
const fieldOptions = reactive({
  dataElements: [],
  codeTables: [],
});
const fieldDialog = reactive({
  visible: false,
  readonly: false,
  saving: false,
});
const fieldForm = reactive(createEmptyField());
const fieldDetailItems = computed(() => [
  { label: "字段英文名称", value: fieldForm.engName },
  { label: "字段中文名称", value: fieldForm.cnName },
  {
    label: "数据类型",
    value:
      column_type.value?.find((item) => item.value === fieldForm.columnType)
        ?.label || fieldForm.columnType,
  },
  { label: "属性长度", value: fieldForm.columnLength },
  { label: "小数位数", value: fieldForm.columnScale },
  { label: "默认值", value: fieldForm.defaultValue },
  { label: "字段类别", value: columnCategoryLabel(fieldForm.columnCat) },
  { label: "字段约束", value: fieldConstraintLabel(fieldForm) },
  { label: "关联数据元", value: fieldForm.dataElemName },
  { label: "关联代码表", value: fieldForm.dataElemCodeName },
  { label: "是否主键", value: fieldForm.primaryKey ? "是" : "否" },
]);
const fieldRules = {
  engName: [
    { required: true, message: "请输入字段英文名称", trigger: "blur" },
    {
      pattern: /^[A-Za-z][A-Za-z0-9_]*$/,
      message: "仅允许字母、数字或下划线，且首字符必须为字母",
      trigger: "blur",
    },
  ],
  cnName: [{ required: true, message: "请输入字段中文名称", trigger: "blur" }],
  columnType: [
    { required: true, message: "请选择数据类型", trigger: "change" },
  ],
  columnCat: [{ required: true, message: "请选择字段类别", trigger: "change" }],
};
const columnCategoryOptions = computed(() => dwd_column_cat.value);

const baseTable = (func, columns) =>
  reactive({
    config: {
      sort: true,
      table: {
        stripe: true,
        rowKey: "id",
        defaultSort: { prop: "id", order: "ascending" },
      },
    },
    func,
    params: {},
    columns,
  });
const fieldStore = baseTable(
  (params) =>
    listModelColumn({ ...params, modelId: route.query.id }).then(
      (response) => ({
        ...response,
        data: {
          ...(response.data || {}),
          rows: (response.data?.rows || []).map((field) => ({
            ...field,
            fieldName: field.fieldName || field.engName,
            fieldComment: field.fieldComment || field.cnName,
            dataType: field.dataType || field.columnType,
            primaryKey: field.primaryKey || field.pkFlag === "1",
            standardDataElement:
              field.dataElemName ||
              optionLabel(fieldOptions.dataElements, field.dataElemId),
            standardCodeTable:
              field.dataElemCodeName ||
              optionLabel(fieldOptions.codeTables, field.dataElemCodeId),
            standardType:
              field.standardType ||
              field.dataElemDocumentType ||
              optionLabel(
                fieldOptions.dataElements,
                field.dataElemId,
                "documentType"
              ),
            standardDescription:
              field.standardDescription ||
              field.dataElemDescription ||
              optionLabel(
                fieldOptions.dataElements,
                field.dataElemId,
                "description"
              ),
          })),
        },
      })
    ),
  [
    { type: "selection", width: 55 },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "字段英文名称",
      prop: "fieldName",
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "字段中文名称", prop: "fieldComment", width: 125, align: "left" },
    {
      label: "数据类型",
      prop: "dataType",
      width: 145,
      align: "left",
      dict: "column_type",
    },
    { label: "字段类别", width: 90, slot: "columnCategory" },
    {
      label: "关联维度",
      minWidth: 220,
      slot: "dimensionRelation",
      align: "left",
    },
    { label: "属性长度", prop: "columnLength", width: 180 },
    { label: "小数位数", prop: "columnScale", width: 180 },
    {
      label: "默认值",
      prop: "defaultValue",
      width: 130,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "字段约束", minWidth: 260, slot: "fieldConstraint" },
    {
      label: "标准数据元",
      prop: "standardDataElement",
      minWidth: 180,
      align: "left",
    },
    {
      label: "标准代码表",
      prop: "standardCodeTable",
      minWidth: 180,
      align: "left",
    },
    {
      label: "操作",
      width: 240,
      align: "center",
      fixed: "right",
      slot: "action",
      className: "logical-operation-column",
    },
  ]
);
fieldStore.config.table.onSelectionChange = (rows) => {
  selectedFieldIds.value = rows.map((row) => row.id);
};
fieldStore.config.table.class = "field-structure-table";
const limitStore = baseTable(
  (params) => listBizCondition({ ...params, modelId: route.query.id }),
  [
    { type: "selection", width: 55 },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "业务限定信息",
      minWidth: 280,
      align: "left",
      info: {
        icon: () => sparkIcon,
        title: (row) => row.name + (row.engName ? ` (${row.engName})` : ""),
        desc: "description",
        click: (row) => viewBizCondition(row),
      },
    },
    {
      label: "归属信息",
      width: 220,
      align: "left",
      showOverflowTooltip: { effect: "light" },
      slot: "belongInfo",
    },
    {
      label: "配置方式/数据时效",
      width: 160,
      align: "left",
      slot: "createTypeAndTimeliness",
    },
    {
      label: "限定定义",
      minWidth: 200,
      align: "left",
      showOverflowTooltip: { effect: "light" },
      slot: "definition",
    },
    { label: "状态", prop: "validFlag", width: 75, slot: "validFlag" },
    {
      label: "创建人",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "ownerUserContactNumber" },
      ],
    },
    { label: "操作", width: 210, fixed: "right", slot: "action" },
  ]
);
limitStore.params = { modelId: route.query.id };
limitStore.config.table.defaultSort = {
  prop: "createTime",
  order: "descending",
};
limitStore.config.table.onSelectionChange = (rows) => {
  selectedLimitIds.value = rows.map((row) => row.id);
};

function editModel() {
  const routeName = "fact";
  proxy.$tab.clearRouteCache(`/dm/model/${routeName}/edit`);
  router.push({
    path: `/dm/model/${routeName}/edit`,
    query: {
      ...(route.query.layerId ? { layerId: route.query.layerId } : {}),
      id: route.query.id,
    },
  });
}

function modelDetailQuery() {
  return {
    fromModelId: route.query.id,
    fromModelKind: "fact",
    fromModelTab: "limits",
  };
}

function viewBizCondition(row) {
  router.push({
    path: "/dm/metric/bizCondition/detail",
    query: { id: row.id, ...modelDetailQuery() },
  });
}

function createEmptyField() {
  return {
    id: null,
    modelId: Number(route?.query?.id),
    engName: "",
    cnName: "",
    columnType: "",
    columnCat: "",
    dataElemId: null,
    dataElemCodeId: null,
    constraints: [],
    description: "",
    columnLength: null,
    columnScale: null,
    defaultValue: "",
    standardType: "",
    standardDescription: "",
    primaryKey: false,
    required: false,
  };
}

function responseRows(response) {
  return response?.data?.rows || response?.data || response?.rows || [];
}

function isEnabled(item) {
  return item.validFlag !== false && String(item.validFlag) !== "0";
}

function optionLabel(options, id, preferredKey = "name") {
  if (id == null || id === "") return "-";
  const item = options.find((option) => String(option.id) === String(id));
  return item?.[preferredKey] || item?.name || "-";
}

function columnCategoryLabel(value) {
  return (
    columnCategoryOptions.value.find(
      (item) => String(item.value) === String(value)
    )?.label || "-"
  );
}

function getColumnCategoryOptions(field) {
  if (!field?.primaryKey)
    return columnCategoryOptions.value.filter(
      (item) => String(item.value) !== "1"
    );
  return columnCategoryOptions.value;
}

/**
 * 关联维度标签展示名称，仅展示关联角色
 * @param {Object} dim 关联维度数据
 * @returns {string} 展示名称
 */
function dimensionRelationLabel(dim) {
  return dim?.dimensionRole || "";
}

function fieldConstraintLabel(field) {
  const labels = parseFieldConstraints(field).map(
    (value) =>
      fieldConstraintOptions.find((item) => item.value === value)?.label ||
      value
  );
  if (String(field.pkFlag) === "1" || field.primaryKey) labels.unshift("主键");
  return [...new Set(labels)].join(" / ") || "无";
}

function parseFieldConstraints(field) {
  const constraints = [];
  if (String(field.nullableFlag) === "1" || field.required)
    constraints.push("NOT_NULL");
  const match = String(field.remark || "").match(
    /__FIELD_CONSTRAINTS__=([^;]*);?/
  );
  if (match?.[1]) {
    match[1].split(",").forEach((value) => {
      if (value && !constraints.includes(value)) constraints.push(value);
    });
  }
  if (
    (String(field.pkFlag) === "1" || field.primaryKey) &&
    !constraints.includes("UNIQUE")
  )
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

async function openFieldDialog(row, readonly = false) {
  fieldDialog.readonly = readonly;
  Object.assign(fieldForm, createEmptyField());
  if (row?.id) {
    const { data } = await getModelColumn(row.id);
    const primaryKey =
      String(data.pkFlag) === "1" || String(data.columnCat) === "1";
    Object.assign(fieldForm, data, {
      columnCat: primaryKey ? "1" : String(data.columnCat || "2"),
      primaryKey,
      required: String(data.nullableFlag) === "1",
      constraints: parseFieldConstraints(data),
      dataElemName: data.dataElemName || row.standardDataElement,
      dataElemCodeName: data.dataElemCodeName || row.standardCodeTable,
      standardType:
        data.standardType ||
        row.standardType ||
        optionLabel(fieldOptions.dataElements, data.dataElemId, "documentType"),
      standardDescription:
        data.standardDescription ||
        row.standardDescription ||
        optionLabel(fieldOptions.dataElements, data.dataElemId, "description"),
    });
  }
  fieldDialog.visible = true;
}

function applyStandardField(item) {
  if (!item) return;
  // 选完标准数据元/代码表后，不再覆盖字段中英文名称
  // fieldForm.engName = item.engName || item.code || fieldForm.engName;
  // fieldForm.cnName = item.name || fieldForm.cnName;
  fieldForm.columnType = item.columnType || fieldForm.columnType;
  fieldForm.standardType = item.documentType || fieldForm.standardType;
  fieldForm.standardDescription =
    item.description || fieldForm.standardDescription;
}

async function handleFieldDataElementChange(value) {
  if (!value) return;
  applyStandardField(
    fieldOptions.dataElements.find((item) => Number(item.id) === Number(value))
  );
}

function handleDataElementChange(value) {
  handleFieldDataElementChange(value);
}

async function handleFieldCodeTableChange(value) {
  if (!value) return;
  applyStandardField(
    fieldOptions.codeTables.find((item) => Number(item.id) === Number(value))
  );
}

function handleCodeTableChange(value) {
  handleFieldCodeTableChange(value);
}

function handleFieldColumnCategoryChange(value) {
  fieldForm.primaryKey = String(value) === "1";
  if (fieldForm.primaryKey) fieldForm.constraints = ["NOT_NULL", "UNIQUE"];
}

function handlePrimaryKeyChange(value) {
  fieldForm.columnCat = value ? "1" : "2";
  if (value) fieldForm.constraints = ["NOT_NULL", "UNIQUE"];
}

async function saveField() {
  await fieldFormRef.value.validate();
  fieldDialog.saving = true;
  try {
    const payload = {
      ...fieldForm,
      modelId: Number(route.query.id),
      entityId: detail.entityId,
      sortOrder: fieldForm.sortOrder || Number(detail.fieldCount || 0) + 1,
      pkFlag: fieldForm.primaryKey ? "1" : "0",
      nullableFlag:
        fieldForm.primaryKey || fieldForm.constraints.includes("NOT_NULL")
          ? "1"
          : "0",
      remark: buildConstraintRemark(fieldForm),
    };
    // 此弹窗不编辑关联维度，省略该字段以保留后端已有的关联。
    delete payload.dimensionRelations;
    delete payload.primaryKey;
    delete payload.required;
    delete payload.constraints;
    delete payload.dataElemName;
    delete payload.dataElemCodeName;
    delete payload.standardType;
    delete payload.standardDescription;
    if (payload.id) await updateModelColumn(payload);
    else await addModelColumn(payload);
    fieldDialog.visible = false;
    ElMessage.success(payload.id ? "修改成功" : "新增成功");
    await refreshFieldsAndDetail();
  } finally {
    fieldDialog.saving = false;
  }
}

async function removeField(row) {
  await ElMessageBox.confirm(`确认删除字段“${row.fieldName}”吗？`, "删除确认", {
    type: "warning",
  });
  await delModelColumn(row.id);
  ElMessage.success("删除成功");
  await refreshFieldsAndDetail();
}

async function removeSelectedFields() {
  await ElMessageBox.confirm(
    `确认删除已选中的 ${selectedFieldIds.value.length} 个字段吗？`,
    "批量删除",
    { type: "warning" }
  );
  await delModelColumn(selectedFieldIds.value.join(","));
  selectedFieldIds.value = [];
  ElMessage.success("删除成功");
  await refreshFieldsAndDetail();
}

async function refreshFieldsAndDetail() {
  fieldRef.value?.getList();
  const { data } = await getLogicalModel(route.query.id);
  Object.assign(detail, data, {
    tableName: data.tableNameNotation || "-",
    chineseName: data.chineseName || data.modelComment,
    description: data.description || data.remark || data.modelComment,
    statusValue:
      data.status === true || String(data.status) === "1" ? "1" : "0",
  });
}

async function loadFieldOptions() {
  const [elementResponse, codeResponse] = await Promise.all([
    getDpDataElemList({ type: "1" }),
    getDpDataElemList({ type: "2" }),
  ]);
  fieldOptions.dataElements = responseRows(elementResponse).filter(isEnabled);
  fieldOptions.codeTables = responseRows(codeResponse).filter(isEnabled);
  fieldRef.value?.getList();
}

onMounted(async () => {
  loading.value = true;
  try {
    const [{ data }] = await Promise.all([
      getLogicalModel(route.query.id),
      loadFieldOptions(),
    ]);
    Object.assign(detail, data, {
      tableName: data.tableNameNotation || "-",
      chineseName: data.chineseName || data.modelComment,
      description: data.description || data.remark || data.modelComment,
      statusValue:
        data.status === true || String(data.status) === "1" ? "1" : "0",
    });
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}

:deep(.metric-atomic-page),
:deep(.biz-condition-page) {
  margin: 0 !important;
  padding: 0 !important;
  box-shadow: none !important;

  .el-main {
    padding: 0 !important;
  }
}

.field-form :deep(.el-select),
.field-form :deep(.el-input),
.field-form :deep(.el-input-number) {
  width: 100%;
}

.field-form :deep(.el-input-number .el-input__inner) {
  text-align: left;
}

.field-form :deep(.el-textarea__inner) {
  text-align: left;
}

.field-form :deep(.el-form-item) {
  margin-bottom: var(--qt-space-5);
}

.field-form :deep(.el-form-item__content) {
  min-width: 0;
}

.field-form :deep(.el-textarea) {
  width: 100%;
}
.field-description-input {
  position: relative;
  width: 100%;
}
.field-description-count {
  position: absolute;
  right: 8px;
  bottom: 6px;
  color: var(--el-text-color-placeholder);
  font-size: 12px;
  line-height: 14px;
  pointer-events: none;
}

.field-readonly-value {
  width: 100%;
  min-height: var(--qt-control-height);
  padding: 0 11px;
  border: 1px solid #f1f1f1;
  border-radius: var(--qt-radius-small);
  background: #fcfcfc;
  color: var(--qt-text-primary);
  display: flex;
  align-items: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.field-readonly-description {
  min-height: 80px;
  padding-top: var(--qt-space-2);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.field-action-buttons {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}

:deep(.logical-operation-column .cell) {
  white-space: nowrap;
}

:deep(.field-structure-table .el-table__inner-wrapper::before),
:deep(.field-structure-table .el-table__cell) {
  border: 0 !important;
}

:deep(.field-structure-table .el-table__body tr:hover > td.el-table__cell),
:deep(
    .field-structure-table .el-table__body tr.current-row > td.el-table__cell
  ) {
  background-color: var(--el-table-row-hover-bg-color);
}

:global(.field-dialog .el-dialog__body) {
  max-height: min(72vh, 640px);
  overflow-y: auto;
}
:global(.field-dialog) {
  max-width: calc(100vw - 32px);
}

@media (max-width: 640px) {
  .field-form :deep(.el-col-12) {
    max-width: 100%;
    flex: 0 0 100%;
  }
}
</style>
