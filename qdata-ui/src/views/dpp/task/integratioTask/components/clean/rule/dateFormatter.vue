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

<!-- Date format normalization -->
<template>
  <el-form ref="formRef" :model="form" label-width="130px" class="column-form" :disabled="false">
    <el-form-item
      label="日期格式"
      prop="selectedOption"
      class="row-full"
      :rules="
        !falg
          ? [
              {
                required: true,
                message: '请选择日期格式',
                trigger: 'change',
              },
            ]
          : []
      "
    >
      <template v-if="!falg">
        <el-select v-model="form.selectedOption" placeholder="请选择日期格式">
          <el-option label="yyyy" value="yyyy" />
          <el-option label="yyyy-MM" value="yyyy-MM" />
          <el-option label="yyyy-MM-dd" value="yyyy-MM-dd" />
          <el-option label="yy-MM-dd" value="yy-MM-dd" />
          <el-option
            label="yyyy-MM-dd HH:mm:ss"
            value="yyyy-MM-dd HH:mm:ss"
          />
        </el-select>
      </template>
      <div v-else class="form-readonly">{{ selectedOptionText }}</div>
    </el-form-item>
    <el-form-item
      v-if="form.selectedOption == '1'"
      label="日期格式"
      prop="targetFormat"
      class="row-full"
      :rules="
        !falg
          ? [
              {
                required: true,
                message: '请输入日期格式，例如：YY-MM-DD',
                trigger: 'blur',
              },
                  { pattern: /^(?!\s*$).+/, message: '日期格式，例如：YY-MM-DD不能为空格', trigger: 'blur' },
            ]
          : []
      "
    >
      <el-input
        v-if="!falg"
        v-model="form.targetFormat"
        placeholder="请输入日期格式，例如：YY-MM-DD"
      />
      <div v-else class="form-readonly">{{ form.targetFormat || "-" }}</div>
    </el-form-item>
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

// Initialize selectedOption
// const getInitialSelectedOption = (targetFormat) => {
//   if (!targetFormat) return "yyyy-MM-dd";
//   // Determine whether it is the default value
//   if (targetFormat === "yyyy-MM-dd" || targetFormat === "YYYY-MM-DD HH:mm:ss") {
//     return targetFormat;
//   }
//   // Otherwise, it is a custom value, select the configuration template
//   return "1";
// };

const form = reactive({
  ...props.form,
});
const selectedOptionText = computed(() => {
  if (form.selectedOption === "1") return "自定义";
  return form.selectedOption || "-";
});

watch(
  () => form.selectedOption,
  (newVal, oldVal) => {
    if (newVal === "1" && oldVal !== "1") {
      // When switching from the default value to the configuration template, clear the targetFormat to allow the user to enter a custom format
      form.targetFormat = "";
    } else if (newVal !== "1") {
      // When selecting a preset, targetFormat is set to the selected value
      form.targetFormat = newVal;
    }
  }
);
//
function validate() {
  console.log("🚀 ~ validate ~ props.form?:", props.form?.inputFormats);
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        resolve({
          valid: true,
          data: {
            targetFormat: form.targetFormat,
            selectedOption: form.selectedOption,
            inputFormats: props.form?.inputFormats,
          },
        });
      } else {
        resolve({ valid: false });
      }
    });
  });
}

defineExpose({ validate });
</script>
