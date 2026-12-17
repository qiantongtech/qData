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
    v-model="dialogVisible"
    :title="dialogTitle"
    width="800px"
    destroy-on-close
  >
    <qt-guide-tip-panel
      type="hint"
      class="mb15"
      allow-wrap
      title="业务实体用于描述业务中需要统一管理的对象或活动，例如客户、商品、订单、支付等。通过定义实体类型及实体间的继承、关联关系，可形成统一的业务对象体系。"
    />

    <el-form
      ref="formRef"
      :model="entityForm"
      :rules="formRules"
      label-width="112px"
      @submit.prevent
      class="column-form"
    >
      <div class="h2-title row-full">基础信息</div>
      <el-form-item label="数据板块" prop="dataSectionId" class="row-full">
        <el-input :model-value="resolvedDataBoardName" disabled>
          <template #prefix>
            <img :src="resolvedDataBoardIcon" alt="" class="data-board-icon" />
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="所属主题域" prop="themeDomainId" :rules="themeDomainRules" class="row-full">
        <el-tree-select
          v-model="entityForm.themeDomainId"
          :data="themeDomainTreeOptions"
          :props="themeDomainTreeProps"
          value-key="id"
          check-strictly
          filterable
          clearable
          placeholder="请选择所属主题域"
          :disabled="isEditMode || fixedThemeDomain"
          @change="handleThemeDomainChange"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="实体名称" prop="name" class="row-full">
        <el-input v-model="entityForm.name" placeholder="请输入实体名称，支持中文、英文字母、数字、下划线和短横线" />
      </el-form-item>
      <el-form-item label="实体英文名称" prop="engName" class="row-full">
        <el-input v-model="entityForm.engName" placeholder="请输入实体英文名称，仅支持英文字母、数字和下划线" />
      </el-form-item>
      <el-form-item label="实体类型" class="row-full" prop="entityType">
        <entity-type-card-group
          v-model="entityForm.entityType"
          :options="entityTypeOptions"
          :disabled="isEditMode"
          @change="selectEntityType"
        />
      </el-form-item>
      <qt-form-item label="对象类型" prop="objectType" :tip="objectTypeHelpText" class="row-full">
        <el-select v-model="entityForm.objectType" placeholder="请选择对象类型" :disabled="isEditMode" style="width: 100%">
          <el-option
            v-for="dict in objectTypeOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </qt-form-item>
      <el-form-item label="负责人" prop="ownerUserId" class="row-full">
        <el-select v-model="entityForm.ownerUserId" placeholder="请选择负责人" @change="handleOwnerChange" clearable style="width: 100%">
          <!-- userId 统一转 String，确保与后端详情返回的 ownerUserId 类型一致，el-select 严格相等匹配才能回显 -->
          <el-option v-for="item in managerOptions" :key="item.userId" :label="item.nickName" :value="String(item.userId)" />
        </el-select>
      </el-form-item>
      <el-form-item label="联系方式" prop="contact" class="row-full">
        <el-input v-model="entityForm.contact" maxlength="30个字符" placeholder="请输入联系方式" disabled />
      </el-form-item>
      <el-form-item label="描述" class="row-full" prop="description">
        <el-input v-model="entityForm.description" type="textarea"  maxlength="256个字符" :rows="3" show-word-limit placeholder="请填写描述，建议说明实体的业务含义、覆盖范围、核心特征及典型使用场景" />
      </el-form-item>

      <!-- 关系配置区域：业务对象-层级对象时整体隐藏 -->
      <template v-if="showRelationSection">
        <div class="h2-title row-full">关系配置</div>

        <!-- 业务对象分支 -->
        <template v-if="entityForm.entityType === 'object'">
          <!-- 业务对象 + 普通对象：继承实体为单选，关联实体为多选 -->
          <qt-form-item label="继承自实体" class="row-full" prop="parentEntityId" tip="继承父对象的基础属性，同时可增加自身特有属性。">
            <el-select v-model="entityForm.parentEntityId" :disabled="fixedParent" filterable placeholder="请选择继承自实体" clearable @change="handleParentEntityChange" style="width: 100%">
              <el-option v-for="item in inheritEntityOptions" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </qt-form-item>
          <qt-form-item label="关联实体" class="row-full" prop="relEntityIds" tip="用于描述对象之间的业务关系，例如：客户关联地址、订单关联客户。">
            <el-select ref="relEntitySelectRef" v-model="entityForm.relEntityIds" :disabled="fixedRelated" filterable multiple collapse-tags collapse-tags-tooltip :max-collapse-tags="maxCollapseTags.relEntityIds" tag-type="primary" placeholder="请选择与当前对象存在关联关系的其他实体" clearable style="width: 100%">
              <el-option v-for="item in relatedEntityOptions" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </qt-form-item>
        </template>

        <!-- 业务活动分支 -->
        <template v-else>
          <!-- 业务活动 + 业务事件：只展示「关联实体」 -->
          <template v-if="entityForm.objectType === '1'">
            <qt-form-item label="关联实体" class="row-full" prop="relEntityIds" tip="选择与当前业务活动相关的业务对象，用于描述活动涉及的主体或业务对象关系。例如：订单关联客户、商品。">
              <el-select ref="relEntitySelectRef" v-model="entityForm.relEntityIds" :disabled="fixedRelated" filterable multiple collapse-tags collapse-tags-tooltip :max-collapse-tags="maxCollapseTags.relEntityIds" tag-type="primary" placeholder="请选择关联实体" clearable style="width: 100%">
                <el-option v-for="item in relatedEntityOptions" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </qt-form-item>
          </template>
          <!-- 业务活动 + 业务流程：保持原样（关联实体 + 前序业务流程 + 流程事件） -->
          <template v-else>
            <qt-form-item label="关联实体" class="row-full" prop="relEntityIds" tip="选择与当前业务活动相关的业务对象，用于描述活动涉及的主体或业务对象关系。例如：订单关联客户、商品。">
              <el-select ref="relEntitySelectRef" v-model="entityForm.relEntityIds" :disabled="fixedRelated" filterable multiple collapse-tags collapse-tags-tooltip :max-collapse-tags="maxCollapseTags.relEntityIds" tag-type="primary" placeholder="请选择关联实体" clearable style="width: 100%">
                <el-option v-for="item in relatedEntityOptions" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </qt-form-item>
            <qt-form-item label="前序业务流程" class="row-full" prop="beforeEntityIds" tip="选择当前业务活动所属的业务流程，用于明确该活动在业务流程中的位置。例如：订单创建属于订单处理流程。">
              <el-select ref="beforeEntitySelectRef" v-model="entityForm.beforeEntityIds" filterable multiple collapse-tags collapse-tags-tooltip :max-collapse-tags="maxCollapseTags.beforeEntityIds" tag-type="primary" placeholder="请选择前序业务流程" clearable style="width: 100%">
                <el-option
                  v-for="item in processOptions"
                  :key="item.id"
                  :label="isUnavailableBeforeEntity(item.id) ? `${item.name}（已作为其他流程的前序）` : item.name"
                  :value="item.id"
                  :disabled="isUnavailableBeforeEntity(item.id)"
                />
              </el-select>
            </qt-form-item>
            <!-- 流程事件：多选 + 至少选择 2 个 -->
            <qt-form-item label="流程事件" class="row-full" prop="processEvents" required tip="选择当前业务流程中的相关事件，用于描述该活动触发或产生的业务变化。例如：订单提交、支付完成等。">
              <el-select ref="processEventSelectRef" v-model="entityForm.processEvents" filterable multiple collapse-tags collapse-tags-tooltip :max-collapse-tags="maxCollapseTags.processEvents" tag-type="primary" placeholder="请选择流程事件（至少 2 个）" clearable style="width: 100%">
                <el-option
                  v-for="item in eventOptions"
                  :key="item.id"
                  :label="isUnavailableFlowEvent(item.id) ? `${item.name}（已被其他流程包含）` : item.name"
                  :value="item.id"
                  :disabled="isUnavailableFlowEvent(item.id)"
                />
              </el-select>
            </qt-form-item>
          </template>
        </template>
      </template>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="confirmDialog">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, nextTick, onBeforeUnmount, ref, toValue, watch } from "vue";
import EntityTypeCardGroup from "./EntityTypeCardGroup.vue";
import businessObjectIcon from "@/assets/modules/dm/icons/businessEntity/business-object.svg";
import businessActivityIcon from "@/assets/modules/dm/icons/businessEntity/business-activity.svg";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import { deptUserTree } from "@/api/system/system/user.js";

const props = defineProps({
  title: { type: String, default: "" },
  modelValue: { type: Boolean, default: false },
  mode: { type: String, default: "create" },
  closeOnConfirm: { type: Boolean, default: true },
  submitting: { type: Boolean, default: false },
  fixedThemeDomain: { type: Boolean, default: false },
  fixedParent: { type: Boolean, default: false },
  fixedRelated: { type: Boolean, default: false },
  themeDomain: { type: Object, default: () => ({}) },
  dataBoardName: { type: String, default: "" },
  dataSectionId: { type: [String, Number], default: null },
  themeDomainOptions: { type: Array, default: () => [] },
  entity: { type: Object, default: null },
  entityOptions: { type: Array, default: () => [] },
  unavailableFlowEventIds: { type: Array, default: () => [] },
  unavailableBeforeEntityIds: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "confirm"]);
const entityForm = ref(createEntityForm());
const managerOptions = ref([]);
// 表单 ref，用于调用 formRef.validate()
const formRef = ref(null);
const relEntitySelectRef = ref(null);
const beforeEntitySelectRef = ref(null);
const processEventSelectRef = ref(null);
const maxCollapseTags = ref({
  relEntityIds: 1,
  beforeEntityIds: 1,
  processEvents: 1,
});
const { proxy } = getCurrentInstance();
// 字典项结构为 { label, value }，与标准数据元新增弹窗的字典用法保持一致
const dicts = proxy.useDict(
  "dm_entity_type",
  "dm_entity_obj_type",
  "dm_entity_business_type"
);

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => { if (!props.submitting) emit("update:modelValue", value); },
});

const isEditMode = computed(() => props.mode === "edit");
const dialogTitle = computed(() => props.title || (isEditMode.value ? "修改业务实体" : "新增业务实体"));
const themeDomainTreeProps = { value: "id", label: "name", children: "children" };
const themeDomainTreeOptions = computed(() => buildThemeDomainTree(props.themeDomainOptions));
const resolvedDataBoardName = computed(() => {
  const matched = findThemeDomain(entityForm.value.themeDomainId);
  return matched?.dataSectionName || props.dataBoardName || "企业经营板块";
});
// 优先使用接口返回的数据板块图标，缺失时回落到默认图标
const resolvedDataBoardIcon = computed(() => {
  const matched = findThemeDomain(entityForm.value.themeDomainId);
  return getDataSectionIconUrl(
    matched?.dataSectionIcon || props.themeDomain?.dataSectionIcon
  );
});
// 实体类型卡片：标签取自 dm_entity_type 字典（1 业务对象 / 2 业务活动）
const entityTypeOptions = computed(() => [
  { value: "object", label: dictLabel(toValue(dicts.dm_entity_type), "1", "业务对象"), icon: businessObjectIcon, description: "业务中可独立识别和管理的人、事、物，如客户、商品、门店。" },
  { value: "activity", label: dictLabel(toValue(dicts.dm_entity_type), "2", "业务活动"), icon: businessActivityIcon, description: "业务过程中发生的行为或事件，如下单、支付、退款。" },
]);
// 对象类型下拉：业务对象使用 dm_entity_obj_type（普通/层级对象），业务活动使用 dm_entity_business_type（业务事件/流程）
const objectTypeOptions = computed(() =>
  entityForm.value.entityType === "activity"
    ? toValue(dicts.dm_entity_business_type)
    : toValue(dicts.dm_entity_obj_type)
);
const objectTypeHelpText = computed(() => {
  if (entityForm.value.entityType === "activity") {
    return entityForm.value.objectType === "2"
      ? "由一系列有先后顺序的业务事件组成，用于描述完整的业务过程。例如：订单处理、退款处理等。"
      : "指业务过程中实际发生的一次行为或状态变化，通常会产生或更新业务数据。例如：下单、支付、退款、注册等。";
  }
  return entityForm.value.objectType === "2"
    ? "多个业务对象之间存在上下级关系，这一组对象就是层级对象。例如：行政区域中的国家、省、市、县。"
    : "具有独立业务含义和属性，可单独识别、描述和管理的业务对象。例如：客户、商品、门店等。";
});
const relationOptions = computed(() => props.entityOptions.filter(
  (item) => item.id != null && String(item.id) !== String(props.entity?.id)
));
const inheritEntityOptions = computed(() => {
  const themeDomainId = entityForm.value.themeDomainId;
  let options = relationOptions.value;
  // 继承目标只允许当前主题域的业务对象。
  options = options.filter((item) => String(item.entityType) === "1");
  if (themeDomainId != null && themeDomainId !== "") {
    options = options.filter(
      (item) => String(item.themeDomainId) === String(themeDomainId)
    );
  }
  // 暂不排除继承后代，便于验证后端完整继承链的闭环校验。
  return options;
});
const relatedEntityOptions = computed(() => relationOptions.value.filter(
  (item) => String(item.id) !== String(entityForm.value.parentEntityId)
));
const processOptions = computed(() => relationOptions.value.filter((item) => item.type === "业务流程"));
const eventOptions = computed(() => relationOptions.value.filter((item) => item.type === "业务事件"));
const unavailableFlowEventIdSet = computed(() => new Set(props.unavailableFlowEventIds.map(String)));
const unavailableBeforeEntityIdSet = computed(() => new Set(props.unavailableBeforeEntityIds.map(String)));

const multiSelectConfigs = [
  { key: "relEntityIds", selectRef: relEntitySelectRef },
  { key: "beforeEntityIds", selectRef: beforeEntitySelectRef },
  { key: "processEvents", selectRef: processEventSelectRef },
];
let tagLayoutScheduled = false;
let selectResizeObserver = null;
const observedSelectElements = new Set();
const observedSelectWidths = new WeakMap();

function isUnavailableFlowEvent(id) {
  return unavailableFlowEventIdSet.value.has(String(id));
}

function isUnavailableBeforeEntity(id) {
  return unavailableBeforeEntityIdSet.value.has(String(id));
}

/**
 * 主题域必填规则：新增模式下必选，编辑模式下可能通过初始数据带入
 */
const themeDomainRules = computed(() => [
  { required: true, message: "请选择所属主题域", trigger: "change" },
]);

/**
 * 表单全局规则
 * - name/engName/entityType/objectType 必填
 * - engName 加正则：字母开头，字母+数字+下划线
 * - ownerUserId/contact/description 可选
 */
const formRules = {
  dataSectionId: [
    { required: true, message: "数据板块不能为空", trigger: "change" },
  ],
  name: [
    { required: true, message: "请输入实体名称", trigger: "blur" },
    { min: 1, max: 64, message: "长度在 1 到 64 个字符", trigger: "blur" },
  ],
  engName: [
    { required: true, message: "请输入实体英文名称", trigger: "blur" },
    { min: 1, max: 64, message: "长度在 1 到 64 个字符", trigger: "blur" },
    {
      // 正则：字母开头，后续字母/数字/下划线均可
      pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/,
      message: "仅支持英文字母、数字和下划线，且必须以字母开头",
      trigger: "blur",
    },
  ],
  entityType: [
    { required: true, message: "请选择实体类型", trigger: "change" },
  ],
  objectType: [
    { required: true, message: "请选择对象类型", trigger: "change" },
  ],
  parentEntityId: [
    {
      validator: (rule, value, callback) => {
        if (value != null && String(value) === String(entityForm.value.id)) {
          return callback(new Error("实体不能继承自身"));
        }
        callback();
      },
      trigger: "change",
    },
  ],
  contact: [
    { max: 30, message: "联系方式长度不能超过 30 个字符", trigger: "blur" },
    // 手机号/电话的宽松校验
    {
      validator: (rule, value, callback) => {
        if (!value) return callback(); // 为空跳过
        const ok = /^[\d\s\-+()]{3,30}$/.test(value);
        ok ? callback() : callback(new Error("请输入有效的联系方式"));
      },
      trigger: "blur",
    },
  ],
  description: [
    { max: 256, message: "描述长度不能超过 256 个字符", trigger: "blur" },
  ],
  // 关联实体（数组）：业务流程场景必选
  relEntityIds: [
    {
      validator: (rule, value, callback) => {
        // 仅在关系配置可见时校验
        if (!showRelationSection.value) return callback();
        if ((value || []).some((id) => String(id) === String(entityForm.value.id))) {
          return callback(new Error("实体不能关联自身"));
        }
        callback();
      },
      trigger: "change",
    },
  ],
  // 流程事件（数组）：业务活动+业务流程时至少 2 个
  processEvents: [
    { required: true, type: "array", message: "请选择流程事件", trigger: "change" },
    {
      validator: (rule, value, callback) => {
        // 仅在「业务活动 + 业务流程(objectType==='2')」场景校验
        const isActivityProcess = entityForm.value.entityType === "activity" && entityForm.value.objectType === "2";
        if (!isActivityProcess) return callback();
        if (!value || value.length < 2) {
          return callback(new Error("请至少选择 2 个流程事件"));
        }
        if (new Set(value.map(String)).size !== value.length) {
          return callback(new Error("同一流程不能重复选择同一个业务事件"));
        }
        if (value.some(isUnavailableFlowEvent)) {
          return callback(new Error("所选业务事件已被其他流程包含"));
        }
        callback();
      },
      trigger: "change",
    },
  ],
  beforeEntityIds: [
    {
      validator: (rule, value, callback) => {
        if ((value || []).some(isUnavailableBeforeEntity)) {
          return callback(new Error("所选业务流程已作为其他流程的前序"));
        }
        callback();
      },
      trigger: "change",
    },
  ],
};

/**
 * 是否显示「关系配置」整个区域
 * - 业务对象 + 层级对象（entityType='object' + objectType='2'）：隐藏
 * - 其他情况：显示
 */
const showRelationSection = computed(() => {
  const { entityType, objectType } = entityForm.value;
  return !(entityType === "object" && objectType === "2");
});

// 继承选项变化时，若当前选中的继承实体已不在可选项中（如切换了主题域），则清空选择
watch(
  () => inheritEntityOptions.value.map((item) => String(item.id)),
  () => {
    const selected = entityForm.value.parentEntityId;
    if (selected == null) return;
    if (!inheritEntityOptions.value.some(
      (item) => String(item.id) === String(selected)
    )) {
      entityForm.value.parentEntityId = null;
    }
  }
);

watch(
  () => [props.modelValue, props.mode, props.entity, props.themeDomain],
  ([visible]) => {
    if (visible) {
      resetForm();
      loadManagers();
      // destroy-on-close 下 dialog 动画结束后 formRef 才挂载，用 nextTick 清掉残留的校验红框
      nextTick(() => formRef.value?.clearValidate());
    }
  },
  { immediate: true }
);

watch(
  () => [
    dialogVisible.value,
    showRelationSection.value,
    entityForm.value.entityType,
    entityForm.value.objectType,
    ...entityForm.value.relEntityIds,
    ...entityForm.value.beforeEntityIds,
    ...entityForm.value.processEvents,
    ...relationOptions.value.map((item) => `${item.id}:${item.name}`),
  ],
  scheduleMultiSelectTagLayout,
  { flush: "post" }
);

watch(
  [relEntitySelectRef, beforeEntitySelectRef, processEventSelectRef],
  () => nextTick(observeMultiSelectWidths),
  { flush: "post" }
);

onBeforeUnmount(() => {
  selectResizeObserver?.disconnect();
  observedSelectElements.clear();
});

function scheduleMultiSelectTagLayout() {
  if (!dialogVisible.value || tagLayoutScheduled) return;
  tagLayoutScheduled = true;
  nextTick(async () => {
    tagLayoutScheduled = false;

    // 先完整渲染标签，下一次 tick 再读取每个标签的真实宽度。
    for (const { key } of multiSelectConfigs) {
      maxCollapseTags.value[key] = Math.max(entityForm.value[key]?.length || 0, 1);
    }
    await nextTick();

    for (const config of multiSelectConfigs) {
      maxCollapseTags.value[config.key] = calculateVisibleTagCount(config);
    }
    observeMultiSelectWidths();
  });
}

function calculateVisibleTagCount({ key, selectRef }) {
  const selectedCount = entityForm.value[key]?.length || 0;
  if (selectedCount <= 1) return 1;

  const selectElement = selectRef.value?.$el;
  const selectionElement = selectElement?.querySelector(".el-select__selection");
  if (!selectionElement) return selectedCount;

  const tagElements = Array.from(selectionElement.querySelectorAll(":scope > .el-select__selected-item > .el-tag"));
  if (tagElements.length !== selectedCount) return selectedCount;

  const gap = Number.parseFloat(getComputedStyle(selectionElement).columnGap) || 0;
  // clientWidth 会取整，浏览器缩放时可能高估不足 1px，导致折叠标签被挤到下一行。
  const availableWidth = selectionElement.getBoundingClientRect().width - 1;
  const tagWidths = tagElements.map((tag) => tag.getBoundingClientRect().width);
  const fullWidth = tagWidths.reduce((total, width) => total + width, 0) + gap * (selectedCount - 1);
  if (fullWidth <= availableWidth) return selectedCount;

  let visibleTagsWidth = 0;
  let visibleTagCount = 0;
  for (let visibleCount = 0; visibleCount < selectedCount; visibleCount += 1) {
    const hiddenCount = selectedCount - visibleCount;
    const collapsedTagWidth = measureCollapsedTagWidth(tagElements[0], hiddenCount, selectionElement);
    const requiredWidth = visibleTagsWidth + collapsedTagWidth + gap * visibleCount;
    if (requiredWidth > availableWidth) break;
    visibleTagCount = visibleCount;
    visibleTagsWidth += tagWidths[visibleCount];
  }
  return visibleTagCount;
}

function measureCollapsedTagWidth(sourceTag, hiddenCount, selectionElement) {
  const collapsedTag = sourceTag.cloneNode(true);
  collapsedTag.querySelector(".el-tag__close")?.remove();
  const textElement = collapsedTag.querySelector(".el-select__tags-text");
  if (textElement) textElement.textContent = `+ ${hiddenCount}`;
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

function observeMultiSelectWidths() {
  if (typeof ResizeObserver === "undefined") return;
  if (!selectResizeObserver) {
    selectResizeObserver = new ResizeObserver((entries) => {
      const widthChanged = entries.some((entry) => {
        const previousWidth = observedSelectWidths.get(entry.target);
        const currentWidth = entry.contentRect.width;
        observedSelectWidths.set(entry.target, currentWidth);
        return previousWidth == null || Math.abs(previousWidth - currentWidth) >= 0.5;
      });
      if (widthChanged) scheduleMultiSelectTagLayout();
    });
  }

  const currentElements = new Set(
    multiSelectConfigs.map(({ selectRef }) => selectRef.value?.$el).filter(Boolean)
  );
  for (const element of observedSelectElements) {
    if (!currentElements.has(element)) {
      selectResizeObserver.unobserve(element);
      observedSelectElements.delete(element);
    }
  }
  for (const element of currentElements) {
    if (!observedSelectElements.has(element)) {
      observedSelectElements.add(element);
      selectResizeObserver.observe(element);
    }
  }
}

function createEntityForm() {
  return {
    themeDomain: "",
    id: null,
    version: null,
    dataSectionId: null,
    themeDomainId: null,
    themeDomainCode: "",
    name: "",
    engName: "",
    entityType: "object",
    objectType: "1",
    ownerUserId: null,
    contact: "",
    description: "",
    inheritEntity: "",
    relatedEntity: "",
    previousProcess: "",
    processEvent: "",
    // 继承实体为单值，其余关系为多选
    parentEntityId: null,
    relEntityIds: [],
    beforeEntityIds: [],
    processEvents: [],
    validFlag: 0,
  };
}

/**
 * 将后端返回的逗号分隔字符串或单值 id 转为数组，供 el-select multiple 使用
 */
function toArray(value) {
  if (value == null || value === "") return [];
  if (Array.isArray(value)) return value.filter((v) => v != null);
  if (typeof value === "string") {
    return value.split(",").map((s) => s.trim()).filter(Boolean);
  }
  return [value];
}

function resetForm() {
  const row = props.entity || {};
  const rawThemeDomainId = row.themeDomainId ?? props.themeDomain.id ?? null;
  const initialThemeDomainId = rawThemeDomainId == null ? null : String(rawThemeDomainId);
  const entityType = ["业务事件", "业务流程"].includes(row.type) ? "activity" : "object";
  const objectType = entityType === "activity"
    ? String(row.businessType || (row.type === "业务流程" ? "2" : "1"))
    : String(row.objType || (row.type === "层级对象" ? "2" : "1"));

  entityForm.value = {
    ...createEntityForm(),
    themeDomain: initialThemeDomainId,
    id: isEditMode.value ? row.id || null : null,
    version: isEditMode.value ? row.version || null : null,
    dataSectionId: row.dataSectionId || props.dataSectionId || null,
    themeDomainId: initialThemeDomainId,
    themeDomainCode: row.themeDomainCode || props.themeDomain.code || "",
    name: isEditMode.value ? row.name || "" : "",
    engName: isEditMode.value ? row.engName || row.code || "" : "",
    entityType: isEditMode.value ? entityType : "object",
    objectType: isEditMode.value ? objectType : "1",
    // ownerUserId 统一转 String，与 el-option :value="String(item.userId)" 类型对齐
    ownerUserId: isEditMode.value && row.ownerUserId != null && row.ownerUserId !== "" ? String(row.ownerUserId) : null,
    // 联系方式仅在负责人存在时回填，避免负责人为空时残留旧的联系方式字符
    contact: isEditMode.value && row.ownerUserId ? (row.ownerUserContactNumber || row.contact || "") : "",
    description: isEditMode.value ? row.description || "" : "",
    inheritEntity: isEditMode.value ? row.inheritEntity || "" : "",
    relatedEntity: isEditMode.value ? row.relatedEntity || "" : "",
    previousProcess: isEditMode.value ? row.previousProcess || "" : "",
    processEvent: isEditMode.value ? row.processEvent || "" : "",
    // 继承实体直接回填主表单值字段，其余关系回填多选数组
    parentEntityId: row.parentEntityId ?? null,
    relEntityIds: toArray(row.relEntityIds),
    beforeEntityIds: toArray(row.beforeEntityIds),
    // 后端 RespVO 字段名是 flowEventIds，前端 form 统一叫 processEvents
    processEvents: toArray(row.flowEventIds),
    validFlag: row.validFlag == null ? 0 : Number(row.validFlag),
  };
}

function selectEntityType(type) {
  if (isEditMode.value) return;
  entityForm.value.entityType = type;
  entityForm.value.objectType = "1";
  // 切换类型时清空所有关系配置，避免残留
  entityForm.value.parentEntityId = null;
  entityForm.value.relEntityIds = [];
  entityForm.value.beforeEntityIds = [];
  entityForm.value.processEvents = [];
  // 切换后清除校验提示
  formRef.value?.clearValidate();
}

function handleParentEntityChange(value) {
  if (value == null || value === "") return;
  entityForm.value.relEntityIds = entityForm.value.relEntityIds.filter(
    (id) => String(id) !== String(value)
  );
  formRef.value?.validateField("relEntityIds").catch(() => {});
}

function closeDialog() {
  if (props.submitting) return;
  dialogVisible.value = false;
}

function handleThemeDomainChange(value) {
  entityForm.value.themeDomain = value ?? null;
  const selected = findThemeDomain(value);
  if (!selected) {
    entityForm.value.themeDomainId = null;
    entityForm.value.themeDomainCode = "";
    entityForm.value.parentEntityId = null;
    return;
  }
  entityForm.value.themeDomainId = selected.id;
  entityForm.value.dataSectionId = selected.dataSectionId || props.dataSectionId || null;
  entityForm.value.themeDomainCode = selected.code || selected.engName || "";
  if (!inheritEntityOptions.value.some(
    (item) => String(item.id) === String(entityForm.value.parentEntityId)
  )) {
    entityForm.value.parentEntityId = null;
  }
}

function handleOwnerChange(value) {
  // 清空负责人时同步清空联系方式，避免残留
  if (!value) {
    entityForm.value.contact = "";
    return;
  }
  const selected = managerOptions.value.find((item) => String(item.userId) === String(value));
  entityForm.value.contact = selected?.phonenumber || selected?.phoneNumber || selected?.phone || "";
}

function findThemeDomain(id) {
  const visit = (items) => {
    for (const item of items || []) {
      if (String(item.id) === String(id)) return item;
      const match = visit(item.children);
      if (match) return match;
    }
    return null;
  };
  return visit(themeDomainTreeOptions.value);
}

function getDataSectionIconUrl(icon) {
  const path = icon ? `${import.meta.env.VITE_APP_BASE_API}${icon}` : dataSectionDefaultIcon;
  return new URL(path, window.location.origin).href;
}

function buildThemeDomainTree(nodes) {
  const flatNodes = [];
  const seen = new Set();
  const collect = (items, fallbackParentId = "0") => {
    for (const item of items || []) {
      const id = String(item.id);
      if (!seen.has(id)) {
        seen.add(id);
        flatNodes.push({
          ...item,
          id,
          parentId: item.parentId == null ? fallbackParentId : String(item.parentId),
          children: [],
        });
      }
      collect(item.children, id);
    }
  };
  collect(nodes);

  const nodeMap = new Map(flatNodes.map((item) => [item.id, item]));
  const roots = [];
  for (const item of flatNodes) {
    const parentId = item.parentId == null ? "0" : String(item.parentId);
    const parent = nodeMap.get(parentId);
    if (parent && parent !== item) {
      parent.children.push(item);
    } else {
      roots.push(item);
    }
  }
  return roots;
}

async function confirmDialog() {
  if (props.submitting) return;
  try {
    // 先跑一次完整校验，失败则不 emit
    await formRef.value.validate();
  } catch {
    // 校验不通过，Element Plus 已自动展示错误提示，直接 return
    return;
  }
  emit("confirm", { ...entityForm.value, mode: props.mode });
}

/**
 * 根据字典值获取字典标签，字典未加载时使用兜底文案
 * useDict 返回的字典项结构为 { label, value }，value 统一按字符串比对
 */
function dictLabel(items, value, fallback) {
  return items?.find((item) => String(item.value) === String(value))?.label || fallback;
}

async function loadManagers() {
  try {
    const response = await deptUserTree();
    managerOptions.value = flattenUsers(response?.data || []);
  } catch {
    managerOptions.value = [];
  }
}

function flattenUsers(nodes, result = []) {
  for (const node of nodes || []) {
    if (node.userId != null) result.push(node);
    if (Array.isArray(node.children)) flattenUsers(node.children, result);
  }
  return result;
}
</script>

