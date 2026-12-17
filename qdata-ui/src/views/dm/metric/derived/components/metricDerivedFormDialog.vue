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
  <!-- 与 summaryLogicTable/add 一致：大弹窗、拖拽、公共双列表单与页脚。 -->
  <el-dialog
    v-model="visible"
    draggable
    class="large-dialog metric-derived-form-dialog"
    destroy-on-close
    :close-on-click-modal="!submitPending"
    :close-on-press-escape="!submitPending"
    :show-close="!submitPending"
    @closed="stopUnitDropdownTracking"
    @opened="scheduleConditionTagLayout"
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">{{
        isEdit ? "修改派生指标" : "新增派生指标"
      }}</span>
    </template>
    <qt-guide-tip-panel
      type="hint"
      class="mb15"
      title="派生指标由“原子指标 + 业务限定 + 统计周期”组成，用于定义具体业务场景下的统计指标。请先确定原子指标，再配置业务范围和统计周期。"
    />
    <qt-guide-tip-panel
      v-if="unitLoadError"
      :title="unitLoadError"
      type="warning"
      class="mb15"
    />
    <qt-guide-tip-panel
      v-if="metricOptionsError"
      :title="metricOptionsError"
      type="warning"
      class="mb15"
    />
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="150px"
      :disabled="submitPending"
      class="column-form"
      @submit.prevent
    >
      <div class="h2-title row-full">基本信息</div>
      <el-form-item label="指标英文名" prop="engName">
        <el-input
          v-model="form.engName"
          placeholder="请输入指标英文名称，如：pay_amount_30d"
          maxlength="50个字符"
          :disabled="isEdit"
        />
      </el-form-item>
      <el-form-item label="指标中文名" prop="name">
        <el-input
          v-model="form.name"
          placeholder="请输入指标中文名称，如：近30天支付金额"
          maxlength="50个字符"
        />
      </el-form-item>
      <el-form-item label="数据板块" prop="dataSectionId">
        <data-section-select
          class="data-section-field"
          v-model="form.dataSectionId"
          :options="businessCategoryList"
          :loading="businessLoading"
          :disabled="isEdit"
          @change="handleSectionChange"
        />
      </el-form-item>
      <el-form-item label="所属主题域" prop="themeDomainId">
        <el-tree-select
          v-model="form.themeDomainId"
          :data="dataDomainList"
          :loading="domainLoading"
          :props="{ value: 'id', label: 'displayName', children: 'children' }"
          node-key="id"
          value-key="id"
          placeholder="请先选择数据板块"
          check-strictly
          filterable
          clearable
          :disabled="isEdit"
          @change="handleThemeDomainChange"
        />
      </el-form-item>
      <el-form-item label="统计时效" prop="dataTimeliness">
        <el-select
          v-model="form.dataTimeliness"
          placeholder="请选择统计时效"
          @change="handleTimelinessChange"
        >
          <el-option
            v-for="dict in dm_model_data_timeliness"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="统计粒度" prop="statisticsEntityIds">
        <el-select
          v-model="form.statisticsEntityIds"
          multiple
          :loading="granularityLoading"
          placeholder="请选择统计粒度"
          :disabled="isEdit"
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
        label="归属DWS汇总表"
        prop="summaryTableId"
        :tip="summaryMessage || undefined"
        :class="{ 'summary-not-matched': summaryNotMatched }"
      >
        <template #label>
          <span class="summary-table-label">归属DWS汇总表</span>
        </template>
        <div class="model-select-with-btn">
          <el-input
            :model-value="summaryTableLabel"
            disabled
            :validate-event="false"
            placeholder="系统根据统计时效和统计粒度自动回显，无需手动填写"
          />
          <el-button
            v-if="!isEdit && summaryNotMatched && !summaryLoading"
            type="primary"
            plain
            class="create-model-btn"
            @click="openCreateSummaryModelDialog"
          >
            <i class="iconfont-mini icon-xinzeng mr5"></i>创建逻辑表
          </el-button>
        </div>
      </qt-form-item>
      <el-form-item label="负责人" prop="ownerUserId">
        <el-tree-select
          v-model="form.ownerUserId"
          :data="userList"
          :loading="userLoading"
          :props="{ value: 'userId', label: 'nickName', children: 'children' }"
          value-key="ID"
          check-strictly
          filterable
          placeholder="请选择负责人"
          @change="handleOwnerChange"
        />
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
          class="description-input"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入指标用途、应用场景等补充说明。"
        />
      </el-form-item>
      <div class="h2-title row-full">
        计算信息
        <span class="form-item-description"
          >示例：支付金额+支付成功+近30天 → 近30天支付成功金额</span
        >
      </div>
      <qt-form-item
        label="原子指标"
        prop="atomicId"
        tip="选择该统计指标所基于的基础指标，如「支付金额」「订单数量」。"
      >
        <el-select
          v-model="form.atomicId"
          filterable
          clearable
          class="calculation-select"
          :loading="metricOptionsLoading"
          :disabled="
            isEdit ||
            !hasMetricOptionsCriteria ||
            metricOptionsLoading ||
            !!metricOptionsError
          "
          :placeholder="
            hasMetricOptionsCriteria
              ? '请选择原子指标'
              : '请先选择统计粒度和统计时效'
          "
          no-data-text="无数据"
          @change="handleAtomicChange"
        >
          <el-option
            v-for="item in atomicOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="业务限定"
        prop="conditionId"
        tip="限定指标统计的数据范围，如“支付成功”“已完成订单”。"
      >
        <el-select
          v-model="form.conditionId"
          multiple
          filterable
          clearable
          ref="conditionSelectRef"
          collapse-tags
          collapse-tags-tooltip
          :max-collapse-tags="maxConditionTags"
          popper-class="metric-derived-condition-select"
          class="calculation-select single-line-multi-select"
          :loading="metricOptionsLoading"
          :disabled="
            !hasMetricOptionsCriteria ||
            metricOptionsLoading ||
            !!metricOptionsError ||
            (!isEdit && !form.atomicId)
          "
          :placeholder="
            !isEdit && !form.atomicId
              ? '请先选择原子指标'
              : hasMetricOptionsCriteria
              ? '请选择业务限定'
              : '请先选择统计粒度和统计时效'
          "
          no-data-text="无数据"
        >
          <el-option
            v-for="item in conditionOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </qt-form-item>
      <el-form-item label="统计周期" prop="period">
        <el-select
          v-model="form.period"
          clearable
          placeholder="请选择统计周期"
          :disabled="!form.dataTimeliness"
          class="calculation-select"
        >
          <el-option
            v-for="item in dm_metric_derived_statistic_period"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <div class="h2-title row-full">结果属性与口径</div>
      <el-form-item label="数据类型" prop="dataType">
        <el-select
          v-model="form.dataType"
          filterable
          clearable
          placeholder="请选择数据类型"
        >
          <el-option
            v-for="item in column_type"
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
          :loading="unitLoading"
          placement="bottom-start"
          :fallback-placements="[]"
          popper-class="metric-derived-unit-popper"
          placeholder="请选择度量单位"
          @change="handleUnitChange"
          @visible-change="handleUnitDropdownVisibleChange"
        />
      </el-form-item>
      <el-form-item label="指标口径" prop="caliber" class="row-full">
        <el-input
          v-model="form.caliber"
          class="caliber-input"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="说明该指标统计什么、统计哪些数据以及如何计算，用于统一指标的业务含义和统计范围。"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="submitPending" @click="visible = false"
          >取消</el-button
        >
        <el-button type="primary" :loading="submitPending" @click="handleSubmit"
          >确认</el-button
        >
      </div>
    </template>
  </el-dialog>
  <!-- 创建汇总逻辑表直接在当前页打开弹窗，保存成功后自动重新匹配归属 DWS 汇总表。 -->
  <summary-model-form
    ref="summaryFormRef"
    :user-list="userList"
    @success="handleSummaryCreated"
  />
</template>

<script setup name="DmMetricDerivedFormDialog">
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
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import SummaryModelForm from "@/views/dm/model/summaryLogicTable/add/index.vue";
import {
  validateAlphaNumUnderscore,
  validateTrimmedRequired,
} from "@/utils/validate";
import { listDataSection } from "@/api/dm/dataSection/dataSection";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { listDmEntity } from "@/api/dm/entity/entity";
import { deptUserTree } from "@/api/system/system/user";
import { matchDwsModel } from "@/api/dm/model/model";
import {
  checkDerivedEngName,
  getDerivedOptionsByGrains,
} from "@/api/dm/metric/derived";
import { getMetricAtomicUnitTree } from "@/api/dm/metricAtomic/metricAtomic";
import { handleTree } from "@/utils/anivia";

const { proxy } = getCurrentInstance();
const {
  dm_model_data_timeliness,
  column_type,
  dm_metric_derived_statistic_period,
} = proxy.useDict(
  "dm_model_data_timeliness",
  "column_type",
  "dm_metric_derived_statistic_period"
);

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  record: { type: Object, default: null },
  submitting: { type: Boolean, default: false },
});
const emit = defineEmits(["update:modelValue", "submit"]);
const visible = computed({
  get: () => props.modelValue,
  set: (value) => {
    if (!submitPending.value) emit("update:modelValue", value);
  },
});
const formRef = ref(null);
const form = reactive(createEmptyDerivedForm());
const isEdit = computed(() => Boolean(props.record?.id));
const hydratingRecord = ref(false);

const submitLocked = ref(false);
const submitPending = computed(() => props.submitting || submitLocked.value);
// 下拉数据、表单联动和生命周期均在当前弹窗内维护，与原子指标新增页一致。
// 数据板块、主题域、统计粒度和负责人选项。
const listParams = {
  pageNum: 1,
  pageSize: 1000,
  orderByColumn: "create_time",
  isAsc: "descending",
  validFlag: true,
};
const getRows = (response) => {
  const rows = response.data?.rows || response.data || response.rows || [];
  return Array.isArray(rows) ? rows : [];
};

function formatTreeData(list) {
  return list.map((item) => {
    const abbreviation = item.engName || item.shortName;
    return {
      ...item,
      id: Number(item.id),
      displayName: abbreviation ? `${item.name} / ${abbreviation}` : item.name,
      ...(item.children?.length
        ? { children: formatTreeData(item.children) }
        : {}),
    };
  });
}

const businessCategoryList = ref([]);
const dataDomainList = ref([]);
const granularityOptions = ref([]);
const userList = ref([]);
const businessLoading = ref(false);
const domainLoading = ref(false);
const granularityLoading = ref(false);
const userLoading = ref(false);
const states = {
  business: {
    options: businessCategoryList,
    loading: businessLoading,
    version: 0,
  },
  domain: { options: dataDomainList, loading: domainLoading, version: 0 },
  grain: {
    options: granularityOptions,
    loading: granularityLoading,
    version: 0,
  },
  user: { options: userList, loading: userLoading, version: 0 },
};

function clearOptions(key) {
  const state = states[key];
  state.version += 1;
  state.options.value = [];
  state.loading.value = false;
}

async function loadOptions(key, request, format) {
  const state = states[key];
  const version = ++state.version;
  state.options.value = [];
  state.loading.value = true;
  try {
    const response = await request();
    if (version === state.version)
      state.options.value = format(getRows(response));
  } catch (error) {
    // 请求层统一显示接口错误；失败后保持空选项，不回退到 mock。
    console.error("获取汇总表表单选项失败:", error);
  } finally {
    if (version === state.version) state.loading.value = false;
  }
}

function fetchBusinessOptions() {
  return loadOptions(
    "business",
    () => listDataSection({ ...listParams }),
    formatTreeData
  );
}

function fetchUserOptions() {
  return loadOptions("user", deptUserTree, (rows) => rows);
}

function fetchDataDomain(dataSectionId) {
  clearOptions("domain");
  clearOptions("grain");
  if (!dataSectionId) return;
  return loadOptions(
    "domain",
    () => listThemeDomain({ ...listParams, dataSectionId }),
    (rows) => formatTreeData(handleTree(rows, "id", "parentId"))
  );
}

function fetchGranularityOptions(themeDomainId) {
  clearOptions("grain");
  if (!themeDomainId) return;
  // 统计粒度包含维度表对应的业务对象及事实表对应的业务活动，保持实体 ID 用于 DWS 匹配。
  const params = { ...listParams, themeDomainId };
  // 编辑回显包含已停用但未删除的粒度；新增仍仅允许选择启用粒度。
  if (isEdit.value) delete params.validFlag;
  return loadOptions(
    "grain",
    () => listDmEntity(params),
    (rows) =>
      rows.map((item) => ({
        ...item,
        label: item.name,
        value: Number(item.id),
      }))
  );
}

function resetDependentOptions() {
  clearOptions("domain");
  clearOptions("grain");
}

// 度量单位选项及弹层行为。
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

const unitOptions = ref([]);
const unitLoading = ref(false);
const unitLoadError = ref("");
const unitSelectRef = ref(null);
const unitDropdownOpen = ref(false);
const unitTreeProps = { value: "id", label: "name", children: "children" };
let unitRequestVersion = 0;

async function fetchUnitOptions() {
  const version = ++unitRequestVersion;
  unitLoading.value = true;
  unitLoadError.value = "";
  unitOptions.value = [];
  try {
    const response = await getMetricAtomicUnitTree();
    if (version === unitRequestVersion)
      unitOptions.value = normalizeUnits(response.data);
  } catch {
    if (version === unitRequestVersion)
      unitLoadError.value = "度量单位加载失败，请重新打开弹窗。";
  } finally {
    if (version === unitRequestVersion) unitLoading.value = false;
  }
}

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
  const popper = document.querySelector(".metric-derived-unit-popper");
  if (!select || !popper) return;
  // 原子指标使用相同的 12px 底部留白与可用高度算法。
  const availableHeight = Math.max(
    0,
    window.innerHeight - select.getBoundingClientRect().bottom - 12
  );
  popper.style.setProperty(
    "--metric-derived-unit-max-height",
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

function resetUnitOptions() {
  unitRequestVersion += 1;
  unitOptions.value = [];
  unitLoading.value = false;
  unitLoadError.value = "";
  stopUnitDropdownTracking();
}

// 根据统计粒度加载原子指标和业务限定。
function formatOptions(items) {
  return items.map((item) => ({
    ...item,
    value: item.id,
    label: item.engName ? `${item.name}（${item.engName}）` : item.name,
  }));
}

function handleAtomicChange(value) {
  const selected = atomicOptions.value.find(
    (item) => String(item.value) === String(value)
  );
  if (!isEdit.value) {
    const allowedIds = new Set(
      conditionOptions.value.map((item) => String(item.value))
    );
    form.conditionId = form.conditionId.filter((id) =>
      allowedIds.has(String(id))
    );
  }
  if (!selected) return;
  form.dataType = selected.dataType || null;
  // 单位树的节点ID已统一转为字符串，保持相同类型以回显单位名称。
  form.unitId = selected.unitId != null ? String(selected.unitId) : null;
  form.unitCode = selected.unitCode || "";
  form.unitName = selected.unitName || "";
  form.unitTypeId = selected.unitTypeId ?? null;
  form.unitTypeCode = selected.unitTypeCode || "";
  formRef.value?.clearValidate(["dataType", "unitId"]);
}

const atomicOptions = ref([]);
const allConditionOptions = ref([]);
const conditionOptions = computed(() => {
  // 仅新建收紧范围，编辑保留历史跨表限定的回显和选择能力。
  if (isEdit.value) return allConditionOptions.value;
  const selected = atomicOptions.value.find(
    (item) => String(item.value) === String(form.atomicId)
  );
  if (selected?.modelId == null) return [];
  return allConditionOptions.value.filter(
    (item) =>
      item.modelId != null && String(item.modelId) === String(selected.modelId)
  );
});
const conditionSelectRef = ref(null);
const maxConditionTags = ref(1);
let conditionResizeObserver;
let observedConditionElement;
let observedConditionWidth;
let conditionTagLayoutScheduled = false;

// 沿用业务实体新增弹窗：先测量完整标签，再按可用宽度折叠，避免换行撑高。
function scheduleConditionTagLayout() {
  if (!props.modelValue || conditionTagLayoutScheduled) return;
  conditionTagLayoutScheduled = true;
  nextTick(async () => {
    try {
      maxConditionTags.value = Math.max(form.conditionId.length, 1);
      await nextTick();
      maxConditionTags.value = calculateConditionTagCount();
      observeConditionSelectWidth();
    } finally {
      conditionTagLayoutScheduled = false;
    }
  });
}

function calculateConditionTagCount() {
  const selectedCount = form.conditionId.length;
  if (selectedCount <= 1) return 1;
  const selectionElement = conditionSelectRef.value?.$el?.querySelector(
    ".el-select__selection"
  );
  if (!selectionElement) return selectedCount;
  const tagElements = Array.from(
    selectionElement.querySelectorAll(
      ":scope > .el-select__selected-item > .el-tag"
    )
  );
  if (tagElements.length !== selectedCount) return selectedCount;
  const gap =
    Number.parseFloat(getComputedStyle(selectionElement).columnGap) || 0;
  const availableWidth = selectionElement.getBoundingClientRect().width - 1;
  const tagWidths = tagElements.map((tag) => tag.getBoundingClientRect().width);
  const fullWidth =
    tagWidths.reduce((total, width) => total + width, 0) +
    gap * (selectedCount - 1);
  if (fullWidth <= availableWidth) return selectedCount;
  let visibleTagsWidth = 0;
  let visibleTagCount = 0;
  for (let visibleCount = 0; visibleCount < selectedCount; visibleCount += 1) {
    const collapsedWidth = measureConditionCollapsedTagWidth(
      tagElements[0],
      selectedCount - visibleCount,
      selectionElement
    );
    if (visibleTagsWidth + collapsedWidth + gap * visibleCount > availableWidth)
      break;
    visibleTagCount = visibleCount;
    visibleTagsWidth += tagWidths[visibleCount];
  }
  return visibleTagCount;
}

function measureConditionCollapsedTagWidth(
  sourceTag,
  hiddenCount,
  selectionElement
) {
  const collapsedTag = sourceTag.cloneNode(true);
  collapsedTag.querySelector(".el-tag__close")?.remove();
  const textElement = collapsedTag.querySelector(".el-select__tags-text");
  if (textElement) textElement.textContent = "+ " + hiddenCount;
  Object.assign(collapsedTag.style, {
    position: "fixed",
    visibility: "hidden",
    maxWidth: "none",
  });
  selectionElement.appendChild(collapsedTag);
  const width = collapsedTag.getBoundingClientRect().width;
  collapsedTag.remove();
  return width;
}

function observeConditionSelectWidth() {
  if (typeof ResizeObserver === "undefined") return;
  if (!conditionResizeObserver) {
    conditionResizeObserver = new ResizeObserver((entries) => {
      const width = entries[0]?.contentRect.width;
      if (width == null) return;
      const changed =
        observedConditionWidth == null ||
        Math.abs(observedConditionWidth - width) >= 0.5;
      observedConditionWidth = width;
      if (changed) scheduleConditionTagLayout();
    });
  }
  const element = conditionSelectRef.value?.$el;
  if (element === observedConditionElement) return;
  conditionResizeObserver.disconnect();
  observedConditionElement = element;
  observedConditionWidth = undefined;
  if (element) conditionResizeObserver.observe(element);
}

watch(
  () => [
    props.modelValue,
    ...form.conditionId,
    ...conditionOptions.value.map((item) => item.label),
  ],
  scheduleConditionTagLayout,
  { flush: "post" }
);
watch(conditionSelectRef, () => nextTick(observeConditionSelectWidth), {
  flush: "post",
});
const metricOptionsLoading = ref(false);
const metricOptionsError = ref("");
const hasMetricOptionsCriteria = computed(
  () => form.statisticsEntityIds.length > 0 && !!form.dataTimeliness
);
let metricOptionsTimer;
let metricOptionsRequestVersion = 0;

function clearMetricOptions() {
  clearTimeout(metricOptionsTimer);
  metricOptionsRequestVersion += 1;
  atomicOptions.value = [];
  allConditionOptions.value = [];
  metricOptionsLoading.value = false;
  metricOptionsError.value = "";
  if (!hydratingRecord.value) {
    form.atomicId = null;
    form.conditionId = [];
  }
}

watch(
  () =>
    JSON.stringify([
      props.modelValue,
      form.dataTimeliness,
      [...new Set(form.statisticsEntityIds.map(String))].sort(),
    ]),
  (signature) => {
    clearMetricOptions();
    const [visible, timeliness, ids] = JSON.parse(signature);
    if (!visible || !timeliness || !ids.length) return;
    const version = metricOptionsRequestVersion;
    metricOptionsLoading.value = true;
    metricOptionsTimer = setTimeout(async () => {
      try {
        const response = await getDerivedOptionsByGrains(
          ids,
          String(timeliness)
        );
        if (version !== metricOptionsRequestVersion) return;
        atomicOptions.value = formatOptions(response.data?.atomicOptions || []);
        allConditionOptions.value = formatOptions(
          response.data?.conditionOptions || []
        );
      } catch (error) {
        if (version === metricOptionsRequestVersion) {
          metricOptionsError.value =
            error.message ||
            "原子指标和业务限定查询失败，请重新选择统计粒度或统计时效。";
        }
      } finally {
        if (version === metricOptionsRequestVersion)
          metricOptionsLoading.value = false;
      }
    }, 250);
  },
  { flush: "sync", immediate: true }
);

// 根据统计时效和统计粒度匹配归属 DWS 汇总表。
const summaryLoading = ref(false);
const summaryMessage = ref("");
const summaryNotMatched = ref(false);
const summaryTableLabel = computed(() =>
  form.summaryTableName
    ? `${form.summaryTableName}（${form.summaryTableComment}）`
    : ""
);
let summaryTimer;
let summaryRequestVersion = 0;

// 直接在当前页打开汇总表新增弹窗，并预填当前已选的板块、主题域、时效和粒度。
const summaryFormRef = ref(null);

function openCreateSummaryModelDialog() {
  if (isEdit.value || !summaryNotMatched.value || summaryLoading.value) return;
  summaryFormRef.value?.open({
    title: "新增汇总逻辑表",
    info: false,
    prefill: {
      dataSectionId: form.dataSectionId ?? null,
      themeDomainId: form.themeDomainId ?? null,
      dataTimeliness: form.dataTimeliness ?? null,
      statisticsEntityIds: [...new Set(form.statisticsEntityIds.map(Number))],
    },
  });
}

// 汇总表保存成功后立即重新匹配，保留已填写的指标信息。
function handleSummaryCreated() {
  scheduleSummaryMatch(
    JSON.stringify([true, form.dataTimeliness, form.statisticsEntityIds])
  );
}

function clearMatch() {
  clearTimeout(summaryTimer);
  summaryRequestVersion += 1;
  summaryLoading.value = false;
  summaryMessage.value = "";
  summaryNotMatched.value = false;
  Object.assign(form, {
    summaryTableId: "",
    summaryTableName: "",
    summaryTableComment: "",
  });
  formRef.value?.clearValidate("summaryTableId");
}

watch(
  () =>
    JSON.stringify([
      props.modelValue,
      form.dataTimeliness,
      [...new Set(form.statisticsEntityIds.map(String))].sort(),
    ]),
  scheduleSummaryMatch,
  { flush: "sync", immediate: true }
);

function scheduleSummaryMatch(signature) {
  clearMatch();
  const [visible, timeliness, ids] = JSON.parse(signature);
  if (!visible || !timeliness || !ids.length) return;
  const version = summaryRequestVersion;
  summaryLoading.value = true;
  summaryTimer = setTimeout(async () => {
    try {
      const response = await matchDwsModel(String(timeliness), ids);
      if (version !== summaryRequestVersion) return;
      const table = response.data;
      if (table?.id != null) {
        Object.assign(form, {
          summaryTableId: table.id,
          summaryTableName: table.tableNameNotation || "",
          summaryTableComment: table.modelComment || "",
        });
        formRef.value?.clearValidate("summaryTableId");
      } else {
        summaryNotMatched.value = true;
        summaryMessage.value = "未找到对应汇总逻辑表，请先创建。";
      }
    } catch (error) {
      if (version === summaryRequestVersion)
        summaryMessage.value =
          error.message || "汇总表查询失败，请重新选择统计时效或统计粒度。";
    } finally {
      if (version === summaryRequestVersion) summaryLoading.value = false;
    }
  }, 250);
}

function createEmptyDerivedForm() {
  return {
    engName: "",
    name: "",
    dataSectionId: null,
    themeDomainId: null,
    dataTimeliness: null,
    statisticsEntityIds: [],
    summaryTableId: "",
    summaryTableName: "",
    summaryTableComment: "",
    ownerUserId: null,
    ownerUserContactNumber: "",
    validFlag: false,
    description: "",
    atomicId: null,
    conditionId: [],
    period: null,
    dataType: null,
    unitId: null,
    unitCode: "",
    unitName: "",
    unitTypeId: null,
    unitTypeCode: "",
    caliber: "",
  };
}

function buildDerivedPayload(form) {
  // 只提交持久化字段和校验所需粒度；名称等列表展示值由后端关联查询。
  return {
    engName: form.engName.trim(),
    name: form.name.trim(),
    dataSectionId: form.dataSectionId,
    themeDomainId: form.themeDomainId,
    dataTimeliness: form.dataTimeliness,
    statisticsEntityIds: [...form.statisticsEntityIds],
    modelId: form.summaryTableId,
    ownerUserId: form.ownerUserId,
    validFlag: form.validFlag,
    atomicId: form.atomicId,
    bizConditionIds: [...form.conditionId],
    statisticPeriod: form.period,
    dataType: form.dataType,
    unitId: form.unitId || null,
    description: form.description.trim(),
    caliber: form.caliber.trim(),
  };
}

const requiredRule = (message, trigger = "change") => ({
  required: true,
  validator: validateTrimmedRequired(message),
  trigger,
});
const rules = {
  engName: [
    requiredRule("指标英文名不能为空", ["blur", "change"]),
    {
      validator:
        validateAlphaNumUnderscore("指标英文名只能包含字母、数字和下划线"),
      trigger: ["blur", "change"],
    },
    {
      validator: async (_rule, value) => {
        const name = String(value || "").trim();
        if (!name || name.length > 50 || !/^[A-Za-z0-9_]+$/.test(name)) return;
        if (isEdit.value && name === props.record?.engName) return;
        const response = await checkDerivedEngName(
          name,
          isEdit.value ? props.record.id : undefined
        );
        // 忽略用户继续输入或关闭弹窗后的旧结果，保存接口仍重新校验唯一性。
        if (
          props.modelValue &&
          name === form.engName.trim() &&
          response.data !== true
        ) {
          throw new Error("指标英文名已存在");
        }
      },
      trigger: "blur",
    },
    { max: 50, message: "指标英文名不能超过50个字符", trigger: "blur" },
  ],
  name: [
    requiredRule("指标中文名不能为空", ["blur", "change"]),
    { max: 50, message: "指标中文名不能超过50个字符", trigger: "blur" },
  ],
  dataSectionId: [requiredRule("请选择数据板块")],
  themeDomainId: [requiredRule("请选择主题域")],
  dataTimeliness: [requiredRule("请选择统计时效")],
  statisticsEntityIds: [
    {
      required: true,
      type: "array",
      min: 1,
      message: "请选择统计粒度",
      trigger: "change",
    },
  ],
  summaryTableId: [
    {
      required: true,
      validator: (_rule, value, callback) => {
        callback(
          value
            ? undefined
            : new Error(
                summaryMessage.value ||
                  "请先选择统计时效和统计粒度，以匹配DWS汇总表"
              )
        );
      },
      trigger: "change",
    },
  ],
  atomicId: [requiredRule("请选择原子指标")],
  period: [requiredRule("请选择统计周期")],
  dataType: [requiredRule("请选择数据类型")],
  description: [
    { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
  ],
  caliber: [
    requiredRule("指标口径不能为空", ["blur", "change"]),
    { max: 256, message: "指标口径不能超过256个字符", trigger: "blur" },
  ],
};

watch(
  () => props.modelValue,
  async (value) => {
    clearOptions("business");
    clearOptions("user");
    resetDependentOptions();
    resetUnitOptions();
    if (!value) return;
    Object.assign(form, createEmptyDerivedForm());
    hydratingRecord.value = false;
    submitLocked.value = false;
    if (props.record?.id) {
      hydratingRecord.value = true;
      await Promise.all([
        fetchBusinessOptions(),
        fetchUserOptions(),
        fetchUnitOptions(),
      ]);
      const record = props.record;
      form.dataSectionId = record.dataSectionId ?? null;
      await fetchDataDomain(form.dataSectionId);
      form.themeDomainId = record.themeDomainId ?? null;
      await fetchGranularityOptions(form.themeDomainId);
      Object.assign(form, {
        engName: record.engName || "",
        name: record.name || "",
        dataTimeliness: record.dataTimeliness ?? null,
        statisticsEntityIds: Array.isArray(record.statisticsEntityIds)
          ? record.statisticsEntityIds.map(Number)
          : [],
        summaryTableId: record.modelId ?? "",
        summaryTableName: record.summaryTableName || "",
        summaryTableComment: record.summaryTableComment || "",
        ownerUserId: record.ownerUserId ?? null,
        ownerUserContactNumber: record.ownerUserContactNumber || "",
        validFlag: record.validFlag ?? false,
        description: record.description || "",
        atomicId: record.atomicId ?? null,
        conditionId: Array.isArray(record.bizConditionIds)
          ? [...record.bizConditionIds]
          : [],
        period: record.statisticPeriod ?? null,
        dataType: record.dataType ?? null,
        unitId: record.unitId != null ? String(record.unitId) : null,
        unitCode: record.unitCode || "",
        unitName: record.unitName || "",
        unitTypeId: record.unitTypeId ?? null,
        unitTypeCode: record.unitTypeCode || "",
        caliber: record.caliber || "",
      });
      hydratingRecord.value = false;
      await nextTick();
      formRef.value?.clearValidate();
      return;
    }
    fetchBusinessOptions();
    fetchUserOptions();
    fetchUnitOptions();
    await nextTick();
    formRef.value?.clearValidate();
  }
);

function handleSectionChange(value) {
  form.themeDomainId = null;
  form.statisticsEntityIds = [];
  fetchDataDomain(value);
  formRef.value?.clearValidate([
    "themeDomainId",
    "statisticsEntityIds",
    "summaryTableId",
  ]);
}

function handleThemeDomainChange(value) {
  form.statisticsEntityIds = [];
  fetchGranularityOptions(value);
  formRef.value?.clearValidate(["statisticsEntityIds", "summaryTableId"]);
}

function handleTimelinessChange() {
  form.period = null;
  formRef.value?.clearValidate("period");
}

function handleOwnerChange(value) {
  const findUser = (nodes) => {
    for (const item of nodes) {
      if (item.userId != null && String(item.userId) === String(value))
        return item;
      const user = findUser(item.children || []);
      if (user) return user;
    }
    return null;
  };
  form.ownerUserContactNumber = findUser(userList.value)?.phonenumber || "";
}

async function handleSubmit() {
  if (submitPending.value) return;
  submitLocked.value = true;
  try {
    const valid = await formRef.value?.validate().catch(() => false);
    if (valid) emit("submit", buildDerivedPayload(form));
  } finally {
    submitLocked.value = false;
  }
}
onBeforeUnmount(() => {
  conditionResizeObserver?.disconnect();
  clearOptions("business");
  clearOptions("user");
  resetDependentOptions();
  resetUnitOptions();
  clearMetricOptions();
  clearMatch();
});
</script>

<style scoped lang="scss">
// 公共双列表单使用1fr的默认最小内容宽度；单行标签会把整列撑宽。
// 限定为原有两列可用宽度，标签测量和折叠才能基于实际输入框宽度。
.column-form {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.column-form :deep(.el-form-item),
.column-form :deep(.el-form-item__content) {
  min-width: 0;
}

.single-line-multi-select {
  min-width: 0;
  max-width: 100%;
}

// 外观继承汇总表新增弹窗及 qdata.scss/anivia.scss 的公共样式。
:deep(.el-select),
:deep(.el-tree-select),
.data-section-select {
  width: 100%;
}

// 未选择数据板块时不保留空图标前缀的间距。
.data-section-field :deep(.el-select__prefix:empty) {
  display: none;
}

// 禁用状态的提示文字与可用下拉框一致，已选值仍使用默认文字颜色。
.calculation-select :deep(.el-select__placeholder.is-transparent) {
  color: var(--el-text-color-placeholder) !important;
}

// 来自 businessEntityDialog.vue 的单行多选样式。
.single-line-multi-select :deep(.el-select__selection) {
  min-height: 24px;
  flex-wrap: nowrap;
  overflow: hidden;
}

.single-line-multi-select
  :deep(.el-select__selected-item:not(.el-select__placeholder)) {
  min-width: 0;
  flex: 0 0 auto;
}

// 保留参考表单的标签宽度，较长的 DWS 标签按原型显示为一行。
.summary-table-label {
  white-space: nowrap;
}

.summary-not-matched :deep(.tip-content) {
  color: var(--el-color-danger);
}

// 复用关联维度弹窗的按钮样式、间距和收缩规则。
.model-select-with-btn {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  width: 100%;

  :deep(.el-input) {
    flex: 1 1 auto;
    min-width: 0;
  }
}

.create-model-btn {
  flex: 0 0 auto;
  white-space: nowrap;
}

// 沿用原子指标单位下拉的默认高度；弹层 Teleport 到 body，使用全局选择器。
:global(.metric-derived-unit-popper .el-select-dropdown__wrap) {
  max-height: var(--metric-derived-unit-max-height, 274px);
}

// 沿用数据板块新增表单的数据负责人下拉样式。
:global(.metric-derived-condition-select .el-select-dropdown__item.selected) {
  background-color: var(--qt-surface-background);
}

:global(.metric-derived-condition-select .el-select-dropdown__item.hover),
:global(.metric-derived-condition-select .el-select-dropdown__item:hover) {
  background-color: var(--el-fill-color-light);
}
</style>
