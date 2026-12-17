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
    :model-value="modelValue"
    :title="
      mode === 'edit'
        ? '修改原子指标'
        : mode === 'clone'
        ? '克隆原子指标'
        : '新增原子指标'
    "
    width="900px"
    draggable
    destroy-on-close
    :close-on-click-modal="!submitPending"
    :close-on-press-escape="!submitPending"
    :show-close="!submitPending"
    :before-close="handleBeforeClose"
    @update:model-value="handleVisibleChange"
    class="metric-atomic-form-dialog"
    @closed="stopUnitDropdownTracking"
  >
    <qt-guide-tip-panel
      type="primary"
      title="原子指标用于定义某一业务过程中的基础统计口径"
      content="由来源逻辑表、计算字段、聚合方式和统计时间字段共同确定，可作为派生指标、汇总模型等后续指标建设的基础。"
      allow-wrap
      class="mb15"
    />
    <qt-guide-tip-panel
      v-if="loadError"
      :title="loadError"
      type="warning"
      class="mb15"
    />
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="112px"
      :disabled="submitPending"
      class="column-form"
      @submit.prevent
    >
      <div class="h2-title row-full">基本信息</div>
      <el-form-item label="指标英文名" prop="engName">
        <el-input
          v-model="form.engName"
          placeholder="请输入指标英文名称，如：pay_amount"
          :disabled="isEdit"
        />
      </el-form-item>
      <el-form-item label="指标中文名" prop="name">
        <el-input
          v-model="form.name"
          placeholder="请输入指标中文名称，如：支付金额"
        />
      </el-form-item>
      <el-form-item label="数据板块" prop="dataSectionId">
        <data-section-select
          v-model="selectedDataSectionId"
          style="width: 100%"
          :disabled="isEdit"
          @change="handleSectionChange"
        />
      </el-form-item>
      <el-form-item label="主题域" prop="themeDomainId">
        <el-tree-select
          v-model="form.themeDomainId"
          :data="themeOptions"
          :props="themeTreeProps"
          node-key="id"
          value-key="id"
          check-strictly
          filterable
          clearable
          placeholder="请选择主题域"
          :disabled="!form.dataSectionId || isEdit"
          :loading="loading.themes"
          @change="handleThemeChange"
        />
      </el-form-item>
      <qt-form-item
        label="业务实体"
        prop="entityId"
        tip="请先选择业务实体，以筛选来源表。"
      >
        <business-entity-selector
          v-model="form.entityId"
          mode="mixed"
          type="condition"
          :data="entityOptions"
          :loading="loading.entities"
          :disabled="!form.themeDomainId || isEdit"
          placeholder="请选择业务实体"
          @change="handleEntityChange"
        />
      </qt-form-item>
      <el-form-item label="负责人" prop="ownerUserId">
        <el-select
          v-model="form.ownerUserId"
          filterable
          clearable
          placeholder="请选择负责人"
          :loading="loading.managers"
          @change="handleOwnerChange"
        >
          <el-option
            v-for="item in userOptions"
            :key="item.userId"
            :label="item.nickName"
            :value="String(item.userId)"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="联系方式">
        <el-input
          :model-value="form.ownerUserContactNumber"
          disabled
          placeholder="请输入联系方式"
        />
      </el-form-item>
      <el-form-item label="状态" prop="validFlag">
        <el-radio-group v-model="form.validFlag">
          <el-radio :value="false">禁用</el-radio>
          <el-radio :value="true">启用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入原子指标的描述"
        />
      </el-form-item>
      <div class="h2-title row-full">来源与指标定义</div>
      <el-form-item label="数据时效" prop="dataTimeliness">
        <el-select
          v-model="form.dataTimeliness"
          clearable
          placeholder="请选择数据时效"
          :disabled="isEdit"
          @change="handleTimelinessChange"
        >
          <el-option
            v-for="item in timelinessOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <qt-form-item
        label="来源逻辑表"
        prop="modelId"
        tip="仅展示当前业务实体关联的启用维度或事实逻辑表"
      >
        <el-select
          v-model="form.modelId"
          filterable
          clearable
          placeholder="请选择来源逻辑表"
          :disabled="!form.entityId || !form.dataTimeliness || isEdit"
          :loading="loading.models"
          @change="handleModelChange"
        >
          <el-option
            v-for="item in modelOptions"
            :key="item.id"
            :label="modelLabel(item)"
            :value="String(item.id)"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="聚合方式"
        prop="aggregateFun"
        tip="定义指标的聚合计算方式。"
      >
        <el-select
          v-model="form.aggregateFun"
          clearable
          placeholder="请选择聚合方式"
          @change="updateExpression"
        >
          <el-option
            v-for="item in availableAggregateOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="计算字段"
        prop="calculateColumnId"
        tip="选择来源表中参与指标计算的字段。"
      >
        <el-select
          v-model="form.calculateColumnId"
          filterable
          clearable
          placeholder="请选择计算字段"
          :disabled="!form.modelId"
          :loading="loading.columns"
          @change="handleCalculateColumnChange"
        >
          <el-option
            v-for="item in columnOptions"
            :key="item.id"
            :label="columnLabel(item)"
            :value="String(item.id)"
          />
        </el-select>
      </qt-form-item>
      <el-form-item label="指标表达式" prop="exoression" required>
        <el-input
          :model-value="form.exoression"
          readonly
          placeholder="根据聚合方式和计算字段自动生成"
        />
      </el-form-item>
      <qt-form-item
        label="统计时间字段"
        prop="timeColumnId"
        tip="指定指标使用哪个业务时间字段进行统计。"
      >
        <el-select
          v-model="form.timeColumnId"
          filterable
          clearable
          placeholder="请选择统计时间字段"
          :disabled="!form.modelId"
          :loading="loading.columns"
          @change="handleTimeColumnChange"
        >
          <el-option
            v-for="item in timeColumnOptions"
            :key="item.id"
            :label="columnLabel(item)"
            :value="String(item.id)"
          />
        </el-select>
      </qt-form-item>
      <div class="h2-title row-full">结果属性与口径</div>
      <el-form-item label="数据类型" prop="dataType">
        <el-select
          v-model="form.dataType"
          filterable
          clearable
          placeholder="请选择数据类型"
        >
          <el-option
            v-for="item in dataTypes"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="度量单位" prop="unitId">
        <el-tree-select
          ref="unitSelectRef"
          v-model="form.unitId"
          :data="unitOptions"
          :props="unitTreeProps"
          node-key="id"
          filterable
          clearable
          :loading="loading.units"
          placement="bottom-start"
          :fallback-placements="[]"
          popper-class="metric-atomic-unit-popper"
          placeholder="请选择度量单位"
          @change="handleUnitChange"
          @visible-change="handleUnitDropdownVisibleChange"
        />
      </el-form-item>
      <el-form-item label="指标口径" prop="caliber" class="row-full">
        <el-input
          v-model="form.caliber"
          type="textarea"
          :rows="3"
          maxlength="256个字符"
          show-word-limit
          placeholder="说明指标统计什么、如何计算、业务含义和统计范围"
        />
      </el-form-item>
      <el-form-item
        v-if="mode === 'edit'"
        label="变更说明"
        prop="updateMsg"
        class="row-full"
      >
        <el-input
          v-model="form.updateMsg"
          type="textarea"
          :rows="3"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入本次变更说明（选填）"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="submitPending" @click="handleCancel"
        >取消</el-button
      >
      <el-button
        type="primary"
        :loading="submitPending"
        :disabled="submitPending || !!loadError"
        @click="handleSubmit"
        >确认</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup name="DmMetricAtomicFormDialog">
import {
  computed,
  getCurrentInstance,
  nextTick,
  onBeforeUnmount,
  reactive,
  ref,
  watch,
} from "vue";
import QtFormItem from "@/components/QtFormItem/index.vue";
import BusinessEntitySelector from "@/views/dm/model/components/businessEntitySelector.vue";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import { validateTrimmedRequired } from "@/utils/validate";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import {
  listDmEntity,
  listDmEntityWithModelStatus,
} from "@/api/dm/entity/entity";
import { listDmModel } from "@/api/dm/model/model";
import { listDmModelColumn } from "@/api/dm/modelColumn/modelColumn";
import { deptUserTree } from "@/api/system/system/user";
import { getMetricAtomicUnitTree } from "@/api/dm/metricAtomic/metricAtomic";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  mode: { type: String, default: "create" },
  initialData: { type: Object, default: () => ({}) },
  submitting: { type: Boolean, default: false },
  dataTypes: { type: Array, default: () => [] },
  timelinessOptions: { type: Array, default: () => [] },
  aggregateOptions: { type: Array, default: () => [] },
});
const emit = defineEmits(["update:modelValue", "submit"]);
const { proxy } = getCurrentInstance();
const formRef = ref(null);
const unitSelectRef = ref(null);
const unitDropdownOpen = ref(false);
const submitLocked = ref(false);
const initializing = ref(false);
const loadErrors = reactive({});
const loadError = computed(() => Object.values(loadErrors).find(Boolean) || "");
const submitPending = computed(() => props.submitting || submitLocked.value);
const isEdit = computed(() => props.mode === "edit");
const themeOptions = ref([]);
const entityOptions = ref([]);
const modelOptions = ref([]);
const columnOptions = ref([]);
const managerOptions = ref([]);
const unitOptions = ref([]);
const loading = reactive({
  themes: false,
  entities: false,
  models: false,
  columns: false,
  managers: false,
  units: false,
});
const requestVersions = {};
let generation = 0;
const unitTreeProps = { value: "id", label: "name", children: "children" };
const themeTreeProps = {
  value: "id",
  label: "displayName",
  children: "children",
};
const form = reactive(createEmptyForm());
const selectedDataSectionId = computed({
  get: () =>
    form.dataSectionId === "" || form.dataSectionId == null
      ? null
      : Number(form.dataSectionId),
  set: (value) => {
    form.dataSectionId = value == null ? "" : String(value);
  },
});
const userOptions = computed(() => flattenUsers(managerOptions.value));
// 统计时间字段仅使用来源逻辑表中的日期、时间类型字段。
const timeColumnOptions = computed(() =>
  columnOptions.value.filter((item) =>
    /^(DATE|DATETIME|TIMESTAMP|TIME)(\b|\()/i.test(
      String(item.columnType || "").trim()
    )
  )
);
const availableAggregateOptions = computed(() =>
  props.aggregateOptions.filter((item) => buildExpression(item.value, "field"))
);
const rules = {
  name: [
    {
      required: true,
      validator: validateTrimmedRequired("指标中文名不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  engName: [
    {
      required: true,
      validator: validateTrimmedRequired("指标英文名不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  dataSectionId: [
    {
      required: true,
      validator: validateTrimmedRequired("数据板块不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  themeDomainId: [
    {
      required: true,
      validator: validateTrimmedRequired("主题域不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  entityId: [
    {
      required: true,
      validator: validateTrimmedRequired("业务实体不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  ownerUserId: [
    {
      required: true,
      validator: validateTrimmedRequired("负责人不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  dataTimeliness: [
    {
      required: true,
      validator: validateTrimmedRequired("数据时效不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  modelId: [
    {
      required: true,
      validator: validateTrimmedRequired("来源逻辑表不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  aggregateFun: [
    {
      required: true,
      validator: validateTrimmedRequired("聚合方式不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  calculateColumnId: [
    {
      required: true,
      validator: validateTrimmedRequired("计算字段不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  timeColumnId: [
    {
      required: true,
      validator: validateTrimmedRequired("统计时间字段不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  exoression: [
    {
      required: true,
      validator: validateTrimmedRequired("指标表达式不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  dataType: [
    {
      required: true,
      validator: validateTrimmedRequired("数据类型不能为空"),
      trigger: ["blur", "change"],
    },
  ],
  description: [
    { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
  ],
  caliber: [
    {
      required: true,
      validator: validateTrimmedRequired("指标口径不能为空"),
      trigger: ["blur", "change"],
    },
    { max: 256, message: "指标口径不能超过256个字符", trigger: "blur" },
  ],
};

/** 初始化指标表单默认值 */
function createEmptyForm() {
  return {
    id: null,
    version: null,
    updateMsg: "",
    name: "",
    engName: "",
    dataSectionId: "",
    themeDomainId: "",
    themeDomainCode: "",
    entityId: "",
    entityType: "",
    objType: "",
    businessType: "",
    ownerUserId: "",
    ownerUserContactNumber: "",
    validFlag: false,
    description: "",
    dataTimeliness: "",
    modelId: "",
    aggregateFun: "",
    calculateColumnId: "",
    calculateColumn: "",
    exoression: "",
    timeColumnId: "",
    timeColumn: "",
    dataType: "",
    unitTypeId: null,
    unitTypeCode: "",
    unitId: "",
    unitCode: "",
    unitName: "",
    caliber: "",
  };
}

/** 根据聚合方式和计算字段生成表达式 */
function buildExpression(aggregateFun, field) {
  if (!field) return "";
  const value = String(aggregateFun || "")
    .trim()
    .toLowerCase();
  if (value === "count(distinct)" || value === "count(distinct )")
    return `count(distinct ${field})`;
  const match = /^(count|sum|max|min|avg)(?:\(\))?$/.exec(value);
  return match ? `${match[1]}(${field})` : "";
}

function updateExpression() {
  form.exoression = buildExpression(form.aggregateFun, form.calculateColumn);
}

/** 提取部门树中的用户节点 */
function flattenUsers(nodes, result = []) {
  for (const item of nodes || []) {
    if (item.userId != null) result.push(item);
    if (Array.isArray(item.children)) flattenUsers(item.children, result);
  }
  return result;
}

/** 回显负责人联系方式 */
function handleOwnerChange() {
  const owner = userOptions.value.find(
    (item) => String(item.userId) === form.ownerUserId
  );
  form.ownerUserContactNumber = owner?.phonenumber || owner?.phoneNumber || "";
}

function modelLabel(item) {
  const name = item.tableNameNotation || item.modelName || "";
  return item.modelComment ? `${name}（${item.modelComment}）` : name;
}

function columnLabel(item) {
  return item.cnName ? `${item.engName}（${item.cnName}）` : item.engName;
}

function formatEntityOptions(rows = [], createdIds = new Set()) {
  return rows.map((item) => ({
    ...item,
    label: item.engName ? `${item.name}（${item.engName}）` : item.name,
    value: item.id,
    isCreated: createdIds.has(String(item.id)),
  }));
}

function formatThemeTreeData(list = []) {
  return list.map((item) => {
    const name =
      item.name ||
      item.themeDomainName ||
      item.domainName ||
      item.label ||
      item.id;
    const abbreviation =
      item.engName || item.shortName || item.code || item.levelCode;
    const newItem = {
      ...item,
      id: String(item.id),
      displayName: abbreviation ? `${name} / ${abbreviation}` : name,
    };
    if (item.children?.length) {
      newItem.children = formatThemeTreeData(item.children);
    }
    return newItem;
  });
}

function buildThemeTree(rows = []) {
  return formatThemeTreeData(proxy.handleTree(rows, "id", "parentId"));
}

function findTreeNode(nodes = [], predicate) {
  for (const node of nodes) {
    if (predicate(node)) return node;
    const found = findTreeNode(node.children || [], predicate);
    if (found) return found;
  }
  return null;
}

/** 加载候选数据，兼容数组及分页响应 */
async function loadOptions(key, target, api, params = {}) {
  const version = (requestVersions[key] || 0) + 1;
  requestVersions[key] = version;
  const currentGeneration = generation;
  loading[key] = true;
  loadErrors[key] = "";
  // 弹窗重开或上游条件切换后，忽略旧请求结果。
  const isCurrent = () =>
    currentGeneration === generation && requestVersions[key] === version;
  try {
    const result = [];
    const seen = new Set();
    let pageNum = 1;
    let loaded = 0;
    while (true) {
      const response = await api({ ...params, pageNum, pageSize: 1000 });
      if (!isCurrent()) return;
      const isArrayResponse = Array.isArray(response.data);
      const rows = isArrayResponse ? response.data : response.data?.rows || [];
      for (const item of rows) {
        const id = String(item.id);
        if (!seen.has(id)) {
          seen.add(id);
          result.push(item);
        }
      }
      loaded += rows.length;
      if (isArrayResponse || loaded >= Number(response.data?.total || 0)) break;
      if (!rows.length) throw new Error("候选分页返回不完整");
      pageNum += 1;
    }
    target.value = result;
  } catch {
    if (isCurrent()) {
      target.value = [];
      loadErrors[key] =
        "候选数据加载失败，请关闭后重新打开或重新选择上游条件。";
    }
  } finally {
    if (isCurrent()) loading[key] = false;
  }
}

/** 清空候选数据并使未完成的请求失效 */
function invalidate(key, target) {
  requestVersions[key] = (requestVersions[key] || 0) + 1;
  target.value = [];
  loading[key] = false;
  loadErrors[key] = "";
}

/** 清空来源逻辑表及其关联字段 */
function clearModel() {
  form.modelId = "";
  form.calculateColumnId = "";
  form.calculateColumn = "";
  form.timeColumnId = "";
  form.timeColumn = "";
  form.exoression = "";
  invalidate("models", modelOptions);
  invalidate("columns", columnOptions);
}

/** 加载与业务实体、数据时效匹配的来源逻辑表 */
async function loadModels() {
  if (!form.entityId || !form.dataTimeliness) return;
  await loadOptions("models", modelOptions, listDmModel, {
    entityId: form.entityId,
    dataTimeliness: form.dataTimeliness,
    tableType: "DIM,DWD",
    validFlag: true,
  });
  // 仅保留已启用的维度、事实逻辑表。
  modelOptions.value = modelOptions.value.filter(
    (item) => item.validFlag === true && ["DIM", "DWD"].includes(item.tableType)
  );
}

/** 加载主题域下的业务实体，并标记是否已创建维度/事实逻辑表 */
async function loadEntities(themeDomainId) {
  if (!themeDomainId) return;
  await loadOptions("entities", entityOptions, listDmEntityWithModelStatus, {
    themeDomainId,
    validFlag: true,
  });
  entityOptions.value = entityOptions.value.map((item) => ({
    ...item,
    value: Number(item.id),
    label: item.engName ? `${item.name}（${item.engName}）` : item.name,
    dimensionCreated: !!item.hasCreatedModel,
    factCreated: !!item.hasCreatedModel,
    created: !!item.hasCreatedModel,
  }));
}

/** 切换数据板块，重新加载主题域 */
async function handleSectionChange() {
  form.themeDomainId = "";
  form.themeDomainCode = "";
  form.entityId = "";
  form.entityType = "";
  form.objType = "";
  form.businessType = "";
  invalidate("themes", themeOptions);
  invalidate("entities", entityOptions);
  clearModel();
  if (form.dataSectionId) {
    await loadOptions("themes", themeOptions, listThemeDomain, {
      dataSectionId: form.dataSectionId,
      validFlag: true,
    });
    themeOptions.value = buildThemeTree(themeOptions.value);
  }
}

/** 切换主题域，重新加载业务实体 */
async function handleThemeChange() {
  const theme = findTreeNode(
    themeOptions.value,
    (item) => String(item.id) === form.themeDomainId
  );
  form.themeDomainCode = theme?.levelCode || "";
  form.entityId = "";
  form.entityType = "";
  form.objType = "";
  form.businessType = "";
  invalidate("entities", entityOptions);
  clearModel();
  if (form.themeDomainId) await loadEntities(form.themeDomainId);
}

/** 切换业务实体，重新加载来源逻辑表 */
async function handleEntityChange(value = form.entityId) {
  const entity = entityOptions.value.find(
    (item) =>
      String(item.id) === String(value) || String(item.value) === String(value)
  );
  form.entityType = entity?.entityType || "";
  form.objType = entity?.objType || "";
  form.businessType = entity?.businessType || "";
  clearModel();
  await loadModels();
}

/** 切换数据时效，重新加载来源逻辑表 */
async function handleTimelinessChange() {
  clearModel();
  await loadModels();
}

/** 切换来源逻辑表，重新加载字段 */
async function handleModelChange() {
  form.calculateColumnId = "";
  form.calculateColumn = "";
  form.timeColumnId = "";
  form.timeColumn = "";
  form.exoression = "";
  invalidate("columns", columnOptions);
  if (form.modelId)
    await loadOptions("columns", columnOptions, listDmModelColumn, {
      modelId: form.modelId,
    });
}

/** 更新计算字段及指标表达式 */
function handleCalculateColumnChange() {
  const column = columnOptions.value.find(
    (item) => String(item.id) === form.calculateColumnId
  );
  form.calculateColumn = column?.engName || "";
  updateExpression();
}

/** 更新统计时间字段名称 */
function handleTimeColumnChange() {
  const column = timeColumnOptions.value.find(
    (item) => String(item.id) === form.timeColumnId
  );
  form.timeColumn = column?.engName || "";
}

function normalizeUnits(nodes) {
  return (nodes || []).map((item) => ({
    ...item,
    id: String(item.id),
    children: normalizeUnits(item.children),
  }));
}

function findUnit(nodes, id, parent = null) {
  for (const item of nodes) {
    if (String(item.id) === String(id)) return { item, parent };
    const found = findUnit(item.children || [], id, item);
    if (found) return found;
  }
  return null;
}

/** 更新度量单位及所属分类 */
function handleUnitChange() {
  const selected = form.unitId
    ? findUnit(unitOptions.value, form.unitId)
    : null;
  form.unitCode = selected?.item.otherData?.code || "";
  form.unitName = selected?.item.name || "";
  form.unitTypeId = selected?.parent?.id || null;
  form.unitTypeCode = selected?.parent?.otherData?.code || "";
}

function updateUnitDropdownHeight() {
  if (!unitDropdownOpen.value) return;
  const select = unitSelectRef.value?.$el;
  const popper = document.querySelector(".metric-atomic-unit-popper");
  if (!select || !popper) return;
  const availableHeight = Math.max(
    0,
    window.innerHeight - select.getBoundingClientRect().bottom - 12
  );
  popper.style.setProperty(
    "--metric-atomic-unit-max-height",
    `${availableHeight}px`
  );
}

function stopUnitDropdownTracking() {
  unitDropdownOpen.value = false;
  window.removeEventListener("resize", updateUnitDropdownHeight);
  document.removeEventListener("scroll", updateUnitDropdownHeight, true);
}

async function handleUnitDropdownVisibleChange(visible) {
  if (!visible) {
    stopUnitDropdownTracking();
    return;
  }
  unitDropdownOpen.value = true;
  window.addEventListener("resize", updateUnitDropdownHeight);
  document.addEventListener("scroll", updateUnitDropdownHeight, true);
  await nextTick();
  updateUnitDropdownHeight();
}

onBeforeUnmount(stopUnitDropdownTracking);

/** 初始化表单及联动选项，编辑或克隆时带入已有定义 */
async function initializeForm() {
  const currentGeneration = ++generation;
  initializing.value = true;
  submitLocked.value = false;
  for (const key of Object.keys(loadErrors)) delete loadErrors[key];
  Object.assign(form, createEmptyForm());
  const initial = props.initialData || {};
  for (const key of Object.keys(form)) {
    if (initial[key] !== undefined) form[key] = initial[key];
  }
  if (initial.validFlag == null) form.validFlag = false;
  if (
    props.mode === "edit" ||
    props.mode === "clone" ||
    Object.keys(initial).length > 0
  ) {
    for (const key of [
      "dataSectionId",
      "themeDomainId",
      "entityId",
      "ownerUserId",
      "modelId",
      "calculateColumnId",
      "timeColumnId",
      "unitId",
    ]) {
      form[key] = String(form[key] ?? "");
    }
  }
  for (const [key, target] of [
    ["themes", themeOptions],
    ["entities", entityOptions],
    ["models", modelOptions],
    ["columns", columnOptions],
  ])
    invalidate(key, target);
  try {
    await Promise.all([
      (async () => {
        loading.managers = true;
        try {
          const response = await deptUserTree();
          if (currentGeneration === generation)
            managerOptions.value = response.data || [];
        } catch {
          if (currentGeneration === generation)
            loadErrors.managers = "负责人数据加载失败，请重新打开弹窗。";
        } finally {
          if (currentGeneration === generation) loading.managers = false;
        }
      })(),
      (async () => {
        loading.units = true;
        try {
          const response = await getMetricAtomicUnitTree();
          if (currentGeneration === generation)
            unitOptions.value = normalizeUnits(response.data);
        } catch {
          if (currentGeneration === generation)
            loadErrors.units = "度量单位加载失败，请重新打开弹窗。";
        } finally {
          if (currentGeneration === generation) loading.units = false;
        }
      })(),
    ]);
    if (currentGeneration !== generation) return;
    if (form.dataSectionId) {
      await loadOptions("themes", themeOptions, listThemeDomain, {
        dataSectionId: form.dataSectionId,
        validFlag: true,
      });
      themeOptions.value = buildThemeTree(themeOptions.value);
    }
    if (currentGeneration !== generation) return;
    if (form.themeDomainId) await loadEntities(form.themeDomainId);
    if (currentGeneration !== generation) return;
    await loadModels();
    if (currentGeneration !== generation) return;
    if (form.modelId)
      await loadOptions("columns", columnOptions, listDmModelColumn, {
        modelId: form.modelId,
      });
  } finally {
    if (currentGeneration === generation) {
      initializing.value = false;
      await nextTick();
      formRef.value?.clearValidate();
    }
  }
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) initializeForm();
    else {
      generation += 1;
      initializing.value = false;
    }
  },
  { immediate: true }
);
watch(
  () => props.submitting,
  (value, previous) => {
    if (previous && !value) submitLocked.value = false;
  },
  { flush: "sync" }
);

function handleVisibleChange(visible) {
  if (!submitPending.value) emit("update:modelValue", visible);
}

/** 提交期间禁止关闭弹窗 */
function handleBeforeClose(done) {
  if (!submitPending.value) done();
}

function handleCancel() {
  if (!submitPending.value) emit("update:modelValue", false);
}

/** 校验表单并提交指标定义 */
async function handleSubmit() {
  if (submitPending.value || initializing.value || loadError.value) return;
  submitLocked.value = true;
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    submitLocked.value = false;
    return;
  }
  const payload = {
    name: form.name,
    engName: form.engName,
    dataSectionId: form.dataSectionId,
    themeDomainId: form.themeDomainId,
    themeDomainCode: form.themeDomainCode,
    entityId: form.entityId,
    entityType: form.entityType,
    objType: form.objType,
    businessType: form.businessType,
    ownerUserId: form.ownerUserId,
    ownerUserContactNumber: form.ownerUserContactNumber,
    validFlag: form.validFlag,
    description: form.description,
    dataTimeliness: form.dataTimeliness,
    modelId: form.modelId,
    aggregateFun: form.aggregateFun,
    calculateColumnId: form.calculateColumnId,
    calculateColumn: form.calculateColumn,
    exoression: form.exoression,
    timeColumnId: form.timeColumnId,
    timeColumn: form.timeColumn,
    dataType: form.dataType,
    unitTypeId: form.unitTypeId,
    unitTypeCode: form.unitTypeCode,
    unitId: form.unitId || null,
    unitCode: form.unitCode,
    unitName: form.unitName,
    caliber: form.caliber,
  };
  if (props.mode === "edit") {
    payload.id = form.id;
    payload.version = form.version;
    payload.updateMsg = form.updateMsg;
  }
  emit("submit", payload);
  // 父组件未进入提交状态时，释放本次提交锁。
  await nextTick();
  if (!props.submitting) submitLocked.value = false;
}
</script>

