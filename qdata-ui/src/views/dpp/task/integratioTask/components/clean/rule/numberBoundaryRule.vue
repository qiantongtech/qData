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
  <!--  Numerical boundary adjustment  -->
  <el-form ref="formRef" :model="form" label-width="130px" class="column-form" :disabled="false">
    <el-form-item
      label="最小值"
      prop="min"
      class="row-full"
      :rules="!falg? [
    { required: true, message: '请输入最小值', trigger: 'blur' },
                  { pattern: /^(?!\s*$).+/, message: '最小值不能为空格', trigger: 'blur' },
    { validator: validateMinMax, trigger: ['blur', 'change'] }]: []"
    >
      <el-input
        v-if="!falg"
        v-model="form.min"
        placeholder="不填写表示不限制最小值"
        type="number"
      />
      <div v-else class="form-readonly">{{ form.min ?? "-" }}</div>
    </el-form-item>
    <el-form-item
      label="最大值"
      prop="max"
      class="row-full"
      :rules="!falg? [
    { required: true, message: '请输入最大值', trigger: 'blur' },
                  { pattern: /^(?!\s*$).+/, message: '最大值不能为空格', trigger: 'blur' },
    { validator: validateMinMax, trigger: ['blur', 'change'] }
  ]: []"
    >
      <el-input
        v-if="!falg"
        v-model="form.max"
        placeholder="不填写表示不限制最大值"
        type="number"
      />
      <div v-else class="form-readonly">{{ form.max ?? "-" }}</div>
    </el-form-item>
    <qt-form-item
      label="处理方式"
      prop="handleType"
      class="row-full"
      :tip="boundaryExamples[0]"
      :rules="
        !falg
          ? [{ required: true, message: '请选择处理方式', trigger: 'blur' }]
          : []
      "
    >
      <el-radio-group v-if="!falg" v-model="form.handleType">
        <el-radio :value="'3'">超出最大值时调整为最大值</el-radio>
        <el-radio :value="'2'">超出最小值时调整为最小值</el-radio>
        <el-radio :value="'1'">两种情况都调整到对应的边界值</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ handleTypeText }}</div>
    </qt-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";
const { proxy } = getCurrentInstance();
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);

const formRef = ref(null);

const form = reactive({ ...props.form });
const boundaryExamples = computed(() => {
  switch (form.handleType) {
    case "3":
      return ["示例: 如果年龄 > 150，则设置为 150。"];
    case "2":
      return ["示例: 如果收入 < 1000，则设置为 1000。"];
    case "1":
      return [
        "示例1: 如果年龄 > 150，则设置为 150。如果收入 < 1000，则设置为 1000。",
      ];
    default:
      return [];
  }
});
const handleTypeText = computed(() => {
  if (form.handleType === "3") return "超出最大值时调整为最大值";
  if (form.handleType === "2") return "超出最小值时调整为最小值";
  if (form.handleType === "1") return "两种情况都调整到对应的边界值";
  return "-";
});
const loading = ref(false);
const exposedFields = ["min", "max", "handleType"];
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

// 校验最小值不能大于最大值
const validateMinMax = (rule, value, callback) => {
  const minVal = Number(form.min);
  const maxVal = Number(form.max);
  // 两个都有值才校验
  if (!isNaN(minVal) && !isNaN(maxVal)) {
    if (minVal > maxVal) {
      // proxy.$message.warning("最小值不能大于最大值，请重新输入");
      return callback(new Error("最小值不能大于最大值"));
    }
  }
  callback();
};

defineExpose({ validate });
</script>

