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
    :title="dialogTitle"
    width="700px"
    draggable
    destroy-on-close
    :before-close="handleBeforeClose"
    :close-on-click-modal="!submitPending"
    :close-on-press-escape="!submitPending"
    :show-close="!submitPending"
    @closed="resetFields"
    @update:model-value="handleVisibleChange"
  >
    <qt-guide-tip-panel
      title="主题域用于按业务主题组织和管理数据模型，例如客户、商品、交易等。同一主题下的相关维度、事实及汇总模型可统一归类管理，并支持建立多级主题域。"
      type="primary"
      allow-wrap
      class="mb15"
    />

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
      @submit.prevent
      class="column-form"
    >
      <qt-form-item
        class="row-full"
        label="数据板块"
        prop="dataSectionId"
        required
        tip="当前主题域所属的数据板块，创建后用于限定主题域及其模型的业务归属范围。"
      >
        <data-section-select
          v-if="mode === 'create'"
          v-model="selectedDataSectionId"
          placeholder="请选择数据板块"
          style="width: 100%"
          @change="handleDataSectionChange"
        />
        <div class="form-readonly" v-else>{{ dataSectionName || '-' }}</div>
      </qt-form-item>

      <qt-form-item
        class="row-full"
        label="上级主题域"
        prop="parentId"
        tip="支持最多 5 级主题域；选择顶级节点时，默认创建为一级主题域。"
      >
        <el-tree-select
          v-model="form.parentId"
          :data="parentSelectOptions"
          :props="treeProps"
          value-key="id"
          check-strictly
          filterable
          placeholder="请选择上级主题域"
          @change="handleParentChange"
          style="width: 100%"
        />
      </qt-form-item>

      <el-form-item label="主题域名称" prop="name" class="row-full">
        <el-input
          v-model="form.name"
          maxlength="64个字符"
          placeholder="请输入主题域名称，支持中文、英文字母、数字、下划线和短横线。"
        />
      </el-form-item>

      <qt-form-item
        class="row-full"
        label="主题域编码"
        prop="code"
        tip="主题域的唯一标识，建议使用具有明确业务含义的英文编码，便于系统识别和管理。"
      >
        <el-input
          v-model="form.code"
          maxlength="64个字符"
          placeholder="请输入主题域编码，仅支持英文字母、数字和下划线。"
        />
      </qt-form-item>

      <qt-form-item
        class="row-full"
        label="英文缩写"
        prop="engName"
        tip="主题域英文简称，用于逻辑表命名，建议简短易识别。"
      >
        <el-input
          v-model="form.engName"
          maxlength="15个字符"
          placeholder="请输入英文缩写，可能用于逻辑表命名，建议简短。"
        />
      </qt-form-item>

      <el-form-item label="负责人" prop="ownerUserId" class="row-full">
        <el-select
          v-model="form.ownerUserId"
          filterable
          clearable
          placeholder="请选择负责人"
          @change="handleOwnerChange"
          style="width: 100%"
        >
          <el-option
            v-for="item in userOptions"
            :key="item.userId"
            :label="item.nickName"
            :value="String(item.userId)"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="联系方式" prop="ownerUserContactNumber" class="row-full">
        <el-input
          v-model="form.ownerUserContactNumber"
          maxlength="32个字符"
          placeholder="请输入联系方式"
          disabled
        />
      </el-form-item>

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
          placeholder="请输入主题域描述，建议填写主题域覆盖的业务范围、主要数据内容及与其他主题域的边界。"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="submitPending" @click="handleCancel">
          取消
        </el-button>
        <el-button
          type="primary"
          :loading="submitPending"
          :disabled="submitPending"
          @click="handleSubmit"
        >
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="ThemeDomainFormDialog">
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import { computed, nextTick, reactive, ref, watch } from "vue";
import {
  validateAlphaNumUnderscore,
  validatePattern,
  validateTrimmedRequired,
} from "@/utils/validate";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  mode: {
    type: String,
    default: "create",
    validator: (value) => ["create", "edit"].includes(value),
  },
  dataSectionId: { type: [String, Number], required: true },
  dataSectionName: { type: String, default: "" },
  parentOptions: { type: Array, default: () => [] },
  managerOptions: { type: Array, default: () => [] },
  initialData: { type: Object, default: () => ({}) },
  submitting: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "submit"]);
const formRef = ref(null);
const createAsChild = ref(false);
const submitLocked = ref(false);
const treeProps = { value: "id", label: "name", children: "children" };

const form = reactive(createEmptyForm());
const selectedDataSectionId = computed({
  get: () => form.dataSectionId === "" || form.dataSectionId == null
    ? null
    : Number(form.dataSectionId),
  set: (value) => { form.dataSectionId = value == null ? "" : String(value); },
});
const submitPending = computed(
  () => props.submitting || submitLocked.value
);
const userOptions = computed(() => flattenUsers(props.managerOptions));
const parentSelectOptions = computed(() => {
  const dataSectionId = String(form.dataSectionId || "");
  const options = dataSectionId
    ? filterParentOptionsByDataSection(normalizeParentOptions(props.parentOptions), dataSectionId)
    : normalizeParentOptions(props.parentOptions);
  const hasRootOption = options.some((item) => String(item.id) === "0");
  if (hasRootOption) {
    return options.map((item) =>
      String(item.id) === "0"
        ? { ...item, name: "顶级节点" }
        : item
    );
  }
  return [{ id: "0", name: "顶级节点", children: options }];
});

const dialogTitle = computed(() => {
  if (props.mode === "edit") return "编辑主题域";
  return createAsChild.value ? "新增子主题域" : "新增主题域";
});

const rules = {
  dataSectionId: [
    { validator: validateTrimmedRequired("数据板块不能为空"), trigger: "change" },
  ],
  name: [
    { required: true, validator: validateTrimmedRequired("主题域名称不能为空", 64), trigger: "blur" },
    {
      validator: validatePattern(
        /^[\u4e00-\u9fffA-Za-z0-9_-]+$/,
        "主题域名称只允许中文、英文字母、数字、下划线和短横线"
      ),
      trigger: "blur",
      transform: trimText,
    },
  ],
  code: [
    { required: true, validator: validateTrimmedRequired("主题域编码不能为空", 64), trigger: "blur" },
    {
      validator: validateAlphaNumUnderscore(
        "主题域编码只允许英文字母、数字和下划线"
      ),
      trigger: "blur",
      transform: trimText,
    },
  ],
  engName: [
    { required: true, validator: validateTrimmedRequired("英文缩写不能为空", 15), trigger: "blur" },
    {
      validator: validateAlphaNumUnderscore(
        "英文缩写只允许英文字母、数字和下划线"
      ),
      trigger: "blur",
      transform: trimText,
    },
    {
      max: 15,
      message: "英文缩写不能超过15个字符",
      trigger: "blur",
      transform: trimText,
    },
  ],
  ownerUserId: [
    { required: true, message: "请选择负责人", trigger: "change" },
  ],
  validFlag: [
    {
      type: "boolean",
      required: true,
      message: "状态只能为启用或禁用",
      trigger: "change",
    },
  ],
  description: [
    {
      max: 256,
      message: "描述不能超过256个字符",
      trigger: "blur",
      transform: trimText,
    },
  ],
};

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) initializeForm();
  },
  { immediate: true }
);

watch(
  () => props.submitting,
  (submitting, previousSubmitting) => {
    if (previousSubmitting && !submitting) submitLocked.value = false;
  },
  { flush: "sync" }
);

function createEmptyForm() {
  return {
    id: null,
    dataSectionId: "",
    parentId: "",
    name: "",
    code: "",
    engName: "",
    ownerUserId: "",
    ownerUserContactNumber: "",
    validFlag: false,
    description: "",
  };
}

function initializeForm() {
  submitLocked.value = false;
  const initial = props.initialData || {};
  const parentId =
    initial.parentId == null || initial.parentId === "" ? "" : String(initial.parentId);
  createAsChild.value =
    props.mode === "create" && parentId !== "";

  Object.assign(form, createEmptyForm(), {
    id: initial.id ?? null,
    dataSectionId: initial.dataSectionId ?? props.dataSectionId,
    parentId,
    name: initial.name ?? "",
    code: initial.code ?? "",
    engName: initial.engName ?? "",
    ownerUserId: String(initial.ownerUserId ?? ""),
    ownerUserContactNumber: initial.ownerUserContactNumber ?? "",
    validFlag: initial.validFlag ?? false,
    description: initial.description ?? "",
  });

  syncDataSectionByParent(parentId);

  nextTick(() => formRef.value?.clearValidate());
}

function resetFields() {
  Object.assign(form, createEmptyForm());
  createAsChild.value = false;
  submitLocked.value = false;
  formRef.value?.clearValidate();
}

function trimText(value) {
  return typeof value === "string" ? value.trim() : value;
}

function normalizeParentOptions(nodes) {
  return (Array.isArray(nodes) ? nodes : []).map((node) => ({
    ...node,
    id: String(node.id),
    ...(Array.isArray(node.children)
      ? { children: normalizeParentOptions(node.children) }
      : {}),
  }));
}

function filterParentOptionsByDataSection(nodes, dataSectionId) {
  return (nodes || [])
    .map((node) => {
      const children = filterParentOptionsByDataSection(node.children || [], dataSectionId);
      if (String(node.id) === "0" || String(node.dataSectionId) === dataSectionId || children.length) {
        return { ...node, ...(children.length ? { children } : {}) };
      }
      return null;
    })
    .filter(Boolean);
}

function findParentOption(id, nodes = parentSelectOptions.value) {
  const targetId = String(id ?? "");
  for (const node of nodes || []) {
    if (String(node.id) === targetId) return node;
    const match = findParentOption(targetId, node.children || []);
    if (match) return match;
  }
  return null;
}

function syncDataSectionByParent(parentId) {
  const parent = findParentOption(parentId);
  if (parent?.dataSectionId != null) {
    form.dataSectionId = String(parent.dataSectionId);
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
  return userOptions.value.find(
    (item) => String(item.userId) === String(userId)
  );
}

function handleOwnerChange(selectedValue) {
  const selectedUser = findUser(selectedValue);
  form.ownerUserContactNumber =
    selectedUser?.phonenumber || selectedUser?.phoneNumber || "";
}

function handleDataSectionChange(value) {
  if (!form.parentId || String(form.parentId) === "0") return;
  const parent = findParentOption(form.parentId, normalizeParentOptions(props.parentOptions));
  if (parent?.dataSectionId != null && String(parent.dataSectionId) !== String(value)) {
    form.parentId = "";
  }
}

function handleParentChange(value) {
  syncDataSectionByParent(value);
}

function handleVisibleChange(visible) {
  emit("update:modelValue", visible);
}

function handleBeforeClose(done) {
  if (submitPending.value) return;
  done();
}

function handleCancel() {
  if (submitPending.value) return;
  emit("update:modelValue", false);
}

async function handleSubmit() {
  if (submitPending.value) return;
  submitLocked.value = true;

  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    submitLocked.value = false;
    return;
  }

  const payload = {
    dataSectionId: form.dataSectionId,
    parentId: form.parentId === "" || form.parentId == null ? null : trimText(form.parentId),
    name: trimText(form.name),
    code: trimText(form.code),
    engName: trimText(form.engName),
    ownerUserId: form.ownerUserId || null,
    ownerUserContactNumber: trimText(form.ownerUserContactNumber),
    validFlag: form.validFlag,
    description: trimText(form.description),
  };

  if (props.mode === "edit") payload.id = trimText(form.id);
  emit("submit", payload);
}
</script>

<style lang="scss">
</style>
