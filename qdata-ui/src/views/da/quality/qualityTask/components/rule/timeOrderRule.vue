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
  <!-- Time field order validation -->
  <el-form ref="formRef" :model="form" :label-position="labelPosition" :disabled="falg">
    <el-form-item label-width="130px">
      <div
        class="field-line"
        style="display: flex; align-items: center; flex-wrap: wrap; gap: var(--qt-space-2)"
      >
        <el-select
          v-if="form.conditions.length > 0"
          v-model="form.conditions[0].leftField"
          :placeholder="td('da.qualityTaskRules.ruleCommon.fieldPlaceholder')"
          style="width: 120px"
          @change="onLeftFieldChange($event, 0)"
        >
          <el-option
            v-for="col in timeColumns"
            :key="col.columnName"
            :label="col.columnName"
            :value="col.columnName"
          />
        </el-select>
        <div v-else style="width: 120px"></div>
        <template v-for="(cond, index) in form.conditions" :key="index">
          <el-select
            v-model="cond.operator"
            :placeholder="td('da.qualityTaskRules.ruleCommon.operatorPlaceholder')"
            style="width: 50px"
          >
            <el-option label="<" value="<" />
            <el-option label="≤" value="<=" />
          </el-select>

          <el-select
            v-model="cond.rightField"
            :placeholder="td('da.qualityTaskRules.ruleCommon.fieldPlaceholder')"
            style="width: 120px"
          >
            <el-option
              v-for="col in timeColumns"
              :key="col.columnName"
              :label="col.columnName"
              :value="col.columnName"
            />
          </el-select>
          <el-button
            v-if="!falg && index === form.conditions.length - 1"
            icon="Delete"
            type="danger"
            circle
            @click="removeLastGroup"
            :disabled="form.conditions.length === 0"
          />
        </template>

        <!-- Add button -->
        <el-button
          v-if="!falg"
          icon="Plus"
          type="primary"
          circle
          @click="addGroup"
        />
      </div>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref, computed, watch, onMounted } from "vue";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();

const props = defineProps({
  form: { type: Object, default: undefined },
  falg: Boolean,
  columnList: { type: Array, default: undefined },
});
const emit = defineEmits(["update:form"]);

const formRef = ref(null);

const form = reactive({
  conditions: props.form.conditions?.length
    ? JSON.parse(JSON.stringify(props.form.conditions))
    : [{ leftField: "", operator: "<", rightField: "" }],
});

const columns = ref([]);

const timeColumns = computed(() =>
  columns.value.filter((col) => {
    console.log("🚀 ~  columns.value:", columns.value);
    if (!col.columnType) return false;
    const type = col.columnType.toUpperCase();
    return (
      type == "DATE" ||
      type.startsWith("TIMESTAMP") ||
      type == "TIME" ||
      type == "YEAR" ||
      type == "DATETIME"
    );
  })
);

// Concatenate selected time fields, referencing evaColumn implementation
const timeOrderFields = computed(() => {
  if (!form.conditions || form.conditions.length === 0) return "";
  // Get all unique field names
  const fieldNames = new Set();
  form.conditions.forEach((cond) => {
    if (cond.leftField) fieldNames.add(cond.leftField);
    if (cond.rightField) fieldNames.add(cond.rightField);
  });
  // Convert to array and sort
  const fieldsArray = Array.from(fieldNames);
  // Use label from columnList, fallback to columnName
  const map = new Map(
    (columns.value || []).map((c) => [c.columnName, c.label || c.columnName])
  );
  return fieldsArray.map((field) => map.get(field) || field).join(", ");
});

watch(
  () => props.columnList,
  (newVal) => {
    columns.value = newVal || [];
  },
  { immediate: true }
);

function addGroup() {
  form.conditions.push({ leftField: "", operator: "<", rightField: "" });
}

function removeLastGroup() {
  if (form.conditions.length > 1) {
    form.conditions.pop();
  }
}

function onLeftFieldChange(value, index) {
  form.conditions[0].leftField = value;
  for (let i = 1; i < form.conditions.length; i++) {
    form.conditions[i].leftField = form.conditions[i - 1].rightField;
  }
}

watch(
  () => form.conditions.map((c) => c.rightField),
  () => {
    for (let i = 1; i < form.conditions.length; i++) {
      form.conditions[i].leftField = form.conditions[i - 1].rightField;
    }
  }
);

function validateCalculationGroups() {
  if (form.conditions.length === 0) {
    ElMessage.warning(td('da.qualityTaskRules.ruleCommon.conditionGroupRequired'));
    return false;
  }
  for (let i = 0; i < form.conditions.length; i++) {
    const group = form.conditions[i];
    if (!group.leftField) {
      ElMessage.warning(td('da.qualityTaskRules.ruleCommon.leftFieldRequired', { i: i + 1 }));
      return false;
    }
    if (!group.operator || !["<", "<="].includes(group.operator)) {
      ElMessage.warning(td('da.qualityTaskRules.ruleCommon.operatorInvalid', { i: i + 1 }));
      return false;
    }
    if (!group.rightField) {
      ElMessage.warning(td('da.qualityTaskRules.ruleCommon.rightFieldRequired', { i: i + 1 }));
      return false;
    }
  }
  return true;
}

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (!valid) {
        ElMessage.warning(td('da.qualityTaskRules.ruleCommon.formIncomplete'));
        resolve({ valid: false });
        return;
      }
      if (!validateCalculationGroups()) {
        resolve({ valid: false });
        return;
      }

      // Get all unique field names
      const fieldNames = new Set();
      form.conditions.forEach((cond) => {
        if (cond.leftField) fieldNames.add(cond.leftField);
        if (cond.rightField) fieldNames.add(cond.rightField);
      });

      // Convert to array
      const fieldsArray = Array.from(fieldNames);

      resolve({
        valid: true,
        data: {
          conditions: JSON.parse(JSON.stringify(form.conditions)),
          evaColumn: fieldsArray, // Return field array directly for parent's evaColumn
        },
      });
    });
  });
}

defineExpose({ validate });
</script>

<style scoped>
.field-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--qt-space-2);
  margin-bottom: var(--qt-space-3);
}
</style>
