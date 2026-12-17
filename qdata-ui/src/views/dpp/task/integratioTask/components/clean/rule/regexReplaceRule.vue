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
  <!-- Regular expression replacement   -->
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    label-width="130px"
    :disabled="false"
  >
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="正则表达式"
          prop="regex"
          :rules="!falg? [
        { required: true, message: '请输入正则表达式', trigger: 'blur' },
        { pattern: /^(?!\s*$).+/, message: '正则表达式不能为空格', trigger: 'blur' },
        { validator: validateRegexRule, trigger: ['blur','change'] }
      ]: []"
        >
          <el-input
            v-if="!falg"
            v-model="form.regex"
            placeholder="请输入正则表达式"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.regex || "-" }}</div>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item
          label="替换为"
          prop="replacement"
          :rules="
            !falg
              ? [
                  { required: true, message: '请输入替换内容', trigger: 'blur' },
                  { pattern: /^(?!\s*$).+/, message: '替换内容不能为空格', trigger: 'blur' }
                ]
              : []
          "
        >
          <el-input
            v-if="!falg"
            v-model="form.replacement"
            placeholder="请输入替换内容"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.replacement || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";
import { getColumnByAssetId } from "@/api/dpp/task/index.js";

const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});
const emit = defineEmits(["update:form"]);

const formRef = ref(null);
const form = reactive({ ...props.form });
// Form validation rules
const rules = {
  regex: [
    {
      validator: (rule, value, callback) => {
        if (form.pattern && !value) {
          callback(new Error("请输入正则表达式"));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
  allowedChars: [
    {
      type: "array",
      required: true,
      min: 1,
      message: "请选择允许的字符类型",
      trigger: "change",
    },
  ],
  ignoreNullValue: [
    { required: true, message: "请选择忽略空值", trigger: "change" },
  ],
};
const exposedFields = ["regex", "replacement"];
function validate() {
  return new Promise((resolve, reject) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const result = Object.fromEntries(
          exposedFields.map((key) => [key, form[key]])
        );
        resolve({ valid: true, data: result });
      } else {
        resolve({ valid: false });
      }
    });
  });
}

// 正则合法性校验
const validateRegexRule = (rule, value, callback) => {
  if (!value?.trim()) return callback();
  try {
    // 尝试实例化正则，非法正则会直接抛异常
    new RegExp(value);
    callback();
  } catch (err) {
    callback(new Error("正则表达式不合法，请检查。"));
  }
};

defineExpose({ validate });
</script>
<style scoped>
.rule-half {
  width: 100%;
}
</style>
