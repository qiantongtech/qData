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

<!-- 字符串空值填充 -->
<template>
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="固定值"
          prop="defaultValue"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请输入固定值',
                    trigger: 'blur',
                  },
                  { pattern: /^(?!\s*$).+/, message: '固定值不能为空格', trigger: 'blur' }
                ]
              : []
          "
        >
          <el-input
            v-if="!falg"
            v-model="form.defaultValue"
            placeholder="请输入固定值"
            type="text"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.defaultValue || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref } from "vue";

const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const formRef = ref(null);
const form = reactive({ ...props.form });

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const result = {};
        result.defaultValue = form.defaultValue;
        resolve({
          valid: true,
          data: result,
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
.rule-half {
  width: 100%;
}
</style>
