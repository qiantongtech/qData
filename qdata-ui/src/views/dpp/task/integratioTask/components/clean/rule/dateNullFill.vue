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

<!-- 日期格式统一 -->
<template>
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="默认值"
          prop="fillType"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择默认值',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <el-radio-group
            v-model="form.fillType"
            class="rule-half"
            :disabled="falg"
          >
            <el-radio label="2">昨天</el-radio>
            <el-radio label="1">当前日期</el-radio>
            <el-radio label="3">固定值</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12" v-if="form.fillType == '3'">
        <el-form-item
          label="固定值"
          prop="defaultValue"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请输入固定值',
                    trigger: 'change',
                  },
                  { pattern: /^(?!\s*$).+/, message: '固定值不能为空格', trigger: 'change' }
                ]
              : []
          "
        >
          <el-input
            v-if="!falg"
            v-model="form.defaultValue"
            placeholder="请输入固定值"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.defaultValue || "-" }}</div>
        </el-form-item>
      </el-col>
      <el-col :span="12" v-if="form.fillType != '3'">
        <el-form-item
          label="日期格式"
          prop="format"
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
            <el-select
              v-model="form.format"
              placeholder="请选择日期格式"
              class="rule-half"
            >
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
          <div v-else class="form-readonly">{{ form.format || "-" }}</div>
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

const form = reactive({ ...props.form });

watch(
  () => form.selectedOption,
  (newVal, oldVal) => {
    if (newVal === "1" && oldVal !== "1") {
      form.targetFormat = "";
    } else if (newVal !== "1") {
      // 选择预设值时，targetFormat 设置为选中的值
      form.targetFormat = newVal;
    }
  }
);
//
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const result = {};
        result.fillType = form.fillType;
        if (form.fillType == "3") {
          // 配置模板模式
          result.defaultValue = form.defaultValue;
          result.format = "";
        } else {
          result.defaultValue = "";
          result.format = form.format;
        }
        console.log("🚀 ~ validate ~ data.result:", result);

        resolve({
          valid: true,
          data: { ...result, inputFormats: form.inputFormats },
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
const fillTypeText = computed(() => {
  if (form.fillType === '1') return '当前日期';
  if (form.fillType === '2') return '昨天';
  if (form.fillType === '3') return '固定值';
  return '-';
});
