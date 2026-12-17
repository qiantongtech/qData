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
    v-model="visibleDialog"
    draggable
    class="dialog"
    :title="title"
    destroy-on-close
  >
    <el-form
      ref="fieldFormRef"
      :model="form"
      label-width="120px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="字段名称"
            prop="columnName"
            :rules="[
              { required: true, message: '请输入字段名称', trigger: 'blur' },
              { validator: validateColumnName, trigger: 'blur' },
            ]"
          >
            <el-input v-model="form.columnName" placeholder="请输入字段名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            label="字段类型"
            prop="columnType"
            :rules="[
              { required: true, message: '请输入字段类型', trigger: 'blur' },
            ]"
          >
            <el-input
              v-model="form.columnType"
              placeholder="请输入字段类型，如 varchar、decimal(18,6)"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from "vue";

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: "输出字段编辑" },
  data: { type: Object, default: () => ({}) },
  existingFields: { type: Array, default: () => [] },
  editingIndex: { type: Number, default: -1 },
});

const emit = defineEmits(["update:visible", "confirm"]);

const fieldFormRef = ref();
const form = ref({
  columnName: "",
  columnType: "",
});

const visibleDialog = computed({
  get: () => props.visible,
  set: (value) => emit("update:visible", value),
});

function validateColumnName(rule, value, callback) {
  const normalizedValue = String(value || "")
    .trim()
    .toLowerCase();
  const duplicated = props.existingFields.some(
    (field, index) =>
      index !== props.editingIndex &&
      String(field?.columnName || "")
        .trim()
        .toLowerCase() === normalizedValue
  );
  if (duplicated) {
    callback(new Error("字段名称不能重复"));
    return;
  }
  callback();
}

function closeDialog() {
  emit("update:visible", false);
}

async function saveData() {
  const valid = await fieldFormRef.value.validate();
  if (!valid) return;
  emit("confirm", {
    columnName: form.value.columnName.trim(),
    columnType: form.value.columnType.trim(),
  });
  closeDialog();
}

watch(
  () => props.visible,
  (visible) => {
    if (!visible) return;
    form.value = {
      columnName: props.data?.columnName || "",
      columnType: props.data?.columnType || "",
    };
  }
);
</script>
