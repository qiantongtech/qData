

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
  <!-- Clean up expired data -->
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="12">
        <el-form-item label="时间范围">
          <el-radio-group
            v-model="form.dataRange"
            @change="handleDataRangeChange"
            :disabled="falg"
          >
            <el-radio label="0">最近时间范围</el-radio>
            <el-radio label="1">具体日期</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item
          v-if="form.dataRange == '0'"
          label="维持时间范围"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请输入维持时间范围',
                    trigger: 'change',
                  },
                ]
              : []
          "
          prop="dataRangeValue"
        >
          <div v-if="!falg" style="display: flex; gap: 10px; width: 100%">
            <el-input-number
              v-model="form.dataRangeValue"
              :min="1"
              style="flex: 1"
            />
            <el-select v-model="form.dataRangeType" style="flex: 1">
              <el-option label="天前" value="1" />
              <el-option label="月前" value="2" />
              <el-option label="年前" value="3" />
            </el-select>
          </div>
          <div v-else class="form-readonly">{{ rangeValueText }}</div>
        </el-form-item>

        <el-form-item
          v-if="form.dataRange == '1'"
          label="具体日期"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择具体日期',
                    trigger: 'change',
                  },
                ]
              : []
          "
          prop="dataRangeValue"
        >
          <div v-if="!falg" style="display: flex; gap: 10px; width: 100%">
            <el-date-picker
              v-model="form.dataRangeValue"
              type="date"
              format="YYYY/MM/DD"
              style="flex: 1"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
            />
            <el-select v-model="form.dataRangeType" style="flex: 1">
              <el-option label="之前" value="1" />
              <el-option label="之后" value="2" />
            </el-select>
          </div>
          <div v-else class="form-readonly">{{ dateValueText }}</div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12">
        <el-form-item label="处理方式">
          <el-radio-group v-model="form.handleType" :disabled="falg">
            <el-radio label="0">标记为过期</el-radio>
            <el-radio label="1">删除记录</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item
          label="标记字段"
          v-if="form.handleType == '0'"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择标记字段',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <template v-if="!falg">
            <el-select
              v-model="form.handleColumns"
              placeholder="请选择清洗字段"
              clearable
              class="rule-half"
            >
              <el-option
                v-for="dict in inputFields"
                :key="dict.columnName"
                :label="dict.label"
                :value="dict.columnName"
              />
            </el-select>
          </template>
          <div v-else class="form-readonly">{{ handleColumnsText }}</div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12">
        <el-form-item
          label="标记值"
          v-if="form.handleType == '0'"
          :rules="
            !falg
              ? [
                  { required: true, message: '请输入标记值', trigger: 'change' },
                  { pattern: /^(?!\s*$).+/, message: '标记值不能为空格', trigger: 'change' }
                ]
              : []
          "
        >
          <el-input
            v-if="!falg"
            v-model="form.handleValue"
            placeholder="请输入标记值"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.handleValue || "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref } from "vue";
import moment from "moment";

const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);
const formRef = ref(null);

const dataRange = props.form?.dataRange ?? "0";

const form = reactive({ ...props.form });
const dataRangeText = computed(() =>
  form.dataRange === "0"
    ? "最近时间范围"
    : form.dataRange === "1"
    ? "具体日期"
    : "-"
);
const rangeValueText = computed(() => {
  const typeText =
    form.dataRangeType === "1"
      ? "天前"
      : form.dataRangeType === "2"
      ? "月前"
      : form.dataRangeType === "3"
      ? "年前"
      : "";
  return form.dataRangeValue ? `${form.dataRangeValue} ${typeText}` : "-";
});
const dateValueText = computed(() => {
  const typeText =
    form.dataRangeType === "1"
      ? "之前"
      : form.dataRangeType === "2"
      ? "之后"
      : "";
  return form.dataRangeValue ? `${form.dataRangeValue} ${typeText}` : "-";
});
const handleTypeText = computed(() =>
  form.handleType === "0"
    ? "标记为过期"
    : form.handleType === "1"
    ? "删除记录"
    : "-"
);
const handleColumnsText = computed(() => {
  const f = (inputFields || []).find(
    (d) => d.columnName === form.handleColumns
  );
  return f ? f.label : form.handleColumns || "-";
});

// Use the change event to monitor dataRange changes. If dataRangeValue is empty during switching, a default value will be assigned.
function handleDataRangeChange(newVal) {
  if (newVal === "0") {
    form.dataRangeValue = 30;
  } else if (newVal === "1") {
    form.dataRangeValue = moment().format("YYYY-MM-DD");
  }
}

// Verify and return valid data after cleaning
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (!valid) return resolve({ valid: false });

      // Only save the fields that are actually present on the current page
      const cleanedData = {
        dataRange: form.dataRange,
        dataRangeValue: form.dataRangeValue,
        handleType: form.handleType,
        dataRangeType: form.dataRangeType,
      };

      if (form.dataRange === "0") {
        // Recent time range, dataRangeValue is a number
        cleanedData.dataRangeValue = form.dataRangeValue;
      } else if (form.dataRange === "1") {
        // Specific date, dataRangeValue is a date string
        cleanedData.dataRangeValue = form.dataRangeValue;
      }

      if (form.handleType === "0") {
        cleanedData.handleColumns = form.handleColumns;
        cleanedData.handleValue = form.handleValue;
      }

      resolve({
        valid: true,
        data: cleanedData,
      });
    });
  });
}

defineExpose({ validate });
</script>
<style scoped lang="scss">
.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
.rule-half {
  width: 100%;
}
</style>
