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
  <!--  手机格式统一-->
  <el-form
    ref="formRef"
    :model="form"
    label-width="130px"
    :disabled="!falg ? false : false"
  >
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="处理方式"
          prop="handleType"
          :rules="
            !falg
              ? [{ required: true, message: '请选择处理方式', trigger: 'blur' }]
              : []
          "
        >
          <el-checkbox-group v-if="!falg" v-model="form.handleType">
            <el-checkbox :value="'1'">去除国家码</el-checkbox>
            <el-checkbox :value="'2'">去除空格</el-checkbox>
            <el-checkbox :value="'3'">去除短横线</el-checkbox>
          </el-checkbox-group>
          <div v-else class="form-readonly">{{ handleTypeText }}</div>
        </el-form-item>
      </el-col>
    </el-row>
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

const form = reactive({
  ...props.form,
  handleType: Array.isArray(props.form?.handleType)
    ? props.form.handleType.length > 0
      ? props.form.handleType
      : ["2"]
    : ["2"],
});
const handleTypeText = computed(() => {
  const map = { 1: "去除国家码", 2: "去除空格", 3: "去除短横线" };
  return Array.isArray(form.handleType) && form.handleType.length
    ? form.handleType.map((v) => map[v] || v).join(", ")
    : "-";
});
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        // 根据handleType的值设置输出的三个字段
        const data = {
          handleType: form.handleType,
          stripCountryCode: form.handleType.includes("1") ? "1" : "2",
          removeSpaces: form.handleType.includes("2") ? "1" : "2",
          removeHyphens: form.handleType.includes("3") ? "1" : "2",
        };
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
<style scoped>
.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
</style>
