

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

<!-- 填补空时间为当前时间 -->
<template>
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="24">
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
            <el-radio label="1">当前时间</el-radio>
            <el-radio label="2">自定义</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="12">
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
          <el-select
            v-if="!falg"
            v-model="form.format"
            placeholder="请选择日期格式"
            class="rule-half"
            @change="handleFormatChange"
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
          <div v-else class="form-readonly">{{ form.format || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row v-if="form.fillType === '2'">
      <el-col :span="12">
        <el-form-item
          label="自定义"
          prop="customTime"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择时间',
                    trigger: 'change',
                  }
                ]
              : []
          "
        >
          <el-date-picker
            v-if="!falg"
            v-model="form.customTime"
            :type="datePickerType"
            :placeholder="'请选择时间'"
            :format="datePickerFormat"
            :value-format="datePickerFormat"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.customTime || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, computed, watch } from "vue";

const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const formRef = ref(null);
const form = reactive({ ...props.form });

// 监听 props.form 的变化，同步到内部 form
watch(
  () => props.form,
  (val) => {
    if (val) {
      Object.assign(form, val);
      // 确保默认值逻辑在数据加载后也能执行
      // 如果 fillType 不是 '1' 或 '2'（例如从 ruleBase 继承的默认值 '3'），则强制设为 '1'
      if (!["1", "2"].includes(form.fillType)) {
        form.fillType = "1";
      }
      if (!form.format) {
        form.format = "yyyy-MM-dd";
      }
    }
  },
  { deep: true, immediate: true }
);

const datePickerType = computed(() => {
  switch (form.format) {
    case "yyyy":
      return "year";
    case "yyyy-MM":
      return "month";
    case "yyyy-MM-dd":
    case "yy-MM-dd":
      return "date";
    case "yyyy-MM-dd HH:mm:ss":
      return "datetime";
    default:
      return "date";
  }
});

const datePickerFormat = computed(() => {
  // 将 Java/后端格式转换为 Day.js/Element Plus 格式
  // yyyy -> YYYY
  // dd -> DD
  // 其它如 MM, HH, mm, ss 通常一致
  let fmt = form.format || "yyyy-MM-dd";
  return fmt.replace(/yyyy/g, "YYYY").replace(/dd/g, "DD");
});

function handleFormatChange() {
  // Reset customTime when format changes to avoid format mismatch issues
  if (form.fillType === "2") {
    form.customTime = "";
  }
}

watch(
  () => form.fillType,
  (val) => {
    if (val === "1") {
      form.customTime = "";
    }
  }
);

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const result = {
          fillType: form.fillType,
          format: form.format,
          customTime: form.fillType === "2" ? form.customTime : "",
        };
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

<style scoped lang="scss">
.rule-half {
  width: 100%;
}
</style>
