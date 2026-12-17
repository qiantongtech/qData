﻿﻿﻿﻿<!--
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
    :title="mode === 'create' ? '新增数据板块' : '修改数据板块'"
    :width="dialogWidth"
    class="data-section-form-dialog"
    draggable
    destroy-on-close
    :close-on-click-modal="!pending"
    :close-on-press-escape="!pending"
    :show-close="!pending"
    @closed="resetForm"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="section-steps">
      <qt-steps
        :steps="steps"
        :active-step="activeStep"
        :is-dialog="true"
        @change="handleStepChange"
      />
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="128px"
    >
      <div v-show="activeStep === 0" class="column-form">
        <div class="h2-title row-full">基础信息</div>
        <el-form-item label="板块名称" prop="name" class="row-full">
          <el-input
            v-model="form.name"
            maxlength="32个字符"
            placeholder="请输入板块名称，仅允许输入中文、字母、数字及部分特殊字符“- _ . @ ~ ' ( )以及空格"
          />
        </el-form-item>

        <el-form-item label="板块英文名" prop="engName" class="row-full">
          <el-input
            v-model="form.engName"
            maxlength="64个字符"
            placeholder="请输入英文名称，至多64字符，允许字母、数字或下划线"
          />
        </el-form-item>

        <qt-form-item
          label="图标"
          prop="icon"
          class="row-full"
          tip="请上传大小不超过 <span class='text-danger'>5MB</span> 格式为 <span class='text-danger'>png/jpg/jpeg</span> 的文件<br/>用于设置数据板块的展示图标，便于在板块列表、模型及相关关系中快速识别不同板块。"
        >
          <qt-image-upload
            class="section-icon-upload"
            :class="{ 'section-icon-upload--default': !form.icon }"
            :style='{"--section-default-icon": `url("${dataSectionDefaultIcon}")`}'
            v-model="form.icon"
            :limit="1"
            :file-size="5"
            :file-type="['png', 'jpg', 'jpeg']"
            :is-show-tip="false"
          />
        </qt-form-item>

        <el-form-item label="板块架构师" prop="architectUserId" class="row-full mt15">
          <el-select
            v-model="form.architectUserId"
            filterable
            clearable
            placeholder="请选择板块架构师"
            style="width: 100%"
            @change="handleArchitectChange"
          >
            <el-option
              v-for="item in userOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="String(item.userId)"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="联系方式" prop="architectUserContactNumber" class="row-full">
          <el-input
            v-model="form.architectUserContactNumber"
            maxlength="32个字符"
            placeholder="请输入联系方式"
            disabled
          />
        </el-form-item>

        <qt-form-item label="业务负责人" prop="businessOwnerUserIds" class="row-full" tip="负责板块数据的稳定性，非必填，最多 3 人。">
          <el-select
            v-model="form.businessOwnerUserIds"
            multiple
            filterable
            clearable
            collapse-tags
            collapse-tags-tooltip
            :max-collapse-tags="3"
            :multiple-limit="3"
            popper-class="data-section-owner-select"
            placeholder="请选择业务负责人"
            style="width: 100%"
          >
            <el-option
              v-for="item in userOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="String(item.userId)"
            />
          </el-select>
        </qt-form-item>

        <qt-form-item label="数据负责人" prop="dataOwnerUserIds" class="row-full" tip="负责板块数据质量，非必填，最多 3 人。">
          <el-select
            v-model="form.dataOwnerUserIds"
            multiple
            filterable
            clearable
            collapse-tags
            collapse-tags-tooltip
            :max-collapse-tags="3"
            :multiple-limit="3"
            popper-class="data-section-owner-select"
            placeholder="请选择数据负责人"
            style="width: 100%"
          >
            <el-option
              v-for="item in userOptions"
              :key="item.userId"
              :label="item.nickName"
              :value="String(item.userId)"
            />
          </el-select>
        </qt-form-item>

        <el-form-item label="状态" prop="validFlag" class="row-full">
          <el-radio-group v-model="form.validFlag">
            <el-radio :value="false">禁用</el-radio>
            <el-radio :value="true">启用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="描述" prop="description" class="row-full">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="256个字符"
            show-word-limit
            placeholder="请输入数据板块的业务边界与说明"
          />
        </el-form-item>
      </div>

      <div v-show="activeStep === 1" class="rule-step">
        <qt-guide-tip-panel
          class="mb15"
          title="命名规则用于生成推荐表名"
          content="用于生成逻辑表的推荐名称。系统将根据表类型、时间粒度及主题域缩写等规则自动拼接表名，生成后可修改；开启主题域缩写后，事实类逻辑表将在表前缀后增加所属主题域缩写。"
          type="primary"
          allow-wrap
        />
        <naming-rule-table
          v-model="form.namingRules"
          :eng-name="form.engName"
          :theme-domain-code="themeDomainCode"
        />
      </div>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="pending" @click="closeDialog">取消</el-button>
        <el-button
          v-if="activeStep === 1"
          :disabled="pending"
          @click="activeStep = 0"
        >
          上一步
        </el-button>
        <el-button
          v-if="activeStep === 0"
          type="primary"
          :disabled="pending"
          @click="goNext"
        >
          下一步
        </el-button>
        <el-button
          v-else
          type="primary"
          :loading="pending"
          :disabled="pending"
          @click="submitForm"
        >
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="DataSectionFormDialog">
import { computed, nextTick, reactive, ref, watch } from "vue";
import { deptUserTree } from "@/api/system/system/user.js";
import { getLayerNamingRules } from "@/api/dm/dataSection/dataSection.js";
import { ElMessage } from "element-plus";
import QtImageUpload from "@/components/QtImageUpload/index.vue";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import NamingRuleTable from "./namingRuleTable.vue";

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  mode: {
    type: String,
    default: "create",
  },
  initialData: {
    type: Object,
    default: () => ({}),
  },
  initialStep: {
    type: Number,
    default: 0,
  },
  themeDomainCode: {
    type: String,
    default: "",
  },
  submitting: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue", "submit"]);
const formRef = ref(null);
const activeStep = ref(0);
const localSubmitting = ref(false);
const userTree = ref([]);
const namingRuleDefinitions = ref([]);
const namingRulesLoading = ref(false);
const namingRulesReady = ref(false);
const form = reactive(createEmptyForm());
const pending = computed(() => props.submitting || localSubmitting.value || namingRulesLoading.value);
const dialogWidth = computed(() => (activeStep.value === 1 ? "980px" : "780px"));
const userOptions = computed(() => flattenUsers(userTree.value));
const steps = [{ title: "配置板块定义" }, { title: "配置命名规则" }];
const namingRuleTypeOrder = [5, 1, 2, 3, 4, 6];

const validateOwnerLimit = (_rule, value, callback) => {
  if (!value || value.length <= 3) {
    callback();
    return;
  }
  callback(new Error("最多选择3人"));
};

const rules = {
  name: [
    { required: true, message: "请输入板块名称", trigger: "blur" },
    { max: 32, message: "板块名称不能超过32个字符", trigger: "blur" },
  ],
  engName: [
    { required: true, message: "请输入板块英文名", trigger: "blur" },
    { max: 64, message: "板块英文名不能超过64个字符", trigger: "blur" },
    {
      pattern: /^[A-Za-z0-9_]+$/,
      message: "板块英文名只能包含字母、数字和下划线",
      trigger: "blur",
    },
  ],
  architectUserId: [
    { required: true, message: "请选择板块架构师", trigger: "change" },
  ],
  businessOwnerUserIds: [
    { validator: validateOwnerLimit, trigger: "change" },
  ],
  dataOwnerUserIds: [
    { validator: validateOwnerLimit, trigger: "change" },
  ],
  architectUserContactNumber: [
    { max: 32, message: "架构师联系方式不能超过32个字符", trigger: "blur" },
  ],
  description: [
    { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
  ],
};

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return;
    initializeForm(props.initialData);
    activeStep.value = props.initialStep === 1 ? 1 : 0;
    await Promise.all([loadUsers(), loadNamingRules()]);
    fillArchitectContact();
    await nextTick();
    formRef.value?.clearValidate();
  }
);

function createEmptyForm() {
  return {
    id: undefined,
    name: "",
    engName: "",
    icon: "",
    architectUserId: undefined,
    architectUserContactNumber: "",
    businessOwnerUserIds: [],
    dataOwnerUserIds: [],
    validFlag: false,
    description: "",
    namingRules: [],
  };
}

function initializeForm(data = {}) {
  const empty = createEmptyForm();
  Object.assign(form, empty, {
    id: data.id,
    name: data.name || "",
    engName: data.engName || "",
    icon: data.icon || "",
    architectUserId:
      data.architectUserId === null || data.architectUserId === undefined
        ? undefined
        : String(data.architectUserId),
    architectUserContactNumber: data.architectUserContactNumber || "",
    businessOwnerUserIds: splitUserIds(data.businessOwnerUserIds),
    dataOwnerUserIds: splitUserIds(data.dataOwnerUserIds),
    validFlag:
      data.validFlag === undefined || data.validFlag === null
        ? false
        : data.validFlag === true || data.validFlag === 1 || data.validFlag === "1",
    description: data.description || "",
    namingRules: sortNamingRules(
      Array.isArray(data.namingRules) ? data.namingRules.map((item) => ({ ...item })) : []
    ),
  });
}

function normalizeRules(value) {
  const defaults = namingRuleDefinitions.value;
  const source = Array.isArray(value) ? value : [];
  return sortNamingRules(
    defaults.map((defaultRule) => {
      const current = source.find((item) => Number(item.type) === Number(defaultRule.type));
      if (!current) return { ...defaultRule };
      return {
        ...defaultRule,
        ...current,
        type: defaultRule.type,
        typeName: defaultRule.typeName,
        tableNamePrefix: current.tableNamePrefix ?? defaultRule.tableNamePrefix,
        themeDomainFlag:
          defaultRule.type === 2 || defaultRule.type === 3
            ? String(current.themeDomainFlag ?? defaultRule.themeDomainFlag)
            : "0",
      };
    })
  );
}

function sortNamingRules(value) {
  const orderMap = new Map(namingRuleTypeOrder.map((type, index) => [type, index]));
  return [...value].sort(
    (left, right) =>
      (orderMap.get(Number(left.type)) ?? Number.MAX_SAFE_INTEGER) -
      (orderMap.get(Number(right.type)) ?? Number.MAX_SAFE_INTEGER)
  );
}

function splitUserIds(value) {
  if (Array.isArray(value)) return value.map(String).filter(Boolean);
  if (!value) return [];
  return String(value)
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean)
    .slice(0, 3);
}

async function loadUsers() {
  if (userTree.value.length) return;
  const response = await deptUserTree();
  userTree.value = response.data || [];
}

async function loadNamingRules() {
  const savedTypes = new Set(form.namingRules.map((item) => Number(item.type)));
  if (props.mode === "edit" && namingRuleTypeOrder.every((type) => savedTypes.has(type))) {
    namingRulesReady.value = true;
    return;
  }
  namingRulesLoading.value = true;
  namingRulesReady.value = false;
  try {
    const response = await getLayerNamingRules();
    namingRuleDefinitions.value = sortNamingRules(response.data || []);
    form.namingRules = normalizeRules(form.namingRules);
    namingRulesReady.value = form.namingRules.length > 0;
  } catch {
    namingRuleDefinitions.value = [];
  } finally {
    namingRulesLoading.value = false;
  }
}

function flattenUsers(nodes, result = []) {
  (nodes || []).forEach((node) => {
    if (node.userId !== null && node.userId !== undefined) {
      result.push(node);
    }
    if (Array.isArray(node.children)) {
      flattenUsers(node.children, result);
    }
  });
  return result;
}

function findUser(userId) {
  return userOptions.value.find((item) => String(item.userId) === String(userId));
}

function handleArchitectChange() {
  fillArchitectContact(true);
}

function fillArchitectContact(force = false) {
  const selectedUser = findUser(form.architectUserId);
  const phone = selectedUser?.phonenumber || selectedUser?.phoneNumber || "";
  if (force || !form.architectUserContactNumber) {
    form.architectUserContactNumber = phone;
  }
}

async function handleStepChange(step) {
  if (step === 0) {
    activeStep.value = 0;
    return;
  }
  await goNext();
}

async function goNext() {
  if (!namingRulesReady.value) {
    ElMessage.warning("命名规则未加载，请检查数仓分层配置后重新打开");
    return;
  }
  try {
    await formRef.value?.validate();
    activeStep.value = 1;
  } catch {
    activeStep.value = 0;
  }
}

async function submitForm() {
  if (pending.value) return;
  if (!namingRulesReady.value) {
    ElMessage.warning("命名规则未加载，请检查数仓分层配置后重新打开");
    return;
  }
  try {
    localSubmitting.value = true;
    await formRef.value?.validate();
    emit("submit", buildPayload());
  } catch {
    activeStep.value = 0;
  } finally {
    localSubmitting.value = false;
  }
}

function buildPayload() {
  return {
    id: form.id,
    name: form.name.trim(),
    engName: form.engName.trim(),
    icon: form.icon || null,
    architectUserId: form.architectUserId,
    architectUserContactNumber: form.architectUserContactNumber || "",
    businessOwnerUserIds: form.businessOwnerUserIds.join(","),
    dataOwnerUserIds: form.dataOwnerUserIds.join(","),
    validFlag: form.validFlag,
    description: form.description?.trim() || "",
    namingRules: form.namingRules.map((item) => ({
      id: item.id,
      dataSectionId: item.dataSectionId,
      type: Number(item.type),
      tableNamePrefix: item.tableNamePrefix,
      dayPrefix: item.dayPrefix || "",
      hourPrefix: item.hourPrefix || "",
      minutesPrefix: item.minutesPrefix || "",
      themeDomainFlag: String(item.themeDomainFlag),
      description: item.description,
      remark: item.remark,
    })),
  };
}

function closeDialog() {
  if (!pending.value) emit("update:modelValue", false);
}

function resetForm() {
  Object.assign(form, createEmptyForm());
  activeStep.value = 0;
  formRef.value?.clearValidate();
}
</script>

<style scoped lang="scss">
.rule-step {
  min-height: 300px;
}

.section-steps {
  padding: var(--qt-space-3) 0 var(--qt-space-1);
  background: var(--qt-surface-background);
}

.text-danger {
  color: var(--el-color-danger);
}

.section-icon-upload {
  line-height: 1;
  :deep(.el-upload--picture-card),
  :deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: 48px !important;
    height: 48px !important;
    line-height: 48px !important;
  }

  :deep(.avatar-uploader-icon) {
    font-size: 18px;
  }

  &.section-icon-upload--default {
    :deep(.el-upload--picture-card) {
      position: relative;
      border: 0;
      background-color: transparent !important;
      background-image: var(--section-default-icon);
      background-position: center;
      background-repeat: no-repeat;
      background-size: 32px 32px;

      &::after {
        content: "+";
        position: absolute;
        inset: 8px;
        display: grid;
        place-items: center;
        border-radius: var(--qt-radius-medium);
        color: var(--qt-text-inverse);
        background: rgba(0, 0, 0, 0.5);
        font-size: 22px;
        line-height: 1;
        opacity: 0;
        pointer-events: none;
      }

      &:hover::after,
      &:focus-within::after {
        opacity: 1;
      }
    }

    :deep(.avatar-uploader-icon) {
      visibility: hidden;
    }
  }
}

</style>

<style lang="scss">
.data-section-form-dialog {
  .el-dialog__body {
    padding: var(--qt-space-3) 14px 0;
  }

  .naming-rule-tip {
    margin-bottom: 14px;

    .tip-header .tip-title {
      font: var(--qt-font-weight-regular) var(--qt-font-size-base)/24px "PingFang SC", "Microsoft YaHei";
      color: var(--qt-text-regular);
    }
  }

  .dialog-footer {
    text-align: right;
  }
}

.data-section-owner-select {
  .el-select-dropdown__item.selected {
    background-color: var(--qt-surface-background);
  }

  .el-select-dropdown__item.hover,
  .el-select-dropdown__item:hover {
    background-color: var(--el-fill-color-light);
  }
}
</style>
