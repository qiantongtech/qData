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
  <!--  Unify field prefix/suffix  -->
  <el-form ref="formRef" :model="form" label-width="130px" class="column-form" :disabled="false">
    <el-form-item
      label="标记值"
      prop="stringValue"
      class="row-full"
      :rules="
        !falg
          ? [
              { required: true, message: '请输入标记值', trigger: 'blur' },
              { pattern: /^(?!\s*$).+/, message: '标记值不能为空格', trigger: 'blur' }
            ]
          : []
      "
    >
      <el-input
        v-if="!falg"
        v-model="form.stringValue"
        placeholder="请输入添加值"
      />
      <div v-else class="form-readonly">{{ form.stringValue || "-" }}</div>
    </el-form-item>
    <qt-form-item
      label="处理方式"
      prop="handleType"
      class="row-full"
      :tip="boundaryExamples"
      :rules="
        !falg
          ? [{ required: true, message: '请选择处理方式', trigger: 'blur' }]
          : []
      "
    >
      <el-radio-group v-if="!falg" v-model="form.handleType">
        <el-radio :value="'1'">加前缀</el-radio>
        <el-radio :value="'2'">加后缀</el-radio>
        <el-radio :value="'3'">去除前缀</el-radio>
        <el-radio :value="'4'">去除后缀</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ handleTypeText }}</div>
    </qt-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);

const formRef = ref(null);

const form = reactive({ ...props.form });
const boundaryExamples = computed(() => {
  const val = form.handleType;
  const tag = form.stringValue || "TEST";
  switch (val) {
    case "1":
      return `加前缀示例：原值123，标记值${tag} → ${tag}123`;
    case "2":
      return `加后缀示例：原值123，标记值${tag} → 123${tag}`;
    case "3":
      return `去除前缀示例：原值${tag}123，标记值${tag} → 123`;
    case "4":
      return `去除后缀示例：原值123${tag}，标记值${tag} → 123`;
    default:
      return "选择处理方式后查看效果示例";
  }
});
const handleTypeText = computed(() => {
  if (form.handleType === "1") return "加前缀";
  if (form.handleType === "2") return "加后缀";
  if (form.handleType === "3") return "去除前缀";
  if (form.handleType === "4") return "去除后缀";
  return "-";
});
const loading = ref(false);
const exposedFields = ["stringValue", "handleType"];
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const data = Object.fromEntries(
          exposedFields.map((key) => [key, form[key]])
        );
        resolve({
          valid: true,
          data,
        });
      } else {
        resolve({ valid: false });
      }
    });
  });
}

defineExpose({ validate });
</script>
