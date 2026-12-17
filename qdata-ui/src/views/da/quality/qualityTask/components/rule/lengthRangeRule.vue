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
  <!-- Field length range validation -->
  <el-form ref="formRef" :model="form" label-width="130px" :label-position="labelPosition" :disabled="false">
    <el-row :gutter="16">
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.minLength')" prop="minLength">
          <el-input
            v-if="!falg"
            v-model="form.minLength"
            :placeholder="td('da.qualityTaskRules.ruleCommon.minLengthPlaceholder')"
            type="number"
            min="0"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.minLength ?? "-" }}</div>
        </el-form-item>
      </el-col>
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.maxLength')" prop="maxLength">
          <el-input
            v-if="!falg"
            v-model="form.maxLength"
            :placeholder="td('da.qualityTaskRules.ruleCommon.maxLengthPlaceholder')"
            type="number"
            min="0"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.maxLength ?? "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.ignoreNullValue')" prop="ignoreNullValue">
          <el-radio-group v-if="!falg" v-model="form.ignoreNullValue">
            <el-radio :value="'1'">{{ td('da.qualityTaskRules.ruleCommon.yes') }}</el-radio>
            <el-radio :value="'0'">{{ td('da.qualityTaskRules.ruleCommon.no') }}</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">
            {{
              form.ignoreNullValue === "1"
                ? td('da.qualityTaskRules.ruleCommon.yes')
                : form.ignoreNullValue === "0"
                ? td('da.qualityTaskRules.ruleCommon.no')
                : "-"
            }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const props = defineProps({
  form: { type: Object, default: undefined },
  dppQualityTaskObjSaveReqVO: { type: Array, default: undefined },
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);
const formRef = ref(null);
const form = reactive({ ...props.form });
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const data = Object.fromEntries(
          ["minLength", "maxLength", "ignoreNullValue"].map((key) => [
            key,
            form[key],
          ])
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

<style scoped>
.rule-half {
  width: 100%;
}
.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
</style>
